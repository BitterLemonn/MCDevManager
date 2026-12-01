package com.lemon.mcdevmanagermp.data.db

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.lemon.mcdevmanagermp.data.common.AccountSession
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.repository.AnalyzeRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.EcoFeeRecordRepository
import com.lemon.mcdevmanagermp.data.repository.EcoFeeSettlements
import com.lemon.mcdevmanagermp.data.repository.ResourceRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.UserRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceListVO
import com.lemon.mcdevmanagermp.data.vo.netease.user.UserInfoVO
import com.lemon.mcdevmanagermp.domain.analyze.AnalyzeRepository
import com.lemon.mcdevmanagermp.domain.main.MainUseCase
import com.lemon.mcdevmanagermp.domain.resource.GetResourceListUseCase
import com.lemon.mcdevmanagermp.domain.resource.ResourceRepository
import java.io.Closeable
import java.nio.file.Files
import java.util.concurrent.Executors
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout

internal class HotfixTestDatabase : Closeable {
    private val directory = Files.createTempDirectory("mcdev-hotfix-").toFile()
    val path = directory.resolve("hotfix.db").absolutePath

    suspend fun <T> open(block: suspend (AppDatabase) -> T): T {
        val database = Room.databaseBuilder<AppDatabase>(
            name = path,
            factory = AppDatabaseConstructor::initialize
        ).setDriver(BundledSQLiteDriver()).addAppDatabaseMigrations().build()
        return try {
            block(database)
        } finally {
            database.close()
        }
    }

    override fun close() {
        directory.deleteRecursively()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
internal fun <T> withHotfixTestMain(block: suspend CoroutineScope.() -> T): T =
    Executors.newSingleThreadExecutor().asCoroutineDispatcher().use { main ->
        Dispatchers.setMain(main)
        try {
            runBlocking(main) { withTimeout(20_000, block) }
        } finally {
            AppContext.resetAccountSession()
            Dispatchers.resetMain()
        }
    }

internal fun selectTestAccount(nickname: String): AccountSession {
    AppContext.resetAccountSession()
    AppContext.updateUserInfo(
        AppContext.accountState.value.generation,
        UserInfoVO(
            exp = 0,
            level = 1,
            nickname = nickname,
            income = "0",
            onSaleItemCount = 0,
            curMonthIncentiveFund = 0.0,
            unExtractIncome = "0",
            prerequisiteSwitch = false
        )
    )
    return checkNotNull(AppContext.currentAccount)
}

internal suspend fun EcoFeeRecordRepository.receiveTestSettlements(
    account: AccountSession,
    bills: List<IncomeVO>
): EcoFeeSettlements {
    val result = fetchSettlements(account) {
        NetworkState.Success(IncomeDetailVO(count = bills.size, incomes = bills))
    }
    return checkNotNull((result as? NetworkState.Success)?.data)
}

internal fun hotfixMainUseCase(repository: EcoFeeRecordRepository): MainUseCase {
    val resources = object : ResourceRepository by ResourceRepositoryImpl.INSTANCE {
        override suspend fun getResources(platform: String, itemName: String?, mcStatus: Int?): NetworkState<ResourceListVO> =
            error("The fixture has a stored snapshot")
    }
    val analyze = object : AnalyzeRepository by AnalyzeRepositoryImpl.INSTANCE {
        override suspend fun getLobbyIncomeResources(): Nothing = error("The fixture has a stored snapshot")
    }
    return MainUseCase(
        UserRepositoryImpl.INSTANCE,
        analyze,
        GetResourceListUseCase(resources),
        ecoFeeRecordRepository = repository
    )
}
