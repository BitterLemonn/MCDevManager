package com.lemon.mcdevmanagermp.data.api

import com.lemon.mcdevmanagermp.data.api.ApiFactory.provideKtorfit
import com.lemon.mcdevmanagermp.data.common.NoNeedData
import com.lemon.mcdevmanagermp.data.common.ResponseData
import com.lemon.mcdevmanagermp.data.consts.NETEASE_MC_DEV_LINK
import com.lemon.mcdevmanagermp.data.dto.netease.activity.CancelJoinDiscountDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.DiscountBundlePricePreviewDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.JoinActivityDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.JoinDiscountDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountBundleDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountFlashSaleDTO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityItemsVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityReviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleSaveResultVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemsVO
import de.jensklingenberg.ktorfit.http.Body
import de.jensklingenberg.ktorfit.http.DELETE
import de.jensklingenberg.ktorfit.http.GET
import de.jensklingenberg.ktorfit.http.POST
import de.jensklingenberg.ktorfit.http.PUT
import de.jensklingenberg.ktorfit.http.Path
import de.jensklingenberg.ktorfit.http.Query
import kotlinx.serialization.json.JsonElement

interface ActivityApi {

    /**
     * 获取作品活动
     */
    @GET(NETEASE_ACTIVITY_BASE_INTERFACE)
    suspend fun getReviewActivity(
        @Query("start") start: Int,
        @Query("span") span: Int = 10
    ): ResponseData<ActivityReviewVO>

    /**
     * 获取作品活动候选模组列表
     */
    @GET("$NETEASE_ACTIVITY_BASE_INTERFACE/{activityId}/modules/{modulesId}/candidates")
    suspend fun getActivityCandidates(
        @Path("activityId") activityId: String,
        @Path("modulesId") modulesId: String
    ): ResponseData<ActivityCandidatesVO>

    /**
     * 获取参与作品活动模组信息
     */
    @GET("$NETEASE_ACTIVITY_BASE_INTERFACE/{activityId}/modules/{modulesId}/items")
    suspend fun getActivityItems(
        @Path("activityId") activityId: String,
        @Path("modulesId") modulesId: String
    ): ResponseData<ActivityItemsVO>

    /**
     * 参与作品活动
     */
    @POST("$NETEASE_ACTIVITY_BASE_INTERFACE/{activityId}/modules/{modulesId}/join")
    suspend fun joinActivity(
        @Path("activityId") activityId: String,
        @Path("modulesId") modulesId: String,
        @Body content: JoinActivityDTO
    ): ResponseData<NoNeedData>

    /**
     * 获取折扣特卖（无进行中活动时 data 可能为 null / {} / []，使用 JsonElement 容错解析）
     */
    @GET("activities/discount_activities/current")
    suspend fun getDiscountActivity(): ResponseData<JsonElement>

    /**
     * 获取能够参与折扣特卖的项目列表（支持分页与关键字检索）
     */
    @GET("activities/discount_activities/candidates")
    suspend fun getDiscountCandidates(
        @Query("activity_id") activityId: String,
        @Query("module_id") moduleId: String,
        @Query("start") start: Int? = null,
        @Query("span") span: Int? = null,
        @Query("fuzzy_key") fuzzyKey: String? = null
    ): ResponseData<DiscountCandidatesVO>

    /**
     * 获取已参加折扣特卖的项目
     */
    @GET("activities/discount_activities/current/modules/{moduleId}/items")
    suspend fun getDiscountJoinedItems(
        @Path("moduleId") moduleId: String
    ): ResponseData<DiscountItemsVO>

    /**
     * 参加折扣特卖
     */
    @POST("activities/discount_activities/join")
    suspend fun joinDiscount(
        @Body content: JoinDiscountDTO
    ): ResponseData<NoNeedData>


    /**
     * 取消参加折扣特卖
     */
    @POST("activities/discount_activities/cancel_join")
    suspend fun cancelDiscountJoin(
        @Body content: CancelJoinDiscountDTO
    ): ResponseData<NoNeedData>

    // ===== 特惠节合辑 =====

    /**
     * 获取合辑详情
     */
    @GET("activities/discount_activities/bundles/{bundleId}")
    suspend fun getDiscountBundleDetail(
        @Path("bundleId") bundleId: String
    ): ResponseData<DiscountBundleDetailVO>

    /**
     * 获取合辑候选模组列表
     */
    @GET("activities/discount_activities/bundles/candidates/")
    suspend fun getDiscountBundleCandidates(
        @Query("start") start: Int = 0,
        @Query("span") span: Int = 50,
        @Query("bundle_id") bundleId: String? = null,
        @Query("fuzzy_key") fuzzyKey: String? = null
    ): ResponseData<DiscountBundleCandidatesVO>

    /**
     * 合辑价格试算
     */
    @POST("activities/discount_activities/bundles/price_preview")
    suspend fun previewDiscountBundlePrice(
        @Body content: DiscountBundlePricePreviewDTO
    ): ResponseData<DiscountBundlePricePreviewVO>

    /**
     * 创建合辑草稿
     */
    @POST("activities/discount_activities/bundles")
    suspend fun createDiscountBundle(
        @Body content: SaveDiscountBundleDTO
    ): ResponseData<DiscountBundleSaveResultVO>

    /**
     * 更新合辑草稿
     */
    @PUT("activities/discount_activities/bundles/{bundleId}")
    suspend fun updateDiscountBundle(
        @Path("bundleId") bundleId: String,
        @Body content: SaveDiscountBundleDTO
    ): ResponseData<DiscountBundleSaveResultVO>

    /**
     * 提交合辑审核
     */
    @POST("activities/discount_activities/bundles/{bundleId}/submit")
    suspend fun submitDiscountBundle(
        @Path("bundleId") bundleId: String
    ): ResponseData<NoNeedData>

    /**
     * 撤回合辑审核
     */
    @POST("activities/discount_activities/bundles/{bundleId}/withdraw")
    suspend fun withdrawDiscountBundle(
        @Path("bundleId") bundleId: String
    ): ResponseData<NoNeedData>

    /**
     * 删除合辑草稿或已拒绝记录
     */
    @DELETE("activities/discount_activities/bundles/{bundleId}")
    suspend fun deleteDiscountBundle(
        @Path("bundleId") bundleId: String
    ): ResponseData<NoNeedData>

    // ===== 特惠节秒杀 =====

    /**
     * 新建秒杀报名
     */
    @POST("activities/discount_activities/flashsales")
    suspend fun createDiscountFlashSale(
        @Body content: SaveDiscountFlashSaleDTO
    ): ResponseData<NoNeedData>

    /**
     * 编辑重提已撤回的秒杀报名
     */
    @PUT("activities/discount_activities/flashsales/{flashsaleId}")
    suspend fun updateDiscountFlashSale(
        @Path("flashsaleId") flashsaleId: String,
        @Body content: SaveDiscountFlashSaleDTO
    ): ResponseData<NoNeedData>

    /**
     * 撤回审核中的秒杀报名
     */
    @POST("activities/discount_activities/flashsales/{flashsaleId}/withdraw")
    suspend fun withdrawDiscountFlashSale(
        @Path("flashsaleId") flashsaleId: String
    ): ResponseData<NoNeedData>


    companion object {
        const val NETEASE_ACTIVITY_BASE_INTERFACE = "activities/pe-review-activities"
        val INSTANCE by lazy {
            provideKtorfit(NETEASE_MC_DEV_LINK).createActivityApi()
        }
    }
}