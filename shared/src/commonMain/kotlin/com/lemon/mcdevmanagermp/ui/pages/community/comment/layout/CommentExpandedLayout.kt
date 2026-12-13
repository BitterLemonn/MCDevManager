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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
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
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentReplyStateSwitch
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentSkeletonCard
import com.lemon.mcdevmanagermp.ui.pages.community.comment.components.CommentTopBar
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * Expanded (>= 840dp) 宽屏动态 Master-Detail 评论工作台：
 * - 左栏宽度按容器宽度动态伸缩（380dp ~ 460dp），依次承接紧凑概览卡、回复状态分段切换、
 *   搜索与折叠高级筛选以及可无限滚动的评论列表；
 * - 右栏承接选中评论的完整详情、组件冲突诊断与快捷回复编辑器，未选中时展示队列概览与一键处理入口。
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
            onRefresh = { onAction(CommentAction.Refresh) }
        )

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            val masterWidth = (maxWidth * 0.37f).coerceIn(380.dp, 460.dp)
            val hideHeroForFilter = state.isFilterExpanded && maxHeight < 680.dp
            val headerReserve = if (hideHeroForFilter) 128.dp else 216.dp
            val maxFilterPanelHeight = (maxHeight - headerReserve - 16.dp).coerceAtLeast(120.dp)

            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 左侧 Master 列表栏
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(masterWidth),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                        onClick = { onAction(CommentAction.SelectComment(comment.id)) }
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
                                navBarBottom = 0.dp
                            )
                        } else {
                            CommentEmptyDetailWorkspace(state = state)
                        }
                    }
                }
            }
        }
    }
}
