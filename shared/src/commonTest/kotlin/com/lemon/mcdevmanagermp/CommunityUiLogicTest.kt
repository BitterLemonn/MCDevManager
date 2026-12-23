package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentData
import com.lemon.mcdevmanagermp.data.vo.netease.comment.DeveloperReplyData
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.FeedbackData
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentSortOrder
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.feedback.FeedbackState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CommunityUiLogicTest {

    @Test
    fun feedbackStateComputesMetricsFilterAndMatchedCountCorrectly() {
        val replied = FeedbackData(id = "f1", reply = "已处理", picList = listOf("a.png"), haveLogFile = false)
        val forbidden = FeedbackData(id = "f2", reply = null, forbidReply = true, haveLogFile = true)
        val pending = FeedbackData(id = "f3", reply = null, forbidReply = false, picList = listOf("b.png"), haveLogFile = true)

        val baseState = FeedbackState(
            feedbackList = listOf(replied, forbidden, pending),
            totalCount = 120
        )
        assertFalse(baseState.hasActiveFilters)
        assertEquals(0, baseState.activeFilterCount)
        assertEquals(1, baseState.loadedRepliedCount)
        assertEquals(2, baseState.loadedUnrepliedCount)
        assertEquals(2, baseState.loadedWithImagesCount)
        assertEquals(2, baseState.loadedWithLogsCount)
        assertEquals(3, baseState.filteredFeedbackList.size)
        assertEquals(120, baseState.displayedMatchedCount)

        val typeFiltered = baseState.copy(filterType = "0")
        assertTrue(typeFiltered.hasActiveFilters)
        assertEquals(1, typeFiltered.activeFilterCount)
        assertEquals(120, typeFiltered.displayedMatchedCount)

        val repliedOnly = baseState.copy(filterReplied = true, filterType = "0")
        assertTrue(repliedOnly.hasActiveFilters)
        assertEquals(2, repliedOnly.activeFilterCount)
        assertEquals(listOf("f1"), repliedOnly.filteredFeedbackList.map { it.id })
        assertEquals(1, repliedOnly.displayedMatchedCount)
    }

    @Test
    fun commentStateTracksFilteredStatusAndMatchedCount() {
        val c1 = CommentData(
            id = "c1",
            stars = "5",
            developerReply = listOf(DeveloperReplyData("r1", "谢谢支持", 100L))
        )
        val c2 = CommentData(id = "c2", stars = "3")
        val c3 = CommentData(id = "c3", stars = "5")

        val state = CommentState(commentList = listOf(c1, c2, c3), totalCount = 200)
        assertFalse(state.isFiltered)
        assertFalse(state.copy(sortOrder = CommentSortOrder.ASC).isFiltered)
        assertEquals(200, state.displayedMatchedCount)

        val keywordFiltered = state.copy(searchKey = "冰霜洞穴")
        assertTrue(keywordFiltered.isFiltered)
        assertEquals(200, keywordFiltered.displayedMatchedCount)

        val fiveStarOnly = state.copy(filterStars = setOf(5))
        assertTrue(fiveStarOnly.isFiltered)
        assertEquals(2, fiveStarOnly.displayedMatchedCount)
    }
}
