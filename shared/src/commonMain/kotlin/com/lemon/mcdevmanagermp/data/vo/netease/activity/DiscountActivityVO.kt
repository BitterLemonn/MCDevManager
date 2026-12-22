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
    val partition: List<DiscountActivityPartitionVO> = emptyList()
)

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
    @SerialName("rebate_discount_num")
    val rebateDiscountNum: Int = 0,
    @SerialName("rebate_max_num")
    val rebateMaxNum: Int = 0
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