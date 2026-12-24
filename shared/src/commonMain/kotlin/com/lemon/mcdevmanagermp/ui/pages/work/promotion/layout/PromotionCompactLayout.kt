package com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionAction
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionTab
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionApplicationsSection
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionApplyFormSections
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionDatesSection
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionEmptyState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionLoadingBox
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionScopeSwitch
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionSubmitBar
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionTopBar

/**
 * PE 轮播图申请 - 紧凑布局（< 600dp）：
 * 顶栏与圆角分段切换固定顶部，申请/历史各自维护独立滚动状态，
 * 申请页底部固定提交操作栏并适配导航栏安全区。
 */
@Composable
internal fun PromotionCompactLayout(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    onBack: () -> Unit,
    statusBarTop: Dp,
    navBarBottom: Dp
) {
    val applyScrollState = rememberScrollState()
    val historyScrollState = rememberScrollState()
    val isScrolled by remember(state.selectedTab) {
        derivedStateOf {
            val active = if (state.selectedTab == PromotionTab.APPLY) applyScrollState else historyScrollState
            active.value > 4
        }
    }
    val applyCount = maxOf(state.userApplyCount, state.userApplies.size)
    val showSubmitBar = state.selectedTab == PromotionTab.APPLY &&
        !(state.isLoading && state.permit.isEmpty()) &&
        !(state.permit.isEmpty() && state.reason.isEmpty())

    Column(modifier = Modifier.fillMaxSize()) {
        PromotionTopBar(
            isScrolled = isScrolled,
            isLoading = state.isLoading,
            isModifying = state.editingApplicationId != null,
            statusBarTop = statusBarTop,
            onBack = onBack,
            onRefresh = { onAction(PromotionAction.Refresh) }
        )

        PromotionScopeSwitch(
            selectedTab = state.selectedTab,
            applyCount = applyCount,
            onSelect = { onAction(PromotionAction.SelectTab(it)) },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
        )

        AnimatedContent(
            targetState = state.selectedTab,
            transitionSpec = {
                AppMotion.sharedAxisX(forward = targetState == PromotionTab.HISTORY)
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            label = "promo_compact_tab",
        ) { targetTab ->
            when (targetTab) {
                PromotionTab.APPLY -> when {
                    state.isLoading && state.permit.isEmpty() ->
                        PromotionLoadingBox(Modifier.fillMaxSize())

                    state.permit.isEmpty() && state.reason.isEmpty() ->
                        PromotionEmptyState(
                            onRefresh = { onAction(PromotionAction.Refresh) },
                            modifier = Modifier.fillMaxSize()
                        )

                    else -> Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(applyScrollState)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PromotionDatesSection(
                            state = state,
                            onAction = onAction,
                            columns = 1
                        )
                        PromotionApplyFormSections(
                            state = state,
                            onAction = onAction,
                            minEditorHeight = 168.dp,
                            maxEditorHeight = 300.dp
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                }

                PromotionTab.HISTORY -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(historyScrollState)
                        .padding(
                            start = 12.dp,
                            end = 12.dp,
                            top = 6.dp,
                            bottom = navBarBottom + 18.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PromotionApplicationsSection(
                        state = state,
                        onAction = onAction,
                        columns = 1,
                        wrapInCard = false
                    )
                }
            }
        }

        if (showSubmitBar) {
            PromotionSubmitBar(
                state = state,
                onSubmit = { onAction(PromotionAction.Submit) },
                bottomInset = navBarBottom
            )
        }
    }
}
