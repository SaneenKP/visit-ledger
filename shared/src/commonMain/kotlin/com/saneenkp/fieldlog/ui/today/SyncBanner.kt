package com.saneenkp.fieldlog.ui.today

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.saneenkp.fieldlog.model.Day

@Composable
internal fun SyncBanner(day: Day?, online: Boolean, readError: Boolean) {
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
}
