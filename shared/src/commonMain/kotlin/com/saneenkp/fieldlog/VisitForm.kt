package com.saneenkp.fieldlog

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp

@Composable
fun VisitForm(
    saving: Boolean,
    error: String?,
    photo: String?,
    capture: () -> Unit,
    remove: () -> Unit,
    preview: @Composable (String) -> Unit,
    backHandler: @Composable (() -> Unit) -> Unit,
    close: () -> Unit,
    save: (String, Outcome, String) -> Unit
) {
    var shop by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    var choice by rememberSaveable { mutableStateOf<String?>(null) }
    var discard by rememberSaveable { mutableStateOf(false) }
    val back = {
        if (!saving) {
            if (shop.isNotBlank() || note.isNotBlank() || choice != null || photo != null) discard = true
            else close()
        }
    }
    backHandler(back)
    if (discard) {
        AlertDialog(onDismissRequest = { discard = false }, title = { Text("Discard this visit?") },
            text = { Text("Your changes haven’t been saved.") },
            confirmButton = { TextButton(onClick = close) { Text("Discard", color = colorScheme.error) } },
            dismissButton = { TextButton(onClick = { discard = false }) { Text("Keep editing") } })
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 64.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Log a visit", style = typography.titleLarge, modifier = Modifier.weight(1f))
            TextButton(onClick = back, enabled = !saving) { Text("Cancel") }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(shop, { if (it.length <= 100) shop = it }, Modifier.fillMaxWidth(),
                label = { Text("Shop name") }, singleLine = true, enabled = !saving,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next))
            Spacer(Modifier.height(20.dp))
            Text("Outcome", style = typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Outcome.entries.forEach { outcome ->
                    val selected = choice == outcome.name
                    val background by animateColorAsState(
                        if (selected) colorScheme.primaryContainer else colorScheme.surface,
                        animationSpec = tween(140), label = "Outcome selection"
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = background,
                        contentColor = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface) {
                        Row(Modifier.fillMaxWidth().selectable(selected, enabled = !saving, role = Role.RadioButton,
                            onClick = { choice = outcome.name }).heightIn(min = 48.dp).padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(outcome.label)
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(note, { if (it.length <= 500) note = it }, Modifier.fillMaxWidth(),
                label = { Text("Note (optional)") }, minLines = 3, maxLines = 6, enabled = !saving,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(12.dp), supportingText = { Text("${note.length}/500") })
            Spacer(Modifier.height(12.dp))
            if (photo == null) {
                OutlinedButton(onClick = capture, enabled = !saving, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(12.dp)) { Text("Add shopfront photo") }
            } else {
                preview(photo)
                TextButton(onClick = remove, enabled = !saving) { Text("Remove photo") }
            }
        }
        if (error != null) Text(error, color = colorScheme.error, style = typography.bodyMedium)
        ActionButton(if (saving) "Saving…" else "Save visit", {
            choice?.let { save(shop.trim(), Outcome.valueOf(it), note.trim()) }
        }, enabled = !saving && shop.isNotBlank() && choice != null)
    }
}
