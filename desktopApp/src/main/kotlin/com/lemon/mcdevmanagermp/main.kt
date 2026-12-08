package com.lemon.mcdevmanagermp

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.lemon.mcdevmanagermp.ui.computeWorkAreaBounds
import com.lemon.mcdevmanagermp.ui.isJbrCustomTitleBarAvailable
import com.lemon.mcdevmanagermp.utils.CrashHandler
import org.jetbrains.skia.Image
import java.awt.Dimension
import java.awt.GraphicsEnvironment
import java.awt.Rectangle
import java.awt.Toolkit
import java.util.prefs.Preferences

private const val KEY_X = "window_x"
private const val KEY_Y = "window_y"
private const val KEY_WIDTH = "window_width"
private const val KEY_HEIGHT = "window_height"
private const val KEY_MAXIMIZED = "window_maximized"
private const val MIN_WINDOW_WIDTH = 360
private const val MIN_WINDOW_HEIGHT = 480

private val prefs = Preferences.userRoot().node("mcdevmanagermpr/window")

internal fun isWindowPositionVisible(
    x: Int,
    y: Int,
    width: Int,
    height: Int,
    screenWorkAreas: List<Rectangle>
): Boolean {
    if (screenWorkAreas.isEmpty()) return false
    // 至少保证窗口顶部标题栏有足够区域落在某一可用屏幕的工作区内
    val titleProbe = Rectangle(x, y, width.coerceAtLeast(1), 40.coerceAtMost(height.coerceAtLeast(1)))
    return screenWorkAreas.any { area ->
        val intersection = area.intersection(titleProbe)
        !intersection.isEmpty && intersection.width >= 80 && intersection.height >= 20
    }
}

private fun currentScreenWorkAreas(): List<Rectangle> {
    val env = GraphicsEnvironment.getLocalGraphicsEnvironment()
    val toolkit = Toolkit.getDefaultToolkit()
    return env.screenDevices.mapNotNull { device ->
        val gc = device.defaultConfiguration ?: return@mapNotNull null
        computeWorkAreaBounds(gc.bounds, toolkit.getScreenInsets(gc))
    }
}

private fun loadWindowState(): Triple<DpSize, WindowPosition, WindowPlacement> {
    val width = prefs.getInt(KEY_WIDTH, 1200).coerceAtLeast(MIN_WINDOW_WIDTH)
    val height = prefs.getInt(KEY_HEIGHT, 750).coerceAtLeast(MIN_WINDOW_HEIGHT)
    val x = prefs.getInt(KEY_X, Int.MIN_VALUE)
    val y = prefs.getInt(KEY_Y, Int.MIN_VALUE)
    val maximized = prefs.getBoolean(KEY_MAXIMIZED, false)

    val size = DpSize(width.dp, height.dp)
    val hasSavedPosition = x != Int.MIN_VALUE && y != Int.MIN_VALUE
    val position = if (hasSavedPosition && isWindowPositionVisible(x, y, width, height, currentScreenWorkAreas())) {
        WindowPosition(x.dp, y.dp)
    } else {
        WindowPosition.PlatformDefault
    }
    val placement = if (maximized) WindowPlacement.Maximized else WindowPlacement.Floating
    return Triple(size, position, placement)
}

private fun saveWindowState(state: WindowState) {
    prefs.putBoolean(KEY_MAXIMIZED, state.placement == WindowPlacement.Maximized)
    if (state.placement == WindowPlacement.Floating) {
        prefs.putInt(KEY_WIDTH, state.size.width.value.toInt())
        prefs.putInt(KEY_HEIGHT, state.size.height.value.toInt())
        val pos = state.position
        if (pos.isSpecified) {
            prefs.putInt(KEY_X, pos.x.value.toInt())
            prefs.putInt(KEY_Y, pos.y.value.toInt())
        }
    }
}

private fun loadAppIcon(): ImageBitmap? {
    return try {
        val stream = Thread.currentThread().contextClassLoader
            ?.getResourceAsStream("icon.png")
        val bytes = stream?.readAllBytes() ?: return null
        Image.makeFromEncoded(bytes).toComposeImageBitmap()
    } catch (_: Exception) {
        null
    }
}

private fun configureWindowsRenderApiIfNeeded(useNativeTitleBar: Boolean) {
    val isWindows = System.getProperty("os.name", "").lowercase().contains("win")
    if (!useNativeTitleBar || !isWindows) return
    if (!System.getProperty("skiko.renderApi").isNullOrBlank()) return
    if (!System.getenv("SKIKO_RENDER_API").isNullOrBlank()) return
    // Windows 非透明窗口在分数 DPI 缩放下，Direct3D 的 DXGI_SCALING_STRETCH 会因
    // SwapChain 与子 HWND 存在 1~2px 偏差导致整窗双线性拉伸模糊；改用 OpenGL 按 1:1 物理像素绘制
    System.setProperty("skiko.renderApi", "OPENGL")
}

fun main() {
    System.setProperty("java.net.useSystemProxies", "true")
    val useNativeTitleBar = isJbrCustomTitleBarAvailable()
    configureWindowsRenderApiIfNeeded(useNativeTitleBar)
    CrashHandler.init()

    application {
        val (size, position, placement) = loadWindowState()
        val windowState = rememberWindowState(
            placement = placement,
            position = position,
            size = size
        )

        val appIcon = remember { loadAppIcon() }

        val onCloseRequest = {
            saveWindowState(windowState)
            exitApplication()
        }

        Window(
            onCloseRequest = onCloseRequest,
            state = windowState,
            title = "开发者内容管理器",
            icon = appIcon?.let { BitmapPainter(it) },
            undecorated = !useNativeTitleBar,
            transparent = !useNativeTitleBar,
        ) {
            LaunchedEffect(window) {
                window.minimumSize = Dimension(MIN_WINDOW_WIDTH, MIN_WINDOW_HEIGHT)
            }
            DesktopRoot(
                windowState = windowState,
                title = "开发者内容管理器",
                useNativeTitleBar = useNativeTitleBar,
                onClose = onCloseRequest,
            )
        }
    }
}
