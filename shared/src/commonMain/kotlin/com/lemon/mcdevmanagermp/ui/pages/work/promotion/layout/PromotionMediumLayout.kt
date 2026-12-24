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
import androidx.compose.foundation.layout.widthIn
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

private val MEDIUM_MAX_CONTENT_WIDTH = 780.dp

/**
 * PE 轮播图申请 - 中等布局（600~840dp）：
 * 居中限宽 780dp，可申请周与我的申请均采用双列排布，宣传图区域横向展开展示规范，
 * 申请/历史 Tab 各自独立滚动。
 */
@Composable
internal fun PromotionMediumLayout(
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            PromotionScopeSwitch(
                selectedTab = state.selectedTab,
                applyCount = applyCount,
                onSelect = { onAction(PromotionAction.SelectTab(it)) },
                modifier = Modifier.widthIn(max = 420.dp)
            )
        }

        AnimatedContent(
            targetState = state.selectedTab,
            transitionSpec = {
                AppMotion.sharedAxisX(forward = targetState == PromotionTab.HISTORY)
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.TopCenter,
            label = "promo_medium_tab",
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
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = MEDIUM_MAX_CONTENT_WIDTH),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            PromotionDatesSection(
                                state = state,
                                onAction = onAction,
                                columns = 2
                            )
                            PromotionApplyFormSections(
                                state = state,
                                onAction = onAction,
                                minEditorHeight = 200.dp,
                                maxEditorHeight = 360.dp
                            )
                            Spacer(Modifier.height(12.dp))
                        }
                    }
                }

                PromotionTab.HISTORY -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(historyScrollState)
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = 6.dp,
                            bottom = navBarBottom + 20.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    PromotionApplicationsSection(
                        state = state,
                        onAction = onAction,
                        columns = 2,
                        wrapInCard = false,
                        modifier = Modifier.widthIn(max = MEDIUM_MAX_CONTENT_WIDTH)
                    )
                }
            }
        }

        if (showSubmitBar) {
            PromotionSubmitBar(
                state = state,
                onSubmit = { onAction(PromotionAction.Submit) },
                bottomInset = navBarBottom,
                maxContentWidth = MEDIUM_MAX_CONTENT_WIDTH
            )
        }
    }
}
