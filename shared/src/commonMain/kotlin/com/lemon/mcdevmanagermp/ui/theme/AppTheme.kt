package com.lemon.mcdevmanagermp.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemon.mcdevmanagermp.platform.ConfigureSystemBars
import com.lemon.mcdevmanagermp.platform.appColorScheme
import com.lemon.mcdevmanagermp.utils.extension.applyDefaultFont
import mcdevmanagermpr.shared.generated.resources.MiSans_Regular
import mcdevmanagermpr.shared.generated.resources.Res
import org.jetbrains.compose.resources.Font

/** M3 标准 5 档形状尺度 */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
private fun rememberAppTypography(): Typography {
    val regularFont = Font(Res.font.MiSans_Regular)
    return remember(regularFont) {
        val base = Typography().applyDefaultFont(FontFamily(regularFont))
        base.copy(
            bodyLarge = base.bodyLarge.copy(lineHeight = 25.sp),
            bodyMedium = base.bodyMedium.copy(lineHeight = 21.sp),
        )
    }
}

@Composable
fun AppTheme(
    viewModel: ThemeViewModel,
    content: @Composable () -> Unit,
) {
    val themeMode by viewModel.themeMode.collectAsState()
    val seedColor by viewModel.seedColor.collectAsState()
    val useDynamicColor by viewModel.useDynamicColor.collectAsState()
    AppTheme(themeMode = themeMode, seedColor = seedColor, useDynamicColor = useDynamicColor, content = content)
}

@Composable
fun AppTheme(
    themeMode: ThemeMode,
    seedColor: Color = DefaultSeedColor,
    useDynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    // 根据主题模式设置系统状态栏图标颜色
    ConfigureSystemBars(isDark = isDark)

    val colorScheme = appColorScheme(seedColor = seedColor, isDark = isDark, useDynamicColor = useDynamicColor)
    val extendedColors = if (isDark) darkExtendedColors() else lightExtendedColors()
    val appColors = remember(colorScheme, extendedColors) {
        AppColors(scheme = colorScheme, extended = extendedColors)
    }
    val typography = rememberAppTypography()

    CompositionLocalProvider(LocalAppColors provides appColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = AppShapes,
            content = content,
        )
    }
}
