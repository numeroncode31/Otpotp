package com.example.data

import com.example.core.OtpExtractionResult
import com.example.core.OtpRule

data class OtpHistoryEntry(
    val id: Long,
    val code: String,
    val ruleName: String,
    val maskedPreview: String,
    val timestampMillis: Long,
) {
    val rule: OtpRule?
        get() = OtpRule.entries.firstOrNull { it.name == ruleName }
}

data class OtpSettings(
    val markClipboardSensitive: Boolean = false,
    val ignoreShortCodesInBody: Boolean = true,
    val headsUpEnabled: Boolean = true,
    val headsUpTimeoutSeconds: Int = 20,
    val keepAliveEnabled: Boolean = true,
)

data class FeedbackBanner(
    val id: Long,
    val code: String,
    val message: String,
    val isError: Boolean = false,
)

data class MainUiState(
    val settings: OtpSettings = OtpSettings(),
    val history: List<OtpHistoryEntry> = emptyList(),
    val sandboxText: String = "",
    val sandboxShortCode: String = "",
    val sandboxResult: OtpExtractionResult = OtpExtractionResult(),
    val notificationsGranted: Boolean = false,
    val batteryUnrestricted: Boolean = false,
    val notificationListenerEnabled: Boolean = false,
    val keepAliveRunning: Boolean = false,
    val feedbackBanner: FeedbackBanner? = null,
)
