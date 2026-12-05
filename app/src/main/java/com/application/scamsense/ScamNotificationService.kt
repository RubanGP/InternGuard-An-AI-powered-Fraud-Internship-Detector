package com.application.scamsense

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.application.scamsense.classifier.ScamResults
import com.application.scamsense.model.AnalysisResult
import com.application.scamsense.model.RiskLevel
import java.util.concurrent.Executors

/**
 * Watches incoming notifications from the apps chosen in Settings, scores each message with the
 * offline model, and shows a warning when the score passes the chosen sensitivity.
 *
 * Privacy: message text is never sent anywhere. It is only saved if the user turns on
 * "Save message text". Only a short-lived hash is kept in memory to avoid scoring duplicates.
 */
class ScamNotificationService : NotificationListenerService() {

    private val worker = Executors.newSingleThreadExecutor()
    private lateinit var settings: SettingsStore

    // used only on the worker thread
    private val recentlySeen = LinkedHashMap<Int, Long>()
    private var nextAlertId = 1000

    override fun onCreate() {
        super.onCreate()
        settings = SettingsStore(applicationContext)
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        Log.d(TAG, "Listener connected")
        createChannel()
        worker.execute {
            try {
                ScamModel.get(applicationContext)     // load the shared model ahead of time
                Log.d(TAG, "Scam model ready")
            } catch (e: Throwable) {
                Log.e(TAG, "Model failed to load", e)
            }
        }
    }

    override fun onListenerDisconnected() {
        Log.d(TAG, "Listener disconnected")
        super.onListenerDisconnected()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (settings.paused) return
        val pkg = sbn.packageName
        if (pkg == packageName) return              // never react to our own alerts

        val monitored = settings.monitoredApps + testingApps()
        Log.d(TAG, "saw notification from $pkg (monitored=${pkg in monitored})")
        if (pkg !in monitored) return

        val notification = sbn.notification
        if ((notification.flags and Notification.FLAG_GROUP_SUMMARY) != 0) {
            Log.d(TAG, "skipped: group summary")
            return
        }

        val extras = notification.extras
        val body = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
            ?: extras.getCharSequence(Notification.EXTRA_TEXT))
            ?.toString()?.trim().orEmpty()
        if (body.length < MIN_CHARS) {
            Log.d(TAG, "skipped: text too short (${body.length} chars)")
            return
        }
        if (OtpFilter.looksLikeOtp(body)) {
            Log.d(TAG, "skipped: looks like an OTP message")
            return
        }

        val sender = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        worker.execute { analyse(pkg, sender, body) }
    }

    private fun analyse(pkg: String, sender: String, body: String) {
        // skip duplicates (apps often re-post the same notification)
        val now = System.currentTimeMillis()
        recentlySeen.entries.removeAll { now - it.value > DEDUPE_MS }
        val key = (pkg + body).hashCode()
        if (recentlySeen.containsKey(key)) return
        recentlySeen[key] = now

        val probability = try {
            ScamModel.get(applicationContext).scamProbability(body)
        } catch (e: Throwable) {
            Log.e(TAG, "Scoring failed", e)
            return
        }
        // no message text in the log, only the app, the length and the score
        Log.d(TAG, "pkg=$pkg chars=${body.length} scamProb=${"%.3f".format(probability)}")

        if (probability < settings.sensitivity.threshold) return

        val appName = KNOWN_APPS.firstOrNull { it.pkg == pkg }?.name ?: pkg
        var result = ScamResults.fromScore(body, probability, source = "alert", appName = appName)
        if (settings.saveMessageText) result = result.copy(messageText = body)
        if (settings.saveAlertsToHistory) HistoryStore.add(applicationContext, result)
        showAlert(result, sender, appName)
    }

    private fun showAlert(result: AnalysisResult, sender: String, appName: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            Log.w(TAG, "Alert skipped: notification permission not granted")
            return
        }
        val notifId = nextAlertId++
        val who = sender.ifBlank { "unknown sender" }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE

        // tapping the alert opens the app (it carries the History id of this result)
        val openApp = PendingIntent.getActivity(
            this, notifId,
            Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                .putExtra(AlertExtras.EXTRA_RESULT_ID, result.id),
            flags
        )
        val notScam = PendingIntent.getBroadcast(
            this, notifId,
            Intent(this, AlertActionReceiver::class.java)
                .setAction(AlertExtras.ACTION_NOT_SCAM)
                .putExtra(AlertExtras.EXTRA_RESULT_ID, result.id)
                .putExtra(AlertExtras.EXTRA_NOTIF_ID, notifId),
            flags
        )

        val summary = "From $who in $appName"
        val detail = "$summary\nOn-device check: ${result.riskScore}% confidence. " +
                "Do not pay any fee or share personal details. Verify the company on its official website."
        val accent = if (result.riskLevel == RiskLevel.HIGH) 0xFFD92D20.toInt() else 0xFFE08A00.toInt()

        val alert = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)   // swap for your own icon later
            .setContentTitle("${result.riskLevel.label}: possible scam")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(detail))
            .setColor(accent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(openApp)
            .addAction(0, "Not a scam", notScam)
            .build()
        NotificationManagerCompat.from(this).notify(notifId, alert)
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(CHANNEL_ID, "Scam alerts", NotificationManager.IMPORTANCE_HIGH)
        channel.description = "Warnings about messages that look like scams"
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    // adb test notifications come from this package; only allowed in debug builds
    private fun testingApps(): Set<String> =
        if ((applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0) setOf("com.android.shell")
        else emptySet()

    override fun onDestroy() {
        worker.shutdown()      // the model is shared with the app, so it is not closed here
        super.onDestroy()
    }

    companion object {
        private const val TAG = "ScamSense"
        private const val CHANNEL_ID = "scam_alerts"
        private const val MIN_CHARS = 15
        private const val DEDUPE_MS = 60_000L
    }
}
