package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.layout.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.github.panpf.sketch.AsyncImage
import com.github.panpf.sketch.rememberAsyncImageState
import com.github.panpf.sketch.request.ComposableImageOptions
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleModVO
import com.lemon.mcdevmanagermp.platform.cropImageToRect
import com.lemon.mcdevmanagermp.platform.imageSize
import com.lemon.mcdevmanagermp.platform.validatePromoImage
import com.lemon.mcdevmanagermp.ui.components.ImageCropDialog
import com.lemon.mcdevmanagermp.ui.components.LocalSnackbarHostState
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_LONG_INTRO_MAX
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_LONG_INTRO_MIN
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_MAX_FULL_TITLE
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_MAX_MODS
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_MIN_MODS
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_SHORT_INTRO_MAX
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BUNDLE_SHORT_INTRO_MIN
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.BundleFormState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DISCOUNT_PAGE_SIZE
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityAction
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityState
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.calcBundleMaxPrefix
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatBundleModDiscount
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatBundleModDiscountedPrice
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.priTypeLabel
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.validateBundleIntro
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.validateBundleModsEligibility
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.name
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch

private const val BUNDLE_COVER_WIDTH = 940
private const val BUNDLE_COVER_HEIGHT = 450
private val BUNDLE_COVER_ASPECT = BUNDLE_COVER_WIDTH.toFloat() / BUNDLE_COVER_HEIGHT.toFloat()

// ==================== 特惠节合辑主工作区 ====================

/**
 * 特惠节合辑板块：
 * - 总览 KPI 仪表条 + 创建合辑主操作入口
 * - 可折叠合辑征集规则卡
 * - 三态分组（我的合辑 / 审核中 / 已参与），各分组在宽容器下自动双列展示
 */
@Composable
internal fun DiscountBundleWorkArea(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val activity = state.activity ?: return
    val config = activity.bundleConfig ?: return
    val summary = activity.bundleSummary ?: return
    val colors = LocalAppColors.current

    var pendingDelete by remember { mutableStateOf<DiscountBundleItemVO?>(null) }
    var pendingWithdraw by remember { mutableStateOf<DiscountBundleItemVO?>(null) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 顶部总览卡：状态 + KPI + 创建合辑按钮
        DiscountSectionCard(spacing = 12.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "特惠节合辑",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
                if (summary.statusLabel.isNotBlank()) {
                    DiscountStatusPill(
                        text = summary.statusLabel,
                        tone = if (summary.canCreate) StatusTone.SUCCESS else StatusTone.NEUTRAL
                    )
                }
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
                            onClick = { onAction(DiscountActivityAction.OpenCreateBundle) },
                            enabled = summary.canCreate && !state.isBundleActionPending,
                            shape = MaterialTheme.shapes.medium,
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("创建合辑", style = MaterialTheme.typography.labelLarge)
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
                            onClick = { onAction(DiscountActivityAction.OpenCreateBundle) },
                            enabled = summary.canCreate && !state.isBundleActionPending,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("创建合辑", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (!summary.canCreate && summary.reason.isNotBlank()) {
                Text(
                    text = summary.reason,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }

        // 合辑征集规则（可折叠）
        DiscountCollapsibleRuleCard(
            title = "合辑征集规则",
            subtitle = "每合辑 $BUNDLE_MIN_MODS~$BUNDLE_MAX_MODS 款模组 · 合辑折扣 ${config.discountMin}%~${config.discountMax}%",
            html = config.instruction
        )

        // 分组 1：我的合辑（草稿 / 已驳回）
        BundleGroupSection(
            title = "我的合辑",
            subtitle = "草稿与已驳回合辑，可继续编辑、提交或删除",
            count = state.availableBundles.size,
            badgeTone = StatusTone.NEUTRAL,
            emptyHint = "暂无草稿或待修改的合辑，点击上方「创建合辑」开始制作"
        ) {
            AdaptiveCardGrid(items = state.availableBundles) { bundle ->
                BundleRecordCard(
                    bundle = bundle,
                    actions = {
                        OutlinedButton(
                            onClick = { onAction(DiscountActivityAction.OpenEditBundle(bundle.bundleId)) },
                            enabled = !state.isBundleActionPending,
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Filled.Edit, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("编辑", style = MaterialTheme.typography.labelMedium)
                        }
                        if (bundle.status == "draft") {
                            FilledTonalButton(
                                onClick = { onAction(DiscountActivityAction.SubmitBundleFromList(bundle.bundleId)) },
                                enabled = !state.isBundleActionPending,
                                shape = MaterialTheme.shapes.small,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text("提交", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        TextButton(
                            onClick = { pendingDelete = bundle },
                            enabled = !state.isBundleActionPending,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                null,
                                tint = colors.error,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(2.dp))
                            Text("删除", style = MaterialTheme.typography.labelMedium, color = colors.error)
                        }
                    }
                )
            }
        }

        // 分组 2：审核中
        BundleGroupSection(
            title = "审核中",
            subtitle = "审核期间可查看详情或撤回修改",
            count = state.reviewingBundles.size,
            badgeTone = StatusTone.WARNING,
            emptyHint = "暂无审核中的合辑"
        ) {
            AdaptiveCardGrid(items = state.reviewingBundles) { bundle ->
                BundleRecordCard(
                    bundle = bundle,
                    actions = {
                        OutlinedButton(
                            onClick = { onAction(DiscountActivityAction.OpenViewBundle(bundle.bundleId)) },
                            enabled = !state.isBundleActionPending,
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("查看", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { pendingWithdraw = bundle },
                            enabled = !state.isBundleActionPending,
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
        BundleGroupSection(
            title = "已参与",
            subtitle = "已审核通过并锁定参与本期特惠节",
            count = state.approvedBundles.size,
            badgeTone = StatusTone.SUCCESS,
            emptyHint = "暂无已通过的合辑"
        ) {
            AdaptiveCardGrid(items = state.approvedBundles) { bundle ->
                BundleRecordCard(
                    bundle = bundle,
                    actions = {
                        FilledTonalButton(
                            onClick = { onAction(DiscountActivityAction.OpenViewBundle(bundle.bundleId)) },
                            enabled = !state.isBundleActionPending,
                            shape = MaterialTheme.shapes.small,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(Icons.Filled.Visibility, null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("查看详情", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                )
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("删除合辑") },
            text = {
                Text(
                    text = "删除后不可恢复，确认删除合辑《${target.title.ifBlank { target.bundleId }}》？",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(DiscountActivityAction.DeleteBundle(target.bundleId))
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.error,
                        contentColor = colors.onError
                    )
                ) { Text("确定删除") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("取消") }
            }
        )
    }

    pendingWithdraw?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingWithdraw = null },
            shape = MaterialTheme.shapes.extraLarge,
            title = { Text("撤回审核") },
            text = {
                Text(
                    text = "撤回后合辑将回到「我的合辑」列表，可重新编辑并提交。确认撤回《${target.title}》？",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(DiscountActivityAction.WithdrawBundle(target.bundleId))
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
private fun BundleGroupSection(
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BundleRecordCard(
    bundle: DiscountBundleItemVO,
    actions: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    val statusText = bundle.statusLabel.ifBlank { bundle.status.ifBlank { "-" } }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 顶行：名称 + 状态胶囊
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = bundle.title.ifBlank { "未命名合辑" },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            DiscountStatusPill(
                text = statusText,
                tone = statusToneForRaw(bundle.status)
            )
        }

        // 驳回原因提示条
        if (bundle.rejectReason.isNotBlank()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.small)
                    .background(colors.errorContainer)
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WarningAmber,
                    contentDescription = null,
                    tint = colors.onErrorContainer,
                    modifier = Modifier.padding(top = 1.dp).size(15.dp)
                )
                Text(
                    text = bundle.rejectReason,
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onErrorContainer
                )
            }
        }

        // 核心价格与数量指标分布（宽卡一行 4 格，窄卡 2×2 清晰对齐）
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val singleRow = maxWidth >= 420.dp
            if (singleRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BundleInlineMetric("模组 / 折扣", "${bundle.modCount} 款 · ${if (bundle.discount > 0) "${bundle.discount}%" else "-"}", Modifier.weight(1f))
                    BundleInlineMetric("原价", bundle.originalPrice?.let { "$it 钻" } ?: "-", Modifier.weight(0.9f))
                    BundleInlineMetric("模组折后价", bundle.modDiscountedTotal?.let { "$it 钻" } ?: "-", Modifier.weight(1f))
                    BundleInlineMetric("合辑折后价", bundle.finalPrice?.let { "$it 钻" } ?: "-", Modifier.weight(1f), highlight = true)
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BundleInlineMetric("模组数 / 折扣", "${bundle.modCount} 款 · ${if (bundle.discount > 0) "${bundle.discount}%" else "-"}", Modifier.weight(1f))
                        BundleInlineMetric("原价", bundle.originalPrice?.let { "$it 钻" } ?: "-", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        BundleInlineMetric("活动期模组折后", bundle.modDiscountedTotal?.let { "$it 钻" } ?: "-", Modifier.weight(1f))
                        BundleInlineMetric("活动期合辑折后", bundle.finalPrice?.let { "$it 钻" } ?: "-", Modifier.weight(1f), highlight = true)
                    }
                }
            }
        }

        HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.45f))

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            actions()
        }
    }
}

@Composable
private fun BundleInlineMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(if (highlight) colors.primaryContainer.copy(alpha = 0.55f) else colors.surfaceContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (highlight) colors.onPrimaryContainer.copy(alpha = 0.8f) else colors.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.tabularNumbers(),
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.SemiBold,
            color = if (highlight) colors.onPrimaryContainer else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// ==================== 合辑创建 / 编辑 / 只读查看弹窗 ====================

@Composable
internal fun DiscountBundleFormDialog(
    state: DiscountActivityState,
    onAction: (DiscountActivityAction) -> Unit
) {
    val form = state.bundleForm
    if (!form.isVisible) return
    val activity = state.activity ?: return
    val config = activity.bundleConfig
    val fallbackModule = activity.modules.firstOrNull()
    val colors = LocalAppColors.current

    val titleSuffix = config?.titleSuffix.orEmpty()
    val maxPrefix = calcBundleMaxPrefix(titleSuffix)
    val fullTitle = form.titlePrefix + titleSuffix
    val discountMin = (config?.discountMin ?: 1).coerceIn(1, 99)
    val discountMax = (config?.discountMax ?: 99).coerceIn(discountMin, 99)
    val modEligibilityIssues = remember(form.mods, config, fallbackModule, form.readOnly) {
        if (form.readOnly) emptyList() else validateBundleModsEligibility(form.mods, config, fallbackModule)
    }
    val shortIntroErr = remember(form.shortIntro, form.readOnly) {
        if (form.readOnly) null else validateBundleIntro(
            form.shortIntro, BUNDLE_SHORT_INTRO_MIN, BUNDLE_SHORT_INTRO_MAX, "短文本介绍", required = false
        )
    }
    val longIntroErr = remember(form.longIntro, form.readOnly) {
        if (form.readOnly) null else validateBundleIntro(
            form.longIntro, BUNDLE_LONG_INTRO_MIN, BUNDLE_LONG_INTRO_MAX, "长文本介绍", required = false
        )
    }

    var discountInput by remember(form.bundleId, form.isLoadingDetail) {
        mutableStateOf(form.discount?.toString().orEmpty())
    }
    LaunchedEffect(form.discount) {
        val next = form.discount?.toString().orEmpty()
        if (next != discountInput) discountInput = next
    }

    Dialog(
        onDismissRequest = { if (!form.isSaving && !form.isSubmitting) onAction(DiscountActivityAction.CloseBundleForm) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val dialogWidth = if (maxWidth >= 900.dp) 860.dp else maxWidth
            val dialogMaxHeight = maxHeight * 0.92f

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
                                text = when {
                                    form.readOnly -> "查看合辑"
                                    form.bundleId != null -> "编辑合辑"
                                    else -> "创建合辑"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            if (fullTitle.isNotBlank()) {
                                Text(
                                    text = "完整标题：$fullTitle",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = { onAction(DiscountActivityAction.CloseBundleForm) },
                            enabled = !form.isSaving && !form.isSubmitting
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "关闭")
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))

                    if (form.isLoadingDetail) {
                        DiscountLoadingBox(modifier = Modifier.fillMaxWidth().height(260.dp))
                    } else {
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

                            // 1. 合辑名称
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "合辑名称 *",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "前缀 ${form.titlePrefix.length}/$maxPrefix · 完整 ${fullTitle.length}/$BUNDLE_MAX_FULL_TITLE",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = if (fullTitle.length > BUNDLE_MAX_FULL_TITLE) colors.error else colors.onSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = form.titlePrefix,
                                        onValueChange = { onAction(DiscountActivityAction.UpdateBundleTitlePrefix(it)) },
                                        enabled = !form.readOnly && !form.isBusy,
                                        modifier = Modifier.weight(1f),
                                        singleLine = true,
                                        placeholder = { Text("自定义前缀（1~${maxPrefix}字）") },
                                        shape = MaterialTheme.shapes.medium,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = colors.primary,
                                            unfocusedBorderColor = colors.outlineVariant,
                                            focusedContainerColor = colors.surface,
                                            unfocusedContainerColor = colors.surface
                                        )
                                    )
                                    if (titleSuffix.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .clip(MaterialTheme.shapes.medium)
                                                .background(colors.secondaryContainer)
                                                .padding(horizontal = 12.dp, vertical = 14.dp)
                                        ) {
                                            Text(
                                                text = titleSuffix,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.onSecondaryContainer
                                            )
                                        }
                                    }
                                }
                            }

                            // 2. 合辑模组列表
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "合辑模组 * (${form.mods.size}/$BUNDLE_MAX_MODS)",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onSurface
                                        )
                                        Text(
                                            text = "提交需 $BUNDLE_MIN_MODS~$BUNDLE_MAX_MODS 款模组，展示顺序按添加排序",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = colors.onSurfaceVariant
                                        )
                                    }
                                    if (!form.readOnly) {
                                        FilledTonalButton(
                                            onClick = { onAction(DiscountActivityAction.OpenBundleModPicker) },
                                            enabled = !form.isBusy,
                                            shape = MaterialTheme.shapes.small,
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                            modifier = Modifier.height(36.dp)
                                        ) {
                                            Icon(Icons.Filled.Add, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("添加模组", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }

                                if (form.mods.isEmpty()) {
                                    DiscountEmptySectionHint(text = "尚未添加模组，点击右上角「添加模组」选择")
                                } else {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        form.mods.forEachIndexed { index, mod ->
                                            BundleSelectedModRow(
                                                index = index + 1,
                                                mod = mod,
                                                readOnly = form.readOnly,
                                                onRemove = { onAction(DiscountActivityAction.RemoveBundleMod(index)) }
                                            )
                                        }
                                    }
                                }

                                modEligibilityIssues.forEach { issue ->
                                    Text(
                                        text = "· $issue",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.error
                                    )
                                }
                            }

                            // 3. 作品介绍-短文本 & 长文本
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "作品介绍-短文本 *",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${form.shortIntro.length}/$BUNDLE_SHORT_INTRO_MAX（${BUNDLE_SHORT_INTRO_MIN}~${BUNDLE_SHORT_INTRO_MAX}字纯文本）",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = if (shortIntroErr != null) colors.error else colors.onSurfaceVariant
                                    )
                                }
                                OutlinedTextField(
                                    value = form.shortIntro,
                                    onValueChange = { onAction(DiscountActivityAction.UpdateBundleShortIntro(it)) },
                                    enabled = !form.readOnly && !form.isBusy,
                                    modifier = Modifier.fillMaxWidth().height(92.dp),
                                    placeholder = { Text("简短介绍合辑亮点（纯文本，禁止 HTML 标签）") },
                                    isError = shortIntroErr != null,
                                    shape = MaterialTheme.shapes.medium,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = colors.outlineVariant,
                                        focusedContainerColor = colors.surface,
                                        unfocusedContainerColor = colors.surface
                                    )
                                )
                                if (shortIntroErr != null) {
                                    Text(shortIntroErr, style = MaterialTheme.typography.labelSmall, color = colors.error)
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "作品介绍-长文本 *",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "${form.longIntro.length}/$BUNDLE_LONG_INTRO_MAX（${BUNDLE_LONG_INTRO_MIN}~${BUNDLE_LONG_INTRO_MAX}字纯文本）",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = if (longIntroErr != null) colors.error else colors.onSurfaceVariant
                                    )
                                }
                                OutlinedTextField(
                                    value = form.longIntro,
                                    onValueChange = { onAction(DiscountActivityAction.UpdateBundleLongIntro(it)) },
                                    enabled = !form.readOnly && !form.isBusy,
                                    modifier = Modifier.fillMaxWidth().height(136.dp),
                                    placeholder = { Text("详细介绍合辑包含的模组玩法与亮点（纯文本）") },
                                    isError = longIntroErr != null,
                                    shape = MaterialTheme.shapes.medium,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = colors.outlineVariant,
                                        focusedContainerColor = colors.surface,
                                        unfocusedContainerColor = colors.surface
                                    )
                                )
                                if (longIntroErr != null) {
                                    Text(longIntroErr, style = MaterialTheme.typography.labelSmall, color = colors.error)
                                }
                            }

                            // 4. 宣传图片（940×450 裁剪上传）
                            BundleCoverPickerSection(
                                form = form,
                                enabled = !form.readOnly && !form.isBusy,
                                onSelect = { file, name, mime ->
                                    onAction(DiscountActivityAction.SelectBundleCover(file, name, mime))
                                },
                                onRemove = { onAction(DiscountActivityAction.RemoveBundleCover) }
                            )

                            // 5. 合辑折扣与实时价格试算
                            BundleDiscountAndPreviewSection(
                                form = form,
                                discountInput = discountInput,
                                onDiscountInputChange = { raw ->
                                    val filtered = raw.filter { it.isDigit() }.take(2)
                                    discountInput = filtered
                                    onAction(DiscountActivityAction.UpdateBundleDiscount(filtered.toIntOrNull()))
                                },
                                discountMin = discountMin,
                                discountMax = discountMax,
                                minDiamond = config?.minDiamond ?: 0,
                                onStep = { onAction(DiscountActivityAction.StepBundleDiscount(it)) }
                            )
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (form.readOnly) {
                            Button(
                                onClick = { onAction(DiscountActivityAction.CloseBundleForm) },
                                shape = MaterialTheme.shapes.medium
                            ) { Text("关闭") }
                        } else {
                            OutlinedButton(
                                onClick = { onAction(DiscountActivityAction.SaveBundleDraft) },
                                enabled = !form.isBusy && !state.isBundleActionPending,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                if (form.isSaving) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(if (form.isUploadingCover && form.isSaving) "上传封面中..." else "保存草稿")
                            }
                            Button(
                                onClick = { onAction(DiscountActivityAction.SaveAndSubmitBundle) },
                                enabled = !form.isBusy && !state.isBundleActionPending,
                                shape = MaterialTheme.shapes.medium
                            ) {
                                if (form.isSubmitting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        color = colors.onPrimary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(Modifier.width(6.dp))
                                }
                                Text(
                                    when {
                                        form.isUploadingCover && form.isSubmitting -> "上传封面中..."
                                        form.isSubmitting -> "提交中..."
                                        form.bundleId != null -> "保存并提交"
                                        else -> "创建并报名"
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (form.modPickerVisible) {
        DiscountBundleModPickerDialog(
            form = form,
            onAction = onAction
        )
    }
}

@Composable
private fun BundleSelectedModRow(
    index: Int,
    mod: DiscountBundleModVO,
    readOnly: Boolean,
    onRemove: () -> Unit
) {
    val colors = LocalAppColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(colors.surfaceContainerLow)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "$index",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.Bold,
                color = colors.onPrimaryContainer
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = mod.itemName.ifBlank { mod.itemId },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (mod.statusLabel.isNotBlank()) {
                    DiscountStatusPill(
                        text = mod.statusLabel,
                        tone = if (mod.status == "online") StatusTone.SUCCESS else StatusTone.WARNING
                    )
                }
            }
            Text(
                text = "${priTypeLabel(mod.priType)} · 基准价 ${mod.price} 钻 · 活动折扣 ${formatBundleModDiscount(mod.modDiscount)} · 活动折后 ${formatBundleModDiscountedPrice(mod)}",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!readOnly) {
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = "移除",
                    tint = colors.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun BundleCoverPickerSection(
    form: BundleFormState,
    enabled: Boolean,
    onSelect: (PlatformFile, String, String) -> Unit,
    onRemove: () -> Unit
) {
    val colors = LocalAppColors.current
    val scope = rememberCoroutineScope()
    val snackbar = LocalSnackbarHostState.current
    var pendingCrop by remember { mutableStateOf<Pair<PlatformFile, IntSize>?>(null) }

    val launcher = rememberFilePickerLauncher(type = FileKitType.Image) { file ->
        if (file == null) return@rememberFilePickerLauncher
        scope.launch {
            val err = validatePromoImage(file)
            if (err != null) {
                snackbar.showSnackbar(err)
                return@launch
            }
            val size = imageSize(file)
            if (size == null) {
                val ext = file.name.substringAfterLast('.', "jpg").lowercase()
                val mime = if (ext == "png") "image/png" else "image/jpeg"
                onSelect(file, file.name, mime)
            } else {
                pendingCrop = file to size
            }
        }
    }

    val displayUri = form.localCoverFile?.path ?: form.coverUrl.ifBlank { null }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "宣传图片（合辑封面）*",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )

        val imageBox: @Composable (Modifier) -> Unit = { boxMod ->
            Box(
                modifier = boxMod
                    .aspectRatio(BUNDLE_COVER_ASPECT)
                    .clip(MaterialTheme.shapes.medium)
                    .background(if (displayUri != null) colors.surfaceContainerHighest else colors.surfaceContainerLow)
                    .border(
                        width = 1.dp,
                        color = colors.outlineVariant.copy(alpha = if (displayUri != null) 0.35f else 0.7f),
                        shape = MaterialTheme.shapes.medium
                    )
                    .clickable(enabled = enabled) { launcher.launch() }
            ) {
                if (displayUri != null) {
                    AsyncImage(
                        uri = displayUri,
                        state = rememberAsyncImageState(ComposableImageOptions { crossfade() }),
                        contentDescription = "合辑封面预览",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (enabled) {
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(colors.scrim.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "移除封面",
                                    tint = colors.inverseOnSurface,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Filled.Image,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (enabled) "点击上传并裁剪封面" else "暂无封面",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 480.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    imageBox(Modifier.widthIn(min = 220.dp, max = 310.dp).weight(1.1f))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "图片规范",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                        Text("· 建议包含合辑主题与主要模组内容", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text("· 固定尺寸：940 × 450 px（选图后自动裁剪）", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        Text("· 支持格式：PNG / JPG / JPEG，≤ 10MB", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                        if (enabled) {
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = { launcher.launch() },
                                    shape = MaterialTheme.shapes.small,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(if (displayUri != null) "更换封面" else "选择封面", style = MaterialTheme.typography.labelSmall)
                                }
                                if (displayUri != null) {
                                    TextButton(
                                        onClick = onRemove,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Text("移除", style = MaterialTheme.typography.labelSmall, color = colors.error)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    imageBox(Modifier.fillMaxWidth())
                    Text(
                        text = "固定尺寸 940×450 · PNG/JPG/JPEG · ≤ 10MB（选图后自动裁剪）",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }

    pendingCrop?.let { (file, size) ->
        ImageCropDialog(
            imageUri = file.path,
            origSize = size,
            aspectRatio = BUNDLE_COVER_ASPECT,
            onConfirm = { rect ->
                scope.launch {
                    val processed = cropImageToRect(file, rect, BUNDLE_COVER_WIDTH, BUNDLE_COVER_HEIGHT)
                    pendingCrop = null
                    if (processed == null) {
                        snackbar.showSnackbar("封面裁剪失败，请重试")
                    } else {
                        onSelect(processed.file, processed.fileName, processed.mimeType)
                    }
                }
            },
            onDismiss = { pendingCrop = null }
        )
    }
}

@Composable
private fun BundleDiscountAndPreviewSection(
    form: BundleFormState,
    discountInput: String,
    onDiscountInputChange: (String) -> Unit,
    discountMin: Int,
    discountMax: Int,
    minDiamond: Int,
    onStep: (Int) -> Unit
) {
    val colors = LocalAppColors.current
    val curDiscount = form.discount
    val discountOutOfRange = curDiscount != null && (curDiscount < discountMin || curDiscount > discountMax)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "合辑折扣 (%) 与价格试算 *",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )

        val stepperBlock: @Composable (Modifier) -> Unit = { mod ->
            Column(modifier = mod, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = { onStep(-1) },
                        enabled = !form.readOnly && !form.isBusy && (curDiscount == null || curDiscount > discountMin),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "减小折扣", modifier = Modifier.size(18.dp))
                    }
                    OutlinedTextField(
                        value = discountInput,
                        onValueChange = onDiscountInputChange,
                        enabled = !form.readOnly && !form.isBusy,
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        suffix = { Text("%") },
                        placeholder = { Text("折扣") },
                        isError = discountOutOfRange,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedContainerColor = colors.surface,
                            unfocusedContainerColor = colors.surface
                        )
                    )
                    FilledTonalButton(
                        onClick = { onStep(1) },
                        enabled = !form.readOnly && !form.isBusy && (curDiscount == null || curDiscount < discountMax),
                        shape = MaterialTheme.shapes.small,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "增大折扣", modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = if (discountOutOfRange) {
                        "合辑折扣需在 $discountMin% ~ $discountMax% 之间"
                    } else {
                        "可设折扣范围：$discountMin% ~ $discountMax%（与单品活动折扣叠加）"
                    },
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = if (discountOutOfRange) colors.error else colors.onSurfaceVariant
                )
            }
        }

        val previewBlock: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod
                    .clip(MaterialTheme.shapes.medium)
                    .background(colors.surfaceContainerLow)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "价格预览",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    if (form.isLoadingPreview) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                    }
                }
                when {
                    form.preview != null -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BundleInlineMetric("原价合计", "${form.preview.originalPrice} 钻", Modifier.weight(1f))
                            BundleInlineMetric("模组折后合计", "${form.preview.modDiscountedTotal} 钻", Modifier.weight(1f))
                            BundleInlineMetric("合辑折后价", "${form.preview.finalPrice} 钻", Modifier.weight(1f), highlight = true)
                        }
                        if (form.preview.belowMinDiamond) {
                            Text(
                                text = "当前合辑折后总价低于本期最低钻石数 $minDiamond，请调整模组或折扣",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.error
                            )
                        }
                    }
                    form.previewError.isNotBlank() -> {
                        Text(
                            text = form.previewError,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.error
                        )
                    }
                    else -> {
                        Text(
                            text = if (form.mods.isEmpty()) "选择 1~15 个模组并设置合辑折扣后自动计算价格" else "请设置有效合辑折扣以试算价格",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            if (maxWidth >= 560.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    stepperBlock(Modifier.weight(1f))
                    previewBlock(Modifier.weight(1.35f))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    stepperBlock(Modifier.fillMaxWidth())
                    previewBlock(Modifier.fillMaxWidth())
                }
            }
        }
    }
}

// ==================== 合辑模组选择弹窗 ====================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DiscountBundleModPickerDialog(
    form: BundleFormState,
    onAction: (DiscountActivityAction) -> Unit
) {
    val colors = LocalAppColors.current
    var draftSelected by remember(form.modPickerVisible) { mutableStateOf(form.mods) }

    Dialog(
        onDismissRequest = { onAction(DiscountActivityAction.CloseBundleModPicker) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            val dialogWidth = if (maxWidth >= 900.dp) 840.dp else maxWidth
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
                                text = "添加模组到合辑",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.onSurface
                            )
                            Text(
                                text = "已选 ${draftSelected.size}/$BUNDLE_MAX_MODS（按选择顺序展示，草稿可少于 $BUNDLE_MIN_MODS 个）",
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = colors.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onAction(DiscountActivityAction.CloseBundleModPicker) }) {
                            Icon(Icons.Filled.Close, contentDescription = "关闭")
                        }
                    }

                    HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.6f))

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (draftSelected.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                draftSelected.forEachIndexed { idx, mod ->
                                    InputChip(
                                        selected = true,
                                        onClick = {
                                            draftSelected = draftSelected.filterIndexed { i, _ -> i != idx }
                                        },
                                        label = {
                                            Text(
                                                text = "${idx + 1}. ${mod.itemName.ifBlank { mod.itemId }}",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        trailingIcon = {
                                            Icon(Icons.Filled.Close, contentDescription = "移除", modifier = Modifier.size(14.dp))
                                        },
                                        colors = InputChipDefaults.inputChipColors(
                                            selectedContainerColor = colors.secondaryContainer,
                                            selectedLabelColor = colors.onSecondaryContainer
                                        )
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = form.modPickerKeyword,
                                onValueChange = { onAction(DiscountActivityAction.UpdateBundleModPickerKeyword(it)) },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("搜索模组名称或 ID") },
                                leadingIcon = { Icon(Icons.Filled.Search, null, modifier = Modifier.size(18.dp)) },
                                trailingIcon = {
                                    if (form.modPickerKeyword.isNotEmpty() || form.modPickerAppliedKeyword.isNotEmpty()) {
                                        IconButton(onClick = { onAction(DiscountActivityAction.ClearBundleModPickerSearch) }) {
                                            Icon(Icons.Filled.Close, contentDescription = "清除", modifier = Modifier.size(16.dp))
                                        }
                                    }
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { onAction(DiscountActivityAction.SearchBundleModPicker) }),
                                shape = MaterialTheme.shapes.medium,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = colors.primary,
                                    unfocusedBorderColor = colors.outlineVariant,
                                    focusedContainerColor = colors.surface,
                                    unfocusedContainerColor = colors.surface
                                )
                            )
                            FilledTonalButton(
                                onClick = { onAction(DiscountActivityAction.SearchBundleModPicker) },
                                enabled = !form.modPickerLoading,
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.height(52.dp)
                            ) { Text("搜索") }
                        }

                        when {
                            form.modPickerLoading -> DiscountLoadingBox(Modifier.fillMaxWidth().height(160.dp))
                            form.modPickerItems.isEmpty() -> DiscountEmptySectionHint(
                                text = if (form.modPickerAppliedKeyword.isNotBlank()) "没有找到匹配的模组" else "暂无可选合辑模组"
                            )
                            else -> {
                                AdaptiveCardGrid(
                                    items = form.modPickerItems,
                                    twoColumnBreakpoint = 560.dp,
                                    verticalSpacing = 8.dp
                                ) { candidate ->
                                    val alreadyAdded = draftSelected.any { it.itemId == candidate.itemId }
                                    val canAdd = !alreadyAdded && draftSelected.size < BUNDLE_MAX_MODS

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(MaterialTheme.shapes.medium)
                                            .background(
                                                if (alreadyAdded) colors.secondaryContainer.copy(alpha = 0.45f)
                                                else colors.surfaceContainerLow
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(
                                                text = candidate.itemName.ifBlank { candidate.itemId },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${priTypeLabel(candidate.priType)} · 售价 ${candidate.price} 钻 · 基准价 ${candidate.oriPrice ?: "-"} · 活动折扣 ${formatBundleModDiscount(candidate.modDiscount)}",
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = colors.onSurfaceVariant,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        if (alreadyAdded) {
                                            FilledTonalButton(
                                                onClick = {
                                                    draftSelected = draftSelected.filterNot { it.itemId == candidate.itemId }
                                                },
                                                shape = MaterialTheme.shapes.small,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Icon(Icons.Filled.Check, null, modifier = Modifier.size(14.dp))
                                                Spacer(Modifier.width(3.dp))
                                                Text("已选", style = MaterialTheme.typography.labelSmall)
                                            }
                                        } else {
                                            OutlinedButton(
                                                onClick = {
                                                    if (canAdd) draftSelected = draftSelected + candidate
                                                },
                                                enabled = canAdd,
                                                shape = MaterialTheme.shapes.small,
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text("添加", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                                DiscountPaginationBar(
                                    currentPage = form.modPickerPage,
                                    pageSize = DISCOUNT_PAGE_SIZE,
                                    totalCount = form.modPickerTotalCount,
                                    enabled = !form.modPickerLoading,
                                    onPageChange = { onAction(DiscountActivityAction.ChangeBundleModPickerPage(it)) }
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
                        TextButton(onClick = { onAction(DiscountActivityAction.CloseBundleModPicker) }) {
                            Text("取消")
                        }
                        Button(
                            onClick = { onAction(DiscountActivityAction.ConfirmBundleMods(draftSelected)) },
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("确定 (${draftSelected.size})")
                        }
                    }
                }
            }
        }
    }
}
