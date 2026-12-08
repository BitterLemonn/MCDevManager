package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.ui.computeWorkAreaBounds
import com.lemon.mcdevmanagermp.ui.isJbrCustomTitleBarAvailable
import java.awt.Insets
import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DesktopWindowChromeTest {

    @Test
    fun computeWorkAreaBoundsExcludesTaskbarOnAnyEdge() {
        val primary = Rectangle(0, 0, 1920, 1080)
        assertEquals(
            Rectangle(0, 0, 1920, 1032),
            computeWorkAreaBounds(primary, Insets(0, 0, 48, 0))
        )
        assertEquals(
            Rectangle(60, 0, 1860, 1080),
            computeWorkAreaBounds(primary, Insets(0, 60, 0, 0))
        )
        assertEquals(
            Rectangle(0, 40, 1920, 1040),
            computeWorkAreaBounds(primary, Insets(40, 0, 0, 0))
        )
        // 自动隐藏任务栏时 insets 为 0
        assertEquals(primary, computeWorkAreaBounds(primary, Insets(0, 0, 0, 0)))
    }

    @Test
    fun computeWorkAreaBoundsSupportsNegativeSecondaryMonitor() {
        val leftMonitor = Rectangle(-1920, 0, 1920, 1080)
        assertEquals(
            Rectangle(-1920, 0, 1920, 1040),
            computeWorkAreaBounds(leftMonitor, Insets(0, 0, 40, 0))
        )
    }

    @Test
    fun windowPositionVisibilitySupportsNegativeCoordinatesAndRejectsDisconnectedScreens() {
        val screens = listOf(
            Rectangle(-1920, 0, 1920, 1040),
            Rectangle(0, 0, 2560, 1400),
        )
        assertTrue(isWindowPositionVisible(x = 100, y = 100, width = 1200, height = 750, screenWorkAreas = screens))
        assertTrue(isWindowPositionVisible(x = -1600, y = 120, width = 1200, height = 750, screenWorkAreas = screens))
        // 拔掉右侧或更远显示器后，原坐标不再可见
        assertFalse(isWindowPositionVisible(x = 3000, y = 100, width = 1200, height = 750, screenWorkAreas = screens))
        // 仅露出极窄边缘（不足以拖拽标题栏）视为不可见
        assertFalse(isWindowPositionVisible(x = 2540, y = 100, width = 1200, height = 750, screenWorkAreas = screens))
    }

    @Test
    fun jbrAvailabilityMatchesCurrentRuntimeAndOs() {
        val os = System.getProperty("os.name", "").lowercase()
        val vendor = System.getProperty("java.vendor", "").lowercase()
        val supported = isJbrCustomTitleBarAvailable()
        if ((os.contains("win") || os.contains("mac")) && vendor.contains("jetbrains")) {
            assertTrue(supported, "在 Windows/macOS 的 JetBrains Runtime 下应启用原生自定义标题栏")
        } else {
            assertFalse(supported)
        }
    }
}
