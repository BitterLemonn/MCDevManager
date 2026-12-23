package com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.panpf.sketch.AsyncImage
import com.github.panpf.sketch.rememberAsyncImageState
import com.github.panpf.sketch.request.ComposableImageOptions
import com.lemon.mcdevmanagermp.data.consts.enums.PromotionPositionEnum
import com.lemon.mcdevmanagermp.data.consts.enums.PromotionStatusEnum
import com.lemon.mcdevmanagermp.data.vo.netease.promotion.UserApplyItemVO
import com.lemon.mcdevmanagermp.domain.promotion.PromotionTemplate
import com.lemon.mcdevmanagermp.platform.cropImageToRect
import com.lemon.mcdevmanagermp.platform.imageSize
import com.lemon.mcdevmanagermp.platform.validatePromoImage
import com.lemon.mcdevmanagermp.ui.components.FieldLabel
import com.lemon.mcdevmanagermp.ui.components.ImageCropDialog
import com.lemon.mcdevmanagermp.ui.components.LocalSnackbarHostState
import com.lemon.mcdevmanagermp.ui.components.ModSearchSelectField
import com.lemon.mcdevmanagermp.ui.components.RichDetailForm
import com.lemon.mcdevmanagermp.ui.components.sanitizeDetailHtml
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionAction
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionTab
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.extension.toDateString
import com.lemon.mcdevmanagermp.utils.extension.toDateTimeString
import com.mohamedrejeb.richeditor.model.rememberRichTextState
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import io.github.vinceglb.filekit.path
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

private val PROMO_IMAGE_ASPECT = 940f / 450f
private val SHANGHAI_ZONE = TimeZone.of("Asia/Shanghai")

/**
 * 描述字段分段页签。
 */
private enum class PromotionDescTab(val label: String) {
    ACTIVITY("活动信息"),
    FEATURE("特性"),
    UPDATE("更新内容")
}

/**
 * 判断申请记录是否处于可修改状态。
 */
internal fun isEditablePromotionStatus(status: String): Boolean = status in setOf(
    "reviewing", "reviewing_1", "reviewing_2", "init", "to_modify", "ready"
)

/**
 * 判断表单必填项是否已齐备（周、参与作品、宣传图或已上传图片地址）。
 */
internal fun isPromotionFormReady(state: PromotionState): Boolean =
    state.selectedStartTime != null &&
        state.selectedItem != null &&
        (state.promoImage != null || state.promoImageUrl.isNotBlank())

/**
 * 根据表单当前填写进度生成底部操作栏的简短状态提示。
 */
internal fun promotionSubmitHint(state: PromotionState): String = when {
    state.isUploading -> "正在上传宣传图..."
    state.isSubmitting -> if (state.editingApplicationId != null) "正在保存修改..." else "正在提交申请..."
    state.selectedStartTime == null -> "请先选择可申请周"
    state.selectedItem == null -> "请选择参与作品"
    state.promoImage == null && state.promoImageUrl.isBlank() -> "请上传宣传图"
    state.editingApplicationId != null -> "修改就绪，保存将覆盖原申请"
    else -> "必填项已齐备，可提交申请"
}

/**
 * 将 Unix 秒时间戳列表归一化为所在周周一并按时间升序去重。
 */
internal fun buildAvailableWeeks(dates: List<Long>): List<Pair<LocalDate, Long>> =
    dates.map { ts ->
        val d = Instant.fromEpochSeconds(ts).toLocalDateTime(SHANGHAI_ZONE).date
        d.minus(d.dayOfWeek.ordinal, DateTimeUnit.DAY) to ts
    }.distinctBy { it.first }.sortedBy { it.second }

/**
 * 格式化周起止简写（如 "12/22 – 12/28"）。
 */
private fun formatWeekRange(monday: LocalDate): String {
    val sunday = monday.plus(6, DateTimeUnit.DAY)
    return "${monday.month.number}/${monday.day} – ${sunday.month.number}/${sunday.day}"
}

/**
 * PE 轮播图申请统一顶部栏：背景稳固清爽，滚动时底部渐显细分割线，刷新按钮支持加载态指示。
 */
@Composable
internal fun PromotionTopBar(
    title: String = "PE 轮播图申请",
    isScrolled: Boolean,
    isLoading: Boolean,
    isModifying: Boolean,
    statusBarTop: Dp,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val dividerColor by animateColorAsState(
        targetValue = if (isScrolled) colors.outlineVariant.copy(alpha = 0.65f) else Color.Transparent,
        animationSpec = tween(180),
        label = "promo_topbar_divider"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
    ) {
        Spacer(Modifier.height(statusBarTop))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(start = 6.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, radius = 20.dp),
                        onClick = onBack
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "返回",
                    tint = colors.textColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isModifying) {
                    Text(
                        text = "修改中",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.warning,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.warning.copy(alpha = 0.14f))
                            .padding(horizontal = 7.dp, vertical = 2.dp),
                        maxLines = 1
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .clickable(
                        enabled = !isLoading,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = false, radius = 19.dp),
                        onClick = onRefresh
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(17.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "刷新",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = dividerColor)
    }
}

/**
 * 圆角分段切换器（Compact / Medium 顶部用）：切换「申请」与「我的申请」，后者显示记录数量。
 */
@Composable
internal fun PromotionScopeSwitch(
    selectedTab: PromotionTab,
    applyCount: Int,
    onSelect: (PromotionTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surfaceContainerHigh)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        PromotionScopeItem(
            label = "申请",
            count = null,
            selected = selectedTab == PromotionTab.APPLY,
            onClick = { onSelect(PromotionTab.APPLY) },
            modifier = Modifier.weight(1f)
        )
        PromotionScopeItem(
            label = "我的申请",
            count = applyCount.takeIf { it > 0 },
            selected = selectedTab == PromotionTab.HISTORY,
            onClick = { onSelect(PromotionTab.HISTORY) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PromotionScopeItem(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val bg by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
        animationSpec = tween(160),
        label = "promo_scope_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = tween(160),
        label = "promo_scope_fg"
    )

    Row(
        modifier = modifier
            .height(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg,
            maxLines = 1
        )
        if (count != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                fontWeight = FontWeight.SemiBold,
                color = fg,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) colors.onSecondaryContainer.copy(alpha = 0.14f)
                        else colors.surfaceContainerHighest
                    )
                    .padding(horizontal = 6.dp, vertical = 1.dp)
            )
        }
    }
}

@Composable
internal fun PromotionLoadingBox(modifier: Modifier = Modifier) {
    val colors = LocalAppColors.current
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = colors.primary,
            strokeWidth = 3.dp
        )
    }
}

@Composable
internal fun PromotionEmptyState(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "暂无可申请日期",
    subtitle: String = "当前时段暂未开放申请，可稍后刷新查看或切换查看历史申请"
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier.padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.textColor,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        FilledTonalButton(
            onClick = onRefresh,
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                "刷新",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/**
 * 统一的轮播图区块卡片容器：无描边纯净 surfaceContainerHigh 圆角卡片。
 */
@Composable
private fun PromotionCardSection(
    title: String,
    required: Boolean = false,
    trailingText: String? = null,
    trailingHighlight: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (required) {
                        Text(
                            text = "* ",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.error
                        )
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (!trailingText.isNullOrBlank()) {
                    Text(
                        text = trailingText,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        fontWeight = if (trailingHighlight) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (trailingHighlight) colors.primary else colors.onSurfaceVariant,
                        maxLines = 1
                    )
                }
            }
            content()
        }
    }
}

/**
 * 可申请周选择区块：
 * - [columns] 为 1 时单列展示（Compact / Expanded 侧栏），为 2 时双列排布（Medium 平板）。
 * - 若暂无可申请周但服务端返回了 [PromotionState.reason]，则展示原因说明。
 */
@Composable
internal fun PromotionDatesSection(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 1
) {
    val colors = LocalAppColors.current
    val weeks = remember(state.availableDates) { buildAvailableWeeks(state.availableDates) }
    val selectedMonday = remember(state.selectedStartTime) {
        state.selectedStartTime?.let {
            val d = Instant.fromEpochSeconds(it).toLocalDateTime(SHANGHAI_ZONE).date
            d.minus(d.dayOfWeek.ordinal, DateTimeUnit.DAY)
        }
    }
    val trailingText = when {
        selectedMonday != null -> "已选 ${formatWeekRange(selectedMonday)}"
        weeks.isNotEmpty() -> "共 ${weeks.size} 周可选"
        else -> null
    }

    PromotionCardSection(
        title = "可申请周",
        required = true,
        trailingText = trailingText,
        trailingHighlight = selectedMonday != null,
        modifier = modifier
    ) {
        if (weeks.isEmpty()) {
            val reasons = remember(state.reason) {
                state.reason.values.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(3)
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "当前暂无可申请周",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                reasons.forEach { reason ->
                    Text(
                        text = "· $reason",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
            return@PromotionCardSection
        }

        if (columns >= 2) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weeks.chunked(columns).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { (monday, ts) ->
                            PromotionWeekRow(
                                monday = monday,
                                selected = monday == selectedMonday,
                                onClick = { onAction(PromotionAction.SelectDate(ts)) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(columns - rowItems.size) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                weeks.forEach { (monday, ts) ->
                    PromotionWeekRow(
                        monday = monday,
                        selected = monday == selectedMonday,
                        onClick = { onAction(PromotionAction.SelectDate(ts)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

/**
 * 一周条带：周一至周日 7 天紧凑横排，窄屏（320dp）下日期保持单行等宽不折行。
 */
@Composable
private fun PromotionWeekRow(
    monday: LocalDate,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val weekdays = listOf("一", "二", "三", "四", "五", "六", "日")
    val bg by animateColorAsState(
        targetValue = if (selected) colors.primaryContainer else colors.surfaceContainerHighest.copy(alpha = 0.72f),
        animationSpec = tween(150),
        label = "promo_week_bg"
    )
    val labelFg = if (selected) colors.onPrimaryContainer.copy(alpha = 0.78f) else colors.onSurfaceVariant
    val dateFg = if (selected) colors.onPrimaryContainer else colors.textColor

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .background(bg)
            .border(
                width = if (selected) 1.dp else 0.dp,
                color = if (selected) colors.primary.copy(alpha = 0.55f) else Color.Transparent,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 7) {
            val d = monday.plus(i, DateTimeUnit.DAY)
            val weekend = i >= 5
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = weekdays[i],
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                    color = labelFg,
                    maxLines = 1,
                    softWrap = false
                )
                Text(
                    text = "${d.month.number}/${d.day}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp).tabularNumbers(),
                    color = dateFg,
                    fontWeight = if (selected || weekend) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * 申请表单：由「基本信息卡（修改提示 + 参与作品 + 响应式宣传图）」和「描述信息卡（3-Tab 无套娃富文本）」组成。
 */
@Composable
internal fun PromotionApplyFormSections(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    minEditorHeight: Dp,
    maxEditorHeight: Dp,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PromotionBasicInfoSection(state = state, onAction = onAction)
        PromotionDescriptionSection(
            state = state,
            onAction = onAction,
            minEditorHeight = minEditorHeight,
            maxEditorHeight = maxEditorHeight
        )
    }
}

/**
 * 基本信息卡：修改模式提示 + 参与作品搜索 + 响应式宣传图上传。
 */
@Composable
private fun PromotionBasicInfoSection(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit
) {
    val colors = LocalAppColors.current
    val busy = state.isUploading || state.isSubmitting

    PromotionCardSection(title = "基本信息") {
        if (state.editingApplicationId != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.warning.copy(alpha = 0.12f))
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "修改模式：保存后将覆盖原申请内容",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.warning,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    onClick = { onAction(PromotionAction.CancelModify) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text("取消修改", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 参与作品独占整行，避免内联搜索展开面板造成左右分栏高度失衡
        ModSearchSelectField(
            label = "参与作品",
            results = state.searchResults,
            isLoading = false,
            selected = listOfNotNull(state.selectedItem),
            onSearch = { onAction(PromotionAction.SearchItems(it)) },
            onSelect = { onAction(PromotionAction.SelectItem(it)) },
            onRemove = { onAction(PromotionAction.RemoveItem) },
            placeholder = "搜索 PE 作品名称",
            required = true,
            multiSelect = false
        )

        Spacer(Modifier.height(2.dp))

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FieldLabel(text = "宣传图", required = true)
            PromoImagePicker(
                image = state.promoImage,
                imageUrl = state.promoImageUrl,
                enabled = !busy,
                onSelect = { onAction(PromotionAction.SelectPromoImage(it)) },
                onRemove = { onAction(PromotionAction.RemovePromoImage) }
            )
        }
    }
}

/**
 * 描述信息卡：
 * - 头部「同步 PE 详情 / 模板」按可用宽度自动切换同行或换行；
 * - 三个描述字段通过分段 Tab 切换展示，全部 RichTextState 在顶层持有，切换零丢失且避免卡片套娃。
 */
@Composable
private fun PromotionDescriptionSection(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    minEditorHeight: Dp,
    maxEditorHeight: Dp
) {
    val colors = LocalAppColors.current
    val busy = state.isUploading || state.isSubmitting
    var selectedDescTab by remember { mutableStateOf(PromotionDescTab.ACTIVITY) }

    val activityState = rememberRichTextState()
    val featureState = rememberRichTextState()
    val updateState = rememberRichTextState()
    var isEchoReady by remember { mutableStateOf(false) }

    // 仅在首次回显或 syncEchoKey 递增时灌入 VM 内容；syncEchoKey > 0 时允许空串清空编辑器
    LaunchedEffect(state.syncEchoKey) {
        isEchoReady = false
        val forceSync = state.syncEchoKey > 0
        if (forceSync || state.activity.isNotEmpty()) {
            activityState.setHtml(state.activity)
            activityState.selection = TextRange(0)
        }
        if (forceSync || state.feature.isNotEmpty()) {
            featureState.setHtml(state.feature)
            featureState.selection = TextRange(0)
        }
        if (forceSync || state.update.isNotEmpty()) {
            updateState.setHtml(state.update)
            updateState.selection = TextRange(0)
        }
        isEchoReady = true
    }

    LaunchedEffect(activityState.annotatedString) {
        if (isEchoReady) onAction(PromotionAction.UpdateActivity(sanitizeDetailHtml(activityState.toHtml())))
    }
    LaunchedEffect(featureState.annotatedString) {
        if (isEchoReady) onAction(PromotionAction.UpdateFeature(sanitizeDetailHtml(featureState.toHtml())))
    }
    LaunchedEffect(updateState.annotatedString) {
        if (isEchoReady) onAction(PromotionAction.UpdateUpdate(sanitizeDetailHtml(updateState.toHtml())))
    }

    val hasActivity = activityState.annotatedString.text.isNotBlank() || state.activity.contains("<img")
    val hasFeature = featureState.annotatedString.text.isNotBlank() || state.feature.contains("<img")
    val hasUpdate = updateState.annotatedString.text.isNotBlank() || state.update.contains("<img")

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceContainerHigh
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val wideHeader = maxWidth >= 460.dp
                val actionsContent: @Composable () -> Unit = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilledTonalButton(
                            onClick = { onAction(PromotionAction.SyncFromPe) },
                            enabled = !busy && !state.isSyncing && state.selectedItem != null,
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            if (state.isSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = colors.primary,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Sync,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (state.isSyncing) "同步中" else "同步 PE 详情",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                        FilledTonalButton(
                            onClick = { onAction(PromotionAction.ShowTemplatePicker) },
                            enabled = !busy,
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            val tplLabel = if (state.templates.isNotEmpty()) {
                                "模板 (${state.templates.size})"
                            } else {
                                "模板"
                            }
                            Text(
                                text = tplLabel,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }
                    }
                }

                if (wideHeader) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "描述信息",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textColor
                            )
                            Text(
                                text = "可一键同步所选作品的 PE 详情或套用历史模板",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        actionsContent()
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "描述信息",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textColor
                            )
                            Text(
                                text = "可一键同步所选作品的 PE 详情或套用历史模板",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                        actionsContent()
                    }
                }
            }

            // 三个描述页签分段条，圆点指示已填写状态
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainerHighest)
                    .padding(3.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                PromotionDescTab.entries.forEach { tab ->
                    val selected = selectedDescTab == tab
                    val filled = when (tab) {
                        PromotionDescTab.ACTIVITY -> hasActivity
                        PromotionDescTab.FEATURE -> hasFeature
                        PromotionDescTab.UPDATE -> hasUpdate
                    }
                    val tabBg by animateColorAsState(
                        targetValue = if (selected) colors.surfaceContainerHigh else Color.Transparent,
                        animationSpec = tween(150),
                        label = "promo_desc_tab_bg"
                    )
                    val tabFg = if (selected) colors.textColor else colors.onSurfaceVariant

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(tabBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = { selectedDescTab = tab }
                            ),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (filled) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) colors.primary else colors.success)
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = tabFg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 复用 RichDetailForm（无套娃卡片模式），外部统一持有三个 RichTextState
            val (activeTitle, activeHtml, activeState, activeUpdate) = when (selectedDescTab) {
                PromotionDescTab.ACTIVITY -> Quad(
                    "活动信息",
                    state.activity,
                    activityState,
                    { v: String -> onAction(PromotionAction.UpdateActivity(v)) }
                )

                PromotionDescTab.FEATURE -> Quad(
                    "特性",
                    state.feature,
                    featureState,
                    { v: String -> onAction(PromotionAction.UpdateFeature(v)) }
                )

                PromotionDescTab.UPDATE -> Quad(
                    "更新内容",
                    state.update,
                    updateState,
                    { v: String -> onAction(PromotionAction.UpdateUpdate(v)) }
                )
            }

            RichDetailForm(
                title = activeTitle,
                html = activeHtml,
                echoKey = state.syncEchoKey,
                onHtmlChange = activeUpdate,
                showPreviewButton = false,
                embedInCard = false,
                showTitle = false,
                minEditorHeight = minEditorHeight,
                maxEditorHeight = maxEditorHeight,
                externalRichState = activeState,
                syncExternally = true
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

/**
 * 宣传图选择器：
 * - 窄于 460dp 时图片铺满宽度（940:450 比例），说明文字置于下方；
 * - 宽于或等于 460dp 时左侧预览图、右侧规格清单与更换/移除操作横向排布。
 */
@Composable
private fun PromoImagePicker(
    image: PlatformFile?,
    imageUrl: String,
    enabled: Boolean,
    onSelect: (PlatformFile) -> Unit,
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
                // 无法解码尺寸（iOS 降级），直接沿用原图
                onSelect(file)
            } else {
                pendingCrop = file to size
            }
        }
    }

    val displayUri = image?.path ?: imageUrl.ifBlank { null }

    val imageBox: @Composable (Modifier) -> Unit = { boxModifier ->
        Box(
            modifier = boxModifier
                .aspectRatio(PROMO_IMAGE_ASPECT)
                .clip(RoundedCornerShape(12.dp))
                .background(if (displayUri != null) colors.surfaceContainerHighest else colors.surfaceContainerLow)
                .border(
                    width = 1.dp,
                    color = colors.outlineVariant.copy(alpha = if (displayUri != null) 0.35f else 0.7f),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable(enabled = enabled) { launcher.launch() }
        ) {
            if (displayUri != null) {
                AsyncImage(
                    uri = displayUri,
                    state = rememberAsyncImageState(ComposableImageOptions { crossfade() }),
                    contentDescription = "宣传图预览",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (enabled) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.56f))
                            .clickable(onClick = onRemove),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "移除宣传图",
                            modifier = Modifier.size(15.dp),
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.52f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "点击更换",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(colors.primaryContainer.copy(alpha = 0.7f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Image,
                            contentDescription = "上传宣传图",
                            modifier = Modifier.size(18.dp),
                            tint = colors.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (enabled) "点击上传宣传图" else "暂不可上传",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val sideBySide = maxWidth >= 460.dp
        if (sideBySide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                imageBox(Modifier.widthIn(min = 240.dp, max = 330.dp).weight(1.1f))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "图片规范",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textColor
                    )
                    Text(
                        text = "· 推荐尺寸：940 × 450 px",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "· 支持格式：PNG / JPG / JPEG",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "· 文件大小：不超过 10 MB",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = "· 选图后自动进入比例裁剪",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                    if (enabled) {
                        Spacer(Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { launcher.launch() },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text(
                                    text = if (displayUri != null) "更换图片" else "选择图片",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (displayUri != null) {
                                TextButton(
                                    onClick = onRemove,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text(
                                        text = "移除",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.error
                                    )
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
                    text = "建议 940×450 · PNG / JPG / JPEG · ≤ 10MB（选图后可裁剪）",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }

    pendingCrop?.let { (file, size) ->
        ImageCropDialog(
            imageUri = file.path,
            origSize = size,
            aspectRatio = PROMO_IMAGE_ASPECT,
            onConfirm = { rect ->
                scope.launch {
                    val result = cropImageToRect(file, rect, 940, 450)
                    pendingCrop = null
                    if (result == null) {
                        snackbar.showSnackbar("裁剪失败，请重试")
                    } else {
                        onSelect(result.file)
                    }
                }
            },
            onDismiss = { pendingCrop = null }
        )
    }
}

/**
 * 底部固定提交操作栏：左侧展示当前校验进度提示，右侧放置主提交按钮。
 */
@Composable
internal fun PromotionSubmitBar(
    state: PromotionState,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    bottomInset: Dp = 0.dp,
    horizontalPadding: Dp = 16.dp,
    maxContentWidth: Dp = Dp.Unspecified
) {
    val colors = LocalAppColors.current
    val busy = state.isUploading || state.isSubmitting
    val ready = isPromotionFormReady(state)
    val hint = promotionSubmitHint(state)
    val hintColor = when {
        busy -> colors.primary
        ready && state.editingApplicationId != null -> colors.warning
        ready -> colors.success
        else -> colors.onSurfaceVariant
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
    ) {
        HorizontalDivider(thickness = 0.5.dp, color = colors.outlineVariant.copy(alpha = 0.65f))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = horizontalPadding, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (maxContentWidth != Dp.Unspecified) Modifier.widthIn(max = maxContentWidth) else Modifier),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (ready && !busy) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = hintColor,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = hint,
                        style = MaterialTheme.typography.labelMedium,
                        color = hintColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onSubmit,
                    enabled = !busy,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                    modifier = Modifier.height(42.dp).widthIn(min = 108.dp)
                ) {
                    if (busy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = colors.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(7.dp))
                    }
                    Text(
                        text = when {
                            state.isUploading -> "上传中"
                            state.isSubmitting -> "提交中"
                            state.editingApplicationId != null -> "保存修改"
                            else -> "提交申请"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.height(bottomInset))
    }
}

/**
 * 弹窗集合：在页面根部统一渲染，避免跨 Tab 切换或布局重排时丢失状态。
 */
@Composable
internal fun PromotionDialogs(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit
) {
    if (state.showSaveTemplateDialog) {
        SaveTemplateDialog(
            defaultName = state.saveTemplateName,
            onConfirm = { onAction(PromotionAction.SaveTemplate(it)) },
            onDismiss = { onAction(PromotionAction.DismissSaveTemplateDialog) }
        )
    }
    if (state.showTemplatePicker) {
        TemplatePickerDialog(
            templates = state.templates,
            onApply = { onAction(PromotionAction.ApplyTemplate(it)) },
            onDelete = { onAction(PromotionAction.DeleteTemplate(it)) },
            onDismiss = { onAction(PromotionAction.DismissTemplatePicker) }
        )
    }
}

/**
 * 提交成功后的保存模板询问框。
 */
@Composable
private fun SaveTemplateDialog(
    defaultName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    var name by remember(defaultName) { mutableStateOf(defaultName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("保存为模板") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "是否将本次提交的描述信息与宣传图保存为模板，供下次一键套用？",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("模板名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name.trim().ifBlank { defaultName }) }) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("不保存") }
        }
    )
}

/**
 * 模板选择框：展示历史模板（含宣传图缩略预览），支持应用或删除。
 */
@Composable
private fun TemplatePickerDialog(
    templates: List<PromotionTemplate>,
    onApply: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalAppColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("应用模板") },
        text = {
            if (templates.isEmpty()) {
                Text(
                    "暂无模板，提交一次申请后可选择保存为模板",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            } else {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    templates.forEach { t ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.surfaceContainerHighest)
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (t.promoImageUrl.isNotBlank()) {
                                AsyncImage(
                                    uri = t.promoImageUrl,
                                    state = rememberAsyncImageState(ComposableImageOptions { crossfade() }),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(48.dp)
                                        .aspectRatio(PROMO_IMAGE_ASPECT)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(colors.surfaceContainerHigh)
                                )
                            }
                            Text(
                                text = t.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textColor,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            TextButton(
                                onClick = { onApply(t.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) { Text("应用") }
                            IconButton(
                                onClick = { onDelete(t.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "删除",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("关闭") } }
    )
}

/**
 * 我的申请记录区块：支持 1 列或 2 列自适应排布，高亮当前正在修改的申请。
 */
@Composable
internal fun PromotionApplicationsSection(
    state: PromotionState,
    onAction: (PromotionAction) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 1,
    wrapInCard: Boolean = true
) {
    val colors = LocalAppColors.current
    val countLabel = if (state.userApplyCount > 0) "共 ${state.userApplyCount} 条" else null

    val content: @Composable () -> Unit = {
        if (state.userApplies.isEmpty()) {
            Text(
                text = "暂无申请记录",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (columns >= 2) {
                    state.userApplies.chunked(columns).forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEach { item ->
                                UserApplyCard(
                                    item = item,
                                    isEditing = state.editingApplicationId == item.applicationId,
                                    surfaceBackground = if (wrapInCard) colors.surfaceContainerHighest.copy(alpha = 0.65f) else colors.surfaceContainerHigh,
                                    onModify = { onAction(PromotionAction.StartModifyApply(item)) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(columns - rowItems.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                } else {
                    state.userApplies.forEach { item ->
                        UserApplyCard(
                            item = item,
                            isEditing = state.editingApplicationId == item.applicationId,
                            surfaceBackground = if (wrapInCard) colors.surfaceContainerHighest.copy(alpha = 0.65f) else colors.surfaceContainerHigh,
                            onModify = { onAction(PromotionAction.StartModifyApply(item)) }
                        )
                    }
                }

                if (state.userApplies.size < state.userApplyCount) {
                    FilledTonalButton(
                        onClick = { onAction(PromotionAction.LoadMoreUserApply) },
                        enabled = !state.isLoadingMoreUserApply,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (state.isLoadingMoreUserApply) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("加载中…")
                        } else {
                            Text("加载更多（${state.userApplies.size}/${state.userApplyCount}）")
                        }
                    }
                }
            }
        }
    }

    if (wrapInCard) {
        PromotionCardSection(
            title = "我的申请",
            trailingText = countLabel,
            modifier = modifier,
            content = content
        )
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            content()
        }
    }
}

/**
 * 申请记录卡片：含 940:450 宣传图缩略图、防挤压标题+状态标签、日期空值保护与编辑中态高亮。
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UserApplyCard(
    item: UserApplyItemVO,
    isEditing: Boolean,
    surfaceBackground: Color,
    onModify: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val editable = isEditablePromotionStatus(item.status)
    val bg = if (isEditing) colors.primaryContainer.copy(alpha = 0.35f) else surfaceBackground
    val border = if (isEditing) BorderStroke(1.dp, colors.primary.copy(alpha = 0.6f)) else null

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = border
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.itemName.ifBlank { item.itemId.ifBlank { "未命名作品" } },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                ApplyStatusChip(status = PromotionStatusEnum.fromValue(item.status, item.startTime))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.peChannel.isNotBlank()) {
                    AsyncImage(
                        uri = item.peChannel,
                        state = rememberAsyncImageState(ComposableImageOptions { crossfade() }),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(92.dp)
                            .aspectRatio(PROMO_IMAGE_ASPECT)
                            .clip(RoundedCornerShape(7.dp))
                            .background(colors.surfaceContainerHighest)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (item.positionName.isNotBlank()) {
                        Text(
                            text = PromotionPositionEnum.fromValue(item.positionName).label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (item.startTime > 0) {
                        Text(
                            text = "展示 ${item.startTime.toLong().toDateString()}",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 1
                        )
                    }
                    if (item.applyTime > 0) {
                        Text(
                            text = "申请 ${item.applyTime.toLong().toDateTimeString()}",
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = colors.onSurfaceVariant.copy(alpha = 0.72f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (editable) {
                    Box(
                        modifier = Modifier
                            .height(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isEditing) colors.primary else colors.secondaryContainer
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(),
                                onClick = onModify
                            )
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isEditing) "编辑中" else "修改",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isEditing) colors.onPrimary else colors.onSecondaryContainer,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * 审核状态标签：限定最大宽度与单行省略，避免超长文案挤压标题。
 */
@Composable
private fun ApplyStatusChip(status: PromotionStatusEnum) {
    val colors = LocalAppColors.current
    val color = when (status) {
        PromotionStatusEnum.SHOWING, PromotionStatusEnum.AUCTION_SUCCESS -> colors.success
        PromotionStatusEnum.REVIEWING, PromotionStatusEnum.REVIEWING_1, PromotionStatusEnum.REVIEWING_2,
        PromotionStatusEnum.PAYABLE, PromotionStatusEnum.READY, PromotionStatusEnum.TO_MODIFY -> colors.warning

        PromotionStatusEnum.REJECT, PromotionStatusEnum.AUCTION_FAIL, PromotionStatusEnum.PAY_OVERTIME,
        PromotionStatusEnum.AUTO_OFFLINE, PromotionStatusEnum.FORCE_OFFLINE, PromotionStatusEnum.CANCEL -> colors.danger

        else -> colors.info
    }
    Box(
        modifier = Modifier
            .widthIn(max = 128.dp)
            .background(color.copy(alpha = 0.12f), RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 2.5.dp)
    ) {
        Text(
            text = status.label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
