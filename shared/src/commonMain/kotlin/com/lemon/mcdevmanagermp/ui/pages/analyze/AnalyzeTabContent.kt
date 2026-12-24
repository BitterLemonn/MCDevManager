package com.lemon.mcdevmanagermp.ui.pages.analyze

import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.lemon.mcdevmanagermp.platform.BackHandler
import com.lemon.mcdevmanagermp.ui.navigation.Route
import com.lemon.mcdevmanagermp.ui.pages.analyze.dayDetail.DayDetailPage
import com.lemon.mcdevmanagermp.ui.pages.analyze.modAnalysis.ModAnalysisPage
import com.lemon.mcdevmanagermp.ui.pages.analyze.monthDetail.MonthDetailPage
import com.lemon.mcdevmanagermp.ui.pages.analyze.realtimeProfit.RealtimeProfitPage
import com.lemon.mcdevmanagermp.ui.theme.AppMotion

/**
 * 数据分析 Tab 内容包装
 * 管理 Tab 内部的子页面导航：列表 ↔ 子页面
 */
@Composable
fun AnalyzeTabContent(
    onNavigateToSubPage: (Route) -> Unit
) {
    var currentSubPage: AnalyzeSubPage? by remember { mutableStateOf(null) }

    BackHandler(enabled = currentSubPage != null) {
        currentSubPage = null
    }

    AnimatedContent(
        targetState = currentSubPage,
        transitionSpec = {
            AppMotion.sharedAxisX(forward = targetState != null && initialState == null)
        },
        label = "analyze_subpage"
    ) { subPage ->
        when (subPage) {
            null -> AnalyzeContent(
                onNavigateToSubPage = { currentSubPage = it }
            )

            is AnalyzeSubPage.DayDetail -> DayDetailPage(
                onBack = { currentSubPage = null }
            )

            is AnalyzeSubPage.MonthDetail -> MonthDetailPage(
                onBack = { currentSubPage = null }
            )

            is AnalyzeSubPage.RealtimeProfit -> RealtimeProfitPage(
                onBack = { currentSubPage = null }
            )

            is AnalyzeSubPage.ModAnalysis -> ModAnalysisPage(
                initialIid = subPage.iid,
                initialPlatform = subPage.platform,
                onBack = { currentSubPage = null }
            )
        }
    }
}
