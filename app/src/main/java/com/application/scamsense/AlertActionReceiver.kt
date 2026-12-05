package com.application.scamsense

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat

object AlertExtras {
    const val ACTION_NOT_SCAM = "com.application.scamsense.NOT_SCAM"
    const val EXTRA_RESULT_ID = "result_id"
    const val EXTRA_NOTIF_ID = "notif_id"
}

/** Handles the "Not a scam" button on an alert: marks the History entry and closes the alert. */
class AlertActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val resultId = intent.getLongExtra(AlertExtras.EXTRA_RESULT_ID, -1L)
        val notifId = intent.getIntExtra(AlertExtras.EXTRA_NOTIF_ID, -1)
        if (intent.action == AlertExtras.ACTION_NOT_SCAM && resultId != -1L) {
            HistoryStore.update(context, resultId) { it.copy(userVerdict = "not_scam") }
        }
        if (notifId != -1) NotificationManagerCompat.from(context).cancel(notifId)
    }
}