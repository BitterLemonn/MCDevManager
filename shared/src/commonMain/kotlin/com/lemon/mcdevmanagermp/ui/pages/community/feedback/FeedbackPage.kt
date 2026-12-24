package com.lemon.mcdevmanagermp.ui.pages.community.feedback

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.github.panpf.sketch.AsyncImage
import com.github.panpf.sketch.rememberAsyncImageState
import com.github.panpf.sketch.request.ComposableImageOptions
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.ConflictModsVO
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.FeedbackData
import com.lemon.mcdevmanagermp.platform.BackHandler
import com.lemon.mcdevmanagermp.platform.copyTextToClipboard
import com.lemon.mcdevmanagermp.ui.components.CollapsingTopBar
import com.lemon.mcdevmanagermp.ui.components.ImagePreviewOverlay
import com.lemon.mcdevmanagermp.ui.components.LocalSnackbarHostState
import com.lemon.mcdevmanagermp.ui.components.LocalToastScope
import com.lemon.mcdevmanagermp.ui.components.SelectableTextContainer
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.components.formatGrouped
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.iconpack.IconPack
import com.lemon.mcdevmanagermp.ui.iconpack.Replied
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.pages.community.components.FilterChipItem
import com.lemon.mcdevmanagermp.ui.pages.community.components.FilterGroupDef
import com.lemon.mcdevmanagermp.ui.pages.community.components.ModernFilterBar
import com.lemon.mcdevmanagermp.ui.pages.community.components.ReplyInputBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout.CompactFeedbackLayout
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout.ExpandedFeedbackLayout
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout.MediumFeedbackLayout
import androidx.compose.animation.animateColorAsState
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.extension.toDateTimeString
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

// ============================================================
// FeedbackType enum
// ============================================================

enum class FeedbackType(val label: String, val apiValue: String) {
    BUG("故障问题", "0"),
    SUGGESTION("玩法建议", "1"),
    COPYRIGHT("内容侵权", "2"),
    OTHER("其他", "3"),
    CONFLICT("组件冲突", "4"),
    MY_HILL("我的山头", "5"),
    PERFORMANCE("性能反馈", "6");

    companion object {
        fun labelOf(value: String): String = entries.find { it.apiValue == value }?.label ?: "未知"
    }
}

// ============================================================
// JSON parser for conflict content
// ============================================================

private val conflictJson = Json { ignoreUnknownKeys = true }

internal fun parseConflictContent(content: String): ConflictModsVO? {
    return try {
        if (content.trimStart().startsWith("{")) conflictJson.decodeFromString<ConflictModsVO>(content) else null
    } catch (_: Exception) { null }
}

// ============================================================
// Main Page
// ============================================================

@Composable
fun FeedbackPage(onBack: () -> Unit) {
    val viewModel = remember { FeedbackViewModel() }
    val state by viewModel.state.collectAsState()
    val colors = LocalAppColors.current
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    viewModel.effect.collectUiEffect { effect ->
        when (effect) {
            is FeedbackEffect.ShowToast -> showToast(effect.message)
            FeedbackEffect.ReplySuccess -> showToast("回复成功")
        }
    }

    val snackbarHostState = LocalSnackbarHostState.current
    val toastScope = LocalToastScope.current
    val handleCopyText: (String, String) -> Unit = { label, value ->
        if (value.isNotBlank()) {
            copyTextToClipboard(value)
            toastScope.launch {
                snackbarHostState.showSnackbar("已复制$label")
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(colors.background)) {
        val layoutMode = CommunityLayoutMetrics.resolveMode(maxWidth.value)

        // 仅在单栏/双列全屏详情态下拦截系统返回以退回列表
        BackHandler(enabled = layoutMode != CommunityLayoutMode.EXPANDED && state.selectedFeedback != null) {
            viewModel.dispatch(FeedbackAction.SelectFeedback(null))
        }

        when (layoutMode) {
            CommunityLayoutMode.EXPANDED -> ExpandedFeedbackLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onCopyText = handleCopyText,
                navBarBottom = navBarBottom
            )

            CommunityLayoutMode.MEDIUM -> MediumFeedbackLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onCopyText = handleCopyText,
                navBarBottom = navBarBottom
            )

            CommunityLayoutMode.COMPACT -> CompactFeedbackLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onCopyText = handleCopyText,
                navBarBottom = navBarBottom
            )
        }
    }
}

// ============================================================
// Filter bar for feedback
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackFilterBar(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    horizontalPadding: Dp = 12.dp,
    verticalPadding: Dp = 6.dp,
    maxExpandedHeight: Dp = 200.dp,
) {
    val colors = LocalAppColors.current

    val filterGroups = buildList {
        add(FilterGroupDef(
            "type", "类型",
            FeedbackType.entries.map { it.label },
            selectedValues = setOfNotNull(state.filterType?.let { apiVal ->
                FeedbackType.entries.find { e -> e.apiValue == apiVal }?.label
            })
        ))
    }

    ModernFilterBar(
        groups = filterGroups,
        searchQuery = state.searchKey,
        onSearchChange = { onAction(FeedbackAction.UpdateSearchKey(it)) },
        searchPlaceholder = "搜索昵称、内容、组件名...",
        onToggleFilter = { key, value ->
            when (key) {
                "type" -> {
                    val typeEntry = FeedbackType.entries.find { it.label == value }
                    val currentType = state.filterType
                    onAction(FeedbackAction.UpdateFilterType(
                        if (currentType == typeEntry?.apiValue) null else typeEntry?.apiValue
                    ))
                }
            }
        },
        onClearAll = { onAction(FeedbackAction.ClearFilters) },
        isExpanded = state.isFilterExpanded,
        onToggleExpanded = { onAction(FeedbackAction.ToggleFilterPanel) },
        horizontalPadding = horizontalPadding,
        verticalPadding = verticalPadding,
        maxExpandedHeight = maxExpandedHeight,
        expandedExtras = {
            Text(
                text = "回复状态",
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChipItem(
                    text = "已回复",
                    isSelected = state.filterReplied == true,
                    onClick = { onAction(FeedbackAction.UpdateFilterReplied(true)) }
                )
                FilterChipItem(
                    text = "未回复",
                    isSelected = state.filterReplied == false,
                    onClick = { onAction(FeedbackAction.UpdateFilterReplied(false)) }
                )
            }
        },
    )
}

// ============================================================
// Shared Components
// ============================================================

@Composable
internal fun FeedbackTopBar(
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    isRefreshing: Boolean = false,
    trailingHint: String? = null,
    extraActions: (@Composable () -> Unit)? = null
) {
    val colors = LocalAppColors.current
    CollapsingTopBar(
        title = "玩家反馈",
        collapseFraction = 0f,
        onBack = onBack,
        actions = {
            if (!trailingHint.isNullOrBlank()) {
                Text(
                    text = trailingHint,
                    style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(end = 4.dp)
                )
            }
            extraActions?.invoke()
            IconButton(onClick = onRefresh, enabled = !isRefreshing) {
                if (isRefreshing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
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
internal fun FeedbackListContent(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 12.dp,
    topPadding: Dp = 8.dp,
    bottomPadding: Dp = 8.dp,
    listState: androidx.compose.foundation.lazy.LazyListState = rememberLazyListState(),
    compactCards: Boolean = false,
    onFilterByWork: ((String) -> Unit)? = null,
    headerContent: (@Composable () -> Unit)? = null
) {
    val colors = LocalAppColors.current

    val filteredList = state.filteredFeedbackList

    LaunchedEffect(listState, state.isLoadOver, state.isLoading, state.filterReplied, filteredList.size) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }.distinctUntilChanged().collect { nearEnd ->
            val hasClientFilter = state.filterReplied != null
            if (nearEnd && !state.isLoadOver && !state.isLoading && !hasClientFilter) {
                onAction(FeedbackAction.LoadMore)
            }
        }
    }

    if (headerContent == null && state.isLoading && state.feedbackList.isEmpty()) {
        Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(modifier = Modifier.size(32.dp), color = colors.primary, strokeWidth = 3.dp)
        }
        return
    }

    if (headerContent == null && (state.feedbackList.isEmpty() || filteredList.isEmpty())) {
        Box(
            modifier = modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
            contentAlignment = Alignment.Center
        ) {
            FeedbackEmptyState(
                state = state,
                isClientFilterEmpty = state.feedbackList.isNotEmpty() && filteredList.isEmpty(),
                onAction = onAction
            )
        }
        return
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(
            start = horizontalPadding,
            end = horizontalPadding,
            top = topPadding,
            bottom = bottomPadding
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (headerContent != null) {
            item(key = "header") {
                headerContent()
            }
        }

        when {
            state.isLoading && state.feedbackList.isEmpty() -> {
                item(key = "loading") {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(32.dp),
                            color = colors.primary,
                            strokeWidth = 3.dp
                        )
                    }
                }
            }

            state.feedbackList.isEmpty() || filteredList.isEmpty() -> {
                item(key = "empty") {
                    FeedbackEmptyState(
                        state = state,
                        isClientFilterEmpty = state.feedbackList.isNotEmpty() && filteredList.isEmpty(),
                        onAction = onAction
                    )
                }
            }

            else -> {
                items(filteredList.size) { index ->
                    val feedback = filteredList[index]
                    if (compactCards) {
                        com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.CompactFeedbackCard(
                            feedback = feedback,
                            isSelected = state.selectedFeedback?.id == feedback.id,
                            onClick = { onAction(FeedbackAction.SelectFeedback(feedback)) }
                        )
                    } else {
                        FeedbackSummaryCard(
                            feedback = feedback,
                            isSelected = state.selectedFeedback?.id == feedback.id,
                            onClick = { onAction(FeedbackAction.SelectFeedback(feedback)) },
                            onFilterByWork = onFilterByWork
                        )
                    }
                }

                if (state.isLoading && !state.isLoadOver) {
                    item(key = "loading_more") {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = colors.primary,
                                strokeWidth = 2.dp
                            )
                        }
                    }
                }

                if (state.isLoadOver) {
                    item(key = "loaded_all") {
                        Text(
                            text = "已加载全部反馈",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackEmptyState(
    state: FeedbackState,
    isClientFilterEmpty: Boolean,
    onAction: (FeedbackAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val hasFilters = state.filterType != null || state.searchKey.isNotBlank() || state.filterReplied != null
    val message = when {
        isClientFilterEmpty -> {
            val label = if (state.filterReplied == true) "已回复" else "未回复"
            "当前已加载反馈中无${label}记录"
        }
        hasFilters -> "当前筛选条件下暂无反馈"
        else -> "暂无反馈数据"
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (isClientFilterEmpty || hasFilters) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isClientFilterEmpty && !state.isLoadOver) {
                    OutlinedButton(
                        onClick = { onAction(FeedbackAction.LoadMore) },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text("继续加载更多", color = colors.onSurface)
                    }
                }
                OutlinedButton(
                    onClick = { onAction(FeedbackAction.ClearFilters) },
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("清除筛选")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackSummaryCard(
    feedback: FeedbackData,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFilterByWork: ((String) -> Unit)? = null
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

    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val cardColor by animateColorAsState(
        targetValue = when {
            isSelected -> colors.primaryContainer.copy(alpha = 0.42f)
            isHovered -> colors.surfaceContainerHighest
            else -> colors.surfaceContainerHigh
        },
        animationSpec = AppMotion.standardColorSpec(),
        label = "feedbackCardBg",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isSelected -> colors.primary
            isHovered -> colors.outlineVariant
            else -> colors.outlineVariant.copy(alpha = 0.42f)
        },
        animationSpec = AppMotion.standardColorSpec(),
        label = "feedbackCardBorder",
    )
    val borderStroke = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .hoverable(interactionSource)
            .clip(RoundedCornerShape(12.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            ),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = borderStroke,
        shape = RoundedCornerShape(12.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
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
                Spacer(Modifier.width(8.dp))
                Text(
                    text = feedback.createTime.toDateTimeString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Spacer(Modifier.height(6.dp))

            Text(
                text = displayContent,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textColor.copy(alpha = 0.85f),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(Modifier.height(8.dp))

            feedback.reply?.takeIf { it.isNotBlank() }?.let { replyPreview ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.secondaryContainer.copy(alpha = 0.55f))
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = colors.onSecondaryContainer,
                        modifier = Modifier.padding(top = 1.dp).size(12.dp)
                    )
                    Text(
                        text = "已回复：$replyPreview",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSecondaryContainer,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                if (feedback.resName.isNotBlank()) {
                    ChipLabel(
                        text = feedback.resName,
                        color = colors.primary,
                        onClick = onFilterByWork?.let { cb -> { cb(feedback.resName) } }
                    )
                }
                if (feedback.type.isNotBlank()) {
                    ChipLabel(feedback.type, colors.secondary)
                }
                if (feedback.forbidReply) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = "禁回",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(2.dp))
                        Text(
                            text = "禁回",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (feedback.picList.isNotEmpty()) {
                    Text(
                        text = "${feedback.picList.size}图",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false
                    )
                }
                if (feedback.haveLogFile) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = "含日志",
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FeedbackDetailPanel(
    feedback: FeedbackData,
    replyText: String,
    isReplying: Boolean,
    onReplyTextChange: (String) -> Unit,
    onSubmitReply: () -> Unit,
    onBack: () -> Unit,
    navBarBottom: Dp,
    modifier: Modifier = Modifier,
    layoutMode: CommunityLayoutMode = CommunityLayoutMode.COMPACT,
    showTopBackBar: Boolean = true,
    queuePositionText: String? = null,
    onSelectPrev: (() -> Unit)? = null,
    onSelectNext: (() -> Unit)? = null,
    onFilterByWork: ((String) -> Unit)? = null,
    onCopyText: ((label: String, value: String) -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val conflictData = remember(feedback.id, feedback.content) {
        parseConflictContent(feedback.content)
    }
    var viewerImageUrl by remember(feedback.id) { mutableStateOf<String?>(null) }
    val isExpanded = layoutMode == CommunityLayoutMode.EXPANDED
    val isMedium = layoutMode == CommunityLayoutMode.MEDIUM

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().background(colors.background)) {
            if (showTopBackBar) {
                CollapsingTopBar(
                    title = feedback.resName.ifBlank { "反馈详情" },
                    collapseFraction = 0f,
                    onBack = onBack,
                    actions = {
                        if (isMedium && (onSelectPrev != null || onSelectNext != null)) {
                            if (!queuePositionText.isNullOrBlank()) {
                                Text(
                                    text = queuePositionText,
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant,
                                    modifier = Modifier.padding(end = 2.dp)
                                )
                            }
                            IconButton(onClick = { onSelectPrev?.invoke() }, enabled = onSelectPrev != null) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "上一条",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(onClick = { onSelectNext?.invoke() }, enabled = onSelectNext != null) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "下一条",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        } else if (layoutMode == CommunityLayoutMode.COMPACT && feedback.resName.isNotBlank() && onFilterByWork != null) {
                            IconButton(onClick = { onFilterByWork(feedback.resName) }) {
                                Icon(
                                    imageVector = Icons.Filled.FilterAlt,
                                    contentDescription = "只看该组件",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                )
            } else {
                // Expanded 桌面宽屏效率工具栏：平铺队列切条、按组件筛选与常用复制操作
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = feedback.resName.ifBlank { "反馈详情" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (!queuePositionText.isNullOrBlank()) {
                        Text(
                            text = queuePositionText,
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    if (onSelectPrev != null || onSelectNext != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            IconButton(
                                onClick = { onSelectPrev?.invoke() },
                                enabled = onSelectPrev != null,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "上一条",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { onSelectNext?.invoke() },
                                enabled = onSelectNext != null,
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "下一条",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = CommunityLayoutMetrics.DETAIL_MAX_READING_WIDTH_DP.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // 宽屏/平板详情快捷操作条（组件筛选、复制 UID / 反馈 ID）
                    if ((isExpanded || isMedium) && (onFilterByWork != null || onCopyText != null)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (feedback.resName.isNotBlank() && onFilterByWork != null) {
                                Surface(
                                    onClick = { onFilterByWork(feedback.resName) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.primaryContainer.copy(alpha = 0.7f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.FilterAlt,
                                            contentDescription = null,
                                            tint = colors.onPrimaryContainer,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "只看该组件",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                            if (feedback.commitUid.isNotBlank() && onCopyText != null) {
                                Surface(
                                    onClick = { onCopyText("玩家 UID", feedback.commitUid) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.surfaceContainerHighest
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "复制 UID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (isExpanded && feedback.iid.isNotBlank() && onCopyText != null) {
                                Surface(
                                    onClick = { onCopyText("模组 ID", feedback.iid) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.surfaceContainerHighest
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "复制模组 ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            if (isExpanded && feedback.id.isNotBlank() && onCopyText != null) {
                                Surface(
                                    onClick = { onCopyText("反馈 ID", feedback.id) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = colors.surfaceContainerHighest
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = null,
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "复制反馈 ID",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val stackHeader = maxWidth.value < CommunityLayoutMetrics.DETAIL_HEADER_STACK_BREAKPOINT_DP
                        if (stackHeader) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = feedback.commitNickname.ifBlank { "匿名玩家" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "UID: ${feedback.commitUid}",
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .then(
                                                if (feedback.commitUid.isNotBlank() && onCopyText != null) {
                                                    Modifier.clickable { onCopyText("玩家 UID", feedback.commitUid) }
                                                } else Modifier
                                            )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = feedback.createTime.toDateTimeString(),
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = feedback.commitNickname.ifBlank { "匿名玩家" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textColor,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "UID: ${feedback.commitUid}",
                                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = if (feedback.commitUid.isNotBlank() && onCopyText != null) {
                                            Modifier.clickable { onCopyText("玩家 UID", feedback.commitUid) }
                                        } else Modifier
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = feedback.createTime.toDateTimeString(),
                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        itemVerticalAlignment = Alignment.CenterVertically
                    ) {
                        if (feedback.resName.isNotBlank()) {
                            ChipLabel(feedback.resName, colors.primary)
                        }
                        if (feedback.type.isNotBlank()) {
                            ChipLabel(feedback.type, colors.secondary)
                        }
                        if (feedback.reply != null) {
                            ChipLabel("已回复", colors.primary)
                        }
                        if (feedback.haveLogFile) {
                            ChipLabel("附带日志", colors.onSurfaceVariant)
                        }
                    }

                    if (conflictData != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceContainerHighest, RoundedCornerShape(8.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "冲突模组",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                            conflictData.itemList.forEach { mod ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = mod.name,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textColor,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (mod.iid != null) {
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "IID: ${mod.iid}",
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = if (onCopyText != null) {
                                                Modifier.clickable { onCopyText("冲突模组 IID", mod.iid.toString()) }
                                            } else Modifier
                                        )
                                    }
                                }
                            }
                            if (conflictData.detail != null) {
                                SelectableTextContainer(enabled = isExpanded) {
                                    Text(
                                        text = conflictData.detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)

                    if (conflictData == null) {
                        SelectableTextContainer(enabled = isExpanded) {
                            Text(
                                text = feedback.content,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textColor,
                                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.4
                            )
                        }
                    }

                    if (feedback.haveLogFile) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surfaceContainerHighest)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AttachFile,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = feedback.feedbackLogFile.takeIf { it.isNotBlank() } ?: "玩家已附带日志文件",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (feedback.feedbackLogFile.isNotBlank() && onCopyText != null) {
                                Surface(
                                    onClick = { onCopyText("日志信息", feedback.feedbackLogFile) },
                                    shape = RoundedCornerShape(6.dp),
                                    color = colors.primaryContainer
                                ) {
                                    Text(
                                        text = "复制",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (feedback.picList.isNotEmpty()) {
                        Text(
                            text = "附件图片 (${feedback.picList.size})",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val thumbSize = if (maxWidth >= 520.dp) 96.dp else 80.dp
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                feedback.picList.forEach { url ->
                                    AsyncImage(
                                        uri = url,
                                        state = rememberAsyncImageState(ComposableImageOptions {
                                            sizeMultiplier(5.0f)
                                        }),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(thumbSize)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { viewerImageUrl = url },
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            }
                        }
                    }

                    if (feedback.reply != null) {
                        HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
                        Text(
                            text = "开发者回复",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        SelectableTextContainer(enabled = isExpanded) {
                            Text(
                                text = feedback.reply,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textColor.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            if (!feedback.forbidReply) {
                HorizontalDivider(color = colors.outlineVariant, thickness = 1.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surface)
                        .padding(bottom = navBarBottom),
                    contentAlignment = Alignment.Center
                ) {
                    ReplyInputBar(
                        value = replyText,
                        onValueChange = onReplyTextChange,
                        onSubmit = onSubmitReply,
                        placeholder = "回复 ${feedback.commitNickname}...",
                        isEnabled = !isReplying,
                        enableCtrlEnterSubmit = isExpanded,
                        shortcutHint = if (isExpanded) "Ctrl+Enter / Cmd+Enter 发送" else null,
                        modifier = Modifier.widthIn(max = CommunityLayoutMetrics.DETAIL_MAX_READING_WIDTH_DP.dp)
                    )
                }
            } else {
                Surface(
                    color = colors.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = navBarBottom),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "该反馈不允许回复",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier
                                .widthIn(max = CommunityLayoutMetrics.DETAIL_MAX_READING_WIDTH_DP.dp)
                                .fillMaxWidth()
                                .padding(12.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        val currentViewerUrl = viewerImageUrl
        if (currentViewerUrl != null) {
            ImagePreviewOverlay(
                imageUrl = currentViewerUrl,
                onDismiss = { viewerImageUrl = null }
            )
        }
    }
}


// ============================================================
// Utility
// ============================================================

@Composable
private fun ChipLabel(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(color.copy(alpha = 0.12f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp)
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

