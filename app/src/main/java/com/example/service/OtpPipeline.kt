package com.example.service

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.example.core.OtpExtractor
import com.example.data.OtpHistoryEntry
import com.example.data.OtpRepository
import com.example.util.ClipboardHelper
import com.example.util.ClipboardTrampolineActivity
import com.example.util.OtpNotificationHelper
import java.util.concurrent.ConcurrentHashMap

/**
 * Shared OTP extraction, 15-second cross-source deduplication, history logging,
 * clipboard copy, and heads-up notification pipeline used by [OtpSmsReceiver],
 * [SmsInboxObserver], and [OtpNotificationListenerService].
 */
object OtpPipeline {

    private const val DEDUPE_WINDOW_MS = 15_000L

    private val mainHandler by lazy { Handler(Looper.getMainLooper()) }
    private val recentProcessed = ConcurrentHashMap<String, Long>()
    private val dedupeLock = Any()

    fun processIncomingMessage(
        context: Context,
        rawBody: String,
        senderShortCode: String?,
        sourceDedupeKey: String? = null,
    ): Boolean {
        if (rawBody.isBlank()) return false

        val now = System.currentTimeMillis()
        if (sourceDedupeKey != null && isDuplicateAndRecord(sourceDedupeKey, now)) {
            return false
        }

        val appContext = context.applicationContext
        val repository = OtpRepository(appContext)
        val settings = repository.loadSettings()

        val result = OtpExtractor.extract(
            rawBody = rawBody,
            ignoreShortCodesInBody = settings.ignoreShortCodesInBody,
            senderShortCode = senderShortCode,
        )

        val code = result.extractedCode
        val rule = result.matchedRule
        if (code.isNullOrEmpty() || rule == null) return false

        // Cross-source dedupe: ensure the same OTP from SMS + Inbox + NotificationListener logs & alerts once
        if (isDuplicateAndRecord("code:$code", now)) {
            return false
        }

        repository.addHistoryEntry(
            OtpHistoryEntry(
                id = now,
                code = code,
                ruleName = rule.name,
                maskedPreview = result.maskedPreview,
                timestampMillis = now,
            ),
        )

        mainHandler.post {
            val trampolineIntent = Intent(appContext, ClipboardTrampolineActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION
                putExtra(OtpNotificationHelper.EXTRA_OTP_CODE, code)
                putExtra(OtpNotificationHelper.EXTRA_MARK_SENSITIVE, settings.markClipboardSensitive)
            }
            val launchedTrampoline = runCatching {
                appContext.startActivity(trampolineIntent)
                true
            }.getOrDefault(false)

            if (!launchedTrampoline) {
                ClipboardHelper.copyOtp(
                    context = appContext,
                    code = code,
                    markSensitive = settings.markClipboardSensitive,
                    showToast = true,
                )
            }

            if (settings.headsUpEnabled) {
                OtpNotificationHelper.showOtpHeadsUp(
                    context = appContext,
                    code = code,
                    ruleLabel = rule.shortLabel,
                    timeoutSeconds = settings.headsUpTimeoutSeconds,
                    markSensitive = settings.markClipboardSensitive,
                )
            }
        }
        return true
    }

    internal fun isDuplicateAndRecord(key: String, nowMillis: Long): Boolean = synchronized(dedupeLock) {
        cleanupExpired(nowMillis)
        val previous = recentProcessed[key]
        if (previous != null && (nowMillis - previous) < DEDUPE_WINDOW_MS) {
            return true
        }
        recentProcessed[key] = nowMillis
        false
    }

    private fun cleanupExpired(nowMillis: Long) {
        val iterator = recentProcessed.entries.iterator()
        while (iterator.hasNext()) {
            val entry = iterator.next()
            if (nowMillis - entry.value >= DEDUPE_WINDOW_MS) {
                iterator.remove()
            }
        }
    }

    /** Clears deduplication cache (for unit tests). */
    internal fun resetDedupeForTest() {
        synchronized(dedupeLock) {
            recentProcessed.clear()
        }
    }
}
