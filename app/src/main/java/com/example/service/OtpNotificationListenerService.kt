package com.example.service

import android.app.Notification
import android.os.Handler
import android.os.Looper
import android.provider.Telephony
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat

/**
 * Watches incoming notifications from SMS/RCS messaging apps (Google Messages, Samsung Messages, etc.),
 * registers [SmsInboxObserver] on `content://sms/inbox`, extracts message body text only,
 * and runs it through the shared [OtpPipeline] with 15-second deduplication alongside
 * [OtpSmsReceiver].
 */
class OtpNotificationListenerService : NotificationListenerService() {

    private var smsInboxObserver: SmsInboxObserver? = null
    private var isObserverRegistered = false

    override fun onCreate() {
        super.onCreate()
        registerSmsInboxObserver()
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        registerSmsInboxObserver()
    }

    override fun onDestroy() {
        unregisterSmsInboxObserver()
        super.onDestroy()
    }

    private fun registerSmsInboxObserver() {
        if (isObserverRegistered) return
        val observer = smsInboxObserver ?: SmsInboxObserver(
            context = applicationContext,
            handler = Handler(Looper.getMainLooper()),
        ).also { smsInboxObserver = it }

        try {
            contentResolver.registerContentObserver(
                Telephony.Sms.Inbox.CONTENT_URI,
                true,
                observer,
            )
            isObserverRegistered = true
        } catch (_: SecurityException) {
            isObserverRegistered = false
        }
    }

    private fun unregisterSmsInboxObserver() {
        val observer = smsInboxObserver ?: return
        if (isObserverRegistered) {
            runCatching { contentResolver.unregisterContentObserver(observer) }
            isObserverRegistered = false
        }
        smsInboxObserver = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        val pkg = sbn.packageName ?: return
        if (pkg == packageName) return
        if (pkg !in SMS_MESSAGING_PACKAGES) return

        val notification = sbn.notification ?: return
        if (notification.flags and Notification.FLAG_GROUP_SUMMARY != 0) return

        val (body, senderDigits) = extractMessageBodyAndSender(notification)
        if (body.isNullOrBlank()) return

        OtpPipeline.processIncomingMessage(
            context = applicationContext,
            rawBody = body,
            senderShortCode = senderDigits,
            sourceDedupeKey = "${sbn.key}:${body.hashCode()}",
        )
    }

    /**
     * Strictly extracts message body text (never parsing notification titles for OTP digits).
     * Handles RCS and SMS notifications across MessagingStyle, EXTRA_BIG_TEXT, and EXTRA_TEXT.
     * Sender title digits are returned separately solely for optional short-code exclusion.
     */
    private fun extractMessageBodyAndSender(notification: Notification): Pair<String?, String?> {
        val extras = notification.extras

        val messagingStyle = NotificationCompat.MessagingStyle
            .extractMessagingStyleFromNotification(notification)
        val latestMessage = messagingStyle?.messages?.lastOrNull()
        val bodyFromStyle = latestMessage?.text?.toString()?.takeIf { it.isNotBlank() }

        val senderRaw = latestMessage?.person?.name?.toString()
            ?: extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString()
        val senderDigits = senderRaw
            ?.filter(Char::isDigit)
            ?.takeIf { it.length >= 3 }

        val body = bodyFromStyle
            ?: extras?.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()?.takeIf { it.isNotBlank() }
            ?: extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.takeIf { it.isNotBlank() }

        return body to senderDigits
    }

    companion object {
        private val SMS_MESSAGING_PACKAGES = setOf(
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.mms",
            "com.android.messaging",
            "com.verizon.messaging.vzmsgs",
            "com.textra",
            "com.sonyericsson.conversations",
            "com.htc.sense.mms",
            "com.lge.message",
            "com.oneplus.mms",
            "com.miui.mms",
            "com.coloros.mms",
            "xyz.klinker.messenger",
        )
    }
}
