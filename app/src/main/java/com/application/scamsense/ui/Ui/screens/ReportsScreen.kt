package com.application.scamsense.ui.Ui.screens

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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.application.scamsense.ui.Ui.AppViewModel
import com.application.scamsense.ui.Ui.components.HairlineDivider
import com.application.scamsense.ui.Ui.components.ScreenHeader
import com.application.scamsense.util.formatDate

@Composable
fun ReportsScreen(vm: AppViewModel) {
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp)
    ) {
        item {
            Column {
                ScreenHeader(
                    "Reported messages",
                    "Reports stay on this device. A report is not a confirmed scam and is not used as a training label."
                )
                Spacer(Modifier.height(12.dp))
                HairlineDivider()
            }
        }
        if (vm.reports.isEmpty()) {
            item { EmptyState("No reports yet", "Use \"Report as suspected scam\" on a result screen.") }
        }
        items(vm.reports, key = { it.id }) { r ->
            Column(Modifier.fillMaxWidth().animateItem()) {
                Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(r.reason, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${r.status} · ${formatDate(r.timestamp)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { vm.deleteReport(r.id) }) { Icon(Icons.Filled.Delete, "Delete report") }
                }
                HairlineDivider()
            }
        }
    }
}