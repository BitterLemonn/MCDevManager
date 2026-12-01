package com.lemon.mcdevmanagermp.data.repository

import androidx.room.immediateTransaction
import androidx.room.useWriterConnection
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.db.AppDatabase
import com.lemon.mcdevmanagermp.data.db.entity.ArchivedWorkEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

/**
 * 本地作品归档仓储：负责按账号读写已归档的作品 ID 集合。
 */
interface ArchivedWorkRepository {
    fun observeArchivedItemIds(accountKey: String): Flow<Set<String>>
    suspend fun setArchived(accountKey: String, itemIds: Set<String>, archived: Boolean)
}

class ArchivedWorkRepositoryImpl(
    private val database: () -> AppDatabase = { AppContext.database }
) : ArchivedWorkRepository {
    companion object {
        val INSTANCE: ArchivedWorkRepository by lazy { ArchivedWorkRepositoryImpl() }
    }

    override fun observeArchivedItemIds(accountKey: String): Flow<Set<String>> = flow {
        emitAll(database().archivedWorkDao().observeArchivedItemIds(accountKey).map { it.toSet() })
    }

    override suspend fun setArchived(accountKey: String, itemIds: Set<String>, archived: Boolean) {
        require(accountKey.isNotBlank())
        require(itemIds.isNotEmpty() && itemIds.none { it.isBlank() })
        val db = database()
        val dao = db.archivedWorkDao()
        val now = Clock.System.now().toEpochMilliseconds()
        db.useWriterConnection { writer ->
            writer.immediateTransaction {
                if (archived) {
                    dao.upsertAll(itemIds.map { ArchivedWorkEntity(accountKey, it, now) })
                } else {
                    dao.deleteAll(accountKey, itemIds.toList())
                }
            }
        }
    }
}
