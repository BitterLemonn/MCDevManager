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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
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
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Medium (600~840dp) 评论管理双列自适应网格布局：
 * 概览卡与搜索筛选控制栏跨满两列，下方评论卡片以双列等宽网格排布；
 * 点击任意评论平滑切入居中限宽的详情工作区。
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
                navBarBottom = navBarBottom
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 18.dp,
                end = 18.dp,
                top = statusBarTop + 60.dp,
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
                            onClick = { onAction(CommentAction.SelectComment(comment.id)) }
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
            onRefresh = { onAction(CommentAction.Refresh) }
        )
    }
}
