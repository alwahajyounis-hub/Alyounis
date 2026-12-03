package com.restoration.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// الألوان الأساسية والمساندة
val NavyPrimaryLight = Color(0xFF0F2342)      // أزرق كحلي عميق
val NavyPrimaryDark = Color(0xFF162B4D)
val DeepGreenLight = Color(0xFF0F3D33)        // أخضر داكن هندسي
val DeepGreenDark = Color(0xFF144A3E)

// اللمسات المعدنية (الذهبي والبرونزي)
val MetallicGoldLight = Color(0xFFC59B27)     // ذهبي معدني
val MetallicGoldDark = Color(0xFFD4AF37)
val MetallicBronzeLight = Color(0xFF8C5D34)   // برونزي أغمق قليلاً لتباين أفضل في الوضع الفاتح
val MetallicBronzeDark = Color(0xFFB8824F)

private val LightColorScheme = lightColorScheme(
    primary = MetallicGoldLight,
    onPrimary = Color(0xFF0F172A),
    primaryContainer = NavyPrimaryLight,
    onPrimaryContainer = Color.White,
    secondary = MetallicBronzeLight,
    onSecondary = Color.White,
    secondaryContainer = DeepGreenLight,
    onSecondaryContainer = Color.White,
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF0F172A),
    surface = Color.White,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF1F6),
    onSurfaceVariant = Color(0xFF475569),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF7F8FA),
    surfaceContainer = Color(0xFFF1F4F8),
    surfaceContainerHigh = Color(0xFFEAEFF5),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    outline = MetallicBronzeLight.copy(alpha = 0.45f)
)

private val DarkColorScheme = darkColorScheme(
    primary = MetallicGoldDark,
    onPrimary = Color(0xFF0B111A),
    primaryContainer = NavyPrimaryDark,
    onPrimaryContainer = Color(0xFFF8FAFC),
    secondary = MetallicBronzeDark,
    onSecondary = Color(0xFF0B111A),
    secondaryContainer = DeepGreenDark,
    onSecondaryContainer = Color(0xFFF8FAFC),
    background = Color(0xFF0B111A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF131C29),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1C2738),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF080D14),
    surfaceContainerLow = Color(0xFF101824),
    surfaceContainer = Color(0xFF151F2E),
    surfaceContainerHigh = Color(0xFF1C2738),
    surfaceContainerHighest = Color(0xFF243146),
    outline = MetallicBronzeDark.copy(alpha = 0.5f)
)

private val AppTypography = Typography()

@Composable
fun RestorationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
