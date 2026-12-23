package com.lemon.mcdevmanagermp.ui.pages.community.comment

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.platform.BackHandler
import com.lemon.mcdevmanagermp.platform.copyTextToClipboard
import com.lemon.mcdevmanagermp.ui.components.AppDatePickerDialog
import com.lemon.mcdevmanagermp.ui.components.LocalSnackbarHostState
import com.lemon.mcdevmanagermp.ui.components.LocalToastScope
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.pages.community.comment.layout.CommentCompactLayout
import com.lemon.mcdevmanagermp.ui.pages.community.comment.layout.CommentExpandedLayout
import com.lemon.mcdevmanagermp.ui.pages.community.comment.layout.CommentMediumLayout
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

private enum class CommentDatePickerTarget { START, END }

@Composable
fun CommentPage(onBack: () -> Unit) {
    val viewModel = remember { CommentViewModel() }
    val state by viewModel.state.collectAsState()
    val colors = LocalAppColors.current
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    var activeDatePicker by remember { mutableStateOf<CommentDatePickerTarget?>(null) }

    DisposableEffect(viewModel) {
        onDispose { viewModel.viewModelScope.cancel() }
    }

    viewModel.effect.collectUiEffect { effect ->
        when (effect) {
            is CommentEffect.ShowToast -> showToast(effect.message)
            CommentEffect.ReplySuccess -> Unit
        }
    }

    val snackbarHostState = LocalSnackbarHostState.current
    val toastScope = LocalToastScope.current
    val handleCopyText: (String, String) -> Unit = { label, value ->
        if (value.isNotBlank()) {
            copyTextToClipboard(value)
            toastScope.launch {
                snackbarHostState.showSnackbar("已复制$label")
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val layoutMode = CommunityLayoutMetrics.resolveMode(maxWidth.value)

        // 仅在单栏/双列全屏详情态下拦截系统返回以退回列表
        BackHandler(enabled = layoutMode != CommunityLayoutMode.EXPANDED && state.selectedCommentId != null) {
            viewModel.dispatch(CommentAction.SelectComment(null))
        }

        when (layoutMode) {
            CommunityLayoutMode.EXPANDED -> CommentExpandedLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onPickStartDate = { activeDatePicker = CommentDatePickerTarget.START },
                onPickEndDate = { activeDatePicker = CommentDatePickerTarget.END },
                onCopyText = handleCopyText,
                navBarBottom = navBarBottom
            )

            CommunityLayoutMode.MEDIUM -> CommentMediumLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onPickStartDate = { activeDatePicker = CommentDatePickerTarget.START },
                onPickEndDate = { activeDatePicker = CommentDatePickerTarget.END },
                onCopyText = handleCopyText,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )

            CommunityLayoutMode.COMPACT -> CommentCompactLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack,
                onPickStartDate = { activeDatePicker = CommentDatePickerTarget.START },
                onPickEndDate = { activeDatePicker = CommentDatePickerTarget.END },
                onCopyText = handleCopyText,
                statusBarTop = statusBarTop,
                navBarBottom = navBarBottom
            )
        }

        // 自定义起止日期选择弹窗
        val today = remember {
            Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Shanghai")).date
        }
        activeDatePicker?.let { target ->
            AppDatePickerDialog(
                initialDate = when (target) {
                    CommentDatePickerTarget.START -> state.startDate ?: today
                    CommentDatePickerTarget.END -> state.endDate ?: today
                },
                maxDate = today,
                onConfirm = { picked ->
                    when (target) {
                        CommentDatePickerTarget.START -> viewModel.dispatch(
                            CommentAction.SetCustomDateRange(
                                startDate = picked,
                                endDate = state.endDate ?: today
                            )
                        )

                        CommentDatePickerTarget.END -> viewModel.dispatch(
                            CommentAction.SetCustomDateRange(
                                startDate = state.startDate ?: picked,
                                endDate = picked
                            )
                        )
                    }
                    activeDatePicker = null
                },
                onDismiss = { activeDatePicker = null }
            )
        }
    }
}
