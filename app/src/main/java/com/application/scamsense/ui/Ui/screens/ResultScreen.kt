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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.application.scamsense.ui.Ui.AppViewModel
import com.application.scamsense.ui.Ui.components.HairlineDivider
import com.application.scamsense.ui.Ui.components.PrimaryButton
import com.application.scamsense.ui.Ui.components.RiskGauge
import com.application.scamsense.ui.Ui.components.SectionLabel
import com.application.scamsense.ui.Ui.components.SoftButton
import com.application.scamsense.ui.Ui.theme.MonoSmall
import com.application.scamsense.ui.theme.Amber
import com.application.scamsense.ui.theme.Rose

private val REPORT_REASONS = listOf(
    "Asked me to pay a fee",
    "Suspicious link",
    "Asked for sensitive information",
    "Fake company or recruiter",
    "Other"
)

@Composable
fun ResultScreen(vm: AppViewModel, onBack: () -> Unit) {
    val result = vm.currentResult
    if (result == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    var showReport by remember { mutableStateOf(false) }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, "Back") }
            Text("Result", style = MaterialTheme.typography.titleLarge)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            SectionLabel(
                if (result.source == "alert") "Alert from ${result.appName ?: "a notification"}"
                else "Pasted message"
            )
            RiskGauge(result.riskScore, result.riskLevel)
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(result.classification, style = MaterialTheme.typography.headlineMedium)
            Text(
                "Verify independently. This is a risk indicator, not proof.",
                style = MaterialTheme.typography.bodyMedium,
                color = dim
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SectionLabel("Why")
            Text(result.explanation, style = MaterialTheme.typography.bodyMedium)
        }

        if (result.indicators.isNotEmpty()) {
            Column {
                SectionLabel("Warning signs", Modifier.padding(bottom = 8.dp))
                result.indicators.forEach { ind ->
                    HairlineDivider()
                    Row(Modifier.padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.padding(top = 7.dp).size(6.dp).background(Amber, CircleShape))
                        Column {
                            Text(ind.title, style = MaterialTheme.typography.titleMedium)
                            Text(ind.explanation, style = MaterialTheme.typography.bodyMedium, color = dim)
                        }
                    }
                }
                HairlineDivider()
            }
        }

        Column {
            SectionLabel("What to do")
            result.nextSteps.forEachIndexed { i, step ->
                Row(Modifier.padding(top = 10.dp)) {
                    Text("${i + 1}", style = MonoSmall, color = dim, modifier = Modifier.width(24.dp).padding(top = 3.dp))
                    Text(step, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PrimaryButton(
                text = if (vm.currentSaved) "Saved to history" else "Save to history",
                onClick = { vm.saveCurrent() },
                modifier = Modifier.fillMaxWidth(),
                icon = if (vm.currentSaved) Icons.Filled.Check else Icons.Filled.Save,
                enabled = !vm.currentSaved
            )
            SoftButton(
                text = if (vm.currentReported) "Reported" else "Report as suspected scam",
                onClick = { showReport = true },
                modifier = Modifier.fillMaxWidth(),
                icon = Icons.Filled.Flag,
                tint = Rose,
                enabled = !vm.currentReported
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    if (showReport) {
        var reason by remember { mutableStateOf(REPORT_REASONS[0]) }
        AlertDialog(
            onDismissRequest = { showReport = false },
            title = { Text("Report this message") },
            text = {
                Column {
                    Text(
                        "Reports are stored on this device and are not treated as confirmed scams.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    REPORT_REASONS.forEach { r ->
                        Row(
                            Modifier.fillMaxWidth().selectable(r == reason, onClick = { reason = r }, role = Role.RadioButton),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = r == reason, onClick = null, modifier = Modifier.padding(end = 8.dp, top = 8.dp, bottom = 8.dp))
                            Text(r, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { vm.reportCurrent(reason); showReport = false }) { Text("Submit") } },
            dismissButton = { TextButton(onClick = { showReport = false }) { Text("Cancel") } }
        )
    }
}