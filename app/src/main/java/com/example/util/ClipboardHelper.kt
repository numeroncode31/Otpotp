package com.example.util

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import android.widget.Toast
import com.example.R

object ClipboardHelper {

    fun copyOtp(
        context: Context,
        code: String,
        markSensitive: Boolean,
        showToast: Boolean = true,
    ): Boolean {
        if (code.isBlank()) return false
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return false

        val clip = ClipData.newPlainText("OTP", code)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && markSensitive) {
            clip.description.extras = PersistableBundle().apply {
                putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)

        if (showToast) {
            Toast.makeText(
                context.applicationContext,
                context.getString(R.string.toast_copied_otp, code),
                Toast.LENGTH_SHORT,
            ).show()
        }
        return true
    }

    fun readPlainText(context: Context): String? {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return null
        val clip = clipboard.primaryClip ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).coerceToText(context)?.toString()?.takeIf { it.isNotBlank() }
    }
}
