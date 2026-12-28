package com.lemon.mcdevmanagermp.data.vo.netease.activity

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiscountCandidatesVO(
    val count: Int = 0,
    val items: List<DiscountCandidatesItemVO> = emptyList()
)

@Serializable
data class DiscountCandidatesItemVO(
    @SerialName("item_id")
    val itemId: String = "",
    @SerialName("item_name")
    val itemName: String = "",
    @SerialName("pri_type")
    val priType: Int = 0,
    @SerialName("sub_type")
    val subType: Int = 0,
    val price: Int = 0,
    @SerialName("price_type")
    val priceType: String = "",
    @SerialName("adv_obtain_num")
    val advObtainNum: Int = 0
)