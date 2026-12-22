package com.lemon.mcdevmanagermp.ui.pages.work.workmanage

import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.data.common.AccountSession
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.consts.SubmissionQuotaExceededException
import com.lemon.mcdevmanagermp.data.consts.enums.PriceRankEnum
import com.lemon.mcdevmanagermp.data.consts.enums.PriceTypeEnum
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemActionEnum
import com.lemon.mcdevmanagermp.data.consts.enums.WorkItemStatusEnum
import com.lemon.mcdevmanagermp.data.dto.netease.work.ChangePriceDTO
import com.lemon.mcdevmanagermp.data.repository.ArchivedWorkRepository
import com.lemon.mcdevmanagermp.data.repository.ArchivedWorkRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.ResourceRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.data.vo.netease.work.ReviewFeedbackVO
import com.lemon.mcdevmanagermp.domain.resource.GetResourceListUseCase
import com.lemon.mcdevmanagermp.domain.work.WorkManageUseCase
import com.lemon.mcdevmanagermp.ui.base.BaseViewModel
import com.lemon.mcdevmanagermp.utils.Logger
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.launch

class WorkManageViewModel(
    private val archivedWorkRepository: ArchivedWorkRepository = ArchivedWorkRepositoryImpl.INSTANCE,
    private val workManageUseCase: WorkManageUseCase = WorkManageUseCase(
        getResourceListUseCase = GetResourceListUseCase(ResourceRepositoryImpl.INSTANCE),
        resourceRepository = ResourceRepositoryImpl.INSTANCE
    )
) : BaseViewModel<WorkManageState, WorkManageAction, WorkManageEffect>(WorkManageState()) {
    private var archiveAccount: AccountSession? = null
    private var workListGeneration = AppContext.accountState.value.generation
    private var hasRequestedWorks = false
    private val retryArchiveRead = Channel<Unit>(Channel.CONFLATED)

    init {
        viewModelScope.launch {
            AppContext.accountState
                .map { it.generation to it.account }
                .distinctUntilChanged()
                .collectLatest { (generation, account) ->
                    archiveAccount = account
                    setState { copy(archivedItemIds = emptySet(), isArchiveReady = false) }
                    if (generation != workListGeneration) {
                        setState {
                            copy(
                                items = emptyList(),
                                submissionQuotas = emptyList(),
                                quotaExceededMessage = null,
                                isLoading = false,
                                isRefreshing = false
                            )
                        }
                        if (account != null && hasRequestedWorks) loadWorks()
                    }
                    if (account == null) return@collectLatest

                    archivedWorkRepository.observeArchivedItemIds(account.nickname.trim())
                        .retryWhen { cause, _ ->
                            Logger.e("读取归档失败", cause)
                            setState { copy(isArchiveReady = false) }
                            sendEffect(WorkManageEffect.ShowToast("读取归档失败，请刷新重试"))
                            retryArchiveRead.receive()
                            true
                        }
                        .collect { ids ->
                            if (AppContext.currentAccount == account) {
                                setState { copy(archivedItemIds = ids, isArchiveReady = true) }
                            }
                        }
                }
        }
    }

    override fun dispatch(action: WorkManageAction) {
        when (action) {
            WorkManageAction.LoadData -> loadWorks()
            WorkManageAction.RefreshData -> refreshWorks()
            is WorkManageAction.SelectScope -> selectScope(action.scope)
            is WorkManageAction.SelectStatusFilter -> selectStatusFilter(action.filter)
            is WorkManageAction.UpdateSearchQuery -> setState { copy(searchQuery = action.query) }
            WorkManageAction.ClearFilters -> setState {
                copy(statusFilter = WorkStatusFilter.ALL, searchQuery = "")
            }

            is WorkManageAction.ArchiveItem -> updateArchive(setOf(action.item.itemId), true, action.item.itemName)
            is WorkManageAction.UnarchiveItem -> updateArchive(setOf(action.item.itemId), false, action.item.itemName)
            is WorkManageAction.ArchiveItems -> updateArchive(action.itemIds, true)
            is WorkManageAction.PerformAction -> performAction(action.item, action.action)
            is WorkManageAction.SubmitSelfTest -> submitSelfTest(action.item, action.passCheck)
            is WorkManageAction.AdjustPrice -> adjustPrice(action.item, action.newPrice)
            is WorkManageAction.AppointOnline -> appointOnline(action.item, action.time)
            is WorkManageAction.LoadFeedback -> loadFeedback(action.item)
            WorkManageAction.DismissFeedback -> dismissFeedback()
            WorkManageAction.DismissQuotaExceeded -> setState { copy(quotaExceededMessage = null) }
        }
    }

    private fun selectScope(scope: WorkManageScope) {
        if (state.value.scope == scope) return
        setState { copy(scope = scope, statusFilter = WorkStatusFilter.ALL) }
    }

    private fun selectStatusFilter(filter: WorkStatusFilter) {
        setState {
            val nextFilter = if (statusFilter == filter && filter != WorkStatusFilter.ALL) {
                WorkStatusFilter.ALL
            } else {
                filter
            }
            copy(statusFilter = nextFilter)
        }
    }

    private fun refreshWorks() {
        if (!state.value.isArchiveReady) retryArchiveRead.trySend(Unit)
        loadWorks(refreshing = true)
    }

    private fun loadWorks(refreshing: Boolean = false) {
        if (state.value.isLoading || state.value.isRefreshing) return
        val generation = AppContext.accountState.value.generation
        workListGeneration = generation
        hasRequestedWorks = true
        setState { copy(isLoading = !refreshing, isRefreshing = refreshing) }
        viewModelScope.launch {
            val worksDeferred = async { workManageUseCase.getWorkList() }
            val quotaDeferred = async { workManageUseCase.getSubmissionQuota("pe") }
            val result = worksDeferred.await()
            val quotaResult = quotaDeferred.await()
            ensureActive()
            if (AppContext.accountState.value.generation != generation) return@launch
            val latestQuotas = when (quotaResult) {
                is NetworkState.Success -> quotaResult.data.orEmpty()
                is NetworkState.Error -> state.value.submissionQuotas
            }
            when (result) {
                is NetworkState.Success -> setState {
                    copy(
                        isRefreshing = false,
                        isLoading = false,
                        items = result.data.orEmpty(),
                        submissionQuotas = latestQuotas
                    )
                }

                is NetworkState.Error -> {
                    setState {
                        copy(
                            isRefreshing = false,
                            isLoading = false,
                            submissionQuotas = latestQuotas
                        )
                    }
                    handleError(
                        result,
                        onNeedReLogin = { WorkManageEffect.NeedReLogin },
                        onShowToast = { WorkManageEffect.ShowToast(it) }
                    )
                }
            }
        }
    }

    /** 单独刷新月度首次提审额度（用于提审超限报错后的即时同步）。 */
    private fun refreshSubmissionQuota() {
        val generation = AppContext.accountState.value.generation
        viewModelScope.launch {
            val quotaResult = workManageUseCase.getSubmissionQuota("pe")
            ensureActive()
            if (AppContext.accountState.value.generation != generation) return@launch
            if (quotaResult is NetworkState.Success) {
                setState { copy(submissionQuotas = quotaResult.data.orEmpty()) }
            }
        }
    }

    private fun updateArchive(itemIds: Set<String>, archived: Boolean, itemName: String? = null) {
        val account = archiveAccount ?: return
        val current = state.value
        if (AppContext.currentAccount != account || !current.canModifyArchive) return
        val validIds = itemIds
            .map { it.trim() }
            .filter { it.isNotEmpty() && current.isArchived(it) != archived }
            .toSet()
        if (validIds.isEmpty()) return
        val name = itemName?.ifBlank { "未命名作品" }
        val message = when {
            !archived -> "已将《$name》移出归档"
            name != null -> "已归档《$name》"
            else -> "已将 ${validIds.size} 个作品加入归档"
        }
        setState { copy(isArchiveWriting = true) }
        viewModelScope.launch {
            try {
                writeArchive(account, validIds, archived, message)
            } finally {
                setState { copy(isArchiveWriting = false) }
            }
        }
    }

    private suspend fun writeArchive(
        account: AccountSession,
        itemIds: Set<String>,
        archived: Boolean,
        successMessage: String? = null
    ) {
        if (AppContext.currentAccount != account) return
        try {
            archivedWorkRepository.setArchived(account.nickname.trim(), itemIds, archived)
            if (successMessage != null && AppContext.currentAccount == account) {
                sendEffect(WorkManageEffect.ShowToast(successMessage))
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Logger.e("写入作品归档失败", e)
            if (AppContext.currentAccount == account) {
                sendEffect(WorkManageEffect.ShowToast("归档操作失败，请重试"))
            }
        }
    }

    /**
     * 执行仅需 itemId 的写操作，成功后刷新列表。
     */
    private fun performAction(item: ResourceData, action: WorkItemActionEnum) {
        if (state.value.isPerforming) return
        val itemId = item.itemId
        if (itemId.isEmpty()) {
            sendEffect(WorkManageEffect.ShowToast("作品 ID 为空"))
            return
        }
        if (action == WorkItemActionEnum.DELETE && item.getStatus() != WorkItemStatusEnum.INIT) {
            sendEffect(WorkManageEffect.ShowToast("仅草稿作品可删除"))
            return
        }
        val account = AppContext.currentAccount
        viewModelScope.launch {
            setState { copy(isPerforming = true, performingMessage = "${action.label}中...") }
            val result = when (action) {
                WorkItemActionEnum.SUBMIT_REVIEW -> workManageUseCase.submitForReview(itemId)
                WorkItemActionEnum.CANCEL_REVIEW -> workManageUseCase.cancelReview(itemId)
                WorkItemActionEnum.CANCEL_TEST -> workManageUseCase.cancelSelfTest(itemId)
                WorkItemActionEnum.PUBLISH -> workManageUseCase.publish(itemId)
                WorkItemActionEnum.DELETE -> workManageUseCase.deleteItem(itemId)
                else -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    sendEffect(WorkManageEffect.ShowToast("已${action.label}《${item.itemName}》（接口占位）"))
                    return@launch
                }
            }
            setState { copy(isPerforming = false, performingMessage = "") }
            when (result) {
                is NetworkState.Success -> {
                    if (action == WorkItemActionEnum.DELETE && account != null && state.value.isArchived(itemId)) {
                        writeArchive(account, setOf(itemId.trim()), archived = false)
                    }
                    sendEffect(WorkManageEffect.ShowToast("已${action.label}"))
                    refreshWorks()
                }

                is NetworkState.Error -> {
                    if (action == WorkItemActionEnum.SUBMIT_REVIEW &&
                        result.e is SubmissionQuotaExceededException
                    ) {
                        setState { copy(quotaExceededMessage = result.msg) }
                        refreshSubmissionQuota()
                    } else {
                        handleError(
                            result,
                            onNeedReLogin = { WorkManageEffect.NeedReLogin },
                            onShowToast = { WorkManageEffect.ShowToast(it) }
                        )
                    }
                }
            }
        }
    }

    private fun submitSelfTest(item: ResourceData, passCheck: Boolean) {
        if (state.value.isPerforming) return
        val itemId = item.itemId
        if (itemId.isEmpty()) {
            sendEffect(WorkManageEffect.ShowToast("作品 ID 为空"))
            return
        }
        viewModelScope.launch {
            setState { copy(isPerforming = true, performingMessage = "提交自测中...") }
            when (val result = workManageUseCase.applySelfTest(itemId, passCheck)) {
                is NetworkState.Success -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    sendEffect(WorkManageEffect.ShowToast("已提交自测"))
                    refreshWorks()
                }

                is NetworkState.Error -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    handleError(
                        result,
                        onNeedReLogin = { WorkManageEffect.NeedReLogin },
                        onShowToast = { WorkManageEffect.ShowToast(it) }
                    )
                }
            }
        }
    }

    /** 定时上架(7)。time 格式 "YYYY-MM-DD HH:mm:ss"。成功后刷新列表。 */
    private fun appointOnline(item: ResourceData, time: String) {
        if (state.value.isPerforming) return
        val itemId = item.itemId
        if (itemId.isEmpty()) {
            sendEffect(WorkManageEffect.ShowToast("作品 ID 为空"))
            return
        }
        viewModelScope.launch {
            setState { copy(isPerforming = true, performingMessage = "定时上架中...") }
            when (val result = workManageUseCase.appointOnline(itemId, time)) {
                is NetworkState.Success -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    sendEffect(WorkManageEffect.ShowToast("定时上架已设置"))
                    refreshWorks()
                }

                is NetworkState.Error -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    handleError(
                        result,
                        onNeedReLogin = { WorkManageEffect.NeedReLogin },
                        onShowToast = { WorkManageEffect.ShowToast(it) }
                    )
                }
            }
        }
    }

    /** 查看审核反馈(5)。拉取后写入 state，由 UI 渲染 FeedbackDialog。 */
    private fun loadFeedback(item: ResourceData) {
        if (state.value.isPerforming) return
        val itemId = item.itemId
        if (itemId.isEmpty()) {
            sendEffect(WorkManageEffect.ShowToast("作品 ID 为空"))
            return
        }
        viewModelScope.launch {
            setState { copy(isPerforming = true, performingMessage = "查看反馈中...") }
            when (val result = workManageUseCase.getReviewFeedback(itemId)) {
                is NetworkState.Success -> setState {
                    // data 为 null（后端异常）时回退空 VO，保证弹窗仍可弹出展示「暂无审核反馈」
                    copy(
                        isPerforming = false,
                        performingMessage = "",
                        feedback = result.data ?: ReviewFeedbackVO(),
                        feedbackItemName = item.itemName
                    )
                }

                is NetworkState.Error -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    handleError(
                        result,
                        onNeedReLogin = { WorkManageEffect.NeedReLogin },
                        onShowToast = { WorkManageEffect.ShowToast(it) }
                    )
                }
            }
        }
    }

    private fun dismissFeedback() {
        setState { copy(feedback = null, feedbackItemName = "") }
    }

    private fun adjustPrice(item: ResourceData, newPrice: Int) {
        if (state.value.isPerforming) return
        val itemId = item.itemId
        if (itemId.isEmpty()) {
            sendEffect(WorkManageEffect.ShowToast("作品 ID 为空"))
            return
        }
        if (newPrice <= 0) {
            sendEffect(WorkManageEffect.ShowToast("请输入有效价格"))
            return
        }
        if (newPrice == item.price) {
            sendEffect(WorkManageEffect.ShowToast("新价格与当前价格相同"))
            return
        }
        val priceRank = if (
            PriceTypeEnum.fromStringType(item.priceType) == PriceTypeEnum.DIAMOND
        ) {
            val rank = PriceRankEnum.fromDiamondPrice(newPrice)
            if (rank == PriceRankEnum.UNKNOWN) {
                sendEffect(WorkManageEffect.ShowToast("请选择有效的钻石定价档位"))
                return
            }
            rank.type
        } else {
            item.priceRank
        }
        viewModelScope.launch {
            setState { copy(isPerforming = true, performingMessage = "调整定价中...") }
            when (
                val result = workManageUseCase.changePrice(
                    itemId,
                    ChangePriceDTO(newPrice, priceRank, item.priceType)
                )
            ) {
                is NetworkState.Success -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    sendEffect(WorkManageEffect.ShowToast("已调整定价"))
                    refreshWorks()
                }

                is NetworkState.Error -> {
                    setState { copy(isPerforming = false, performingMessage = "") }
                    handleError(
                        result,
                        onNeedReLogin = { WorkManageEffect.NeedReLogin },
                        onShowToast = { WorkManageEffect.ShowToast(it) }
                    )
                }
            }
        }
    }
}
