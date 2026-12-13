package com.lemon.mcdevmanagermp.data.api

import com.lemon.mcdevmanagermp.data.common.ResponseData
import com.lemon.mcdevmanagermp.data.consts.NETEASE_MC_DEV_LINK
import com.lemon.mcdevmanagermp.data.dto.netease.feedback.ReplyDTO
import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentListVO
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query

interface CommentApi {

    /**
     * 获取组件评论列表。
     *
     * @param start 分页起始偏移
     * @param span 每页数量
     * @param key 模糊搜索关键词（模组名称 / 模组 ID 等）
     * @param tag 评论类型编码（支持多选，以 `__` 拼接，如 `"10__20"`；取值 0/10/20/30/40/50/60）
     * @param state 回复状态筛选（null=全部，0=未回复，1=已回复）
     * @param startDate 起始日期，格式 `yyyyMMdd`
     * @param endDate 结束日期，格式 `yyyyMMdd`
     * @param order 发布时间排序方向（`"DESC"` 降序 / `"ASC"` 升序）
     */
    @GET("items/comment/pe/")
    suspend fun getCommentList(
        @Query("start") start: Int = 0,
        @Query("span") span: Int = 20,
        @Query("fuzzy_key") key: String? = null,
        @Query("comment_tag") tag: String? = null,
        @Query("comment_state") state: Int? = null,
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null,
        @Query("order") order: String? = null
    ): ResponseData<CommentListVO>

    @PUT("items/comment/pe/{id}/reply")
    suspend fun replyComment(
        @Path("id") commentId: String,
        @Body content: ReplyDTO
    ): ResponseData<Unit>

    companion object {
        val INSTANCE: CommentApi by lazy {
            ApiFactory.provideKtorfit(NETEASE_MC_DEV_LINK).createCommentApi()
        }
    }
}
