package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Deep Navy & Charcoal Fintech Palette
val DeepNavy950 = Color(0xFF070B16)
val DeepNavy900 = Color(0xFF0B1120)
val CharcoalSurface = Color(0xFF111827)
val CardGlassSurface = Color(0xFF162033)
val CardGlassElevated = Color(0xFF1D2940)
val GlassBorder = Color(0xFF283654)
val SubtleDivider = Color(0xFF1F2B44)

// Midnight OLED Palette
val OledBlack = Color(0xFF03050A)
val OledSurface = Color(0xFF0B0F1A)
val OledCard = Color(0xFF121826)
val OledBorder = Color(0xFF1E293B)

// Electric Accents
val ElectricPurple = Color(0xFF8B5CF6)
val ElectricPurpleLight = Color(0xFFA78BFA)
val ElectricPurpleDark = Color(0xFF6D28D9)
val ElectricBlue = Color(0xFF3B82F6)
val ElectricBlueLight = Color(0xFF60A5FA)
val EmeraldGreen = Color(0xFF10B981)
val EmeraldGreenLight = Color(0xFF34D399)
val EmeraldContainer = Color(0xFF064E3B)

// Semantic Status Colors
val CoralExpense = Color(0xFFF43F5E)
val CoralExpenseLight = Color(0xFFFB7185)
val CoralContainer = Color(0xFF4C0519)
val AmberWarning = Color(0xFFF59E0B)
val AmberWarningLight = Color(0xFFFBBF24)
val AmberContainer = Color(0xFF451A03)

// Text Colors (Dark)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)
val TextMutedDark = Color(0xFF64748B)

// Crisp Light Fintech Palette (Optional Theme Preference)
val LightCanvas = Color(0xFFF4F6FB)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFE9EEF7)
val LightBorder = Color(0xFFD5DFEE)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF475569)

// Category Chart Palette (Distinct, Vibrant & Accessible)
val CategoryColors = mapOf(
    "Food" to Color(0xFFF59E0B),
    "Shopping" to Color(0xFF8B5CF6),
    "Transport" to Color(0xFF3B82F6),
    "Entertainment" to Color(0xFFEC4899),
    "Bills" to Color(0xFF06B6D4),
    "Health" to Color(0xFF10B981),
    "Education" to Color(0xFF6366F1),
    "Salary" to Color(0xFF10B981),
    "Freelance" to Color(0xFF34D399),
    "Investment" to Color(0xFF2DD4BF),
    "Other" to Color(0xFF94A3B8)
)

fun categoryColorFor(category: String): Color =
    CategoryColors[category] ?: Color(0xFF8B5CF6)
