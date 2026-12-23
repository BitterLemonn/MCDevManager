package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CommunityLayoutMetricsTest {

    @Test
    fun resolvesLayoutModeFromActualContainerWidth() {
        assertEquals(CommunityLayoutMode.COMPACT, CommunityLayoutMetrics.resolveMode(320f))
        assertEquals(CommunityLayoutMode.COMPACT, CommunityLayoutMetrics.resolveMode(520f))
        assertEquals(CommunityLayoutMode.COMPACT, CommunityLayoutMetrics.resolveMode(639f))
        assertEquals(CommunityLayoutMode.MEDIUM, CommunityLayoutMetrics.resolveMode(640f))
        assertEquals(CommunityLayoutMode.MEDIUM, CommunityLayoutMetrics.resolveMode(760f))
        assertEquals(CommunityLayoutMode.MEDIUM, CommunityLayoutMetrics.resolveMode(839f))
        assertEquals(CommunityLayoutMode.EXPANDED, CommunityLayoutMetrics.resolveMode(840f))
        assertEquals(CommunityLayoutMode.EXPANDED, CommunityLayoutMetrics.resolveMode(1280f))
        assertEquals(CommunityLayoutMode.EXPANDED, CommunityLayoutMetrics.resolveMode(1920f))
    }

    @Test
    fun horizontalPaddingsScaleSmoothlyAcrossAllWidths() {
        assertEquals(12f, CommunityLayoutMetrics.compactHorizontalPaddingDp(320f))
        assertEquals(16f, CommunityLayoutMetrics.compactHorizontalPaddingDp(412f))
        assertEquals(20f, CommunityLayoutMetrics.compactHorizontalPaddingDp(600f))

        assertEquals(16f, CommunityLayoutMetrics.mediumHorizontalPaddingDp(640f))
        assertEquals(20f, CommunityLayoutMetrics.mediumHorizontalPaddingDp(760f))

        assertEquals(16f, CommunityLayoutMetrics.expandedHorizontalPaddingDp(840f))
        assertEquals(20f, CommunityLayoutMetrics.expandedHorizontalPaddingDp(1080f))
        assertEquals(24f, CommunityLayoutMetrics.expandedHorizontalPaddingDp(1440f))
    }

    @Test
    fun expandedMasterAndDetailMaintainComfortableWidths() {
        val widths = listOf(840f, 920f, 1024f, 1280f, 1440f, 1920f, 2560f)
        for (width in widths) {
            val workbench = width.coerceAtMost(CommunityLayoutMetrics.EXPANDED_MAX_WIDTH_DP)
            val horizontalPadding = CommunityLayoutMetrics.expandedHorizontalPaddingDp(width) * 2f
            val paneGap = CommunityLayoutMetrics.expandedPaneGapDp(width) * 2f + 1f
            val master = CommunityLayoutMetrics.expandedMasterWidthDp(width)
            val detail = workbench - horizontalPadding - paneGap - master

            assertTrue(master in 320f..440f, "width=$width master=$master")
            assertTrue(detail >= 460f, "width=$width detail=$detail")
        }
    }

    @Test
    fun shortHeightHidesHeroAndPreservesListSpace() {
        assertTrue(CommunityLayoutMetrics.expandedShouldHideHero(containerHeightDp = 480f, isFilterExpanded = false))
        assertTrue(CommunityLayoutMetrics.expandedShouldHideHero(containerHeightDp = 620f, isFilterExpanded = true))
        assertFalse(CommunityLayoutMetrics.expandedShouldHideHero(containerHeightDp = 620f, isFilterExpanded = false))
        assertFalse(CommunityLayoutMetrics.expandedShouldHideHero(containerHeightDp = 800f, isFilterExpanded = true))

        val filterHeight = CommunityLayoutMetrics.expandedFilterMaxHeightDp(
            containerHeightDp = 600f,
            heroHidden = true
        )
        assertEquals(316f, filterHeight)

        val minClamped = CommunityLayoutMetrics.expandedFilterMaxHeightDp(
            containerHeightDp = 360f,
            heroHidden = true
        )
        assertEquals(120f, minClamped)
    }
}
