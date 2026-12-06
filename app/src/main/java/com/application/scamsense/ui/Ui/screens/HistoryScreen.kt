package com.application.scamsense.ui.Ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.application.scamsense.OnResume
import com.application.scamsense.model.AnalysisResult
import com.application.scamsense.ui.Ui.AppViewModel
import com.application.scamsense.ui.Ui.components.HairlineDivider
import com.application.scamsense.ui.Ui.components.RiskBadge
import com.application.scamsense.ui.Ui.components.ScreenHeader
import com.application.scamsense.ui.Ui.components.SoftButton
import com.application.scamsense.ui.Ui.theme.MonoSmall
import com.application.scamsense.ui.theme.Rose
import com.application.scamsense.util.formatDate

@Composable
fun HistoryScreen(vm: AppViewModel) {
    OnResume { vm.reloadHistory() }   // alerts that arrived while the app was closed
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
    ) {
        item {
            Column {
                ScreenHeader("History", "Alerts and scans you saved. Tap one to expand.")
                Spacer(Modifier.height(12.dp))
                HairlineDivider()
            }
        }
        if (vm.history.isEmpty()) {
            item { EmptyState("Nothing here yet", "Alerts and scans you save will show up here.") }
        }
        items(vm.history, key = { it.id }) { item ->
            HistoryRow(
                item,
                onNote = { vm.updateNote(item.id, it) },
                onDelete = { vm.deleteHistory(item.id) },
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun HistoryRow(item: AnalysisResult, onNote: (String) -> Unit, onDelete: () -> Unit, modifier: Modifier) {
    var expanded by remember { mutableStateOf(false) }
    var note by remember(item.id) { mutableStateOf(item.note) }
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    val origin = (if (item.source == "alert") "Alert · ${item.appName ?: "notification"}" else "Scanned") +
            (if (item.userVerdict == "not_scam") " · marked not a scam" else "")

    Column(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().clickable { expanded = !expanded }.padding(vertical = 14.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                RiskBadge(item.riskLevel)
                Text(formatDate(item.timestamp), style = MonoSmall, color = dim)
            }
            Text(item.classification, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            Text("$origin · ${item.riskScore}%", style = MaterialTheme.typography.bodyMedium, color = dim)

            AnimatedVisibility(expanded, enter = fadeIn() + expandVertically(), exit = fadeOut() + shrinkVertically()) {
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.indicators.forEach { Text("• ${it.title}", style = MaterialTheme.typography.bodyMedium) }
                    item.messageText?.let {
                        Text("Saved message", style = MaterialTheme.typography.labelSmall, color = dim)
                        Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 6)
                    }
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it; onNote(it) },
                        label = { Text("Your note (optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    SoftButton("Delete", onDelete, Modifier.fillMaxWidth(), Icons.Filled.Delete, tint = Rose)
                }
            }
        }
        HairlineDivider()
    }
}

@Composable
fun EmptyState(title: String, body: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 40.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}