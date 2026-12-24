package com.lemon.mcdevmanagermp.ui.pages.settings

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.ui.theme.seedDarkColorScheme
import com.lemon.mcdevmanagermp.ui.theme.seedLightColorScheme
import kotlin.math.abs

/**
 * 自定义主题种子色选取弹窗：
 * - 实时展示基于当前所选种子色派生的 Material 3 色板与组件预览
 * - 提供 2D 饱和度/明度取色面板、360° 色相滑轨与 #RRGGBB HEX 双向输入
 */
@Composable
internal fun CustomSeedColorDialog(
    initialColor: Color,
    onConfirm: (Color) -> Unit,
    onDismiss: () -> Unit,
) {
    val appColors = LocalAppColors.current
    val isDark = appColors.surface.luminance() < 0.5f

    val initialHsv = remember(initialColor) { colorToHsv(initialColor) }
    var hue by remember { mutableFloatStateOf(initialHsv.h) }
    var saturation by remember { mutableFloatStateOf(initialHsv.s) }
    var value by remember { mutableFloatStateOf(initialHsv.v) }
    var hexInput by remember { mutableStateOf(colorToHex(initialColor)) }
    var isHexInvalid by remember { mutableStateOf(false) }

    val pickedColor = remember(hue, saturation, value) { hsvToColor(hue, saturation, value) }
    val previewScheme = remember(pickedColor, isDark) {
        if (isDark) seedDarkColorScheme(pickedColor) else seedLightColorScheme(pickedColor)
    }

    fun syncFromHsv(newH: Float, newS: Float, newV: Float) {
        hue = newH.coerceIn(0f, 360f)
        saturation = newS.coerceIn(0f, 1f)
        value = newV.coerceIn(0f, 1f)
        hexInput = colorToHex(hsvToColor(hue, saturation, value))
        isHexInvalid = false
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 20.dp, vertical = 24.dp)
                .widthIn(min = 300.dp, max = 420.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = appColors.surfaceContainerHigh,
            shadowElevation = 6.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "自定义主题色",
                    style = MaterialTheme.typography.headlineSmall,
                    color = appColors.onSurface,
                )

                // 实时 M3 派生色彩预览
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = previewScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(previewScheme.primary)
                                .border(1.dp, previewScheme.outlineVariant, CircleShape)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "实时色板预览",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = previewScheme.onSurface,
                            )
                            Text(
                                text = "#${colorToHex(pickedColor)}",
                                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                color = previewScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = previewScheme.primaryContainer,
                        ) {
                            Text(
                                text = "主容器",
                                style = MaterialTheme.typography.labelMedium,
                                color = previewScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = previewScheme.secondaryContainer,
                        ) {
                            Text(
                                text = "次容器",
                                style = MaterialTheme.typography.labelMedium,
                                color = previewScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }
                }

                // 2D 饱和度 × 明度取色画布
                SvColorPanel(
                    hue = hue,
                    saturation = saturation,
                    value = value,
                    onChange = { s, v -> syncFromHsv(hue, s, v) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp),
                )

                // 360° 色相彩虹滑轨
                HueSliderBar(
                    hue = hue,
                    onChange = { h -> syncFromHsv(h, saturation, value) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp),
                )

                // HEX 十六进制色码输入
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        val cleaned = raw.uppercase()
                            .removePrefix("#")
                            .filter { it in '0'..'9' || it in 'A'..'F' }
                            .take(6)
                        hexInput = cleaned
                        if (cleaned.length == 6) {
                            val parsed = parseHexColor(cleaned)
                            if (parsed != null) {
                                val hsv = colorToHsv(parsed)
                                hue = hsv.h
                                saturation = hsv.s
                                value = hsv.v
                                isHexInvalid = false
                            } else {
                                isHexInvalid = true
                            }
                        } else {
                            isHexInvalid = cleaned.isNotEmpty()
                        }
                    },
                    label = { Text("十六进制色值 (HEX)") },
                    prefix = { Text("#", style = MaterialTheme.typography.bodyLarge.tabularNumbers()) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(pickedColor)
                                .border(1.dp, appColors.outlineVariant, CircleShape)
                        )
                    },
                    singleLine = true,
                    isError = isHexInvalid,
                    supportingText = if (isHexInvalid) {
                        { Text("请输入完整的 6 位十六进制色码（如 4F378B）") }
                    } else null,
                    textStyle = MaterialTheme.typography.bodyLarge.tabularNumbers(),
                    modifier = Modifier.fillMaxWidth(),
                )

                // 操作按钮栏
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(pickedColor) },
                        enabled = !isHexInvalid,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = previewScheme.primary,
                            contentColor = previewScheme.onPrimary,
                        ),
                    ) {
                        Text("应用主题色", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@Composable
private fun SvColorPanel(
    hue: Float,
    saturation: Float,
    value: Float,
    onChange: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hueColor = remember(hue) { hsvToColor(hue, 1f, 1f) }
    val appColors = LocalAppColors.current

    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .border(1.dp, appColors.outlineVariant, MaterialTheme.shapes.medium)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val s = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val v = (1f - offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val s = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val v = (1f - change.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                    onChange(s, v)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(Color.White, hueColor))
            )
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color.Black))
            )
            val cx = (saturation.coerceIn(0f, 1f) * size.width)
            val cy = ((1f - value.coerceIn(0f, 1f)) * size.height)
            val center = Offset(cx, cy)
            drawCircle(
                color = Color.Black.copy(alpha = 0.45f),
                radius = 10.dp.toPx(),
                center = center,
                style = Stroke(width = 3.dp.toPx()),
            )
            drawCircle(
                color = Color.White,
                radius = 9.dp.toPx(),
                center = center,
                style = Stroke(width = 2.dp.toPx()),
            )
        }
    }
}

@Composable
private fun HueSliderBar(
    hue: Float,
    onChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val appColors = LocalAppColors.current
    val rainbowColors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFFFFFF00),
            Color(0xFF00FF00),
            Color(0xFF00FFFF),
            Color(0xFF0000FF),
            Color(0xFFFF00FF),
            Color(0xFFFF0000),
        )
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .border(1.dp, appColors.outlineVariant, CircleShape)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val h = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                    onChange(h)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val h = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f) * 360f
                    onChange(h)
                }
            },
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = Brush.horizontalGradient(rainbowColors))
            val radius = size.height / 2f
            val cx = (hue.coerceIn(0f, 360f) / 360f * (size.width - radius * 2f) + radius)
                .coerceIn(radius, (size.width - radius).coerceAtLeast(radius))
            val center = Offset(cx, size.height / 2f)
            drawCircle(
                color = Color.White,
                radius = radius - 2.dp.toPx(),
                center = center,
            )
            drawCircle(
                color = hsvToColor(hue, 1f, 1f),
                radius = radius - 4.5.dp.toPx(),
                center = center,
            )
        }
    }
}

private data class Hsv(val h: Float, val s: Float, val v: Float)

private fun colorToHsv(color: Color): Hsv {
    val r = color.red
    val g = color.green
    val b = color.blue
    val max = maxOf(r, g, b)
    val min = minOf(r, g, b)
    val delta = max - min
    val h = when {
        delta == 0f -> 0f
        max == r -> 60f * (((g - b) / delta) % 6f)
        max == g -> 60f * (((b - r) / delta) + 2f)
        else -> 60f * (((r - g) / delta) + 4f)
    }.let { if (it < 0f) it + 360f else it }
    val s = if (max == 0f) 0f else delta / max
    return Hsv(h, s, max)
}

private fun hsvToColor(h: Float, s: Float, v: Float): Color {
    val hh = ((h % 360f) + 360f) % 360f
    val ss = s.coerceIn(0f, 1f)
    val vv = v.coerceIn(0f, 1f)
    val c = vv * ss
    val x = c * (1f - abs((hh / 60f) % 2f - 1f))
    val m = vv - c
    val (r1, g1, b1) = when {
        hh < 60f -> Triple(c, x, 0f)
        hh < 120f -> Triple(x, c, 0f)
        hh < 180f -> Triple(0f, c, x)
        hh < 240f -> Triple(0f, x, c)
        hh < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(
        red = (r1 + m).coerceIn(0f, 1f),
        green = (g1 + m).coerceIn(0f, 1f),
        blue = (b1 + m).coerceIn(0f, 1f),
        alpha = 1f,
    )
}

private fun colorToHex(color: Color): String {
    val r = (color.red * 255f + 0.5f).toInt().coerceIn(0, 255)
    val g = (color.green * 255f + 0.5f).toInt().coerceIn(0, 255)
    val b = (color.blue * 255f + 0.5f).toInt().coerceIn(0, 255)
    return r.toString(16).padStart(2, '0').uppercase() +
        g.toString(16).padStart(2, '0').uppercase() +
        b.toString(16).padStart(2, '0').uppercase()
}

private fun parseHexColor(hex6: String): Color? {
    if (hex6.length != 6) return null
    val rgb = hex6.toLongOrNull(16) ?: return null
    return Color(0xFF000000L or rgb)
}
