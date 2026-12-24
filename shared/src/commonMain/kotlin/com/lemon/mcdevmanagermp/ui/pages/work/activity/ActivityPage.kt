package com.lemon.mcdevmanagermp.ui.pages.work.activity

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityReviewItemVO
import com.lemon.mcdevmanagermp.platform.BackHandler
import com.lemon.mcdevmanagermp.ui.components.LocalWindowWidthSizeClass
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.pages.work.activity.detail.ActivityDetailPage
import com.lemon.mcdevmanagermp.ui.pages.work.activity.layout.ActivityCompactLayout
import com.lemon.mcdevmanagermp.ui.pages.work.activity.layout.ActivityExpandedLayout
import com.lemon.mcdevmanagermp.ui.pages.work.activity.layout.ActivityMediumLayout
import com.lemon.mcdevmanagermp.ui.pages.work.activity.participate.ActivityParticipatePage
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

private sealed interface ActivityNavTarget {
    val depth: Int
    data object List : ActivityNavTarget { override val depth = 0 }
    data class Detail(val activity: ActivityReviewItemVO) : ActivityNavTarget { override val depth = 1 }
    data class Participate(val activity: ActivityReviewItemVO) : ActivityNavTarget { override val depth = 2 }
}

@Composable
fun ActivityPage(
    onBack: () -> Unit
) {
    val viewModel = remember { ActivityViewModel() }
    val state by viewModel.state.collectAsState()
    val colors = LocalAppColors.current

    // 内部子页面导航状态
    var selectedActivity by remember { mutableStateOf<ActivityReviewItemVO?>(null) }
    // 参与页面导航状态
    var participateTarget by remember { mutableStateOf<ActivityReviewItemVO?>(null) }

    val onParticipateSuccess: () -> Unit = {
        // 仅刷新活动列表数据，不清除导航状态（参与页面自行刷新模组列表）
        viewModel.dispatch(ActivityAction.RefreshData)
    }

    viewModel.effect.collectUiEffect { effect ->
        when (effect) {
            is ActivityEffect.ShowToast -> showToast(effect.message)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.dispatch(ActivityAction.LoadData)
    }

    BackHandler(enabled = participateTarget != null || selectedActivity != null) {
        when {
            participateTarget != null -> participateTarget = null
            selectedActivity != null -> selectedActivity = null
        }
    }

    val navTarget: ActivityNavTarget = when {
        participateTarget != null -> ActivityNavTarget.Participate(participateTarget!!)
        selectedActivity != null -> ActivityNavTarget.Detail(selectedActivity!!)
        else -> ActivityNavTarget.List
    }

    AnimatedContent(
        targetState = navTarget,
        contentKey = { target ->
            when (target) {
                ActivityNavTarget.List -> "list"
                is ActivityNavTarget.Detail -> "detail_${target.activity.id}"
                is ActivityNavTarget.Participate -> "participate_${target.activity.id}"
            }
        },
        transitionSpec = {
            AppMotion.sharedAxisX(forward = targetState.depth >= initialState.depth)
        },
        label = "activity_nav"
    ) { target ->
        when (target) {
            is ActivityNavTarget.Participate -> {
                ActivityParticipatePage(
                    activity = target.activity,
                    onBack = { participateTarget = null },
                    showTopBar = true,
                    onSuccess = onParticipateSuccess
                )
            }

            is ActivityNavTarget.Detail -> {
                ActivityDetailPage(
                    activity = target.activity,
                    onBack = { selectedActivity = null },
                    onNavigateToParticipate = { participateTarget = it }
                )
            }

            ActivityNavTarget.List -> {
                Box(modifier = Modifier.fillMaxSize().background(colors.surface)) {
                    val widthSizeClass = LocalWindowWidthSizeClass.current

                    when (widthSizeClass) {
                        WindowWidthSizeClass.Expanded -> ActivityExpandedLayout(
                            state = state,
                            onAction = viewModel::dispatch,
                            onBack = onBack,
                            onItemClick = { selectedActivity = it }
                        )

                        WindowWidthSizeClass.Medium -> {
                            ActivityMediumLayout(
                                state = state,
                                onAction = viewModel::dispatch,
                                onBack = onBack,
                                onItemClick = { selectedActivity = it }
                            )
                        }

                        else -> {
                            ActivityCompactLayout(
                                state = state,
                                onAction = viewModel::dispatch,
                                onBack = onBack,
                                onItemClick = { selectedActivity = it }
                            )
                        }
                    }
                }
            }
        }
    }
}
