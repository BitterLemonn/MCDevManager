package com.lemon.mcdevmanagermp.ui.pages.community.feedback.components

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Feedback
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.FeedbackData
import com.lemon.mcdevmanagermp.ui.components.FinanceMetricTile
import com.lemon.mcdevmanagermp.ui.components.formatGrouped
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.iconpack.Feedback
import com.lemon.mcdevmanagermp.ui.iconpack.IconPack
import com.lemon.mcdevmanagermp.ui.iconpack.Replied
import com.lemon.mcdevmanagermp.ui.pages.community.components.FilterChipItem
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackAction
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackType
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.parseConflictContent
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.extension.toDateTimeString

private val QuickExpandedFeedbackTypes = listOf(
    FeedbackType.BUG,
    FeedbackType.SUGGESTION,
    FeedbackType.CONFLICT,
    FeedbackType.PERFORMANCE
)

/**
 * Compact（< 640dp）反馈管理常驻紧凑控制头：
 * 将搜索、筛选开关及高频回复状态快筛压缩至顶部常驻区域，滚动列表时仍可即时检索与切换待办。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackCompactHeader(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val focusManager = LocalFocusManager.current
    val filterCount = state.activeFilterCount

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(colors.surfaceContainerHigh)
                    .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(17.dp)
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (state.searchKey.isEmpty()) {
                        Text(
                            text = "搜索昵称、内容、组件名",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = state.searchKey,
                        onValueChange = { onAction(FeedbackAction.UpdateSearchKey(it)) },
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
                            .size(22.dp)
                            .clip(CircleShape)
                            .clickable { onAction(FeedbackAction.UpdateSearchKey("")) },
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

            val filterActive = state.isFilterExpanded || filterCount > 0
            Row(
                modifier = Modifier
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (filterActive) colors.primaryContainer else colors.surfaceContainerHigh)
                    .border(
                        1.dp,
                        if (filterActive) colors.primary.copy(alpha = 0.45f)
                        else colors.outlineVariant.copy(alpha = 0.6f),
                        RoundedCornerShape(12.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(),
                        onClick = { onAction(FeedbackAction.ToggleFilterPanel) }
                    )
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Tune,
                    contentDescription = "类型筛选",
                    tint = if (filterActive) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "筛选",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (filterActive) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (filterActive) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
                if (filterCount > 0) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.primary)
                            .padding(horizontal = 5.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$filterCount",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 单行横滑快捷回复状态 + 活跃类型条件
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FeedbackQuickPill(
                label = "全部",
                selected = state.filterReplied == null,
                onClick = {
                    if (state.filterReplied != null) {
                        onAction(FeedbackAction.UpdateFilterReplied(state.filterReplied))
                    }
                }
            )
            FeedbackQuickPill(
                label = "未回复",
                selected = state.filterReplied == false,
                onClick = { onAction(FeedbackAction.UpdateFilterReplied(false)) }
            )
            FeedbackQuickPill(
                label = "已回复",
                selected = state.filterReplied == true,
                onClick = { onAction(FeedbackAction.UpdateFilterReplied(true)) }
            )
            state.filterType?.let { activeApiVal ->
                val typeLabel = FeedbackType.labelOf(activeApiVal)
                Surface(
                    onClick = { onAction(FeedbackAction.UpdateFilterType(null)) },
                    shape = RoundedCornerShape(50),
                    color = colors.secondaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(start = 10.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = typeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSecondaryContainer,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "移除类型筛选",
                            tint = colors.onSecondaryContainer,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }
            if (state.hasActiveFilters) {
                Surface(
                    onClick = { onAction(FeedbackAction.ClearFilters) },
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

        AnimatedVisibility(
            visible = state.isFilterExpanded,
            enter = expandVertically(tween(180)) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(150)) + fadeOut(tween(140))
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "反馈类型",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FeedbackType.entries.forEach { entry ->
                            FilterChipItem(
                                text = entry.label,
                                isSelected = state.filterType == entry.apiValue,
                                onClick = {
                                    onAction(
                                        FeedbackAction.UpdateFilterType(
                                            if (state.filterType == entry.apiValue) null else entry.apiValue
                                        )
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Compact 手机高密度反馈摘要卡片：最大化首屏可见条数，仅保留核心扫描字段。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CompactFeedbackCard(
    feedback: FeedbackData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val conflictData = remember(feedback.id, feedback.content) {
        parseConflictContent(feedback.content)
    }
    val displayContent = remember(conflictData, feedback.content) {
        if (conflictData != null) {
            "冲突模组: ${conflictData.itemList.joinToString(", ") { it.name }}"
        } else {
            feedback.content
        }
    }

    val containerColor by animateColorAsState(
        targetValue = if (isSelected) colors.primaryContainer.copy(alpha = 0.42f) else colors.surfaceContainerHigh,
        animationSpec = AppMotion.standardColorSpec(),
        label = "compactFeedbackBg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colors.primary else colors.outlineVariant.copy(alpha = 0.4f),
        animationSpec = AppMotion.standardColorSpec(),
        label = "compactFeedbackBorder",
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            ),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = feedback.commitNickname.ifBlank { "匿名玩家" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                if (feedback.picList.isNotEmpty()) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = "附带图片",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                if (feedback.haveLogFile) {
                    Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = "附带日志",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                if (feedback.reply != null) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "已回复",
                        tint = colors.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                } else if (feedback.forbidReply) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = "不允许回复",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    text = feedback.createTime.toDateTimeString(),
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Text(
                text = displayContent,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textColor.copy(alpha = 0.86f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (feedback.resName.isNotBlank()) {
                    FeedbackTinyTag(feedback.resName, colors.primary)
                }
                if (feedback.type.isNotBlank()) {
                    FeedbackTinyTag(feedback.type, colors.secondary)
                }
            }
        }
    }
}

/**
 * Medium（640~839dp）顶部概览条：按需展示过滤匹配数，提供回复状态快筛与附件统计。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackOverviewStrip(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.48f))
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (state.hasActiveFilters) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "匹配",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp),
                            maxLines = 1
                        )
                        Text(
                            text = state.displayedMatchedCount.formatGrouped(),
                            style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                            fontWeight = FontWeight.Bold,
                            color = colors.onSurface,
                            maxLines = 1
                        )
                        Text(
                            text = "条",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 3.dp),
                            maxLines = 1
                        )
                    }
                } else {
                    Text(
                        text = "回复状态",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FeedbackQuickPill(
                        label = "全部",
                        selected = state.filterReplied == null,
                        onClick = {
                            if (state.filterReplied != null) {
                                onAction(FeedbackAction.UpdateFilterReplied(state.filterReplied))
                            }
                        }
                    )
                    FeedbackQuickPill(
                        label = "未回复 ${state.loadedUnrepliedCount}",
                        selected = state.filterReplied == false,
                        onClick = { onAction(FeedbackAction.UpdateFilterReplied(false)) }
                    )
                    FeedbackQuickPill(
                        label = "已回复 ${state.loadedRepliedCount}",
                        selected = state.filterReplied == true,
                        onClick = { onAction(FeedbackAction.UpdateFilterReplied(true)) }
                    )
                }
            }

            if (state.loadedWithImagesCount > 0 || state.loadedWithLogsCount > 0) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (state.loadedWithImagesCount > 0) {
                        Text(
                            text = "含图 ${state.loadedWithImagesCount} 条",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onSurfaceVariant
                        )
                    }
                    if (state.loadedWithLogsCount > 0) {
                        Text(
                            text = "含日志 ${state.loadedWithLogsCount} 条",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

/**
 * Expanded 左侧栏紧凑总览横幅：呈现队列状态、附件统计与过滤态匹配数。
 */
@Composable
internal fun FeedbackMasterBanner(
    state: FeedbackState,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.primaryContainer)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Feedback,
                    contentDescription = null,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = if (state.hasActiveFilters) "匹配反馈" else "反馈概览",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onPrimaryContainer.copy(alpha = 0.85f),
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (state.hasActiveFilters) {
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "待回复 ${state.loadedUnrepliedCount}",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = colors.onPrimaryContainer.copy(alpha = 0.82f),
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "已回复 ${state.loadedRepliedCount}",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = colors.onPrimaryContainer.copy(alpha = 0.78f)
            )
            if (state.loadedWithLogsCount > 0) {
                Text(
                    text = "日志 ${state.loadedWithLogsCount}",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.onPrimaryContainer.copy(alpha = 0.78f)
                )
            }
        }
    }
}

/**
 * Expanded 左侧栏常驻回复状态分段切换器。
 */
@Composable
internal fun FeedbackReplyStateSwitch(
    selected: Boolean?,
    onSelect: (Boolean?) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val options = listOf(
        Triple(null, "全部", selected == null),
        Triple(false, "未回复", selected == false),
        Triple(true, "已回复", selected == true)
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceContainerHigh)
            .border(1.dp, colors.outlineVariant.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEach { (value, label, isSelected) ->
            val interaction = remember { MutableInteractionSource() }
            val isHovered by interaction.collectIsHoveredAsState()
            val bg by animateColorAsState(
                targetValue = when {
                    isSelected -> colors.secondaryContainer
                    isHovered -> colors.surfaceContainerHighest
                    else -> Color.Transparent
                },
                animationSpec = tween(150),
                label = "feedback_seg_bg"
            )
            val fg = if (isSelected) colors.onSecondaryContainer else colors.onSurfaceVariant
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(bg)
                    .hoverable(interaction)
                    .clickable(
                        interactionSource = interaction,
                        indication = ripple(),
                        onClick = { onSelect(value) }
                    )
                    .padding(horizontal = 6.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = null,
                        tint = fg,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(3.dp))
                }
                Text(
                    text = label,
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
 * Expanded 左侧栏常驻高频反馈类型快捷条，避免宽屏下每次都展开抽屉。
 */
@Composable
internal fun FeedbackQuickTypeRow(
    selectedType: String?,
    onToggleType: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        QuickExpandedFeedbackTypes.forEach { entry ->
            val isSelected = selectedType == entry.apiValue
            FeedbackQuickPill(
                label = entry.label,
                selected = isSelected,
                onClick = {
                    onToggleType(if (isSelected) null else entry.apiValue)
                }
            )
        }
    }
}

/**
 * Expanded 右栏未选中反馈时的队列概览面板。
 */
@Composable
internal fun FeedbackEmptyDetailWorkspace(
    state: FeedbackState,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Feedback,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "选择一条反馈查看详情",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )

                if (state.feedbackList.isNotEmpty() && state.hasActiveFilters) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FinanceMetricTile(
                            label = "匹配总数",
                            value = state.displayedMatchedCount.formatGrouped(),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (state.hasActiveFilters) {
                    OutlinedButton(
                        onClick = onClearFilters,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("重置筛选", color = colors.onSurface)
                    }
                }
            }
        }
    }
}

@Composable
internal fun FeedbackQuickPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) colors.primaryContainer else colors.surfaceContainerHighest,
        border = BorderStroke(
            1.dp,
            if (selected) colors.primary.copy(alpha = 0.45f) else colors.outlineVariant.copy(alpha = 0.45f)
        )
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) colors.onPrimaryContainer else colors.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun FeedbackTinyTag(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
