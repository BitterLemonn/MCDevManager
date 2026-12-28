package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SecondaryScrollableTabRow
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.consts.enums.priceTypeLabel
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemVO
import com.lemon.mcdevmanagermp.ui.components.CollapsingTopBar
import com.lemon.mcdevmanagermp.ui.components.RichHtmlText
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DISCOUNT_PAGE_SIZE
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityAction
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountPlayTab
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.SINGLE_MAX_SUBMIT_COUNT
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.buildModuleStandardRules
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.discountActivityTypeTitle
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatDiscountActivityRange
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatDiscountTimestamp
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.meaningfulActivityHtml
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.resolveSingleItemPartitionName
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.resolveSingleItemPartitionStatusLabel
import com.lemon.mcdevmanagermp.ui.theme.AppColors
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlin.math.ceil
import kotlin.time.Clock

// ==================== 语义状态胶囊与通用 MD3 容器 ====================

internal enum class StatusTone {
    PRIMARY,
    SUCCESS,
    WARNING,
    ERROR,
    NEUTRAL
}

@Composable
internal fun DiscountStatusPill(
    text: String,
    tone: StatusTone,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val (bg, fg) = when (tone) {
        StatusTone.PRIMARY -> colors.primaryContainer to colors.onPrimaryContainer
        StatusTone.SUCCESS -> colors.successContainer to colors.onSuccessContainer
        StatusTone.WARNING -> colors.warningContainer to colors.onWarningContainer
        StatusTone.ERROR -> colors.errorContainer to colors.onErrorContainer
        StatusTone.NEUTRAL -> colors.surfaceContainerHighest to colors.onSurfaceVariant
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

internal fun statusToneForRaw(status: String): StatusTone = when (status) {
    "approved", "accept", "online", "active" -> StatusTone.SUCCESS
    "reviewing" -> StatusTone.WARNING
    "rejected", "reject" -> StatusTone.ERROR
    "draft", "withdrawn", "init" -> StatusTone.NEUTRAL
    else -> StatusTone.PRIMARY
}

internal fun activityStatusLabel(status: String): String = when (status) {
    "online", "active" -> "进行中"
    "ended" -> "已结束"
    "upcoming" -> "未开始"
    else -> status.ifBlank { "未知" }
}

/**
 * 统一的 MD3 区块容器卡（surfaceContainerHigh，16dp 圆角，无多余描边）。
 */
@Composable
internal fun DiscountSectionCard(
    modifier: Modifier = Modifier,
    padding: PaddingValues = PaddingValues(16.dp),
    spacing: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(padding),
            verticalArrangement = Arrangement.spacedBy(spacing),
            content = content
        )
    }
}

/**
 * KPI 指标小方格（用于审核中 / 已通过 / 剩余名额等关键数字展示）。
 */
@Composable
internal fun DiscountMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.NEUTRAL
) {
    val colors = LocalAppColors.current
    val valueColor = when (tone) {
        StatusTone.PRIMARY -> colors.primary
        StatusTone.SUCCESS -> colors.success
        StatusTone.WARNING -> colors.warning
        StatusTone.ERROR -> colors.error
        StatusTone.NEUTRAL -> colors.onSurface
    }
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.tabularNumbers(),
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 自适应 1/2/3 列网格布局：随容器可用宽度在 1 列、2 列与超宽屏 3 列间平滑切换，
 * 既避免窄屏挤压，也防止超宽屏单行过度拉伸。
 */
@Composable
internal fun <T> AdaptiveCardGrid(
    items: List<T>,
    modifier: Modifier = Modifier,
    twoColumnBreakpoint: Dp = 580.dp,
    threeColumnBreakpoint: Dp = 1060.dp,
    horizontalSpacing: Dp = 12.dp,
    verticalSpacing: Dp = 10.dp,
    itemContent: @Composable (T) -> Unit
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val columns = when {
            maxWidth >= threeColumnBreakpoint -> 3
            maxWidth >= twoColumnBreakpoint -> 2
            else -> 1
        }
        if (columns == 1) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing)
            ) {
                items.forEach { item -> itemContent(item) }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(verticalSpacing)
            ) {
                items.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
                    ) {
                        for (i in 0 until columns) {
                            if (i < rowItems.size) {
                                Box(modifier = Modifier.weight(1f)) { itemContent(rowItems[i]) }
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 可折叠规则说明卡：默认折叠保持首屏聚焦参与数据，展开后完整展示 HTML 规则。
 */
@Composable
internal fun DiscountCollapsibleRuleCard(
    title: String,
    subtitle: String,
    html: String,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    val cleanHtml = meaningfulActivityHtml(html)
    if (cleanHtml.isEmpty()) return
    val colors = LocalAppColors.current
    var expanded by remember(title, initiallyExpanded) { mutableStateOf(initiallyExpanded) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { expanded = !expanded }
                    )
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(colors.primaryContainer.copy(alpha = 0.75f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface
                    )
                    if (!expanded && subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        thickness = 0.5.dp,
                        color = colors.outlineVariant.copy(alpha = 0.6f)
                    )
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                        RichHtmlText(
                            html = cleanHtml,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * 区块内空列表轻提示。
 */
@Composable
internal fun DiscountEmptySectionHint(
    text: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(horizontal = 16.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}

/**
 * 通用分页条（候选模组 & 合辑模组选择器复用）。
 */
@Composable
internal fun DiscountPaginationBar(
    currentPage: Int,
    pageSize: Int,
    totalCount: Int,
    enabled: Boolean,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val totalPages = ceil(totalCount.toDouble() / pageSize.coerceAtLeast(1)).toInt().coerceAtLeast(1)
    if (totalCount <= pageSize && currentPage <= 1) return

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "共 $totalCount 项 · 第 $currentPage / $totalPages 页",
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            color = colors.onSurfaceVariant
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = { onPageChange(currentPage - 1) },
                enabled = enabled && currentPage > 1,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "上一页",
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = { onPageChange(currentPage + 1) },
                enabled = enabled && currentPage < totalPages,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "下一页",
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ==================== 顶栏与空态/加载态 ====================

/**
 * 折扣特卖顶部栏：复用全局 CollapsingTopBar，保持返回键、吸顶渐变与刷新加载态全站一致。
 */
@Composable
internal fun DiscountTopBar(
    title: String,
    collapseFraction: Float,
    isLoading: Boolean,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    CollapsingTopBar(
        title = title,
        collapseFraction = collapseFraction,
        onBack = onBack,
        modifier = modifier,
        actions = {
            IconButton(
                onClick = onRefresh,
                enabled = !isLoading
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    )
}

@Composable
internal fun DiscountLoadingBox(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = colors.primary,
            strokeWidth = 3.dp
        )
    }
}

@Composable
internal fun DiscountEmptyState(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    message: String = "暂无进行中的折扣特卖"
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(colors.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.LocalOffer,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "敬请期待下一期平台特惠活动",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        FilledTonalButton(onClick = onRefresh, shape = MaterialTheme.shapes.medium) {
            Text(
                text = "刷新",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// ==================== 玩法分段切换器与侧栏快捷概览 ====================

/**
 * 顶层玩法分段切换器（特惠节合辑 / 特惠节秒杀 / 单品折扣）。
 * 仅当活动包含 >= 2 个玩法时展示。
 */
@Composable
internal fun DiscountPlayTabSwitch(
    state: DiscountActivityState,
    onSelect: (DiscountPlayTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = state.playTabs
    if (tabs.size <= 1) return
    val colors = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEach { tab ->
            val count = when (tab) {
                DiscountPlayTab.BUNDLE -> state.activity?.bundles?.size ?: 0
                DiscountPlayTab.FLASHSALE -> state.activity?.flashsales?.size ?: 0
                DiscountPlayTab.SINGLE -> state.joinedItems.size
            }
            val selected = state.selectedPlayTab == tab
            val bg by animateColorAsState(
                targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
                animationSpec = tween(160),
                label = "play_tab_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                animationSpec = tween(160),
                label = "play_tab_fg"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onSelect(tab) }
                    )
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (count > 0) {
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "$count",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        fontWeight = FontWeight.SemiBold,
                        color = fg,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) colors.onSecondaryContainer.copy(alpha = 0.14f)
                                else colors.surfaceContainerHighest
                            )
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

/**
 * Expanded 左侧栏专用：玩法进度总览与快捷导航卡片。
 */
@Composable
internal fun DiscountPlayOverviewCard(
    state: DiscountActivityState,
    onSelectTab: (DiscountPlayTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = state.activity ?: return
    val tabs = state.playTabs
    if (tabs.size <= 1) return
    val colors = LocalAppColors.current

    DiscountSectionCard(modifier = modifier, spacing = 8.dp) {
        Text(
            text = "本期参与板块",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
        tabs.forEach { tab ->
            val selected = state.selectedPlayTab == tab
            val (icon, subtitle, badge) = when (tab) {
                DiscountPlayTab.BUNDLE -> {
                    val s = activity.bundleSummary
                    Triple(
                        Icons.Filled.Inventory2,
                        "审核中 ${s?.reviewingCount ?: 0} · 已通过 ${s?.approvedCount ?: 0} · 剩余 ${s?.remainingQuota ?: 0}",
                        s?.statusLabel?.takeIf { it.isNotBlank() }
                    )
                }
                DiscountPlayTab.FLASHSALE -> {
                    val s = activity.flashsaleSummary
                    Triple(
                        Icons.Filled.FlashOn,
                        "审核中 ${s?.reviewingCount ?: 0} · 已通过 ${s?.approvedCount ?: 0} · 剩余 ${s?.remainingQuota ?: 0}",
                        if (s?.canApply == true) "可报名" else "不可报名"
                    )
                }
                DiscountPlayTab.SINGLE -> {
                    val rev = state.reviewingSingleItems.size
                    val acc = state.acceptedSingleItems.size
                    Triple(
                        Icons.Filled.LocalOffer,
                        "审核中 $rev · 已参与 $acc · 共 ${activity.modules.size} 个赛道",
                        if (rev + acc > 0) "${rev + acc}/$SINGLE_MAX_SUBMIT_COUNT" else null
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(if (selected) colors.secondaryContainer else colors.surfaceContainerLow)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onSelectTab(tab) }
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(
                            if (selected) colors.onSecondaryContainer.copy(alpha = 0.12f)
                            else colors.surfaceContainerHighest
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = if (selected) colors.onSecondaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!badge.isNullOrBlank()) {
                    DiscountStatusPill(
                        text = badge,
                        tone = if (selected) StatusTone.PRIMARY else StatusTone.NEUTRAL
                    )
                }
            }
        }
    }
}

// ==================== 活动信息头、活动说明与发现分区须知 ====================

/**
 * 活动信息头：采用 primaryContainer 顶部主视觉摘要卡（与资源管理、收益管理页侧栏/顶卡视觉统一），
 * 下方承载活动期间与报名截止时间。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DiscountInfoHeader(
    activity: DiscountActivityVO,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val nowSec = remember(activity.activityId, activity.applyEndAt) {
        Clock.System.now().epochSeconds
    }
    val applyExpired = activity.applyEndAt > 0 && nowSec > activity.applyEndAt.toLong()
    val timeRange = formatDiscountActivityRange(activity)
    val applyDeadline = if (activity.displayApplyEndAt > 0L) {
        formatDiscountTimestamp(activity.displayApplyEndAt, includeTime = true)
    } else {
        ""
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.primaryContainer)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = activity.name.ifBlank { "折扣特卖" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HeroTagChip(text = discountActivityTypeTitle(activity.type))
                    if (activity.hasBundleSection) HeroTagChip(text = "合辑")
                    if (activity.hasFlashSaleSection) HeroTagChip(text = "秒杀")
                }
            }
            if (activity.status.isNotBlank()) {
                DiscountStatusPill(
                    text = activityStatusLabel(activity.status),
                    tone = statusToneForRaw(activity.status)
                )
            }
        }

        if (timeRange.isNotBlank() || applyDeadline.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.onPrimaryContainer.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (timeRange.isNotBlank()) {
                    MetaTimeRow(
                        icon = Icons.Filled.Schedule,
                        label = "活动时间",
                        value = timeRange,
                        iconTint = colors.onPrimaryContainer,
                        labelColor = colors.onPrimaryContainer.copy(alpha = 0.72f),
                        valueColor = colors.onPrimaryContainer
                    )
                }
                if (applyDeadline.isNotBlank()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MetaTimeRow(
                            icon = Icons.Filled.Campaign,
                            label = "报名截止",
                            value = applyDeadline,
                            iconTint = if (applyExpired) colors.error else colors.onPrimaryContainer,
                            labelColor = colors.onPrimaryContainer.copy(alpha = 0.72f),
                            valueColor = if (applyExpired) colors.error else colors.onPrimaryContainer,
                            modifier = Modifier.weight(1f)
                        )
                        if (applyExpired) {
                            DiscountStatusPill(text = "已过期", tone = StatusTone.ERROR)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTagChip(text: String) {
    val colors = LocalAppColors.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(colors.onPrimaryContainer.copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Medium,
            color = colors.onPrimaryContainer
        )
    }
}

@Composable
private fun MetaTimeRow(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    iconTint: Color = LocalAppColors.current.primary,
    labelColor: Color = LocalAppColors.current.onSurfaceVariant,
    valueColor: Color = LocalAppColors.current.onSurface
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.padding(top = 2.dp).size(15.dp)
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = labelColor
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                fontWeight = FontWeight.Medium,
                color = valueColor
            )
        }
    }
}

/**
 * 活动说明 + 发现分区/报名须知整合折叠卡：
 * Compact/Medium 默认收起避免首屏被长文本挤占；Expanded 左侧栏可默认展开供对照查阅。
 */
@Composable
internal fun DiscountRulesAndPartitionsCard(
    activity: DiscountActivityVO,
    modifier: Modifier = Modifier,
    initiallyExpanded: Boolean = false
) {
    val cleanDesc = meaningfulActivityHtml(activity.activityDescription)
    val cleanInstr = meaningfulActivityHtml(activity.activityInstruction)
    val partitions = activity.partition.filter {
        it.partitionName.isNotBlank() || meaningfulActivityHtml(it.partitionRule).isNotEmpty()
    }
    if (cleanDesc.isEmpty() && cleanInstr.isEmpty() && partitions.isEmpty()) return

    val colors = LocalAppColors.current
    var expanded by remember(activity.activityId, initiallyExpanded) { mutableStateOf(initiallyExpanded) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = colors.surfaceContainerHigh
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { expanded = !expanded }
                    )
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(colors.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "活动说明与报名须知",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface
                    )
                    if (!expanded) {
                        Text(
                            text = "点击展开查看完整活动规则、价格保护与发现分区说明",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(tween(200)) + fadeIn(tween(180)),
                exit = shrinkVertically(tween(180)) + fadeOut(tween(120))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))
                    if (cleanDesc.isNotEmpty()) {
                        SectionHtmlBlock(title = "活动描述", html = cleanDesc)
                    }
                    if (cleanInstr.isNotEmpty()) {
                        SectionHtmlBlock(title = "活动说明", html = cleanInstr)
                    }
                    if (partitions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "发现分区与须知",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface
                            )
                            partitions.forEach { p ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(colors.surfaceContainerLow)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (p.partitionName.isNotBlank()) {
                                        Text(
                                            text = p.partitionName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.primary
                                        )
                                    }
                                    val ruleHtml = meaningfulActivityHtml(p.partitionRule)
                                    if (ruleHtml.isNotEmpty()) {
                                        RichHtmlText(
                                            html = ruleHtml,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHtmlBlock(title: String, html: String) {
    val colors = LocalAppColors.current
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
        RichHtmlText(
            html = html,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
    }
}

// ==================== 单品折扣赛道完整板块 ====================

/**
 * 单品折扣主工作区：
 * - 多赛道切换 + 赛道活动标准
 * - KPI 摘要（审核中 / 已参与 / 剩余额度）
 * - 已报名审核中 + 已参与活动（支持自适应双列对比，区分 accept 与 reviewing）
 * - 可参与模组搜索分页列表 + 参与配置表单（>= 740dp 时左右并排，窄屏上下顺排）
 */
@Composable
internal fun DiscountSingleWorkArea(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = state.activity ?: return
    val module = state.currentModule

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DiscountModuleSelector(state = state, onAction = onAction)

        if (module != null) {
            DiscountModuleHeaderAndStandards(
                activityType = activity.type,
                module = module,
                reviewingCount = state.reviewingSingleItems.size,
                acceptedCount = state.acceptedSingleItems.size
            )
        }

        // 已报名审核中 + 已参与活动
        DiscountSingleJoinedArea(state = state, onAction = onAction)

        // 候选模组 + 报名表单（宽屏左右并排，窄屏上下排布）
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 740.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    DiscountCandidateListCard(
                        state = state,
                        onAction = onAction,
                        modifier = Modifier.weight(3f)
                    )
                    DiscountJoinFormCard(
                        state = state,
                        onAction = onAction,
                        modifier = Modifier.weight(2f)
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DiscountCandidateListCard(state = state, onAction = onAction)
                    DiscountJoinFormCard(state = state, onAction = onAction)
                }
            }
        }
    }
}

@Composable
private fun DiscountModuleSelector(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit
) {
    val modules = state.activity?.modules ?: return
    if (modules.size <= 1) return
    val colors = LocalAppColors.current
    val selectedIndex = modules.indexOfFirst { it.moduleId == state.selectedModuleId }.coerceAtLeast(0)

    if (modules.size <= 3) {
        SecondaryTabRow(
            selectedTabIndex = selectedIndex,
            modifier = Modifier.clip(MaterialTheme.shapes.medium),
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    color = colors.primary,
                    height = 3.dp
                )
            }
        ) {
            modules.forEachIndexed { index, m ->
                Tab(
                    selected = index == selectedIndex,
                    onClick = { onAction(DiscountActivityAction.SelectModule(m.moduleId)) },
                    text = {
                        Text(
                            text = m.moduleName,
                            fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (index == selectedIndex) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    } else {
        SecondaryScrollableTabRow(
            selectedTabIndex = selectedIndex,
            modifier = Modifier.clip(MaterialTheme.shapes.medium),
            containerColor = colors.surfaceContainerHigh,
            contentColor = colors.onSurface,
            edgePadding = 8.dp,
            indicator = {
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(selectedIndex),
                    color = colors.primary,
                    height = 3.dp
                )
            }
        ) {
            modules.forEachIndexed { index, m ->
                Tab(
                    selected = index == selectedIndex,
                    onClick = { onAction(DiscountActivityAction.SelectModule(m.moduleId)) },
                    text = {
                        Text(
                            text = m.moduleName,
                            fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (index == selectedIndex) colors.primary else colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                )
            }
        }
    }
}

@Composable
private fun DiscountModuleHeaderAndStandards(
    activityType: Int,
    module: com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityModuleVO,
    reviewingCount: Int,
    acceptedCount: Int
) {
    val colors = LocalAppColors.current
    val rules = remember(activityType, module) { buildModuleStandardRules(activityType, module) }
    val remain = (SINGLE_MAX_SUBMIT_COUNT - reviewingCount - acceptedCount).coerceAtLeast(0)

    DiscountSectionCard(spacing = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = module.moduleName.ifBlank { "活动报名" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            DiscountStatusPill(
                text = "${module.minDiscount}% ~ ${module.maxDiscount}%",
                tone = StatusTone.PRIMARY
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DiscountMetricTile(
                label = "审核中",
                value = "$reviewingCount",
                tone = if (reviewingCount > 0) StatusTone.WARNING else StatusTone.NEUTRAL,
                modifier = Modifier.weight(1f)
            )
            DiscountMetricTile(
                label = "已参与",
                value = "$acceptedCount",
                tone = if (acceptedCount > 0) StatusTone.SUCCESS else StatusTone.NEUTRAL,
                modifier = Modifier.weight(1f)
            )
            DiscountMetricTile(
                label = "剩余可提审",
                value = "$remain / $SINGLE_MAX_SUBMIT_COUNT",
                tone = if (remain > 0) StatusTone.PRIMARY else StatusTone.ERROR,
                modifier = Modifier.weight(1f)
            )
        }

        if (rules.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.surfaceContainerLow)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "活动标准",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                rules.forEachIndexed { index, rule ->
                    Text(
                        text = "${index + 1}. $rule",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscountSingleJoinedArea(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit
) {
    val colors = LocalAppColors.current
    val reviewing = state.reviewingSingleItems
    val accepted = state.acceptedSingleItems
    val others = state.otherSingleItems
    val partitions = state.activity?.partition.orEmpty()
    var pendingCancel by remember { mutableStateOf<DiscountItemVO?>(null) }

    if (reviewing.isEmpty() && accepted.isEmpty() && others.isEmpty()) return

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (reviewing.isNotEmpty()) {
            DiscountSectionCard(spacing = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "已报名资源（审核中）",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    DiscountStatusPill(text = "${reviewing.size}", tone = StatusTone.WARNING)
                }
                AdaptiveCardGrid(items = reviewing) { item ->
                    SingleJoinedItemCard(
                        item = item,
                        partitionLabel = null,
                        statusLabel = "审核中",
                        statusTone = StatusTone.WARNING,
                        canCancel = !state.isSubmitting,
                        onCancel = { pendingCancel = item },
                        colors = colors
                    )
                }
            }
        }

        if (accepted.isNotEmpty()) {
            DiscountSectionCard(spacing = 10.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "已参与活动",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    DiscountStatusPill(text = "${accepted.size}", tone = StatusTone.SUCCESS)
                }
                AdaptiveCardGrid(items = accepted) { item ->
                    val pName = resolveSingleItemPartitionName(item, partitions)
                    val pStatus = resolveSingleItemPartitionStatusLabel(item, partitions)
                    val tone = when (pStatus) {
                        "已通过" -> StatusTone.SUCCESS
                        "待审核" -> StatusTone.WARNING
                        "未通过" -> StatusTone.ERROR
                        else -> StatusTone.NEUTRAL
                    }
                    SingleJoinedItemCard(
                        item = item,
                        partitionLabel = pName,
                        statusLabel = pStatus,
                        statusTone = tone,
                        canCancel = false,
                        onCancel = {},
                        colors = colors
                    )
                }
            }
        }

        if (others.isNotEmpty()) {
            DiscountSectionCard(spacing = 10.dp) {
                Text(
                    text = "其他记录 (${others.size})",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                AdaptiveCardGrid(items = others) { item ->
                    SingleJoinedItemCard(
                        item = item,
                        partitionLabel = resolveSingleItemPartitionName(item, partitions),
                        statusLabel = item.discountActivityStatus.ifBlank { "未知" },
                        statusTone = statusToneForRaw(item.discountActivityStatus),
                        canCancel = false,
                        onCancel = {},
                        colors = colors
                    )
                }
            }
        }
    }

    pendingCancel?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingCancel = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("撤销审核") },
            text = {
                Text(
                    text = "确定撤销《${target.itemName}》的折扣特卖报名申请？撤销后可重新提交。",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(DiscountActivityAction.CancelJoin(target.itemId))
                        pendingCancel = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) { Text("确定撤销") }
            },
            dismissButton = {
                TextButton(onClick = { pendingCancel = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun SingleJoinedItemCard(
    item: DiscountItemVO,
    partitionLabel: String?,
    statusLabel: String,
    statusTone: StatusTone,
    canCancel: Boolean,
    onCancel: () -> Unit,
    colors: AppColors
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = item.itemName.ifBlank { item.itemId },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            DiscountStatusPill(text = statusLabel, tone = statusTone)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                DiscountPriceRow(
                    price = item.price,
                    priceUnit = priceTypeLabel(item.priceType),
                    discount = item.discountActivityDiscount,
                    colors = colors
                )
                if (!partitionLabel.isNullOrBlank()) {
                    Text(
                        text = "分区：$partitionLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            if (canCancel) {
                OutlinedButton(
                    onClick = onCancel,
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, colors.error.copy(alpha = 0.45f)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "撤销审核",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.error
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscountCandidateListCard(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    DiscountSectionCard(modifier = modifier, spacing = 12.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "可参与模组",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (state.selectedItemIds.isNotEmpty()) {
                DiscountStatusPill(
                    text = "已选 ${state.selectedItemIds.size}",
                    tone = StatusTone.PRIMARY
                )
            }
        }

        // 搜索栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.candidateSearchKeyword,
                onValueChange = { onAction(DiscountActivityAction.UpdateCandidateSearch(it)) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "搜索模组名称或 ID",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (state.candidateSearchKeyword.isNotEmpty() || state.appliedCandidateKeyword.isNotEmpty()) {
                        IconButton(onClick = { onAction(DiscountActivityAction.ClearCandidateSearch) }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "清除搜索",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onAction(DiscountActivityAction.SearchCandidates) }),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                )
            )
            FilledTonalButton(
                onClick = { onAction(DiscountActivityAction.SearchCandidates) },
                enabled = !state.isLoadingCandidates,
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                modifier = Modifier.height(52.dp)
            ) {
                Text("搜索", style = MaterialTheme.typography.labelLarge)
            }
        }

        when {
            state.isLoadingModule || state.isLoadingCandidates -> {
                DiscountLoadingBox(modifier = Modifier.fillMaxWidth().height(110.dp))
            }
            state.candidates.isEmpty() -> {
                DiscountEmptySectionHint(
                    text = if (state.appliedCandidateKeyword.isNotBlank()) "没有找到匹配的模组" else "暂无可参与的模组"
                )
            }
            else -> {
                AdaptiveCardGrid(
                    items = state.candidates,
                    twoColumnBreakpoint = 560.dp,
                    verticalSpacing = 8.dp
                ) { candidate ->
                    CandidateItemRow(
                        item = candidate,
                        discount = state.discount,
                        minDiamond = state.currentModule?.minDiamond ?: 0,
                        isSelected = candidate.itemId in state.selectedItemIds,
                        enabled = !state.isSubmitting,
                        onToggle = { onAction(DiscountActivityAction.ToggleItem(candidate.itemId)) },
                        colors = colors
                    )
                }
                DiscountPaginationBar(
                    currentPage = state.candidatePage,
                    pageSize = DISCOUNT_PAGE_SIZE,
                    totalCount = state.candidateTotalCount,
                    enabled = !state.isLoadingCandidates,
                    onPageChange = { onAction(DiscountActivityAction.ChangeCandidatePage(it)) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscountJoinFormCard(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val module = state.currentModule
    val partitions = state.availablePartitions
    val selectedList = state.selectedCandidates
    val canSubmit = state.selectedItemIds.isNotEmpty() && !state.isSubmitting && !state.isLoadingModule
    val hasAdvSelected = selectedList.any { it.advObtainNum > 0 }
    val minDiamond = module?.minDiamond ?: 0
    val belowMinDiamondItems = if (minDiamond > 0 && state.discount > 0) {
        selectedList.filter { it.price * state.discount / 100 < minDiamond }
    } else {
        emptyList()
    }

    var showAdvConfirm by remember { mutableStateOf(false) }
    var discountText by remember { mutableStateOf(state.discount.toString()) }

    LaunchedEffect(state.selectedModuleId, state.isLoadingModule) {
        if (!state.isLoadingModule) discountText = state.discount.toString()
    }

    val discountFocus = remember { MutableInteractionSource() }
    val discountFocused by discountFocus.collectIsFocusedAsState()
    LaunchedEffect(discountFocused) {
        if (!discountFocused && module != null && module.maxDiscount >= module.minDiscount) {
            val clamped = state.discount.coerceIn(module.minDiscount, module.maxDiscount)
            if (clamped.toString() != discountText) discountText = clamped.toString()
            if (clamped != state.discount) onAction(DiscountActivityAction.UpdateDiscount(clamped))
        }
    }

    DiscountSectionCard(modifier = modifier, spacing = 14.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "参与设置",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
            if (selectedList.isNotEmpty()) {
                Text(
                    text = "已选 ${selectedList.size} 款",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (module != null) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "设置折扣",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "范围 ${module.minDiscount}% ~ ${module.maxDiscount}%",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant
                    )
                }
                OutlinedTextField(
                    value = discountText,
                    onValueChange = { input ->
                        val filtered = input.filter { it.isDigit() }.take(3)
                        discountText = filtered
                        onAction(DiscountActivityAction.UpdateDiscount(filtered.toIntOrNull() ?: 0))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    interactionSource = discountFocus,
                    suffix = { Text("%") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface
                    )
                )
                if (belowMinDiamondItems.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .background(colors.warningContainer)
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WarningAmber,
                            contentDescription = null,
                            tint = colors.onWarningContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "有 ${belowMinDiamondItems.size} 款已选作品折后低于 $minDiamond 钻石最低价",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onWarningContainer
                        )
                    }
                }
            }
        }

        if (partitions.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "加入发现分区（可选）",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    partitions.forEach { p ->
                        FilterChip(
                            selected = state.selectedPartitionId == p.partitionId,
                            onClick = { onAction(DiscountActivityAction.SelectPartition(p.partitionId)) },
                            label = { Text(p.partitionName.ifBlank { "分区" }) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = colors.secondaryContainer,
                                selectedLabelColor = colors.onSecondaryContainer
                            ),
                            elevation = FilterChipDefaults.filterChipElevation(
                                elevation = 0.dp,
                                pressedElevation = 0.dp,
                                hoveredElevation = 0.dp,
                                focusedElevation = 0.dp
                            )
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "活动申请及介绍",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${state.intro.length}/200",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = if (state.intro.length > 200) colors.error else colors.onSurfaceVariant
                )
            }
            OutlinedTextField(
                value = state.intro,
                onValueChange = { onAction(DiscountActivityAction.UpdateIntro(it)) },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                placeholder = {
                    Text(
                        text = "可选，填写活动申请说明（不超过 200 字）",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                },
                isError = state.intro.length > 200,
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface
                )
            )
        }

        Button(
            onClick = {
                if (hasAdvSelected) showAdvConfirm = true
                else onAction(DiscountActivityAction.Submit)
            },
            modifier = Modifier.fillMaxWidth().height(46.dp),
            shape = MaterialTheme.shapes.medium,
            enabled = canSubmit
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    color = colors.onPrimary,
                    strokeWidth = 2.dp
                )
                Spacer(Modifier.width(8.dp))
            } else {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = if (state.isSubmitting) "提交中..." else "确认报名",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }

    if (showAdvConfirm) {
        AlertDialog(
            onDismissRequest = { showAdvConfirm = false },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("退出广告计划提示") },
            text = {
                Text(
                    text = "您所添加的模组参与了广告计划。参与特卖活动将自动退出广告计划，是否继续？",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showAdvConfirm = false
                        onAction(DiscountActivityAction.Submit)
                    }
                ) { Text("确定继续") }
            },
            dismissButton = {
                TextButton(onClick = { showAdvConfirm = false }) { Text("我再想想") }
            }
        )
    }
}

@Composable
private fun CandidateItemRow(
    item: DiscountCandidatesItemVO,
    discount: Int,
    minDiamond: Int,
    isSelected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    colors: AppColors
) {
    val discounted = if (discount > 0) item.price * discount / 100 else item.price
    val belowMin = isSelected && minDiamond > 0 && discount > 0 && discounted < minDiamond

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (isSelected) colors.secondaryContainer.copy(alpha = 0.55f) else colors.surfaceContainerLow)
            .then(
                if (isSelected) Modifier.border(
                    width = 1.dp,
                    color = colors.primary.copy(alpha = 0.45f),
                    shape = MaterialTheme.shapes.medium
                ) else Modifier
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                enabled = enabled,
                onClick = onToggle
            )
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            enabled = enabled,
            colors = CheckboxDefaults.colors(
                checkedColor = colors.primary,
                uncheckedColor = colors.onSurfaceVariant
            )
        )
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = item.itemName.ifBlank { item.itemId },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (item.advObtainNum > 0) {
                    DiscountStatusPill(text = "广告", tone = StatusTone.WARNING)
                }
            }
            DiscountPriceRow(
                price = item.price,
                priceUnit = priceTypeLabel(item.priceType),
                discount = discount,
                colors = colors,
                highlightError = belowMin
            )
        }
    }
}

@Composable
internal fun DiscountPriceRow(
    price: Int,
    priceUnit: String,
    discount: Int,
    colors: AppColors,
    highlightError: Boolean = false
) {
    when {
        price <= 0 -> Text(
            text = "免费",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )
        discount > 0 -> {
            val finalPrice = price * discount / 100
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$price",
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = colors.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough
                )
                Text(
                    text = "$finalPrice $priceUnit",
                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                    color = if (highlightError) colors.error else colors.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "($discount%)",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.onSurfaceVariant
                )
            }
        }
        else -> Text(
            text = "$price $priceUnit",
            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
            color = colors.onSurfaceVariant
        )
    }
}
