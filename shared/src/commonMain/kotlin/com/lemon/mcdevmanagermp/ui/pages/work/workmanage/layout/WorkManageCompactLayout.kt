package com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemActionEnum
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageAction
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageScope
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageState
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component.CompactWorkCard
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component.CompactWorkManageHeader
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component.CompactWorkSkeletonList
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component.WorkManageEmptyStateCard

/**
 * Compact (< 600dp) 资源管理布局：
 * 固定紧凑控制头（顶栏 + 搜索/作用域同行切换 + 状态统计快筛 + 分布微条）与高密度三行卡片列表分离，
 * 滚动时筛选与检索常驻可用，最大化首屏可见作品数量。
 */
@Composable
internal fun WorkManageCompactLayout(
    state: WorkManageState,
    onAction: (WorkManageAction) -> Unit,
    onBack: () -> Unit,
    onAddWork: () -> Unit,
    onCardAction: (ResourceData, WorkItemActionEnum) -> Unit,
    onToggleArchive: (ResourceData) -> Unit,
    onOpenAddArchive: () -> Unit,
    statusBarTop: Dp,
    navBarBottom: Dp
) {
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
        }
    }
    val filteredItems = state.filteredItems

    Column(modifier = Modifier.fillMaxSize()) {
        CompactWorkManageHeader(
            state = state,
            isScrolled = isScrolled,
            statusBarTop = statusBarTop,
            onBack = onBack,
            onAddWork = onAddWork,
            onOpenAddArchive = onOpenAddArchive,
            onRefresh = { onAction(WorkManageAction.RefreshData) },
            onSelectScope = { onAction(WorkManageAction.SelectScope(it)) },
            onSelectFilter = { onAction(WorkManageAction.SelectStatusFilter(it)) },
            onQueryChange = { onAction(WorkManageAction.UpdateSearchQuery(it)) },
            onClearFilters = { onAction(WorkManageAction.ClearFilters) }
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 4.dp,
                    bottom = navBarBottom + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                when {
                    state.isLoading && state.items.isEmpty() -> {
                        item(key = "skeleton") {
                            CompactWorkSkeletonList(count = 5)
                        }
                    }

                    filteredItems.isEmpty() -> {
                        item(key = "empty") {
                            WorkManageEmptyStateCard(
                                state = state,
                                onClearFilters = { onAction(WorkManageAction.ClearFilters) },
                                onOpenAddArchive = onOpenAddArchive,
                                onSwitchToArchived = {
                                    onAction(WorkManageAction.SelectScope(WorkManageScope.ARCHIVED))
                                },
                                onAddWork = onAddWork
                            )
                        }
                    }

                    else -> {
                        items(filteredItems, key = { it.itemId }) { item ->
                            CompactWorkCard(
                                item = item,
                                isArchived = state.isArchived(item.itemId),
                                canModifyArchive = state.canModifyArchive,
                                onActionClick = { action -> onCardAction(item, action) },
                                onToggleArchive = { onToggleArchive(item) }
                            )
                        }
                    }
                }

                item(key = "bottom_spacer") { Spacer(Modifier.height(4.dp)) }
            }
        }
    }
}
