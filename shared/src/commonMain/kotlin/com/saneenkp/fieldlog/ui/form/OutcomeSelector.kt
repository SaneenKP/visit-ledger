package com.saneenkp.fieldlog.ui.form

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.saneenkp.fieldlog.model.Outcome

@Composable
internal fun OutcomeSelector(choice: Outcome?, enabled: Boolean, onSelect: (Outcome) -> Unit) {
    Text("Outcome", style = typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Outcome.entries.forEach { outcome ->
            val selected = choice == outcome
            val background by animateColorAsState(
                if (selected) colorScheme.primaryContainer else colorScheme.surface,
                animationSpec = tween(140), label = "Outcome selection"
            )
            Surface(shape = RoundedCornerShape(12.dp), color = background,
                contentColor = if (selected) colorScheme.onPrimaryContainer else colorScheme.onSurface) {
                Row(Modifier.fillMaxWidth().selectable(selected, enabled = enabled, role = Role.RadioButton,
                    onClick = { onSelect(outcome) }).heightIn(min = 48.dp).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(outcome.label)
                }
            }
        }
    }
}
