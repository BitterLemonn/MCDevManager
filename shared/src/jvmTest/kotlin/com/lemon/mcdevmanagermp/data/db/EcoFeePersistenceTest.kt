package com.lemon.mcdevmanagermp.data.db

import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.repository.EcoFeeRecordRepository
import com.lemon.mcdevmanagermp.data.repository.EcoFeeSaveResult
import com.lemon.mcdevmanagermp.data.repository.EcoFeeSettlements
import com.lemon.mcdevmanagermp.data.repository.IncomeRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.domain.income.IncomeRepository
import com.lemon.mcdevmanagermp.domain.main.ProfitMonth
import com.lemon.mcdevmanagermp.ui.pages.incomeDetail.IncomeDetailViewModel
import com.lemon.mcdevmanagermp.utils.ProfitData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class EcoFeePersistenceTest {
    private val august = ProfitMonth(2026, 8)
    private val september = ProfitMonth(2026, 9)
    private val augustBill = IncomeVO(id = "august", dataMonth = "2026-08", income = "30.00")
    private val septemberBill = IncomeVO(id = "september", dataMonth = "2026-09", income = "52.00", playPlanIncome = "12.00")
    private val flow = ProfitData(sumProfit = 10_000.0, developerProfit = 3_500.0)
    private val today = LocalDate(2026, 11, 27)

    @Test
    fun rejectsMismatchedBillsAndIncompleteFlowAndKeepsSnapshotDuringConcurrentWrites() = withHotfixTestMain {
        val staleAccount = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                val staleBatch = repository.receiveTestSettlements(staleAccount, listOf(septemberBill))
                val account = selectTestAccount("fee-user")
                val incomplete = flow.copy(isFlowComplete = false)
                repository.saveSnapshot(account, september, incomplete)
                val otherMonth = repository.receiveTestSettlements(account, listOf(augustBill))
                assertEquals(EcoFeeSaveResult.SKIPPED, repository.saveReverseResult(otherMonth, september, flow))
                val otherPlatform = repository.receiveTestSettlements(account, listOf(septemberBill.copy(platform = "pc")))
                assertEquals(
                    EcoFeeSaveResult.SKIPPED,
                    repository.saveReverseResult(otherPlatform, september, flow)
                )
                val batch = repository.receiveTestSettlements(account, listOf(septemberBill))
                assertEquals(EcoFeeSaveResult.SKIPPED, repository.saveReverseResult(batch, september, incomplete))
                assertEquals(EcoFeeSaveResult.SKIPPED, repository.saveReverseResult(staleBatch, september, flow))
                assertNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))

                repository.saveSnapshot(account, september, flow)
                val newSnapshot = flow.copy(sumProfit = 20_000.0, developerProfit = 7_000.0)
                coroutineScope {
                    launch { repository.saveSnapshot(account, september, newSnapshot) }
                    launch { repository.saveReverseResult(batch, september, newSnapshot) }
                }
                assertEquals(flow, repository.getSnapshot(account.nickname, september))
                val record = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                assertEquals(0.2, assertNotNull(record.ecoFeeRate), 1e-9)
            }
        }
    }

    @Test
    fun switchingMonthsClearsTheOldBillAndIgnoresSupersededRequests() = withHotfixTestMain {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                repository.saveSnapshot(account, august, flow)
                repository.saveSnapshot(account, september, flow)
                val income = ControlledIncomeRepository()
                val model = createModel(repository, income)
                try {
                    income.requests.receive().respond(augustBill)
                    model.awaitMonth(september)
                    model.selectMonth(august)
                    assertEquals(augustBill, model.awaitMonth(august))
                    repository.observeRated(account.nickname).first { rows -> rows.any { it.dataMonth == "2026-08" } }

                    model.selectMonth(september)
                    assertNull(model.state.value.settlement)
                    assertNull(model.awaitMonth(september))
                    assertNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09")?.ecoFeeRate)

                    model.retry()
                    val oldSeptemberRequest = income.requests.receive()
                    model.selectMonth(august)
                    val oldAugustRequest = income.requests.receive()
                    model.selectMonth(september)
                    income.requests.receive().respond(septemberBill)
                    assertEquals(septemberBill, model.awaitMonth(september))
                    repository.observeRated(account.nickname).first { rows -> rows.any { it.dataMonth == "2026-09" } }

                    oldAugustRequest.respond(augustBill)
                    oldSeptemberRequest.respond(septemberBill.copy(id = "stale", income = "42.00"))
                    yield()
                    assertEquals(septemberBill, model.state.value.settlement)
                    val record = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                    assertEquals(0.2, assertNotNull(record.ecoFeeRate), 1e-9)
                } finally {
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    @Test
    fun aResponseFromBeforeAnAccountSwitchCannotPopulateTheNewAccount() = withHotfixTestMain {
        val previous = selectTestAccount("previous")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                repository.saveSnapshot(previous, september, flow)
                val current = selectTestAccount("current")
                repository.saveSnapshot(current, september, flow)
                selectTestAccount("previous")
                val income = ControlledIncomeRepository()
                val model = createModel(repository, income)
                try {
                    val previousRequest = income.requests.receive()
                    selectTestAccount(current.nickname)
                    val currentRequest = income.requests.receive()
                    previousRequest.respond(septemberBill.copy(id = "wrong-account", income = "42.00"))
                    yield()
                    assertNull(model.state.value.settlement)
                    assertNull(db.ecoFeeRecordDao().get(current.nickname, "2026-09")?.ecoFeeRate)

                    currentRequest.respond(septemberBill)
                    assertEquals(septemberBill, model.awaitMonth(september))
                    val history = repository.observeRated(current.nickname).first { it.isNotEmpty() }
                    assertEquals(0.2, assertNotNull(history.single().ecoFeeRate), 1e-9)
                    assertNull(db.ecoFeeRecordDao().get(previous.nickname, "2026-09")?.ecoFeeRate)
                } finally {
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    @Test
    fun conflictingPeBillsKeepTheOriginalRateAndSnapshot() = withHotfixTestMain {
        val conflictingBill = septemberBill.copy(dataMonth = "202609", income = "62.00")
        assertUnverifiedBillsDoNotWriteRates(listOf(septemberBill, conflictingBill), isAmbiguous = true)
    }

    @Test
    fun aPcBillAloneCannotCreateOrReplaceAPeRate() = withHotfixTestMain {
        assertUnverifiedBillsDoNotWriteRates(listOf(septemberBill.copy(platform = "pc")), isAmbiguous = false)
    }

    @Test
    fun identicalRepetitionsOfAnIdentifiedPeBillCanStillConfirmTheRate() = withHotfixTestMain {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                repository.saveSnapshot(account, september, flow)
                val bills = listOf(septemberBill.copy(platform = "pc"), septemberBill, septemberBill.copy())
                val sync = hotfixMainUseCase(repository)
                val batch = repository.receiveTestSettlements(account, bills)
                assertEquals(listOf(september), sync.syncEcoFeeRecords(batch, today))
                val record = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                assertEquals(0.2, assertNotNull(record.ecoFeeRate), 1e-9)

                val income = ControlledIncomeRepository()
                val model = createModel(repository, income)
                try {
                    income.requests.receive().respond(*bills.toTypedArray())
                    assertEquals(septemberBill, model.awaitMonth(september))
                    assertNull(model.state.value.settlementError)
                } finally {
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    @Test
    fun aLateHomeResponseAndAnOlderAcceptedBatchCannotUndoTheDetailRate() = withHotfixTestMain {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                repository.saveSnapshot(account, september, flow)
                val olderBill = septemberBill.copy(income = "42.00")
                val olderBatch = repository.receiveTestSettlements(account, listOf(olderBill))
                val homeResponse = CompletableDeferred<IncomeDetailVO>()
                val homeRequest = async(start = CoroutineStart.UNDISPATCHED) {
                    repository.fetchSettlements(account) { NetworkState.Success(homeResponse.await()) }
                }

                val income = ControlledIncomeRepository()
                val model = createModel(repository, income)
                try {
                    income.requests.receive().respond(septemberBill)
                    assertEquals(septemberBill, model.awaitMonth(september))
                    repository.observeRated(account.nickname).first { it.isNotEmpty() }
                    val corrected = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                    assertEquals(0.2, assertNotNull(corrected.ecoFeeRate), 1e-9)

                    val sync = hotfixMainUseCase(repository)
                    assertEquals(emptyList(), sync.syncEcoFeeRecords(olderBatch, today))
                    homeResponse.complete(IncomeDetailVO(count = 1, incomes = listOf(olderBill)))
                    val latest = assertNotNull(assertIs<NetworkState.Success<EcoFeeSettlements>>(homeRequest.await()).data)
                    assertEquals(emptyList(), sync.syncEcoFeeRecords(latest, today))
                    assertEquals(corrected, db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                } finally {
                    homeRequest.cancel()
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    @Test
    fun aMissingOrIncompleteResponseLeavesConfirmedRatesVisible() = withHotfixTestMain {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                val confirmed = repository.receiveTestSettlements(account, listOf(septemberBill))
                assertEquals(EcoFeeSaveResult.SAVED, repository.saveReverseResult(confirmed, september, flow))
                val saved = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))

                for (response in listOf(null, IncomeDetailVO(count = 2, incomes = listOf(augustBill)))) {
                    assertIs<NetworkState.Error<*>>(repository.fetchSettlements(account) { NetworkState.Success(response) })
                    assertFalse(repository.getRated(account.nickname).single().needsReview)
                    assertEquals(saved, db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                }

                repository.receiveTestSettlements(account, emptyList())
                assertTrue(repository.getRated(account.nickname).single().needsReview)
                assertEquals(saved, db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
            }
        }
    }

    @Test
    fun manualRefreshLoadsLiveFlowAndKeepsTheOriginalFeeSnapshot() = withHotfixTestMain {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                repository.saveSnapshot(account, september, flow)
                val freshFlow = flow.copy(sumProfit = 20_000.0, developerProfit = 7_000.0)
                var flowRequests = 0
                val income = ControlledIncomeRepository()
                val model = createModel(repository, income) { year, month ->
                    assertEquals(september, ProfitMonth(year, month))
                    flowRequests++
                    freshFlow
                }
                try {
                    income.requests.receive().respond(septemberBill)
                    assertEquals(septemberBill, model.awaitMonth(september))
                    assertEquals(0, flowRequests)
                    repository.observeRated(account.nickname).first { it.isNotEmpty() }
                    val original = assertNotNull(db.ecoFeeRecordDao().get(account.nickname, "2026-09"))

                    model.retry()
                    income.requests.receive().respond(septemberBill)
                    assertEquals(septemberBill, model.awaitMonth(september))
                    assertEquals(1, flowRequests)
                    assertEquals(freshFlow, model.state.value.profitData)
                    assertEquals(flow, model.state.value.ecoFeeProfitData)
                    assertEquals(original, db.ecoFeeRecordDao().get(account.nickname, "2026-09"))
                    assertEquals(flow, repository.getSnapshot(account.nickname, september))
                } finally {
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    private suspend fun assertUnverifiedBillsDoNotWriteRates(septemberBills: List<IncomeVO>, isAmbiguous: Boolean) {
        val account = selectTestAccount("fee-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                val sync = hotfixMainUseCase(repository)
                val dao = db.ecoFeeRecordDao()
                val bills = listOf(augustBill) + septemberBills
                val augustBatch = repository.receiveTestSettlements(account, listOf(augustBill))
                repository.saveReverseResult(augustBatch, august, flow)
                val augustRecord = assertNotNull(dao.get(account.nickname, "2026-08"))
                repository.saveSnapshot(account, september, flow)
                val snapshot = assertNotNull(dao.get(account.nickname, "2026-09"))

                assertEquals(emptyList(), sync.syncEcoFeeRecords(repository.receiveTestSettlements(account, bills), today))
                assertEquals(snapshot, dao.get(account.nickname, "2026-09"))

                val income = ControlledIncomeRepository()
                val model = createModel(repository, income)
                try {
                    income.requests.receive().respond(*bills.toTypedArray())
                    assertNull(model.awaitMonth(september))
                    assertEquals(isAmbiguous, model.state.value.settlementError != null)
                    assertEquals(snapshot, dao.get(account.nickname, "2026-09"))

                    val originalBill = septemberBill.copy(income = "42.00")
                    val originalBills = listOf(augustBill, originalBill)
                    val originalBatch = repository.receiveTestSettlements(account, originalBills)
                    assertEquals(EcoFeeSaveResult.SAVED, repository.saveReverseResult(originalBatch, september, flow))
                    val original = assertNotNull(dao.get(account.nickname, "2026-09"))

                    model.retry()
                    income.requests.receive().respond(*bills.toTypedArray())
                    assertNull(model.awaitMonth(september))
                    assertEquals(original, dao.get(account.nickname, "2026-09"))
                    assertTrue(repository.getRated(account.nickname).first { it.dataMonth == "2026-09" }.needsReview)

                    repository.saveReverseResult(repository.receiveTestSettlements(account, originalBills), september, flow)
                    assertFalse(repository.getRated(account.nickname).first { it.dataMonth == "2026-09" }.needsReview)
                    assertEquals(emptyList(), sync.syncEcoFeeRecords(repository.receiveTestSettlements(account, bills), today))
                    assertEquals(original, dao.get(account.nickname, "2026-09"))
                    assertTrue(repository.getRated(account.nickname).first { it.dataMonth == "2026-09" }.needsReview)
                    assertEquals(augustRecord, dao.get(account.nickname, "2026-08"))
                } finally {
                    model.viewModelScope.cancel()
                    income.releasePendingRequests()
                }
            }
        }
    }

    private fun createModel(
        repository: EcoFeeRecordRepository,
        income: IncomeRepository,
        computeMonthProfit: suspend (Int, Int) -> ProfitData = { _, _ -> flow }
    ) =
        IncomeDetailViewModel(
            initialMonth = september,
            initialData = null,
            incomeRepository = income,
            ecoFeeRecordRepository = repository,
            computeMonthProfit = computeMonthProfit
        )

    private suspend fun IncomeDetailViewModel.awaitMonth(month: ProfitMonth): IncomeVO? =
        state.first { it.selectedMonth == month && !it.isLoading && !it.isSettlementLoading }.settlement

    private class ControlledIncomeRepository : IncomeRepository by IncomeRepositoryImpl.INSTANCE {
        val requests = Channel<IncomeRequest>(Channel.UNLIMITED)
        private val pending = mutableListOf<IncomeRequest>()

        override suspend fun getIncome(platform: String): NetworkState<IncomeDetailVO> {
            val request = IncomeRequest()
            pending += request
            requests.send(request)
            val bills = withContext(NonCancellable) { request.response.await() }
            request.returned.complete(Unit)
            return NetworkState.Success(IncomeDetailVO(count = bills.size, incomes = bills))
        }

        fun releasePendingRequests() {
            pending.forEach { it.response.complete(emptyList()) }
        }
    }

    private class IncomeRequest {
        val response = CompletableDeferred<List<IncomeVO>>()
        val returned = CompletableDeferred<Unit>()

        suspend fun respond(vararg bills: IncomeVO) {
            response.complete(bills.toList())
            returned.await()
        }
    }
}
