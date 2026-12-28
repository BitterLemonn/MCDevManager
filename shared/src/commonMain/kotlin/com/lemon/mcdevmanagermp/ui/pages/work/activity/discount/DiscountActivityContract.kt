package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount

import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityModuleVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityPartitionVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleModVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.utils.extension.IUiAction
import com.lemon.mcdevmanagermp.utils.extension.IUiEffect
import com.lemon.mcdevmanagermp.utils.extension.IUiState
import io.github.vinceglb.filekit.PlatformFile

/**
 * 合辑创建/编辑/查看弹窗状态。
 */
data class BundleFormState(
    val isVisible: Boolean = false,
    val readOnly: Boolean = false,
    val bundleId: String? = null,
    val isLoadingDetail: Boolean = false,
    val isSaving: Boolean = false,
    val isSubmitting: Boolean = false,
    val isUploadingCover: Boolean = false,
    val titlePrefix: String = "",
    val discount: Int? = null,
    val shortIntro: String = "",
    val longIntro: String = "",
    val coverUrl: String = "",
    val localCoverFile: PlatformFile? = null,
    val localCoverFileName: String = "",
    val localCoverMimeType: String = "image/jpeg",
    val mods: List<DiscountBundleModVO> = emptyList(),
    val preview: DiscountBundlePricePreviewVO? = null,
    val isLoadingPreview: Boolean = false,
    val previewError: String = "",
    val serverError: String = "",
    // 合辑模组选择器弹窗状态
    val modPickerVisible: Boolean = false,
    val modPickerLoading: Boolean = false,
    val modPickerItems: List<DiscountBundleModVO> = emptyList(),
    val modPickerTotalCount: Int = 0,
    val modPickerPage: Int = 1,
    val modPickerKeyword: String = "",
    val modPickerAppliedKeyword: String = ""
) {
    val isBusy: Boolean get() = isLoadingDetail || isSaving || isSubmitting || isUploadingCover
    val hasCover: Boolean get() = localCoverFile != null || coverUrl.isNotBlank()
}

/**
 * 秒杀新建/编辑重提弹窗状态。
 */
data class FlashSaleFormState(
    val isVisible: Boolean = false,
    val editingRecord: DiscountFlashSaleItemVO? = null,
    val isSaving: Boolean = false,
    val itemIdInput: String = "",
    val isLookingUpItem: Boolean = false,
    val lookupError: String = "",
    val selectedItemId: String = "",
    val selectedItemName: String = "",
    val selectedItemPrice: Int? = null,
    val itemValidated: Boolean = false,
    val eligibleOwnItems: List<ResourceData> = emptyList(),
    val isLoadingOwnItems: Boolean = false,
    val ownItemFilter: String = "",
    val flashsaleNum: Int = FLASHSALE_NUM_MAX,
    val expectDate: String = "",
    val serverError: String = ""
)

data class DiscountActivityState(
    val isLoading: Boolean = false,
    val isLoadingModule: Boolean = false,
    val isLoadingCandidates: Boolean = false,
    val isSubmitting: Boolean = false,
    val isBundleActionPending: Boolean = false,
    val isFlashSaleActionPending: Boolean = false,
    val activity: DiscountActivityVO? = null,
    val selectedPlayTab: DiscountPlayTab = DiscountPlayTab.SINGLE,
    // ===== 单品折扣赛道 =====
    val selectedModuleId: String? = null,
    val candidates: List<DiscountCandidatesItemVO> = emptyList(),
    val candidateTotalCount: Int = 0,
    val candidatePage: Int = 1,
    val candidateSearchKeyword: String = "",
    val appliedCandidateKeyword: String = "",
    val joinedItems: List<DiscountItemVO> = emptyList(),
    val selectedItemIds: Set<String> = emptySet(),
    val discount: Int = 0,
    val selectedPartitionId: String? = null,
    val intro: String = "",
    // ===== 合辑 / 秒杀弹窗 =====
    val bundleForm: BundleFormState = BundleFormState(),
    val flashSaleForm: FlashSaleFormState = FlashSaleFormState()
) : IUiState {

    /** 当前活动可用玩法页签 */
    val playTabs: List<DiscountPlayTab>
        get() = availablePlayTabs(activity)

    /** 当前选中的单品赛道 */
    val currentModule: DiscountActivityModuleVO?
        get() = activity?.modules?.find { it.moduleId == selectedModuleId }

    /** 单品已报名：审核中 */
    val reviewingSingleItems: List<DiscountItemVO>
        get() = joinedItems.filter { isSingleItemReviewing(it.discountActivityStatus) }

    /** 单品已报名：已参与 */
    val acceptedSingleItems: List<DiscountItemVO>
        get() = joinedItems.filter { isSingleItemAccepted(it.discountActivityStatus) }

    /** 单品已报名：其他状态（兜底避免遗漏） */
    val otherSingleItems: List<DiscountItemVO>
        get() = joinedItems.filter {
            !isSingleItemReviewing(it.discountActivityStatus) &&
                !isSingleItemAccepted(it.discountActivityStatus)
        }

    /** 当前已选单品候选列表 */
    val selectedCandidates: List<DiscountCandidatesItemVO>
        get() = candidates.filter { it.itemId in selectedItemIds }

    /** 当前赛道可用的发现分区列表 */
    val availablePartitions: List<DiscountActivityPartitionVO>
        get() {
            val all = activity?.partition ?: emptyList()
            val module = currentModule ?: return all
            val filtered = all.filter { p ->
                p.itemPriTypeList.any { it in module.itemPriTypeList }
            }
            return filtered.ifEmpty { all }
        }

    /** 合辑三态分组 */
    val availableBundles: List<DiscountBundleItemVO>
        get() = activity?.bundles.orEmpty().filter { it.status == "draft" || it.status == "rejected" }

    val reviewingBundles: List<DiscountBundleItemVO>
        get() = activity?.bundles.orEmpty().filter { it.status == "reviewing" }

    val approvedBundles: List<DiscountBundleItemVO>
        get() = activity?.bundles.orEmpty().filter { it.status == "approved" }

    /** 秒杀三态分组 */
    val availableFlashSales: List<DiscountFlashSaleItemVO>
        get() = activity?.flashsales.orEmpty().filter { it.status == "withdrawn" || it.status == "rejected" }

    val reviewingFlashSales: List<DiscountFlashSaleItemVO>
        get() = activity?.flashsales.orEmpty().filter { it.status == "reviewing" }

    val approvedFlashSales: List<DiscountFlashSaleItemVO>
        get() = activity?.flashsales.orEmpty().filter { it.status == "approved" }
}

sealed interface DiscountActivityAction : IUiAction {
    data object LoadData : DiscountActivityAction
    data object Refresh : DiscountActivityAction
    data class SelectPlayTab(val tab: DiscountPlayTab) : DiscountActivityAction

    // ===== 单品折扣 =====
    data class SelectModule(val moduleId: String) : DiscountActivityAction
    data class UpdateCandidateSearch(val keyword: String) : DiscountActivityAction
    data object SearchCandidates : DiscountActivityAction
    data object ClearCandidateSearch : DiscountActivityAction
    data class ChangeCandidatePage(val page: Int) : DiscountActivityAction
    data class ToggleItem(val itemId: String) : DiscountActivityAction
    data class UpdateDiscount(val discount: Int) : DiscountActivityAction
    data class SelectPartition(val partitionId: String) : DiscountActivityAction
    data class UpdateIntro(val intro: String) : DiscountActivityAction
    data class CancelJoin(val itemId: String) : DiscountActivityAction
    data object Submit : DiscountActivityAction

    // ===== 特惠节合辑 =====
    data object OpenCreateBundle : DiscountActivityAction
    data class OpenEditBundle(val bundleId: String, val initialError: String = "") : DiscountActivityAction
    data class OpenViewBundle(val bundleId: String) : DiscountActivityAction
    data object CloseBundleForm : DiscountActivityAction
    data class UpdateBundleTitlePrefix(val value: String) : DiscountActivityAction
    data class UpdateBundleDiscount(val value: Int?) : DiscountActivityAction
    data class StepBundleDiscount(val delta: Int) : DiscountActivityAction
    data class UpdateBundleShortIntro(val value: String) : DiscountActivityAction
    data class UpdateBundleLongIntro(val value: String) : DiscountActivityAction
    data class SelectBundleCover(
        val file: PlatformFile,
        val fileName: String,
        val mimeType: String
    ) : DiscountActivityAction
    data object RemoveBundleCover : DiscountActivityAction
    data class RemoveBundleMod(val index: Int) : DiscountActivityAction
    data object OpenBundleModPicker : DiscountActivityAction
    data object CloseBundleModPicker : DiscountActivityAction
    data class UpdateBundleModPickerKeyword(val keyword: String) : DiscountActivityAction
    data object SearchBundleModPicker : DiscountActivityAction
    data object ClearBundleModPickerSearch : DiscountActivityAction
    data class ChangeBundleModPickerPage(val page: Int) : DiscountActivityAction
    data class ConfirmBundleMods(val mods: List<DiscountBundleModVO>) : DiscountActivityAction
    data object SaveBundleDraft : DiscountActivityAction
    data object SaveAndSubmitBundle : DiscountActivityAction
    data class SubmitBundleFromList(val bundleId: String) : DiscountActivityAction
    data class WithdrawBundle(val bundleId: String) : DiscountActivityAction
    data class DeleteBundle(val bundleId: String) : DiscountActivityAction

    // ===== 特惠节秒杀 =====
    data object OpenCreateFlashSale : DiscountActivityAction
    data class OpenEditFlashSale(val record: DiscountFlashSaleItemVO) : DiscountActivityAction
    data object CloseFlashSaleForm : DiscountActivityAction
    data class UpdateFlashSaleItemIdInput(val value: String) : DiscountActivityAction
    data object LookupFlashSaleItem : DiscountActivityAction
    data class UpdateFlashSaleOwnFilter(val filter: String) : DiscountActivityAction
    data class SelectFlashSaleOwnItem(val item: ResourceData) : DiscountActivityAction
    data class UpdateFlashSaleNum(val num: Int) : DiscountActivityAction
    data class UpdateFlashSaleDate(val ymd: String) : DiscountActivityAction
    data object SubmitFlashSale : DiscountActivityAction
    data class WithdrawFlashSale(val flashsaleId: String) : DiscountActivityAction
}

sealed interface DiscountActivityEffect : IUiEffect {
    data class ShowToast(val message: String) : DiscountActivityEffect
}
