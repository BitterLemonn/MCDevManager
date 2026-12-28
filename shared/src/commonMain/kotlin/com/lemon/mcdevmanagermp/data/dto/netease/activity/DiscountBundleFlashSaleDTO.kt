package com.lemon.mcdevmanagermp.data.dto.netease.activity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 创建/更新特惠节合辑请求体。
 * 与官方前端一致：未填写的文本/折扣及未新上传封面时传 null，
 * 搭配 JSONConverter(explicitNulls = false) 省略未变更字段。
 */
@Serializable
data class SaveDiscountBundleDTO(
    @SerialName("title_prefix")
    val titlePrefix: String? = null,
    val discount: Int? = null,
    @SerialName("short_intro")
    val shortIntro: String? = null,
    @SerialName("long_intro")
    val longIntro: String? = null,
    val mods: List<String> = emptyList(),
    val cover: FileInfoDTO? = null
)

/**
 * 合辑价格试算请求体。
 */
@Serializable
data class DiscountBundlePricePreviewDTO(
    val mods: List<String>,
    val discount: Int
)

/**
 * 创建/编辑重提特惠节秒杀报名请求体。
 */
@Serializable
data class SaveDiscountFlashSaleDTO(
    @SerialName("item_id")
    val itemId: String,
    @SerialName("flashsale_num")
    val flashsaleNum: Int,
    @SerialName("expect_date")
    val expectDate: String
)
