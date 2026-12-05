package com.application.scamsense

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

/**
 * A card that shows what is still missing for ScamSense to work, with a button for each
 * step. It re-checks every time the user comes back from Settings.
 *
 * Use it anywhere in your screen:  SetupChecklist(modifier = Modifier.padding(16.dp))
 */
@Composable
fun SetupChecklist(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var listenerOn by remember { mutableStateOf(AccessHelper.isListenerEnabled(context)) }
    var alertsOn by remember { mutableStateOf(AccessHelper.canPostAlerts(context)) }
    val allDone = listenerOn && alertsOn

    // re-check whenever the app comes back to the front (for example, after Settings)
    val activity = remember(context) { context.findComponentActivity() }
    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                listenerOn = AccessHelper.isListenerEnabled(context)
                alertsOn = AccessHelper.canPostAlerts(context)
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose { activity?.lifecycle?.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        alertsOn = AccessHelper.canPostAlerts(context)
        // if the popup was refused (or can no longer be shown), send the user to Settings
        if (!granted) AccessHelper.openAlertSettings(context)
    }



    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (allDone) "ScamSense is ready" else "Finish setting up",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "Messages are checked on your phone. Nothing is sent anywhere.",
                style = MaterialTheme.typography.bodySmall
            )

            SetupRow(
                title = "Notification access",
                detail = "Lets ScamSense see incoming messages so it can check them.",
                done = listenerOn,
                button = "Open settings"
            ) { AccessHelper.openNotificationAccess(context) }

            SetupRow(
                title = "Scam alerts",
                detail = "Lets ScamSense warn you when a message looks like a scam.",
                done = alertsOn,
                button = "Allow alerts"
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    AccessHelper.openAlertSettings(context)
                }
            }

            SetupRow(
                title = "Keep it running",
                detail = "Set battery use for ScamSense to Unrestricted so the phone does not stop it.",
                done = null,
                button = "Battery settings"
            ) { AccessHelper.openBatterySettings(context) }
        }
    }
}

/** done = true: finished, false: needs action, null: optional tip (no status). */
@Composable
private fun SetupRow(
    title: String,
    detail: String,
    done: Boolean?,
    button: String,
    onClick: () -> Unit
) {
    val badgeColor = when (done) {
        true -> Color(0xFF2E7D32)
        false -> MaterialTheme.colorScheme.error
        null -> MaterialTheme.colorScheme.outline
    }
    val badgeText = when (done) {
        true -> "\u2713"
        false -> "!"
        null -> "i"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(28.dp).background(badgeColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(text = badgeText, color = Color.White, fontWeight = FontWeight.Bold)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontWeight = FontWeight.Medium)
            Text(text = detail, style = MaterialTheme.typography.bodySmall)
        }
        if (done != true) {
            OutlinedButton(onClick = onClick) { Text(button) }
        }
    }
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}