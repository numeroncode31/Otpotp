package com.example.service

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.database.Cursor
import android.net.Uri
import android.os.Handler
import android.provider.Telephony
import androidx.core.content.ContextCompat

/**
 * Watches `content://sms/inbox` for newly arrived SMS messages (catching cases where
 * the system SMS broadcast is delayed or suppressed) and routes recent messages
 * through the shared [OtpPipeline] with 15-second deduplication.
 */
class SmsInboxObserver(
    private val context: Context,
    handler: Handler,
) : ContentObserver(handler) {

    override fun onChange(selfChange: Boolean) {
        onChange(selfChange, null)
    }

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        val appContext = context.applicationContext
        if (ContextCompat.checkSelfPermission(appContext, Manifest.permission.READ_SMS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val now = System.currentTimeMillis()
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE,
        )

        val cursor = queryRecentInbox(appContext, projection) ?: return
        cursor.use { c ->
            val idIdx = c.getColumnIndex(Telephony.Sms._ID)
            val addressIdx = c.getColumnIndex(Telephony.Sms.ADDRESS)
            val bodyIdx = c.getColumnIndex(Telephony.Sms.BODY)
            val dateIdx = c.getColumnIndex(Telephony.Sms.DATE)
            if (idIdx < 0 || bodyIdx < 0 || dateIdx < 0) return

            var inspected = 0
            while (c.moveToNext() && inspected < MAX_ROWS) {
                inspected++
                val dateMillis = c.getLong(dateIdx)
                val ageMillis = now - dateMillis
                if (ageMillis > MAX_MESSAGE_AGE_MS || ageMillis < -CLOCK_SKEW_TOLERANCE_MS) {
                    continue
                }

                val body = c.getString(bodyIdx)?.takeIf { it.isNotBlank() } ?: continue
                val id = c.getLong(idIdx)
                val address = if (addressIdx >= 0) c.getString(addressIdx) else null
                val senderDigits = address
                    ?.filter(Char::isDigit)
                    ?.takeIf { it.length >= 3 }

                OtpPipeline.processIncomingMessage(
                    context = appContext,
                    rawBody = body,
                    senderShortCode = senderDigits,
                    sourceDedupeKey = "inbox:$id",
                )
            }
        }
    }

    private fun queryRecentInbox(context: Context, projection: Array<String>): Cursor? {
        return try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                null,
                null,
                "${Telephony.Sms.DATE} DESC LIMIT $MAX_ROWS",
            )
        } catch (_: IllegalArgumentException) {
            // Fallback for OEM providers that disallow SQL LIMIT inside sortOrder
            try {
                context.contentResolver.query(
                    Telephony.Sms.Inbox.CONTENT_URI,
                    projection,
                    null,
                    null,
                    "${Telephony.Sms.DATE} DESC",
                )
            } catch (_: SecurityException) {
                null
            }
        } catch (_: SecurityException) {
            null
        }
    }

    companion object {
        private const val MAX_ROWS = 2
        private const val MAX_MESSAGE_AGE_MS = 30_000L
        private const val CLOCK_SKEW_TOLERANCE_MS = 5_000L
    }
}
