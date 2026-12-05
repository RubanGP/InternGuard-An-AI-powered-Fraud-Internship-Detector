package com.application.scamsense.ui.Ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.application.scamsense.AccessHelper
import com.application.scamsense.KNOWN_APPS
import com.application.scamsense.OnResume
import com.application.scamsense.Sensitivity
import com.application.scamsense.ui.Ui.AppViewModel
import com.application.scamsense.ui.Ui.components.AppCard
import com.application.scamsense.ui.Ui.components.ScreenHeader
import com.application.scamsense.ui.Ui.components.SoftButton
import com.application.scamsense.ui.Ui.components.StaggeredEntrance
import com.application.scamsense.ui.theme.Rose

@Composable
fun SettingsScreen(vm: AppViewModel) {
    val context = LocalContext.current
    var confirmDelete by remember { mutableStateOf(false) }
    OnResume { vm.refreshStatus() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ScreenHeader("Settings & privacy")

        // 1) real status, with buttons that open the matching Android settings
        StaggeredEntrance(0) {
            AppCard(Modifier.fillMaxWidth()) {
                Text("Protection", style = MaterialTheme.typography.titleMedium)
                Text(
                    when {
                        !vm.listenerEnabled -> "Off. ScamSense does not have notification access yet."
                        vm.paused -> "Paused. New messages are not being checked."
                        else -> "On. New messages from the apps below are checked on this phone."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
                if (!vm.listenerEnabled) {
                    SoftButton(
                        "Open notification access",
                        { AccessHelper.openNotificationAccess(context) },
                        Modifier.fillMaxWidth().padding(top = 12.dp)
                    )
                }
                if (!vm.alertsAllowed) {
                    SoftButton(
                        "Allow alerts",
                        { AccessHelper.openAlertSettings(context) },
                        Modifier.fillMaxWidth().padding(top = 12.dp)
                    )
                }
            }
        }

        // 2) real pause switch (the notification service reads it)
        StaggeredEntrance(1) {
            SettingCard(
                "Pause protection",
                "Stop checking new messages until you switch this off.",
                vm.paused, vm::updatePaused
            )
        }

        // 3) alert sensitivity
        StaggeredEntrance(2) {
            AppCard(Modifier.fillMaxWidth()) {
                Text("Alert sensitivity", style = MaterialTheme.typography.titleMedium)
                Sensitivity.values().forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = vm.sensitivity == option,
                                onClick = { vm.updateSensitivity(option) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = vm.sensitivity == option, onClick = null)
                        Column(Modifier.padding(start = 12.dp)) {
                            Text(option.label, style = MaterialTheme.typography.titleMedium)
                            Text(
                                option.hint,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // 4) which apps are checked
        StaggeredEntrance(3) {
            AppCard(Modifier.fillMaxWidth()) {
                Text("Apps to check", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Only messages from the apps switched on here are checked.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                KNOWN_APPS.forEach { known ->
                    Row(
                        Modifier.fillMaxWidth().padding(top = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(known.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(
                            checked = known.pkg in vm.monitoredApps,
                            onCheckedChange = { vm.setAppMonitored(known.pkg, it) }
                        )
                    }
                }
            }
        }

        // 5) what gets saved
        StaggeredEntrance(4) {
            SettingCard(
                "Save alerts to History",
                "Each alert is added to History with its result and warning signs. The message text is not saved unless you allow it below.",
                vm.saveAlerts, vm::updateSaveAlerts
            )
        }
        StaggeredEntrance(5) {
            SettingCard(
                "Save message text",
                "Off by default. When on, the original message is stored on this phone together with the result.",
                vm.saveMessageText, vm::updateSaveMessageText
            )
        }

        StaggeredEntrance(6) {
            AppCard(Modifier.fillMaxWidth()) {
                Text("About this app", style = MaterialTheme.typography.titleMedium)
                Text(
                    "Messages are checked by a model that runs on this phone. Nothing is sent anywhere. " +
                            "Results are risk indicators, not proof of fraud. Always verify a company and recruiter independently.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
        StaggeredEntrance(7) {
            SoftButton("Delete all saved data", { confirmDelete = true }, Modifier.fillMaxWidth(), Icons.Filled.Delete, tint = Rose)
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete all data?") },
            text = { Text("This removes your history and reports from this phone.") },
            confirmButton = { TextButton(onClick = { vm.clearAllData(); confirmDelete = false }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun SettingCard(title: String, body: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onChange)
        }
    }
}