package com.lemon.mcdevmanagermp.data.db

import androidx.lifecycle.viewModelScope
import androidx.room.useWriterConnection
import com.lemon.mcdevmanagermp.data.common.AppContext
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.repository.ArchivedWorkRepositoryImpl
import com.lemon.mcdevmanagermp.data.repository.ResourceRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceListVO
import com.lemon.mcdevmanagermp.data.vo.netease.work.SubmissionQuotaVO
import com.lemon.mcdevmanagermp.domain.resource.GetResourceListUseCase
import com.lemon.mcdevmanagermp.domain.resource.ResourceRepository
import com.lemon.mcdevmanagermp.domain.work.WorkManageUseCase
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageAction
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageEffect
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManageViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class ArchivedWorkPersistenceTest {
    private val existing = ResourceData(itemId = "existing", itemName = "已归档作品")
    private val active = ResourceData(itemId = "active", itemName = "活跃作品")
    private val blocked = ResourceData(itemId = "blocked", itemName = "写入失败作品")
    private val works = listOf(existing, active, blocked)

    @Test
    fun allArchiveWriteFailuresKeepTheListAndBatchRollsBack() = withHotfixTestMain {
        AppContext.resetAccountSession()
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = ArchivedWorkRepositoryImpl { db }
                repository.setArchived("archive-user", setOf(existing.itemId), archived = true)
                db.useWriterConnection { writer ->
                    writer.usePrepared(
                        """
                        CREATE TRIGGER fail_archive BEFORE INSERT ON archived_work
                        WHEN NEW.itemId = 'blocked'
                        BEGIN SELECT RAISE(ABORT, 'test write failure'); END
                        """.trimIndent()
                    ) { it.step() }
                    writer.usePrepared(
                        """
                        CREATE TRIGGER fail_unarchive BEFORE DELETE ON archived_work
                        WHEN OLD.itemId = 'existing'
                        BEGIN SELECT RAISE(ABORT, 'test write failure'); END
                        """.trimIndent()
                    ) { it.step() }
                }

                val model = createModel(repository) { works }
                try {
                    model.dispatch(WorkManageAction.LoadData)
                    model.state.first { it.items == works }
                    assertFalse(model.state.value.canModifyArchive)
                    model.dispatch(WorkManageAction.ArchiveItem(active))
                    assertEquals(listOf(existing.itemId), db.archivedWorkDao().getArchivedItemIds("archive-user"))

                    selectTestAccount("archive-user")
                    val original = model.state.first { it.canModifyArchive && it.items == works }
                    val actions = listOf(
                        WorkManageAction.ArchiveItem(blocked),
                        WorkManageAction.UnarchiveItem(existing),
                        WorkManageAction.ArchiveItems(linkedSetOf(active.itemId, blocked.itemId))
                    )
                    for (action in actions) {
                        model.dispatch(action)
                        assertEquals(WorkManageEffect.ShowToast("归档操作失败，请重试"), model.effect.first())
                        val state = model.state.first { it.canModifyArchive }
                        assertEquals(original.activeItems, state.activeItems)
                        assertEquals(original.archivedItems, state.archivedItems)
                        assertEquals(listOf(existing.itemId), db.archivedWorkDao().getArchivedItemIds("archive-user"))
                    }
                } finally {
                    model.viewModelScope.cancel()
                }
            }
        }
    }

    @Test
    fun refreshDoesNotReplaceArchiveChangesAndAReopenedDatabaseAgrees() = withHotfixTestMain {
        val account = selectTestAccount("archive-user")
        HotfixTestDatabase().use { fixture ->
            fixture.open { db ->
                val repository = ArchivedWorkRepositoryImpl { db }
                repository.setArchived(account.nickname, setOf(existing.itemId), archived = true)
                repository.setArchived("other-account", setOf(blocked.itemId), archived = true)
                val refreshStarted = CompletableDeferred<Unit>()
                val releaseRefresh = CompletableDeferred<Unit>()
                var firstRequest = true
                val model = createModel(repository) {
                    if (firstRequest) {
                        firstRequest = false
                    } else {
                        refreshStarted.complete(Unit)
                        releaseRefresh.await()
                    }
                    works
                }
                try {
                    model.dispatch(WorkManageAction.LoadData)
                    model.state.first { it.items == works && it.canModifyArchive }
                    model.dispatch(WorkManageAction.RefreshData)
                    refreshStarted.await()

                    model.dispatch(WorkManageAction.ArchiveItem(active))
                    assertEquals(WorkManageEffect.ShowToast("已归档《活跃作品》"), model.effect.first())
                    model.state.first { it.canModifyArchive && it.isArchived(active.itemId) }
                    model.dispatch(WorkManageAction.UnarchiveItem(existing))
                    assertEquals(WorkManageEffect.ShowToast("已将《已归档作品》移出归档"), model.effect.first())
                    model.state.first { it.archivedItemIds == setOf(active.itemId) }

                    releaseRefresh.complete(Unit)
                    assertEquals(listOf(active), model.state.first { !it.isRefreshing }.archivedItems)
                    assertEquals(listOf(blocked.itemId), db.archivedWorkDao().getArchivedItemIds("other-account"))
                } finally {
                    model.viewModelScope.cancel()
                }
            }
            fixture.open { db ->
                val model = createModel(ArchivedWorkRepositoryImpl { db }) { works }
                try {
                    model.dispatch(WorkManageAction.LoadData)
                    val reopened = model.state.first { it.canModifyArchive && it.items == works }
                    assertEquals(listOf(active), reopened.archivedItems)
                    selectTestAccount("other-account")
                    val switched = model.state.first { it.canModifyArchive && it.archivedItemIds == setOf(blocked.itemId) }
                    assertEquals(listOf(blocked.itemId), switched.archivedItemIds.toList())
                } finally {
                    model.viewModelScope.cancel()
                }
            }
        }
    }

    private fun createModel(
        archiveRepository: ArchivedWorkRepositoryImpl,
        loadWorks: suspend () -> List<ResourceData>
    ): WorkManageViewModel {
        val resourceRepository = object : ResourceRepository by ResourceRepositoryImpl.INSTANCE {
            override suspend fun getResources(platform: String, itemName: String?, mcStatus: Int?): NetworkState<ResourceListVO> {
                val items = loadWorks()
                return NetworkState.Success(ResourceListVO(count = items.size, item = items))
            }

            override suspend fun getSubmissionQuota(category: String): NetworkState<SubmissionQuotaVO> =
                NetworkState.Success(SubmissionQuotaVO())
        }
        val workManageUseCase = WorkManageUseCase(GetResourceListUseCase(resourceRepository), resourceRepository)
        return WorkManageViewModel(archiveRepository, workManageUseCase)
    }
}
