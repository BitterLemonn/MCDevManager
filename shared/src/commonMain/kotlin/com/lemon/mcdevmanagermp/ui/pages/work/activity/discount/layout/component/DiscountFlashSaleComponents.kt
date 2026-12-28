package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleItemVO
import com.lemon.mcdevmanagermp.ui.components.AppDatePickerDialog
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityAction
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.FLASHSALE_FIXED_PRICE
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.FLASHSALE_NUM_MAX
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.FLASHSALE_NUM_MIN
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.FLASHSALE_NUM_STEP
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.epochSecToLocalDate
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.findDuplicateFlashSale
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.flashSaleDuplicateTip
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatFlashSaleUnavailableReason
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatYmdCompact
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.localDateToYmdCompact
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.parseYmdCompact
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

private val FLASHSALE_PRESET_NUMS = listOf(1000, 2000, 5000, 10000)

// ==================== 特惠节秒杀主工作区 ====================

/**
 * 特惠节秒杀板块：
 * - 总览 KPI 仪表条（审核中 / 已通过 / 剩余名额）+ 秒杀报名主按钮
 * - 秒杀征集规则可折叠卡
 * - 三态分组（待参加活动 / 审核中 / 已参与），已参与额外展示官方排期最终日期
 */
@Composable
internal fun DiscountFlashSaleWorkArea(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = state.activity ?: return
    val config = activity.flashsaleConfig ?: return
    val summary = activity.flashsaleSummary ?: return
    val colors = LocalAppColors.current

    var pendingWithdraw by remember { mutableStateOf<DiscountFlashSaleItemVO?>(null) }
    val unavailableReason = remember(summary, config) {
        formatFlashSaleUnavailableReason(summary, config)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        DiscountSectionCard(spacing = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "特惠节秒杀",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                DiscountStatusPill(
                    text = "统一 $FLASHSALE_FIXED_PRICE 钻石",
                    tone = StatusTone.PRIMARY
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wide = maxWidth >= 500.dp
                if (wide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DiscountMetricTile(
                            label = "审核中",
                            value = "${summary.reviewingCount}",
                            tone = if (summary.reviewingCount > 0) StatusTone.WARNING else StatusTone.NEUTRAL,
                            modifier = Modifier.weight(1f)
                        )
                        DiscountMetricTile(
                            label = "已通过",
                            value = "${summary.approvedCount}",
                            tone = if (summary.approvedCount > 0) StatusTone.SUCCESS else StatusTone.NEUTRAL,
                            modifier = Modifier.weight(1f)
                        )
                        DiscountMetricTile(
                            label = "剩余名额",
                            value = "${summary.remainingQuota}",
                            tone = if (summary.remainingQuota > 0) StatusTone.PRIMARY else StatusTone.ERROR,
                            modifier = Modifier.weight(1f)
                        )
                        Button(
                            onClick = { onAction(DiscountActivityAction.OpenCreateFlashSale) },
                            enabled = summary.canApply && !state.isFlashSaleActionPending,
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Filled.FlashOn, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("秒杀报名", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DiscountMetricTile(
                                label = "审核中",
                                value = "${summary.reviewingCount}",
                                tone = if (summary.reviewingCount > 0) StatusTone.WARNING else StatusTone.NEUTRAL,
                                modifier = Modifier.weight(1f)
                            )
                            DiscountMetricTile(
                                label = "已通过",
                                value = "${summary.approvedCount}",
                                tone = if (summary.approvedCount > 0) StatusTone.SUCCESS else StatusTone.NEUTRAL,
                                modifier = Modifier.weight(1f)
                            )
                            DiscountMetricTile(
                                label = "剩余名额",
                                value = "${summary.remainingQuota}",
                                tone = if (summary.remainingQuota > 0) StatusTone.PRIMARY else StatusTone.ERROR,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Button(
                            onClick = { onAction(DiscountActivityAction.OpenCreateFlashSale) },
                            enabled = summary.canApply && !state.isFlashSaleActionPending,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(Icons.Filled.FlashOn, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("秒杀报名", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (!summary.canApply && unavailableReason.isNotBlank()) {
                Text(
                    text = unavailableReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // 秒杀征集规则（可折叠）
        DiscountCollapsibleRuleCard(
            title = "秒杀征集规则",
            subtitle = "统一 $FLASHSALE_FIXED_PRICE 钻石限量发售 · 每人最多报名 ${config.developerQuota.takeIf { it > 0 } ?: 5} 款",
            html = config.instruction
        )

        // 分组 1：待参加活动（已撤回 / 已拒绝）
        FlashSaleGroupSection(
            title = "待参加活动",
            subtitle = "已撤回记录可编辑重提；已拒绝记录不可重报",
            count = state.availableFlashSales.size,
            badgeTone = StatusTone.NEUTRAL,
            emptyHint = "暂无待重提或已拒绝的秒杀报名记录"
        ) {
            AdaptiveCardGrid(items = state.availableFlashSales) { record ->
                FlashSaleRecordCard(
                    record = record,
                    showFinalDate = false,
                    actions = {
                        if (record.status == "withdrawn") {
                            FilledTonalButton(
                                onClick = { onAction(DiscountActivityAction.OpenEditFlashSale(record)) },
                                enabled = !state.isFlashSaleActionPending,
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Filled.Edit, null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("编辑重提", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                )
            }
        }

        // 分组 2：审核中
        FlashSaleGroupSection(
            title = "审核中",
            subtitle = "审核期间可撤回后重新编辑提交",
            count = state.reviewingFlashSales.size,
            badgeTone = StatusTone.WARNING,
            emptyHint = "暂无审核中的秒杀报名"
        ) {
            AdaptiveCardGrid(items = state.reviewingFlashSales) { record ->
                FlashSaleRecordCard(
                    record = record,
                    showFinalDate = false,
                    actions = {
                        OutlinedButton(
                            onClick = { pendingWithdraw = record },
                            enabled = !state.isFlashSaleActionPending,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, colors.error.copy(alpha = 0.45f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Text("撤回", style = MaterialTheme.typography.labelMedium, color = colors.error)
                        }
                    }
                )
            }
        }

        // 分组 3：已参与
        FlashSaleGroupSection(
            title = "已参与",
            subtitle = "已入选并锁定排期，请核对最终秒杀日期",
            count = state.approvedFlashSales.size,
            badgeTone = StatusTone.SUCCESS,
            emptyHint = "暂无已入选的秒杀模组"
        ) {
            AdaptiveCardGrid(items = state.approvedFlashSales) { record ->
                FlashSaleRecordCard(
                    record = record,
                    showFinalDate = true,
                    actions = {}
                )
            }
        }
    }

    pendingWithdraw?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingWithdraw = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("撤回秒杀报名") },
            text = {
                Text(
                    text = "撤回后该报名可重新编辑提交，确认撤回《${target.itemName}》的秒杀申请？",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(DiscountActivityAction.WithdrawFlashSale(target.flashsaleId))
                        pendingWithdraw = null
                    }
                ) { Text("确定撤回") }
            },
            dismissButton = {
                TextButton(onClick = { pendingWithdraw = null }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun FlashSaleGroupSection(
    title: String,
    subtitle: String,
    count: Int,
    badgeTone: StatusTone,
    emptyHint: String,
    content: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    DiscountSectionCard(spacing = 10.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
            DiscountStatusPill(text = "$count", tone = badgeTone)
        }
        if (count == 0) {
            DiscountEmptySectionHint(text = emptyHint)
        } else {
            content()
        }
    }
}

@Composable
private fun FlashSaleRecordCard(
    record: DiscountFlashSaleItemVO,
    showFinalDate: Boolean,
    actions: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    val statusText = record.statusLabel.ifBlank { record.status.ifBlank { "-" } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = record.itemName.ifBlank { record.itemId },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (record.flashsaleId.isNotBlank()) {
                    Text(
                        text = "报名 ID：${record.flashsaleId}",
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            DiscountStatusPill(
                text = statusText,
                tone = statusToneForRaw(record.status)
            )
        }

        if (record.rejectReason.isNotBlank() || record.status == "rejected") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(colors.errorContainer)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (record.rejectReason.isNotBlank()) {
                    Text(
                        text = record.rejectReason,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onErrorContainer
                    )
                }
                if (record.status == "rejected") {
                    Text(
                        text = "该模组本期仅可报名一次，已拒绝不可重报",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = colors.onErrorContainer
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlashSaleMetricChip("秒杀价", "${record.flashsalePrice} 钻", Modifier.weight(1f))
            FlashSaleMetricChip("份数", "${record.flashsaleNum}", Modifier.weight(0.85f))
            FlashSaleMetricChip("期望日期", formatYmdCompact(record.expectDate), Modifier.weight(1.15f))
        }
        if (showFinalDate) {
            FlashSaleMetricChip(
                label = "最终排期日期",
                value = formatYmdCompact(record.saleDate),
                modifier = Modifier.fillMaxWidth(),
                highlight = true
            )
        }

        if (record.status == "withdrawn" || record.status == "reviewing") {
            HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.45f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                actions()
            }
        }
    }
}

@Composable
private fun FlashSaleMetricChip(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(if (highlight) colors.successContainer else colors.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) colors.onSuccessContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = if (highlight) colors.onSuccessContainer else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== 秒杀报名 / 编辑重提弹窗 ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DiscountFlashSaleFormDialog(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit
) {
    val form = state.flashSaleForm
    if (!form.isVisible) return
    val activity = state.activity ?: return
    val colors = LocalAppColors.current

    val isEdit = form.editingRecord != null
    val duplicate = remember(activity.flashsales, form.selectedItemId, form.editingRecord) {
        findDuplicateFlashSale(
            records = activity.flashsales.orEmpty(),
            itemId = form.selectedItemId,
            editingFlashSaleId = form.editingRecord?.flashsaleId
        )
    }
    val minDate = remember(activity.beginAt) { epochSecToLocalDate(activity.beginAt.toLong()) }
    val maxDate = remember(activity.endAt) {
        epochSecToLocalDate(if (activity.endAt > 0) activity.endAt.toLong() - 1L else 0L)
    }
    val filteredOwnItems = remember(form.eligibleOwnItems, form.ownItemFilter) {
        val kw = form.ownItemFilter.trim().lowercase()
        if (kw.isEmpty()) form.eligibleOwnItems
        else form.eligibleOwnItems.filter {
            it.itemName.lowercase().contains(kw) || it.itemId.lowercase().contains(kw)
        }
    }

    var showDatePicker by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!form.isSaving) onAction(DiscountActivityAction.CloseFlashSaleForm) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val dialogWidth = if (maxWidth >= 680.dp) 640.dp else maxWidth
            val dialogMaxHeight = maxHeight * 0.90f

            Surface(
                modifier = Modifier
                    .width(dialogWidth)
                    .heightIn(max = dialogMaxHeight),
                shape = MaterialTheme.shapes.extraLarge,
                color = colors.surfaceContainerHigh
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 12.dp, top = 14.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEdit) "编辑重提秒杀报名" else "秒杀报名",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "仅本人已上架且定价 > $FLASHSALE_FIXED_PRICE 钻石的模组可报名",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { onAction(DiscountActivityAction.CloseFlashSaleForm) },
                            enabled = !form.isSaving
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "关闭")
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (form.serverError.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(colors.errorContainer)
                                    .padding(12.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Filled.WarningAmber,
                                    null,
                                    tint = colors.onErrorContainer,
                                    modifier = Modifier.padding(top = 1.dp).size(18.dp)
                                )
                                Text(
                                    text = form.serverError,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onErrorContainer
                                )
                            }
                        }

                        // 1. 秒杀模组：按完整 ID 查询 + 本人符合条件列表快捷点选
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "秒杀模组 *",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = form.itemIdInput,
                                    onValueChange = { onAction(DiscountActivityAction.UpdateFlashSaleItemIdInput(it)) },
                                    enabled = !form.isSaving,
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    placeholder = { Text("输入完整模组 ID 精确查询") },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                    keyboardActions = KeyboardActions(onSearch = { onAction(DiscountActivityAction.LookupFlashSaleItem) }),
                                    shape = MaterialTheme.shapes.medium,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = colors.outlineVariant,
                                        focusedContainerColor = colors.surface,
                                        unfocusedContainerColor = colors.surface
                                    )
                                )
                                FilledTonalButton(
                                    onClick = { onAction(DiscountActivityAction.LookupFlashSaleItem) },
                                    enabled = !form.isLookingUpItem && !form.isSaving,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    if (form.isLookingUpItem) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text("查询")
                                    }
                                }
                            }

                            if (form.lookupError.isNotBlank()) {
                                Text(
                                    text = form.lookupError,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.error
                                )
                            }

                            if (form.selectedItemId.isNotBlank() && form.itemValidated) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(colors.primaryContainer.copy(alpha = 0.55f))
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = form.selectedItemName.ifBlank { form.selectedItemId },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onPrimaryContainer
                                        )
                                        Text(
                                            text = buildString {
                                                append("ID：${form.selectedItemId}")
                                                form.selectedItemPrice?.let { append(" · 原价 $it 钻石") }
                                            },
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = colors.onPrimaryContainer.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            }

                            if (duplicate != null) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(MaterialTheme.shapes.small)
                                        .background(colors.errorContainer)
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "该模组本期已有报名记录：${duplicate.statusLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onErrorContainer
                                    )
                                    Text(
                                        text = flashSaleDuplicateTip(duplicate),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onErrorContainer
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(colors.surfaceContainerLow)
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "或从本人符合条件的已上架模组选择",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.onSurfaceVariant,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (form.isLoadingOwnItems) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    } else {
                                        Text(
                                            text = "${form.eligibleOwnItems.size} 款",
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                }
                                if (form.eligibleOwnItems.size > 4) {
                                    OutlinedTextField(
                                        value = form.ownItemFilter,
                                        onValueChange = { onAction(DiscountActivityAction.UpdateFlashSaleOwnFilter(it)) },
                                        modifier = Modifier.fillMaxWidth(),
                                        singleLine = true,
                                        placeholder = { Text("筛选作品名或 ID", style = MaterialTheme.typography.bodySmall) },
                                        leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(16.dp)) },
                                        shape = MaterialTheme.shapes.small,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = colors.primary,
                                            unfocusedBorderColor = colors.outlineVariant,
                                            focusedContainerColor = colors.surface,
                                            unfocusedContainerColor = colors.surface
                                        )
                                    )
                                }
                                if (!form.isLoadingOwnItems && filteredOwnItems.isEmpty()) {
                                    Text(
                                        text = "未找到符合条件的作品（需已上架且钻石定价 > $FLASHSALE_FIXED_PRICE）",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 170.dp)
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        filteredOwnItems.forEach { item ->
                                            val selected = item.itemId == form.selectedItemId
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(MaterialTheme.shapes.small)
                                                    .background(
                                                        if (selected) colors.secondaryContainer
                                                        else colors.surfaceContainer
                                                    )
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = ripple(),
                                                        onClick = { onAction(DiscountActivityAction.SelectFlashSaleOwnItem(item)) }
                                                    )
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = item.itemName,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontWeight = FontWeight.Medium,
                                                        color = if (selected) colors.onSecondaryContainer else colors.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = item.itemId,
                                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                        color = if (selected) colors.onSecondaryContainer.copy(alpha = 0.75f) else colors.onSurfaceVariant
                                                    )
                                                }
                                                Text(
                                                    text = "${item.price} 钻",
                                                    style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (selected) colors.onSecondaryContainer else colors.primary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2. 秒杀价（固定 100 钻石）+ 秒杀份数
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(colors.surfaceContainerLow)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "秒杀价",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "$FLASHSALE_FIXED_PRICE 钻石（平台统一）",
                                style = MaterialTheme.typography.titleSmall.tabularNumbers(),
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "秒杀份数 *",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$FLASHSALE_NUM_MIN ~ $FLASHSALE_NUM_MAX（$FLASHSALE_NUM_STEP 整数倍）",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        val next = (form.flashsaleNum - FLASHSALE_NUM_STEP).coerceAtLeast(FLASHSALE_NUM_MIN)
                                        onAction(DiscountActivityAction.UpdateFlashSaleNum(next))
                                    },
                                    enabled = !form.isSaving && form.flashsaleNum > FLASHSALE_NUM_MIN,
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "减少 1000 份", modifier = Modifier.size(18.dp))
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(colors.surface)
                                        .border(1.dp, colors.outlineVariant, MaterialTheme.shapes.medium),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${form.flashsaleNum} 份",
                                        style = MaterialTheme.typography.titleMedium.tabularNumbers(),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurface
                                    )
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val next = (form.flashsaleNum + FLASHSALE_NUM_STEP).coerceAtMost(FLASHSALE_NUM_MAX)
                                        onAction(DiscountActivityAction.UpdateFlashSaleNum(next))
                                    },
                                    enabled = !form.isSaving && form.flashsaleNum < FLASHSALE_NUM_MAX,
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(0.dp),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "增加 1000 份", modifier = Modifier.size(18.dp))
                                }
                            }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FLASHSALE_PRESET_NUMS.forEach { preset ->
                                    FilterChip(
                                        selected = form.flashsaleNum == preset,
                                        onClick = { onAction(DiscountActivityAction.UpdateFlashSaleNum(preset)) },
                                        label = { Text("$preset 份", style = MaterialTheme.typography.labelSmall.tabularNumbers()) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = colors.secondaryContainer,
                                            selectedLabelColor = colors.onSecondaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        // 3. 期望秒杀日期
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "期望秒杀日期 *",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(colors.surface)
                                    .border(1.dp, colors.outlineVariant, MaterialTheme.shapes.medium)
                                    .clickable(enabled = !form.isSaving) { showDatePicker = true }
                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    Icons.Filled.CalendarMonth,
                                    contentDescription = null,
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = if (form.expectDate.isNotBlank()) formatYmdCompact(form.expectDate) else "请选择活动期内的期望日期",
                                    style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
                                    color = if (form.expectDate.isNotBlank()) colors.onSurface else colors.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "选择",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = colors.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (minDate != null && maxDate != null) {
                                Text(
                                    text = "活动期内单日：$minDate 至 $maxDate（最终日期可能由官方统一调剂）",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                    ) {
                        TextButton(
                            onClick = { onAction(DiscountActivityAction.CloseFlashSaleForm) },
                            enabled = !form.isSaving
                        ) { Text("取消") }
                        Button(
                            onClick = { onAction(DiscountActivityAction.SubmitFlashSale) },
                            enabled = !form.isSaving && !state.isFlashSaleActionPending && duplicate == null,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            if (form.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = colors.onPrimary,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(6.dp))
                            }
                            Text(if (isEdit) "重新提交" else "提交报名")
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDate = parseYmdCompact(form.expectDate) ?: minDate,
            minDate = minDate,
            maxDate = maxDate,
            onConfirm = { picked ->
                onAction(DiscountActivityAction.UpdateFlashSaleDate(localDateToYmdCompact(picked)))
            },
            onDismiss = { showDatePicker = false }
        )
    }
}
