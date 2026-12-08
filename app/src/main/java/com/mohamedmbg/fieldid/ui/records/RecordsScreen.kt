package com.mohamedmbg.fieldid.ui.records

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.data.remote.RemoteMode
import com.mohamedmbg.fieldid.domain.Enrollment
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.ui.components.*
import com.mohamedmbg.fieldid.ui.theme.FieldIdColors

@Composable
fun RecordsScreen(
    state: RecordsUiState,
    onQueryChanged: (String) -> Unit,
    onStatusSelected: (SyncStatus?) -> Unit,
    onOpenRecord: (String) -> Unit,
    onNewEnrollment: () -> Unit,
    onSettings: () -> Unit,
    onSync: () -> Unit,
    onDemoServerSelected: (RemoteMode) -> Unit,
) {
    Scaffold(topBar = { BrandTopBar() }, bottomBar = { RecordsBottomNav(onNewEnrollment, onSettings) }) { insets ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(insets),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            item { ScreenHeading("Records", "Fictional enrollments on this device") }
            item {
                QueueCard(state.queued, state.failed, state.syncing, state.demoServer, onSync, onDemoServerSelected,
                    Modifier.padding(top = 14.dp, bottom = 8.dp))
            }
            item { SearchField(state.query, onQueryChanged) }
            item { StatusFilters(state.status, onStatusSelected) }
            item {
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    val count = when {
                        state.loading -> "Loading records…"
                        else -> "${state.records.size} record" + if (state.records.size == 1) "" else "s"
                    }
                    Text(count, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (state.records.isNotEmpty()) Text("Most recent", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            when {
                state.loading -> items(4) { RecordPlaceholder() }
                state.records.isEmpty() -> item {
                    EmptyResults(onClear = { onQueryChanged(""); onStatusSelected(null) })
                }
                else -> items(state.records, key = { it.id }) { RecordRow(it) { onOpenRecord(it.id) } }
            }
        }
    }
}

@Composable
private fun QueueCard(
    queued: Int,
    failed: Int,
    syncing: Boolean,
    demoServer: RemoteMode,
    onSync: () -> Unit,
    onDemoServerSelected: (RemoteMode) -> Unit,
    modifier: Modifier,
) {
    HeroCard(modifier) {
        Row(
            Modifier.clip(CircleShape).background(FieldIdColors.HeroTag).padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Warning, null, Modifier.size(12.dp), tint = FieldIdColors.Lime)
            Text("Sync queue", Modifier.padding(start = 6.dp), color = FieldIdColors.Lime,
                style = MaterialTheme.typography.labelSmall)
        }
        val title = when (queued) {
            0 -> "Nothing queued"
            1 -> "1 record queued"
            else -> "$queued records queued"
        }
        Text(title, Modifier.padding(top = 12.dp), color = Color.White, style = MaterialTheme.typography.titleLarge)
        val summary = when {
            failed == 1 -> "1 record needs attention. See Issues."
            failed > 1 -> "$failed records need attention. See Issues."
            queued > 0 -> "Saved on this device and waiting to sync."
            else -> "No records are waiting to sync."
        }
        Text(summary, Modifier.padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite },
            color = FieldIdColors.HeroText, style = MaterialTheme.typography.bodyMedium)
        Text("Demo server", Modifier.padding(top = 14.dp), color = FieldIdColors.HeroText,
            style = MaterialTheme.typography.labelSmall)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            RemoteMode.entries.forEach { mode ->
                FilterChip(
                    selected = mode == demoServer, onClick = { onDemoServerSelected(mode) }, enabled = !syncing,
                    label = { Text(mode.label(), style = MaterialTheme.typography.labelSmall) },
                    shape = RoundedCornerShape(16.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = FieldIdColors.HeroTag, labelColor = FieldIdColors.HeroText,
                        selectedContainerColor = FieldIdColors.Lime, selectedLabelColor = FieldIdColors.Forest,
                    ),
                    border = null,
                )
            }
        }
        Button(
            onClick = onSync, enabled = queued > 0 && !syncing, modifier = Modifier.padding(top = 10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = FieldIdColors.Lime, contentColor = FieldIdColors.Forest,
                disabledContainerColor = FieldIdColors.HeroTag, disabledContentColor = FieldIdColors.HeroText,
            ),
        ) { Text(if (syncing) "Syncing…" else "Sync now", style = MaterialTheme.typography.labelLarge) }
    }
}

private fun RemoteMode.label() = when (this) {
    RemoteMode.ONLINE -> "Online"
    RemoteMode.OFFLINE -> "Offline"
    RemoteMode.SERVER_ERROR -> "Server error"
    RemoteMode.CONFLICT -> "Conflict"
}

@Composable
private fun SearchField(query: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = query, onValueChange = onChange, singleLine = true,
        placeholder = { Text("Search name or reference") },
        leadingIcon = { Icon(Icons.Filled.Search, null) },
        trailingIcon = if (query.isEmpty()) null else {
            { IconButton(onClick = { onChange("") }) { Icon(Icons.Filled.Close, "Clear search") } }
        },
        shape = RoundedCornerShape(24.dp),
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = Color.White, focusedContainerColor = Color.White,
            unfocusedBorderColor = FieldIdColors.Line, unfocusedLeadingIconColor = FieldIdColors.InkMuted,
        ),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Search enrollments" },
    )
}

@Composable
private fun StatusFilters(selected: SyncStatus?, onSelect: (SyncStatus?) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        (listOf<SyncStatus?>(null) + SyncStatus.entries).forEach { status ->
            val active = status == selected
            FilterChip(
                selected = active, onClick = { onSelect(status) },
                label = { Text(status?.filterLabel() ?: "All", style = MaterialTheme.typography.labelSmall) },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = Color.White, labelColor = FieldIdColors.Ink,
                    selectedContainerColor = FieldIdColors.Forest, selectedLabelColor = Color.White,
                ),
                border = if (active) null else BorderStroke(1.dp, FieldIdColors.Line),
            )
        }
    }
}

private fun SyncStatus.filterLabel() = if (this == SyncStatus.FAILED) "Issues" else label()

private val tileColors = listOf(0xFFEDF3DF, 0xFFE3EFDE, 0xFFF6EBDE, 0xFFE9EEEB).map(::Color)

@Composable
private fun RecordRow(record: Enrollment, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().panel(16.dp).clickable(role = Role.Button, onClick = onClick).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        InitialsTile(record.fullName, 42.dp, tileColors[Math.floorMod(record.id.hashCode(), tileColors.size)],
            MaterialTheme.typography.labelLarge.copy(fontWeight = MaterialTheme.typography.titleMedium.fontWeight))
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(record.fullName, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            Text(record.referenceCode + "  ·  " + formatUpdated(record.updatedAt),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
        StatusBadge(record.syncStatus)
    }
}

@Composable
private fun RecordPlaceholder() {
    Row(Modifier.fillMaxWidth().height(62.dp).panel(16.dp).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(FieldIdColors.Mint))
        Column(Modifier.weight(1f).padding(horizontal = 11.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(106.dp, 9.dp).clip(CircleShape).background(FieldIdColors.Mint))
            Box(Modifier.size(148.dp, 7.dp).clip(CircleShape).background(FieldIdColors.Canvas))
        }
        Box(Modifier.size(84.dp, 20.dp).clip(CircleShape).background(FieldIdColors.Canvas))
    }
}

@Composable
private fun EmptyResults(onClear: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().panel(22.dp).padding(22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(62.dp).clip(CircleShape).background(FieldIdColors.Mint), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.Search, null, tint = FieldIdColors.Forest)
        }
        Text("No matching records", Modifier.padding(top = 14.dp), style = MaterialTheme.typography.titleLarge)
        Text("Try a different name or reference.", Modifier.padding(top = 6.dp), textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        SecondaryButton("Clear search", onClear, Modifier.padding(top = 22.dp).width(164.dp))
    }
}

@Composable
private fun RecordsBottomNav(onNewEnrollment: () -> Unit, onSettings: () -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = FieldIdColors.Line)
        Row(
            Modifier.navigationBarsPadding().fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(62.dp, 30.dp).clip(CircleShape).background(FieldIdColors.Mint),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.List, null, Modifier.size(18.dp), tint = FieldIdColors.Forest)
                }
                Text("Records", style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight))
            }
            Button(
                onClick = onNewEnrollment, modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(FieldIdColors.Lime, FieldIdColors.Forest),
                contentPadding = PaddingValues(start = 16.dp, end = 20.dp),
            ) {
                Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                Text("Enrollment", Modifier.padding(start = 8.dp), style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = MaterialTheme.typography.titleMedium.fontWeight))
            }
            TextButton(onClick = onSettings, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.Settings, null, Modifier.size(18.dp))
                    Text("Settings", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}
