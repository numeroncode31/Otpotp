package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Strictly local, on-device persistence for OTP Liaison settings and recent history.
 * Backups are disabled in AndroidManifest.xml and backup_rules.xml.
 */
class OtpRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): OtpSettings {
        val timeout = prefs.getInt(KEY_HEADS_UP_TIMEOUT_SEC, 20)
        val safeTimeout = if (timeout in ALLOWED_TIMEOUTS) timeout else 20
        return OtpSettings(
            markClipboardSensitive = prefs.getBoolean(KEY_SENSITIVE_CLIPBOARD, false),
            ignoreShortCodesInBody = prefs.getBoolean(KEY_IGNORE_SHORT_CODES, true),
            headsUpEnabled = prefs.getBoolean(KEY_HEADS_UP_ENABLED, true),
            headsUpTimeoutSeconds = safeTimeout,
            keepAliveEnabled = prefs.getBoolean(KEY_KEEP_ALIVE_ENABLED, true),
        )
    }

    fun saveSettings(settings: OtpSettings) {
        prefs.edit()
            .putBoolean(KEY_SENSITIVE_CLIPBOARD, settings.markClipboardSensitive)
            .putBoolean(KEY_IGNORE_SHORT_CODES, settings.ignoreShortCodesInBody)
            .putBoolean(KEY_HEADS_UP_ENABLED, settings.headsUpEnabled)
            .putInt(KEY_HEADS_UP_TIMEOUT_SEC, settings.headsUpTimeoutSeconds)
            .putBoolean(KEY_KEEP_ALIVE_ENABLED, settings.keepAliveEnabled)
            .apply()
    }

    fun loadHistory(): List<OtpHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY_JSON, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val code = obj.optString("code")
                    if (code.isBlank()) continue
                    add(
                        OtpHistoryEntry(
                            id = obj.optLong("id", i.toLong()),
                            code = code,
                            ruleName = obj.optString("ruleName"),
                            maskedPreview = obj.optString("maskedPreview"),
                            timestampMillis = obj.optLong("timestampMillis", 0L),
                        ),
                    )
                }
            }.take(MAX_HISTORY_ITEMS)
        }.getOrDefault(emptyList())
    }

    fun addHistoryEntry(entry: OtpHistoryEntry): List<OtpHistoryEntry> {
        val updated = (listOf(entry) + loadHistory())
            .take(MAX_HISTORY_ITEMS)
        persistHistory(updated)
        return updated
    }

    fun clearHistory(): List<OtpHistoryEntry> {
        prefs.edit().remove(KEY_HISTORY_JSON).apply()
        return emptyList()
    }

    private fun persistHistory(items: List<OtpHistoryEntry>) {
        val array = JSONArray()
        items.take(MAX_HISTORY_ITEMS).forEach { item ->
            array.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("code", item.code)
                    put("ruleName", item.ruleName)
                    put("maskedPreview", item.maskedPreview)
                    put("timestampMillis", item.timestampMillis)
                },
            )
        }
        prefs.edit().putString(KEY_HISTORY_JSON, array.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "otp_liaison_local_prefs"
        private const val KEY_SENSITIVE_CLIPBOARD = "sensitive_clipboard"
        private const val KEY_IGNORE_SHORT_CODES = "ignore_short_codes"
        private const val KEY_HEADS_UP_ENABLED = "heads_up_enabled"
        private const val KEY_HEADS_UP_TIMEOUT_SEC = "heads_up_timeout_sec"
        private const val KEY_KEEP_ALIVE_ENABLED = "keep_alive_enabled"
        private const val KEY_HISTORY_JSON = "history_json"
        const val MAX_HISTORY_ITEMS = 10
        val ALLOWED_TIMEOUTS = listOf(10, 20, 30)
    }
}
