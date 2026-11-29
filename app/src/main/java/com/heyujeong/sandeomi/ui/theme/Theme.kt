package com.heyujeong.sandeomi.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE7FF),
    onPrimaryContainer = Color(0xFF0B2A6F),
    secondary = Color(0xFF1E9E55),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD5F7E3),
    onSecondaryContainer = Color(0xFF063D20),
    tertiary = Color(0xFFB7791F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEFC2),
    onTertiaryContainer = Color(0xFF4A3000),
    background = Color(0xFFF6F9FF),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8EEF9),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFF9CA3AF),
    outlineVariant = Color(0xFFD7DFEC),
    error = Color(0xFFDC2626),
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB4FF),
    onPrimary = Color(0xFF0B2A6F),
    primaryContainer = Color(0xFF1E40AF),
    onPrimaryContainer = Color(0xFFDCE7FF),
    secondary = Color(0xFF5BE49B),
    onSecondary = Color(0xFF063D20),
    secondaryContainer = Color(0xFF0F5A32),
    onSecondaryContainer = Color(0xFFD5F7E3),
    tertiary = Color(0xFFFFD66B),
    onTertiary = Color(0xFF3F2A00),
    tertiaryContainer = Color(0xFF5B3F00),
    onTertiaryContainer = Color(0xFFFFEFC2),
    background = Color(0xFF0E1525),
    onBackground = Color(0xFFE5E7EB),
    surface = Color(0xFF16203A),
    onSurface = Color(0xFFE5E7EB),
    surfaceVariant = Color(0xFF22304F),
    onSurfaceVariant = Color(0xFFB8C2D6),
    outline = Color(0xFF6B7A99),
    outlineVariant = Color(0xFF2C3B5E),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

/** 브랜드 색을 유지하기 위해 동적 색상(배경화면 기반)은 사용하지 않는다. */
@Composable
fun SandeomiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        shapes = AppShapes,
        content = content,
    )
}
