package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.common.ResponseData
import com.lemon.mcdevmanagermp.data.consts.CookiesExpiredException
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemsVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.isNoDiscountActivityError
import com.lemon.mcdevmanagermp.data.vo.netease.activity.parseDiscountActivity
import kotlinx.serialization.json.JsonElement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DiscountActivityParseTest {

    @Test
    fun emptyDiscountActivityResponsesParseToNull() {
        val payloads = listOf(
            """{"status":"ok","data":null}""",
            """{"status":"ok"}""",
            """{"status":"ok","data":{}}""",
            """{"status":"ok","data":[]}""",
            """{"status":"ok","data":""}""",
            """{"status":"ok","data":{"activity_id":"","activity_name":""}}"""
        )

        payloads.forEach { raw ->
            val response = JSONConverter.decodeFromString<ResponseData<JsonElement>>(raw)
            assertNull(parseDiscountActivity(response.data), "期望空响应解析为 null: $raw")
        }
    }

    @Test
    fun partialDiscountActivityResponseUsesDefaults() {
        val raw = """
            {
              "status": "ok",
              "data": {
                "activity_id": "act_001",
                "activity_name": "春季特卖",
                "activity_description": null,
                "activity_modules": [
                  {
                    "module_id": "m_1",
                    "module_name": "玩法组件",
                    "min_discount": 50,
                    "max_discount": 80
                  }
                ]
              }
            }
        """.trimIndent()

        val response = JSONConverter.decodeFromString<ResponseData<JsonElement>>(raw)
        val activity = parseDiscountActivity(response.data)

        assertNotNull(activity)
        assertEquals("act_001", activity.activityId)
        assertEquals("春季特卖", activity.name)
        assertEquals("", activity.activityDescription)
        assertEquals(1, activity.modules.size)
        assertEquals("m_1", activity.modules.first().moduleId)
        assertEquals(50, activity.modules.first().minDiscount)
        assertEquals(80, activity.modules.first().maxDiscount)
        assertTrue(activity.partition.isEmpty())
    }

    @Test
    fun emptyDiscountItemsAndCandidatesParseToEmptyList() {
        val emptyItems = JSONConverter.decodeFromString<ResponseData<DiscountItemsVO>>(
            """{"status":"ok","data":{}}"""
        )
        assertNotNull(emptyItems.data)
        assertTrue(emptyItems.data.items.isEmpty())

        val nullItems = JSONConverter.decodeFromString<ResponseData<DiscountItemsVO>>(
            """{"status":"ok","data":{"items":null}}"""
        )
        assertNotNull(nullItems.data)
        assertTrue(nullItems.data.items.isEmpty())

        val emptyCandidates = JSONConverter.decodeFromString<ResponseData<DiscountCandidatesVO>>(
            """{"status":"ok","data":{}}"""
        )
        assertNotNull(emptyCandidates.data)
        assertTrue(emptyCandidates.data.items.isEmpty())
    }

    @Test
    fun noDiscountActivityErrorClassification() {
        assertTrue(isNoDiscountActivityError("not found", null))
        assertTrue(isNoDiscountActivityError("当前暂无进行中的折扣特卖", null))
        assertTrue(isNoDiscountActivityError("折扣活动不存在", null))

        assertFalse(isNoDiscountActivityError("登录过期了，请重新登录", CookiesExpiredException()))
        assertFalse(isNoDiscountActivityError("网络好像被末影人搬走了", RuntimeException("timeout")))
        assertFalse(isNoDiscountActivityError("服务器开小差了 (500)", RuntimeException("500")))
        assertFalse(isNoDiscountActivityError("请求过于频繁,请稍后再次尝试", null))
    }
}
