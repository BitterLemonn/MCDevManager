package com.lemon.mcdevmanagermp.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import kotlin.math.max
import kotlin.math.min

// ============================================================
// Seed Color — 项目主色调，所有 Material3 颜色由此派生
// ============================================================
val DefaultSeedColor = Color(0xFF4F378B)
const val DefaultSeedColorLong = 0xFF4F378BL

data class SeedColorOption(val name: String, val color: Color, val colorLong: Long)

val PredefinedSeedColors = listOf(
    SeedColorOption("紫罗兰", Color(0xFF4F378B), 0xFF4F378BL),
    SeedColorOption("宝石蓝", Color(0xFF1A5CC8), 0xFF1A5CC8L),
    SeedColorOption("青瓷", Color(0xFF00777B), 0xFF00777BL),
    SeedColorOption("森绿", Color(0xFF2E7D32), 0xFF2E7D32L),
    SeedColorOption("琥珀", Color(0xFFB07800), 0xFFB07800L),
    SeedColorOption("绯红", Color(0xFFB71C1C), 0xFFB71C1CL),
    SeedColorOption("玫粉", Color(0xFFAF1B6C), 0xFFAF1B6CL),
)

// ============================================================
// ExtendedColors — 不属于 Material3 标准色板的业务语义颜色
// ============================================================
data class ExtendedColors(
    val textColor: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val danger: Color,
    val info: Color,
    val infoContainer: Color,
    val onInfoContainer: Color,
    val vip: Color,
    val gold: Color,
    val goldContainer: Color,
    val onGoldContainer: Color,
    val online: Color,
    val offline: Color,
    val rarity: Color,
    val gameQuality: Color,
    val divider: Color,
    val disabled: Color,
    val shimmer: Color,
)

// ============================================================
// AppColors — 统一颜色入口，桥接 Material3 ColorScheme + 业务色
// ============================================================
class AppColors(
    val scheme: ColorScheme,
    val extended: ExtendedColors,
) {
    // Material3 基础色
    val primary: Color get() = scheme.primary
    val onPrimary: Color get() = scheme.onPrimary
    val primaryContainer: Color get() = scheme.primaryContainer
    val onPrimaryContainer: Color get() = scheme.onPrimaryContainer
    val inversePrimary: Color get() = scheme.inversePrimary
    val secondary: Color get() = scheme.secondary
    val onSecondary: Color get() = scheme.onSecondary
    val secondaryContainer: Color get() = scheme.secondaryContainer
    val onSecondaryContainer: Color get() = scheme.onSecondaryContainer
    val tertiary: Color get() = scheme.tertiary
    val onTertiary: Color get() = scheme.onTertiary
    val tertiaryContainer: Color get() = scheme.tertiaryContainer
    val onTertiaryContainer: Color get() = scheme.onTertiaryContainer
    val background: Color get() = scheme.background
    val onBackground: Color get() = scheme.onBackground
    val surface: Color get() = scheme.surface
    val onSurface: Color get() = scheme.onSurface
    val surfaceVariant: Color get() = scheme.surfaceVariant
    val onSurfaceVariant: Color get() = scheme.onSurfaceVariant
    val surfaceTint: Color get() = scheme.surfaceTint
    val surfaceBright: Color get() = scheme.surfaceBright
    val surfaceDim: Color get() = scheme.surfaceDim
    val inverseSurface: Color get() = scheme.inverseSurface
    val inverseOnSurface: Color get() = scheme.inverseOnSurface
    val surfaceContainer: Color get() = scheme.surfaceContainer
    val surfaceContainerHigh: Color get() = scheme.surfaceContainerHigh
    val surfaceContainerHighest: Color get() = scheme.surfaceContainerHighest
    val surfaceContainerLow: Color get() = scheme.surfaceContainerLow
    val surfaceContainerLowest: Color get() = scheme.surfaceContainerLowest
    val error: Color get() = scheme.error
    val onError: Color get() = scheme.onError
    val errorContainer: Color get() = scheme.errorContainer
    val onErrorContainer: Color get() = scheme.onErrorContainer
    val outline: Color get() = scheme.outline
    val outlineVariant: Color get() = scheme.outlineVariant
    val scrim: Color get() = scheme.scrim

    // 业务语义色（textColor/divider 收敛至动态方案的 onSurface/outlineVariant，确保动态取色一致）
    val textColor: Color get() = scheme.onSurface
    val success: Color get() = extended.success
    val successContainer: Color get() = extended.successContainer
    val onSuccessContainer: Color get() = extended.onSuccessContainer
    val warning: Color get() = extended.warning
    val warningContainer: Color get() = extended.warningContainer
    val onWarningContainer: Color get() = extended.onWarningContainer
    val danger: Color get() = scheme.error
    val info: Color get() = extended.info
    val infoContainer: Color get() = extended.infoContainer
    val onInfoContainer: Color get() = extended.onInfoContainer
    val vip: Color get() = extended.vip
    val gold: Color get() = extended.gold
    val goldContainer: Color get() = extended.goldContainer
    val onGoldContainer: Color get() = extended.onGoldContainer
    val online: Color get() = extended.online
    val offline: Color get() = extended.offline
    val rarity: Color get() = extended.rarity
    val gameQuality: Color get() = extended.gameQuality
    val divider: Color get() = scheme.outlineVariant
    val disabled: Color get() = extended.disabled
    val shimmer: Color get() = extended.shimmer
}

val LocalAppColors = compositionLocalOf<AppColors> {
    error("No AppColors provided — 请确保 AppTheme 包裹了根 Composable")
}

// ============================================================
// HSL Color Utilities — 从 seed 派生 Material3 tonal palette
// ============================================================

private data class Hsl(val h: Float, val s: Float, val l: Float)

private fun Color.toHsl(): Hsl {
    val r = red
    val g = green
    val b = blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val l = (max + min) / 2f

    if (max == min) return Hsl(0f, 0f, l)

    val d = max - min
    val s = if (l > 0.5f) d / (2f - max - min) else d / (max + min)
    val h = when (max) {
        r -> ((g - b) / d + if (g < b) 6f else 0f) / 6f
        g -> ((b - r) / d + 2f) / 6f
        else -> ((r - g) / d + 4f) / 6f
    }
    return Hsl(h * 360f, s.coerceIn(0f, 1f), l.coerceIn(0f, 1f))
}

private fun hslColor(h: Float, s: Float, l: Float, alpha: Float = 1f): Color {
    val hh = (h % 360f).let { if (it < 0) it + 360f else it } / 360f
    val ss = s.coerceIn(0f, 1f)
    val ll = l.coerceIn(0f, 1f)

    if (ss == 0f) return Color(ll, ll, ll, alpha)

    fun hue2rgb(p: Float, q: Float, t: Float): Float {
        var tt = t
        if (tt < 0f) tt += 1f
        if (tt > 1f) tt -= 1f
        return when {
            tt < 1f / 6f -> p + (q - p) * 6f * tt
            tt < 1f / 2f -> q
            tt < 2f / 3f -> p + (q - p) * (2f / 3f - tt) * 6f
            else -> p
        }
    }

    val q = if (ll < 0.5f) ll * (1f + ss) else ll + ss - ll * ss
    val p = 2f * ll - q
    val r = hue2rgb(p, q, hh + 1f / 3f)
    val g = hue2rgb(p, q, hh)
    val b = hue2rgb(p, q, hh - 1f / 3f)
    return Color(r, g, b, alpha)
}

private fun contrastRatio(c1: Color, c2: Color): Float {
    val l1 = c1.luminance()
    val l2 = c2.luminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

/**
 * 调整明度确保与前景色达到 WCAG AA 最小对比度（默认 4.5:1），
 * 避免高明度色相（如黄、绿）在 sRGB HSL 固定 L 值下白字失读。
 */
private fun ensureMinContrast(
    h: Float,
    s: Float,
    initialL: Float,
    against: Color,
    darken: Boolean,
    minRatio: Float = 4.5f,
): Color {
    var l = initialL
    var candidate = hslColor(h, s, l)
    var step = 0
    while (contrastRatio(candidate, against) < minRatio && step < 24) {
        l = if (darken) (l - 0.02f).coerceAtLeast(0.14f) else (l + 0.02f).coerceAtMost(0.92f)
        candidate = hslColor(h, s, l)
        step++
    }
    return candidate
}

// ============================================================
// Seed-based ColorScheme Generators
// ============================================================

fun seedLightColorScheme(seed: Color = DefaultSeedColor): ColorScheme {
    val (h, s, _) = seed.toHsl()
    val neutralHue = h
    val tertiaryHue = (h + 32f) % 360f
    val primarySat = min(s, 0.54f)

    val primary = ensureMinContrast(h, primarySat, 0.42f, Color.White, darken = true)
    val secondary = ensureMinContrast(h, min(s, 0.24f), 0.42f, Color.White, darken = true)
    val tertiary = ensureMinContrast(tertiaryHue, min(s, 0.34f), 0.42f, Color.White, darken = true)
    val surface = hslColor(neutralHue, min(s, 0.06f), 0.985f)

    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = hslColor(h, min(s, 0.44f), 0.92f),
        onPrimaryContainer = hslColor(h, min(s, 0.56f), 0.18f),
        inversePrimary = hslColor(h, min(s, 0.52f), 0.78f),

        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = hslColor(h, min(s, 0.28f), 0.91f),
        onSecondaryContainer = hslColor(h, min(s, 0.34f), 0.18f),

        tertiary = tertiary,
        onTertiary = Color.White,
        tertiaryContainer = hslColor(tertiaryHue, min(s, 0.34f), 0.91f),
        onTertiaryContainer = hslColor(tertiaryHue, min(s, 0.40f), 0.18f),

        // 遵循 M3 5 级单调递减明度阶梯：Lowest(1.0) > surface(0.985) > Low(0.965) > Default(0.945) > High(0.925) > Highest(0.90)
        background = surface,
        onBackground = hslColor(neutralHue, min(s, 0.10f), 0.12f),
        surface = surface,
        onSurface = hslColor(neutralHue, min(s, 0.10f), 0.12f),
        surfaceVariant = hslColor(neutralHue, min(s, 0.11f), 0.90f),
        onSurfaceVariant = hslColor(neutralHue, min(s, 0.10f), 0.34f),
        surfaceTint = primary,

        inverseSurface = hslColor(neutralHue, min(s, 0.10f), 0.19f),
        inverseOnSurface = hslColor(neutralHue, min(s, 0.06f), 0.95f),

        surfaceBright = Color.White,
        surfaceDim = hslColor(neutralHue, min(s, 0.10f), 0.87f),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = hslColor(neutralHue, min(s, 0.08f), 0.965f),
        surfaceContainer = hslColor(neutralHue, min(s, 0.09f), 0.945f),
        surfaceContainerHigh = hslColor(neutralHue, min(s, 0.10f), 0.925f),
        surfaceContainerHighest = hslColor(neutralHue, min(s, 0.11f), 0.90f),

        error = Color(0xFFBA1A1A),
        onError = Color.White,
        errorContainer = Color(0xFFFFDAD6),
        onErrorContainer = Color(0xFF410002),

        outline = hslColor(neutralHue, min(s, 0.10f), 0.48f),
        outlineVariant = hslColor(neutralHue, min(s, 0.10f), 0.82f),
        scrim = Color.Black,
    )
}

fun seedDarkColorScheme(seed: Color = DefaultSeedColor): ColorScheme {
    val (h, s, _) = seed.toHsl()
    val neutralHue = h
    val tertiaryHue = (h + 32f) % 360f
    val onPrimary = hslColor(h, min(s, 0.56f), 0.16f)
    val onSecondary = hslColor(h, min(s, 0.24f), 0.16f)
    val onTertiary = hslColor(tertiaryHue, min(s, 0.34f), 0.16f)
    val primary = ensureMinContrast(h, min(s, 0.56f), 0.76f, onPrimary, darken = false)
    val secondary = ensureMinContrast(h, min(s, 0.26f), 0.76f, onSecondary, darken = false)
    val tertiary = ensureMinContrast(tertiaryHue, min(s, 0.36f), 0.76f, onTertiary, darken = false)
    val surface = hslColor(neutralHue, min(s, 0.06f), 0.09f)

    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = hslColor(h, min(s, 0.44f), 0.28f),
        onPrimaryContainer = hslColor(h, min(s, 0.55f), 0.91f),
        inversePrimary = hslColor(h, min(s, 0.54f), 0.42f),

        secondary = secondary,
        onSecondary = onSecondary,
        secondaryContainer = hslColor(h, min(s, 0.26f), 0.28f),
        onSecondaryContainer = hslColor(h, min(s, 0.28f), 0.91f),

        tertiary = tertiary,
        onTertiary = onTertiary,
        tertiaryContainer = hslColor(tertiaryHue, min(s, 0.32f), 0.28f),
        onTertiaryContainer = hslColor(tertiaryHue, min(s, 0.38f), 0.91f),

        background = surface,
        onBackground = hslColor(neutralHue, min(s, 0.04f), 0.90f),
        surface = surface,
        onSurface = hslColor(neutralHue, min(s, 0.04f), 0.90f),
        surfaceVariant = hslColor(neutralHue, min(s, 0.10f), 0.20f),
        onSurfaceVariant = hslColor(neutralHue, min(s, 0.10f), 0.76f),
        surfaceTint = primary,

        inverseSurface = hslColor(neutralHue, min(s, 0.04f), 0.90f),
        inverseOnSurface = hslColor(neutralHue, min(s, 0.06f), 0.15f),

        surfaceBright = hslColor(neutralHue, min(s, 0.06f), 0.24f),
        surfaceDim = hslColor(neutralHue, min(s, 0.06f), 0.07f),
        surfaceContainerLowest = hslColor(neutralHue, min(s, 0.06f), 0.06f),
        surfaceContainerLow = hslColor(neutralHue, min(s, 0.06f), 0.11f),
        surfaceContainer = hslColor(neutralHue, min(s, 0.06f), 0.14f),
        surfaceContainerHigh = hslColor(neutralHue, min(s, 0.06f), 0.18f),
        surfaceContainerHighest = hslColor(neutralHue, min(s, 0.06f), 0.22f),

        error = Color(0xFFFFB4AB),
        onError = Color(0xFF690005),
        errorContainer = Color(0xFF93000A),
        onErrorContainer = Color(0xFFFFDAD6),

        outline = hslColor(neutralHue, min(s, 0.06f), 0.54f),
        outlineVariant = hslColor(neutralHue, min(s, 0.08f), 0.28f),
        scrim = Color.Black,
    )
}

// ============================================================
// ExtendedColors — 亮/暗业务语义色及成对容器色
// ============================================================

fun lightExtendedColors() = ExtendedColors(
    textColor = Color(0xFF1E1F24),
    success = Color(0xFF216D48),
    successContainer = Color(0xFFD1F2DF),
    onSuccessContainer = Color(0xFF0A3822),
    warning = Color(0xFF8C5A00),
    warningContainer = Color(0xFFFFE5B8),
    onWarningContainer = Color(0xFF3E2600),
    danger = Color(0xFFBA1A1A),
    info = Color(0xFF1E6586),
    infoContainer = Color(0xFFCDE9F8),
    onInfoContainer = Color(0xFF083247),
    vip = Color(0xFF8C5A00),
    gold = Color(0xFF8B6200),
    goldContainer = Color(0xFFFFE8B3),
    onGoldContainer = Color(0xFF3D2900),
    online = Color(0xFF216D48),
    offline = Color(0xFF6C727C),
    rarity = Color(0xFF674DA6),
    gameQuality = Color(0xFFA84F1E),
    divider = Color(0xFFD5D7E0),
    disabled = Color(0xFFC7CBD4),
    shimmer = Color(0xFFE4E6ED),
)

fun darkExtendedColors() = ExtendedColors(
    textColor = Color(0xFFE6E4EA),
    success = Color(0xFF7AD6A4),
    successContainer = Color(0xFF174E33),
    onSuccessContainer = Color(0xFFC5F4D9),
    warning = Color(0xFFEBB763),
    warningContainer = Color(0xFF573B06),
    onWarningContainer = Color(0xFFFFE3B0),
    danger = Color(0xFFFFB4AB),
    info = Color(0xFF82C5E6),
    infoContainer = Color(0xFF124660),
    onInfoContainer = Color(0xFFCDE9F8),
    vip = Color(0xFFEBB763),
    gold = Color(0xFFF0C66B),
    goldContainer = Color(0xFF543C04),
    onGoldContainer = Color(0xFFFFE5A6),
    online = Color(0xFF7AD6A4),
    offline = Color(0xFF8C929E),
    rarity = Color(0xFFC2B0EC),
    gameQuality = Color(0xFFEEA57D),
    divider = Color(0xFF333640),
    disabled = Color(0xFF4B4F5A),
    shimmer = Color(0xFF333640),
)
