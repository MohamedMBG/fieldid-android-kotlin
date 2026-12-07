package com.mohamedmbg.fieldid.ui.records

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.domain.DocumentType
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    state: RecordsUiState,
    onQueryChanged: (String) -> Unit,
    onStatusSelected: (SyncStatus?) -> Unit,
) {
    var selectedId by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(topBar = { TopAppBar(title = { Text("FieldID", fontWeight = FontWeight.Bold) }) }) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ENROLLMENT REGISTER", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Enrollment records", style = MaterialTheme.typography.headlineSmall)
                    Text("Demo only. The records and sync statuses are fictional samples.",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                OutlinedTextField(
                    value = state.query, onValueChange = onQueryChanged,
                    label = { Text("Search by name or reference") }, singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(selected = state.status == null, onClick = { onStatusSelected(null) },
                        label = { Text("All") })
                    SyncStatus.entries.forEach { status ->
                        FilterChip(selected = state.status == status, onClick = { onStatusSelected(status) },
                            label = { Text(status.label()) })
                    }
                }
            }

            if (state.loading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            } else if (state.records.isEmpty()) {
                item {
                    Column(Modifier.padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("No records match", style = MaterialTheme.typography.titleMedium)
                        Text("Try a different search or status.", style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = { onQueryChanged(""); onStatusSelected(null) }) { Text("Clear filters") }
                    }
                }
            } else {
                item { Text("Records: " + state.records.size, style = MaterialTheme.typography.labelLarge) }
                items(state.records, key = { it.id }) { record ->
                    Card(onClick = { selectedId = record.id }, modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(record.referenceCode, style = MaterialTheme.typography.labelMedium)
                            Text(record.fullName, style = MaterialTheme.typography.titleMedium)
                            StatusBadge(record.syncStatus)
                        }
                    }
                }
            }
        }
    }
    state.records.firstOrNull { it.id == selectedId }?.let { record ->
        RecordPreview(record, onDismiss = { selectedId = null })
    }
}

@Composable
private fun StatusBadge(status: SyncStatus) {
    val scheme = MaterialTheme.colorScheme
    val (background, foreground) = when (status) {
        SyncStatus.DRAFT -> scheme.surfaceVariant to scheme.onSurfaceVariant
        SyncStatus.PENDING -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        SyncStatus.SYNCED -> scheme.primaryContainer to scheme.onPrimaryContainer
        SyncStatus.FAILED -> scheme.errorContainer to scheme.onErrorContainer
    }
    Surface(shape = CircleShape, color = background, contentColor = foreground) {
        Text(status.label(), Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun RecordPreview(record: Enrollment, onDismiss: () -> Unit) {
    val updated = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault()).format(record.updatedAt)
    val document = when (record.documentType) {
        DocumentType.PASSPORT -> "Passport"
        DocumentType.NATIONAL_ID -> "National ID"
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(record.fullName) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Reference: " + record.referenceCode)
                Text(document + ": " + record.documentReference)
                Text("Updated: " + updated)
                StatusBadge(record.syncStatus)
                record.lastSyncError?.let { Text(it) }
                Text("Fictional record. No data was sent.")
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
    )
}

private fun SyncStatus.label() = when (this) {
    SyncStatus.DRAFT -> "Draft"
    SyncStatus.PENDING -> "Waiting to sync"
    SyncStatus.SYNCED -> "Synced"
    SyncStatus.FAILED -> "Needs attention"
}
