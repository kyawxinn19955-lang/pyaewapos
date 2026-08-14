package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Default Purple Palette
val PurplePrimary = Color(0xFF6750A4)
val PurplePrimaryContainer = Color(0xFFEADDFF)
val PurpleOnPrimaryContainer = Color(0xFF21005D)
val PurpleSecondary = Color(0xFF7C4DFF)
val PurpleSurfaceLight = Color(0xFFF8F6FB)
val PurpleSurfaceVariant = Color(0xFFEDE7F6)
val PurpleOutlineLight = Color(0xFFE2DEEC)
val PurplePrimaryDark = Color(0xFFD0BCFF)
val PurplePrimaryContainerDark = Color(0xFF4F378B)

// Ocean Blue Palette
val BluePrimary = Color(0xFF1565C0)
val BluePrimaryContainer = Color(0xFFD0E4FF)
val BlueOnPrimaryContainer = Color(0xFF001D36)
val BlueSecondary = Color(0xFF0288D1)
val BlueSurfaceLight = Color(0xFFF5F9FF)
val BlueSurfaceVariant = Color(0xFFE1EDF9)
val BlueOutlineLight = Color(0xFFCDD9E8)
val BluePrimaryDark = Color(0xFF90CAF9)
val BluePrimaryContainerDark = Color(0xFF0D47A1)

// Emerald Green Palette
val GreenPrimary = Color(0xFF2E7D32)
val GreenPrimaryContainer = Color(0xFFC8E6C9)
val GreenOnPrimaryContainer = Color(0xFF002204)
val GreenSecondary = Color(0xFF00897B)
val GreenSurfaceLight = Color(0xFFF6FAF6)
val GreenSurfaceVariant = Color(0xFFE2EFE2)
val GreenOutlineLight = Color(0xFFD0E2D0)
val GreenPrimaryDark = Color(0xFFA5D6A7)
val GreenPrimaryContainerDark = Color(0xFF1B5E20)

// Sunset Orange Palette
val OrangePrimary = Color(0xFFE65100)
val OrangePrimaryContainer = Color(0xFFFFE0B2)
val OrangeOnPrimaryContainer = Color(0xFF330D00)
val OrangeSecondary = Color(0xFFFF6F00)
val OrangeSurfaceLight = Color(0xFFFFF9F5)
val OrangeSurfaceVariant = Color(0xFFFBECE4)
val OrangeOutlineLight = Color(0xFFEAD6CC)
val OrangePrimaryDark = Color(0xFFFFB74D)
val OrangePrimaryContainerDark = Color(0xFFBF360C)

// Rose Berry Palette
val RosePrimary = Color(0xFFC2185B)
val RosePrimaryContainer = Color(0xFFF8BBD0)
val RoseOnPrimaryContainer = Color(0xFF3E001F)
val RoseSecondary = Color(0xFFD81B60)
val RoseSurfaceLight = Color(0xFFFFF6F8)
val RoseSurfaceVariant = Color(0xFFFCE4EC)
val RoseOutlineLight = Color(0xFFE8D0D8)
val RosePrimaryDark = Color(0xFFF48FB1)
val RosePrimaryContainerDark = Color(0xFF880E4F)

// Midnight Slate Palette
val SlatePrimary = Color(0xFF455A64)
val SlatePrimaryContainer = Color(0xFFCFD8DC)
val SlateOnPrimaryContainer = Color(0xFF1A262C)
val SlateSecondary = Color(0xFF546E7A)
val SlateSurfaceLight = Color(0xFFF6F8FA)
val SlateSurfaceVariant = Color(0xFFECEFF1)
val SlateOutlineLight = Color(0xFFCFD8DC)
val SlatePrimaryDark = Color(0xFFB0BEC5)
val SlatePrimaryContainerDark = Color(0xFF263238)

// Common Accent Colors
val SuccessGreen = Color(0xFF2E7D32)
val WarningOrange = Color(0xFFED6C02)
val ErrorRed = Color(0xFFB3261E)
val InfoSky = Color(0xFF0288D1)

enum class AppThemePreset(
    val id: String,
    val nameEn: String,
    val nameMy: String,
    val previewColor: Color,
    val primaryLight: Color,
    val primaryContainerLight: Color,
    val onPrimaryContainerLight: Color,
    val secondaryLight: Color,
    val surfaceLight: Color,
    val surfaceVariantLight: Color,
    val outlineLight: Color,
    val primaryDark: Color,
    val primaryContainerDark: Color
) {
    PURPLE(
        id = "purple",
        nameEn = "Purple / Lavender",
        nameMy = "ခရမ်းရောင်",
        previewColor = PurplePrimary,
        primaryLight = PurplePrimary,
        primaryContainerLight = PurplePrimaryContainer,
        onPrimaryContainerLight = PurpleOnPrimaryContainer,
        secondaryLight = PurpleSecondary,
        surfaceLight = PurpleSurfaceLight,
        surfaceVariantLight = PurpleSurfaceVariant,
        outlineLight = PurpleOutlineLight,
        primaryDark = PurplePrimaryDark,
        primaryContainerDark = PurplePrimaryContainerDark
    ),
    BLUE(
        id = "blue",
        nameEn = "Ocean Blue",
        nameMy = "ပင်လယ်ပြာရောင်",
        previewColor = BluePrimary,
        primaryLight = BluePrimary,
        primaryContainerLight = BluePrimaryContainer,
        onPrimaryContainerLight = BlueOnPrimaryContainer,
        secondaryLight = BlueSecondary,
        surfaceLight = BlueSurfaceLight,
        surfaceVariantLight = BlueSurfaceVariant,
        outlineLight = BlueOutlineLight,
        primaryDark = BluePrimaryDark,
        primaryContainerDark = BluePrimaryContainerDark
    ),
    GREEN(
        id = "green",
        nameEn = "Emerald Green",
        nameMy = "မြစိမ်းရောင်",
        previewColor = GreenPrimary,
        primaryLight = GreenPrimary,
        primaryContainerLight = GreenPrimaryContainer,
        onPrimaryContainerLight = GreenOnPrimaryContainer,
        secondaryLight = GreenSecondary,
        surfaceLight = GreenSurfaceLight,
        surfaceVariantLight = GreenSurfaceVariant,
        outlineLight = GreenOutlineLight,
        primaryDark = GreenPrimaryDark,
        primaryContainerDark = GreenPrimaryContainerDark
    ),
    ORANGE(
        id = "orange",
        nameEn = "Sunset Orange",
        nameMy = "နေဝင်ရွှေလိမ္မော်",
        previewColor = OrangePrimary,
        primaryLight = OrangePrimary,
        primaryContainerLight = OrangePrimaryContainer,
        onPrimaryContainerLight = OrangeOnPrimaryContainer,
        secondaryLight = OrangeSecondary,
        surfaceLight = OrangeSurfaceLight,
        surfaceVariantLight = OrangeSurfaceVariant,
        outlineLight = OrangeOutlineLight,
        primaryDark = OrangePrimaryDark,
        primaryContainerDark = OrangePrimaryContainerDark
    ),
    ROSE(
        id = "rose",
        nameEn = "Rose Berry",
        nameMy = "နှင်းဆီနီရောင်",
        previewColor = RosePrimary,
        primaryLight = RosePrimary,
        primaryContainerLight = RosePrimaryContainer,
        onPrimaryContainerLight = RoseOnPrimaryContainer,
        secondaryLight = RoseSecondary,
        surfaceLight = RoseSurfaceLight,
        surfaceVariantLight = RoseSurfaceVariant,
        outlineLight = RoseOutlineLight,
        primaryDark = RosePrimaryDark,
        primaryContainerDark = RosePrimaryContainerDark
    ),
    SLATE(
        id = "slate",
        nameEn = "Midnight Slate",
        nameMy = "သံမဏိမီးခိုး",
        previewColor = SlatePrimary,
        primaryLight = SlatePrimary,
        primaryContainerLight = SlatePrimaryContainer,
        onPrimaryContainerLight = SlateOnPrimaryContainer,
        secondaryLight = SlateSecondary,
        surfaceLight = SlateSurfaceLight,
        surfaceVariantLight = SlateSurfaceVariant,
        outlineLight = SlateOutlineLight,
        primaryDark = SlatePrimaryDark,
        primaryContainerDark = SlatePrimaryContainerDark
    );

    companion object {
        fun fromId(id: String?): AppThemePreset {
            return values().firstOrNull { it.id.equals(id, ignoreCase = true) } ?: PURPLE
        }
    }
}

enum class DarkModePreference(
    val id: String,
    val nameEn: String,
    val nameMy: String
) {
    SYSTEM("system", "System Default", "စနစ်အတိုင်း"),
    LIGHT("light", "Light Mode", "နေ့ခင်းမုဒ်"),
    DARK("dark", "Dark Mode", "ညမုဒ်");

    companion object {
        fun fromId(id: String?): DarkModePreference {
            return values().firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SYSTEM
        }
    }
}
