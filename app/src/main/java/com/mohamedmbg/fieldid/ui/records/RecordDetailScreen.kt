package com.mohamedmbg.fieldid.ui.records

import android.content.ClipData
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import com.mohamedmbg.fieldid.R
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.ui.components.*
import com.mohamedmbg.fieldid.ui.enrollment.label
import com.mohamedmbg.fieldid.ui.theme.FieldIdColors
import kotlinx.coroutines.launch

@Composable
fun RecordDetailScreen(record: Enrollment, onBack: () -> Unit, onEdit: () -> Unit, onRetry: () -> Unit) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    Scaffold(
        topBar = {
            BackTopBar("Record details", onBack) {
                IconButton(onClick = {
                    scope.launch {
                        clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("Record reference", record.referenceCode)))
                    }
                }) {
                    Icon(painterResource(R.drawable.ic_copy), "Copy reference", Modifier.size(20.dp))
                }
            }
        },
        bottomBar = {
            BottomBar {
                if (record.syncStatus == SyncStatus.FAILED) {
                    PrimaryButton(
                        if (record.conflictRevision != null) "Keep this device's version" else "Retry sync",
                        onRetry,
                    )
                    Spacer(Modifier.height(10.dp))
                }
                SecondaryButton("Back to records", onBack)
            }
        },
    ) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HeroCard {
                Row {
                    InitialsTile(record.fullName, 49.dp, FieldIdColors.Lime,
                        MaterialTheme.typography.titleMedium,
                        radius = 14.dp)
                    Spacer(Modifier.weight(1f))
                    StatusBadge(record.syncStatus)
                }
                Text(record.fullName, Modifier.padding(top = 11.dp), color = Color.White,
                    style = MaterialTheme.typography.headlineSmall)
                Text(record.referenceCode, color = FieldIdColors.HeroText, style = MaterialTheme.typography.labelMedium)
            }
            Spacer(Modifier.height(6.dp))
            SectionTitle("Enrollment details") {
                TextButton(onClick = onEdit) { Text("Edit record") }
            }
            DetailFields(listOf(
                "Date of birth" to (record.dateOfBirth?.let(::formatDate) ?: "Not provided"),
                "Document type" to record.documentType.label(),
                "Document reference" to record.documentReference,
                "Last updated" to formatTimestamp(record.updatedAt),
            ))
            Spacer(Modifier.height(6.dp))
            SectionTitle("Synchronization")
            SyncStateCard(record)
        }
    }
}

@Composable
private fun SyncStateCard(record: Enrollment) {
    val updated = formatUpdated(record.updatedAt)
    val (title, body, footer) = when (record.syncStatus) {
        SyncStatus.DRAFT -> Triple("Draft saved locally",
            "This record is stored on this device. It has not been added to the sync queue.", "Local only")
        SyncStatus.PENDING -> Triple("Saved to this device",
            "This record is saved on this device and waiting to sync.", "Waiting to sync")
        SyncStatus.SYNCED -> Triple("Sync complete",
            "This record is saved locally and synced to the demo server.", "Synced " + updated.lowercaseFirst())
        SyncStatus.FAILED -> Triple(if (record.conflictRevision != null) "Sync conflict" else "Sync failed",
            record.lastSyncError ?: "The demo server did not respond. Your changes are still saved here.",
            "Last tried " + updated.lowercaseFirst())
    }
    val (background, foreground) =
        if (record.syncStatus == SyncStatus.DRAFT) FieldIdColors.Mint to FieldIdColors.Forest else record.syncStatus.colors()
    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(background).padding(18.dp)) {
        Icon(record.syncStatus.icon(), null, Modifier.size(18.dp), tint = foreground)
        Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, color = foreground, style = MaterialTheme.typography.titleSmall.copy(
                fontWeight = MaterialTheme.typography.titleMedium.fontWeight))
            Text(body, color = foreground, style = MaterialTheme.typography.bodyMedium)
            Text(footer, Modifier.padding(top = 6.dp), color = foreground, style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun String.lowercaseFirst() = replaceFirstChar { it.lowercase() }
