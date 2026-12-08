// =====================================================================================
// EnrollmentFormScreen.kt
//
// Jetpack Compose UI for the "New enrollment" form, styled after the FieldID design file.
// The user types a full name, an optional date of birth (picked from a calendar), chooses
// a document type and enters a fictional document reference, then taps "Review enrollment".
//
// The screen is stateless: everything comes from `EnrollmentFormState` (EnrollmentViewModel)
// and every action goes back up through callbacks. Only purely visual state lives here
// (discard dialog, date picker, document type menu).
// =====================================================================================
package com.mohamedmbg.fieldid.ui.enrollment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mohamedmbg.fieldid.domain.*
import com.mohamedmbg.fieldid.ui.components.*
import com.mohamedmbg.fieldid.ui.theme.FieldIdColors
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException

@Composable
fun EnrollmentFormScreen(
    state: EnrollmentFormState,
    // Receives a function that transforms the latest draft, so edits never overwrite each other.
    onEdit: ((EnrollmentDraft) -> EnrollmentDraft) -> Unit,
    onReview: () -> Unit,
    onDiscard: () -> Unit,
) {
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    // Leaving an untouched form needs no confirmation.
    val leave: () -> Unit = { if (state.dirty) confirmDiscard = true else onDiscard() }
    BackHandler(onBack = leave)

    Scaffold(
        topBar = {
            BackTopBar("Enrollment", leave) { IconButton(onClick = leave) { Icon(Icons.Filled.Close, "Close") } }
        },
        bottomBar = {
            BottomBar { PrimaryButton("Review enrollment", onReview, Icons.AutoMirrored.Filled.ArrowForward) }
        },
    ) { insets ->
        // Errors only appear after the first review attempt, not while the user is typing.
        val errors = if (state.showErrors) state.errors else emptyMap()
        val draft = state.draft
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EnrollmentProgress(step = 1)
            ScreenHeading(if (state.editing) "Edit enrollment" else "New enrollment",
                "Use fictional details for this demo.", MaterialTheme.typography.headlineMedium)

            SectionTitle("Personal details", Icons.Filled.Person)
            LabeledField("Full name", errors[DraftField.FULL_NAME]?.message(DraftField.FULL_NAME)) { isError ->
                FormTextField(draft.fullName, { v -> onEdit { it.copy(fullName = v) } },
                    "Full name", "e.g. Fable Aster", isError)
            }
            LabeledField("Date of birth (optional)", errors[DraftField.DATE_OF_BIRTH]?.message(DraftField.DATE_OF_BIRTH)) {
                DateField(draft.dateOfBirth, it) { v -> onEdit { d -> d.copy(dateOfBirth = v) } }
            }

            HorizontalDivider(color = FieldIdColors.Line)

            SectionTitle("Document details", Icons.Filled.AccountBox)
            LabeledField("Document type", errors[DraftField.DOCUMENT_TYPE]?.message(DraftField.DOCUMENT_TYPE)) {
                DocumentTypeField(draft.documentType, it) { type -> onEdit { d -> d.copy(documentType = type) } }
            }
            LabeledField(
                "Document reference",
                errors[DraftField.DOCUMENT_REFERENCE]?.message(DraftField.DOCUMENT_REFERENCE),
                helper = "Use a fictional reference.",
            ) { isError ->
                FormTextField(draft.documentReference, { v -> onEdit { it.copy(documentReference = v) } },
                    "Document reference", "e.g. DEMO-ID-042", isError)
            }
        }
    }

    if (confirmDiscard) DiscardDialog(onKeep = { confirmDiscard = false }, onDiscard = { confirmDiscard = false; onDiscard() })
}

/** Two-step "Details / Review" progress bar shown above the form and the review. */
@Composable
internal fun EnrollmentProgress(step: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        listOf("Details", "Review").forEachIndexed { i, label ->
            val current = i + 1 == step
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = if (current) FieldIdColors.Forest else FieldIdColors.InkMuted)
                val bar = when {
                    current -> FieldIdColors.Moss
                    i + 1 < step -> FieldIdColors.MossLight
                    else -> FieldIdColors.Line
                }
                Box(Modifier.fillMaxWidth().height(4.dp).clip(CircleShape).background(bar))
            }
        }
    }
}

/** Label above the input and an error or helper line below it, as in the design. */
@Composable
private fun LabeledField(label: String, error: String?, helper: String? = null, input: @Composable (Boolean) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, Modifier.clearAndSetSemantics {}, style = MaterialTheme.typography.labelMedium,
            color = if (error != null) FieldIdColors.Danger else FieldIdColors.Ink)
        input(error != null)
        (error ?: helper)?.let {
            Text(it, Modifier.padding(start = 1.dp).semantics {
                if (error != null) liveRegion = LiveRegionMode.Polite
            }, style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = if (error != null) MaterialTheme.typography.labelSmall.fontWeight else null),
                color = if (error != null) FieldIdColors.Danger else FieldIdColors.InkMuted)
        }
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    unfocusedContainerColor = Color.White, focusedContainerColor = Color.White, errorContainerColor = Color.White,
    disabledContainerColor = Color.White, unfocusedBorderColor = FieldIdColors.Line,
    disabledBorderColor = FieldIdColors.Line, disabledTextColor = FieldIdColors.Ink,
    disabledPlaceholderColor = FieldIdColors.InkMuted, disabledTrailingIconColor = FieldIdColors.InkMuted,
    unfocusedPlaceholderColor = FieldIdColors.InkMuted, focusedPlaceholderColor = FieldIdColors.InkMuted,
)

private val FieldShape = RoundedCornerShape(14.dp)

@Composable
private fun ErrorIcon() = Icon(Icons.Filled.Warning, null, Modifier.size(18.dp), tint = FieldIdColors.Danger)

@Composable
private fun FormTextField(value: String, onChange: (String) -> Unit, label: String, placeholder: String, isError: Boolean) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true, isError = isError,
        placeholder = { Text(placeholder) },
        trailingIcon = if (isError) { { ErrorIcon() } } else null,
        shape = FieldShape, colors = fieldColors(),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = label },
    )
}

/** Read-only field that opens a date picker; the draft keeps the ISO text the validator expects. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateField(iso: String, isError: Boolean, onChange: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf(false) }
    val date = try { LocalDate.parse(iso.trim()) } catch (e: DateTimeParseException) { null }
    Box {
        OutlinedTextField(
            value = date?.let(::formatDate) ?: iso, onValueChange = {}, enabled = false, singleLine = true,
            isError = isError, placeholder = { Text("Choose a date") },
            trailingIcon = { if (isError) ErrorIcon() else Icon(Icons.Filled.DateRange, null, Modifier.size(18.dp)) },
            shape = FieldShape, colors = fieldColors(), modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
        )
        Box(Modifier.matchParentSize().clip(FieldShape)
            .clickable(onClickLabel = "Choose date of birth", role = Role.Button) { open = true }
            .semantics {
                contentDescription = "Date of birth, optional"
                stateDescription = date?.let(::formatDate) ?: "No date selected"
            })
    }
    if (open) {
        val picker = rememberDatePickerState(
            initialSelectedDateMillis = date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
            // A date of birth cannot be in the future; the validator still checks typed values.
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) =
                    !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate().isAfter(LocalDate.now())
                override fun isSelectableYear(year: Int) = year <= LocalDate.now().year
            },
        )
        DatePickerDialog(
            onDismissRequest = { open = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let {
                        onChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    open = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { onChange(""); open = false }) { Text("Clear") } },
        ) { DatePicker(picker) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DocumentTypeField(selected: DocumentType?, isError: Boolean, onSelect: (DocumentType) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected?.label().orEmpty(), onValueChange = {}, readOnly = true, singleLine = true,
            isError = isError, placeholder = { Text("Choose a document type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            shape = FieldShape, colors = fieldColors(),
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth()
                .semantics { contentDescription = "Document type" },
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }, containerColor = Color.White) {
            DocumentType.entries.forEach { type ->
                DropdownMenuItem(text = { Text(type.label()) }, onClick = { onSelect(type); expanded = false })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DiscardDialog(onKeep: () -> Unit, onDiscard: () -> Unit) {
    BasicAlertDialog(onDismissRequest = onKeep) {
        Surface(shape = RoundedCornerShape(28.dp), color = FieldIdColors.Canvas) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(FieldIdColors.DangerSoft),
                    contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Warning, null, Modifier.size(20.dp), tint = FieldIdColors.Danger)
                }
                Text("Discard enrollment?", Modifier.padding(top = 14.dp), style = MaterialTheme.typography.titleLarge)
                Text("The information you entered will be lost.", Modifier.padding(top = 12.dp),
                    style = MaterialTheme.typography.bodyLarge, color = FieldIdColors.InkMuted, textAlign = TextAlign.Center)
                Row(Modifier.padding(top = 24.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    SecondaryButton("Keep editing", onKeep, Modifier.weight(1f))
                    Button(onDiscard, Modifier.weight(1f).heightIn(min = 50.dp),
                        colors = ButtonDefaults.buttonColors(FieldIdColors.Danger, Color.White)) {
                        Text("Discard", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

fun DocumentType.label() = when (this) {
    DocumentType.PASSPORT -> "Passport"
    DocumentType.NATIONAL_ID -> "National ID"
}

/** Field-specific wording from the design ("Enter a full name."). */
fun DraftError.message(field: DraftField) = when (this) {
    DraftError.REQUIRED -> when (field) {
        DraftField.FULL_NAME -> "Enter a full name."
        DraftField.DOCUMENT_TYPE -> "Choose a document type."
        DraftField.DOCUMENT_REFERENCE -> "Enter a fictional document reference."
        DraftField.DATE_OF_BIRTH -> "Enter a date of birth."
    }
    DraftError.TOO_LONG -> "Use $MAX_NAME_LENGTH characters or fewer."
    DraftError.INVALID_DATE -> "Use the format YYYY-MM-DD."
    DraftError.FUTURE_DATE -> "Date cannot be in the future."
    DraftError.MISSING_DEMO_PREFIX -> "Start with $DEMO_PREFIX followed by text."
}
