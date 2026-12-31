package com.example.util

import android.app.Activity
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/**
 * Transparent, zero-animation focus trampoline Activity that briefly holds window focus
 * so Android 10+ allows writing extracted OTP codes to the system clipboard, then
 * immediately finishes.
 */
class ClipboardTrampolineActivity : Activity() {

    private val handler = Handler(Looper.getMainLooper())
    private var copied = false
    private var otpCode: String? = null
    private var markSensitive: Boolean = false

    private val fallbackFinishRunnable = Runnable {
        performCopyAndFinish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        disableAnimations()

        otpCode = intent?.getStringExtra(OtpNotificationHelper.EXTRA_OTP_CODE)
        markSensitive = intent?.getBooleanExtra(
            OtpNotificationHelper.EXTRA_MARK_SENSITIVE,
            false,
        ) ?: false

        if (otpCode.isNullOrBlank()) {
            finish()
            disableAnimations()
            return
        }

        // Guard in case window focus event is delayed on certain ROMs
        handler.postDelayed(fallbackFinishRunnable, FOCUS_FALLBACK_MS)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            performCopyAndFinish()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(fallbackFinishRunnable)
        super.onDestroy()
    }

    private fun performCopyAndFinish() {
        if (copied) return
        copied = true
        handler.removeCallbacks(fallbackFinishRunnable)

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
        disableAnimations()
    }

    @Suppress("DEPRECATION")
    private fun disableAnimations() {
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
