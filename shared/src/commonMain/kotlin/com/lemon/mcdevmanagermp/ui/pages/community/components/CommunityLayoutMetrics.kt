package com.lemon.mcdevmanagermp.ui.pages.community.components

/**
 * 互动管理（玩家反馈 / 组件评论）基于实际容器宽度的布局档位。
 *
 * 由于 MainPage 在 Medium/Expanded 下会占用 80dp~240dp 侧边导航栏，
 * 必须以页面根容器 BoxWithConstraints 的 maxWidth 判定档位，避免双栏被挤压。
 */
internal enum class CommunityLayoutMode {
    COMPACT,
    MEDIUM,
    EXPANDED
}

/**
 * 互动管理多宽度响应式的统一断点与尺寸计算工具。
 */
internal object CommunityLayoutMetrics {
    const val MEDIUM_BREAKPOINT_DP = 640f
    const val EXPANDED_BREAKPOINT_DP = 840f

    const val COMPACT_MAX_WIDTH_DP = 640f
    const val MEDIUM_MAX_WIDTH_DP = 900f
    const val EXPANDED_MAX_WIDTH_DP = 1480f
    const val DETAIL_MAX_READING_WIDTH_DP = 820f
    const val DETAIL_HEADER_STACK_BREAKPOINT_DP = 380f

    const val MASTER_MIN_WIDTH_DP = 320f
    const val MASTER_MAX_WIDTH_DP = 440f
    const val MASTER_RATIO = 0.36f

    const val EXPANDED_HIDE_HERO_FILTER_HEIGHT_DP = 680f
    const val EXPANDED_COMPACT_HEIGHT_DP = 520f

    /** 根据页面实际可用宽度决定布局档位。 */
    fun resolveMode(containerWidthDp: Float): CommunityLayoutMode = when {
        containerWidthDp >= EXPANDED_BREAKPOINT_DP -> CommunityLayoutMode.EXPANDED
        containerWidthDp >= MEDIUM_BREAKPOINT_DP -> CommunityLayoutMode.MEDIUM
        else -> CommunityLayoutMode.COMPACT
    }

    /** 单栏模式水平内边距（极窄屏收敛至 12dp，中等窄屏放宽至 20dp）。 */
    fun compactHorizontalPaddingDp(containerWidthDp: Float): Float = when {
        containerWidthDp < 380f -> 12f
        containerWidthDp < 600f -> 16f
        else -> 20f
    }

    /** 中等宽度双列网格水平内边距。 */
    fun mediumHorizontalPaddingDp(containerWidthDp: Float): Float =
        if (containerWidthDp < 700f) 16f else 20f

    /** 双栏模式工作台水平外边距。 */
    fun expandedHorizontalPaddingDp(containerWidthDp: Float): Float = when {
        containerWidthDp < 1000f -> 16f
        containerWidthDp < 1200f -> 20f
        else -> 24f
    }

    /** 双栏分隔线两侧间距。 */
    fun expandedPaneGapDp(containerWidthDp: Float): Float =
        if (containerWidthDp < 1000f) 12f else 16f

    /**
     * 计算双栏左侧列表栏宽度：先限制工作台最大宽度，再扣除水平边距，
     * 按比例伸缩并收敛在 320dp~440dp，保障左右两栏均保持舒适阅读宽度。
     */
    fun expandedMasterWidthDp(containerWidthDp: Float): Float {
        val workbenchWidth = containerWidthDp.coerceAtMost(EXPANDED_MAX_WIDTH_DP)
        val horizontalPadding = expandedHorizontalPaddingDp(containerWidthDp) * 2f
        val effectiveWidth = (workbenchWidth - horizontalPadding).coerceAtLeast(0f)
        return (effectiveWidth * MASTER_RATIO).coerceIn(MASTER_MIN_WIDTH_DP, MASTER_MAX_WIDTH_DP)
    }

    /** 判断双栏左侧是否需要临时收起顶部概览卡以腾出筛选/列表空间。 */
    fun expandedShouldHideHero(containerHeightDp: Float, isFilterExpanded: Boolean): Boolean =
        containerHeightDp < EXPANDED_COMPACT_HEIGHT_DP ||
            (isFilterExpanded && containerHeightDp < EXPANDED_HIDE_HERO_FILTER_HEIGHT_DP)

    /** 计算双栏左侧筛选展开面板最大高度，确保列表区域始终保留可用高度。 */
    fun expandedFilterMaxHeightDp(
        containerHeightDp: Float,
        heroHidden: Boolean,
        headerWithHeroDp: Float = 216f,
        headerWithoutHeroDp: Float = 128f,
        minListReserveDp: Float = 156f,
        minPanelHeightDp: Float = 120f
    ): Float {
        val headerReserve = if (heroHidden) headerWithoutHeroDp else headerWithHeroDp
        return (containerHeightDp - headerReserve - minListReserveDp).coerceAtLeast(minPanelHeightDp)
    }
}
