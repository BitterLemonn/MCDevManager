package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.dto.netease.feedback.ReplyDTO
import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentData
import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentListVO
import com.lemon.mcdevmanagermp.data.vo.netease.comment.DeveloperReplyData
import com.lemon.mcdevmanagermp.domain.comment.CommentRepository
import com.lemon.mcdevmanagermp.domain.comment.CommentUseCase
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentAction
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentDatePreset
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentReplyStateFilter
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentSortOrder
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentTagOption
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentViewModel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.buildCommentTagQuery
import com.lemon.mcdevmanagermp.ui.pages.community.comment.conflictTypeLabel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.groupCommentThreads
import com.lemon.mcdevmanagermp.ui.pages.community.comment.parseCommentConflict
import com.lemon.mcdevmanagermp.ui.pages.community.comment.resolveCommentDatePreset
import com.lemon.mcdevmanagermp.ui.pages.community.comment.sanitizeCommentReply
import com.lemon.mcdevmanagermp.ui.pages.community.comment.toDisplayDate
import com.lemon.mcdevmanagermp.ui.pages.community.comment.toNeteaseDateParam
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CommentUiLogicTest {

    @Test
    fun deserializeRealCommentPayloadWithDeveloperReply() {
        val rawJson = """
            {
              "count": 2,
              "data": [
                {
                  "_id": "60744683",
                  "comment_state": "1",
                  "comment_tag": "问题求助",
                  "commented_num": "1",
                  "developer_reply": [
                    {
                      "_id": "60933517",
                      "comment": "已在新版本修复",
                      "publish_time": "1789610712"
                    }
                  ],
                  "good_num": "3",
                  "iid": "4679556122208731470",
                  "master_id": "0",
                  "nickname": "测试玩家A",
                  "publish_time": "1789195588",
                  "reply_id": "0",
                  "res_name": "自定义任务",
                  "stars": "4",
                  "uid": "3018335578",
                  "user_comment": "怎么配置支线？"
                },
                {
                  "_id": "63825317",
                  "comment_state": "1",
                  "comment_tag": "默认类型",
                  "commented_num": "0",
                  "good_num": "0",
                  "iid": "4690837025887571119",
                  "master_id": "0",
                  "nickname": "测试玩家B",
                  "publish_time": "1797081152",
                  "reply_id": "0",
                  "res_name": "冰霜洞穴",
                  "stars": "5",
                  "uid": "3034488980",
                  "user_comment": "非常好玩"
                }
              ]
            }
        """.trimIndent()

        val parsed = JSONConverter.decodeFromString<CommentListVO>(rawJson)
        assertEquals(2, parsed.count)
        assertEquals(2, parsed.data.size)

        val replied = parsed.data[0]
        assertTrue(replied.isReplied)
        assertEquals("已在新版本修复", replied.primaryReplyContent)
        assertEquals(1789610712L, replied.primaryReplyTime)
        assertEquals(4, replied.starValue)
        assertEquals(3, replied.goodCount)
        assertEquals(1, replied.commentedCount)

        val unreplied = parsed.data[1]
        assertFalse(unreplied.isReplied)
        assertNull(unreplied.primaryReplyContent)
        assertEquals(5, unreplied.starValue)
        assertEquals(0, unreplied.goodCount)
    }

    @Test
    fun tagEncodingAndNeteaseDateParamFormatCorrectly() {
        assertNull(buildCommentTagQuery(emptySet()))
        assertEquals("10", buildCommentTagQuery(setOf(CommentTagOption.HELP)))
        assertEquals(
            "10__20__60",
            buildCommentTagQuery(
                setOf(
                    CommentTagOption.CONFLICT,
                    CommentTagOption.HELP,
                    CommentTagOption.REVIEW
                )
            )
        )

        val anchor = LocalDate(2026, 12, 12)
        assertEquals("20261212", anchor.toNeteaseDateParam())
        assertEquals("2026-12-12", anchor.toDisplayDate())

        val (weekStart, weekEnd) = resolveCommentDatePreset(CommentDatePreset.WEEK, today = anchor)
        assertEquals(LocalDate(2026, 12, 5), weekStart)
        assertEquals(anchor, weekEnd)
        assertEquals("20261205", weekStart?.toNeteaseDateParam())

        val (allStart, allEnd) = resolveCommentDatePreset(CommentDatePreset.ALL, today = anchor)
        assertNull(allStart)
        assertNull(allEnd)
    }

    @Test
    fun sanitizeCommentReplyRemovesEmojiAndPreservesText() {
        assertEquals("感谢支持！问题已记录。", sanitizeCommentReply("感谢支持！👍🎉问题已记录。❤️"))
        assertEquals("版本 v1.2.12 已修复", sanitizeCommentReply("版本 v1.2.12 已修复✨⭐"))
        assertEquals("", sanitizeCommentReply("😀🔥🚀"))
    }

    @Test
    fun parseConflictCommentJsonAndSummaryCalculation() {
        val raw = """{"conflict_type":[0,2],"item_list":[{"iid":123,"name":"模组A"},{"iid":456,"name":"模组B"}],"detail":"按钮重叠"}"""
        val conflict = parseCommentConflict(raw)
        assertNotNull(conflict)
        assertEquals(listOf("界面元素遮挡", "功能互相影响"), conflict.conflictType.map(::conflictTypeLabel))
        assertEquals(listOf("模组A", "模组B"), conflict.itemList.map { it.name })
        assertEquals("按钮重叠", conflict.detail)
        assertNull(parseCommentConflict("普通文本评价"))

        val c1 = CommentData(id = "1", stars = "5", developerReply = listOf(DeveloperReplyData("r1", "ok", 100L)))
        val c2 = CommentData(id = "2", stars = "3")
        val state = CommentState(
            commentList = listOf(c1, c2),
            totalCount = 100,
            filterStars = setOf(5)
        )
        assertEquals(1, state.displayedComments.size)
        assertEquals(100, state.summary.serverTotalCount)
        assertEquals(2, state.summary.loadedCount)
        assertEquals(1, state.summary.loadedRepliedCount)
        assertEquals(1, state.summary.loadedUnrepliedCount)
        assertNull(state.summary.averageStars)

        val workFilteredState = state.copy(searchKey = "冰霜洞穴")
        assertEquals(4.0, workFilteredState.summary.averageStars)
    }

    @Test
    fun groupCommentThreadsAttachesRepliesByMasterIdAndReplyId() {
        val root = CommentData(id = "100", publishTime = 1000L, userComment = "主评论")
        val childByMaster = CommentData(id = "101", masterId = "100", publishTime = 1200L, userComment = "按 master_id 关联")
        val childByReply = CommentData(id = "102", replyId = "101", publishTime = 1100L, userComment = "按 reply_id 链式关联")
        val orphanChild = CommentData(id = "200", masterId = "999", publishTime = 1300L, userComment = "父评论不在当前列表")

        val grouping = groupCommentThreads(listOf(root, childByMaster, childByReply, orphanChild))
        assertEquals(listOf("100", "200"), grouping.rootComments.map { it.id })
        assertEquals(
            listOf("102", "101"),
            grouping.relatedRepliesByParent["100"]?.map { it.id }
        )
        assertTrue(grouping.relatedRepliesByParent["200"].isNullOrEmpty())
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun viewModelForwardsCompleteParamsAndUpdatesRepliedState() = runTest {
        val dispatcher = StandardTestDispatcher(testScheduler)
        Dispatchers.setMain(dispatcher)
        try {
            val capturedCalls = mutableListOf<Map<String, Any?>>()
            val sampleItem = CommentData(
                id = "9001",
                commentTag = "问题求助",
                iid = "460001",
                resName = "冰霜洞穴",
                nickname = "玩家X",
                stars = "4",
                userComment = "如何触发冰霜事件"
            )
            val fakeRepo = object : CommentRepository {
                override suspend fun getCommentList(
                    start: Int,
                    span: Int,
                    key: String?,
                    tag: String?,
                    state: Int?,
                    startDate: String?,
                    endDate: String?,
                    order: String?
                ): NetworkState<CommentListVO> {
                    capturedCalls += mapOf(
                        "start" to start,
                        "span" to span,
                        "key" to key,
                        "tag" to tag,
                        "state" to state,
                        "startDate" to startDate,
                        "endDate" to endDate,
                        "order" to order
                    )
                    return NetworkState.Success(CommentListVO(count = 1, data = listOf(sampleItem)))
                }

                override suspend fun replyComment(commentId: String, content: ReplyDTO): NetworkState<Unit> {
                    return NetworkState.Success(Unit)
                }
            }

            val vm = CommentViewModel(commentUseCase = CommentUseCase(fakeRepo), autoLoad = false)
            vm.dispatch(CommentAction.ToggleTag(CommentTagOption.HELP))
            vm.dispatch(CommentAction.ToggleTag(CommentTagOption.REVIEW))
            vm.dispatch(CommentAction.SelectReplyState(CommentReplyStateFilter.UNREPLIED))
            vm.dispatch(CommentAction.SelectSortOrder(CommentSortOrder.ASC))
            vm.dispatch(
                CommentAction.SetCustomDateRange(
                    startDate = LocalDate(2026, 12, 1),
                    endDate = LocalDate(2026, 12, 12)
                )
            )
            advanceUntilIdle()

            val lastCall = capturedCalls.last()
            assertEquals("10__20", lastCall["tag"])
            assertEquals(0, lastCall["state"])
            assertEquals("20261201", lastCall["startDate"])
            assertEquals("20261212", lastCall["endDate"])
            assertEquals("ASC", lastCall["order"])

            // 选中并回复后本地状态同步更新为已回复
            vm.dispatch(CommentAction.SelectComment("9001"))
            vm.dispatch(CommentAction.UpdateReplyText("在寒冬群系触发😊"))
            assertEquals("在寒冬群系触发", vm.state.value.replyText)
            vm.dispatch(CommentAction.SubmitReply("9001"))
            advanceUntilIdle()

            val updated = vm.state.value.selectedComment
            assertNotNull(updated)
            assertTrue(updated.isReplied)
            assertEquals("在寒冬群系触发", updated.primaryReplyContent)
            assertEquals("", vm.state.value.replyText)
        } finally {
            Dispatchers.resetMain()
        }
    }
}
