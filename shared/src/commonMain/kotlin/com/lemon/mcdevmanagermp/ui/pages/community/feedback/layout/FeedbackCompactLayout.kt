package com.lemon.mcdevmanagermp.ui.pages.community.feedback.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackAction
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackDetailPanel
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackListContent
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackTopBar
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.components.FeedbackCompactHeader
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * Compact（容器宽度 < 640dp）玩家反馈手机优先布局：
 * 顶部常驻紧凑搜索与快捷回复状态条，列表使用高密度精简卡片最大化首屏可见条数；
 * 点击进入单手详情页，支持顶栏一键按当前组件筛选与点击复制 UID。
 */
@Composable
internal fun CompactFeedbackLayout(
    state: FeedbackState,
    onAction: (FeedbackAction) -> Unit,
    onBack: () -> Unit,
    onCopyText: (label: String, value: String) -> Unit,
    navBarBottom: Dp
) {
    // 使用 contentKey 固定同一条反馈的过渡键，避免回复更新字段时重复触发切页动画
    AnimatedContent(
        targetState = state.selectedFeedback,
        contentKey = { it?.id },
        transitionSpec = {
            if (targetState != null) {
                (slideInHorizontally(tween(300)) { it } + fadeIn(tween(300)))
                    .togetherWith(slideOutHorizontally(tween(300)) { -it } + fadeOut(tween(300)))
            } else {
                (slideInHorizontally(tween(300)) { -it } + fadeIn(tween(300)))
                    .togetherWith(slideOutHorizontally(tween(300)) { it } + fadeOut(tween(300)))
            }
        },
        label = "feedback_compact"
    ) { feedback ->
        if (feedback != null) {
            FeedbackDetailPanel(
                feedback = feedback,
                replyText = state.replyText,
                isReplying = state.isReplying,
                onReplyTextChange = { onAction(FeedbackAction.UpdateReplyText(it)) },
                onSubmitReply = { onAction(FeedbackAction.SubmitReply(feedback.id)) },
                onBack = { onAction(FeedbackAction.SelectFeedback(null)) },
                navBarBottom = navBarBottom,
                layoutMode = CommunityLayoutMode.COMPACT,
                showTopBackBar = true,
                onFilterByWork = { name ->
                    onAction(FeedbackAction.SelectFeedback(null))
                    onAction(FeedbackAction.FilterByWorkName(name))
                },
                onCopyText = onCopyText
            )
        } else {
            val colors = LocalAppColors.current
            val listState = rememberLazyListState()
            val showDivider by remember {
                derivedStateOf {
                    listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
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

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val horizontalPadding = CommunityLayoutMetrics.compactHorizontalPaddingDp(maxWidth.value).dp

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = CommunityLayoutMetrics.COMPACT_MAX_WIDTH_DP.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FeedbackCompactHeader(
                            state = state,
                            onAction = onAction,
                            horizontalPadding = horizontalPadding
                        )

                        if (showDivider) {
                            HorizontalDivider(
                                color = colors.outlineVariant.copy(alpha = 0.55f),
                                thickness = 1.dp
                            )
                        }

                        FeedbackListContent(
                            state = state,
                            onAction = onAction,
                            modifier = Modifier.weight(1f),
                            horizontalPadding = horizontalPadding,
                            topPadding = 4.dp,
                            bottomPadding = navBarBottom + 16.dp,
                            listState = listState,
                            compactCards = true
                        )
                    }
                }
            }
        }
    }
}
