package com.lemon.mcdevmanagermp.ui.pages.community.comment.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentAction
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentSortOrder
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentCompactHeroBanner
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentControlPanel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentDetailWorkspace
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentEmptyDetailWorkspace
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentEmptyStateCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentListFooter
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentQuickTagRow
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentReplyStateSwitch
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentSkeletonCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentTopBar
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Expanded（容器宽度 >= 840dp）宽屏动态 Master-Detail 评论工作台：
 * - 顶栏直接展示匹配总数、可读排序文字按钮与重置筛选按钮；
 * - 左栏常驻紧凑概览卡（含待回复/已回复数）、回复状态切换与高频标签快捷条；
 * - 右栏平铺上一条/下一条队列导航、一键筛选/复制操作及 Ctrl/Cmd+Enter 快捷回复；
 * - 未选中时展示当前批次队列概览。
 */
@Composable
internal fun CommentExpandedLayout(
    state: CommentState,
    onAction: (CommentAction) -> Unit,
    onBack: () -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    onCopyText: (String, String) -> Unit,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val displayed = state.displayedComments
    val listState = rememberLazyListState()

    LaunchedEffect(listState, state.isLoadOver, state.isLoading, state.isLoadingMore, displayed.size) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }.distinctUntilChanged().collect { nearEnd ->
            if (nearEnd && !state.isLoadOver && !state.isLoading && !state.isLoadingMore && displayed.isNotEmpty()) {
                onAction(CommentAction.LoadMore)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(bottom = navBarBottom)
    ) {
        CommentTopBar(
            collapseFraction = 0f,
            sortOrder = state.sortOrder,
            isRefreshing = state.isLoading || state.isRefreshing,
            onBack = onBack,
            onToggleSort = {
                val next = if (state.sortOrder == CommentSortOrder.DESC) {
                    CommentSortOrder.ASC
                } else {
                    CommentSortOrder.DESC
                }
                onAction(CommentAction.SelectSortOrder(next))
            },
            onRefresh = { onAction(CommentAction.Refresh) },
            layoutMode = CommunityLayoutMode.EXPANDED,
            totalCount = if (state.isFiltered) state.displayedMatchedCount else null,
            extraActions = if (state.hasActiveFilters) {
                {
                    TextButton(onClick = { onAction(CommentAction.ClearFilters) }) {
                        Text("重置筛选")
                    }
                }
            } else null
        )

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val horizontalPadding = CommunityLayoutMetrics.expandedHorizontalPaddingDp(maxWidth.value).dp
            val paneGap = CommunityLayoutMetrics.expandedPaneGapDp(maxWidth.value).dp
            val masterWidth = CommunityLayoutMetrics.expandedMasterWidthDp(maxWidth.value).dp
            val hideHeroForFilter = CommunityLayoutMetrics.expandedShouldHideHero(
                containerHeightDp = maxHeight.value,
                isFilterExpanded = state.isFilterExpanded
            )
            val maxFilterPanelHeight = CommunityLayoutMetrics.expandedFilterMaxHeightDp(
                containerHeightDp = maxHeight.value,
                heroHidden = hideHeroForFilter,
                headerWithHeroDp = 256f,
                headerWithoutHeroDp = 168f
            ).dp

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = CommunityLayoutMetrics.EXPANDED_MAX_WIDTH_DP.dp)
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(paneGap)
            ) {
                // 左侧 Master 列表栏
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(masterWidth),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedVisibility(
                        visible = !hideHeroForFilter,
                        enter = expandVertically(tween(180)) + fadeIn(tween(180)),
                        exit = shrinkVertically(tween(140)) + fadeOut(tween(140))
                    ) {
                        CommentCompactHeroBanner(state = state)
                    }

                    CommentReplyStateSwitch(
                        selected = state.replyStateFilter,
                        onSelect = { onAction(CommentAction.SelectReplyState(it)) }
                    )

                    CommentQuickTagRow(
                        selectedTags = state.selectedTags,
                        onToggleTag = { onAction(CommentAction.ToggleTag(it)) }
                    )

                    CommentControlPanel(
                        state = state,
                        onAction = onAction,
                        onPickStartDate = onPickStartDate,
                        onPickEndDate = onPickEndDate,
                        maxFilterPanelHeight = maxFilterPanelHeight
                    )

                    when {
                        state.isLoading && state.commentList.isEmpty() -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(4, key = { "skeleton_$it" }) {
                                    CommentSkeletonCard()
                                }
                            }
                        }

                        displayed.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                                CommentEmptyStateCard(
                                    state = state,
                                    onClearFilters = { onAction(CommentAction.ClearFilters) },
                                    onLoadMore = { onAction(CommentAction.LoadMore) },
                                    onRefresh = { onAction(CommentAction.Refresh) }
                                )
                            }
                        }

                        else -> {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxWidth().weight(1f),
                                contentPadding = PaddingValues(bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(displayed, key = { it.id }) { comment ->
                                    CommentCard(
                                        comment = comment,
                                        isSelected = state.selectedCommentId == comment.id,
                                        onClick = { onAction(CommentAction.SelectComment(comment.id)) },
                                        compactMode = false,
                                        relatedRepliesCount = state.relatedRepliesFor(comment.id).size,
                                        onFilterByWork = { name -> onAction(CommentAction.FilterByWorkName(name)) }
                                    )
                                }
                                item(key = "footer") {
                                    CommentListFooter(
                                        state = state,
                                        onLoadMore = { onAction(CommentAction.LoadMore) }
                                    )
                                }
                                item(key = "bottom_spacer") { Spacer(Modifier.height(4.dp)) }
                            }
                        }
                    }
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    color = colors.outlineVariant.copy(alpha = 0.6f),
                    thickness = 1.dp
                )

                // 右侧 Detail 工作区
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = state.selectedCommentId,
                        transitionSpec = {
                            fadeIn(tween(180)) togetherWith fadeOut(tween(140))
                        },
                        label = "comment_expanded_detail"
                    ) { selectedId ->
                        val selected = selectedId?.let { id -> state.commentList.find { it.id == id } }
                        if (selected != null) {
                            val currentIndex = displayed.indexOfFirst { it.id == selected.id }
                            val positionText = if (currentIndex >= 0) {
                                "${currentIndex + 1} / ${displayed.size}"
                            } else null
                            val onPrev = if (currentIndex > 0) {
                                { onAction(CommentAction.SelectComment(displayed[currentIndex - 1].id)) }
                            } else null
                            val onNext = if (currentIndex in 0 until displayed.lastIndex) {
                                { onAction(CommentAction.SelectComment(displayed[currentIndex + 1].id)) }
                            } else null

                            CommentDetailWorkspace(
                                comment = selected,
                                relatedReplies = state.relatedRepliesFor(selected.id),
                                replyText = state.replyText,
                                isReplying = state.isReplying,
                                showTopBackBar = false,
                                onBack = { onAction(CommentAction.SelectComment(null)) },
                                onReplyTextChange = { onAction(CommentAction.UpdateReplyText(it)) },
                                onSubmitReply = { onAction(CommentAction.SubmitReply(selected.id)) },
                                onFilterByWork = { name -> onAction(CommentAction.FilterByWorkName(name)) },
                                onCopyText = onCopyText,
                                navBarBottom = 0.dp,
                                layoutMode = CommunityLayoutMode.EXPANDED,
                                queuePositionText = positionText,
                                onSelectPrev = onPrev,
                                onSelectNext = onNext
                            )
                        } else {
                            CommentEmptyDetailWorkspace(
                                state = state,
                                onClearFilters = { onAction(CommentAction.ClearFilters) }
                            )
                        }
                    }
                }
            }
        }
    }
}
