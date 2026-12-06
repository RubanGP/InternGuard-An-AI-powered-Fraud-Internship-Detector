package com.application.scamsense.ui.Ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.application.scamsense.AccessHelper
import com.application.scamsense.OnResume
import com.application.scamsense.ui.Ui.AppViewModel
import com.application.scamsense.ui.Ui.components.HairlineDivider
import com.application.scamsense.ui.Ui.components.ListRow
import com.application.scamsense.ui.Ui.components.LogoMark
import com.application.scamsense.ui.Ui.components.PrimaryButton
import com.application.scamsense.ui.Ui.components.SectionLabel
import com.application.scamsense.ui.Ui.components.SoftButton
import com.application.scamsense.ui.Ui.components.StaggeredEntrance
import com.application.scamsense.ui.theme.Amber
import com.application.scamsense.ui.theme.Mint
import com.application.scamsense.ui.theme.Rose

@Composable
fun HomeScreen(
    vm: AppViewModel,
    onScan: () -> Unit,
    onHistory: () -> Unit,
    onReports: () -> Unit,
    onSettings: () -> Unit
) {
    val context = LocalContext.current
    OnResume { vm.refreshStatus() }

    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    val (headline, detail, tone) = when {
        !vm.listenerEnabled -> Triple(
            "Needs setup",
            "Turn on notification access so ScamSense can check new messages.", Rose
        )
        vm.paused -> Triple("Paused", "New messages are not being checked.", Amber)
        !vm.alertsAllowed -> Triple(
            "Alerts are off",
            "Messages are checked, but you will not see warnings until you allow alerts.", Amber
        )
        else -> Triple(
            "Protected",
            "New messages from the apps you chose are checked on this phone.", Mint
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 24.dp)
    ) {
        StaggeredEntrance(0) {
            Column {
                LogoMark()
                Spacer(Modifier.height(16.dp))
                Text("ScamSense", style = MaterialTheme.typography.displayMedium)
                Text(
                    "Checks internship and recruiter messages for scam warning signs, on this phone.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = dim,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }

        Spacer(Modifier.height(32.dp))

        StaggeredEntrance(1) {
            Column {
                SectionLabel("Status")
                Row(
                    Modifier.padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(Modifier.size(10.dp).background(tone, CircleShape))
                    Text(headline, style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    detail,
                    style = MaterialTheme.typography.bodyMedium,
                    color = dim,
                    modifier = Modifier.padding(top = 4.dp)
                )
                if (!vm.listenerEnabled) {
                    SoftButton(
                        "Turn on notification access",
                        { AccessHelper.openNotificationAccess(context) },
                        Modifier.fillMaxWidth().padding(top = 14.dp)
                    )
                }
                if (vm.listenerEnabled && !vm.alertsAllowed) {
                    SoftButton(
                        "Allow alerts",
                        { AccessHelper.openAlertSettings(context) },
                        Modifier.fillMaxWidth().padding(top = 14.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        StaggeredEntrance(2) {
            PrimaryButton("Check a message", onScan, Modifier.fillMaxWidth())
        }

        Spacer(Modifier.height(28.dp))

        StaggeredEntrance(3) {
            Column {
                HairlineDivider()
                ListRow(
                    "History",
                    onClick = onHistory,
                    detail = "Alerts and scans you saved",
                    trailing = vm.history.size.toString()
                )
                HairlineDivider()
                ListRow(
                    "Reported",
                    onClick = onReports,
                    detail = "Messages you flagged as suspected scams",
                    trailing = vm.reports.size.toString()
                )
                HairlineDivider()
                ListRow(
                    "Privacy and settings",
                    onClick = onSettings,
                    detail = "Pause, sensitivity, apps and what is saved"
                )
                HairlineDivider()
                ListRow(
                    "Keep it running",
                    onClick = { AccessHelper.openBatterySettings(context) },
                    detail = "Set battery use to Unrestricted so Android does not stop ScamSense"
                )
                HairlineDivider()
            }
        }
    }
}