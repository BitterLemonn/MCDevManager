package com.lemon.mcdevmanagermp.data.db

import androidx.room.Room
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.lemon.mcdevmanagermp.data.db.entity.AccountEntity
import com.lemon.mcdevmanagermp.data.db.entity.ArchivedWorkEntity
import com.lemon.mcdevmanagermp.data.db.entity.EcoFeeRecordEntity
import com.lemon.mcdevmanagermp.data.repository.EcoFeeRecordRepository
import com.lemon.mcdevmanagermp.data.vo.netease.income.IncomeVO
import com.lemon.mcdevmanagermp.domain.main.ProfitMonth
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.LocalDate
import java.nio.file.Files
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppDatabaseMigrationTest {

    @Test
    fun v10UpgradeRepairsTheWrongSeptemberRateWithItsOriginalSnapshot() = withHotfixTestMain {
        val account = selectTestAccount("test-account")
        val september = ProfitMonth(2026, 9)
        val today = LocalDate(2026, 11, 27)
        val snapshot = """{ "sumProfit": 10000.0, "developerProfit": 3500.0, "emeraldModDiamonds": {"绿宝石作品": 900000.0} }"""
        val wrongSeptember = EcoFeeRecordEntity(
            accountKey = account.nickname,
            dataMonth = "2026-09",
            profitDataJson = snapshot,
            ecoFeeRate = 0.4,
            ecoFeeAmount = 40.0,
            actualIncome = 30.0,
            playPlanIncome = 12.0,
            updatedAt = 123
        )
        val goodAugust = wrongSeptember.copy(
            dataMonth = "2026-08", ecoFeeRate = 0.5, ecoFeeAmount = 50.0, actualIncome = 25.0
        )
        val otherAccount = wrongSeptember.copy(accountKey = "other-account")
        val badSnapshot = wrongSeptember.copy(dataMonth = "2026-10", profitDataJson = "{}")
        val augustBill = IncomeVO(dataMonth = "2026-8", income = "37.00", playPlanIncome = "12.00")
        val septemberBill = IncomeVO(dataMonth = "202609", income = "52.00", playPlanIncome = "12.00")
        val octoberBill = septemberBill.copy(dataMonth = "2026-10")

        HotfixTestDatabase().use { fixture ->
            BundledSQLiteDriver().open(fixture.path).use { connection ->
                createV9Database(connection)
                MIGRATION_9_10.migrate(connection)
                for (record in listOf(goodAugust, wrongSeptember, otherAccount, badSnapshot)) {
                    insertV10EcoFeeRecord(connection, record)
                }
                connection.execSQL("INSERT INTO archived_work VALUES ('test-account', 'archive-work', 123)")
                connection.execSQL("PRAGMA user_version = 10")
            }

            fixture.open { db ->
                val dao = db.ecoFeeRecordDao()
                assertEquals(wrongSeptember, dao.get(account.nickname, "2026-09"))
                assertEquals(listOf("archive-work"), db.archivedWorkDao().getArchivedItemIds(account.nickname))
                val repository = EcoFeeRecordRepository { db }
                val sync = hotfixMainUseCase(repository)

                val missingSeptember = repository.receiveTestSettlements(account, listOf(augustBill, octoberBill))
                assertEquals(emptyList(), sync.syncEcoFeeRecords(missingSeptember, today))
                assertEquals(wrongSeptember, dao.get(account.nickname, "2026-09"))
                assertEquals(badSnapshot, dao.get(account.nickname, "2026-10"))
                assertEquals(
                    setOf("2026-09", "2026-10"),
                    repository.getRated(account.nickname).filter { it.needsReview }.map { it.dataMonth }.toSet()
                )

                val settlements = repository.receiveTestSettlements(account, listOf(augustBill, septemberBill, octoberBill))
                assertEquals(listOf(september), sync.syncEcoFeeRecords(settlements, today))
                val repaired = assertNotNull(dao.get(account.nickname, "2026-09"))
                assertEquals(0.2, assertNotNull(repaired.ecoFeeRate), 1e-9)
                assertEquals(20.0, assertNotNull(repaired.ecoFeeAmount), 1e-9)
                assertEquals(snapshot, repaired.profitDataJson)
                assertEquals(40.0, repaired.actualIncome)
                assertEquals(12.0, repaired.playPlanIncome)
                assertFalse(repository.getRated(account.nickname).first { it.dataMonth == "2026-09" }.needsReview)
                assertEquals(goodAugust, dao.get(account.nickname, "2026-08"))
                assertEquals(otherAccount, dao.get(otherAccount.accountKey, "2026-09"))
                assertEquals(emptyList(), sync.syncEcoFeeRecords(settlements, today))
                assertEquals(repaired, dao.get(account.nickname, "2026-09"))
            }

            fixture.open { db ->
                val dao = db.ecoFeeRecordDao()
                val reopened = assertNotNull(dao.get(account.nickname, "2026-09"))
                assertEquals(0.2, assertNotNull(reopened.ecoFeeRate), 1e-9)
                assertEquals(snapshot, reopened.profitDataJson)
                val repository = EcoFeeRecordRepository { db }
                assertTrue(repository.getRated(account.nickname).first { it.dataMonth == "2026-10" }.needsReview)
                assertEquals(goodAugust, dao.get(account.nickname, "2026-08"))
                assertEquals(otherAccount, dao.get(otherAccount.accountKey, "2026-09"))
            }
        }
    }

    @Test
    fun v11PreviewReturnsToReleaseSchemaAndKeepsReviewState() = withHotfixTestMain {
        val nickname = "test-account"
        val previewRecord = EcoFeeRecordEntity(
            accountKey = nickname, dataMonth = "2026-09", profitDataJson = "{}",
            ecoFeeRate = 0.4, ecoFeeAmount = 40.0, actualIncome = 30.0, playPlanIncome = 12.0, updatedAt = 123
        )
        HotfixTestDatabase().use { fixture ->
            val driver = BundledSQLiteDriver()
            driver.open(fixture.path).use { connection ->
                createV9Database(connection)
                MIGRATION_9_10.migrate(connection)
                insertV10EcoFeeRecord(connection, previewRecord)
                connection.execSQL("ALTER TABLE eco_fee_record ADD COLUMN needsReview INTEGER NOT NULL DEFAULT 0")
                connection.execSQL("UPDATE eco_fee_record SET needsReview = 1")
                connection.execSQL("INSERT INTO archived_work VALUES ('test-account', 'archive-work', 123)")
                connection.execSQL("PRAGMA user_version = 11")
            }

            fixture.open { db ->
                val repository = EcoFeeRecordRepository { db }
                assertEquals(previewRecord, db.ecoFeeRecordDao().get(nickname, "2026-09"))
                assertTrue(repository.getRated(nickname).single().needsReview)
            }

            // 模拟发布版直接打开 v10 数据库，不注册热修的回调或迁移。
            val legacy = Room.databaseBuilder<AppDatabase>(
                name = fixture.path, factory = AppDatabaseConstructor::initialize
            ).setDriver(driver).build()
            try {
                assertEquals(nickname, legacy.accountDao().getAllAccounts().single().nickname)
                assertEquals(listOf("archive-work"), legacy.archivedWorkDao().getArchivedItemIds(nickname))
                assertEquals(previewRecord, legacy.ecoFeeRecordDao().get(nickname, "2026-09"))
            } finally {
                legacy.close()
            }
        }
    }

    @Test
    fun v9UpgradeClearsEcoFeeRecordsAndPreservesAccounts() = runBlocking {
        val tempDirectory = Files.createTempDirectory("mcdev-db-migration-").toFile()
        try {
            val dbPath = tempDirectory.resolve("migration.db").absolutePath
            val driver = BundledSQLiteDriver()
            driver.open(dbPath).use { connection -> createV9Database(connection) }

            val database = Room.databaseBuilder<AppDatabase>(
                name = dbPath,
                factory = AppDatabaseConstructor::initialize
            ).setDriver(driver)
                .addAppDatabaseMigrations()
                .build()
            try {
                assertEquals(
                    listOf(AccountEntity(id = 1, nickname = "test-account", cookiesJson = "{}", lastLoginTime = 123)),
                    database.accountDao().getAllAccounts()
                )

                val feeDao = database.ecoFeeRecordDao()
                assertNull(feeDao.get("test-account", "2026-09"))
                assertNull(feeDao.get("test-account", "2026-10"))

                val recalculated = EcoFeeRecordEntity(
                    accountKey = "test-account",
                    dataMonth = "2026-09",
                    profitDataJson = "{}",
                    ecoFeeRate = 0.3,
                    updatedAt = 456
                )
                feeDao.upsert(recalculated)
                assertEquals(recalculated, feeDao.get("test-account", "2026-09"))

                val archiveDao = database.archivedWorkDao()
                archiveDao.upsertAll(
                    listOf(
                        ArchivedWorkEntity(accountKey = "test-account", itemId = "460001", archivedAt = 100),
                        ArchivedWorkEntity(accountKey = "test-account", itemId = "460002", archivedAt = 200),
                        ArchivedWorkEntity(accountKey = "other-account", itemId = "460099", archivedAt = 300)
                    )
                )
                assertEquals(listOf("460002", "460001"), archiveDao.getArchivedItemIds("test-account"))
                assertEquals(listOf("460099"), archiveDao.getArchivedItemIds("other-account"))
                archiveDao.delete("test-account", "460002")
                assertEquals(listOf("460001"), archiveDao.getArchivedItemIds("test-account"))
            } finally {
                database.close()
            }
        } finally {
            tempDirectory.deleteRecursively()
        }
    }

    private fun insertV10EcoFeeRecord(connection: SQLiteConnection, record: EcoFeeRecordEntity) {
        connection.prepare("INSERT INTO eco_fee_record VALUES (?, ?, ?, ?, ?, ?, ?, ?)").use { statement ->
            statement.bindText(1, record.accountKey)
            statement.bindText(2, record.dataMonth)
            statement.bindText(3, record.profitDataJson)
            statement.bindDouble(4, checkNotNull(record.ecoFeeRate))
            statement.bindDouble(5, checkNotNull(record.ecoFeeAmount))
            statement.bindDouble(6, checkNotNull(record.actualIncome))
            statement.bindDouble(7, checkNotNull(record.playPlanIncome))
            statement.bindLong(8, record.updatedAt)
            statement.step()
        }
    }

    private fun createV9Database(connection: SQLiteConnection) {
        connection.execSQL(
            """
            CREATE TABLE account (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, nickname TEXT NOT NULL,
                cookiesJson TEXT NOT NULL, lastLoginTime INTEGER NOT NULL, headImg TEXT,
                email TEXT NOT NULL DEFAULT '', password TEXT NOT NULL DEFAULT '',
                rememberPassword INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TABLE promotion_template (
                id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, name TEXT NOT NULL,
                extra TEXT NOT NULL, activity TEXT NOT NULL, feature TEXT NOT NULL,
                updateContent TEXT NOT NULL, promoImageUrl TEXT NOT NULL DEFAULT '',
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TABLE day_detail_config (
                accountKey TEXT NOT NULL, platform TEXT NOT NULL, dateSpanDays INTEGER NOT NULL,
                selectedIIDs TEXT NOT NULL, updatedAt INTEGER NOT NULL, PRIMARY KEY (accountKey, platform)
            )
            """.trimIndent()
        )
        connection.execSQL(
            """
            CREATE TABLE eco_fee_record (
                accountKey TEXT NOT NULL, dataMonth TEXT NOT NULL, profitDataJson TEXT NOT NULL,
                ecoFeeRate REAL, ecoFeeAmount REAL, actualIncome REAL, playPlanIncome REAL,
                updatedAt INTEGER NOT NULL, PRIMARY KEY (accountKey, dataMonth)
            )
            """.trimIndent()
        )
        connection.execSQL(
            "INSERT INTO account (id, nickname, cookiesJson, lastLoginTime) VALUES (1, 'test-account', '{}', 123)"
        )
        connection.execSQL(
            """
            INSERT INTO eco_fee_record (accountKey, dataMonth, profitDataJson, ecoFeeRate, updatedAt)
            VALUES ('test-account', '2026-09', '{}', 0.92, 123), ('test-account', '2026-10', '{}', NULL, 123)
            """.trimIndent()
        )
        connection.execSQL("PRAGMA user_version = 9")
    }
}
