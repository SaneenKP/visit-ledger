package com.saneenkp.fieldlog

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.saneenkp.fieldlog.resources.Res
import com.saneenkp.fieldlog.resources.inter
import org.jetbrains.compose.resources.Font

private val light = lightColorScheme(
    primary = Color(0xFF00644F), onPrimary = Color.White,
    primaryContainer = Color(0xFFD4F3E6), onPrimaryContainer = Color(0xFF004638),
    secondaryContainer = Color(0xFFFFEBC0), onSecondaryContainer = Color(0xFF684500),
    surface = Color(0xFFFAFBF7), onSurface = Color(0xFF18251F),
    onSurfaceVariant = Color(0xFF52615B), outline = Color(0xFF75847D),
    outlineVariant = Color(0xFFD7DFD8), surfaceContainerHigh = Color(0xFFEAF0E9)
)
private val dark = darkColorScheme(
    primary = Color(0xFF81DBBF), onPrimary = Color(0xFF00382B),
    primaryContainer = Color(0xFF124B3E), onPrimaryContainer = Color(0xFFB2F4DE),
    secondaryContainer = Color(0xFF503C15), onSecondaryContainer = Color(0xFFFFDF9A),
    surface = Color(0xFF101713), onSurface = Color(0xFFE5EFE8),
    onSurfaceVariant = Color(0xFFB6C7BE), outline = Color(0xFF899C92),
    outlineVariant = Color(0xFF34443B), surfaceContainerHigh = Color(0xFF26342E)
)

@Composable
fun FieldlogTheme(content: @Composable () -> Unit) {
    val font = FontFamily(Font(Res.font.inter))
    fun style(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
        TextStyle(fontFamily = font, fontSize = size.sp, lineHeight = height.sp, fontWeight = weight)

    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) dark else light,
        typography = Typography(
            headlineLarge = style(34, 42, FontWeight.Bold),
            titleLarge = style(22, 30, FontWeight.Bold),
            titleMedium = style(17, 24, FontWeight.Bold),
            bodyLarge = style(16, 24),
            bodyMedium = style(14, 21),
            bodySmall = style(13, 18),
            labelLarge = style(15, 21, FontWeight.Bold),
            labelMedium = style(13, 18, FontWeight.Bold)
        ),
        content = content
    )
}
