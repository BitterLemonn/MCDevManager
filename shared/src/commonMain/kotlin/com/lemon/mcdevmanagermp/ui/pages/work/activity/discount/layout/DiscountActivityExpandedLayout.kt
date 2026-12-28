package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityAction
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountPlayTab
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountBundleWorkArea
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountEmptyState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountFlashSaleWorkArea
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountInfoHeader
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountLoadingBox
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountPlayOverviewCard
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountRulesAndPartitionsCard
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountSingleWorkArea
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountTopBar
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * 折扣特卖 - 展开布局（>= 840dp，桌面/平板横屏）：
 * 全宽贴边双栏独立滚动工作台（对齐资源管理与收益管理页宽屏结构）：
 * - 左栏（340dp，贴左侧 20dp 边距）：活动主视觉摘要卡 + 参与板块切换导航 + 活动说明与报名须知
 * - 纵向分割线
 * - 右栏（填满剩余宽度）：当前选中玩法的 KPI 仪表与自适应多列工作区
 */
@Composable
internal fun DiscountActivityExpandedLayout(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    onBack: () -> Unit,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val leftScrollState = rememberScrollState()
    val rightScrollState = rememberScrollState()
    val activity = state.activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = navBarBottom)
    ) {
        DiscountTopBar(
            title = "折扣特卖",
            collapseFraction = 0f,
            isLoading = state.isLoading,
            onBack = onBack,
            onRefresh = { onAction(DiscountActivityAction.Refresh) }
        )

        when {
            state.isLoading && activity == null -> DiscountLoadingBox(Modifier.weight(1f).fillMaxWidth())
            activity == null -> DiscountEmptyState(
                onRefresh = { onAction(DiscountActivityAction.Refresh) },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )

            else -> Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 左侧贴边概览与导航栏（340dp，独立滚动）
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(340.dp)
                        .verticalScroll(leftScrollState),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DiscountInfoHeader(activity = activity)
                    DiscountPlayOverviewCard(
                        state = state,
                        onSelectTab = { onAction(DiscountActivityAction.SelectPlayTab(it)) }
                    )
                    DiscountRulesAndPartitionsCard(
                        activity = activity,
                        initiallyExpanded = true
                    )
                    Spacer(Modifier.height(8.dp))
                }

                VerticalDivider(
                    modifier = Modifier.fillMaxHeight().padding(vertical = 4.dp),
                    color = colors.outlineVariant.copy(alpha = 0.6f),
                    thickness = 1.dp
                )

                // 右侧弹性主工作区（填满剩余宽度，独立滚动）
                val tabOrder = state.playTabs
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rightScrollState),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AnimatedContent(
                        targetState = state.selectedPlayTab,
                        transitionSpec = {
                            val forward = tabOrder.indexOf(targetState) >= tabOrder.indexOf(initialState)
                            AppMotion.sharedAxisX(forward = forward)
                        },
                        label = "discount_expanded_play_tab"
                    ) { tab ->
                        when (tab) {
                            DiscountPlayTab.BUNDLE -> DiscountBundleWorkArea(state = state, onAction = onAction)
                            DiscountPlayTab.FLASHSALE -> DiscountFlashSaleWorkArea(state = state, onAction = onAction)
                            DiscountPlayTab.SINGLE -> DiscountSingleWorkArea(state = state, onAction = onAction)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}
