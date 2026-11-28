package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppThemeMode(val id: String, val label: String, val subtitle: String) {
    DARK_NAVY("DARK_NAVY", "Deep Navy Fintech", "Signature deep navy & glass charcoal"),
    MIDNIGHT_OLED("MIDNIGHT_OLED", "Midnight OLED", "True obsidian contrast with electric accents"),
    CRISP_LIGHT("CRISP_LIGHT", "Crisp Daylight", "Clean high-contrast light financial workspace");

    companion object {
        fun fromId(id: String): AppThemeMode =
            entries.firstOrNull { it.id == id } ?: DARK_NAVY
    }
}

data class SmartSpendExtendedColors(
    val income: Color,
    val incomeContainer: Color,
    val expense: Color,
    val expenseContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val electricBlue: Color,
    val cardGlass: Color,
    val cardGlassElevated: Color,
    val glassBorder: Color,
    val isDark: Boolean
)

val LocalSmartSpendColors = staticCompositionLocalOf {
    SmartSpendExtendedColors(
        income = EmeraldGreen,
        incomeContainer = EmeraldContainer,
        expense = CoralExpense,
        expenseContainer = CoralContainer,
        warning = AmberWarning,
        warningContainer = AmberContainer,
        electricBlue = ElectricBlue,
        cardGlass = CardGlassSurface,
        cardGlassElevated = CardGlassElevated,
        glassBorder = GlassBorder,
        isDark = true
    )
}

private val DarkNavyColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2B1D54),
    onPrimaryContainer = ElectricPurpleLight,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF172C54),
    onSecondaryContainer = ElectricBlueLight,
    tertiary = EmeraldGreen,
    onTertiary = Color(0xFF04261B),
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldGreenLight,
    background = DeepNavy950,
    onBackground = TextPrimaryDark,
    surface = DeepNavy900,
    onSurface = TextPrimaryDark,
    surfaceVariant = CardGlassSurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = GlassBorder,
    outlineVariant = SubtleDivider,
    error = CoralExpense,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = CoralExpenseLight
)

private val MidnightOledColorScheme = darkColorScheme(
    primary = ElectricPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF26184D),
    onPrimaryContainer = ElectricPurpleLight,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF132547),
    onSecondaryContainer = ElectricBlueLight,
    tertiary = EmeraldGreen,
    onTertiary = Color(0xFF04261B),
    tertiaryContainer = Color(0xFF05382A),
    onTertiaryContainer = EmeraldGreenLight,
    background = OledBlack,
    onBackground = TextPrimaryDark,
    surface = OledSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = OledCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = OledBorder,
    outlineVariant = Color(0xFF162032),
    error = CoralExpense,
    onError = Color.White,
    errorContainer = CoralContainer,
    onErrorContainer = CoralExpenseLight
)

private val CrispLightColorScheme = lightColorScheme(
    primary = ElectricPurpleDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = ElectricPurpleDark,
    secondary = ElectricBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF1D4ED8),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD1FAE5),
    onTertiaryContainer = Color(0xFF065F46),
    background = LightCanvas,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightBorder,
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFE11D48),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF9F1239)
)

val SmartSpendShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartSpendTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK_NAVY,
    content: @Composable () -> Unit
) {
    val isDark = themeMode != AppThemeMode.CRISP_LIGHT
    val colorScheme = when (themeMode) {
        AppThemeMode.DARK_NAVY -> DarkNavyColorScheme
        AppThemeMode.MIDNIGHT_OLED -> MidnightOledColorScheme
        AppThemeMode.CRISP_LIGHT -> CrispLightColorScheme
    }

    val extendedColors = when (themeMode) {
        AppThemeMode.DARK_NAVY -> SmartSpendExtendedColors(
            income = EmeraldGreen,
            incomeContainer = EmeraldContainer,
            expense = CoralExpense,
            expenseContainer = CoralContainer,
            warning = AmberWarning,
            warningContainer = AmberContainer,
            electricBlue = ElectricBlue,
            cardGlass = CardGlassSurface,
            cardGlassElevated = CardGlassElevated,
            glassBorder = GlassBorder,
            isDark = true
        )
        AppThemeMode.MIDNIGHT_OLED -> SmartSpendExtendedColors(
            income = EmeraldGreen,
            incomeContainer = Color(0xFF05382A),
            expense = CoralExpense,
            expenseContainer = CoralContainer,
            warning = AmberWarning,
            warningContainer = AmberContainer,
            electricBlue = ElectricBlue,
            cardGlass = OledCard,
            cardGlassElevated = Color(0xFF182235),
            glassBorder = OledBorder,
            isDark = true
        )
        AppThemeMode.CRISP_LIGHT -> SmartSpendExtendedColors(
            income = Color(0xFF059669),
            incomeContainer = Color(0xFFD1FAE5),
            expense = Color(0xFFE11D48),
            expenseContainer = Color(0xFFFFE4E6),
            warning = Color(0xFFD97706),
            warningContainer = Color(0xFFFEF3C7),
            electricBlue = Color(0xFF2563EB),
            cardGlass = LightSurface,
            cardGlassElevated = Color(0xFFF8FAFC),
            glassBorder = LightBorder,
            isDark = false
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !isDark
                    isAppearanceLightNavigationBars = !isDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalSmartSpendColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SmartSpendTypography,
            shapes = SmartSpendShapes,
            content = content
        )
    }
}
