package com.lemon.mcdevmanagermp.ui.pages.work.workmanage.layout.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemActionEnum
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.data.vo.netease.work.SubmissionQuotaItemVO
import com.lemon.mcdevmanagermp.ui.pages.work.FirstReviewQuotaNoticeCard
import com.lemon.mcdevmanagermp.ui.pages.work.findQuotaForPePriType
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * 确认上架操作弹窗。确认后由 ViewModel 的 PerformAction 执行真实联网。
 * 新作品首次提审时内嵌展示当月首次提审额度与扣减说明。
 */
@Composable
internal fun ConfirmActionDialog(
    item: ResourceData,
    action: WorkItemActionEnum,
    submissionQuotas: List<SubmissionQuotaItemVO> = emptyList(),
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    val isDestructive = action == WorkItemActionEnum.DELETE
    val isFirstReview = action == WorkItemActionEnum.SUBMIT_REVIEW && item.isFirstTimeReviewCandidate()
    val matchedQuota = if (isFirstReview) submissionQuotas.findQuotaForPePriType(item.priType) else null
    val confirmLabel = if (isFirstReview && matchedQuota?.isExhausted == true) "继续提审" else "确认"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("确认${action.label}") },
        text = {
            val name = item.itemName.ifEmpty { "未命名" }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = if (action == WorkItemActionEnum.DELETE) {
                        "删除后不可撤销，确认删除作品《$name》？"
                    } else {
                        "即将对作品《$name》执行「${action.label}」操作，是否继续？"
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (isFirstReview) {
                    FirstReviewQuotaNoticeCard(
                        priType = item.priType,
                        syncPc = item.syncPcFlag,
                        peQuotas = submissionQuotas
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = if (isDestructive) {
                    ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError,
                    )
                } else {
                    ButtonDefaults.buttonColors()
                }
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}
