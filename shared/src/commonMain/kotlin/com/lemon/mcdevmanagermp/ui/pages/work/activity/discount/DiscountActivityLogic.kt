package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount

import com.lemon.mcdevmanagermp.data.consts.enums.PE_PREREQUISITE_LABEL
import com.lemon.mcdevmanagermp.data.consts.enums.PE_PREREQUISITE_PRI_TYPE
import com.lemon.mcdevmanagermp.data.consts.enums.PePriTypeEnum
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityModuleVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityPartitionVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleConfigVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleModVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleConfigVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleSummaryVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailVO
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

/** 折扣特卖顶层玩法页签（按活动下发的配置动态裁剪）。 */
enum class DiscountPlayTab(val label: String) {
    SINGLE("单品折扣"),
    BUNDLE("特惠节合辑"),
    FLASHSALE("特惠节秒杀")
}

internal const val BUNDLE_MIN_MODS = 3
internal const val BUNDLE_MAX_MODS = 15
internal const val BUNDLE_MAX_FULL_TITLE = 20
internal const val BUNDLE_MAX_PREFIX = 8
internal const val BUNDLE_SHORT_INTRO_MIN = 15
internal const val BUNDLE_SHORT_INTRO_MAX = 100
internal const val BUNDLE_LONG_INTRO_MIN = 15
internal const val BUNDLE_LONG_INTRO_MAX = 800

internal const val FLASHSALE_FIXED_PRICE = 100
internal const val FLASHSALE_NUM_MIN = 1000
internal const val FLASHSALE_NUM_MAX = 10000
internal const val FLASHSALE_NUM_STEP = 1000

internal const val SINGLE_MAX_SUBMIT_COUNT = 10
internal const val DISCOUNT_PAGE_SIZE = 50

private val SHANGHAI_ZONE = TimeZone.of("Asia/Shanghai")
private val HTML_TAG_REGEX = Regex("<[a-zA-Z][^>]*>")

/** 当前活动可用的玩法页签顺序：若包含合辑或秒杀，单品折扣与新玩法共同呈现。 */
internal fun availablePlayTabs(activity: DiscountActivityVO?): List<DiscountPlayTab> {
    if (activity == null) return listOf(DiscountPlayTab.SINGLE)
    val tabs = mutableListOf<DiscountPlayTab>()
    if (activity.hasBundleSection) tabs.add(DiscountPlayTab.BUNDLE)
    if (activity.hasFlashSaleSection) tabs.add(DiscountPlayTab.FLASHSALE)
    if (activity.modules.isNotEmpty() || tabs.isEmpty()) tabs.add(DiscountPlayTab.SINGLE)
    return tabs
}

/** 折扣特卖类型标题文案。 */
internal fun discountActivityTypeTitle(activityType: Int): String = when (activityType) {
    0 -> "折扣专题"
    1 -> "特卖活动"
    2 -> "满减特卖"
    else -> "折扣特卖"
}

/** 将 PE pri_type 编码列表映射为中文名称。 */
internal fun formatPriTypeNames(priTypes: List<Int>): String {
    if (priTypes.isEmpty()) return "不限"
    return priTypes.map { priTypeLabel(it) }.distinct().joinToString("、")
}

/** 单个 PE 资源类别中文名。 */
internal fun priTypeLabel(priType: Int): String = when (priType) {
    1 -> "游戏地图"
    2 -> "功能玩法"
    3 -> "材质光影"
    PE_PREREQUISITE_PRI_TYPE -> PE_PREREQUISITE_LABEL
    else -> PePriTypeEnum.fromValue(priType.toString())?.label ?: "类型 $priType"
}

/** 格式化活动时间（Asia/Shanghai）。 */
internal fun formatDiscountTimestamp(epochSec: Long, includeTime: Boolean): String {
    if (epochSec <= 0L) return ""
    val dt = Instant.fromEpochSeconds(epochSec).toLocalDateTime(SHANGHAI_ZONE)
    val y = dt.year.toString().padStart(4, '0')
    val m = dt.month.number.toString().padStart(2, '0')
    val d = dt.day.toString().padStart(2, '0')
    if (!includeTime) return "$y-$m-$d"
    val hh = dt.hour.toString().padStart(2, '0')
    val mm = dt.minute.toString().padStart(2, '0')
    val ss = dt.second.toString().padStart(2, '0')
    return "$y-$m-$d $hh:$mm:$ss"
}

/** 格式化到分钟（用于秒杀征集起止时间提示）。 */
internal fun formatDiscountDateTimeMinute(epochSec: Long): String {
    if (epochSec <= 0L) return ""
    val dt = Instant.fromEpochSeconds(epochSec).toLocalDateTime(SHANGHAI_ZONE)
    val y = dt.year.toString().padStart(4, '0')
    val m = dt.month.number.toString().padStart(2, '0')
    val d = dt.day.toString().padStart(2, '0')
    val hh = dt.hour.toString().padStart(2, '0')
    val mm = dt.minute.toString().padStart(2, '0')
    return "$y-$m-$d $hh:$mm"
}

/** 格式化活动起止时间文本。 */
internal fun formatDiscountActivityRange(activity: DiscountActivityVO): String {
    if (activity.beginAt <= 0 && activity.endAt <= 0) return ""
    val begin = if (activity.displayBeginAt > 0) {
        formatDiscountTimestamp(activity.displayBeginAt, includeTime = activity.type == 1)
    } else {
        "未知"
    }
    val end = if (activity.displayEndAt > 0) {
        formatDiscountTimestamp(activity.displayEndAt, includeTime = true)
    } else {
        "未知"
    }
    return "$begin 至 $end"
}

/** 过滤无意义的描述占位符（例如服务端仅填 "/"）。 */
internal fun meaningfulActivityHtml(raw: String): String {
    val trimmed = raw.trim()
    return if (trimmed.isEmpty() || trimmed == "/") "" else trimmed
}

/** 单品折扣赛道活动标准条列（与官网规则一致）。 */
internal fun buildModuleStandardRules(
    activityType: Int,
    module: DiscountActivityModuleVO
): List<String> {
    val rules = mutableListOf<String>()
    if (module.itemPriTypeList.isNotEmpty()) {
        rules.add("参与模组类型：${formatPriTypeNames(module.itemPriTypeList)}")
    }
    if (activityType == 2 && module.rebateMaxNum > 0) {
        rules.add("满减规则：参加活动后满 ${module.rebateMaxNum} 减 ${module.rebateDiscountNum}")
    }
    if (module.minDiscount > 0 || module.maxDiscount > 0) {
        rules.add("折扣范围：${module.minDiscount}% ~ ${module.maxDiscount}%")
    }
    if (activityType == 2 && module.priceUpdateLimitDay > 0) {
        rules.add("价保要求：活动结束后 ${module.priceUpdateLimitDay} 天内，折后价不得低于活动折后价")
    }
    if (module.minDiamond > 0) {
        rules.add("折后最低价：${module.minDiamond} 钻石")
    }
    if (module.minItemFirstOnlineTime > 0 && module.maxItemFirstOnlineTime > 0) {
        val start = formatDiscountTimestamp(module.minItemFirstOnlineTime, includeTime = false)
        val end = formatDiscountTimestamp(module.maxItemFirstOnlineTime, includeTime = false)
        rules.add("首次上架区间：$start 至 $end")
    }
    return rules
}

// ==================== 单品折扣状态判断 ====================

internal fun isSingleItemReviewing(status: String): Boolean = status == "reviewing"

internal fun isSingleItemAccepted(status: String): Boolean =
    status == "accept" || status == "approved"

internal fun resolveSingleItemPartitionName(
    item: DiscountItemVO,
    partitions: List<DiscountActivityPartitionVO>
): String {
    val matched = partitions.find { it.partitionId == item.discountActivityPartitionId }
    return matched?.partitionName?.takeIf { it.isNotBlank() } ?: "默认分区"
}

internal fun resolveSingleItemPartitionStatusLabel(
    item: DiscountItemVO,
    partitions: List<DiscountActivityPartitionVO>
): String {
    val hasPartition = partitions.any { it.partitionId == item.discountActivityPartitionId }
    val raw = if (hasPartition) item.discountActivityPartitionStatus else item.discountActivityStatus
    return when (raw) {
        "reviewing" -> "待审核"
        "accept", "approved" -> "已通过"
        "reject", "rejected", "init" -> "未通过"
        else -> raw.ifBlank { "未知" }
    }
}

// ==================== 特惠节合辑校验与计算 ====================

/** 计算合辑自定义前缀最大字数（1~8，且前缀+后缀总长不超过 20）。 */
internal fun calcBundleMaxPrefix(titleSuffix: String): Int {
    val remain = BUNDLE_MAX_FULL_TITLE - titleSuffix.length
    if (remain <= 0) return 0
    return remain.coerceIn(1, BUNDLE_MAX_PREFIX)
}

/** 校验纯文本简介：检查是否含 HTML 标签或超出/不足字数。 */
internal fun validateBundleIntro(
    text: String,
    minLen: Int,
    maxLen: Int,
    fieldLabel: String,
    required: Boolean
): String? {
    if (text.isEmpty()) {
        return if (required) "${fieldLabel}需为 ${minLen}~${maxLen} 字纯文本" else null
    }
    if (HTML_TAG_REGEX.containsMatchIn(text)) {
        return "${fieldLabel}需为纯文本，不能包含 HTML 标签"
    }
    if (text.length < minLen || text.length > maxLen) {
        return "${fieldLabel}需为 ${minLen}~${maxLen} 字纯文本（当前 ${text.length} 字）"
    }
    return null
}

/** 校验合辑内模组资格（重复、未上架、价格、类别、首次上架区间）。 */
internal fun validateBundleModsEligibility(
    mods: List<DiscountBundleModVO>,
    config: DiscountBundleConfigVO?,
    fallbackModule: DiscountActivityModuleVO?
): List<String> {
    val issues = mutableListOf<String>()
    val seen = mutableSetOf<String>()
    var hasDup = false
    for (m in mods) {
        if (!seen.add(m.itemId)) hasDup = true
    }
    if (hasDup) issues.add("合辑内存在重复模组")

    val allowedPriTypes = config?.priTypeLimit?.takeIf { it.isNotEmpty() }
        ?: fallbackModule?.itemPriTypeList.orEmpty()
    val onlineBegin = config?.firstOnlineBegin?.takeIf { it > 0 }
        ?: fallbackModule?.minItemFirstOnlineTime ?: 0L
    val onlineEnd = config?.firstOnlineEnd?.takeIf { it > 0 }
        ?: fallbackModule?.maxItemFirstOnlineTime ?: 0L

    for (m in mods) {
        val label = m.itemName.ifBlank { m.itemId }
        val status = m.status
        if (status != null) {
            if (status.isEmpty()) {
                issues.add("模组「$label」不存在或不属于当前开发者")
                continue
            }
            if (status != "online") {
                issues.add("模组「$label」未上架，不能参与合辑")
                continue
            }
        }
        if (m.price <= 0) {
            issues.add("模组「$label」价格无效，不能参与合辑")
            continue
        }
        if (allowedPriTypes.isNotEmpty() && m.priType !in allowedPriTypes) {
            issues.add("模组「$label」资源类型不在活动范围内")
            continue
        }
        if (onlineBegin > 0L || onlineEnd > 0L) {
            val ms = parseIsoTimeToEpochSec(m.firstOnlineTime)
            val invalid = ms == null ||
                (onlineBegin > 0L && ms < onlineBegin) ||
                (onlineEnd > 0L && ms > onlineEnd)
            if (invalid) {
                issues.add("模组「$label」首次上架时间不在活动范围内")
            }
        }
    }
    return issues
}

internal fun parseIsoTimeToEpochSec(raw: String): Long? {
    val s = raw.trim()
    if (s.isEmpty()) return null
    runCatching { return Instant.parse(s).epochSeconds }
    runCatching { return LocalDateTime.parse(s).toInstant(SHANGHAI_ZONE).epochSeconds }
    runCatching {
        val d = LocalDate.parse(s)
        return LocalDateTime(d.year, d.month, d.day, 0, 0).toInstant(SHANGHAI_ZONE).epochSeconds
    }
    return null
}

/** 校验合辑草稿保存（允许少于 3 个模组、简介可空，但已填内容须合法）。 */
internal fun validateBundleDraft(
    titlePrefix: String,
    titleSuffix: String,
    discount: Int?,
    discountMin: Int,
    discountMax: Int,
    shortIntro: String,
    longIntro: String
): String? {
    val maxPrefix = calcBundleMaxPrefix(titleSuffix)
    if (titlePrefix.trim().isEmpty()) return "请输入合辑名称（1~${maxPrefix}字）"
    if (titlePrefix.length > BUNDLE_MAX_PREFIX) return "合辑名称需为 1~${BUNDLE_MAX_PREFIX} 字"
    if ((titlePrefix + titleSuffix).length > BUNDLE_MAX_FULL_TITLE) return "完整标题需不超过 $BUNDLE_MAX_FULL_TITLE 字"
    if (discount != null && (discount < discountMin || discount > discountMax)) {
        return "合辑折扣需在 $discountMin% ~ $discountMax% 之间"
    }
    validateBundleIntro(
        shortIntro, BUNDLE_SHORT_INTRO_MIN, BUNDLE_SHORT_INTRO_MAX, "作品介绍-短文本", required = false
    )?.let { return it }
    validateBundleIntro(
        longIntro, BUNDLE_LONG_INTRO_MIN, BUNDLE_LONG_INTRO_MAX, "作品介绍-长文本", required = false
    )?.let { return it }
    return null
}

/** 校验合辑提交审核（全字段必填 + 模组 3~15 + 封面 + 折扣 + 价格试算达标）。 */
internal fun validateBundleForSubmit(
    titlePrefix: String,
    titleSuffix: String,
    mods: List<DiscountBundleModVO>,
    discount: Int?,
    config: DiscountBundleConfigVO?,
    fallbackModule: DiscountActivityModuleVO?,
    shortIntro: String,
    longIntro: String,
    hasCover: Boolean,
    preview: DiscountBundlePricePreviewVO?
): String? {
    val discountMin = (config?.discountMin ?: 1).coerceIn(1, 99)
    val discountMax = (config?.discountMax ?: 99).coerceIn(discountMin, 99)
    validateBundleDraft(
        titlePrefix = titlePrefix,
        titleSuffix = titleSuffix,
        discount = discount,
        discountMin = discountMin,
        discountMax = discountMax,
        shortIntro = shortIntro,
        longIntro = longIntro
    )?.let { return it }

    if (mods.size !in BUNDLE_MIN_MODS..BUNDLE_MAX_MODS) {
        return "合辑模组数量需为 ${BUNDLE_MIN_MODS}~${BUNDLE_MAX_MODS} 个"
    }
    val modIssues = validateBundleModsEligibility(mods, config, fallbackModule)
    if (modIssues.isNotEmpty()) return modIssues.first()

    validateBundleIntro(
        shortIntro, BUNDLE_SHORT_INTRO_MIN, BUNDLE_SHORT_INTRO_MAX, "作品介绍-短文本", required = true
    )?.let { return it }
    validateBundleIntro(
        longIntro, BUNDLE_LONG_INTRO_MIN, BUNDLE_LONG_INTRO_MAX, "作品介绍-长文本", required = true
    )?.let { return it }

    if (!hasCover) return "请上传合辑宣传图片（940×450）"
    if (discount == null) return "请设置合辑折扣（$discountMin% ~ $discountMax%）"
    if (preview?.belowMinDiamond == true) {
        val minDiamond = config?.minDiamond ?: 0
        return "当前合辑折后总价低于本期最低钻石数 $minDiamond，请调整模组或折扣"
    }
    return null
}

/** 计算合辑中单款模组的活动期间折后价展示文案。 */
internal fun formatBundleModDiscountedPrice(mod: DiscountBundleModVO): String {
    mod.modDiscountedPrice?.let { return "$it 钻石" }
    val d = mod.modDiscount ?: return "-"
    return "${mod.price * d / 100} 钻石"
}

/** 格式化单款模组的活动期间折扣展示。 */
internal fun formatBundleModDiscount(modDiscount: Int?): String = when {
    modDiscount == null -> "-"
    modDiscount == 100 -> "无"
    else -> "$modDiscount%"
}

// ==================== 特惠节秒杀校验与格式化 ====================

/** "YYYYMMDD" → "YYYY-MM-DD"。 */
internal fun formatYmdCompact(raw: String): String {
    val s = raw.trim()
    return if (s.length == 8 && s.all { it.isDigit() }) {
        "${s.substring(0, 4)}-${s.substring(4, 6)}-${s.substring(6, 8)}"
    } else {
        s.ifBlank { "-" }
    }
}

/** "YYYYMMDD" → LocalDate。 */
internal fun parseYmdCompact(raw: String): LocalDate? {
    val s = raw.trim()
    if (s.length != 8 || !s.all { it.isDigit() }) return null
    return runCatching {
        LocalDate(
            year = s.substring(0, 4).toInt(),
            month = s.substring(4, 6).toInt(),
            day = s.substring(6, 8).toInt()
        )
    }.getOrNull()
}

/** LocalDate → "YYYYMMDD"。 */
internal fun localDateToYmdCompact(date: LocalDate): String =
    date.year.toString().padStart(4, '0') +
        date.month.number.toString().padStart(2, '0') +
        date.day.toString().padStart(2, '0')

/** Unix 秒 → Asia/Shanghai LocalDate。 */
internal fun epochSecToLocalDate(epochSec: Long): LocalDate? {
    if (epochSec <= 0L) return null
    return runCatching {
        Instant.fromEpochSeconds(epochSec).toLocalDateTime(SHANGHAI_ZONE).date
    }.getOrNull()
}

/** 校验秒杀份数：1000~10000 且为 1000 的整数倍。 */
internal fun isValidFlashSaleNum(num: Int): Boolean =
    num in FLASHSALE_NUM_MIN..FLASHSALE_NUM_MAX && num % FLASHSALE_NUM_STEP == 0

/** 校验秒杀期望日期是否落在活动起止日期内。 */
internal fun isFlashSaleDateInRange(
    expectDateYmd: String,
    beginAt: Long,
    endAt: Long
): Boolean {
    val target = parseYmdCompact(expectDateYmd) ?: return false
    val start = epochSecToLocalDate(beginAt)
    val end = epochSecToLocalDate(if (endAt > 0L) endAt - 1L else 0L)
    if (start != null && target < start) return false
    if (end != null && target > end) return false
    return true
}

/** 校验模组是否符合秒杀报名条件（本人、已上架、钻石付费且价格 > 100）。 */
internal fun validateFlashSaleCandidate(
    detail: ResourceDetailVO,
    currentUserId: String
): String? {
    val itemUserId = detail.userId?.trim().orEmpty()
    if (itemUserId.isNotEmpty() && currentUserId.isNotBlank() && itemUserId != currentUserId) {
        return "仅本人模组可申请秒杀"
    }
    if (detail.itemRealStatus != 1) {
        return "该模组未上架，无法申请秒杀"
    }
    if (detail.priceType != "diamond" || detail.price <= FLASHSALE_FIXED_PRICE) {
        return "仅钻石付费且价格大于 $FLASHSALE_FIXED_PRICE 钻石的模组可申请秒杀"
    }
    return null
}

/** 查找同模组本期是否已有其他秒杀报名记录（编辑重提时排除自身）。 */
internal fun findDuplicateFlashSale(
    records: List<DiscountFlashSaleItemVO>,
    itemId: String,
    editingFlashSaleId: String?
): DiscountFlashSaleItemVO? {
    if (itemId.isBlank()) return null
    return records.find { it.itemId == itemId && it.flashsaleId != editingFlashSaleId }
}

/** 重复报名提示语（与官网一致）。 */
internal fun flashSaleDuplicateTip(record: DiscountFlashSaleItemVO): String = when (record.status) {
    "withdrawn" -> "该模组已有可重提的报名记录，请使用该记录的「编辑重提」入口"
    "rejected" -> "已拒绝为终态，同一模组本期不可再次报名，请选择其他模组"
    else -> "同一模组本期仅可报名一次，请选择其他模组"
}

/** 格式化秒杀不可报名原因（若为时间外，拼接征集起止时间）。 */
internal fun formatFlashSaleUnavailableReason(
    summary: DiscountFlashSaleSummaryVO,
    config: DiscountFlashSaleConfigVO
): String {
    val reason = summary.reason
    if (reason != "当前不在报名时间内") return reason
    val begin = formatDiscountDateTimeMinute(config.applyBeginAt)
    val end = formatDiscountDateTimeMinute(config.applyEndAt)
    return if (begin.isNotEmpty() && end.isNotEmpty()) {
        "$reason（本期征集时间：$begin ~ $end）"
    } else {
        reason
    }
}
