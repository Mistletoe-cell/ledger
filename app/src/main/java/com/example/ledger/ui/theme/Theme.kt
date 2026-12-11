package com.example.ledger.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 青绿色系主题：理财增长感。
 * 支出用珊瑚红，收入用青绿，主色深青绿。
 */
private val TealPrimary = Color(0xFF00897B)
private val TealPrimaryDark = Color(0xFF4DB6AC)
private val ExpenseRed = Color(0xFFE53935)
private val IncomeGreen = Color(0xFF43A047)
private val LightBg = Color(0xFFF5F7FA)
private val DarkBg = Color(0xFF121212)
private val LightCard = Color(0xFFFFFFFF)
private val DarkCard = Color(0xFF1E1E1E)

private val LightColors = lightColorScheme(
    primary = TealPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB),
    onPrimaryContainer = Color(0xFF003C33),
    secondary = IncomeGreen,
    error = ExpenseRed,
    background = LightBg,
    onBackground = Color(0xFF1F2937),
    surface = LightCard,
    onSurface = Color(0xFF1F2937),
    surfaceVariant = Color(0xFFF5F5F5),
    outline = Color(0xFFE5E7EB)
)

private val DarkColors = darkColorScheme(
    primary = TealPrimaryDark,
    onPrimary = Color(0xFF003C33),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFB2DFDB),
    secondary = Color(0xFF66BB6A),
    error = Color(0xFFEF5350),
    background = DarkBg,
    onBackground = Color(0xFFE5E7EB),
    surface = DarkCard,
    onSurface = Color(0xFFE5E7EB),
    surfaceVariant = Color(0xFF2A2A2A),
    outline = Color(0xFF333333)
)

@Composable
fun LedgerTheme(
    darkTheme: Boolean = androidx.compose.foundation.isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
