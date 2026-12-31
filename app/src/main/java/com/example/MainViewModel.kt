package com.example

import com.example.R
import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.OtpExtractor
import com.example.data.FeedbackBanner
import com.example.data.MainUiState
import com.example.data.OtpHistoryEntry
import com.example.data.OtpRepository
import com.example.data.OtpSettings
import com.example.service.OtpKeepAliveService
import com.example.util.ClipboardHelper
import com.example.util.OtpNotificationHelper
import com.example.util.SystemStatusHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = OtpRepository(application)
    private var bannerJob: Job? = null

    private val _uiState = MutableStateFlow(createInitialState(application))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        OtpNotificationHelper.ensureChannel(application)
        OtpKeepAliveService.ensureChannel(application)
        viewModelScope.launch {
            OtpKeepAliveService.isRunning.collect { running ->
                _uiState.update { it.copy(keepAliveRunning = running) }
            }
        }
        refreshSystemStatus()
        syncKeepAliveService()
    }

    private fun createInitialState(app: Application): MainUiState {
        val settings = repository.loadSettings()
        val history = repository.loadHistory()
        val defaultSample = DEFAULT_SAMPLE_SMS
        return MainUiState(
            settings = settings,
            history = history,
            sandboxText = defaultSample,
            sandboxShortCode = "",
            sandboxResult = OtpExtractor.extract(
                rawBody = defaultSample,
                ignoreShortCodesInBody = settings.ignoreShortCodesInBody,
                senderShortCode = null,
            ),
            notificationsGranted = OtpNotificationHelper.hasNotificationPermission(app),
            batteryUnrestricted = SystemStatusHelper.isBatteryUnrestricted(app),
            notificationListenerEnabled = SystemStatusHelper.isNotificationListenerEnabled(app),
            keepAliveRunning = OtpKeepAliveService.isRunning.value,
        )
    }

    fun refreshSystemStatus() {
        val app = getApplication<Application>()
        _uiState.update { state ->
            state.copy(
                history = repository.loadHistory(),
                notificationsGranted = OtpNotificationHelper.hasNotificationPermission(app),
                batteryUnrestricted = SystemStatusHelper.isBatteryUnrestricted(app),
                notificationListenerEnabled = SystemStatusHelper.isNotificationListenerEnabled(app),
                keepAliveRunning = OtpKeepAliveService.isRunning.value,
            )
        }
    }

    fun syncKeepAliveService() {
        val app = getApplication<Application>()
        val enabled = _uiState.value.settings.keepAliveEnabled
        if (enabled) {
            OtpKeepAliveService.startIfPermitted(app)
        } else {
            OtpKeepAliveService.stop(app)
        }
    }

    fun onSandboxTextChanged(text: String) {
        _uiState.update { state ->
            state.copy(
                sandboxText = text,
                sandboxResult = OtpExtractor.extract(
                    rawBody = text,
                    ignoreShortCodesInBody = state.settings.ignoreShortCodesInBody,
                    senderShortCode = state.sandboxShortCode,
                ),
            )
        }
    }

    fun onSandboxShortCodeChanged(shortCode: String) {
        val digitsOnly = shortCode.filter(Char::isDigit).take(12)
        _uiState.update { state ->
            state.copy(
                sandboxShortCode = digitsOnly,
                sandboxResult = OtpExtractor.extract(
                    rawBody = state.sandboxText,
                    ignoreShortCodesInBody = state.settings.ignoreShortCodesInBody,
                    senderShortCode = digitsOnly,
                ),
            )
        }
    }

    fun applySample(sampleText: String, optionalSender: String = "") {
        _uiState.update { state ->
            state.copy(
                sandboxText = sampleText,
                sandboxShortCode = optionalSender,
                sandboxResult = OtpExtractor.extract(
                    rawBody = sampleText,
                    ignoreShortCodesInBody = state.settings.ignoreShortCodesInBody,
                    senderShortCode = optionalSender,
                ),
            )
        }
    }

    fun toggleSensitiveClipboard(enabled: Boolean) {
        updateSettings { it.copy(markClipboardSensitive = enabled) }
    }

    fun toggleIgnoreShortCodes(enabled: Boolean) {
        updateSettings { it.copy(ignoreShortCodesInBody = enabled) }
    }

    fun toggleHeadsUp(enabled: Boolean) {
        updateSettings { it.copy(headsUpEnabled = enabled) }
    }

    fun toggleKeepAlive(enabled: Boolean) {
        updateSettings { it.copy(keepAliveEnabled = enabled) }
        syncKeepAliveService()
    }

    fun setHeadsUpTimeout(seconds: Int) {
        if (seconds !in OtpRepository.ALLOWED_TIMEOUTS) return
        updateSettings { it.copy(headsUpTimeoutSeconds = seconds) }
    }

    private fun updateSettings(transform: (OtpSettings) -> OtpSettings) {
        _uiState.update { state ->
            val updated = transform(state.settings)
            repository.saveSettings(updated)
            state.copy(
                settings = updated,
                sandboxResult = OtpExtractor.extract(
                    rawBody = state.sandboxText,
                    ignoreShortCodesInBody = updated.ignoreShortCodesInBody,
                    senderShortCode = state.sandboxShortCode,
                ),
            )
        }
    }

    fun extractFromClipboard() {
        val app = getApplication<Application>()
        val clipText = ClipboardHelper.readPlainText(app)
        if (clipText.isNullOrBlank()) {
            Toast.makeText(
                app,
                app.getString(R.string.toast_clipboard_empty),
                Toast.LENGTH_SHORT,
            ).show()
            showBanner(
                code = "",
                message = app.getString(R.string.toast_clipboard_empty),
                isError = true,
            )
            return
        }
        processIncomingText(text = clipText, senderShortCode = _uiState.value.sandboxShortCode)
    }

    fun extractAndCopySandbox() {
        val current = _uiState.value
        processIncomingText(
            text = current.sandboxText,
            senderShortCode = current.sandboxShortCode,
        )
    }

    fun processIncomingText(text: String, senderShortCode: String? = null) {
        val app = getApplication<Application>()
        val state = _uiState.value
        val result = OtpExtractor.extract(
            rawBody = text,
            ignoreShortCodesInBody = state.settings.ignoreShortCodesInBody,
            senderShortCode = senderShortCode,
        )

        _uiState.update {
            it.copy(
                sandboxText = text,
                sandboxShortCode = senderShortCode?.filter(Char::isDigit).orEmpty(),
                sandboxResult = result,
            )
        }

        val code = result.extractedCode
        val rule = result.matchedRule
        if (code.isNullOrEmpty() || rule == null) {
            Toast.makeText(
                app,
                app.getString(R.string.toast_no_otp_found),
                Toast.LENGTH_SHORT,
            ).show()
            showBanner(
                code = "",
                message = result.blockedReason ?: app.getString(R.string.toast_no_otp_found),
                isError = true,
            )
            return
        }

        ClipboardHelper.copyOtp(
            context = app,
            code = code,
            markSensitive = state.settings.markClipboardSensitive,
            showToast = true,
        )

        if (state.settings.headsUpEnabled) {
            OtpNotificationHelper.showOtpHeadsUp(
                context = app,
                code = code,
                ruleLabel = rule.shortLabel,
                timeoutSeconds = state.settings.headsUpTimeoutSeconds,
                markSensitive = state.settings.markClipboardSensitive,
            )
        }

        val entry = OtpHistoryEntry(
            id = System.currentTimeMillis(),
            code = code,
            ruleName = rule.name,
            maskedPreview = result.maskedPreview,
            timestampMillis = System.currentTimeMillis(),
        )
        val updatedHistory = repository.addHistoryEntry(entry)
        _uiState.update { it.copy(history = updatedHistory) }

        showBanner(
            code = code,
            message = "${rule.shortLabel} · ${rule.displayLabel}",
            isError = false,
            timeoutSeconds = state.settings.headsUpTimeoutSeconds,
        )
    }

    fun copyCodeAgain(code: String, ruleLabel: String = "History") {
        val app = getApplication<Application>()
        val settings = _uiState.value.settings
        if (code.isBlank()) return

        ClipboardHelper.copyOtp(
            context = app,
            code = code,
            markSensitive = settings.markClipboardSensitive,
            showToast = true,
        )

        if (settings.headsUpEnabled) {
            OtpNotificationHelper.showOtpHeadsUp(
                context = app,
                code = code,
                ruleLabel = ruleLabel,
                timeoutSeconds = settings.headsUpTimeoutSeconds,
                markSensitive = settings.markClipboardSensitive,
            )
        }

        showBanner(
            code = code,
            message = "Re-copied · $ruleLabel",
            isError = false,
            timeoutSeconds = settings.headsUpTimeoutSeconds,
        )
    }

    fun clearHistory() {
        val cleared = repository.clearHistory()
        _uiState.update { it.copy(history = cleared) }
    }

    fun dismissBanner() {
        bannerJob?.cancel()
        _uiState.update { it.copy(feedbackBanner = null) }
    }

    private fun showBanner(
        code: String,
        message: String,
        isError: Boolean,
        timeoutSeconds: Int = 6,
    ) {
        bannerJob?.cancel()
        val bannerId = System.nanoTime()
        _uiState.update {
            it.copy(
                feedbackBanner = FeedbackBanner(
                    id = bannerId,
                    code = code,
                    message = message,
                    isError = isError,
                ),
            )
        }
        val durationMs = if (isError) 4_000L else timeoutSeconds * 1_000L
        bannerJob = viewModelScope.launch {
            delay(durationMs)
            _uiState.update { current ->
                if (current.feedbackBanner?.id == bannerId) {
                    current.copy(feedbackBanner = null)
                } else {
                    current
                }
            }
        }
    }

    companion object {
        const val DEFAULT_SAMPLE_SMS = "Your passcode is 8462 -- 144464"
        const val SAMPLE_OHID = "Your passcode is 8462 -- 144464"
        const val SAMPLE_CASH_APP = "Code: 313-889. Never share this code with anyone."
        const val SAMPLE_STANDARD = "89652: Your verification code is 742918. Valid for 10 min."
        const val SAMPLE_BLOCKED = "Your package #482910 has shipped from Columbus OH."
    }
}
