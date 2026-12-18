package com.saneenkp.fieldlog.ui.today

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
internal fun EmptyDay() {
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
