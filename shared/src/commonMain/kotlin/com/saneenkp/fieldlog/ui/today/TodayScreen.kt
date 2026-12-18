package com.saneenkp.fieldlog.ui.today

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saneenkp.fieldlog.model.Day
import com.saneenkp.fieldlog.ui.components.ActionButton

@Composable
fun TodayScreen(
    day: Day?,
    online: Boolean,
    readError: Boolean,
    time: (Long) -> String,
    onAdd: () -> Unit,
    reload: () -> Unit,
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
        SyncBanner(day, online, readError)
        if (readError) {
            Text("Couldn’t load visits.", color = colorScheme.error)
            TextButton(onClick = reload) { Text("Try again") }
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
                            VisitRow(visit, time(visit.createdAt), thumbnail)
                        }
                    }
                }
            }
        }
        ActionButton("Log visit", onAdd, plus = true)
    }
}
