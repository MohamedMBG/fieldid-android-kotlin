package com.mohamedmbg.fieldid.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.domain.SyncStatus
import com.mohamedmbg.fieldid.ui.theme.FieldIdColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** White rounded panel with the design's hairline border. */
fun Modifier.panel(radius: Dp = 18.dp, color: Color = Color.White) =
    clip(RoundedCornerShape(radius)).background(color).border(1.dp, FieldIdColors.Line, RoundedCornerShape(radius))

@Composable
fun BrandTopBar() {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 62.dp).padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(FieldIdColors.Forest),
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Edit, null, Modifier.size(18.dp), tint = FieldIdColors.Lime) }
        Text("FieldID", Modifier.padding(start = 12.dp).weight(1f), style = MaterialTheme.typography.titleLarge)
        Row(
            Modifier.clip(CircleShape).background(FieldIdColors.Mint).padding(horizontal = 11.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(6.dp).clip(CircleShape).background(FieldIdColors.Moss))
            Text("Demo mode", Modifier.padding(start = 7.dp), color = FieldIdColors.Forest,
                style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
fun BackTopBar(title: String, onBack: () -> Unit, action: @Composable () -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().heightIn(min = 62.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
        Text(title, Modifier.padding(start = 8.dp).weight(1f), style = MaterialTheme.typography.titleMedium)
        action()
    }
}

@Composable
fun ScreenHeading(title: String, subtitle: String, style: TextStyle = MaterialTheme.typography.headlineLarge) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, Modifier.semantics { heading() }, style = style)
        Text(subtitle, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun SectionTitle(text: String, icon: ImageVector? = null, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        icon?.let { Icon(it, null, Modifier.padding(end = 10.dp).size(18.dp), tint = FieldIdColors.Forest) }
        Text(text, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        trailing()
    }
}

/** Dark card with the decorative orbit drawing on its right side. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Box(modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(FieldIdColors.Hero)) {
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width - 78.dp.toPx(), size.height / 2)
            val line = FieldIdColors.HeroOrbit
            listOf(54, 41, 27).forEach { drawCircle(line, it.dp.toPx(), c, style = Stroke(1.dp.toPx())) }
            val arm = 58.dp.toPx()
            drawLine(line, c.copy(x = c.x - arm), c.copy(x = c.x + arm), 1.dp.toPx())
            drawLine(line, c.copy(y = c.y - arm), c.copy(y = c.y + arm), 1.dp.toPx())
            drawCircle(FieldIdColors.HeroDot, 3.5.dp.toPx(), c)
            drawCircle(FieldIdColors.HeroDot, 3.5.dp.toPx(), c + Offset(33.dp.toPx(), -23.dp.toPx()))
            drawCircle(FieldIdColors.HeroDot, 2.5.dp.toPx(), c + Offset(-21.dp.toPx(), 46.dp.toPx()))
        }
        Column(Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun InitialsTile(name: String, size: Dp, color: Color, style: TextStyle, radius: Dp = 13.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(radius)).background(color).clearAndSetSemantics {},
        contentAlignment = Alignment.Center) {
        Text(initials(name), style = style, color = FieldIdColors.Forest)
    }
}

fun initials(name: String) =
    name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.take(2).joinToString("") { it.take(1).uppercase() }

fun SyncStatus.label() = when (this) {
    SyncStatus.DRAFT -> "Draft"
    SyncStatus.PENDING -> "Waiting"
    SyncStatus.SYNCED -> "Synced"
    SyncStatus.FAILED -> "Needs attention"
}

/** (background, foreground) of a status. */
fun SyncStatus.colors() = when (this) {
    SyncStatus.DRAFT -> FieldIdColors.Draft
    SyncStatus.PENDING -> FieldIdColors.Waiting
    SyncStatus.SYNCED -> FieldIdColors.Synced
    SyncStatus.FAILED -> FieldIdColors.Attention
}

fun SyncStatus.icon() = when (this) {
    SyncStatus.DRAFT -> Icons.Filled.Edit
    SyncStatus.PENDING -> Icons.Filled.Refresh
    SyncStatus.SYNCED -> Icons.Filled.Check
    SyncStatus.FAILED -> Icons.Filled.Warning
}

@Composable
fun StatusBadge(status: SyncStatus) {
    val (background, foreground) = status.colors()
    Row(
        Modifier.clip(CircleShape).background(background).padding(start = 10.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(status.icon(), null, Modifier.size(12.dp), tint = foreground)
        Text(status.label(), Modifier.padding(start = 6.dp), color = foreground, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, icon: ImageVector? = null, enabled: Boolean = true,
                  modifier: Modifier = Modifier.fillMaxWidth()) {
    Button(onClick, modifier.heightIn(min = 50.dp), enabled = enabled,
        contentPadding = PaddingValues(horizontal = 21.dp, vertical = 8.dp)) {
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
        icon?.let { Icon(it, null, Modifier.size(18.dp)) }
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier.fillMaxWidth()) {
    OutlinedButton(
        onClick, modifier.heightIn(min = 50.dp),
        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = FieldIdColors.Ink),
        border = BorderStroke(1.dp, FieldIdColors.Line),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
    ) { Text(text, style = MaterialTheme.typography.labelLarge) }
}

/** White bar pinned to the bottom with a top divider, as in the design. */
@Composable
fun BottomBar(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Color.White)) {
        HorizontalDivider(color = FieldIdColors.Line)
        // Stays above the keyboard so the primary action remains reachable.
        Column(Modifier.windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
            .padding(horizontal = 24.dp, vertical = 13.dp), content = content)
    }
}

/** Label/value rows separated by dividers inside one panel. */
@Composable
fun DetailFields(rows: List<Pair<String, String>>) {
    Column(Modifier.fillMaxWidth().panel().padding(horizontal = 16.dp)) {
        rows.forEachIndexed { i, (label, value) ->
            if (i > 0) HorizontalDivider(color = FieldIdColors.Line)
            Column(Modifier.padding(vertical = 9.dp)) {
                Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, Modifier.padding(top = 2.dp), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

private val dayFormat = DateTimeFormatter.ofPattern("d MMM yyyy")
private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

fun formatDate(date: LocalDate): String = dayFormat.format(date)

fun formatTimestamp(instant: Instant): String {
    val local = instant.atZone(ZoneId.systemDefault())
    return "${dayFormat.format(local)}, ${timeFormat.format(local)}"
}

/** "Today, 09:38", "Yesterday" or "4 Feb 2027". */
fun formatUpdated(instant: Instant, zone: ZoneId = ZoneId.systemDefault(), today: LocalDate = LocalDate.now(zone)): String {
    val time = instant.atZone(zone)
    return when (time.toLocalDate()) {
        today -> "Today, " + timeFormat.format(time)
        today.minusDays(1) -> "Yesterday"
        else -> dayFormat.format(time)
    }
}
