package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.common.ResponseData
import com.lemon.mcdevmanagermp.data.consts.SubmissionQuotaExceededException
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceData
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.work.ReviewApplyResultVO
import com.lemon.mcdevmanagermp.data.vo.netease.work.SubmissionQuotaItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.work.SubmissionQuotaVO
import com.lemon.mcdevmanagermp.ui.components.FinanceBadgeTone
import com.lemon.mcdevmanagermp.ui.pages.work.badgeTone
import com.lemon.mcdevmanagermp.ui.pages.work.buildFirstReviewQuotaSummary
import com.lemon.mcdevmanagermp.ui.pages.work.workdetail.WorkDetailState
import com.lemon.mcdevmanagermp.utils.UnifiedExceptionHandler
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SubmissionQuotaLogicTest {

    @Test
    fun submissionQuotaResponseDeserializesOfficialPayload() {
        val response = JSONConverter.decodeFromString<ResponseData<SubmissionQuotaVO>>(
            """
                {
                  "status": "ok",
                  "data": {
                    "quota_list": [
                      {"platform": "pe", "pool": "non_skin", "used": 3, "limit": 20},
                      {"platform": "pe", "pool": "skin", "used": 0, "limit": 0}
                    ]
                  }
                }
            """.trimIndent()
        )

        assertEquals("ok", response.status)
        val list = response.data?.quotaList.orEmpty()
        assertEquals(2, list.size)

        val nonSkin = list[0]
        assertEquals("非皮肤类", nonSkin.poolLabel)
        assertEquals("已用 3 / 上限 20", nonSkin.quotaText)
        assertEquals(17, nonSkin.remaining)
        assertFalse(nonSkin.isUnlimited)
        assertFalse(nonSkin.isExhausted)
        assertEquals(FinanceBadgeTone.PRIMARY, nonSkin.badgeTone())

        val skin = list[1]
        assertEquals("皮肤类", skin.poolLabel)
        assertEquals("不限制", skin.quotaText)
        assertNull(skin.remaining)
        assertTrue(skin.isUnlimited)
        assertFalse(skin.isExhausted)
        assertEquals(FinanceBadgeTone.NEUTRAL, skin.badgeTone())
    }

    @Test
    fun quotaExceededFailResponseMapsToSubmissionQuotaExceededException() = runTest {
        val failResponse = JSONConverter.decodeFromString<ResponseData<ReviewApplyResultVO>>(
            """
                {
                  "status": "fail",
                  "msg": "本月新作品首次提审数量已达上限（20/20）",
                  "used": 20,
                  "limit": 20
                }
            """.trimIndent()
        )

        val state = UnifiedExceptionHandler.handleRequest { failResponse }
        val error = assertIs<NetworkState.Error<ReviewApplyResultVO>>(state)
        assertEquals("本月新作品首次提审数量已达上限（20/20）", error.msg)
        val exception = assertIs<SubmissionQuotaExceededException>(error.e)
        assertEquals(20, exception.used)
        assertEquals(20, exception.limit)

        // 普通 fail（未携带 used/limit）保持常规错误
        val normalFail = JSONConverter.decodeFromString<ResponseData<ReviewApplyResultVO>>(
            """{"status": "fail", "msg": "实名认证审核中"}"""
        )
        val normalState = UnifiedExceptionHandler.handleRequest { normalFail }
        val normalError = assertIs<NetworkState.Error<ReviewApplyResultVO>>(normalState)
        assertNull(normalError.e)
    }

    @Test
    fun firstTimeReviewCandidateDetectionMatchesRules() {
        val brandNewDraft = ResourceData(
            itemId = "1",
            onlineTime = "UNKNOWN",
            applyReviewTime = ""
        )
        assertTrue(brandNewDraft.isFirstTimeReviewCandidate())

        val onlineWork = ResourceData(
            itemId = "2",
            onlineTime = "2026-11-01 10:00:00",
            applyReviewTime = "2026-10-30 10:00:00"
        )
        assertFalse(onlineWork.isFirstTimeReviewCandidate())

        val resubmittedDraft = ResourceData(
            itemId = "3",
            onlineTime = "UNKNOWN",
            applyReviewTime = "2026-12-10 09:00:00"
        )
        assertFalse(resubmittedDraft.isFirstTimeReviewCandidate())

        // 详情页新建模式与草稿判定
        assertTrue(WorkDetailState(detail = null).isFirstTimeReviewCandidate)
        assertTrue(
            WorkDetailState(
                detail = ResourceDetailVO(
                    itemId = "4",
                    onlineTime = "",
                    firstOnlineTime = "",
                    firstAcceptTime = "",
                    applyReviewTime = ""
                )
            ).isFirstTimeReviewCandidate
        )
        assertFalse(
            WorkDetailState(
                detail = ResourceDetailVO(
                    itemId = "5",
                    firstAcceptTime = "2026-12-01 00:00:00"
                )
            ).isFirstTimeReviewCandidate
        )
    }

    @Test
    fun buildFirstReviewQuotaSummaryHandlesPoolsSyncPcAndExhaustedState() {
        val peQuotas = listOf(
            SubmissionQuotaItemVO(platform = "pe", pool = "non_skin", used = 16, limit = 20),
            SubmissionQuotaItemVO(platform = "pe", pool = "skin", used = 100, limit = 100)
        )
        val pcQuotas = listOf(
            SubmissionQuotaItemVO(platform = "comp", pool = "non_skin", used = 20, limit = 20)
        )

        // PE 常规模组（priType=2 → non_skin）
        val modSummary = buildFirstReviewQuotaSummary(
            priType = 2,
            syncPc = false,
            peQuotas = peQuotas
        )
        assertEquals(SubmissionQuotaItemVO.POOL_NON_SKIN, modSummary.pePool)
        assertFalse(modSummary.isAnyExhausted)
        assertEquals(listOf("非皮肤类：已用 16 / 上限 20（剩余 4）"), modSummary.quotaLines)
        assertEquals(FinanceBadgeTone.TERTIARY, peQuotas[0].badgeTone())

        // PE 皮肤（priType=4 → skin）已耗尽
        val skinSummary = buildFirstReviewQuotaSummary(
            priType = 4,
            syncPc = false,
            peQuotas = peQuotas
        )
        assertEquals(SubmissionQuotaItemVO.POOL_SKIN, skinSummary.pePool)
        assertTrue(skinSummary.isAnyExhausted)
        assertEquals(FinanceBadgeTone.ERROR, peQuotas[1].badgeTone())

        // 开启双端同步且 PC 端已耗尽时标记 isAnyExhausted=true
        val syncSummary = buildFirstReviewQuotaSummary(
            priType = 2,
            syncPc = true,
            peQuotas = peQuotas,
            pcQuotas = pcQuotas
        )
        assertTrue(syncSummary.isAnyExhausted)
        assertEquals(
            listOf(
                "手游非皮肤类：已用 16 / 上限 20（剩余 4）",
                "端游非皮肤类：已用 20 / 上限 20（剩余 0）"
            ),
            syncSummary.quotaLines
        )
    }
}
