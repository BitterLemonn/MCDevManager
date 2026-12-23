package com.lemon.mcdevmanagermp.ui.pages.community.comment.components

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MarkChatUnread
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentData
import com.lemon.mcdevmanagermp.ui.components.CollapsingTopBar
import com.lemon.mcdevmanagermp.ui.components.FinanceBadgeTone
import com.lemon.mcdevmanagermp.ui.components.FinanceShimmerBlock
import com.lemon.mcdevmanagermp.ui.components.FinanceStatusBadge
import com.lemon.mcdevmanagermp.ui.components.formatGrouped
import com.lemon.mcdevmanagermp.ui.components.resolveColors
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentAction
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentDatePreset
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentReplyStateFilter
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentSortOrder
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentTagOption
import com.lemon.mcdevmanagermp.ui.pages.community.comment.conflictTypeLabel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.parseCommentConflict
import com.lemon.mcdevmanagermp.ui.pages.community.comment.toDisplayDate
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.extension.formatDecimal
import com.lemon.mcdevmanagermp.utils.extension.toDateTimeString

/**
 * 评论管理顶部栏：支持滚动吸顶渐变、排序切换与刷新；
 * Expanded 宽屏模式下在过滤态展示匹配条数，并提供排序文字按钮与可选重置动作。
 */
@Composable
internal fun CommentTopBar(
    collapseFraction: Float,
    sortOrder: CommentSortOrder,
    isRefreshing: Boolean,
    onBack: () -> Unit,
    onToggleSort: () -> Unit,
    onRefresh: () -> Unit,
    layoutMode: CommunityLayoutMode = CommunityLayoutMode.COMPACT,
    totalCount: Int? = null,
    extraActions: (@Composable () -> Unit)? = null
) {
    val isExpanded = layoutMode == CommunityLayoutMode.EXPANDED
    CollapsingTopBar(
        title = "组件评论",
        collapseFraction = collapseFraction,
        onBack = onBack,
        actions = {
            if (isExpanded && totalCount != null) {
                Text(
                    text = "匹配 ${totalCount.formatGrouped()} 条",
                    style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                    color = LocalContentColor.current.copy(alpha = 0.78f),
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(end = 6.dp)
                )
            }
            extraActions?.invoke()
            if (isExpanded) {
                androidx.compose.material3.TextButton(onClick = onToggleSort) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = sortOrder.label,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            } else {
                IconButton(onClick = onToggleSort) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Sort,
                        contentDescription = "切换排序：当前${sortOrder.label}",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            IconButton(
                onClick = onRefresh,
                enabled = !isRefreshing
            ) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新评论",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    )
}

/**
 * 评论概览 Hero 卡片（用于 Compact / Medium 顶部）：
 * 顶部采用 primaryContainer 呈现当前命中评论总数、已加载均分与排序态；
 * 下方 3 列可点击回复状态指标块直接联动服务端 `comment_state` 筛选。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommentOverviewHeroCard(
    state: CommentState,
    onSelectReplyState: (CommentReplyStateFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val summary = state.summary

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 顶部主视觉区
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.primaryContainer)
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Forum,
                            contentDescription = null,
                            tint = colors.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when (state.replyStateFilter) {
                                CommentReplyStateFilter.ALL -> if (state.isFiltered) "匹配评论" else "全部评论"
                                CommentReplyStateFilter.UNREPLIED -> "待回复评论"
                                CommentReplyStateFilter.REPLIED -> "已回复评论"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onPrimaryContainer.copy(alpha = 0.84f),
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        itemVerticalAlignment = Alignment.Bottom
                    ) {
                        if (state.isFiltered) {
                            Text(
                                text = state.displayedMatchedCount.formatGrouped(),
                                style = MaterialTheme.typography.headlineMedium.tabularNumbers(),
                                fontWeight = FontWeight.Bold,
                                color = colors.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = state.sortOrder.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                            modifier = Modifier.padding(bottom = if (state.isFiltered) 4.dp else 0.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                // 已加载样本平均星级胶囊
                summary.averageStars?.let { avg ->
                    Spacer(Modifier.width(8.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.onPrimaryContainer.copy(alpha = 0.12f))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = avg.formatDecimal(1),
                            style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimaryContainer
                        )
                    }
                }
            }

            // 下方三列回复状态联动条
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CommentStateQuickTile(
                    label = "全部",
                    selected = state.replyStateFilter == CommentReplyStateFilter.ALL,
                    tone = FinanceBadgeTone.PRIMARY,
                    onClick = { onSelectReplyState(CommentReplyStateFilter.ALL) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                CommentStateQuickTile(
                    label = "未回复",
                    selected = state.replyStateFilter == CommentReplyStateFilter.UNREPLIED,
                    tone = FinanceBadgeTone.TERTIARY,
                    onClick = { onSelectReplyState(CommentReplyStateFilter.UNREPLIED) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
                CommentStateQuickTile(
                    label = "已回复",
                    selected = state.replyStateFilter == CommentReplyStateFilter.REPLIED,
                    tone = FinanceBadgeTone.SECONDARY,
                    onClick = { onSelectReplyState(CommentReplyStateFilter.REPLIED) },
                    modifier = Modifier.weight(1f).fillMaxHeight()
                )
            }
        }
    }
}

/**
 * Expanded 左侧栏紧凑型概览头卡：高信息密度展示命中总数、已加载均分与加载进度。
 */
@Composable
internal fun CommentCompactHeroBanner(
    state: CommentState,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val summary = state.summary

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.primaryContainer)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Forum,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = when (state.replyStateFilter) {
                        CommentReplyStateFilter.ALL -> if (state.isFiltered) "匹配评论" else "评论概览"
                        CommentReplyStateFilter.UNREPLIED -> "待回复评论"
                        CommentReplyStateFilter.REPLIED -> "已回复评论"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer.copy(alpha = 0.84f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (state.isFiltered) {
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "${state.displayedMatchedCount.formatGrouped()} 条",
                    style = MaterialTheme.typography.titleLarge.tabularNumbers(),
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer,
                    maxLines = 1
                )
            }
        }

        if (state.commentList.isNotEmpty() || state.filterStars.isNotEmpty() || summary.averageStars != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val leftText = buildList {
                    if (state.commentList.isNotEmpty()) {
                        add("待回复 ${summary.loadedUnrepliedCount}")
                        add("已回复 ${summary.loadedRepliedCount}")
                    }
                    if (state.filterStars.isNotEmpty()) {
                        add("命中 ${summary.displayedCount}")
                    }
                }.joinToString(" · ")
                if (leftText.isNotEmpty()) {
                    Text(
                        text = leftText,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onPrimaryContainer.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                summary.averageStars?.let { avg ->
                    Spacer(Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(colors.onPrimaryContainer.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "均分 ${avg.formatDecimal(1)}",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentStateQuickTile(
    label: String,
    selected: Boolean,
    tone: FinanceBadgeTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val toneColors = tone.resolveColors()
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()

    val containerColor by animateColorAsState(
        targetValue = when {
            selected -> toneColors.container
            isHovered -> colors.secondaryContainer.copy(alpha = 0.45f)
            else -> colors.surfaceContainerHighest
        },
        animationSpec = tween(160),
        label = "comment_state_tile_bg"
    )
    val titleColor = if (selected) toneColors.content else colors.onSurface

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .hoverable(interaction)
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = toneColors.content,
                modifier = Modifier.size(13.dp)
            )
            Spacer(Modifier.width(3.dp))
        } else {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(toneColors.accent)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = titleColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 回复状态分段切换器（全部 / 未回复 / 已回复），主要用于 Expanded 左侧栏。
 */
@Composable
internal fun CommentReplyStateSwitch(
    selected: CommentReplyStateFilter,
    onSelect: (CommentReplyStateFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceContainerHigh)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        CommentReplyStateFilter.entries.forEach { option ->
            val isSelected = selected == option
            val interaction = remember { MutableInteractionSource() }
            val isHovered by interaction.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = when {
                    isSelected -> colors.secondaryContainer
                    isHovered -> colors.surfaceContainerHighest
                    else -> Color.Transparent
                },
                animationSpec = tween(160),
                label = "comment_seg_bg"
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant,
                animationSpec = tween(160),
                label = "comment_seg_fg"
            )

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .hoverable(interaction)
                    .clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClick = { onSelect(option) }
                    )
                    .padding(horizontal = 6.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * 评论一体化动态搜索与高级筛选控制栏：
 * - 搜索栏（模组名称 / ID / 关键词） + 筛选抽屉开关（含已激活计数徽标）
 * - 活跃条件横滑标签条（单项移除 + 一键重置）
 * - 可折叠高级筛选抽屉（7 类官方评论标签多选、日期预设+自定义起止日期、服务端排序、本地星级过滤）
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommentControlPanel(
    state: CommentState,
    onAction: (CommentAction) -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    maxFilterPanelHeight: Dp = Dp.Unspecified,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val focusManager = LocalFocusManager.current
    val advancedCount = state.activeAdvancedFilterCount

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 搜索框 + 高级筛选触发按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceContainerHigh)
                    .border(
                        1.dp,
                        colors.outlineVariant.copy(alpha = 0.65f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (state.searchKey.isEmpty()) {
                        Text(
                            text = "搜索模组名、模组 ID 或关键词",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = state.searchKey,
                        onValueChange = { onAction(CommentAction.UpdateSearchKey(it)) },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.textColor),
                        cursorBrush = SolidColor(colors.primary),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (state.searchKey.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable { onAction(CommentAction.UpdateSearchKey("")) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "清空搜索",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            // 高级筛选按钮（满足 44dp 触控高度）
            val filterActive = state.isFilterExpanded || advancedCount > 0
            val filterBg by animateColorAsState(
                targetValue = if (filterActive) colors.primaryContainer else colors.surfaceContainerHigh,
                animationSpec = tween(160),
                label = "comment_filter_btn_bg"
            )
            val filterFg by animateColorAsState(
                targetValue = if (filterActive) colors.onPrimaryContainer else colors.onSurfaceVariant,
                animationSpec = tween(160),
                label = "comment_filter_btn_fg"
            )
            Row(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(filterBg)
                    .border(
                        width = 1.dp,
                        color = if (filterActive) colors.primary.copy(alpha = 0.45f)
                        else colors.outlineVariant.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onAction(CommentAction.ToggleFilterPanel) }
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "高级筛选",
                    tint = filterFg,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = "筛选",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (filterActive) FontWeight.SemiBold else FontWeight.Medium,
                    color = filterFg,
                    maxLines = 1,
                    softWrap = false
                )
                if (advancedCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.primary)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$advancedCount",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary
                        )
                    }
                }
            }
        }

        // 活跃筛选条件条（横滑胶囊，一键精准移除）
        val hasChips = state.selectedTags.isNotEmpty() ||
            state.dateRangeDisplayLabel != null ||
            state.sortOrder != CommentSortOrder.DESC ||
            state.filterStars.isNotEmpty()
        AnimatedVisibility(
            visible = hasChips,
            enter = expandVertically(tween(180)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(140)) + fadeOut(tween(140))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.selectedTags.forEach { tag ->
                    RemovableFilterPill(
                        label = tag.label,
                        onRemove = { onAction(CommentAction.ToggleTag(tag)) }
                    )
                }
                state.dateRangeDisplayLabel?.let { label ->
                    RemovableFilterPill(
                        label = label,
                        onRemove = { onAction(CommentAction.ClearDateRange) }
                    )
                }
                if (state.sortOrder != CommentSortOrder.DESC) {
                    RemovableFilterPill(
                        label = state.sortOrder.label,
                        onRemove = { onAction(CommentAction.SelectSortOrder(CommentSortOrder.DESC)) }
                    )
                }
                state.filterStars.sortedDescending().forEach { star ->
                    RemovableFilterPill(
                        label = "${star}星(本地)",
                        onRemove = { onAction(CommentAction.ToggleStar(star)) }
                    )
                }
                Surface(
                    onClick = { onAction(CommentAction.ClearFilters) },
                    shape = RoundedCornerShape(50),
                    color = colors.scheme.errorContainer
                ) {
                    Text(
                        text = "重置",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.scheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // 折叠式高级筛选面板
        AnimatedVisibility(
            visible = state.isFilterExpanded,
            enter = expandVertically(tween(220)) + fadeIn(tween(180)),
            exit = shrinkVertically(tween(160)) + fadeOut(tween(140))
        ) {
            val panelContentModifier = if (maxFilterPanelHeight != Dp.Unspecified) {
                Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxFilterPanelHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            }
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = panelContentModifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 1. 官方评论类型多选（服务端 __ 拼接查询）
                    FilterSectionHeader(title = "评论类型")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CommentTagOption.entries.forEach { tag ->
                            SelectableFilterPill(
                                text = tag.label,
                                selected = tag in state.selectedTags,
                                onClick = { onAction(CommentAction.ToggleTag(tag)) }
                            )
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

                    // 2. 日期范围（快捷预设 + 自定义 yyyyMMdd 范围）
                    FilterSectionHeader(title = "评论日期")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(
                            CommentDatePreset.ALL,
                            CommentDatePreset.TODAY,
                            CommentDatePreset.WEEK,
                            CommentDatePreset.MONTH,
                            CommentDatePreset.QUARTER
                        ).forEach { preset ->
                            SelectableFilterPill(
                                text = preset.label,
                                selected = state.datePreset == preset &&
                                    (preset != CommentDatePreset.ALL || (state.startDate == null && state.endDate == null)),
                                onClick = { onAction(CommentAction.SelectDatePreset(preset)) }
                            )
                        }
                    }

                    // 自定义起止日期按钮行
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DatePickFieldChip(
                            label = state.startDate?.toDisplayDate() ?: "开始日期",
                            hasValue = state.startDate != null,
                            onClick = onPickStartDate,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "至",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                        DatePickFieldChip(
                            label = state.endDate?.toDisplayDate() ?: "结束日期",
                            hasValue = state.endDate != null,
                            onClick = onPickEndDate,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

                    // 3. 发布时间排序（服务端 order）
                    FilterSectionHeader(title = "时间排序")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CommentSortOrder.entries.forEach { order ->
                            SelectableFilterPill(
                                text = order.label,
                                selected = state.sortOrder == order,
                                onClick = { onAction(CommentAction.SelectSortOrder(order)) }
                            )
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

                    // 4. 星级筛选（客户端已加载过滤）
                    FilterSectionHeader(title = "星级筛选")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (5 downTo 1).forEach { star ->
                            val selected = star in state.filterStars
                            val bg by animateColorAsState(
                                targetValue = if (selected) colors.gold.copy(alpha = 0.18f)
                                else colors.surfaceContainerHighest,
                                animationSpec = tween(150),
                                label = "star_chip_bg"
                            )
                            val borderColor = if (selected) colors.gold.copy(alpha = 0.6f)
                            else colors.outlineVariant.copy(alpha = 0.5f)
                            Surface(
                                onClick = { onAction(CommentAction.ToggleStar(star)) },
                                shape = RoundedCornerShape(10.dp),
                                color = bg,
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = if (selected) colors.gold else colors.gold.copy(alpha = 0.65f),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "${star}星",
                                        style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (selected) colors.textColor else colors.onSurfaceVariant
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

@Composable
private fun FilterSectionHeader(title: String) {
    val colors = LocalAppColors.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = colors.onSurface
    )
}

@Composable
private fun SelectableFilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else colors.surfaceContainerHighest,
        animationSpec = tween(150),
        label = "filter_pill_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(150),
        label = "filter_pill_fg"
    )
    val border = if (selected) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant.copy(alpha = 0.45f)

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = fg
            )
        }
    }
}

@Composable
private fun DatePickFieldChip(
    label: String,
    hasValue: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (hasValue) colors.primaryContainer.copy(alpha = 0.55f) else colors.surfaceContainerHighest,
        border = BorderStroke(
            1.dp,
            if (hasValue) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.CalendarMonth,
                contentDescription = null,
                tint = if (hasValue) colors.primary else colors.onSurfaceVariant,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                fontWeight = if (hasValue) FontWeight.SemiBold else FontWeight.Normal,
                color = if (hasValue) colors.onPrimaryContainer else colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RemovableFilterPill(
    label: String,
    onRemove: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        onClick = onRemove,
        shape = RoundedCornerShape(50),
        color = colors.primaryContainer
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = colors.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "移除筛选 $label",
                tint = colors.onPrimaryContainer.copy(alpha = 0.78f),
                modifier = Modifier.size(12.dp)
            )
        }
    }
}

/**
 * Expanded 宽屏左侧栏常驻高频评论标签快捷条：一步筛选无需展开高级抽屉。
 */
@Composable
internal fun CommentQuickTagRow(
    selectedTags: Set<CommentTagOption>,
    onToggleTag: (CommentTagOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val quickTags = listOf(
        CommentTagOption.HELP,
        CommentTagOption.CONFLICT,
        CommentTagOption.SUGGESTION,
        CommentTagOption.REVIEW,
        CommentTagOption.GUIDE
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        quickTags.forEach { tag ->
            SelectableFilterPill(
                text = tag.label,
                selected = tag in selectedTags,
                onClick = { onToggleTag(tag) }
            )
        }
    }
}

/**
 * Compact（< 640dp）手机常驻紧凑控制头：
 * 将搜索、筛选开关以及回复状态/排序快筛固定于顶部，避免大块概览卡挤占首屏评论列表。
 */
@Composable
internal fun CommentCompactHeader(
    state: CommentState,
    onAction: (CommentAction) -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 单行横滑快捷状态切换 + 排序快捷切换（不点开筛选即可操作）
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CommentReplyStateFilter.entries.forEach { option ->
                val selected = state.replyStateFilter == option
                Surface(
                    onClick = { onAction(CommentAction.SelectReplyState(option)) },
                    shape = RoundedCornerShape(50),
                    color = if (selected) colors.primaryContainer else colors.surfaceContainerHighest,
                    border = BorderStroke(
                        1.dp,
                        if (selected) colors.primary.copy(alpha = 0.45f)
                        else colors.outlineVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Surface(
                onClick = {
                    val next = if (state.sortOrder == CommentSortOrder.DESC) {
                        CommentSortOrder.ASC
                    } else {
                        CommentSortOrder.DESC
                    }
                    onAction(CommentAction.SelectSortOrder(next))
                },
                shape = RoundedCornerShape(50),
                color = if (state.sortOrder == CommentSortOrder.ASC) colors.secondaryContainer else colors.surfaceContainerHighest,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f))
            ) {
                Text(
                    text = if (state.sortOrder == CommentSortOrder.DESC) "最新" else "最早",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Medium,
                    color = if (state.sortOrder == CommentSortOrder.ASC) colors.onSecondaryContainer else colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        CommentControlPanel(
            state = state,
            onAction = onAction,
            onPickStartDate = onPickStartDate,
            onPickEndDate = onPickEndDate,
            maxFilterPanelHeight = 260.dp
        )
    }
}

/**
 * 评论列表卡片：根据 compactMode 自动调整信息密度（手机高密度 vs 平板/桌面富信息）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommentCard(
    comment: CommentData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compactMode: Boolean = false,
    relatedRepliesCount: Int = 0,
    onFilterByWork: ((String) -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val interaction = remember { MutableInteractionSource() }
    val isHovered by interaction.collectIsHoveredAsState()

    val containerColor by animateColorAsState(
        targetValue = when {
            isSelected -> colors.primaryContainer.copy(alpha = 0.48f)
            isHovered -> colors.surfaceContainerHighest
            else -> colors.surfaceContainerHigh
        },
        animationSpec = tween(160),
        label = "comment_card_bg"
    )
    val borderStroke = when {
        isSelected -> BorderStroke(1.5.dp, colors.primary)
        isHovered -> BorderStroke(1.dp, colors.outlineVariant)
        else -> BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.42f))
    }

    val conflictPreview = remember(comment.id, comment.userComment, comment.commentTag) {
        if (comment.commentTag == CommentTagOption.CONFLICT.label || comment.userComment.trimStart().startsWith("{")) {
            parseCommentConflict(comment.userComment)
        } else {
            null
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .hoverable(interaction)
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = borderStroke
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compactMode) 12.dp else 14.dp, vertical = if (compactMode) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (compactMode) 7.dp else 10.dp)
        ) {
            // 第一行：头像 + 玩家昵称 + 星级 + 回复状态徽章
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (compactMode) 8.dp else 10.dp)
            ) {
                CommentAuthorAvatar(
                    nickname = comment.nickname,
                    seed = comment.uid.ifBlank { comment.id },
                    sizeDp = if (compactMode) 30 else 36
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = comment.nickname.ifBlank { "匿名玩家" },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (comment.starValue > 0) {
                            CommentStarBadge(stars = comment.starValue)
                        }
                    }
                    Text(
                        text = comment.publishTime.toDateTimeString(),
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                CommentReplyBadge(isReplied = comment.isReplied)
            }

            // 第二行：评论正文或组件冲突摘要
            if (conflictPreview != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.scheme.errorContainer.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    val types = conflictPreview.conflictType.joinToString("、") { conflictTypeLabel(it) }
                    if (types.isNotBlank()) {
                        Text(
                            text = "冲突类型：$types",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.scheme.onErrorContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    val detailText = conflictPreview.detail?.takeIf { it.isNotBlank() }
                        ?: conflictPreview.itemList.joinToString("、") { it.name }.takeIf { it.isNotBlank() }
                        ?: "点击查看组件冲突详情"
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                val displayComment = comment.userComment.trim().ifEmpty { "（该玩家未填写文字评价）" }
                Text(
                    text = displayComment,
                    style = if (compactMode) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                    color = if (comment.userComment.isBlank()) colors.onSurfaceVariant else colors.onSurface.copy(alpha = 0.92f),
                    lineHeight = (if (compactMode) MaterialTheme.typography.bodySmall.lineHeight else MaterialTheme.typography.bodyMedium.lineHeight) * 1.25f,
                    maxLines = if (compactMode) 2 else 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 第三行（可选）：开发者回复预览条
            comment.primaryReplyContent?.let { replyText ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(if (compactMode) 8.dp else 10.dp))
                        .background(colors.secondaryContainer.copy(alpha = 0.6f))
                        .padding(horizontal = if (compactMode) 8.dp else 10.dp, vertical = if (compactMode) 5.dp else 7.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Reply,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.padding(top = 1.dp).size(if (compactMode) 12.dp else 14.dp)
                    )
                    Text(
                        text = if (compactMode) replyText else "开发者回复：$replyText",
                        style = if (compactMode) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelMedium,
                        color = colors.onSecondaryContainer,
                        maxLines = if (compactMode) 1 else 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 第四行：模组名 + 评论类型标签（可换行） + 关联回复/日志标识 + 点赞/回复互动数（固定右侧）
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    itemVerticalAlignment = Alignment.CenterVertically
                ) {
                    if (comment.resName.isNotBlank()) {
                        FinanceStatusBadge(
                            text = comment.resName,
                            tone = FinanceBadgeTone.PRIMARY,
                            modifier = if (onFilterByWork != null) {
                                Modifier.clip(RoundedCornerShape(50)).clickable { onFilterByWork(comment.resName) }
                            } else Modifier
                        )
                    }
                    if (comment.commentTag.isNotBlank()) {
                        val tagTone = commentTagTone(comment.commentTag)
                        FinanceStatusBadge(
                            text = comment.commentTag,
                            tone = tagTone
                        )
                    }
                    if (!compactMode && relatedRepliesCount > 0) {
                        FinanceStatusBadge(
                            text = "关联 $relatedRepliesCount 条",
                            tone = FinanceBadgeTone.NEUTRAL
                        )
                    }
                    if (!compactMode && comment.haveLogFile) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AttachFile,
                                contentDescription = "附带日志",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "日志",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                if (comment.goodCount > 0 || comment.commentedCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (comment.goodCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ThumbUp,
                                    contentDescription = "点赞数",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "${comment.goodCount}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        if (comment.commentedCount > 0) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Reply,
                                    contentDescription = "回复数",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "${comment.commentedCount}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 玩家首字母圆形头像（基于 UID/ID 稳定分配主题 tonal 色阶）。
 */
@Composable
internal fun CommentAuthorAvatar(
    nickname: String,
    seed: String,
    sizeDp: Int = 36
) {
    val colors = LocalAppColors.current
    val tone = remember(seed) {
        val tones = listOf(
            FinanceBadgeTone.PRIMARY,
            FinanceBadgeTone.SECONDARY,
            FinanceBadgeTone.TERTIARY
        )
        tones[(seed.hashCode().and(0x7fffffff)) % tones.size]
    }
    val pair = tone.resolveColors()
    val initial = nickname.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "?"

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(pair.container),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initial,
            style = if (sizeDp >= 42) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = pair.content
        )
    }
}

/**
 * 星级语义徽章：高分/中分/低分清晰区分，并附星标图标避免纯颜色表意。
 */
@Composable
internal fun CommentStarBadge(stars: Int) {
    val colors = LocalAppColors.current
    val (bg, fg, iconTint) = when {
        stars >= 4 -> Triple(
            colors.gold.copy(alpha = 0.14f),
            colors.textColor,
            colors.gold
        )
        stars == 3 -> Triple(
            colors.scheme.tertiaryContainer,
            colors.scheme.onTertiaryContainer,
            colors.scheme.onTertiaryContainer
        )
        else -> Triple(
            colors.scheme.errorContainer,
            colors.scheme.onErrorContainer,
            colors.scheme.onErrorContainer
        )
    }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(bg)
            .padding(horizontal = 7.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Star,
            contentDescription = "${stars}星",
            tint = iconTint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = "$stars",
            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
            fontWeight = FontWeight.SemiBold,
            color = fg
        )
    }
}

/**
 * 回复状态胶囊徽章（图标 + 文案双重表意）。
 */
@Composable
internal fun CommentReplyBadge(isReplied: Boolean) {
    val tone = if (isReplied) FinanceBadgeTone.SECONDARY else FinanceBadgeTone.TERTIARY
    val pair = tone.resolveColors()
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(pair.container)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (isReplied) Icons.Filled.CheckCircle else Icons.Filled.MarkChatUnread,
            contentDescription = null,
            tint = pair.content,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = if (isReplied) "已回复" else "待回复",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = pair.content,
            maxLines = 1,
            softWrap = false
        )
    }
}

internal fun commentTagTone(tagLabel: String): FinanceBadgeTone = when (tagLabel) {
    CommentTagOption.HELP.label -> FinanceBadgeTone.TERTIARY
    CommentTagOption.CONFLICT.label -> FinanceBadgeTone.ERROR
    CommentTagOption.SUGGESTION.label,
    CommentTagOption.GUIDE.label,
    CommentTagOption.REVIEW.label -> FinanceBadgeTone.SECONDARY
    else -> FinanceBadgeTone.NEUTRAL
}

/**
 * 评论卡片骨架屏。
 */
@Composable
internal fun CommentSkeletonCard(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceContainerHigh)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FinanceShimmerBlock(modifier = Modifier.size(36.dp), cornerRadius = 18.dp)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                FinanceShimmerBlock(modifier = Modifier.fillMaxWidth(0.42f).height(14.dp), cornerRadius = 6.dp)
                FinanceShimmerBlock(modifier = Modifier.fillMaxWidth(0.28f).height(11.dp), cornerRadius = 5.dp)
            }
            FinanceShimmerBlock(modifier = Modifier.width(56.dp).height(22.dp), cornerRadius = 11.dp)
        }
        FinanceShimmerBlock(modifier = Modifier.fillMaxWidth().height(14.dp), cornerRadius = 6.dp)
        FinanceShimmerBlock(modifier = Modifier.fillMaxWidth(0.76f).height(14.dp), cornerRadius = 6.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FinanceShimmerBlock(modifier = Modifier.width(96.dp).height(20.dp), cornerRadius = 10.dp)
            FinanceShimmerBlock(modifier = Modifier.width(64.dp).height(20.dp), cornerRadius = 10.dp)
        }
    }
}

/**
 * 评论列表空态卡片（区分无评论 / 筛选无命中 / 星级过滤无命中并提供恢复入口）。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommentEmptyStateCard(
    state: CommentState,
    onClearFilters: () -> Unit,
    onLoadMore: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val isLocalStarOnlyEmpty = state.commentList.isNotEmpty() && state.displayedComments.isEmpty()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surfaceContainerHighest),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (state.errorMessage != null) Icons.Filled.ErrorOutline else Icons.Filled.Forum,
                    contentDescription = null,
                    tint = if (state.errorMessage != null) colors.error else colors.onSurfaceVariant,
                    modifier = Modifier.size(26.dp)
                )
            }

            Text(
                text = when {
                    state.errorMessage != null -> "评论加载失败"
                    isLocalStarOnlyEmpty -> "当前已加载评论中无所选星级"
                    state.hasActiveFilters -> "当前筛选条件下暂无评论"
                    else -> "暂无组件评论"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            )

            state.errorMessage?.let { errorMsg ->
                Text(
                    text = errorMsg,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(4.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isLocalStarOnlyEmpty && !state.isLoadOver) {
                    Button(
                        onClick = onLoadMore,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("继续加载更多", color = colors.onPrimary)
                    }
                }
                if (state.hasActiveFilters) {
                    OutlinedButton(
                        onClick = onClearFilters,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("清除筛选", color = colors.onSurface)
                    }
                } else {
                    Button(
                        onClick = onRefresh,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("重新加载", color = colors.onPrimary)
                    }
                }
            }
        }
    }
}

/**
 * 列表底部加载状态栏（加载中 / 主动加载更多 / 已加载全部）。
 */
@Composable
internal fun CommentListFooter(
    state: CommentState,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        when {
            state.isLoadingMore -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
                    )
                    Text(
                        text = "正在加载更多评论...",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            !state.isLoadOver -> {
                OutlinedButton(
                    onClick = onLoadMore,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "加载更多",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
            }

            state.displayedComments.isNotEmpty() -> {
                Text(
                    text = "已加载全部评论",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}
