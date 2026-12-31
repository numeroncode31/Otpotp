package com.example.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony

/**
 * Direct SMS BroadcastReceiver listening for incoming SMS PDUs.
 * Concatenates multi-part SMS bodies per sender and passes them through [OtpPipeline]
 * with shared 15-second deduplication alongside [OtpNotificationListenerService].
 */
class OtpSmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return

        val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (messages.isNullOrEmpty()) return

        // Concatenate multi-part SMS bodies grouped by sender address
        val groupedBySender = linkedMapOf<String, StringBuilder>()
        for (sms in messages) {
            val body = sms.displayMessageBody ?: sms.messageBody ?: continue
            val sender = sms.displayOriginatingAddress ?: sms.originatingAddress ?: ""
            groupedBySender.getOrPut(sender) { StringBuilder() }.append(body)
        }

        for ((sender, bodyBuilder) in groupedBySender) {
            val fullBody = bodyBuilder.toString()
            if (fullBody.isBlank()) continue

            val senderDigits = sender
                .filter(Char::isDigit)
                .takeIf { it.length >= 3 }

            OtpPipeline.processIncomingMessage(
                context = context,
                rawBody = fullBody,
                senderShortCode = senderDigits,
                sourceDedupeKey = "sms:${sender}:${fullBody.hashCode()}",
            )
        }
    }
}
