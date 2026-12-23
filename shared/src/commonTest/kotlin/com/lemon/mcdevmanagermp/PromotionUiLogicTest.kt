package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.ui.components.ModSelectOption
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionState
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.buildAvailableWeeks
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.isEditablePromotionStatus
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.isPromotionFormReady
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.layout.component.promotionSubmitHint
import kotlinx.datetime.DayOfWeek
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PromotionUiLogicTest {

    @Test
    fun promotionFormReadinessAndSubmitHintReflectProgress() {
        val empty = PromotionState()
        assertFalse(isPromotionFormReady(empty))
        assertEquals("请先选择可申请周", promotionSubmitHint(empty))

        val dateOnly = empty.copy(selectedStartTime = 1_766_361_600L)
        assertFalse(isPromotionFormReady(dateOnly))
        assertEquals("请选择参与作品", promotionSubmitHint(dateOnly))

        val withItem = dateOnly.copy(selectedItem = ModSelectOption("460001", "示例作品"))
        assertFalse(isPromotionFormReady(withItem))
        assertEquals("请上传宣传图", promotionSubmitHint(withItem))

        val readyCreate = withItem.copy(promoImageUrl = "https://example.com/banner.png")
        assertTrue(isPromotionFormReady(readyCreate))
        assertEquals("必填项已齐备，可提交申请", promotionSubmitHint(readyCreate))

        val readyModify = readyCreate.copy(editingApplicationId = "app-001")
        assertTrue(isPromotionFormReady(readyModify))
        assertEquals("修改就绪，保存将覆盖原申请", promotionSubmitHint(readyModify))

        assertEquals("正在上传宣传图...", promotionSubmitHint(readyCreate.copy(isUploading = true)))
        assertEquals("正在保存修改...", promotionSubmitHint(readyModify.copy(isSubmitting = true)))
    }

    @Test
    fun buildAvailableWeeksDeduplicatesByMondayAndSortsAscending() {
        // 2025-12-22（周一）与 2025-12-24（周三）同属一周，2025-12-29 为下一周周一（北京时间）
        val mon1 = 1_766_332_800L
        val wed1 = 1_766_505_600L
        val mon2 = 1_766_937_600L

        val weeks = buildAvailableWeeks(listOf(mon2, wed1, mon1))
        assertEquals(2, weeks.size)
        assertEquals(DayOfWeek.MONDAY, weeks[0].first.dayOfWeek)
        assertEquals(DayOfWeek.MONDAY, weeks[1].first.dayOfWeek)
        assertTrue(weeks[0].first < weeks[1].first)
    }

    @Test
    fun editableStatusMatchesSupportedWorkflowStates() {
        assertTrue(isEditablePromotionStatus("reviewing"))
        assertTrue(isEditablePromotionStatus("reviewing_1"))
        assertTrue(isEditablePromotionStatus("reviewing_2"))
        assertTrue(isEditablePromotionStatus("init"))
        assertTrue(isEditablePromotionStatus("to_modify"))
        assertTrue(isEditablePromotionStatus("ready"))

        assertFalse(isEditablePromotionStatus("reject"))
        assertFalse(isEditablePromotionStatus("showing"))
        assertFalse(isEditablePromotionStatus("expired"))
        assertFalse(isEditablePromotionStatus("cancel"))
    }
}
