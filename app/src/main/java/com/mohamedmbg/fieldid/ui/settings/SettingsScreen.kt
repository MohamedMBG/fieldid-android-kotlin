package com.mohamedmbg.fieldid.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.BuildConfig
import com.mohamedmbg.fieldid.ui.components.BackTopBar
import com.mohamedmbg.fieldid.ui.components.ScreenHeading
import com.mohamedmbg.fieldid.ui.components.SectionTitle
import com.mohamedmbg.fieldid.ui.records.DemoResetState

@Composable
fun SettingsScreen(reset: DemoResetState, onReset: () -> Unit, onBack: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val resetting = reset == DemoResetState.RUNNING
    var confirming by rememberSaveable { mutableStateOf(false) }
    BackHandler(enabled = resetting) {}

    Scaffold(topBar = { BackTopBar("Settings", { if (!resetting) onBack() }) }) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ScreenHeading("About FieldID", "Version ${BuildConfig.VERSION_NAME}")
            SectionTitle("Privacy")
            Text("Use fictional details only. Records are saved on this device. The simulated server runs inside the app.")
            SectionTitle("Architecture")
            Text("Compose screens observe ViewModel state. A repository reads and writes Room and manages simulated sync.")
            OutlinedButton(onClick = { uriHandler.openUri("https://github.com/MohamedMBG/fieldid-android-kotlin") }) {
                Text("View project on GitHub")
            }
            SectionTitle("Demo data")
            Text("Restore the sample records and reset the simulated server to Online.")
            OutlinedButton(onClick = { confirming = true }, enabled = !resetting) {
                Text("Reset demo data")
            }
            val message = when (reset) {
                DemoResetState.IDLE -> null
                DemoResetState.RUNNING -> "Resetting demo data…"
                DemoResetState.COMPLETE -> "Demo data restored."
                DemoResetState.FAILED -> "Could not reset demo data. Try again."
            }
            if (message != null) {
                Text(message, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                    color = if (reset == DemoResetState.FAILED) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface)
            }
        }
    }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text("Reset demo data?") },
            text = { Text("This removes all local enrollments and restores the four sample records.") },
            confirmButton = { TextButton(onClick = { confirming = false; onReset() }) { Text("Reset") } },
            dismissButton = { TextButton(onClick = { confirming = false }) { Text("Cancel") } },
        )
    }
}
