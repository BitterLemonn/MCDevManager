package com.lemon.mcdevmanagermp.ui.pages.work.workdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.components.LoadingDialog
import com.lemon.mcdevmanagermp.ui.components.LocalWindowWidthSizeClass
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.pages.work.FirstReviewQuotaNoticeCard
import com.lemon.mcdevmanagermp.ui.pages.work.SubmissionQuotaExceededDialog
import com.lemon.mcdevmanagermp.ui.pages.work.buildFirstReviewQuotaSummary
import com.lemon.mcdevmanagermp.ui.pages.work.workdetail.layout.WorkDetailCompactLayout
import com.lemon.mcdevmanagermp.ui.pages.work.workdetail.layout.WorkDetailExpandedLayout
import com.lemon.mcdevmanagermp.ui.pages.work.workdetail.layout.WorkDetailMediumLayout
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

@Composable
fun WorkDetailPage(
    itemId: String,
    onBack: () -> Unit,
    onNeedReLogin: () -> Unit = {},
    readOnly: Boolean = false
) {
    val viewModel = remember { WorkDetailViewModel() }
    val state by viewModel.state.collectAsState()
    val colors = LocalAppColors.current

    viewModel.effect.collectUiEffect { effect ->
        when (effect) {
            is WorkDetailEffect.ShowToast -> showToast(effect.message)
            WorkDetailEffect.NeedReLogin -> onNeedReLogin()
            WorkDetailEffect.NavigateBack -> onBack()
        }
    }

    LaunchedEffect(itemId, readOnly) {
        if (itemId.isNotEmpty()) {
            viewModel.dispatch(WorkDetailAction.LoadDetail(itemId, readOnly))
        } else {
            // itemId 为空 → 新建模式：进入空表单，仅加载表单选项
            viewModel.dispatch(WorkDetailAction.InitNewWork)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(colors.background)) {
        val widthSizeClass = LocalWindowWidthSizeClass.current
        when (widthSizeClass) {
            WindowWidthSizeClass.Expanded -> WorkDetailExpandedLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack
            )

            WindowWidthSizeClass.Medium -> WorkDetailMediumLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack
            )

            else -> WorkDetailCompactLayout(
                state = state,
                onAction = viewModel::dispatch,
                onBack = onBack
            )
        }

        // 新作品首次提审确认与额度提示弹窗
        if (state.showFirstReviewQuotaConfirm) {
            val summary = buildFirstReviewQuotaSummary(
                priType = state.peResourceType,
                syncPc = state.syncPc,
                peQuotas = state.peSubmissionQuotas,
                pcQuotas = state.pcSubmissionQuotas
            )
            val displayName = state.itemName.trim().ifEmpty { "未命名作品" }
            val actionText = if (state.detail == null) "创建并提审" else "保存并提审"
            AlertDialog(
                onDismissRequest = {
                    viewModel.dispatch(WorkDetailAction.DismissFirstReviewQuotaConfirm)
                },
                title = { Text("确认提交审核") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "即将对新作品《$displayName》执行「$actionText」操作，是否继续？",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        FirstReviewQuotaNoticeCard(
                            priType = state.peResourceType,
                            syncPc = state.syncPc,
                            peQuotas = state.peSubmissionQuotas,
                            pcQuotas = state.pcSubmissionQuotas
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.dispatch(WorkDetailAction.ConfirmSaveAndReview)
                        }
                    ) {
                        Text(if (summary.isAnyExhausted) "继续提审" else "确认提审")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.dispatch(WorkDetailAction.DismissFirstReviewQuotaConfirm)
                        }
                    ) {
                        Text("取消")
                    }
                }
            )
        }

        // 月度首次提审额度超限提示弹窗
        state.quotaExceededMessage?.let { message ->
            SubmissionQuotaExceededDialog(
                message = message,
                onDismiss = { viewModel.dispatch(WorkDetailAction.DismissQuotaExceeded) }
            )
        }

        // 提交审核/保存期间的阻塞式等待弹窗
        if (state.isSubmitting) {
            LoadingDialog(state.submittingMessage)
        }
    }
}
