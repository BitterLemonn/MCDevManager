package com.lemon.mcdevmanagermp.data.repository

import com.lemon.mcdevmanagermp.data.api.ActivityApi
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
import com.lemon.mcdevmanagermp.data.vo.netease.activity.isNoDiscountActivityError
import com.lemon.mcdevmanagermp.data.vo.netease.activity.parseDiscountActivity
import com.lemon.mcdevmanagermp.domain.activity.ActivityRepository
import com.lemon.mcdevmanagermp.utils.Logger
import com.lemon.mcdevmanagermp.utils.UnifiedExceptionHandler

class ActivityRepositoryImpl : ActivityRepository {
    companion object {
        val INSTANCE by lazy { ActivityRepositoryImpl() }
        private val activityApi = ActivityApi.INSTANCE
    }

    override suspend fun getReviewActivity(start: Int, span: Int): NetworkState<ActivityReviewVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getReviewActivity(start = start, span = span)
        }
    }

    override suspend fun getActivityCandidates(
        activityId: String,
        modulesId: String
    ): NetworkState<ActivityCandidatesVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getActivityCandidates(activityId = activityId, modulesId = modulesId)
        }
    }

    override suspend fun getActivityItems(
        activityId: String,
        modulesId: String
    ): NetworkState<ActivityItemsVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getActivityItems(activityId = activityId, modulesId = modulesId)
        }
    }

    override suspend fun joinActivity(
        activityId: String,
        modulesId: String,
        content: JoinActivityDTO
    ): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.joinActivity(
                activityId = activityId,
                modulesId = modulesId,
                content = content
            )
        }
    }

    override suspend fun getDiscountActivity(): NetworkState<DiscountActivityVO> {
        return when (val result = UnifiedExceptionHandler.handleRequest {
            activityApi.getDiscountActivity()
        }) {
            is NetworkState.Success -> {
                try {
                    NetworkState.Success(
                        data = parseDiscountActivity(result.data),
                        msg = result.msg
                    )
                } catch (e: Exception) {
                    Logger.e("解析折扣特卖数据失败", e)
                    NetworkState.Error("未知错误，请联系管理员", e)
                }
            }

            is NetworkState.Error -> {
                if (isNoDiscountActivityError(result.msg, result.e)) {
                    NetworkState.Success(data = null)
                } else {
                    NetworkState.Error(result.msg, result.e)
                }
            }
        }
    }

    override suspend fun getDiscountCandidates(
        activityId: String,
        moduleId: String,
        start: Int?,
        span: Int?,
        fuzzyKey: String?
    ): NetworkState<DiscountCandidatesVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getDiscountCandidates(
                activityId = activityId,
                moduleId = moduleId,
                start = start,
                span = span,
                fuzzyKey = fuzzyKey?.takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun getDiscountJoinedItems(moduleId: String): NetworkState<DiscountItemsVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getDiscountJoinedItems(moduleId = moduleId)
        }
    }

    override suspend fun joinDiscount(content: JoinDiscountDTO): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.joinDiscount(content = content)
        }
    }

    override suspend fun cancelDiscountJoin(content: CancelJoinDiscountDTO): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.cancelDiscountJoin(content = content)
        }
    }

    override suspend fun getDiscountBundleDetail(bundleId: String): NetworkState<DiscountBundleDetailVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getDiscountBundleDetail(bundleId = bundleId)
        }
    }

    override suspend fun getDiscountBundleCandidates(
        start: Int,
        span: Int,
        bundleId: String?,
        fuzzyKey: String?
    ): NetworkState<DiscountBundleCandidatesVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.getDiscountBundleCandidates(
                start = start,
                span = span,
                bundleId = bundleId?.takeIf { it.isNotBlank() },
                fuzzyKey = fuzzyKey?.takeIf { it.isNotBlank() }
            )
        }
    }

    override suspend fun previewDiscountBundlePrice(
        content: DiscountBundlePricePreviewDTO
    ): NetworkState<DiscountBundlePricePreviewVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.previewDiscountBundlePrice(content = content)
        }
    }

    override suspend fun createDiscountBundle(
        content: SaveDiscountBundleDTO
    ): NetworkState<DiscountBundleSaveResultVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.createDiscountBundle(content = content)
        }
    }

    override suspend fun updateDiscountBundle(
        bundleId: String,
        content: SaveDiscountBundleDTO
    ): NetworkState<DiscountBundleSaveResultVO> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.updateDiscountBundle(bundleId = bundleId, content = content)
        }
    }

    override suspend fun submitDiscountBundle(bundleId: String): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.submitDiscountBundle(bundleId = bundleId)
        }
    }

    override suspend fun withdrawDiscountBundle(bundleId: String): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.withdrawDiscountBundle(bundleId = bundleId)
        }
    }

    override suspend fun deleteDiscountBundle(bundleId: String): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.deleteDiscountBundle(bundleId = bundleId)
        }
    }

    override suspend fun createDiscountFlashSale(
        content: SaveDiscountFlashSaleDTO
    ): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.createDiscountFlashSale(content = content)
        }
    }

    override suspend fun updateDiscountFlashSale(
        flashsaleId: String,
        content: SaveDiscountFlashSaleDTO
    ): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.updateDiscountFlashSale(flashsaleId = flashsaleId, content = content)
        }
    }

    override suspend fun withdrawDiscountFlashSale(flashsaleId: String): NetworkState<NoNeedData> {
        return UnifiedExceptionHandler.handleRequest {
            activityApi.withdrawDiscountFlashSale(flashsaleId = flashsaleId)
        }
    }
}
