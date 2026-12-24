package com.lemon.mcdevmanagermp.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.window.WindowDraggableArea
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import com.jetbrains.JBR
import java.awt.Frame
import java.awt.Insets
import java.awt.Rectangle
import java.awt.Toolkit
import java.awt.event.ComponentAdapter
import java.awt.event.ComponentEvent
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import java.awt.event.WindowStateListener

private val BAR_HEIGHT = 32.dp
private val BUTTON_WIDTH = 46.dp
private val ICON_STROKE = 1.dp
private val ICON_CORNER = 1.dp

/**
 * 检测当前运行时是否支持 JetBrains Runtime 的原生自定义标题栏能力。
 * 仅在 Windows / macOS 下启用；Linux 或标准 OpenJDK 环境自动降级为无边框自绘标题栏。
 */
internal fun isJbrCustomTitleBarAvailable(): Boolean {
    val os = System.getProperty("os.name", "").lowercase()
    if (!os.contains("win") && !os.contains("mac")) return false
    return runCatching {
        JBR.isAvailable() && JBR.isWindowDecorationsSupported()
    }.getOrDefault(false)
}

/**
 * 根据显示器物理边界与系统任务栏/Dock 边距计算最大化可用的工作区矩形。
 */
internal fun computeWorkAreaBounds(screenBounds: Rectangle, screenInsets: Insets): Rectangle =
    Rectangle(
        screenBounds.x + screenInsets.left,
        screenBounds.y + screenInsets.top,
        (screenBounds.width - screenInsets.left - screenInsets.right).coerceAtLeast(1),
        (screenBounds.height - screenInsets.top - screenInsets.bottom).coerceAtLeast(1),
    )

/**
 * 桌面标题栏入口：
 * - [useNativeTitleBar] 为 true 时走 JBR CustomTitleBar，保留原生窗口帧、工作区最大化、Aero Snap 与系统三键；
 * - 否则降级为无边框自绘标题栏，并限制最大化边界在当前屏幕工作区内。
 */
@Composable
fun FrameWindowScope.DesktopTitleBar(
    title: String,
    state: WindowState,
    useNativeTitleBar: Boolean,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (useNativeTitleBar) {
        NativeJbrTitleBar(modifier = modifier)
    } else {
        FallbackUndecoratedTitleBar(
            state = state,
            onClose = onClose,
            modifier = modifier,
        )
    }
}

@Composable
private fun FrameWindowScope.NativeJbrTitleBar(
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val surfaceColor = scheme.surface
    val isDark = surfaceColor.luminance() < 0.5f
    val decorations = remember { JBR.getWindowDecorations() }
    val customTitleBar = remember(decorations) { decorations.createCustomTitleBar() }
    var leftInset by remember { mutableFloatStateOf(0f) }
    var rightInset by remember { mutableFloatStateOf(0f) }

    DisposableEffect(window, customTitleBar, isDark, surfaceColor) {
        customTitleBar.height = BAR_HEIGHT.value
        customTitleBar.putProperty("controls.dark", isDark)
        customTitleBar.putProperty("controls.visible", true)
        decorations.setCustomTitleBar(window, customTitleBar)
        window.background = java.awt.Color(surfaceColor.toArgb(), false)
        leftInset = customTitleBar.leftInset
        rightInset = customTitleBar.rightInset
        onDispose {}
    }

    // 告知 JBR：鼠标位于标题栏空白区时交由系统处理（原生拖拽、双击最大化、Aero Snap），客户区保留给 Compose
    DisposableEffect(window, customTitleBar) {
        val barHeightPx = BAR_HEIGHT.value
        customTitleBar.forceHitTest(false)
        val listener = object : MouseAdapter() {
            override fun mouseEntered(e: MouseEvent) = updateHitTest(e)
            override fun mousePressed(e: MouseEvent) = updateHitTest(e)
            override fun mouseReleased(e: MouseEvent) = updateHitTest(e)
            override fun mouseDragged(e: MouseEvent) = updateHitTest(e)
            override fun mouseMoved(e: MouseEvent) = updateHitTest(e)

            private fun updateHitTest(e: MouseEvent) {
                customTitleBar.forceHitTest(e.y >= barHeightPx)
            }
        }
        window.addMouseListener(listener)
        window.addMouseMotionListener(listener)
        onDispose {
            window.removeMouseListener(listener)
            window.removeMouseMotionListener(listener)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .background(surfaceColor),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leftInset > 0f) {
            Spacer(modifier = Modifier.width(leftInset.dp))
        }
        Spacer(modifier = Modifier.weight(1f).fillMaxHeight())
        if (rightInset > 0f) {
            Spacer(modifier = Modifier.width(rightInset.dp))
        }
    }
}

@Composable
private fun FrameWindowScope.FallbackUndecoratedTitleBar(
    state: WindowState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    val maximized = state.placement == WindowPlacement.Maximized

    // 降级无边框模式下，将最大化边界限制在当前显示器工作区内，避免覆盖任务栏
    DisposableEffect(window) {
        val syncWorkArea = {
            val gc = window.graphicsConfiguration
            if (gc != null) {
                val workArea = computeWorkAreaBounds(
                    gc.bounds,
                    Toolkit.getDefaultToolkit().getScreenInsets(gc),
                )
                if (window.maximizedBounds != workArea) {
                    window.maximizedBounds = workArea
                }
            }
        }
        syncWorkArea()
        val componentListener = object : ComponentAdapter() {
            override fun componentMoved(e: ComponentEvent?) = syncWorkArea()
            override fun componentResized(e: ComponentEvent?) = syncWorkArea()
        }
        val stateListener = WindowStateListener { e ->
            if ((e.newState and Frame.MAXIMIZED_BOTH) != 0) {
                syncWorkArea()
            }
        }
        window.addComponentListener(componentListener)
        window.addWindowStateListener(stateListener)
        onDispose {
            window.removeComponentListener(componentListener)
            window.removeWindowStateListener(stateListener)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BAR_HEIGHT)
            .background(scheme.surface),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WindowDraggableArea(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onDoubleTap = {
                            state.placement =
                                if (state.placement == WindowPlacement.Maximized) WindowPlacement.Floating
                                else WindowPlacement.Maximized
                        }
                    )
                },
        )

        CaptionButton(onClick = { state.isMinimized = true }) { fg ->
            MinimizeIcon(fg)
        }
        CaptionButton(
            onClick = {
                state.placement =
                    if (maximized) WindowPlacement.Floating else WindowPlacement.Maximized
            }
        ) { fg ->
            if (maximized) RestoreIcon(fg) else MaximizeIcon(fg)
        }
        CaptionButton(onClick = onClose, isClose = true) { fg ->
            CloseIcon(fg)
        }
    }
}

@Composable
private fun CaptionButton(
    onClick: () -> Unit,
    isClose: Boolean = false,
    content: @Composable (fg: Color) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val scheme = MaterialTheme.colorScheme

    val targetBg = when {
        isClose && hovered -> Color(0xFFC42B1C)
        hovered -> scheme.onSurface.copy(alpha = 0.08f)
        else -> Color.Transparent
    }
    val targetFg = when {
        isClose && hovered -> Color.White
        hovered -> scheme.onSurface
        else -> scheme.onSurfaceVariant
    }
    val bg by animateColorAsState(targetBg, label = "captionButtonBg")
    val fg by animateColorAsState(targetFg, label = "captionButtonFg")

    Box(
        modifier = Modifier
            .size(width = BUTTON_WIDTH, height = BAR_HEIGHT)
            .hoverable(interaction)
            .background(bg)
            .pointerInput(onClick) { detectTapGestures(onTap = { onClick() }) },
        contentAlignment = Alignment.Center,
    ) {
        content(fg)
    }
}

@Composable
private fun MinimizeIcon(color: Color) {
    Box(
        Modifier.size(12.dp).drawBehind {
            drawLine(
                color = color,
                start = Offset(size.width * 0.2f, size.height * 0.5f),
                end = Offset(size.width * 0.8f, size.height * 0.5f),
                strokeWidth = ICON_STROKE.toPx(),
                cap = StrokeCap.Round,
            )
        }
    )
}

@Composable
private fun MaximizeIcon(color: Color) {
    Box(
        Modifier.size(12.dp).drawBehind {
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width * 0.2f, size.height * 0.2f),
                size = Size(size.width * 0.6f, size.height * 0.6f),
                style = Stroke(width = ICON_STROKE.toPx()),
                cornerRadius = CornerRadius(ICON_CORNER.toPx()),
            )
        }
    )
}

@Composable
private fun RestoreIcon(color: Color) {
    Box(
        Modifier.size(12.dp).drawBehind {
            val s = size.width * 0.6f
            // ponytail: 后画的覆盖前画的；先画背(右下)再画前(左上)，让左上角完整
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width * 0.2f, size.height * 0.2f),
                size = Size(s, s),
                style = Stroke(width = ICON_STROKE.toPx()),
                cornerRadius = CornerRadius(ICON_CORNER.toPx()),
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(0f, 0f),
                size = Size(s, s),
                style = Stroke(width = ICON_STROKE.toPx()),
                cornerRadius = CornerRadius(ICON_CORNER.toPx()),
            )
        }
    )
}

@Composable
private fun CloseIcon(color: Color) {
    Box(
        Modifier.size(12.dp).drawBehind {
            val pad = size.width * 0.2f
            drawLine(
                color = color,
                start = Offset(pad, pad),
                end = Offset(size.width - pad, size.height - pad),
                strokeWidth = ICON_STROKE.toPx(),
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color,
                start = Offset(size.width - pad, pad),
                end = Offset(pad, size.height - pad),
                strokeWidth = ICON_STROKE.toPx(),
                cap = StrokeCap.Round,
            )
        }
    )
}
