package com.lemon.mcdevmanagermp.ui.pages.incomeDetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.data.common.AccountSession
import com.lemon.mcdevmanagermp.data.common.AccountState
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.db.dao.EcoFeeRating
import com.lemon.mcdevmanagermp.data.repository.AnalyzeRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.EcoFeeRecordRepository
import com.lemon.mcdevmanagermp.data.repository.EcoFeeSettlements
import com.lemon.mcdevmanagermp.data.repository.IncomeRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.ResourceRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.UserRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.isEcoFeeReverseSupported
import com.lemon.mcdevmanagermp.data.repository.monthKey
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.domain.income.IncomeRepository
import com.lemon.mcdevmanagermp.domain.main.MainUseCase
import com.lemon.mcdevmanagermp.domain.main.ProfitMonth
import com.lemon.mcdevmanagermp.domain.main.isMonthClosed
import com.lemon.mcdevmanagermp.domain.resource.GetResourceListUseCase
import com.lemon.mcdevmanagermp.domain.user.UserRepository
import com.lemon.mcdevmanagermp.utils.Logger
import com.lemon.mcdevmanagermp.utils.ProfitData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

internal data class IncomeDetailState(
    val selectedMonth: ProfitMonth,
    val profitData: ProfitData = ProfitData(),
    val ecoFeeProfitData: ProfitData = ProfitData(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** 企业开发者自行开票缴税，页面不展示按个人劳务报酬预估的税后收益 */
    val isEnterprise: Boolean = false,
    /** 当前月份可确认的结算单 */
    val settlement: IncomeVO? = null,
    val isSettlementLoading: Boolean = true,
    val settlementError: String? = null,
    /** 已反推出费率的历史生态费记录，按月份倒序 */
    val ecoFeeHistory: List<EcoFeeRating> = emptyList()
) {
    val needsEcoFeeReview: Boolean
        get() = ecoFeeHistory.any { it.dataMonth == monthKey(selectedMonth) && it.needsReview }
}

/**
 * 收益详情 ViewModel：按月加载并缓存收益预估数据，同时确定账号是否为企业开发者。
 * 已截止月份优先使用周期截止后保存的预估快照，结算单出账后以快照反推生态费。
 *
 * @param initialData 首页已计算好的该月收益，非空时直接复用避免重复请求
 */
internal class IncomeDetailViewModel(
    initialMonth: ProfitMonth,
    initialData: ProfitData?,
    private val userRepository: UserRepository = UserRepositoryImpl.INSTANCE,
    private val incomeRepository: IncomeRepository = IncomeRepositoryImpl.INSTANCE,
    private val ecoFeeRecordRepository: EcoFeeRecordRepository = EcoFeeRecordRepository.INSTANCE,
    private val computeMonthProfit: suspend (Int, Int) -> ProfitData = MainUseCase(
        userRepository = userRepository,
        analyzeRepository = AnalyzeRepositoryImpl.INSTANCE,
        getResourceListUseCase = GetResourceListUseCase(ResourceRepositoryImpl.INSTANCE)
    )::computeMonthProfit
) : ViewModel() {
    private val cache = mutableMapOf<ProfitMonth, ProfitData>()
    private var hasLoadedSettlements = false
    private var loadJob: Job? = null
    private var cacheSession = AppContext.accountState.value

    private val _state = MutableStateFlow(
        IncomeDetailState(
            selectedMonth = initialMonth,
            profitData = initialData ?: ProfitData(),
            isLoading = initialData == null,
            isEnterprise = cacheSession.userInfo?.isEnterprise == true
        )
    )
    val state = _state.asStateFlow()

    init {
        if (initialData?.isFlowComplete == true) {
            cache[initialMonth] = initialData
        }
        loadMonth(initialMonth)
        if (cacheSession.userInfo == null) loadEnterpriseFlag(cacheSession)
        viewModelScope.launch {
            AppContext.accountState
                .map { it.generation to it.account }
                .distinctUntilChanged()
                .collectLatest { (_, account) ->
                    if (!isCurrent(cacheSession)) loadMonth(_state.value.selectedMonth)
                    if (account == null) return@collectLatest
                    ecoFeeRecordRepository.observeRated(account.nickname)
                        .catch { Logger.e("加载生态费历史失败", it) }
                        .collect { history ->
                            if (account == AppContext.currentAccount) {
                                _state.update { it.copy(ecoFeeHistory = history) }
                            }
                        }
                }
        }
    }

    /**
     * 首页用户信息未就绪时单独拉取 users/me 判定企业开发者。
     * 失败时保持默认（按个人开发者展示扣税预估），不影响收益数据本身的加载。
     */
    private fun loadEnterpriseFlag(session: AccountState) {
        viewModelScope.launch {
            val result = userRepository.getUserInfo()
            ensureActive()
            if (!isCurrent(session)) return@launch
            when (result) {
                is NetworkState.Success -> {
                    val userInfo = result.data ?: return@launch
                    _state.update { it.copy(isEnterprise = userInfo.isEnterprise) }
                    AppContext.updateUserInfo(session.generation, userInfo)
                }

                is NetworkState.Error -> Logger.e("收益详情获取用户信息失败: ${result.msg}", result.e)
            }
        }
    }

    fun selectMonth(month: ProfitMonth) {
        if (month == _state.value.selectedMonth) return
        loadMonth(month)
    }

    fun retry() {
        loadMonth(_state.value.selectedMonth, force = true)
    }

    private fun loadMonth(month: ProfitMonth, force: Boolean = false) {
        loadJob?.cancel()
        val session = AppContext.accountState.value
        val account = session.account
        val sessionChanged = !isCurrent(cacheSession)
        if (sessionChanged) {
            cache.clear()
            hasLoadedSettlements = false
        }
        if (force) {
            cache.remove(month)
            hasLoadedSettlements = false
        }
        cacheSession = session
        val cached = cache[month]
        val useSnapshot = account != null && isEcoFeeReverseSupported(month) && isMonthClosed(month)
        _state.update {
            it.copy(
                selectedMonth = month,
                profitData = cached ?: ProfitData(),
                ecoFeeProfitData = ProfitData(),
                isLoading = cached == null || useSnapshot,
                errorMessage = null,
                settlement = null,
                isSettlementLoading = account != null,
                settlementError = if (account == null) "账号信息未就绪，请重试" else null,
                isEnterprise = session.userInfo?.isEnterprise ?: (!sessionChanged && it.isEnterprise),
                ecoFeeHistory = if (sessionChanged) emptyList() else it.ecoFeeHistory
            )
        }

        loadJob = viewModelScope.launch {
            val settlementRequest = account?.let { async { loadSettlement(account, month) } }
            val profit = loadProfit(session, month, cached, useSnapshot, force)
            val settlements = settlementRequest?.await()
            if (profit == null || settlements == null || !isCurrent(session)) return@launch
            try {
                ensureActive()
                ecoFeeRecordRepository.saveReverseResult(settlements, month, profit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("保存生态费记录失败", e)
            }
        }
    }

    private suspend fun loadSettlement(account: AccountSession, month: ProfitMonth): EcoFeeSettlements? {
        val cached = if (hasLoadedSettlements) ecoFeeRecordRepository.latestSettlements(account) else null
        val settlements = cached ?: run {
            val result = ecoFeeRecordRepository.fetchSettlements(account) { incomeRepository.getIncome("pe") }
            currentCoroutineContext().ensureActive()
            if (account != AppContext.currentAccount) return null
            when (result) {
                is NetworkState.Success -> checkNotNull(result.data)

                is NetworkState.Error -> {
                    Logger.e("收益详情获取结算数据失败: ${result.msg}", result.e)
                    _state.update {
                        it.copy(isSettlementLoading = false, settlementError = "结算数据获取失败，请重试")
                    }
                    return null
                }
            }
        }
        currentCoroutineContext().ensureActive()
        if (account != AppContext.currentAccount) return null
        hasLoadedSettlements = true
        val settlement = settlements.bills.uniqueByMonth[month]
        val error = if (settlements.bills.isAmbiguous(month)) "该月有多张 PE 结算单，生态费待复核" else null
        _state.update { it.copy(settlement = settlement, isSettlementLoading = false, settlementError = error) }
        return settlements
    }

    private suspend fun loadProfit(
        session: AccountState,
        month: ProfitMonth,
        cached: ProfitData?,
        useSnapshot: Boolean,
        force: Boolean
    ): ProfitData? {
        val account = session.account
        val snapshot: ProfitData?
        val data: ProfitData
        try {
            snapshot = if (useSnapshot && account != null) {
                ecoFeeRecordRepository.getSnapshot(account.nickname, month)
            } else null
            data = cached ?: snapshot.takeUnless { force } ?: computeMonthProfit(month.year, month.month)
            currentCoroutineContext().ensureActive()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (isCurrent(session)) {
                Logger.e("收益详情加载失败", e)
                _state.update { it.copy(isLoading = false, errorMessage = "收益加载失败，请重试") }
            }
            return null
        }
        if (!isCurrent(session)) return null
        val feeSnapshot = if (snapshot == null && useSnapshot && account != null) {
            try {
                ecoFeeRecordRepository.saveSnapshot(account, month, data)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("保存收益快照失败", e)
                null
            }
        } else {
            snapshot
        }
        currentCoroutineContext().ensureActive()
        if (!isCurrent(session)) return null
        if (data.isFlowComplete) cache[month] = data
        val feeData = feeSnapshot ?: data
        _state.update { it.copy(profitData = data, ecoFeeProfitData = feeData, isLoading = false) }
        return feeData.takeIf { data.isFlowComplete }
    }

    private fun isCurrent(session: AccountState): Boolean {
        val current = AppContext.accountState.value
        return current.generation == session.generation && current.account == session.account
    }

    private fun isMonthClosed(month: ProfitMonth): Boolean {
        val today = Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Shanghai")).date
        return isMonthClosed(month, today)
    }
}
