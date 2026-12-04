package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class AppThemeId(
    val key: String,
    val displayName: String,
    val subtitle: String,
    val previewSwatches: List<Color>
) {
    CHERRY_COLA(
        key = "cherry_cola",
        displayName = "Cherry Cola",
        subtitle = "Velvet cherry & spiced fizz",
        previewSwatches = listOf(Color(0xFF14060A), Color(0xFF7D1131), Color(0xFFFF5C8A), Color(0xFFFFB48A))
    ),
    GLACIER_BLUE(
        key = "glacier_blue",
        displayName = "Glacier Blue",
        subtitle = "Frosted arctic crystal",
        previewSwatches = listOf(Color(0xFFEAF4FF), Color(0xFFBAE6FD), Color(0xFF38BDF8), Color(0xFF0369A1))
    ),
    GREEN_SHADES(
        key = "green_shades",
        displayName = "Green Shades",
        subtitle = "Deep emerald, forest & sage",
        previewSwatches = listOf(Color(0xFF04120D), Color(0xFF0F513B), Color(0xFF34D399), Color(0xFFA7F3D0))
    ),
    BLACK_AND_BLUE(
        key = "black_and_blue",
        displayName = "Black & Blue",
        subtitle = "Obsidian onyx & sapphire",
        previewSwatches = listOf(Color(0xFF03060E), Color(0xFF0C2254), Color(0xFF2563EB), Color(0xFF60A5FA))
    ),
    PRISM_MIX(
        key = "prism_mix",
        displayName = "Aurora Prism",
        subtitle = "Aqua, rose, gold & deep navy",
        previewSwatches = listOf(Color(0xFF041538), Color(0xFF7DDED8), Color(0xFFFF8CD9), Color(0xFFFFDC62))
    ),
    MIDNIGHT_NEON(
        key = "midnight_neon",
        displayName = "Midnight Neon",
        subtitle = "Electric cyan & laser violet",
        previewSwatches = listOf(Color(0xFF040510), Color(0xFF0A4D68), Color(0xFF00F0FF), Color(0xFFC026D3))
    );

    companion object {
        fun fromKey(key: String?): AppThemeId {
            return entries.firstOrNull { it.key == key } ?: PRISM_MIX
        }
    }
}

// Curated Luminous Habit Accent Swatches
val NeonCyan = Color(0xFF00F0FF)
val NeonMagenta = Color(0xFFFF2E93)
val NeonViolet = Color(0xFFA855F7)
val NeonMint = Color(0xFF00FFA3)
val NeonAmber = Color(0xFFFFDC62)
val NeonBlue = Color(0xFF3B82F6)
val NeonCrimson = Color(0xFFFF5C8A)
val NeonAqua = Color(0xFF7DDED8)

data class HabitAccentOption(
    val name: String,
    val colorHex: Long
) {
    val color: Color get() = Color(colorHex)
}

val HabitAccentOptions = listOf(
    HabitAccentOption("Aqua", 0xFF7DDED8L),
    HabitAccentOption("Orchid", 0xFFFF8CD9L),
    HabitAccentOption("Gold", 0xFFFFDC62L),
    HabitAccentOption("Cherry", 0xFFFF5C8AL),
    HabitAccentOption("Glacier", 0xFF38BDF8L),
    HabitAccentOption("Emerald", 0xFF34D399L),
    HabitAccentOption("Sapphire", 0xFF60A5FAL),
    HabitAccentOption("Violet", 0xFFA855F7L)
)

fun resolveHabitAccent(colorHex: Long, isLightFrosted: Boolean): Color {
    val raw = Color(colorHex)
    val isGrayscale = kotlin.math.abs(raw.red - raw.green) < 0.05f &&
        kotlin.math.abs(raw.green - raw.blue) < 0.05f

    val vivid = if (isGrayscale) {
        val idx = ((colorHex.ushr(8) xor colorHex).toInt() and 0x7FFFFFFF) % 4
        when (idx) {
            0 -> NeonAqua
            1 -> Color(0xFFFF8CD9)
            2 -> Color(0xFF34D399)
            else -> Color(0xFF60A5FA)
        }
    } else {
        raw
    }

    return if (isLightFrosted && vivid.luminance() > 0.62f) {
        Color(
            red = (vivid.red * 0.68f).coerceIn(0f, 1f),
            green = (vivid.green * 0.68f).coerceIn(0f, 1f),
            blue = (vivid.blue * 0.76f).coerceIn(0f, 1f),
            alpha = 1f
        )
    } else {
        vivid
    }
}

fun contrastContentColor(background: Color): Color {
    return if (background.luminance() > 0.50f) Color(0xFF040814) else Color(0xFFFFFFFF)
}

val HabitCategories = listOf(
    "Wellness",
    "Mind",
    "Fitness",
    "Focus",
    "Nutrition",
    "Creative"
)

val HabitEmojis = listOf(
    "🧘", "💧", "📚", "🏃",
    "💪", "✍️", "🥗", "😴",
    "💻", "🌿", "🎨", "🧠",
    "☀️", "🚶", "🎯", "🎸"
)

@Immutable
data class GlassPalette(
    val themeId: AppThemeId,
    val isLightFrosted: Boolean,
    val meshBase: Color,
    val meshOrbPrimary: Color,
    val meshOrbSecondary: Color,
    val meshOrbTertiary: Color,
    val meshOrbHighlight: Color,
    val cardFillTop: Color,
    val cardFillBottom: Color,
    val cardElevatedFillTop: Color,
    val cardElevatedFillBottom: Color,
    val borderTopLeft: Color,
    val borderBottomRight: Color,
    val sheetBackground: Color,
    val navBarFill: Color,
    val pillFill: Color,
    val pillActiveFill: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val chartGlowStart: Color,
    val chartGlowEnd: Color,
    val onAccentPrimary: Color,
    val streakFlame: Color,
    val trophyGold: Color,
    val dangerTint: Color,
    val dangerSurface: Color,
    val editSurface: Color
)

// 1. Cherry Cola — Velvet black cherry, warm spiced mahogany, & rose fizz
val CherryColaGlassPalette = GlassPalette(
    themeId = AppThemeId.CHERRY_COLA,
    isLightFrosted = false,
    meshBase = Color(0xFF100508),
    meshOrbPrimary = Color(0xFF6E0D2A),
    meshOrbSecondary = Color(0xFF4A1811),
    meshOrbTertiary = Color(0xFF3B081B),
    meshOrbHighlight = Color(0xFFA81D46),
    cardFillTop = Color(0x1CFFE6EC),
    cardFillBottom = Color(0x0B2B0912),
    cardElevatedFillTop = Color(0x26FFE6EC),
    cardElevatedFillBottom = Color(0x12380B18),
    borderTopLeft = Color(0x4AFF9EB5),
    borderBottomRight = Color(0x219E2144),
    sheetBackground = Color(0xF616070B),
    navBarFill = Color(0xE018080D),
    pillFill = Color(0x17FFD9E2),
    pillActiveFill = Color(0x33FF5C8A),
    textPrimary = Color(0xFFFFF5F7),
    textSecondary = Color(0xFFD6AEB9),
    textTertiary = Color(0xFF966B78),
    divider = Color(0x1FFFB3C6),
    chartGlowStart = Color(0xFFFF5C8A),
    chartGlowEnd = Color(0xFFFFB48A),
    onAccentPrimary = Color(0xFF1A050B),
    streakFlame = Color(0xFFFF9666),
    trophyGold = Color(0xFFFFD180),
    dangerTint = Color(0xFFFF6B8B),
    dangerSurface = Color(0xDD450B1D),
    editSurface = Color(0xDD381622)
)

// 2. Glacier Blue — Crisp frosted arctic crystal & glacial fjord mist
val GlacierBlueGlassPalette = GlassPalette(
    themeId = AppThemeId.GLACIER_BLUE,
    isLightFrosted = true,
    meshBase = Color(0xFFEAF4FF),
    meshOrbPrimary = Color(0xFFBAE6FD),
    meshOrbSecondary = Color(0xFF93C5FD),
    meshOrbTertiary = Color(0xFFCFFAFE),
    meshOrbHighlight = Color(0xFFFFFFFF),
    cardFillTop = Color(0xD9FFFFFF),
    cardFillBottom = Color(0x99F0F9FF),
    cardElevatedFillTop = Color(0xEBFFFFFF),
    cardElevatedFillBottom = Color(0xB8E6F4FF),
    borderTopLeft = Color(0xFFFFFFFF),
    borderBottomRight = Color(0x3D0284C7),
    sheetBackground = Color(0xFAF2F8FF),
    navBarFill = Color(0xEBFFFFFF),
    pillFill = Color(0x140284C7),
    pillActiveFill = Color(0x260284C7),
    textPrimary = Color(0xFF0A1F38),
    textSecondary = Color(0xFF3B5C80),
    textTertiary = Color(0xFF6B8BAE),
    divider = Color(0x1C0369A1),
    chartGlowStart = Color(0xFF0284C7),
    chartGlowEnd = Color(0xFF38BDF8),
    onAccentPrimary = Color(0xFFFFFFFF),
    streakFlame = Color(0xFFEA580C),
    trophyGold = Color(0xFFD97706),
    dangerTint = Color(0xFFE11D48),
    dangerSurface = Color(0xF0FFE4EC),
    editSurface = Color(0xF0DCF2FF)
)

// 3. Green Shades — Deep botanical emerald, velvet pine, jade & mint glow
val GreenShadesGlassPalette = GlassPalette(
    themeId = AppThemeId.GREEN_SHADES,
    isLightFrosted = false,
    meshBase = Color(0xFF03100B),
    meshOrbPrimary = Color(0xFF0C523B),
    meshOrbSecondary = Color(0xFF146C43),
    meshOrbTertiary = Color(0xFF082E21),
    meshOrbHighlight = Color(0xFF10B981),
    cardFillTop = Color(0x1AE6FFF4),
    cardFillBottom = Color(0x0B08261B),
    cardElevatedFillTop = Color(0x24E6FFF4),
    cardElevatedFillBottom = Color(0x120B3325),
    borderTopLeft = Color(0x476EE7B7),
    borderBottomRight = Color(0x2110B981),
    sheetBackground = Color(0xF6061710),
    navBarFill = Color(0xE0071A12),
    pillFill = Color(0x14A7F3D0),
    pillActiveFill = Color(0x2E34D399),
    textPrimary = Color(0xFFF0FDF7),
    textSecondary = Color(0xFFA0CCB9),
    textTertiary = Color(0xFF5D8F7A),
    divider = Color(0x1C6EE7B7),
    chartGlowStart = Color(0xFF34D399),
    chartGlowEnd = Color(0xFFA7F3D0),
    onAccentPrimary = Color(0xFF03170F),
    streakFlame = Color(0xFFFBBF24),
    trophyGold = Color(0xFFD9F99D),
    dangerTint = Color(0xFFFF7A90),
    dangerSurface = Color(0xDD38121B),
    editSurface = Color(0xDD0B3325)
)

// 4. Black & Blue Shades Mixed — Liquid obsidian onyx & deep royal sapphire
val BlackAndBlueGlassPalette = GlassPalette(
    themeId = AppThemeId.BLACK_AND_BLUE,
    isLightFrosted = false,
    meshBase = Color(0xFF02040A),
    meshOrbPrimary = Color(0xFF0B2559),
    meshOrbSecondary = Color(0xFF1D4ED8),
    meshOrbTertiary = Color(0xFF07122B),
    meshOrbHighlight = Color(0xFF3B82F6),
    cardFillTop = Color(0x1AEBF3FF),
    cardFillBottom = Color(0x0A08132B),
    cardElevatedFillTop = Color(0x24EBF3FF),
    cardElevatedFillBottom = Color(0x120B1C3D),
    borderTopLeft = Color(0x4A93C5FD),
    borderBottomRight = Color(0x212563EB),
    sheetBackground = Color(0xF6050914),
    navBarFill = Color(0xE0060B18),
    pillFill = Color(0x1493C5FD),
    pillActiveFill = Color(0x303B82F6),
    textPrimary = Color(0xFFF4F8FF),
    textSecondary = Color(0xFF9EB4DB),
    textTertiary = Color(0xFF5F759E),
    divider = Color(0x1C60A5FA),
    chartGlowStart = Color(0xFF60A5FA),
    chartGlowEnd = Color(0xFF2563EB),
    onAccentPrimary = Color(0xFF030817),
    streakFlame = Color(0xFF38BDF8),
    trophyGold = Color(0xFF93C5FD),
    dangerTint = Color(0xFFFF6B8B),
    dangerSurface = Color(0xDD360E20),
    editSurface = Color(0xDD0E2554)
)

// 5. Aurora Prism — #7DDED8, #FF8CD9, #FFDC62, and #041538 blended elegantly
val PrismMixGlassPalette = GlassPalette(
    themeId = AppThemeId.PRISM_MIX,
    isLightFrosted = false,
    meshBase = Color(0xFF041538),
    meshOrbPrimary = Color(0xFF7DDED8),
    meshOrbSecondary = Color(0xFFFF8CD9),
    meshOrbTertiary = Color(0xFF0B255C),
    meshOrbHighlight = Color(0xFFFFDC62),
    cardFillTop = Color(0x1DFFFFFF),
    cardFillBottom = Color(0x0D041538),
    cardElevatedFillTop = Color(0x26FFFFFF),
    cardElevatedFillBottom = Color(0x14082052),
    borderTopLeft = Color(0x527DDED8),
    borderBottomRight = Color(0x38FF8CD9),
    sheetBackground = Color(0xF606183D),
    navBarFill = Color(0xE005163B),
    pillFill = Color(0x17FFFFFF),
    pillActiveFill = Color(0x307DDED8),
    textPrimary = Color(0xFFF7FAFF),
    textSecondary = Color(0xFFB5C7E8),
    textTertiary = Color(0xFF7890BD),
    divider = Color(0x1F7DDED8),
    chartGlowStart = Color(0xFF7DDED8),
    chartGlowEnd = Color(0xFFFF8CD9),
    onAccentPrimary = Color(0xFF041538),
    streakFlame = Color(0xFFFFDC62),
    trophyGold = Color(0xFFFFDC62),
    dangerTint = Color(0xFFFF8CD9),
    dangerSurface = Color(0xDD3D123A),
    editSurface = Color(0xDD0E2C5E)
)

// 6. Midnight Neon — Pitch midnight with electric cyan & hyper magenta
val MidnightNeonGlassPalette = GlassPalette(
    themeId = AppThemeId.MIDNIGHT_NEON,
    isLightFrosted = false,
    meshBase = Color(0xFF040510),
    meshOrbPrimary = Color(0xFF0A4D68),
    meshOrbSecondary = Color(0xFF6B146E),
    meshOrbTertiary = Color(0xFF1A1456),
    meshOrbHighlight = Color(0xFF00A8C6),
    cardFillTop = Color(0x18FFFFFF),
    cardFillBottom = Color(0x0B0E1730),
    cardElevatedFillTop = Color(0x22FFFFFF),
    cardElevatedFillBottom = Color(0x12121D40),
    borderTopLeft = Color(0x4700F0FF),
    borderBottomRight = Color(0x24A855F7),
    sheetBackground = Color(0xF6080A1C),
    navBarFill = Color(0xE0090B20),
    pillFill = Color(0x14FFFFFF),
    pillActiveFill = Color(0x2900F0FF),
    textPrimary = Color(0xFFF5F8FF),
    textSecondary = Color(0xFF9FB2D8),
    textTertiary = Color(0xFF64759E),
    divider = Color(0x1C00F0FF),
    chartGlowStart = Color(0xFF00F0FF),
    chartGlowEnd = Color(0xFFC026D3),
    onAccentPrimary = Color(0xFF040510),
    streakFlame = Color(0xFFFF7A00),
    trophyGold = Color(0xFFFFD60A),
    dangerTint = Color(0xFFFF3366),
    dangerSurface = Color(0xDD380A1E),
    editSurface = Color(0xDD0D2144)
)

fun paletteForTheme(themeId: AppThemeId): GlassPalette {
    return when (themeId) {
        AppThemeId.CHERRY_COLA -> CherryColaGlassPalette
        AppThemeId.GLACIER_BLUE -> GlacierBlueGlassPalette
        AppThemeId.GREEN_SHADES -> GreenShadesGlassPalette
        AppThemeId.BLACK_AND_BLUE -> BlackAndBlueGlassPalette
        AppThemeId.PRISM_MIX -> PrismMixGlassPalette
        AppThemeId.MIDNIGHT_NEON -> MidnightNeonGlassPalette
    }
}
