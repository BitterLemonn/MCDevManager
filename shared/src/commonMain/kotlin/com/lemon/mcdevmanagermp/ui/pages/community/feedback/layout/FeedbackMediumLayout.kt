package com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout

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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackAction
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackDetailPanel
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackEmptyState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackFilterBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackSummaryCard
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackTopBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackOverviewStrip
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Medium（容器宽度 640~839dp）玩家反馈平板双列布局：
 * 展示统计概览条（含未回复/已回复与附件统计）及富信息双列卡片（含回复预览与日志/禁回标识）；
 * 详情态支持顶栏“上一条 / 下一条”快速切条与常用复制/筛选操作。
 */
@Composable
internal fun MediumFeedbackLayout(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    onBack: () -> Unit,
    onCopyText: (label: String, value: String) -> Unit,
    navBarBottom: Dp
) {
    val filteredList = state.filteredFeedbackList

    AnimatedContent(
        targetState = state.selectedFeedback,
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
        label = "feedback_medium_nav"
    ) { feedback ->
        if (feedback != null) {
            val currentIndex = filteredList.indexOfFirst { it.id == feedback.id }
            val positionText = if (currentIndex >= 0) "${currentIndex + 1}/${filteredList.size}" else null
            val onPrev = if (currentIndex > 0) {
                { onAction(FeedbackAction.SelectFeedback(filteredList[currentIndex - 1])) }
            } else null
            val onNext = if (currentIndex in 0 until filteredList.lastIndex) {
                { onAction(FeedbackAction.SelectFeedback(filteredList[currentIndex + 1])) }
            } else null

            FeedbackDetailPanel(
                feedback = feedback,
                replyText = state.replyText,
                isReplying = state.isReplying,
                onReplyTextChange = { onAction(FeedbackAction.UpdateReplyText(it)) },
                onSubmitReply = { onAction(FeedbackAction.SubmitReply(feedback.id)) },
                onBack = { onAction(FeedbackAction.SelectFeedback(null)) },
                navBarBottom = navBarBottom,
                layoutMode = CommunityLayoutMode.MEDIUM,
                showTopBackBar = true,
                queuePositionText = positionText,
                onSelectPrev = onPrev,
                onSelectNext = onNext,
                onFilterByWork = { name ->
                    onAction(FeedbackAction.SelectFeedback(null))
                    onAction(FeedbackAction.FilterByWorkName(name))
                },
                onCopyText = onCopyText
            )
        } else {
            MediumFeedbackGridScreen(
                state = state,
                onAction = onAction,
                onBack = onBack,
                navBarBottom = navBarBottom
            )
        }
    }
}

@Composable
private fun MediumFeedbackGridScreen(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    onBack: () -> Unit,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val gridState = rememberLazyGridState()
    val showDivider by remember {
        derivedStateOf {
            gridState.firstVisibleItemIndex > 0 || gridState.firstVisibleItemScrollOffset > 4
        }
    }
    val filteredList = state.filteredFeedbackList

    LaunchedEffect(gridState, state.isLoadOver, state.isLoading, state.filterReplied, filteredList.size) {
        snapshotFlow {
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = gridState.layoutInfo.totalItemsCount
            total > 0 && lastVisible >= total - 3
        }.distinctUntilChanged().collect { nearEnd ->
            val hasClientFilter = state.filterReplied != null
            if (nearEnd && !state.isLoadOver && !state.isLoading && !hasClientFilter) {
                onAction(FeedbackAction.LoadMore)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        FeedbackTopBar(
            onBack = onBack,
            onRefresh = { onAction(FeedbackAction.Refresh) },
            isRefreshing = state.isRefreshing || (state.isLoading && state.feedbackList.isEmpty())
        )
        if (showDivider) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.6f), thickness = 1.dp)
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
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
                    top = 8.dp,
                    bottom = navBarBottom + 20.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(key = "overview", span = { GridItemSpan(maxLineSpan) }) {
                    FeedbackOverviewStrip(
                        state = state,
                        onAction = onAction
                    )
                }

                item(key = "filter", span = { GridItemSpan(maxLineSpan) }) {
                    FeedbackFilterBar(
                        state = state,
                        onAction = onAction,
                        horizontalPadding = 0.dp,
                        verticalPadding = 2.dp
                    )
                }

                when {
                    state.isLoading && state.feedbackList.isEmpty() -> {
                        item(key = "loading", span = { GridItemSpan(maxLineSpan) }) {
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
                        item(key = "empty", span = { GridItemSpan(maxLineSpan) }) {
                            FeedbackEmptyState(
                                state = state,
                                isClientFilterEmpty = state.feedbackList.isNotEmpty() && filteredList.isEmpty(),
                                onAction = onAction
                            )
                        }
                    }

                    else -> {
                        items(filteredList.size) { index ->
                            val item = filteredList[index]
                            FeedbackSummaryCard(
                                feedback = item,
                                isSelected = state.selectedFeedback?.id == item.id,
                                onClick = { onAction(FeedbackAction.SelectFeedback(item)) },
                                onFilterByWork = { name -> onAction(FeedbackAction.FilterByWorkName(name)) }
                            )
                        }

                        if (state.isLoading && !state.isLoadOver) {
                            item(key = "loading_more", span = { GridItemSpan(maxLineSpan) }) {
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
                            item(key = "loaded_all", span = { GridItemSpan(maxLineSpan) }) {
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

                item(key = "bottom_spacer", span = { GridItemSpan(maxLineSpan) }) {
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}
