package com.lemon.mcdevmanagermp.ui.pages.work.promotion

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lemon.mcdevmanagermp.ui.components.LocalWindowWidthSizeClass
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.PromotionCompactLayout
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.PromotionExpandedLayout
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.PromotionMediumLayout
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.PromotionDialogs
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

@Composable
fun PromotionPage(
    onBack: () -> Unit
) {
    val viewModel = remember { PromotionViewModel() }
    val state by viewModel.state.collectAsState()
    val colors = LocalAppColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    viewModel.effect.collectUiEffect { effect ->
        when (effect) {
            is PromotionEffect.ShowToast -> showToast(effect.message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.dispatch(PromotionAction.LoadData)
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        when (LocalWindowWidthSizeClass.current) {
            WindowWidthSizeClass.Compact -> PromotionCompactLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )

            WindowWidthSizeClass.Medium -> PromotionMediumLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )

            else -> PromotionExpandedLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )
        }

        // 在页面根部统一渲染弹窗，避免切换 Tab 或窗口宽度变更时中断
        PromotionDialogs(state = state, onAction = viewModel::dispatch)
    }
}
