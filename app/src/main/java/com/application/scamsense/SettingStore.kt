package com.application.scamsense

import android.content.Context

/** How easily ScamSense raises an alert. The threshold is compared with the model score (0 to 1). */
enum class Sensitivity(val label: String, val threshold: Float, val hint: String) {
    HIGH("Warn more", 0.5f, "Catches more scams, but gives more false alarms."),
    BALANCED("Balanced", 0.8f, "Recommended."),
    LOW("Warn less", 0.95f, "Only very likely scams, but some may be missed.")
}

data class KnownApp(val pkg: String, val name: String)

/** Messaging apps ScamSense can check. Add more package names here. */
val KNOWN_APPS = listOf(
    KnownApp("com.whatsapp", "WhatsApp"),
    KnownApp("com.whatsapp.w4b", "WhatsApp Business"),
    KnownApp("org.telegram.messenger", "Telegram"),
    KnownApp("com.google.android.apps.messaging", "Messages (Google)"),
    KnownApp("com.samsung.android.messaging", "Messages (Samsung)"),
    KnownApp("com.google.android.gm", "Gmail"),
    KnownApp("com.microsoft.office.outlook", "Outlook"),
    KnownApp("com.linkedin.android", "LinkedIn"),
    KnownApp("com.instagram.android", "Instagram")
)

/** Settings saved on the phone. Read by both the screens and the notification service. */
class SettingsStore(context: Context) {
    private val prefs =
        context.applicationContext.getSharedPreferences("scamsense_settings", Context.MODE_PRIVATE)

    var paused: Boolean
        get() = prefs.getBoolean("paused", false)
        set(value) { prefs.edit().putBoolean("paused", value).apply() }

    var sensitivity: Sensitivity
        get() = try {
            Sensitivity.valueOf(prefs.getString("sensitivity", Sensitivity.BALANCED.name) ?: "BALANCED")
        } catch (e: IllegalArgumentException) {
            Sensitivity.BALANCED
        }
        set(value) { prefs.edit().putString("sensitivity", value.name).apply() }

    /** Off by default: the original message text is only saved if the user turns this on. */
    var saveMessageText: Boolean
        get() = prefs.getBoolean("save_text", false)
        set(value) { prefs.edit().putBoolean("save_text", value).apply() }

    var saveAlertsToHistory: Boolean
        get() = prefs.getBoolean("save_alerts", true)
        set(value) { prefs.edit().putBoolean("save_alerts", value).apply() }

    var monitoredApps: Set<String>
        get() = prefs.getStringSet("apps", null)?.toSet() ?: DEFAULT_APPS
        set(value) { prefs.edit().putStringSet("apps", value.toSet()).apply() }

    companion object {
        val DEFAULT_APPS: Set<String> = KNOWN_APPS.map { it.pkg }.toSet() - "com.instagram.android"
    }
}