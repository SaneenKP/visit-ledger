package com.saneenkp.fieldlog.ui.theme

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
    primary = Color(0xFF1856C9), onPrimary = Color.White,
    primaryContainer = Color(0xFFE3EDFF), onPrimaryContainer = Color(0xFF123F98),
    secondaryContainer = Color(0xFFFFF0AB), onSecondaryContainer = Color(0xFF664D00),
    tertiaryContainer = Color(0xFFD4F5DF), onTertiaryContainer = Color(0xFF075D31),
    errorContainer = Color(0xFFFFE2E2), onErrorContainer = Color(0xFF9E1B22),
    surfaceContainerLowest = Color.White,
    surface = Color(0xFFF5F7FC), onSurface = Color(0xFF12203A),
    onSurfaceVariant = Color(0xFF52617A), outline = Color(0xFF75819A),
    outlineVariant = Color(0xFFD9E1EF), surfaceContainerHigh = Color(0xFFEAF0FB)
)
private val dark = darkColorScheme(
    primary = Color(0xFF9BC1FF), onPrimary = Color(0xFF002E6F),
    primaryContainer = Color(0xFF1B3969), onPrimaryContainer = Color(0xFFD6E6FF),
    secondaryContainer = Color(0xFF493B05), onSecondaryContainer = Color(0xFFFFE064),
    tertiaryContainer = Color(0xFF0B4029), onTertiaryContainer = Color(0xFF86EDAC),
    errorContainer = Color(0xFF571D26), onErrorContainer = Color(0xFFFFABAE),
    surfaceContainerLowest = Color(0xFF172338),
    surface = Color(0xFF0D1421), onSurface = Color(0xFFE9F0FF),
    onSurfaceVariant = Color(0xFFB6C5DF), outline = Color(0xFF889BB9),
    outlineVariant = Color(0xFF30405C), surfaceContainerHigh = Color(0xFF202E44)
)

@Composable
fun VisitLedgerTheme(content: @Composable () -> Unit) {
    val font = FontFamily(Font(Res.font.inter))
    fun style(size: Int, height: Int, weight: FontWeight = FontWeight.Normal) =
        TextStyle(fontFamily = font, fontSize = size.sp, lineHeight = height.sp, fontWeight = weight)

    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) dark else light,
        typography = Typography(
            headlineLarge = style(30, 38, FontWeight.Bold),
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
