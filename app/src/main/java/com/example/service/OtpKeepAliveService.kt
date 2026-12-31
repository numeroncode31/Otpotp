package com.example.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Telephony
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.util.OtpNotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Lightweight optional Foreground Service (`specialUse`) that keeps OTP Liaison's
 * process and [SmsInboxObserver] awake on Samsung One UI 9.
 */
class OtpKeepAliveService : Service() {

    private var smsInboxObserver: SmsInboxObserver? = null
    private var isObserverRegistered = false

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
        startInForeground()
        registerSmsInboxObserver()
        _isRunning.value = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startInForeground()
        registerSmsInboxObserver()
        _isRunning.value = true
        return START_STICKY
    }

    override fun onDestroy() {
        unregisterSmsInboxObserver()
        _isRunning.value = false
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startInForeground() {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_otp_notification)
            .setColor(ContextCompat.getColor(this, R.color.otp_mint))
            .setContentTitle(getString(R.string.keepalive_notif_title))
            .setContentText(getString(R.string.keepalive_notif_body))
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setContentIntent(contentIntent)
            .build()

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (_: SecurityException) {
            stopSelf()
        } catch (_: IllegalStateException) {
            stopSelf()
        }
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

    companion object {
        const val CHANNEL_ID = "otp_liaison_guard"
        const val NOTIFICATION_ID = 4110

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java) ?: return
                if (manager.getNotificationChannel(CHANNEL_ID) != null) return

                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.channel_guard_name),
                    NotificationManager.IMPORTANCE_MIN,
                ).apply {
                    description = context.getString(R.string.channel_guard_description)
                    setSound(null, null)
                    enableVibration(false)
                    enableLights(false)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun hasRequiredPermissions(context: Context): Boolean {
            val hasSms = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_SMS,
            ) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECEIVE_SMS,
                ) == PackageManager.PERMISSION_GRANTED
            val hasNotifications = OtpNotificationHelper.hasNotificationPermission(context)
            return hasSms && hasNotifications
        }

        fun startIfPermitted(context: Context): Boolean {
            if (!hasRequiredPermissions(context)) return false
            val intent = Intent(context, OtpKeepAliveService::class.java)
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            runCatching {
                context.stopService(Intent(context, OtpKeepAliveService::class.java))
            }
            _isRunning.value = false
        }
    }
}
