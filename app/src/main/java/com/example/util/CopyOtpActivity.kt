package com.example.util

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Zero-UI translucent activity launched directly from the heads-up notification's
 * "Copy Again" action so clipboard writes execute with foreground window focus
 * even on Android 10+ where background clipboard writes are restricted.
 */
class CopyOtpActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var handled = false
    private var otpCode: String? = null
    private var markSensitive: Boolean = false

    private val fallbackRunnable = Runnable {
        performCopyAndFinish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableTransitions()

        otpCode = intent?.getStringExtra(OtpNotificationHelper.EXTRA_OTP_CODE)
        markSensitive = intent?.getBooleanExtra(
            OtpNotificationHelper.EXTRA_MARK_SENSITIVE,
            false,
        ) ?: false

        if (otpCode.isNullOrBlank()) {
            finish()
            disableTransitions()
            return
        }

        // Safety fallback if window focus callback is delayed
        handler.postDelayed(fallbackRunnable, FOCUS_FALLBACK_MS)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            performCopyAndFinish()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(fallbackRunnable)
        super.onDestroy()
    }

    private fun performCopyAndFinish() {
        if (handled) return
        handled = true
        handler.removeCallbacks(fallbackRunnable)

        val code = otpCode
        if (!code.isNullOrBlank()) {
            ClipboardHelper.copyOtp(
                context = applicationContext,
                code = code,
                markSensitive = markSensitive,
                showToast = true,
            )
        }
        finish()
        disableTransitions()
    }

    @Suppress("DEPRECATION")
    private fun disableTransitions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0)
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0)
        } else {
            overridePendingTransition(0, 0)
        }
    }

    companion object {
        private const val FOCUS_FALLBACK_MS = 400L
    }
}
