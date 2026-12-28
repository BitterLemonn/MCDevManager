package com.lemon.mcdevmanagermp.data.vo.netease.activity

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import io.ktor.client.plugins.ResponseException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement

@Serializable
data class DiscountActivityVO(
    @SerialName("activity_id")
    val activityId: String = "",
    @SerialName("activity_name")
    val name: String = "",
    @SerialName("activity_type")
    val type: Int = 0,
    val status: String = "",
    @SerialName("switch")
    val switch: String = "",
    @SerialName("begin_at")
    val beginAt: Int = 0,
    @SerialName("end_at")
    val endAt: Int = 0,
    @SerialName("apply_end_at")
    val applyEndAt: Int = 0,
    @SerialName("create_time")
    val createTime: String = "",
    @SerialName("update_time")
    val updateTime: String = "",
    @SerialName("activity_description")
    val activityDescription: String = "",
    @SerialName("activity_instruction")
    val activityInstruction: String = "",
    @SerialName("activity_modules")
    val modules: List<DiscountActivityModuleVO> = emptyList(),
    @SerialName("activity_partition")
    val partition: List<DiscountActivityPartitionVO> = emptyList(),
    @SerialName("bundle_config")
    val bundleConfig: DiscountBundleConfigVO? = null,
    @SerialName("bundle_summary")
    val bundleSummary: DiscountBundleSummaryVO? = null,
    val bundles: List<DiscountBundleItemVO>? = null,
    @SerialName("flashsale_config")
    val flashsaleConfig: DiscountFlashSaleConfigVO? = null,
    @SerialName("flashsale_summary")
    val flashsaleSummary: DiscountFlashSaleSummaryVO? = null,
    val flashsales: List<DiscountFlashSaleItemVO>? = null
) {
    /** 当前活动是否启用特惠节合辑板块 */
    val hasBundleSection: Boolean
        get() = bundleConfig != null && bundleSummary != null && bundles != null

    /** 当前活动是否启用特惠节秒杀板块 */
    val hasFlashSaleSection: Boolean
        get() = flashsaleConfig != null && flashsaleSummary != null && flashsales != null

    /** 展示用开始时间（Unix 秒）：特卖活动（activity_type == 1）于当日 10:00:00 开启 */
    val displayBeginAt: Long
        get() = if (beginAt <= 0) 0L else if (type == 1) beginAt.toLong() + 36_000L else beginAt.toLong()

    /** 展示用结束时间（Unix 秒）：含当日 23:59:59 */
    val displayEndAt: Long
        get() = if (endAt > 0) endAt.toLong() - 1L else 0L

    /** 展示用报名截止时间（Unix 秒）：含当日 23:59:59 */
    val displayApplyEndAt: Long
        get() = if (applyEndAt > 0) applyEndAt.toLong() - 1L else 0L
}

@Serializable
data class DiscountActivityModuleVO(
    @SerialName("item_pri_type_list")
    val itemPriTypeList: List<Int> = emptyList(),
    @SerialName("max_discount")
    val maxDiscount: Int = 0,
    @SerialName("min_diamond")
    val minDiamond: Int = 0,
    @SerialName("min_discount")
    val minDiscount: Int = 0,
    @SerialName("module_id")
    val moduleId: String = "",
    @SerialName("module_name")
    val moduleName: String = "",
    @SerialName("price_update_limit_day")
    val priceUpdateLimitDay: Int = 0,
    @SerialName("price_update_min_rate")
    val priceUpdateMinRate: Double = 0.0,
    @SerialName("rebate_discount_num")
    val rebateDiscountNum: Int = 0,
    @SerialName("rebate_max_num")
    val rebateMaxNum: Int = 0,
    @SerialName("min_item_first_online_time")
    val minItemFirstOnlineTime: Long = 0,
    @SerialName("max_item_first_online_time")
    val maxItemFirstOnlineTime: Long = 0
)

@Serializable
data class DiscountActivityPartitionVO(
    @SerialName("item_pri_type_list")
    val itemPriTypeList: List<Int> = emptyList(),
    @SerialName("partition_id")
    val partitionId: String = "",
    @SerialName("partition_name")
    val partitionName: String = "",
    @SerialName("partition_rule")
    val partitionRule: String = ""
)

// ==================== 特惠节合辑 ====================

@Serializable
data class DiscountBundleConfigVO(
    val enabled: Boolean = false,
    @SerialName("apply_begin_at")
    val applyBeginAt: Long = 0,
    @SerialName("apply_end_at")
    val applyEndAt: Long = 0,
    @SerialName("discount_min")
    val discountMin: Int = 1,
    @SerialName("discount_max")
    val discountMax: Int = 99,
    @SerialName("min_diamond")
    val minDiamond: Int = 0,
    @SerialName("pri_type_limit")
    val priTypeLimit: List<Int> = emptyList(),
    @SerialName("first_online_begin")
    val firstOnlineBegin: Long = 0,
    @SerialName("first_online_end")
    val firstOnlineEnd: Long = 0,
    @SerialName("title_suffix")
    val titleSuffix: String = "",
    val instruction: String = ""
)

@Serializable
data class DiscountBundleSummaryVO(
    @SerialName("status_label")
    val statusLabel: String = "",
    @SerialName("reviewing_count")
    val reviewingCount: Int = 0,
    @SerialName("approved_count")
    val approvedCount: Int = 0,
    @SerialName("remaining_quota")
    val remainingQuota: Int = 0,
    @SerialName("can_create")
    val canCreate: Boolean = false,
    val reason: String = ""
)

@Serializable
data class DiscountBundleItemVO(
    @SerialName("bundle_id")
    val bundleId: String = "",
    val title: String = "",
    @SerialName("title_prefix")
    val titlePrefix: String = "",
    @SerialName("mod_count")
    val modCount: Int = 0,
    val discount: Int = 0,
    @SerialName("original_price")
    val originalPrice: Int? = null,
    @SerialName("mod_discounted_total")
    val modDiscountedTotal: Int? = null,
    @SerialName("final_price")
    val finalPrice: Int? = null,
    val status: String = "",
    @SerialName("status_label")
    val statusLabel: String = "",
    @SerialName("reject_reason")
    val rejectReason: String = ""
)

@Serializable
data class DiscountBundleDetailVO(
    @SerialName("bundle_id")
    val bundleId: String = "",
    val status: String = "",
    @SerialName("status_label")
    val statusLabel: String = "",
    val title: String = "",
    @SerialName("title_prefix")
    val titlePrefix: String = "",
    val discount: Int = 0,
    @SerialName("short_intro")
    val shortIntro: String = "",
    @SerialName("long_intro")
    val longIntro: String = "",
    val cover: String = "",
    @SerialName("original_price")
    val originalPrice: Int? = null,
    @SerialName("mod_discounted_total")
    val modDiscountedTotal: Int? = null,
    @SerialName("final_price")
    val finalPrice: Int? = null,
    @SerialName("reject_reason")
    val rejectReason: String = "",
    val mods: List<DiscountBundleModVO> = emptyList()
)

@Serializable
data class DiscountBundleModVO(
    @SerialName("item_id")
    val itemId: String = "",
    @SerialName("item_name")
    val itemName: String = "",
    @SerialName("pri_type")
    val priType: Int = 0,
    val price: Int = 0,
    @SerialName("ori_price")
    val oriPrice: Int? = null,
    @SerialName("first_online_time")
    val firstOnlineTime: String = "",
    @SerialName("mod_discount")
    val modDiscount: Int? = null,
    @SerialName("mod_discounted_price")
    val modDiscountedPrice: Int? = null,
    val status: String? = null,
    @SerialName("status_label")
    val statusLabel: String = ""
)

@Serializable
data class DiscountBundleCandidatesVO(
    val count: Int = 0,
    val items: List<DiscountBundleModVO> = emptyList()
)

@Serializable
data class DiscountBundlePricePreviewVO(
    @SerialName("original_price")
    val originalPrice: Int = 0,
    @SerialName("mod_discounted_total")
    val modDiscountedTotal: Int = 0,
    @SerialName("final_price")
    val finalPrice: Int = 0,
    @SerialName("below_min_diamond")
    val belowMinDiamond: Boolean = false
)

@Serializable
data class DiscountBundleSaveResultVO(
    @SerialName("bundle_id")
    val bundleId: String = ""
)

// ==================== 特惠节秒杀 ====================

@Serializable
data class DiscountFlashSaleConfigVO(
    val enabled: Boolean = false,
    @SerialName("apply_begin_at")
    val applyBeginAt: Long = 0,
    @SerialName("apply_end_at")
    val applyEndAt: Long = 0,
    @SerialName("developer_quota")
    val developerQuota: Int = 0,
    val instruction: String = ""
)

@Serializable
data class DiscountFlashSaleSummaryVO(
    @SerialName("reviewing_count")
    val reviewingCount: Int = 0,
    @SerialName("approved_count")
    val approvedCount: Int = 0,
    @SerialName("remaining_quota")
    val remainingQuota: Int = 0,
    @SerialName("can_apply")
    val canApply: Boolean = false,
    val reason: String = ""
)

@Serializable
data class DiscountFlashSaleItemVO(
    @SerialName("flashsale_id")
    val flashsaleId: String = "",
    @SerialName("item_id")
    val itemId: String = "",
    @SerialName("item_name")
    val itemName: String = "",
    @SerialName("flashsale_price")
    val flashsalePrice: Int = 100,
    @SerialName("flashsale_num")
    val flashsaleNum: Int = 0,
    @SerialName("expect_date")
    val expectDate: String = "",
    @SerialName("sale_date")
    val saleDate: String = "",
    val status: String = "",
    @SerialName("status_label")
    val statusLabel: String = "",
    @SerialName("reject_reason")
    val rejectReason: String = ""
)

/**
 * 容错解析当前折扣特卖数据：当响应体为 null、空对象 {}、空数组 []、空字符串
 * 或缺少有效活动标识时返回 null，表示当前无进行中的折扣特卖。
 */
internal fun parseDiscountActivity(data: JsonElement?): DiscountActivityVO? = when (data) {
    null, is JsonNull -> null
    is JsonObject -> {
        if (data.isEmpty()) {
            null
        } else {
            JSONConverter.decodeFromJsonElement<DiscountActivityVO>(data)
                .takeIf { it.activityId.isNotBlank() || it.name.isNotBlank() }
        }
    }

    is JsonArray -> data.firstOrNull()?.let { parseDiscountActivity(it) }
    is JsonPrimitive -> null
}

/**
 * 判断获取当前折扣特卖的失败结果是否属于“无进行中活动”的空数据场景（如 HTTP 404 或明确的无活动业务提示）。
 */
internal fun isNoDiscountActivityError(message: String, cause: Exception? = null): Boolean {
    if (cause is ResponseException && cause.response.status.value == 404) return true
    if (cause != null) return false
    val normalized = message.trim().lowercase()
    if (normalized.isEmpty()) return false
    return normalized.contains("not found") ||
        normalized.contains("not_found") ||
        normalized.contains("no_data") ||
        normalized.contains("no discount") ||
        normalized.contains("暂无") ||
        normalized.contains("不存在") ||
        normalized.contains("无进行中") ||
        normalized.contains("没有进行中") ||
        normalized.contains("没有正在进行") ||
        normalized.contains("无活动")
}