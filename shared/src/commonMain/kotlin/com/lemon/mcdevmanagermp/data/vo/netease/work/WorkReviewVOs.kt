package com.lemon.mcdevmanagermp.data.vo.netease.work

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 提交审核响应
 */
@Serializable
data class ReviewApplyResultVO(
    @SerialName("need_check_apply")
    val needCheckApply: Boolean = false,
    @SerialName("queue_length")
    val queueLength: Int = 0
)

/**
 * 审核反馈响应
 */
@Serializable
data class ReviewFeedbackVO(
    val feedback: String = "",
    @SerialName("op_time")
    val opTime: String = "",
    @SerialName("rich_feedback")
    val richFeedback: String = ""
)

/**
 * 单个提审额度池（皮肤类 / 非皮肤类）的月度首次提审配额信息。
 * 对应 GET items/submission-quota?category=<category> 返回的 quota_list 项。
 */
@Serializable
data class SubmissionQuotaItemVO(
    val platform: String = "",
    val pool: String = "",
    val used: Int = 0,
    val limit: Int = 0
) {
    /** 服务端约定 limit <= 0（通常为 0）表示不限制额度 */
    val isUnlimited: Boolean get() = limit <= 0

    /** 剩余可用次数（不限制时为 null） */
    val remaining: Int? get() = if (isUnlimited) null else (limit - used).coerceAtLeast(0)

    /** 是否已达当月首次提审上限 */
    val isExhausted: Boolean get() = !isUnlimited && used >= limit

    /** 额度池展示名称，与开发者平台保持一致 */
    val poolLabel: String
        get() = when (pool) {
            POOL_SKIN -> "皮肤类"
            POOL_NON_SKIN -> "非皮肤类"
            else -> pool
        }

    /** 紧凑池简称，适用于窄屏顶栏展示 */
    val shortPoolLabel: String
        get() = when (pool) {
            POOL_SKIN -> "皮肤"
            POOL_NON_SKIN -> "非皮肤"
            else -> pool
        }

    /** 额度展示文案（limit == 0 时显示「不限制」） */
    val quotaText: String
        get() = if (isUnlimited) "不限制" else "已用 $used / 上限 $limit"

    /** 紧凑比例文案（limit == 0 时显示「不限」） */
    val compactQuotaText: String
        get() = if (isUnlimited) "不限" else "$used/$limit"

    companion object {
        const val POOL_SKIN = "skin"
        const val POOL_NON_SKIN = "non_skin"

        /** 根据 PE 资源类别（pri_type）推断所属提审额度池：4（皮肤）归入 skin，其余归入 non_skin。 */
        fun poolForPePriType(priType: Int): String =
            if (priType == 4) POOL_SKIN else POOL_NON_SKIN
    }
}

/**
 * 新作品月度首次提审额度查询响应（GET items/submission-quota?category=<category>）。
 */
@Serializable
data class SubmissionQuotaVO(
    @SerialName("quota_list")
    val quotaList: List<SubmissionQuotaItemVO> = emptyList()
)
