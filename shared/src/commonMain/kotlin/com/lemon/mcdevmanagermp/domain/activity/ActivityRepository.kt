package com.lemon.mcdevmanagermp.domain.activity

import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.common.NoNeedData
import com.lemon.mcdevmanagermp.data.dto.netease.activity.CancelJoinDiscountDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.DiscountBundlePricePreviewDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.JoinActivityDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.JoinDiscountDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountBundleDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountFlashSaleDTO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityItemsVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.ActivityReviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleSaveResultVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemsVO

interface ActivityRepository {
    suspend fun getReviewActivity(start: Int, span: Int = 10): NetworkState<ActivityReviewVO>
    suspend fun getActivityCandidates(
        activityId: String,
        modulesId: String
    ): NetworkState<ActivityCandidatesVO>

    suspend fun getActivityItems(
        activityId: String,
        modulesId: String
    ): NetworkState<ActivityItemsVO>

    suspend fun joinActivity(
        activityId: String,
        modulesId: String,
        content: JoinActivityDTO
    ): NetworkState<NoNeedData>

    // ===== 折扣特卖 =====

    suspend fun getDiscountActivity(): NetworkState<DiscountActivityVO>

    suspend fun getDiscountCandidates(
        activityId: String,
        moduleId: String,
        start: Int? = null,
        span: Int? = null,
        fuzzyKey: String? = null
    ): NetworkState<DiscountCandidatesVO>

    suspend fun getDiscountJoinedItems(moduleId: String): NetworkState<DiscountItemsVO>

    suspend fun joinDiscount(content: JoinDiscountDTO): NetworkState<NoNeedData>

    suspend fun cancelDiscountJoin(content: CancelJoinDiscountDTO): NetworkState<NoNeedData>

    // ===== 特惠节合辑 =====

    suspend fun getDiscountBundleDetail(bundleId: String): NetworkState<DiscountBundleDetailVO>

    suspend fun getDiscountBundleCandidates(
        start: Int = 0,
        span: Int = 50,
        bundleId: String? = null,
        fuzzyKey: String? = null
    ): NetworkState<DiscountBundleCandidatesVO>

    suspend fun previewDiscountBundlePrice(
        content: DiscountBundlePricePreviewDTO
    ): NetworkState<DiscountBundlePricePreviewVO>

    suspend fun createDiscountBundle(
        content: SaveDiscountBundleDTO
    ): NetworkState<DiscountBundleSaveResultVO>

    suspend fun updateDiscountBundle(
        bundleId: String,
        content: SaveDiscountBundleDTO
    ): NetworkState<DiscountBundleSaveResultVO>

    suspend fun submitDiscountBundle(bundleId: String): NetworkState<NoNeedData>

    suspend fun withdrawDiscountBundle(bundleId: String): NetworkState<NoNeedData>

    suspend fun deleteDiscountBundle(bundleId: String): NetworkState<NoNeedData>

    // ===== 特惠节秒杀 =====

    suspend fun createDiscountFlashSale(
        content: SaveDiscountFlashSaleDTO
    ): NetworkState<NoNeedData>

    suspend fun updateDiscountFlashSale(
        flashsaleId: String,
        content: SaveDiscountFlashSaleDTO
    ): NetworkState<NoNeedData>

    suspend fun withdrawDiscountFlashSale(flashsaleId: String): NetworkState<NoNeedData>
}
