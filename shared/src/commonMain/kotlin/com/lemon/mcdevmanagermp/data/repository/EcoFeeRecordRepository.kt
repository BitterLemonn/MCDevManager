package com.lemon.mcdevmanagermp.data.repository

import androidx.room.RoomRawQuery
import androidx.room.Transactor
import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.lemon.mcdevmanagermp.data.common.AccountSession
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.db.AppDatabase
import com.lemon.mcdevmanagermp.data.db.dao.EcoFeeRecordDao
import com.lemon.mcdevmanagermp.data.db.dao.EcoFeeRating
import com.lemon.mcdevmanagermp.data.db.entity.EcoFeeRecordEntity
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.domain.main.ProfitMonth
import com.lemon.mcdevmanagermp.utils.Logger
import com.lemon.mcdevmanagermp.utils.ProfitData
import com.lemon.mcdevmanagermp.utils.reverseEcoFeeRate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.time.Clock

/**
 * 结算单 dataMonth 规范化为 yyyy-MM；无法解析时返回 null。
 * 兼容 "2026-10"、"2026-1"、"202610" 等格式。
 */
internal fun normalizeMonthKey(dataMonth: String): String? {
    val digits = dataMonth.filter { it.isDigit() }
    if (digits.length < 5) return null
    val year = digits.substring(0, 4).toIntOrNull() ?: return null
    val month = digits.substring(4).take(2).toIntOrNull() ?: return null
    if (month !in 1..12) return null
    return monthKey(ProfitMonth(year, month))
}

internal fun monthKey(month: ProfitMonth): String =
    "${month.year.toString().padStart(4, '0')}-${month.month.toString().padStart(2, '0')}"

/** 结算单 dataMonth 解析为 [ProfitMonth]；无法解析时返回 null。 */
internal fun parseMonthKey(dataMonth: String): ProfitMonth? {
    val key = normalizeMonthKey(dataMonth) ?: return null
    val year = key.substring(0, 4).toIntOrNull() ?: return null
    val month = key.substring(5).toIntOrNull() ?: return null
    return ProfitMonth(year, month)
}

internal class PeSettlements(settlements: List<IncomeVO>) {
    private val byMonth = settlements.asSequence()
        .filter { it.platform == "pe" }
        .mapNotNull { bill -> parseMonthKey(bill.dataMonth)?.let { it to bill } }
        .groupBy({ it.first }, { it.second })

    val uniqueByMonth: Map<ProfitMonth, IncomeVO> = byMonth.mapNotNull { (month, bills) ->
        val bill = bills.singleOrNull()
            ?: bills.distinct().singleOrNull()?.takeIf { it.id.isNotBlank() }
        bill?.let { month to it }
    }.toMap()

    fun isAmbiguous(month: ProfitMonth): Boolean = month in byMonth && month !in uniqueByMonth
}

internal class EcoFeeSettlements(
    val account: AccountSession,
    val requestId: Long,
    val bills: PeSettlements
)

/** 现行分成与生态费结算模式的起始月份；早于此月份的结算模式不同，不进行生态费反推 */
internal val ECO_FEE_REVERSE_START_MONTH = ProfitMonth(2026, 1)

/** 指定月份是否适用于现行生态费反推模型 */
internal fun isEcoFeeReverseSupported(month: ProfitMonth): Boolean =
    month >= ECO_FEE_REVERSE_START_MONTH

/**
 * 结算单税前收益换算为反推生态费的输入口径：结算单 income 已包含畅玩计划收益，
 * 而预估公式（分成 + 模组激励 + 流水激励）不包含，需剔除后再反推。
 */
internal val IncomeVO.reverseInputIncome: Double?
    get() {
        val gross = income.toDoubleOrNull() ?: return null
        val playPlan = playPlanIncome.toDoubleOrNull() ?: return null
        return (gross - playPlan).takeIf { it.isFinite() }
    }

internal enum class EcoFeeSaveResult {
    SAVED,
    NEEDS_FLOW,
    SKIPPED
}

/**
 * 每月生态费记录存取：计算周期截止后保存该月预估数据快照，
 * 结算单出账后用快照反推生态费，历史记录供收益结算界面展示费率。
 */
internal class EcoFeeRecordRepository(
    private val database: () -> AppDatabase = { AppContext.database }
) {
    companion object {
        val INSTANCE by lazy { EcoFeeRecordRepository() }
    }

    private val requestSequence = MutableStateFlow(0L)
    private val settlementMutex = Mutex()
    private var acceptedSettlements: EcoFeeSettlements? = null

    suspend fun fetchSettlements(
        account: AccountSession,
        fetch: suspend () -> NetworkState<IncomeDetailVO>
    ): NetworkState<EcoFeeSettlements> {
        if (account != AppContext.currentAccount) return NetworkState.Error("登录会话已切换")
        val requestId = requestSequence.updateAndGet { it + 1 }
        val result = fetch()
        currentCoroutineContext().ensureActive()
        val data = when (result) {
            is NetworkState.Error -> return NetworkState.Error(result.msg, result.e)
            is NetworkState.Success -> result.data
        }
        if (data == null || data.count > data.incomes.size) {
            return NetworkState.Error("平台未返回完整结算单，请重试")
        }

        return settlementMutex.withLock {
            if (account != AppContext.currentAccount) return@withLock NetworkState.Error("登录会话已切换")
            val latest = acceptedSettlements?.takeIf { it.account == account }
            if (latest != null && latest.requestId > requestId) return@withLock NetworkState.Success(latest)

            val batch = EcoFeeSettlements(account, requestId, PeSettlements(data.incomes))
            try {
                markMissingSettlementsForReview(account, batch.bills.uniqueByMonth.keys)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Logger.e("标记生态费待复核失败", e)
            }
            currentCoroutineContext().ensureActive()
            if (account != AppContext.currentAccount) return@withLock NetworkState.Error("登录会话已切换")
            acceptedSettlements = batch
            NetworkState.Success(batch)
        }
    }

    suspend fun latestSettlements(account: AccountSession): EcoFeeSettlements? = settlementMutex.withLock {
        acceptedSettlements?.takeIf { it.account == account && account == AppContext.currentAccount }
    }

    /**
     * 计算周期截止后保存首份可用的预估快照，供结算后的费率复核使用。
     */
    suspend fun saveSnapshot(account: AccountSession, month: ProfitMonth, profitData: ProfitData): ProfitData? {
        if (!isEcoFeeReverseSupported(month) || !profitData.isUsableSnapshot()) return null
        val dataMonth = monthKey(month)
        return writeForAccount<ProfitData?>(account, null) { dao, _ ->
            val existing = dao.get(account.nickname, dataMonth)
            val snapshot = existing?.usableSnapshot()
            if (existing?.ecoFeeRate != null || snapshot != null) return@writeForAccount snapshot
            if (account != AppContext.currentAccount) return@writeForAccount null
            dao.upsert(
                EcoFeeRecordEntity(
                    accountKey = account.nickname,
                    dataMonth = dataMonth,
                    profitDataJson = encodeSnapshot(profitData),
                    updatedAt = Clock.System.now().toEpochMilliseconds()
                )
            )
            profitData
        }
    }

    /**
     * 用同月结算单校验费率。已有费率以原快照为准，新记录可使用完整的当月流水。
     */
    suspend fun saveReverseResult(
        batch: EcoFeeSettlements,
        month: ProfitMonth,
        profitData: ProfitData?
    ): EcoFeeSaveResult {
        val settlement = batch.bills.uniqueByMonth[month] ?: return EcoFeeSaveResult.SKIPPED
        if (!isEcoFeeReverseSupported(month) || settlement.platform != "pe" ||
            parseMonthKey(settlement.dataMonth) != month || profitData?.isFlowComplete == false
        ) return EcoFeeSaveResult.SKIPPED

        return settlementMutex.withLock {
            val latest = acceptedSettlements?.takeIf { it.account == batch.account }
            if (latest?.bills?.uniqueByMonth?.get(month) != settlement) return@withLock EcoFeeSaveResult.SKIPPED
            writeRate(batch.account, month, profitData, settlement)
        }
    }

    private suspend fun writeRate(
        account: AccountSession,
        month: ProfitMonth,
        profitData: ProfitData?,
        settlement: IncomeVO
    ): EcoFeeSaveResult {
        val dataMonth = monthKey(month)
        return writeForAccount(account, EcoFeeSaveResult.SKIPPED) { dao, writer ->
            val existing = dao.get(account.nickname, dataMonth)
            val savedSnapshot = existing?.usableSnapshot()
            val snapshot = if (existing?.ecoFeeRate != null) savedSnapshot
                else savedSnapshot ?: profitData?.takeIf { it.isUsableSnapshot() }
            val actualIncome = settlement.reverseInputIncome
            if (snapshot == null && existing?.ecoFeeRate == null && profitData == null && actualIncome != null) {
                return@writeForAccount EcoFeeSaveResult.NEEDS_FLOW
            }
            val rate = actualIncome?.let { snapshot?.reverseEcoFeeRate(it) }
            currentCoroutineContext().ensureActive()
            if (account != AppContext.currentAccount) return@writeForAccount EcoFeeSaveResult.SKIPPED
            if (snapshot == null || rate == null || rate !in 0.0..1.0) {
                if (existing?.ecoFeeRate != null) markReviewPending(dao, writer, existing)
                return@writeForAccount EcoFeeSaveResult.SKIPPED
            }
            val record = EcoFeeRecordEntity(
                accountKey = account.nickname,
                dataMonth = dataMonth,
                profitDataJson = if (savedSnapshot != null) existing.profitDataJson else encodeSnapshot(snapshot),
                ecoFeeRate = rate,
                ecoFeeAmount = snapshot.sumProfit / 100.0 * rate,
                actualIncome = actualIncome,
                playPlanIncome = settlement.playPlanIncome.toDoubleOrNull(),
                updatedAt = existing?.updatedAt ?: 0
            )
            val reviewCleared = writer.setReviewPending(account.nickname, dataMonth, pending = false)
            if (record != existing) {
                dao.upsert(record.copy(updatedAt = Clock.System.now().toEpochMilliseconds()))
            } else if (reviewCleared) {
                dao.upsert(record)
            } else {
                return@writeForAccount EcoFeeSaveResult.SKIPPED
            }
            EcoFeeSaveResult.SAVED
        }
    }

    private suspend fun markMissingSettlementsForReview(account: AccountSession, settledMonths: Set<ProfitMonth>) {
        writeForAccount(account, Unit) { dao, writer ->
            for (record in dao.getRatedByAccount(account.nickname)) {
                val month = parseMonthKey(record.dataMonth) ?: continue
                if (!isEcoFeeReverseSupported(month) || month in settledMonths) continue
                currentCoroutineContext().ensureActive()
                if (account != AppContext.currentAccount) return@writeForAccount
                markReviewPending(dao, writer, record)
            }
        }
    }

    /** 读取某月可用的预估快照。 */
    suspend fun getSnapshot(accountKey: String, month: ProfitMonth): ProfitData? =
        database().ecoFeeRecordDao().get(accountKey, monthKey(month))?.usableSnapshot()

    suspend fun getRated(accountKey: String): List<EcoFeeRating> =
        database().ecoFeeRecordDao().getRatedHistory(ratedHistoryQuery(accountKey)).supportedRecords()

    fun observeRated(accountKey: String): Flow<List<EcoFeeRating>> = flow {
        emitAll(database().ecoFeeRecordDao().observeRatedHistory(ratedHistoryQuery(accountKey)).map { it.supportedRecords() })
    }

    private suspend fun <T> writeForAccount(
        account: AccountSession,
        skipped: T,
        write: suspend (EcoFeeRecordDao, Transactor) -> T
    ): T {
        if (account != AppContext.currentAccount) return skipped
        val db = database()
        return db.useWriterConnection { writer ->
            writer.immediateTransaction {
                if (account == AppContext.currentAccount) write(db.ecoFeeRecordDao(), writer) else skipped
            }
        }
    }

    private suspend fun markReviewPending(dao: EcoFeeRecordDao, writer: Transactor, record: EcoFeeRecordEntity) {
        if (writer.setReviewPending(record.accountKey, record.dataMonth, pending = true)) {
            // 让 Room 刷新订阅此月份的费率记录。
            dao.upsert(record)
        }
    }

    private suspend fun Transactor.setReviewPending(accountKey: String, dataMonth: String, pending: Boolean): Boolean {
        val sql = if (pending) "INSERT OR IGNORE INTO eco_fee_review (accountKey, dataMonth) VALUES (?, ?)"
        else "DELETE FROM eco_fee_review WHERE accountKey = ? AND dataMonth = ?"
        usePrepared(sql) {
            it.bindText(1, accountKey)
            it.bindText(2, dataMonth)
            it.step()
        }
        return usePrepared("SELECT changes()") { it.step() && it.getLong(0) > 0 }
    }

    private fun ratedHistoryQuery(accountKey: String) = RoomRawQuery(
        sql = """
            SELECT fee.dataMonth, fee.ecoFeeRate, fee.ecoFeeAmount, review.dataMonth IS NOT NULL AS needsReview
            FROM eco_fee_record AS fee
            LEFT JOIN eco_fee_review AS review
              ON fee.accountKey = review.accountKey AND fee.dataMonth = review.dataMonth
            WHERE fee.accountKey = ? AND fee.ecoFeeRate IS NOT NULL
            ORDER BY fee.dataMonth DESC
        """.trimIndent(),
        onBindStatement = { it.bindText(1, accountKey) }
    )

    private fun List<EcoFeeRating>.supportedRecords(): List<EcoFeeRating> =
        filter { record -> parseMonthKey(record.dataMonth)?.let(::isEcoFeeReverseSupported) == true }

    private fun EcoFeeRecordEntity.usableSnapshot(): ProfitData? =
        runCatching { JSONConverter.decodeFromString(ProfitData.serializer(), profitDataJson) }
            .getOrNull()?.takeIf { it.isUsableSnapshot() }

    private fun ProfitData.isUsableSnapshot(): Boolean =
        isFlowComplete && sumProfit.isFinite() && sumProfit > 0 &&
            developerProfit.isFinite() && developerProfit > 0

    private fun encodeSnapshot(profitData: ProfitData): String =
        JSONConverter.encodeToString(ProfitData.serializer(), profitData)
}
