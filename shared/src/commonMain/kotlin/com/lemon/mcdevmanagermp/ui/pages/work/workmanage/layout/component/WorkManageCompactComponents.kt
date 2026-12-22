package com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemActionEnum
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemStatusEnum
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.ui.components.FinanceBadgeTone
import com.lemon.mcdevmanagermp.ui.components.FinanceShimmerBlock
import com.lemon.mcdevmanagermp.ui.components.resolveColors
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.work.CompactSubmissionQuotaBar
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageScope
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageState
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageSummary
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkStatusFilter
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.splitCardActions
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * 窄屏资源管理固定顶部控制区：
 * 将导航栏、搜索框、活跃/归档切换、状态统计快筛与分布进度条合并为紧凑吸顶头，
 * 滚动浏览列表时仍可随时切换筛选与检索，同时避免重复统计与多余描边。
 */
@Composable
internal fun CompactWorkManageHeader(
    state: WorkManageState,
    isScrolled: Boolean,
    statusBarTop: Dp,
    onBack: () -> Unit,
    onAddWork: () -> Unit,
    onOpenAddArchive: () -> Unit,
    onRefresh: () -> Unit,
    onSelectScope: (WorkManageScope) -> Unit,
    onSelectFilter: (WorkStatusFilter) -> Unit,
    onQueryChange: (String) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val isRefreshing = state.isLoading || state.isRefreshing
    val dividerColor by animateColorAsState(
        targetValue = if (isScrolled) colors.outlineVariant.copy(alpha = 0.65f) else Color.Transparent,
        animationSpec = tween(180),
        label = "compact_work_header_divider"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
    ) {
        Spacer(Modifier.height(statusBarTop))

        // 紧凑顶栏：返回 + 标题 + 归档/刷新/新增
        CompactWorkTopBar(
            isRefreshing = isRefreshing,
            canAddArchive = state.canAddArchive,
            onBack = onBack,
            onAddWork = onAddWork,
            onOpenAddArchive = onOpenAddArchive,
            onRefresh = onRefresh
        )

        // 搜索框与活跃/归档切换同行排布
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompactWorkSearchField(
                    query = state.searchQuery,
                    onQueryChange = onQueryChange,
                    modifier = Modifier.weight(1f)
                )
                CompactScopeSegmentedSwitch(
                    selectedScope = state.scope,
                    activeCount = state.summary.activeCount,
                    archivedCount = state.summary.archivedCount,
                    onSelectScope = onSelectScope
                )
            }

            // 单行状态统计快筛条
            CompactStatusFilterRow(
                state = state,
                onSelectFilter = onSelectFilter
            )

            // 极细状态占比微条
            val scopedCount = state.scopedItems.size
            if (scopedCount > 0) {
                CompactStatusDistributionBar(
                    summary = state.summary,
                    selectedFilter = state.statusFilter
                )
            }

            // 本月新作品首次提审额度紧凑胶囊条
            if (state.submissionQuotas.isNotEmpty()) {
                CompactSubmissionQuotaBar(quotas = state.submissionQuotas)
            }

            // 已归档视图精简单行提示
            AnimatedVisibility(
                visible = state.scope == WorkManageScope.ARCHIVED,
                enter = expandVertically(tween(180)) + fadeIn(tween(150)),
                exit = shrinkVertically(tween(150)) + fadeOut(tween(120))
            ) {
                CompactArchiveHintRow(
                    canAddArchive = state.canAddArchive,
                    onOpenAddArchive = onOpenAddArchive
                )
            }

            // 激活筛选时的轻盈结果计数与一键重置
            AnimatedVisibility(
                visible = state.hasActiveFilters,
                enter = expandVertically(tween(160)) + fadeIn(tween(140)),
                exit = shrinkVertically(tween(140)) + fadeOut(tween(110))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "筛选结果 ${state.filteredItems.size} 项",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "清空筛选",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onClearFilters)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(8.dp))

        HorizontalDivider(
            thickness = 0.5.dp,
            color = dividerColor
        )
    }
}

@Composable
private fun CompactWorkTopBar(
    isRefreshing: Boolean,
    canAddArchive: Boolean,
    onBack: () -> Unit,
    onAddWork: () -> Unit,
    onOpenAddArchive: () -> Unit,
    onRefresh: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(start = 4.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = false, radius = 20.dp),
                    onClick = onBack
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "返回",
                tint = colors.textColor,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = "资源管理",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (canAddArchive) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(bounded = false, radius = 18.dp),
                            onClick = onOpenAddArchive
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Archive,
                        contentDescription = "添加归档",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = !isRefreshing,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, radius = 18.dp),
                        onClick = onRefresh
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(Modifier.width(4.dp))

            // 唯一高强调主动作：新增作品
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(colors.primaryContainer)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = onAddWork
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = "新增作品",
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactWorkSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(colors.surfaceContainerHigh)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = colors.onSurfaceVariant.copy(alpha = 0.78f),
            modifier = Modifier.size(16.dp)
        )
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (query.isEmpty()) {
                Text(
                    text = "搜名称或 ID",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant.copy(alpha = 0.68f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    color = colors.textColor,
                    fontSize = 13.sp
                ),
                cursorBrush = SolidColor(colors.primary),
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .clickable { onQueryChange("") },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "清空搜索",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactScopeSegmentedSwitch(
    selectedScope: WorkManageScope,
    activeCount: Int,
    archivedCount: Int,
    onSelectScope: (WorkManageScope) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .height(36.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(colors.surfaceContainerHigh)
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        CompactScopeSegment(
            label = "活跃",
            count = activeCount,
            selected = selectedScope == WorkManageScope.ACTIVE,
            onClick = { onSelectScope(WorkManageScope.ACTIVE) }
        )
        CompactScopeSegment(
            label = "归档",
            count = archivedCount,
            selected = selectedScope == WorkManageScope.ARCHIVED,
            onClick = { onSelectScope(WorkManageScope.ARCHIVED) }
        )
    }
}

@Composable
private fun CompactScopeSegment(
    label: String,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
        animationSpec = tween(150),
        label = "compact_scope_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(150),
        label = "compact_scope_fg"
    )

    Row(
        modifier = Modifier
            .height(30.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
        Text(
            text = "$count",
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            fontWeight = FontWeight.SemiBold,
            color = fg.copy(alpha = if (selected) 0.9f else 0.72f),
            maxLines = 1
        )
    }
}

/**
 * 窄屏状态筛选短标签与语义色映射：确保 5 项统计与筛选在常见手机宽度下尽量一屏全览。
 */
private fun WorkStatusFilter.compactLabel(): String = when (this) {
    WorkStatusFilter.ALL -> "全部"
    WorkStatusFilter.ONLINE -> "已上架"
    WorkStatusFilter.IN_PROGRESS -> "进行中"
    WorkStatusFilter.DRAFT -> "待提审"
    WorkStatusFilter.ATTENTION -> "异常/下架"
}

private fun WorkStatusFilter.badgeTone(): FinanceBadgeTone = when (this) {
    WorkStatusFilter.ALL -> FinanceBadgeTone.PRIMARY
    WorkStatusFilter.ONLINE -> FinanceBadgeTone.SECONDARY
    WorkStatusFilter.IN_PROGRESS -> FinanceBadgeTone.TERTIARY
    WorkStatusFilter.DRAFT -> FinanceBadgeTone.PRIMARY
    WorkStatusFilter.ATTENTION -> FinanceBadgeTone.ERROR
}

@Composable
private fun CompactStatusFilterRow(
    state: WorkManageState,
    onSelectFilter: (WorkStatusFilter) -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        WorkStatusFilter.entries.forEach { option ->
            val selected = state.statusFilter == option
            val count = state.countForFilter(option)
            val toneColors = option.badgeTone().resolveColors()
            val isAttention = option == WorkStatusFilter.ATTENTION
            val highlightAttention = isAttention && count > 0 && !selected

            val bg by animateColorAsState(
                targetValue = if (selected) toneColors.container else colors.surfaceContainerHigh,
                animationSpec = tween(150),
                label = "compact_filter_bg"
            )
            val fg by animateColorAsState(
                targetValue = when {
                    selected -> toneColors.content
                    highlightAttention -> colors.error
                    else -> colors.onSurfaceVariant
                },
                animationSpec = tween(150),
                label = "compact_filter_fg"
            )

            Row(
                modifier = Modifier
                    .height(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onSelectFilter(option) }
                    )
                    .padding(horizontal = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (option != WorkStatusFilter.ALL) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (selected) toneColors.content else toneColors.accent)
                    )
                }
                Text(
                    text = option.compactLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1
                )
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    color = fg.copy(alpha = if (selected || highlightAttention) 0.95f else 0.72f),
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 极细状态分布比例条：用 3dp 高度呈现当前作用域下四类状态分布，并联动高亮当前筛选段。
 */
@Composable
private fun CompactStatusDistributionBar(
    summary: WorkManageSummary,
    selectedFilter: WorkStatusFilter
) {
    val segments = listOf(
        Triple(WorkStatusFilter.ONLINE, summary.onlineCount, FinanceBadgeTone.SECONDARY.resolveColors().accent),
        Triple(WorkStatusFilter.IN_PROGRESS, summary.inProgressCount, FinanceBadgeTone.TERTIARY.resolveColors().accent),
        Triple(WorkStatusFilter.DRAFT, summary.draftCount, FinanceBadgeTone.PRIMARY.resolveColors().accent),
        Triple(WorkStatusFilter.ATTENTION, summary.attentionCount, FinanceBadgeTone.ERROR.resolveColors().accent)
    ).filter { it.second > 0 }

    if (segments.isEmpty()) return

    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.surfaceContainerHighest),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        segments.forEach { (filter, count, color) ->
            val emphasized = selectedFilter == WorkStatusFilter.ALL || selectedFilter == filter
            Box(
                modifier = Modifier
                    .weight(count.toFloat())
                    .height(3.dp)
                    .clip(RoundedCornerShape(50))
                    .alpha(if (emphasized) 0.9f else 0.22f)
                    .background(color)
            )
        }
    }
}

@Composable
private fun CompactArchiveHintRow(
    canAddArchive: Boolean,
    onOpenAddArchive: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surfaceContainerHighest)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Archive,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = "归档仅本地生效，不影响平台线上状态",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (canAddArchive) {
            Text(
                text = "批量归档",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenAddArchive)
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            )
        }
    }
}

/**
 * 窄屏紧凑作品卡片：
 * 采用无描边纯净圆角卡片与三行信息层级（标题+状态 / 价格与属性+ID / 关键时间+精简操作栏），
 * 完整时间和 ID 同时收纳在更多菜单头部摘要中，点击卡片本体可直接只读查看详情。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CompactWorkCard(
    item: ResourceData,
    isArchived: Boolean,
    canModifyArchive: Boolean,
    onActionClick: (WorkItemActionEnum) -> Unit,
    onToggleArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val status = item.getStatus()
    val actionSplit = remember(item.status, item.price, isArchived) {
        item.splitCardActions(isArchived = isArchived)
    }
    var menuExpanded by remember(item.itemId) { mutableStateOf(false) }

    val primaryTime = remember(item.status, item.createTime, item.applyReviewTime, item.onlineTime) {
        buildCompactWorkTimeLabel(item)
    }
    val allTimes = remember(item.createTime, item.applyReviewTime, item.onlineTime) {
        buildWorkTimeEntries(item)
    }
    val attrText = remember(item.isOriginal, item.syncPcFlag, item.priType) {
        buildList {
            if (item.isOriginal) add("原创")
            if (item.syncPcFlag) add("双端")
            if (item.isPrerequisite()) add("前置")
        }.joinToString(" · ")
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = { onActionClick(WorkItemActionEnum.VIEW_DETAIL) }
                )
                .padding(start = 12.dp, end = 12.dp, top = 11.dp, bottom = 9.dp)
        ) {
            // 第一行：标题 + 紧凑状态徽章
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.itemName.ifBlank { "未命名作品" },
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.5.sp,
                        lineHeight = 20.sp
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textColor,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                CompactStatusBadge(status = status)
            }

            // 第二行：价格 + 轻量属性文字 + 警示标签 + 右侧等宽 ID
            Spacer(Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    CompactPriceLabel(price = item.price, priceType = item.priceType)
                    if (attrText.isNotEmpty()) {
                        Text(
                            text = attrText,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant.copy(alpha = 0.8f),
                            maxLines = 1
                        )
                    }
                    if (item.weakOffline) {
                        Text(
                            text = "弱下架",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.scheme.onErrorContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(5.dp))
                                .background(colors.scheme.errorContainer)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
                if (item.itemId.isNotBlank()) {
                    Text(
                        text = "#${item.itemId}",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant.copy(alpha = 0.52f),
                        maxLines = 1
                    )
                }
            }

            // 第三行：左侧关键时间 + 右侧精简操作栏
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = primaryTime,
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (isArchived) {
                    CompactArchiveChipAction(
                        label = "移出归档",
                        enabled = canModifyArchive,
                        onClick = onToggleArchive
                    )
                } else {
                    // 整卡点击已触发只读查看详情，操作栏仅展示写操作
                    actionSplit.primary
                        ?.takeIf { it != WorkItemActionEnum.VIEW_DETAIL }
                        ?.let { primaryAction ->
                            CompactPrimaryActionChip(
                                action = primaryAction,
                                onClick = { onActionClick(primaryAction) }
                            )
                        }
                }

                // 更多操作菜单（头部附带完整 ID 与时间摘要）
                Box {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (menuExpanded) colors.secondaryContainer else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = { menuExpanded = true }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MoreVert,
                            contentDescription = "更多操作",
                            tint = if (menuExpanded) colors.onSecondaryContainer else colors.onSurfaceVariant,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        offset = DpOffset(0.dp, 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        containerColor = colors.surfaceContainerHigh,
                        tonalElevation = 0.dp,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.65f)),
                        modifier = Modifier.widthIn(min = 172.dp, max = 228.dp)
                    ) {
                        // 菜单顶部完整时间与 ID 摘要
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (item.itemId.isNotBlank()) {
                                Text(
                                    text = "ID ${item.itemId}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface
                                )
                            }
                            allTimes.forEach { entry ->
                                Text(
                                    text = entry,
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant.copy(alpha = 0.8f)
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = colors.outlineVariant.copy(alpha = 0.5f)
                        )

                        val normalOverflow = actionSplit.overflow.filter { it != WorkItemActionEnum.DELETE }
                        val hasDelete = WorkItemActionEnum.DELETE in actionSplit.overflow

                        normalOverflow.forEach { action ->
                            WorkCardMenuRow(
                                label = action.label,
                                icon = actionIcon(action),
                                onClick = {
                                    menuExpanded = false
                                    onActionClick(action)
                                }
                            )
                        }

                        if (normalOverflow.isNotEmpty()) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = colors.outlineVariant.copy(alpha = 0.5f)
                            )
                        }

                        WorkCardMenuRow(
                            label = if (isArchived) "移出归档" else "加入归档",
                            icon = if (isArchived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                            enabled = canModifyArchive,
                            onClick = {
                                menuExpanded = false
                                onToggleArchive()
                            }
                        )

                        if (hasDelete) {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                color = colors.outlineVariant.copy(alpha = 0.5f)
                            )
                            WorkCardMenuRow(
                                label = WorkItemActionEnum.DELETE.label,
                                icon = Icons.Filled.Delete,
                                isDestructive = true,
                                onClick = {
                                    menuExpanded = false
                                    onActionClick(WorkItemActionEnum.DELETE)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactStatusBadge(status: WorkItemStatusEnum) {
    val pair = status.toBadgeTone().resolveColors()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(pair.container)
            .padding(horizontal = 7.dp, vertical = 2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(pair.accent)
        )
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = pair.content,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactPriceLabel(price: Int, priceType: String) {
    val colors = LocalAppColors.current
    val text = priceText(price, priceType)
    if (price <= 0) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colors.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1
        )
    } else {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = colors.onSecondaryContainer,
            maxLines = 1,
            modifier = Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(colors.secondaryContainer)
                .padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}

@Composable
private fun CompactPrimaryActionChip(
    action: WorkItemActionEnum,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val (bg, fg) = when (action) {
        WorkItemActionEnum.CANCEL_REVIEW,
        WorkItemActionEnum.CANCEL_TEST -> colors.scheme.tertiaryContainer to colors.scheme.onTertiaryContainer

        else -> colors.primaryContainer to colors.onPrimaryContainer
    }

    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = action.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1
        )
    }
}

@Composable
private fun CompactArchiveChipAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val bg = if (enabled) colors.secondaryContainer else colors.surfaceContainerHighest
    val fg = if (enabled) colors.onSecondaryContainer else colors.onSurfaceVariant.copy(alpha = 0.45f)
    Box(
        modifier = Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(
                enabled = enabled,
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1
        )
    }
}

/**
 * 为窄屏卡片挑选最具业务参考价值的单一时间文案：
 * 已上架优先上线时间，非草稿且有提审时间时优先提审时间，其余回退创建时间。
 */
internal fun buildCompactWorkTimeLabel(item: ResourceData): String = when {
    item.getStatus() == WorkItemStatusEnum.ONLINE && isValidTime(item.onlineTime) ->
        "上线 ${formatDate(item.onlineTime)}"

    item.getStatus() != WorkItemStatusEnum.INIT && isValidTime(item.applyReviewTime) ->
        "提审 ${formatDate(item.applyReviewTime)}"

    isValidTime(item.onlineTime) ->
        "上线 ${formatDate(item.onlineTime)}"

    else ->
        "创建 ${formatDate(item.createTime)}"
}

/**
 * 与窄屏紧凑卡片高度匹配的加载骨架列表。
 */
@Composable
internal fun CompactWorkSkeletonList(
    count: Int = 5,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(count) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = colors.surfaceContainerHigh
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FinanceShimmerBlock(modifier = Modifier.width(160.dp).height(16.dp))
                        FinanceShimmerBlock(
                            modifier = Modifier.width(58.dp).height(18.dp),
                            cornerRadius = 9.dp
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FinanceShimmerBlock(modifier = Modifier.width(116.dp).height(13.dp))
                        FinanceShimmerBlock(modifier = Modifier.width(48.dp).height(12.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FinanceShimmerBlock(modifier = Modifier.width(88.dp).height(12.dp))
                        FinanceShimmerBlock(
                            modifier = Modifier.width(54.dp).height(24.dp),
                            cornerRadius = 7.dp
                        )
                    }
                }
            }
        }
    }
}
