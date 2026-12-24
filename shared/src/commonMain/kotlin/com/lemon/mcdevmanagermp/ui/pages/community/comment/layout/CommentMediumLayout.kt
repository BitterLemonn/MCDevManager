package com.lemon.mcdevmanagermp.ui.pages.community.comment.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.components.CollapsingTopBarHeight
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentAction
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentSortOrder
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentControlPanel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentDetailWorkspace
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentEmptyStateCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentListFooter
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentOverviewHeroCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentSkeletonCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentTopBar
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Medium（容器宽度 640~839dp）评论管理双列平板布局：
 * 保留概览卡与完整控制面板，卡片展示关联回复数/日志标识与可点击组件筛选；
 * 详情态在顶栏提供“上一条 / 下一条”快速切条能力。
 */
@Composable
internal fun CommentMediumLayout(
    state: CommentState,
    onAction: (CommentAction) -> Unit,
    onBack: () -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    onCopyText: (String, String) -> Unit,
    statusBarTop: Dp,
    navBarBottom: Dp
) {
    val displayed = state.displayedComments

    AnimatedContent(
        targetState = state.selectedComment,
        contentKey = { it?.id },
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(tween(260)) { it / 2 } + fadeIn(tween(220))) togetherWith
                    (slideOutHorizontally(tween(180)) { -it / 4 } + fadeOut(tween(160)))
            } else {
                (slideInHorizontally(tween(240)) { -it / 3 } + fadeIn(tween(200))) togetherWith
                    (slideOutHorizontally(tween(180)) { it / 2 } + fadeOut(tween(160)))
            }
        },
        label = "comment_medium_nav"
    ) { selected ->
        if (selected != null) {
            val currentIndex = displayed.indexOfFirst { it.id == selected.id }
            val positionText = if (currentIndex >= 0) "${currentIndex + 1}/${displayed.size}" else null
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
                showTopBackBar = true,
                onBack = { onAction(CommentAction.SelectComment(null)) },
                onReplyTextChange = { onAction(CommentAction.UpdateReplyText(it)) },
                onSubmitReply = { onAction(CommentAction.SubmitReply(selected.id)) },
                onFilterByWork = { name ->
                    onAction(CommentAction.SelectComment(null))
                    onAction(CommentAction.FilterByWorkName(name))
                },
                onCopyText = onCopyText,
                navBarBottom = navBarBottom,
                layoutMode = CommunityLayoutMode.MEDIUM,
                queuePositionText = positionText,
                onSelectPrev = onPrev,
                onSelectNext = onNext
            )
        } else {
            MediumCommentGridScreen(
                state = state,
                onAction = onAction,
                onBack = onBack,
                onPickStartDate = onPickStartDate,
                onPickEndDate = onPickEndDate,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )
        }
    }
}

@Composable
private fun MediumCommentGridScreen(
    state: CommentState,
    onAction: (CommentAction) -> Unit,
    onBack: () -> Unit,
    onPickStartDate: () -> Unit,
    onPickEndDate: () -> Unit,
    statusBarTop: Dp,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val gridState = rememberLazyGridState()
    val collapseFraction by remember {
        derivedStateOf {
            if (gridState.firstVisibleItemIndex > 0) 1f
            else (gridState.firstVisibleItemScrollOffset / 120f).coerceIn(0f, 1f)
        }
    }
    val displayed = state.displayedComments

    LaunchedEffect(gridState, state.isLoadOver, state.isLoading, state.isLoadingMore, displayed.size) {
        snapshotFlow {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = gridState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 4
        }.distinctUntilChanged().collect { nearEnd ->
            if (nearEnd && !state.isLoadOver && !state.isLoading && !state.isLoadingMore && displayed.isNotEmpty()) {
                onAction(CommentAction.LoadMore)
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val horizontalPadding = CommunityLayoutMetrics.mediumHorizontalPaddingDp(maxWidth.value).dp

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = CommunityLayoutMetrics.MEDIUM_MAX_WIDTH_DP.dp),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = statusBarTop + CollapsingTopBarHeight + 4.dp,
                bottom = navBarBottom + 20.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                CommentOverviewHeroCard(
                    state = state,
                    onSelectReplyState = { onAction(CommentAction.SelectReplyState(it)) }
                )
            }

            item(key = "control", span = { GridItemSpan(maxLineSpan) }) {
                CommentControlPanel(
                    state = state,
                    onAction = onAction,
                    onPickStartDate = onPickStartDate,
                    onPickEndDate = onPickEndDate
                )
            }

            when {
                state.isLoading && state.commentList.isEmpty() -> {
                    items(6, key = { "skeleton_$it" }) {
                        CommentSkeletonCard()
                    }
                }

                displayed.isEmpty() -> {
                    item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                        CommentEmptyStateCard(
                            state = state,
                            onClearFilters = { onAction(CommentAction.ClearFilters) },
                            onLoadMore = { onAction(CommentAction.LoadMore) },
                            onRefresh = { onAction(CommentAction.Refresh) }
                        )
                    }
                }

                else -> {
                    items(displayed, key = { it.id }) { comment ->
                        CommentCard(
                            comment = comment,
                            isSelected = false,
                            onClick = { onAction(CommentAction.SelectComment(comment.id)) },
                            compactMode = false,
                            relatedRepliesCount = state.relatedRepliesFor(comment.id).size,
                            onFilterByWork = { name -> onAction(CommentAction.FilterByWorkName(name)) }
                        )
                    }
                    item(key = "footer", span = { GridItemSpan(maxLineSpan) }) {
                        CommentListFooter(
                            state = state,
                            onLoadMore = { onAction(CommentAction.LoadMore) }
                        )
                    }
                }
            }

            item(key = "bottom_spacer", span = { GridItemSpan(maxLineSpan) }) {
                Spacer(Modifier.height(4.dp))
            }
        }

        CommentTopBar(
            collapseFraction = collapseFraction,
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
            layoutMode = CommunityLayoutMode.MEDIUM
        )
    }
}
