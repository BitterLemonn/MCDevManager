package com.lemon.mcdevmanagermp.ui.pages.work.activity.discount

import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.dto.netease.activity.FileInfoDTO
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountBundleDTO
import com.lemon.mcdevmanagermp.data.repository.ActivityRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.FileUploadRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.ResourceRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleModVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.domain.activity.ActivityUseCase
import com.lemon.mcdevmanagermp.domain.upload.FileUploadUseCase
import com.lemon.mcdevmanagermp.ui.base.BaseViewModel
import io.github.vinceglb.filekit.PlatformFile
import kotlinx.coroutines.launch

class DiscountActivityViewModel :
    BaseViewModel<DiscountActivityState, DiscountActivityAction, DiscountActivityEffect>(
        DiscountActivityState()
    ) {

    private val activityUseCase = ActivityUseCase(ActivityRepositoryImpl.INSTANCE)
    private val fileUploadUseCase = FileUploadUseCase(FileUploadRepositoryImpl.INSTANCE)
    private val resourceRepository = ResourceRepositoryImpl.INSTANCE

    private var candidateRequestId = 0L
    private var bundleDetailRequestId = 0L
    private var bundlePreviewRequestId = 0L
    private var bundlePickerRequestId = 0L
    private var flashSaleLookupRequestId = 0L

    override fun dispatch(action: DiscountActivityAction) {
        when (action) {
            is DiscountActivityAction.LoadData -> loadActivity(preserveSelection = false)
            is DiscountActivityAction.Refresh -> loadActivity(preserveSelection = true)
            is DiscountActivityAction.SelectPlayTab -> setState { copy(selectedPlayTab = action.tab) }

            // 单品折扣
            is DiscountActivityAction.SelectModule -> selectModule(action.moduleId)
            is DiscountActivityAction.UpdateCandidateSearch -> setState {
                copy(candidateSearchKeyword = action.keyword)
            }
            is DiscountActivityAction.SearchCandidates -> searchSingleCandidates()
            is DiscountActivityAction.ClearCandidateSearch -> clearSingleCandidateSearch()
            is DiscountActivityAction.ChangeCandidatePage -> changeSingleCandidatePage(action.page)
            is DiscountActivityAction.ToggleItem -> toggleItem(action.itemId)
            is DiscountActivityAction.UpdateDiscount -> setState { copy(discount = action.discount) }
            is DiscountActivityAction.SelectPartition -> selectPartition(action.partitionId)
            is DiscountActivityAction.UpdateIntro -> setState { copy(intro = action.intro) }
            is DiscountActivityAction.CancelJoin -> cancelJoin(action.itemId)
            is DiscountActivityAction.Submit -> submitSingle()

            // 合辑
            is DiscountActivityAction.OpenCreateBundle -> openCreateBundle()
            is DiscountActivityAction.OpenEditBundle -> openBundleDetail(
                bundleId = action.bundleId,
                readOnly = false,
                initialError = action.initialError
            )
            is DiscountActivityAction.OpenViewBundle -> openBundleDetail(
                bundleId = action.bundleId,
                readOnly = true,
                initialError = ""
            )
            is DiscountActivityAction.CloseBundleForm -> closeBundleForm()
            is DiscountActivityAction.UpdateBundleTitlePrefix -> updateBundleTitlePrefix(action.value)
            is DiscountActivityAction.UpdateBundleDiscount -> updateBundleDiscount(action.value)
            is DiscountActivityAction.StepBundleDiscount -> stepBundleDiscount(action.delta)
            is DiscountActivityAction.UpdateBundleShortIntro -> setState {
                copy(bundleForm = bundleForm.copy(shortIntro = action.value, serverError = ""))
            }
            is DiscountActivityAction.UpdateBundleLongIntro -> setState {
                copy(bundleForm = bundleForm.copy(longIntro = action.value, serverError = ""))
            }
            is DiscountActivityAction.SelectBundleCover -> selectBundleCover(
                action.file, action.fileName, action.mimeType
            )
            is DiscountActivityAction.RemoveBundleCover -> setState {
                copy(
                    bundleForm = bundleForm.copy(
                        coverUrl = "",
                        localCoverFile = null,
                        localCoverFileName = "",
                        serverError = ""
                    )
                )
            }
            is DiscountActivityAction.RemoveBundleMod -> removeBundleMod(action.index)
            is DiscountActivityAction.OpenBundleModPicker -> openBundleModPicker()
            is DiscountActivityAction.CloseBundleModPicker -> closeBundleModPicker()
            is DiscountActivityAction.UpdateBundleModPickerKeyword -> setState {
                copy(bundleForm = bundleForm.copy(modPickerKeyword = action.keyword))
            }
            is DiscountActivityAction.SearchBundleModPicker -> searchBundleModPicker()
            is DiscountActivityAction.ClearBundleModPickerSearch -> clearBundleModPickerSearch()
            is DiscountActivityAction.ChangeBundleModPickerPage -> changeBundleModPickerPage(action.page)
            is DiscountActivityAction.ConfirmBundleMods -> confirmBundleMods(action.mods)
            is DiscountActivityAction.SaveBundleDraft -> saveBundle(andSubmit = false)
            is DiscountActivityAction.SaveAndSubmitBundle -> saveBundle(andSubmit = true)
            is DiscountActivityAction.SubmitBundleFromList -> submitBundleFromList(action.bundleId)
            is DiscountActivityAction.WithdrawBundle -> withdrawBundle(action.bundleId)
            is DiscountActivityAction.DeleteBundle -> deleteBundle(action.bundleId)

            // 秒杀
            is DiscountActivityAction.OpenCreateFlashSale -> openFlashSaleForm(null)
            is DiscountActivityAction.OpenEditFlashSale -> openFlashSaleForm(action.record)
            is DiscountActivityAction.CloseFlashSaleForm -> closeFlashSaleForm()
            is DiscountActivityAction.UpdateFlashSaleItemIdInput -> updateFlashSaleItemIdInput(action.value)
            is DiscountActivityAction.LookupFlashSaleItem -> lookupFlashSaleItem()
            is DiscountActivityAction.UpdateFlashSaleOwnFilter -> setState {
                copy(flashSaleForm = flashSaleForm.copy(ownItemFilter = action.filter))
            }
            is DiscountActivityAction.SelectFlashSaleOwnItem -> selectFlashSaleOwnItem(action.item)
            is DiscountActivityAction.UpdateFlashSaleNum -> setState {
                copy(flashSaleForm = flashSaleForm.copy(flashsaleNum = action.num, serverError = ""))
            }
            is DiscountActivityAction.UpdateFlashSaleDate -> setState {
                copy(flashSaleForm = flashSaleForm.copy(expectDate = action.ymd, serverError = ""))
            }
            is DiscountActivityAction.SubmitFlashSale -> submitFlashSale()
            is DiscountActivityAction.WithdrawFlashSale -> withdrawFlashSale(action.flashsaleId)
        }
    }

    // ==================== 顶层活动加载 ====================

    private fun loadActivity(preserveSelection: Boolean) {
        if (state.value.isLoading) return
        viewModelScope.launch {
            setState { copy(isLoading = true) }
            val result = activityUseCase.loadDiscountActivity()
            val activity = result.activity
            if (activity == null) {
                setState {
                    if (result.error == null) {
                        DiscountActivityState(isLoading = false)
                    } else {
                        copy(isLoading = false)
                    }
                }
                result.error?.let { sendEffect(DiscountActivityEffect.ShowToast("加载折扣特卖失败: $it")) }
                return@launch
            }

            val tabs = availablePlayTabs(activity)
            val prevTab = state.value.selectedPlayTab
            val nextTab = if (preserveSelection && prevTab in tabs) prevTab else tabs.first()

            val prevModuleId = state.value.selectedModuleId
            val targetModule = activity.modules.find { preserveSelection && it.moduleId == prevModuleId }
                ?: activity.modules.firstOrNull()

            setState {
                copy(
                    isLoading = false,
                    activity = activity,
                    selectedPlayTab = nextTab,
                    selectedModuleId = targetModule?.moduleId,
                    candidates = if (preserveSelection && targetModule?.moduleId == prevModuleId) candidates else emptyList(),
                    candidateTotalCount = if (preserveSelection && targetModule?.moduleId == prevModuleId) candidateTotalCount else 0,
                    candidatePage = if (preserveSelection && targetModule?.moduleId == prevModuleId) candidatePage else 1,
                    joinedItems = if (preserveSelection && targetModule?.moduleId == prevModuleId) joinedItems else emptyList(),
                    selectedItemIds = emptySet(),
                    discount = if (preserveSelection && discount > 0) discount else (targetModule?.maxDiscount ?: targetModule?.minDiscount ?: 0),
                    selectedPartitionId = if (preserveSelection) selectedPartitionId else null,
                    intro = if (preserveSelection) intro else ""
                )
            }

            if (targetModule != null) {
                loadModuleData(
                    activityId = activity.activityId,
                    moduleId = targetModule.moduleId,
                    page = if (preserveSelection) state.value.candidatePage else 1,
                    keyword = if (preserveSelection) state.value.appliedCandidateKeyword else ""
                )
            }
        }
    }

    // ==================== 单品折扣赛道 ====================

    private fun selectModule(moduleId: String) {
        val activity = state.value.activity ?: return
        val module = activity.modules.find { it.moduleId == moduleId }
        setState {
            copy(
                selectedModuleId = moduleId,
                candidates = emptyList(),
                candidateTotalCount = 0,
                candidatePage = 1,
                candidateSearchKeyword = "",
                appliedCandidateKeyword = "",
                joinedItems = emptyList(),
                selectedItemIds = emptySet(),
                discount = module?.maxDiscount ?: module?.minDiscount ?: 0,
                selectedPartitionId = null,
                intro = ""
            )
        }
        loadModuleData(activity.activityId, moduleId, page = 1, keyword = "")
    }

    private fun loadModuleData(
        activityId: String,
        moduleId: String,
        page: Int = 1,
        keyword: String = ""
    ) {
        val reqId = ++candidateRequestId
        viewModelScope.launch {
            setState { copy(isLoadingModule = true, isLoadingCandidates = true) }
            val start = (page - 1).coerceAtLeast(0) * DISCOUNT_PAGE_SIZE
            val result = activityUseCase.loadDiscountModuleData(
                activityId = activityId,
                moduleId = moduleId,
                start = start,
                span = DISCOUNT_PAGE_SIZE,
                fuzzyKey = keyword.takeIf { it.isNotBlank() }
            )
            if (reqId != candidateRequestId) return@launch
            val module = state.value.currentModule
            val currentDiscount = state.value.discount
            val defaultDiscount = if (module != null && currentDiscount in module.minDiscount..module.maxDiscount) {
                currentDiscount
            } else {
                module?.maxDiscount ?: module?.minDiscount ?: 0
            }
            setState {
                copy(
                    isLoadingModule = false,
                    isLoadingCandidates = false,
                    candidates = result.candidates,
                    candidateTotalCount = result.candidateCount,
                    candidatePage = page,
                    joinedItems = result.joinedItems,
                    selectedItemIds = emptySet(),
                    discount = defaultDiscount
                )
            }
            result.error?.let { sendEffect(DiscountActivityEffect.ShowToast("加载单品数据失败: $it")) }
        }
    }

    private fun searchSingleCandidates() {
        val kw = state.value.candidateSearchKeyword.trim()
        setState { copy(appliedCandidateKeyword = kw, candidatePage = 1, selectedItemIds = emptySet()) }
        fetchSingleCandidatesPage(page = 1, keyword = kw)
    }

    private fun clearSingleCandidateSearch() {
        setState {
            copy(
                candidateSearchKeyword = "",
                appliedCandidateKeyword = "",
                candidatePage = 1,
                selectedItemIds = emptySet()
            )
        }
        fetchSingleCandidatesPage(page = 1, keyword = "")
    }

    private fun changeSingleCandidatePage(page: Int) {
        if (page < 1 || page == state.value.candidatePage) return
        setState { copy(candidatePage = page, selectedItemIds = emptySet()) }
        fetchSingleCandidatesPage(page = page, keyword = state.value.appliedCandidateKeyword)
    }

    private fun fetchSingleCandidatesPage(page: Int, keyword: String) {
        val activityId = state.value.activity?.activityId ?: return
        val moduleId = state.value.selectedModuleId ?: return
        val reqId = ++candidateRequestId
        viewModelScope.launch {
            setState { copy(isLoadingCandidates = true) }
            val start = (page - 1).coerceAtLeast(0) * DISCOUNT_PAGE_SIZE
            val result = activityUseCase.loadDiscountCandidatesPage(
                activityId = activityId,
                moduleId = moduleId,
                start = start,
                span = DISCOUNT_PAGE_SIZE,
                fuzzyKey = keyword.takeIf { it.isNotBlank() }
            )
            if (reqId != candidateRequestId) return@launch
            setState {
                copy(
                    isLoadingCandidates = false,
                    candidates = result.items,
                    candidateTotalCount = result.totalCount,
                    candidatePage = page
                )
            }
            result.error?.let { sendEffect(DiscountActivityEffect.ShowToast("加载候选模组失败: $it")) }
        }
    }

    private fun toggleItem(itemId: String) {
        setState {
            copy(
                selectedItemIds = if (itemId in selectedItemIds) {
                    selectedItemIds - itemId
                } else {
                    selectedItemIds + itemId
                }
            )
        }
    }

    private fun selectPartition(partitionId: String) {
        setState {
            copy(selectedPartitionId = if (selectedPartitionId == partitionId) null else partitionId)
        }
    }

    private fun cancelJoin(itemId: String) {
        val activityId = state.value.activity?.activityId ?: return
        val moduleId = state.value.selectedModuleId ?: return
        if (state.value.isSubmitting) return
        viewModelScope.launch {
            setState { copy(isSubmitting = true) }
            val error = activityUseCase.cancelDiscountJoin(activityId, itemId)
            setState { copy(isSubmitting = false) }
            if (error != null) {
                sendEffect(DiscountActivityEffect.ShowToast("撤销失败: $error"))
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("已撤销审核"))
                loadModuleData(
                    activityId = activityId,
                    moduleId = moduleId,
                    page = state.value.candidatePage,
                    keyword = state.value.appliedCandidateKeyword
                )
            }
        }
    }

    private fun submitSingle() {
        val current = state.value
        val activity = current.activity ?: return
        val moduleId = current.selectedModuleId ?: return
        if (current.isSubmitting || current.isLoadingModule) return

        if (current.selectedItemIds.isEmpty()) {
            sendEffect(DiscountActivityEffect.ShowToast("请选择要参与的作品"))
            return
        }
        val totalAfterSubmit = current.reviewingSingleItems.size +
            current.acceptedSingleItems.size +
            current.selectedItemIds.size
        if (totalAfterSubmit > SINGLE_MAX_SUBMIT_COUNT) {
            sendEffect(DiscountActivityEffect.ShowToast("每个活动最多只能提审 $SINGLE_MAX_SUBMIT_COUNT 个模组"))
            return
        }
        val module = current.currentModule
        if (module != null && (current.discount < module.minDiscount || current.discount > module.maxDiscount)) {
            sendEffect(DiscountActivityEffect.ShowToast("折扣需在 ${module.minDiscount}% ~ ${module.maxDiscount}% 之间"))
            return
        }
        if (current.intro.length > 200) {
            sendEffect(DiscountActivityEffect.ShowToast("活动申请及介绍不能超过 200 字"))
            return
        }
        val partitionId = current.selectedPartitionId ?: ""

        viewModelScope.launch {
            setState { copy(isSubmitting = true) }
            val error = activityUseCase.joinDiscount(
                activityId = activity.activityId,
                moduleId = moduleId,
                itemIdList = current.selectedItemIds.toList(),
                discount = current.discount,
                partitionId = partitionId,
                intro = current.intro
            )
            setState { copy(isSubmitting = false) }
            if (error != null) {
                sendEffect(DiscountActivityEffect.ShowToast("报名失败: $error"))
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("报名成功，请等待审核"))
                setState { copy(intro = "") }
                loadModuleData(
                    activityId = activity.activityId,
                    moduleId = moduleId,
                    page = current.candidatePage,
                    keyword = current.appliedCandidateKeyword
                )
            }
        }
    }

    // ==================== 特惠节合辑 ====================

    private fun openCreateBundle() {
        val config = state.value.activity?.bundleConfig ?: return
        val minD = config.discountMin.coerceIn(1, 99)
        val maxD = config.discountMax.coerceIn(minD, 99)
        val defaultDiscount = 90.coerceIn(minD, maxD)
        val maxPrefix = calcBundleMaxPrefix(config.titleSuffix)
        val defaultPrefix = AppContext.userInfo?.nickname?.take(maxPrefix).orEmpty()

        bundleDetailRequestId++
        bundlePreviewRequestId++
        setState {
            copy(
                bundleForm = BundleFormState(
                    isVisible = true,
                    readOnly = false,
                    bundleId = null,
                    titlePrefix = defaultPrefix,
                    discount = defaultDiscount
                )
            )
        }
    }

    private fun openBundleDetail(bundleId: String, readOnly: Boolean, initialError: String) {
        val reqId = ++bundleDetailRequestId
        bundlePreviewRequestId++
        setState {
            copy(
                bundleForm = BundleFormState(
                    isVisible = true,
                    readOnly = readOnly,
                    bundleId = bundleId,
                    isLoadingDetail = true,
                    serverError = initialError
                )
            )
        }
        viewModelScope.launch {
            val (detail, error) = activityUseCase.loadDiscountBundleDetail(bundleId)
            if (reqId != bundleDetailRequestId || !state.value.bundleForm.isVisible) return@launch
            if (detail == null) {
                sendEffect(DiscountActivityEffect.ShowToast("加载合辑详情失败: ${error ?: "未知错误"}"))
                closeBundleForm()
                return@launch
            }
            if (!readOnly && detail.status != "draft" && detail.status != "rejected") {
                sendEffect(DiscountActivityEffect.ShowToast("合辑当前状态不可编辑"))
                closeBundleForm()
                loadActivity(preserveSelection = true)
                return@launch
            }
            val readonlyPreview = if (readOnly &&
                detail.originalPrice != null &&
                detail.modDiscountedTotal != null &&
                detail.finalPrice != null
            ) {
                DiscountBundlePricePreviewVO(
                    originalPrice = detail.originalPrice,
                    modDiscountedTotal = detail.modDiscountedTotal,
                    finalPrice = detail.finalPrice,
                    belowMinDiamond = false
                )
            } else {
                null
            }
            val discountVal = detail.discount.takeIf { it > 0 }
            setState {
                copy(
                    bundleForm = bundleForm.copy(
                        isLoadingDetail = false,
                        titlePrefix = detail.titlePrefix,
                        discount = discountVal,
                        shortIntro = detail.shortIntro,
                        longIntro = detail.longIntro,
                        coverUrl = detail.cover,
                        mods = detail.mods,
                        preview = readonlyPreview,
                        serverError = initialError.ifBlank {
                            if (readOnly) "" else detail.rejectReason
                        }
                    )
                )
            }
            if (!readOnly && detail.mods.isNotEmpty() && discountVal != null) {
                refreshBundlePricePreview(detail.mods, discountVal)
            }
        }
    }

    private fun closeBundleForm() {
        bundleDetailRequestId++
        bundlePreviewRequestId++
        bundlePickerRequestId++
        setState { copy(bundleForm = BundleFormState()) }
    }

    private fun updateBundleTitlePrefix(value: String) {
        val suffix = state.value.activity?.bundleConfig?.titleSuffix.orEmpty()
        val maxPrefix = calcBundleMaxPrefix(suffix)
        val clamped = if (maxPrefix > 0 && value.length > maxPrefix) value.take(maxPrefix) else value
        setState {
            copy(bundleForm = bundleForm.copy(titlePrefix = clamped, serverError = ""))
        }
    }

    private fun updateBundleDiscount(value: Int?) {
        setState {
            copy(bundleForm = bundleForm.copy(discount = value, serverError = ""))
        }
        val mods = state.value.bundleForm.mods
        refreshBundlePricePreview(mods, value)
    }

    private fun stepBundleDiscount(delta: Int) {
        val form = state.value.bundleForm
        if (form.readOnly) return
        val config = state.value.activity?.bundleConfig
        val minD = (config?.discountMin ?: 1).coerceIn(1, 99)
        val maxD = (config?.discountMax ?: 99).coerceIn(minD, 99)
        val base = form.discount ?: 90
        val next = (base + delta).coerceIn(minD, maxD)
        updateBundleDiscount(next)
    }

    private fun selectBundleCover(file: PlatformFile, fileName: String, mimeType: String) {
        setState {
            copy(
                bundleForm = bundleForm.copy(
                    localCoverFile = file,
                    localCoverFileName = fileName,
                    localCoverMimeType = mimeType,
                    serverError = ""
                )
            )
        }
    }

    private fun removeBundleMod(index: Int) {
        val currentMods = state.value.bundleForm.mods
        if (index !in currentMods.indices) return
        val nextMods = currentMods.filterIndexed { i, _ -> i != index }
        setState {
            copy(bundleForm = bundleForm.copy(mods = nextMods, serverError = ""))
        }
        refreshBundlePricePreview(nextMods, state.value.bundleForm.discount)
    }

    private fun openBundleModPicker() {
        setState {
            copy(
                bundleForm = bundleForm.copy(
                    modPickerVisible = true,
                    modPickerPage = 1,
                    modPickerKeyword = "",
                    modPickerAppliedKeyword = "",
                    modPickerItems = emptyList(),
                    modPickerTotalCount = 0
                )
            )
        }
        fetchBundleModPickerPage(page = 1, keyword = "")
    }

    private fun closeBundleModPicker() {
        bundlePickerRequestId++
        setState {
            copy(bundleForm = bundleForm.copy(modPickerVisible = false, modPickerLoading = false))
        }
    }

    private fun searchBundleModPicker() {
        val kw = state.value.bundleForm.modPickerKeyword.trim()
        setState {
            copy(bundleForm = bundleForm.copy(modPickerAppliedKeyword = kw, modPickerPage = 1))
        }
        fetchBundleModPickerPage(page = 1, keyword = kw)
    }

    private fun clearBundleModPickerSearch() {
        setState {
            copy(
                bundleForm = bundleForm.copy(
                    modPickerKeyword = "",
                    modPickerAppliedKeyword = "",
                    modPickerPage = 1
                )
            )
        }
        fetchBundleModPickerPage(page = 1, keyword = "")
    }

    private fun changeBundleModPickerPage(page: Int) {
        if (page < 1 || page == state.value.bundleForm.modPickerPage) return
        setState { copy(bundleForm = bundleForm.copy(modPickerPage = page)) }
        fetchBundleModPickerPage(page = page, keyword = state.value.bundleForm.modPickerAppliedKeyword)
    }

    private fun fetchBundleModPickerPage(page: Int, keyword: String) {
        val reqId = ++bundlePickerRequestId
        val bundleId = state.value.bundleForm.bundleId
        viewModelScope.launch {
            setState { copy(bundleForm = bundleForm.copy(modPickerLoading = true)) }
            val start = (page - 1).coerceAtLeast(0) * DISCOUNT_PAGE_SIZE
            val result = activityUseCase.loadDiscountBundleCandidates(
                start = start,
                span = DISCOUNT_PAGE_SIZE,
                bundleId = bundleId,
                fuzzyKey = keyword.takeIf { it.isNotBlank() }
            )
            if (reqId != bundlePickerRequestId) return@launch
            setState {
                copy(
                    bundleForm = bundleForm.copy(
                        modPickerLoading = false,
                        modPickerItems = result.items,
                        modPickerTotalCount = result.totalCount,
                        modPickerPage = page
                    )
                )
            }
            result.error?.let { sendEffect(DiscountActivityEffect.ShowToast("加载合辑候选模组失败: $it")) }
        }
    }

    private fun confirmBundleMods(mods: List<DiscountBundleModVO>) {
        bundlePickerRequestId++
        setState {
            copy(
                bundleForm = bundleForm.copy(
                    mods = mods,
                    modPickerVisible = false,
                    modPickerLoading = false,
                    serverError = ""
                )
            )
        }
        refreshBundlePricePreview(mods, state.value.bundleForm.discount)
    }

    private fun refreshBundlePricePreview(mods: List<DiscountBundleModVO>, discount: Int?) {
        val form = state.value.bundleForm
        if (form.readOnly) return
        val reqId = ++bundlePreviewRequestId
        if (mods.isEmpty() || discount == null || discount <= 0) {
            setState {
                copy(
                    bundleForm = bundleForm.copy(
                        preview = null,
                        isLoadingPreview = false,
                        previewError = ""
                    )
                )
            }
            return
        }
        viewModelScope.launch {
            setState {
                copy(bundleForm = bundleForm.copy(isLoadingPreview = true, previewError = ""))
            }
            val (preview, error) = activityUseCase.previewDiscountBundlePrice(
                mods = mods.map { it.itemId },
                discount = discount
            )
            if (reqId != bundlePreviewRequestId) return@launch
            setState {
                copy(
                    bundleForm = bundleForm.copy(
                        isLoadingPreview = false,
                        preview = preview,
                        previewError = error ?: ""
                    )
                )
            }
        }
    }

    private fun saveBundle(andSubmit: Boolean) {
        val current = state.value
        val form = current.bundleForm
        if (form.readOnly || form.isBusy || current.isBundleActionPending) return

        val config = current.activity?.bundleConfig
        val fallbackModule = current.activity?.modules?.firstOrNull()
        val titleSuffix = config?.titleSuffix.orEmpty()
        val discountMin = (config?.discountMin ?: 1).coerceIn(1, 99)
        val discountMax = (config?.discountMax ?: 99).coerceIn(discountMin, 99)

        val validationError = if (andSubmit) {
            validateBundleForSubmit(
                titlePrefix = form.titlePrefix,
                titleSuffix = titleSuffix,
                mods = form.mods,
                discount = form.discount,
                config = config,
                fallbackModule = fallbackModule,
                shortIntro = form.shortIntro,
                longIntro = form.longIntro,
                hasCover = form.hasCover,
                preview = form.preview
            )
        } else {
            validateBundleDraft(
                titlePrefix = form.titlePrefix,
                titleSuffix = titleSuffix,
                discount = form.discount,
                discountMin = discountMin,
                discountMax = discountMax,
                shortIntro = form.shortIntro,
                longIntro = form.longIntro
            )
        }

        if (validationError != null) {
            setState { copy(bundleForm = bundleForm.copy(serverError = validationError)) }
            sendEffect(DiscountActivityEffect.ShowToast(validationError))
            return
        }

        viewModelScope.launch {
            setState {
                copy(
                    bundleForm = bundleForm.copy(
                        isSaving = !andSubmit,
                        isSubmitting = andSubmit,
                        serverError = ""
                    )
                )
            }

            // 若选择了新的本地封面，先上传拿 FileInfoDTO
            var uploadedCover: FileInfoDTO? = null
            val localFile = form.localCoverFile
            if (localFile != null) {
                setState { copy(bundleForm = bundleForm.copy(isUploadingCover = true)) }
                val uploadResult = fileUploadUseCase.uploadImage(
                    fileName = form.localCoverFileName.ifBlank { "bundle_cover.jpg" },
                    file = localFile,
                    mimeType = form.localCoverMimeType.ifBlank { "image/jpeg" }
                )
                setState { copy(bundleForm = bundleForm.copy(isUploadingCover = false)) }
                when (uploadResult) {
                    is NetworkState.Success -> uploadedCover = uploadResult.data
                    is NetworkState.Error -> {
                        val msg = "封面上传失败: ${uploadResult.msg}"
                        setState {
                            copy(
                                bundleForm = bundleForm.copy(
                                    isSaving = false,
                                    isSubmitting = false,
                                    serverError = msg
                                )
                            )
                        }
                        sendEffect(DiscountActivityEffect.ShowToast(msg))
                        return@launch
                    }
                }
            }

            val payload = SaveDiscountBundleDTO(
                titlePrefix = form.titlePrefix.trim().takeIf { it.isNotEmpty() },
                discount = form.discount,
                shortIntro = form.shortIntro.takeIf { it.isNotEmpty() },
                longIntro = form.longIntro.takeIf { it.isNotEmpty() },
                mods = form.mods.map { it.itemId },
                cover = uploadedCover
            )

            val (savedId, saveErr) = activityUseCase.saveDiscountBundle(form.bundleId, payload)
            if (saveErr != null) {
                setState {
                    copy(
                        bundleForm = bundleForm.copy(
                            isSaving = false,
                            isSubmitting = false,
                            serverError = saveErr
                        )
                    )
                }
                sendEffect(DiscountActivityEffect.ShowToast(saveErr))
                if (saveErr.contains("状态已变化")) {
                    closeBundleForm()
                    loadActivity(preserveSelection = true)
                }
                return@launch
            }

            if (!andSubmit) {
                sendEffect(DiscountActivityEffect.ShowToast("草稿保存成功"))
                closeBundleForm()
                loadActivity(preserveSelection = true)
                return@launch
            }

            val targetBundleId = savedId?.takeIf { it.isNotBlank() }
            if (targetBundleId == null) {
                val msg = "合辑保存成功但未返回编号，请关闭后重新编辑提交"
                setState {
                    copy(
                        bundleForm = bundleForm.copy(
                            isSubmitting = false,
                            serverError = msg
                        )
                    )
                }
                sendEffect(DiscountActivityEffect.ShowToast(msg))
                return@launch
            }

            // 更新 bundleId 避免再次提交重复创建
            setState { copy(bundleForm = bundleForm.copy(bundleId = targetBundleId)) }
            val submitErr = activityUseCase.submitDiscountBundle(targetBundleId)
            if (submitErr != null) {
                setState {
                    copy(
                        bundleForm = bundleForm.copy(
                            isSubmitting = false,
                            serverError = submitErr
                        )
                    )
                }
                sendEffect(DiscountActivityEffect.ShowToast(submitErr))
                if (submitErr.contains("状态已变化")) {
                    closeBundleForm()
                }
                loadActivity(preserveSelection = true)
                return@launch
            }

            sendEffect(DiscountActivityEffect.ShowToast("提交成功，请等待审核"))
            closeBundleForm()
            loadActivity(preserveSelection = true)
        }
    }

    private fun submitBundleFromList(bundleId: String) {
        val target = state.value.activity?.bundles.orEmpty().find { it.bundleId == bundleId }
        if (target != null && target.modCount !in BUNDLE_MIN_MODS..BUNDLE_MAX_MODS) {
            openBundleDetail(
                bundleId = bundleId,
                readOnly = false,
                initialError = "合辑模组数量需为 ${BUNDLE_MIN_MODS}~${BUNDLE_MAX_MODS} 个"
            )
            return
        }
        if (state.value.isBundleActionPending) return
        viewModelScope.launch {
            setState { copy(isBundleActionPending = true) }
            val err = activityUseCase.submitDiscountBundle(bundleId)
            setState { copy(isBundleActionPending = false) }
            if (err != null) {
                sendEffect(DiscountActivityEffect.ShowToast(err))
                loadActivity(preserveSelection = true)
                val isFieldError = !err.contains("状态已变化") && listOf(
                    "模组", "折扣", "折后总价", "低于", "合辑标题", "标题", "短介绍", "长介绍", "封面"
                ).any { err.contains(it) }
                if (isFieldError) {
                    openBundleDetail(bundleId = bundleId, readOnly = false, initialError = err)
                }
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("提交成功，请等待审核"))
                loadActivity(preserveSelection = true)
            }
        }
    }

    private fun withdrawBundle(bundleId: String) {
        if (state.value.isBundleActionPending) return
        viewModelScope.launch {
            setState { copy(isBundleActionPending = true) }
            val err = activityUseCase.withdrawDiscountBundle(bundleId)
            setState { copy(isBundleActionPending = false) }
            if (err != null) {
                sendEffect(DiscountActivityEffect.ShowToast("撤回失败: $err"))
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("已撤回合辑审核"))
            }
            loadActivity(preserveSelection = true)
        }
    }

    private fun deleteBundle(bundleId: String) {
        if (state.value.isBundleActionPending) return
        viewModelScope.launch {
            setState { copy(isBundleActionPending = true) }
            val err = activityUseCase.deleteDiscountBundle(bundleId)
            setState { copy(isBundleActionPending = false) }
            if (err != null) {
                sendEffect(DiscountActivityEffect.ShowToast("删除失败: $err"))
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("已删除合辑"))
            }
            loadActivity(preserveSelection = true)
        }
    }

    // ==================== 特惠节秒杀 ====================

    private fun openFlashSaleForm(record: DiscountFlashSaleItemVO?) {
        if (record != null && record.status != "withdrawn") {
            loadActivity(preserveSelection = true)
            return
        }
        flashSaleLookupRequestId++
        val isEdit = record != null
        setState {
            copy(
                flashSaleForm = FlashSaleFormState(
                    isVisible = true,
                    editingRecord = record,
                    itemIdInput = record?.itemId.orEmpty(),
                    selectedItemId = record?.itemId.orEmpty(),
                    selectedItemName = record?.itemName.orEmpty(),
                    itemValidated = isEdit,
                    isLoadingOwnItems = true,
                    flashsaleNum = record?.flashsaleNum?.takeIf { it > 0 } ?: FLASHSALE_NUM_MAX,
                    expectDate = record?.expectDate.orEmpty()
                )
            )
        }
        loadEligibleOwnItemsForFlashSale()
    }

    private fun closeFlashSaleForm() {
        flashSaleLookupRequestId++
        setState { copy(flashSaleForm = FlashSaleFormState()) }
    }

    private fun loadEligibleOwnItemsForFlashSale() {
        viewModelScope.launch {
            val result = resourceRepository.getResources(platform = "pe")
            val eligible = when (result) {
                is NetworkState.Success -> {
                    result.data?.item.orEmpty().filter { item ->
                        item.itemRealStatus == 1 &&
                            item.priceType == "diamond" &&
                            item.price > FLASHSALE_FIXED_PRICE
                    }
                }
                is NetworkState.Error -> emptyList()
            }
            setState {
                copy(
                    flashSaleForm = flashSaleForm.copy(
                        eligibleOwnItems = eligible,
                        isLoadingOwnItems = false
                    )
                )
            }
        }
    }

    private fun updateFlashSaleItemIdInput(value: String) {
        val trimmed = value.trim()
        val form = state.value.flashSaleForm
        val keepSelection = trimmed == form.selectedItemId && form.itemValidated
        setState {
            copy(
                flashSaleForm = flashSaleForm.copy(
                    itemIdInput = value,
                    lookupError = "",
                    serverError = "",
                    selectedItemId = if (keepSelection) flashSaleForm.selectedItemId else "",
                    selectedItemName = if (keepSelection) flashSaleForm.selectedItemName else "",
                    selectedItemPrice = if (keepSelection) flashSaleForm.selectedItemPrice else null,
                    itemValidated = keepSelection
                )
            )
        }
    }

    private fun lookupFlashSaleItem() {
        val id = state.value.flashSaleForm.itemIdInput.trim()
        if (id.isEmpty()) {
            setState { copy(flashSaleForm = flashSaleForm.copy(lookupError = "请输入完整模组 ID")) }
            return
        }
        val reqId = ++flashSaleLookupRequestId
        viewModelScope.launch {
            setState {
                copy(
                    flashSaleForm = flashSaleForm.copy(
                        isLookingUpItem = true,
                        lookupError = "",
                        serverError = ""
                    )
                )
            }
            when (val res = resourceRepository.getResourceDetail(id)) {
                is NetworkState.Success -> {
                    if (reqId != flashSaleLookupRequestId) return@launch
                    val detail = res.data
                    if (detail == null || detail.itemId != id) {
                        setState {
                            copy(
                                flashSaleForm = flashSaleForm.copy(
                                    isLookingUpItem = false,
                                    lookupError = "未查询到对应模组，请核对模组 ID"
                                )
                            )
                        }
                        return@launch
                    }
                    val currentUserId = AppContext.userInfo?.userId.orEmpty()
                    val candidateErr = validateFlashSaleCandidate(detail, currentUserId)
                    if (candidateErr != null) {
                        setState {
                            copy(
                                flashSaleForm = flashSaleForm.copy(
                                    isLookingUpItem = false,
                                    lookupError = candidateErr,
                                    selectedItemId = "",
                                    selectedItemName = "",
                                    selectedItemPrice = null,
                                    itemValidated = false
                                )
                            )
                        }
                        return@launch
                    }
                    setState {
                        copy(
                            flashSaleForm = flashSaleForm.copy(
                                isLookingUpItem = false,
                                lookupError = "",
                                selectedItemId = detail.itemId,
                                selectedItemName = detail.itemName,
                                selectedItemPrice = detail.price,
                                itemValidated = true
                            )
                        )
                    }
                }
                is NetworkState.Error -> {
                    if (reqId != flashSaleLookupRequestId) return@launch
                    setState {
                        copy(
                            flashSaleForm = flashSaleForm.copy(
                                isLookingUpItem = false,
                                lookupError = res.msg
                            )
                        )
                    }
                }
            }
        }
    }

    private fun selectFlashSaleOwnItem(item: ResourceData) {
        setState {
            copy(
                flashSaleForm = flashSaleForm.copy(
                    itemIdInput = item.itemId,
                    selectedItemId = item.itemId,
                    selectedItemName = item.itemName,
                    selectedItemPrice = item.price,
                    itemValidated = true,
                    lookupError = "",
                    serverError = ""
                )
            )
        }
    }

    private fun submitFlashSale() {
        val current = state.value
        val form = current.flashSaleForm
        val activity = current.activity ?: return
        if (form.isSaving || current.isFlashSaleActionPending) return

        val itemId = form.selectedItemId
        if (itemId.isBlank() || !form.itemValidated) {
            val msg = "请先选择或查询确认符合条件的秒杀模组"
            setState { copy(flashSaleForm = flashSaleForm.copy(serverError = msg)) }
            sendEffect(DiscountActivityEffect.ShowToast(msg))
            return
        }
        val duplicate = findDuplicateFlashSale(
            records = activity.flashsales.orEmpty(),
            itemId = itemId,
            editingFlashSaleId = form.editingRecord?.flashsaleId
        )
        if (duplicate != null) {
            val msg = "该模组本期已有报名记录：${duplicate.statusLabel}（${flashSaleDuplicateTip(duplicate)}）"
            setState { copy(flashSaleForm = flashSaleForm.copy(serverError = msg)) }
            sendEffect(DiscountActivityEffect.ShowToast(msg))
            return
        }
        if (!isValidFlashSaleNum(form.flashsaleNum)) {
            val msg = "秒杀份数需为 ${FLASHSALE_NUM_MIN}～${FLASHSALE_NUM_MAX} 之间且为 $FLASHSALE_NUM_STEP 的整数倍"
            setState { copy(flashSaleForm = flashSaleForm.copy(serverError = msg)) }
            sendEffect(DiscountActivityEffect.ShowToast(msg))
            return
        }
        if (form.expectDate.isBlank()) {
            val msg = "请选择期望秒杀日期"
            setState { copy(flashSaleForm = flashSaleForm.copy(serverError = msg)) }
            sendEffect(DiscountActivityEffect.ShowToast(msg))
            return
        }
        if (!isFlashSaleDateInRange(form.expectDate, activity.beginAt.toLong(), activity.endAt.toLong())) {
            val msg = "期望秒杀日期需在活动期内"
            setState { copy(flashSaleForm = flashSaleForm.copy(serverError = msg)) }
            sendEffect(DiscountActivityEffect.ShowToast(msg))
            return
        }

        val isEdit = form.editingRecord != null
        viewModelScope.launch {
            setState {
                copy(
                    isFlashSaleActionPending = true,
                    flashSaleForm = flashSaleForm.copy(isSaving = true, serverError = "")
                )
            }
            val err = activityUseCase.saveDiscountFlashSale(
                flashsaleId = form.editingRecord?.flashsaleId,
                itemId = itemId,
                flashsaleNum = form.flashsaleNum,
                expectDate = form.expectDate
            )
            setState {
                copy(
                    isFlashSaleActionPending = false,
                    flashSaleForm = flashSaleForm.copy(isSaving = false)
                )
            }
            if (err != null) {
                setState { copy(flashSaleForm = flashSaleForm.copy(serverError = err)) }
                sendEffect(DiscountActivityEffect.ShowToast(err))
                if (err.contains("状态已变化")) {
                    closeFlashSaleForm()
                }
                loadActivity(preserveSelection = true)
            } else {
                sendEffect(
                    DiscountActivityEffect.ShowToast(
                        if (isEdit) "重提成功，请等待审核" else "报名成功，请等待审核"
                    )
                )
                closeFlashSaleForm()
                loadActivity(preserveSelection = true)
            }
        }
    }

    private fun withdrawFlashSale(flashsaleId: String) {
        if (state.value.isFlashSaleActionPending) return
        viewModelScope.launch {
            setState { copy(isFlashSaleActionPending = true) }
            val err = activityUseCase.withdrawDiscountFlashSale(flashsaleId)
            setState { copy(isFlashSaleActionPending = false) }
            if (err != null) {
                sendEffect(DiscountActivityEffect.ShowToast("撤回失败: $err"))
            } else {
                sendEffect(DiscountActivityEffect.ShowToast("已撤回秒杀报名"))
            }
            loadActivity(preserveSelection = true)
        }
    }
}
