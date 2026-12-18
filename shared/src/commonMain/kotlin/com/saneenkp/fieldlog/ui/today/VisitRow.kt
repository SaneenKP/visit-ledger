package com.saneenkp.fieldlog.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saneenkp.fieldlog.model.Visit

@Composable
internal fun VisitRow(
    visit: Visit,
    time: String,
    thumbnail: @Composable (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surfaceContainerLowest,
        contentColor = colorScheme.onSurface,
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(visit.shop, style = typography.titleMedium)
                    Text(visit.outcome.label, style = typography.bodyMedium, color = colorScheme.primary)
                }
                visit.photo?.let { thumbnail(it) }
            }
            if (visit.note.isNotBlank()) {
                Text(visit.note, style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                Text(time, Modifier.padding(end = 8.dp), style = typography.bodySmall,
                    color = colorScheme.onSurfaceVariant)
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (visit.synced) colorScheme.tertiaryContainer else colorScheme.secondaryContainer
                ) {
                    Text(if (visit.synced) "✓ Synced" else "Pending",
                        Modifier.padding(horizontal = 12.dp, vertical = 4.dp), style = typography.labelMedium)
                }
            }
        }
    }
}
