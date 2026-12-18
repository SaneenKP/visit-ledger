package com.saneenkp.fieldlog.ui.form

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.saneenkp.fieldlog.model.Outcome
import com.saneenkp.fieldlog.model.VisitDraft
import com.saneenkp.fieldlog.ui.components.ActionButton

private val draftSaver = listSaver<VisitDraft, String>(
    save = { listOf(it.shop, it.outcome?.name.orEmpty(), it.note) },
    restore = { (shop, choice, note) ->
        VisitDraft(shop, Outcome.entries.find { it.name == choice }, note)
    }
)

@Composable
fun VisitFormScreen(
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
    var draft by rememberSaveable(stateSaver = draftSaver) { mutableStateOf(VisitDraft()) }
    var discard by rememberSaveable { mutableStateOf(false) }
    val back = {
        if (!saving) {
            if (draft.hasInput || photo != null) discard = true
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
            OutlinedTextField(
                value = draft.shop,
                onValueChange = { draft = draft.withShop(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Shop name") }, singleLine = true, enabled = !saving,
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next))
            Spacer(Modifier.height(20.dp))
            OutcomeSelector(draft.outcome, enabled = !saving) {
                draft = draft.copy(outcome = it)
            }
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = draft.note,
                onValueChange = { draft = draft.withNote(it) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Note (optional)") }, minLines = 3, maxLines = 6, enabled = !saving,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(12.dp), supportingText = { Text("${draft.note.length}/${VisitDraft.MAX_NOTE}") })
            Spacer(Modifier.height(12.dp))
            if (photo == null) {
                OutlinedButton(
                    onClick = capture,
                    enabled = !saving,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Add shopfront photo") }
            } else {
                preview(photo)
                TextButton(onClick = remove, enabled = !saving) { Text("Remove photo") }
            }
        }
        if (error != null) Text(error, color = colorScheme.error, style = typography.bodyMedium)
        ActionButton(if (saving) "Saving…" else "Save visit", {
            draft.outcome?.let { save(draft.shop.trim(), it, draft.note.trim()) }
        }, enabled = !saving && draft.canSave)
    }
}
