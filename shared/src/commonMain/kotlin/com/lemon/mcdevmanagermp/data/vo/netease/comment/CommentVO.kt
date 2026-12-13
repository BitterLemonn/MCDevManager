package com.lemon.mcdevmanagermp.data.vo.netease.comment

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * 开发者对玩家评论的回复条目。
 */
@Serializable
data class DeveloperReplyData(
    @SerialName("_id")
    val id: String = "",
    val comment: String = "",
    @SerialName("publish_time")
    val publishTime: Long = 0L
)

/**
 * 玩家评论完整数据模型，覆盖网易开发者平台 `items/comment/pe/` 全部返回字段。
 */
@Serializable
data class CommentData(
    @SerialName("_id")
    val id: String = "",
    @SerialName("comment_tag")
    val commentTag: String = "",
    @SerialName("comment_state")
    val commentState: String = "",
    @SerialName("commented_num")
    val commentedNum: String = "0",
    @SerialName("good_num")
    val goodNum: String = "0",
    val iid: String = "",
    @SerialName("master_id")
    val masterId: String = "0",
    @SerialName("reply_id")
    val replyId: String = "0",
    val nickname: String = "",
    @SerialName("publish_time")
    val publishTime: Long = 0L,
    @SerialName("res_name")
    val resName: String = "",
    val stars: String = "",
    val uid: String = "",
    @SerialName("user_comment")
    val userComment: String = "",
    @SerialName("developer_reply")
    val developerReply: List<DeveloperReplyData>? = null,
    @SerialName("have_log_file")
    val haveLogFile: Boolean = false,
    @SerialName("feedback_log_file")
    val feedbackLogFile: String = ""
) {
    /** 是否已存在开发者回复 */
    val isReplied: Boolean
        get() = !developerReply.isNullOrEmpty()

    /** 首条开发者回复正文 */
    val primaryReplyContent: String?
        get() = developerReply?.firstOrNull()?.comment?.takeIf { it.isNotBlank() }

    /** 首条开发者回复时间戳（Unix 秒） */
    val primaryReplyTime: Long?
        get() = developerReply?.firstOrNull()?.publishTime?.takeIf { it > 0L }

    /** 解析后的星级（0 表示无星级，1..5 为有效星级） */
    val starValue: Int
        get() = stars.trim().toIntOrNull()?.coerceIn(0, 5) ?: 0

    /** 点赞数 */
    val goodCount: Int
        get() = goodNum.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0

    /** 被回复数 */
    val commentedCount: Int
        get() = commentedNum.trim().toIntOrNull()?.coerceAtLeast(0) ?: 0
}

@Serializable
data class CommentListVO(
    val count: Int = 0,
    val data: List<CommentData> = emptyList()
)
