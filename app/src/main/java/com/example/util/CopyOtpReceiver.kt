package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Non-exported receiver handling Copy Again and Dismiss actions from the heads-up OTP banner.
 */
class CopyOtpReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            OtpNotificationHelper.ACTION_COPY_AGAIN -> {
                val code = intent.getStringExtra(OtpNotificationHelper.EXTRA_OTP_CODE) ?: return
                val markSensitive = intent.getBooleanExtra(
                    OtpNotificationHelper.EXTRA_MARK_SENSITIVE,
                    false,
                )
                ClipboardHelper.copyOtp(
                    context = context,
                    code = code,
                    markSensitive = markSensitive,
                    showToast = true,
                )
            }

            OtpNotificationHelper.ACTION_DISMISS -> {
                OtpNotificationHelper.cancel(context)
            }
        }
    }
}
