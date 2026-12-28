package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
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
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountPlayTabSwitch
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountRulesAndPartitionsCard
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountSingleWorkArea
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component.DiscountTopBar
import com.lemon.mcdevmanagermp.ui.theme.AppMotion

/**
 * 折扣特卖 - 中等布局（600~840dp，平板/大折叠屏）：
 * 全宽贴边 16dp 边距与其余页面保持一致；顶部活动概览与说明须知双列并排，下方各玩法记录卡片自动 2 列排布。
 */
@Composable
internal fun DiscountActivityMediumLayout(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    onBack: () -> Unit,
    navBarBottom: Dp
) {
    val scrollState = rememberScrollState()
    val collapseFraction by remember {
        derivedStateOf { (scrollState.value / 100f).coerceIn(0f, 1f) }
    }
    val activity = state.activity

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(bottom = navBarBottom)
    ) {
        DiscountTopBar(
            title = "折扣特卖",
            collapseFraction = collapseFraction,
            isLoading = state.isLoading,
            onBack = onBack,
            onRefresh = { onAction(DiscountActivityAction.Refresh) }
        )

        if (activity != null && state.playTabs.size > 1) {
            DiscountPlayTabSwitch(
                state = state,
                onSelect = { onAction(DiscountActivityAction.SelectPlayTab(it)) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        when {
            state.isLoading && activity == null -> DiscountLoadingBox(Modifier.weight(1f).fillMaxWidth())
            activity == null -> DiscountEmptyState(
                onRefresh = { onAction(DiscountActivityAction.Refresh) },
                modifier = Modifier.weight(1f).fillMaxWidth()
            )

            else -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    DiscountInfoHeader(
                        activity = activity,
                        modifier = Modifier.weight(1f)
                    )
                    DiscountRulesAndPartitionsCard(
                        activity = activity,
                        initiallyExpanded = false,
                        modifier = Modifier.weight(1f)
                    )
                }

                val tabOrder = state.playTabs
                AnimatedContent(
                    targetState = state.selectedPlayTab,
                    transitionSpec = {
                        val forward = tabOrder.indexOf(targetState) >= tabOrder.indexOf(initialState)
                        AppMotion.sharedAxisX(forward = forward)
                    },
                    label = "discount_medium_play_tab"
                ) { tab ->
                    when (tab) {
                        DiscountPlayTab.BUNDLE -> DiscountBundleWorkArea(state = state, onAction = onAction)
                        DiscountPlayTab.FLASHSALE -> DiscountFlashSaleWorkArea(state = state, onAction = onAction)
                        DiscountPlayTab.SINGLE -> DiscountSingleWorkArea(state = state, onAction = onAction)
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
