package com.mohamedmbg.fieldid.ui.enrollment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.ui.components.*
import com.mohamedmbg.fieldid.ui.theme.FieldIdColors
import java.time.LocalDate

@Composable
fun ReviewScreen(
    state: EnrollmentFormState,
    onBack: () -> Unit,
    onConfirm: () -> Unit,
    onSaved: () -> Unit,
    onClose: () -> Unit = onBack,
) {
    LaunchedEffect(state.saved) { if (state.saved) onSaved() }
    BackHandler(enabled = state.saving) {} // stay on this screen until the save finishes

    Scaffold(
        topBar = {
            BackTopBar("Enrollment", { if (!state.saving) onBack() }) {
                IconButton(onClick = onClose, enabled = !state.saving) { Icon(Icons.Filled.Close, "Close") }
            }
        },
        bottomBar = {
            BottomBar {
                if (state.saveFailed) {
                    Text("Could not save. Try again.",
                        Modifier.padding(bottom = 8.dp).semantics { liveRegion = LiveRegionMode.Polite },
                        color = FieldIdColors.Danger, style = MaterialTheme.typography.labelMedium)
                }
                PrimaryButton(if (state.saving) "Saving…" else "Save to device", onConfirm, Icons.Filled.Check,
                    enabled = !state.saving)
            }
        },
    ) { insets ->
        val d = state.draft
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            EnrollmentProgress(step = 2)
            ScreenHeading("Review enrollment", "Check the details before saving this record.",
                MaterialTheme.typography.headlineMedium)

            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(21.dp)).background(FieldIdColors.Forest).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InitialsTile(d.fullName, 57.dp, FieldIdColors.Lime, MaterialTheme.typography.titleMedium, radius = 16.dp)
                Column(Modifier.padding(start = 16.dp)) {
                    Text(d.fullName.trim(), color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text("Fictional enrollment", color = FieldIdColors.HeroText, style = MaterialTheme.typography.bodyMedium)
                }
            }

            SectionTitle("Enrollment details") {
                TextButton(onClick = onBack, enabled = !state.saving) {
                    Text("Edit", color = FieldIdColors.Moss, style = MaterialTheme.typography.labelLarge)
                }
            }
            DetailFields(listOf(
                "Date of birth" to d.dateOfBirth.trim().let { dob ->
                    if (dob.isEmpty()) "Not provided" else runCatching { formatDate(LocalDate.parse(dob)) }.getOrDefault(dob)
                },
                "Document type" to d.documentType?.label().orEmpty(),
                "Document reference" to d.documentReference.trim(),
            ))

            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(FieldIdColors.Mint).padding(18.dp)) {
                Icon(Icons.Filled.Lock, null, Modifier.size(18.dp), tint = FieldIdColors.Forest)
                Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Saved on this device first", style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = MaterialTheme.typography.titleMedium.fontWeight))
                    Text("Sync runs when you request it from Records or Record details.",
                        style = MaterialTheme.typography.bodyMedium, color = FieldIdColors.InkMuted)
                }
            }
        }
    }
}
