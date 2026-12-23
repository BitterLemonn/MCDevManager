package com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.components.formatGrouped
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackAction
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackDetailPanel
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackFilterBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackListContent
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackTopBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackEmptyDetailWorkspace
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackMasterBanner
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackQuickTypeRow
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackReplyStateSwitch
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * Expanded（容器宽度 >= 840dp）玩家反馈宽屏效率工作台：
 * - 左栏常驻队列总览横幅、回复状态分段切换与高频类型快捷条，点击卡片直接在右栏预览；
 * - 右栏平铺上一条/下一条队列导航、按组件筛选、UID/模组 ID/反馈 ID 复制及 Ctrl/Cmd+Enter 发送；
 * - 未选中时展示当前批次队列概览。
 */
@Composable
internal fun ExpandedFeedbackLayout(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    onBack: () -> Unit,
    onCopyText: (label: String, value: String) -> Unit,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val filteredList = state.filteredFeedbackList

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .padding(bottom = navBarBottom)
    ) {
        FeedbackTopBar(
            onBack = onBack,
            onRefresh = { onAction(FeedbackAction.Refresh) },
            isRefreshing = state.isRefreshing || (state.isLoading && state.feedbackList.isEmpty()),
            trailingHint = if (state.hasActiveFilters) "匹配 ${state.displayedMatchedCount.formatGrouped()} 条" else null,
            extraActions = if (state.hasActiveFilters) {
                {
                    TextButton(onClick = { onAction(FeedbackAction.ClearFilters) }) {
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
            val maxFilterHeight = CommunityLayoutMetrics.expandedFilterMaxHeightDp(
                containerHeightDp = maxHeight.value,
                heroHidden = hideHeroForFilter,
                headerWithHeroDp = 264f,
                headerWithoutHeroDp = 176f,
                minListReserveDp = 156f
            ).dp

            Row(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(max = CommunityLayoutMetrics.EXPANDED_MAX_WIDTH_DP.dp)
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(paneGap)
            ) {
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
                        FeedbackMasterBanner(state = state)
                    }

                    FeedbackReplyStateSwitch(
                        selected = state.filterReplied,
                        onSelect = { next ->
                            when {
                                next == null && state.filterReplied != null ->
                                    onAction(FeedbackAction.UpdateFilterReplied(state.filterReplied))
                                next != null && state.filterReplied != next ->
                                    onAction(FeedbackAction.UpdateFilterReplied(next))
                            }
                        }
                    )

                    FeedbackQuickTypeRow(
                        selectedType = state.filterType,
                        onToggleType = { onAction(FeedbackAction.UpdateFilterType(it)) }
                    )

                    FeedbackFilterBar(
                        state = state,
                        onAction = onAction,
                        horizontalPadding = 0.dp,
                        verticalPadding = 0.dp,
                        maxExpandedHeight = maxFilterHeight
                    )

                    FeedbackListContent(
                        state = state,
                        onAction = onAction,
                        modifier = Modifier.weight(1f),
                        horizontalPadding = 0.dp,
                        topPadding = 2.dp,
                        bottomPadding = 12.dp,
                        onFilterByWork = { name -> onAction(FeedbackAction.FilterByWorkName(name)) }
                    )
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    color = colors.outlineVariant.copy(alpha = 0.6f),
                    thickness = 1.dp
                )

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    val selectedId = state.selectedFeedback?.id
                    AnimatedContent(
                        targetState = selectedId,
                        transitionSpec = {
                            if (targetState == null) {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                            } else if (initialState == null) {
                                (slideInHorizontally(tween(250)) { it / 3 } + fadeIn(tween(250))) togetherWith
                                    (slideOutHorizontally(tween(250)) { -it / 3 } + fadeOut(tween(250)))
                            } else {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                            }
                        },
                        label = "feedback_detail_transition"
                    ) { id ->
                        val feedback = state.feedbackList.find { it.id == id }
                        if (feedback != null) {
                            val currentIndex = filteredList.indexOfFirst { it.id == feedback.id }
                            val positionText = if (currentIndex >= 0) {
                                "${currentIndex + 1} / ${filteredList.size}"
                            } else null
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
                                navBarBottom = 0.dp,
                                layoutMode = CommunityLayoutMode.EXPANDED,
                                showTopBackBar = false,
                                queuePositionText = positionText,
                                onSelectPrev = onPrev,
                                onSelectNext = onNext,
                                onFilterByWork = { name -> onAction(FeedbackAction.FilterByWorkName(name)) },
                                onCopyText = onCopyText
                            )
                        } else {
                            FeedbackEmptyDetailWorkspace(
                                state = state,
                                onClearFilters = { onAction(FeedbackAction.ClearFilters) }
                            )
                        }
                    }
                }
            }
        }
    }
}
