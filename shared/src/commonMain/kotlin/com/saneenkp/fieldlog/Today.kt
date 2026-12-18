package com.saneenkp.fieldlog

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.runtime.key
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun Today(
    day: Day?,
    online: Boolean,
    readError: Boolean,
    time: (Long) -> String,
    onAdd: () -> Unit,
    retry: () -> Unit,
    retrySync: (String) -> Unit,
    thumbnail: @Composable (String) -> Unit
) {
    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Column(Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Today’s visits", style = typography.headlineLarge)
            day?.let {
                val count = it.visits.size
                val visits = if (count == 1) "1 visit" else "$count visits"
                Text("${it.date}  ·  $visits", style = typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant)
            }
        }
        Column(Modifier.fillMaxWidth().animateContentSize(tween(160))) {
            if (!online || (day != null && !readError)) {
                val pending = day?.pending ?: 0
                val background = when {
                    !online -> colorScheme.errorContainer
                    pending > 0 -> colorScheme.secondaryContainer
                    else -> colorScheme.tertiaryContainer
                }
                val status = when {
                    !online -> "Offline · Visits saved on this phone"
                    pending > 0 -> "Online · $pending waiting to sync"
                    day?.visits.isNullOrEmpty() -> "Online"
                    else -> "✓ All visits synced"
                }
                Surface(color = background, shape = RoundedCornerShape(12.dp)) {
                    Text(status, Modifier.fillMaxWidth().padding(16.dp), style = typography.labelMedium)
                }
                Spacer(Modifier.height(12.dp))
            }
        }
        if (readError) {
            Text("Couldn’t load visits.", color = colorScheme.error)
            TextButton(onClick = retry) { Text("Try again") }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when {
                day == null && !readError -> CircularProgressIndicator()
                day == null -> Unit
                day.visits.isEmpty() -> EmptyDay()
                // Reset the scroll anchor only when a new visit leads the list.
                // A sync acknowledgement leaves the first ID and the scroll position intact.
                else -> key(day.visits.first().id) {
                    LazyColumn(
                        Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(day.visits, key = { it.id }) { visit ->
                            VisitRow(visit, time(visit.createdAt), retrySync, thumbnail)
                        }
                    }
                }
            }
        }
        ActionButton("Log visit", onAdd, plus = true)
    }
}

@Composable
private fun VisitRow(
    visit: Visit,
    time: String,
    retrySync: (String) -> Unit,
    thumbnail: @Composable (String) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colorScheme.surfaceContainerLowest,
        contentColor = colorScheme.onSurface,
        border = androidx.compose.foundation.BorderStroke(1.dp, colorScheme.outlineVariant)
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
                if (!visit.synced) {
                    TextButton(onClick = { retrySync(visit.id) }) {
                        Text("Retry sync", style = typography.labelMedium)
                    }
                }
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

@Composable
internal fun ActionButton(label: String, click: () -> Unit, enabled: Boolean = true, plus: Boolean = false) {
    Button(onClick = click, enabled = enabled, shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp).heightIn(min = 56.dp)) {
        if (plus) {
            val ink = LocalContentColor.current
            Canvas(Modifier.size(18.dp)) {
                drawLine(ink, Offset(0f, center.y), Offset(size.width, center.y), 2.dp.toPx(), StrokeCap.Round)
                drawLine(ink, Offset(center.x, 0f), Offset(center.x, size.height), 2.dp.toPx(), StrokeCap.Round)
            }
            Spacer(Modifier.width(12.dp))
        }
        Text(label, style = typography.titleMedium)
    }
}

@Composable
private fun EmptyDay() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val ink = colorScheme.primary
        val wash = colorScheme.primaryContainer
        Canvas(Modifier.size(108.dp)) {
            val unit = size.width / 108
            fun point(x: Int, y: Int) = Offset(x * unit, y * unit)
            val pen = Stroke(2.8f * unit)
            drawCircle(wash)
            drawRect(ink, point(27, 43), Size(54 * unit, 36 * unit), style = pen)
            drawRect(ink, point(59, 55), Size(13 * unit, 24 * unit), style = pen)
            drawRect(ink, point(35, 55), Size(15 * unit, 13 * unit))
            repeat(5) { i ->
                val fill = if (i % 2 == 0) ink else wash
                val left = 19 + i * 14
                drawCircle(fill, 7 * unit, point(left + 7, 42))
                drawRect(fill, point(left, 28), Size(14 * unit, 14 * unit))
                drawArc(ink, 0f, 180f, false, point(left, 35), Size(14 * unit, 14 * unit), style = pen)
            }
            drawLine(ink, point(19, 28), point(89, 28), pen.width)
            drawLine(ink, point(19, 79), point(89, 79), pen.width, StrokeCap.Round)
        }
        Spacer(Modifier.height(20.dp))
        Text("No visits yet", style = typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        Text("Log your first stop, even offline.", color = colorScheme.onSurfaceVariant,
            style = typography.bodyMedium)
    }
}
