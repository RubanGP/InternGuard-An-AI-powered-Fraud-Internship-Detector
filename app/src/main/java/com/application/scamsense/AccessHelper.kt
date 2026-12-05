package com.application.scamsense

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/**
 * Checks whether ScamSense is set up, and opens the matching Android settings pages.
 * Each "open" function falls back to a simpler page if the phone lacks the exact one.
 */
object AccessHelper {

    /** True when the user has switched on Notification access for ScamSense. */
    fun isListenerEnabled(context: Context): Boolean =
        NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

    /** True when ScamSense is allowed to show its own alert notifications. */
    fun canPostAlerts(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** Opens the Notification access page (straight to ScamSense on Android 11 and newer). */
    fun openNotificationAccess(context: Context) {
        val general = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val detail = Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(
                Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME,
                ComponentName(context, ScamNotificationService::class.java).flattenToString()
            )
            start(context, detail, general)
        } else {
            start(context, general)
        }
    }

    /** Opens ScamSense's own notification settings (alerts on or off). */
    fun openAlertSettings(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            start(context, intent, appInfo(context))
        } else {
            start(context, appInfo(context))
        }
    }

    /** Opens the battery optimisation list, where ScamSense can be set to unrestricted. */
    fun openBatterySettings(context: Context) {
        start(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), appInfo(context))
    }

    private fun appInfo(context: Context) = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null)
    )

    private fun start(context: Context, intent: Intent, fallback: Intent? = null) {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                try {
                    context.startActivity(fallback)
                } catch (e2: Exception) {
                    // nothing more we can open
                }
            }
        }
    }
}