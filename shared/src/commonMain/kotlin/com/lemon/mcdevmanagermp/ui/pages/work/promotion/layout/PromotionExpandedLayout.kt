package com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionAction
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionApplicationsSection
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionApplyFormSections
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionDatesSection
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionEmptyState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionLoadingBox
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionSubmitBar
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionTopBar
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * PE 轮播图申请 - 展开布局（>= 840dp）：
 * 居中限宽 1320dp 的双栏独立滚动工作台；左栏自适应宽度展示可申请周与我的申请，
 * 右栏独立滚动表单并固定底部提交栏。即使暂无可申请周，左栏仍保留历史申请记录。
 */
@Composable
internal fun PromotionExpandedLayout(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    onBack: () -> Unit,
    statusBarTop: Dp,
    navBarBottom: Dp
) {
    val colors = LocalAppColors.current
    val leftScrollState = rememberScrollState()
    val rightScrollState = rememberScrollState()
    val isScrolled by remember {
        derivedStateOf { leftScrollState.value > 4 || rightScrollState.value > 4 }
    }
    val hasNoDates = state.permit.isEmpty() && state.reason.isEmpty()

    Column(modifier = Modifier.fillMaxSize()) {
        PromotionTopBar(
            isScrolled = isScrolled,
            isLoading = state.isLoading,
            isModifying = state.editingApplicationId != null,
            statusBarTop = statusBarTop,
            onBack = onBack,
            onRefresh = { onAction(PromotionAction.Refresh) }
        )

        if (state.isLoading && state.permit.isEmpty()) {
            PromotionLoadingBox(Modifier.weight(1f).fillMaxWidth())
        } else {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                // 在 840~1080dp 下收窄侧栏以保障右侧编辑区宽裕；超宽屏限宽居中避免过度拉伸
                val sidebarWidth = if (maxWidth >= 1080.dp) 396.dp else 340.dp
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 1320.dp)
                        .fillMaxWidth()
                        .padding(start = 24.dp, end = 24.dp, top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // 左栏：可申请周 + 我的申请（独立滚动）
                    Column(
                        modifier = Modifier
                            .width(sidebarWidth)
                            .fillMaxHeight()
                            .verticalScroll(leftScrollState),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PromotionDatesSection(
                            state = state,
                            onAction = onAction,
                            columns = 1
                        )
                        PromotionApplicationsSection(
                            state = state,
                            onAction = onAction,
                            columns = 1,
                            wrapInCard = true
                        )
                        Spacer(Modifier.height(navBarBottom + 16.dp))
                    }

                    // 右栏：独立滚动表单 + 底部提交操作栏
                    if (hasNoDates) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .padding(bottom = navBarBottom + 20.dp),
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceContainerHigh
                        ) {
                            PromotionEmptyState(
                                onRefresh = { onAction(PromotionAction.Refresh) },
                                subtitle = "当前暂未开放新的申请周，你仍可在左侧查看已有申请记录",
                                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .verticalScroll(rightScrollState),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PromotionApplyFormSections(
                                    state = state,
                                    onAction = onAction,
                                    minEditorHeight = 240.dp,
                                    maxEditorHeight = 440.dp
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            PromotionSubmitBar(
                                state = state,
                                onSubmit = { onAction(PromotionAction.Submit) },
                                bottomInset = navBarBottom,
                                horizontalPadding = 0.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
