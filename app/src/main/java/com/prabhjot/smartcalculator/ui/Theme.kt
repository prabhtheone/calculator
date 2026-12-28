package com.prabhjot.smartcalculator.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.prabhjot.smartcalculator.data.AppTheme

object CalcColors {
    // Charcoal + orange identity.
    val Orange = Color(0xFFF57C00)
    val OrangeBright = Color(0xFFFF8F00)
    val Red = Color(0xFFE91E3C) // AC only: clearly destructive
    val DarkBg = Color(0xFF121218)
    val DarkSurface = Color(0xFF1E1E26)
    val DarkButton = Color(0xFF2A2A35)
    val LightBg = Color(0xFFF7F3F0)
    val LightSurface = Color(0xFFF3ECE6)
    val LightButton = Color(0xFFE8DCD2)
}

@Composable
fun SmartCalculatorTheme(theme: AppTheme, fontScale: Float, content: @Composable () -> Unit) {
    val colors = when (theme) {
        AppTheme.DARK -> darkColorScheme(
            primary = CalcColors.Orange,
            background = CalcColors.DarkBg,
            surface = CalcColors.DarkSurface,
            onBackground = Color.White,
            onSurface = Color.White
        )
        AppTheme.LIGHT -> lightColorScheme(
            primary = CalcColors.Orange,
            background = CalcColors.LightBg,
            surface = CalcColors.LightSurface,
            onBackground = Color(0xFF16161C),
            onSurface = Color(0xFF16161C)
        )
    }
    val base = Typography()
    fun scaled(style: TextStyle): TextStyle =
        style.copy(fontSize = (style.fontSize.value * fontScale).sp)
    val typography = Typography(
        displayLarge = scaled(base.displayLarge),
        headlineLarge = scaled(base.headlineLarge),
        headlineMedium = scaled(base.headlineMedium),
        titleLarge = scaled(base.titleLarge),
        titleMedium = scaled(base.titleMedium),
        bodyLarge = scaled(base.bodyLarge),
        bodyMedium = scaled(base.bodyMedium),
        labelLarge = scaled(base.labelLarge)
    )
    MaterialTheme(colorScheme = colors, typography = typography, content = content)
}
