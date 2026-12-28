package com.lemon.mcdevmanagermp

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.common.ResponseData
import com.lemon.mcdevmanagermp.data.consts.CookiesExpiredException
import com.lemon.mcdevmanagermp.data.dto.netease.activity.SaveDiscountBundleDTO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountActivityModuleVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleConfigVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundleModVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountBundlePricePreviewVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountCandidatesVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleConfigVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleItemVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountFlashSaleSummaryVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.DiscountItemsVO
import com.lemon.mcdevmanagermp.data.vo.netease.activity.isNoDiscountActivityError
import com.lemon.mcdevmanagermp.data.vo.netease.activity.parseDiscountActivity
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailVO
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountPlayTab
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.availablePlayTabs
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.calcBundleMaxPrefix
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.findDuplicateFlashSale
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatFlashSaleUnavailableReason
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.formatYmdCompact
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.isFlashSaleDateInRange
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.isSingleItemAccepted
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.isSingleItemReviewing
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.isValidFlashSaleNum
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.meaningfulActivityHtml
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.validateBundleDraft
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.validateBundleForSubmit
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.validateFlashSaleCandidate
import kotlinx.serialization.encodeToString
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

    @Test
    fun parseNewDiscountActivityWithBundlesAndFlashSales() {
        val raw = """
            {
              "status": "ok",
              "data": {
                "activity_id": "4692763804872469933",
                "activity_name": "2027新春特惠节",
                "activity_type": 1,
                "activity_description": "/",
                "activity_instruction": "活动说明正文",
                "begin_at": 1801756800,
                "end_at": 1803225600,
                "apply_end_at": 1800201600,
                "status": "online",
                "switch": "open",
                "activity_modules": [
                  {
                    "module_id": "m_spring",
                    "module_name": "新春特惠活动",
                    "item_pri_type_list": [1, 2, 3],
                    "min_discount": 50,
                    "max_discount": 90,
                    "min_diamond": 300,
                    "price_update_min_rate": 0
                  }
                ],
                "bundle_config": {
                  "enabled": true,
                  "discount_min": 70,
                  "discount_max": 90,
                  "min_diamond": 0,
                  "pri_type_limit": [1, 2, 3],
                  "title_suffix": "新春合辑",
                  "instruction": "<p>合辑规则</p>"
                },
                "bundle_summary": {
                  "approved_count": 1,
                  "reviewing_count": 1,
                  "remaining_quota": 1,
                  "can_create": true,
                  "status_label": "可参加活动",
                  "reason": ""
                },
                "bundles": [
                  {
                    "bundle_id": "b_01",
                    "title": "苦柠新春合辑",
                    "mod_count": 3,
                    "discount": 80,
                    "original_price": 900,
                    "mod_discounted_total": 900,
                    "final_price": 720,
                    "status": "draft",
                    "status_label": "草稿"
                  }
                ],
                "flashsale_config": {
                  "enabled": true,
                  "apply_begin_at": 1798182103,
                  "apply_end_at": 1800201600,
                  "developer_quota": 5,
                  "instruction": "<p>秒杀规则</p>"
                },
                "flashsale_summary": {
                  "approved_count": 0,
                  "reviewing_count": 1,
                  "remaining_quota": 4,
                  "can_apply": true,
                  "reason": ""
                },
                "flashsales": [
                  {
                    "flashsale_id": "fs_01",
                    "item_id": "4691063305423404738",
                    "item_name": "团队模式",
                    "flashsale_price": 100,
                    "flashsale_num": 5000,
                    "expect_date": "20270206",
                    "sale_date": "",
                    "status": "reviewing",
                    "status_label": "审核中"
                  }
                ]
              }
            }
        """.trimIndent()

        val response = JSONConverter.decodeFromString<ResponseData<JsonElement>>(raw)
        val activity = parseDiscountActivity(response.data)

        assertNotNull(activity)
        assertTrue(activity.hasBundleSection)
        assertTrue(activity.hasFlashSaleSection)
        assertEquals(1801756800L + 36_000L, activity.displayBeginAt)
        assertEquals("", meaningfulActivityHtml(activity.activityDescription))
        assertEquals(
            listOf(DiscountPlayTab.BUNDLE, DiscountPlayTab.FLASHSALE, DiscountPlayTab.SINGLE),
            availablePlayTabs(activity)
        )
        assertEquals("新春合辑", activity.bundleConfig?.titleSuffix)
        assertEquals(1, activity.bundles?.size)
        assertEquals(720, activity.bundles?.first()?.finalPrice)
        assertEquals(1, activity.flashsales?.size)
        assertEquals("2027-02-06", formatYmdCompact(activity.flashsales!!.first().expectDate))
    }

    @Test
    fun parseBundleCandidatesAndPricePreview() {
        val candsRaw = """
            {
              "status": "ok",
              "data": {
                "count": 8,
                "items": [
                  {
                    "first_online_time": "2026-10-16T02:37:44.311000+00:00",
                    "item_id": "4691063305423404738",
                    "item_name": "测试模组",
                    "mod_discount": 100,
                    "ori_price": 300,
                    "pri_type": 2,
                    "price": 300
                  }
                ]
              }
            }
        """.trimIndent()
        val cands = JSONConverter.decodeFromString<ResponseData<DiscountBundleCandidatesVO>>(candsRaw)
        assertEquals(8, cands.data?.count)
        assertEquals(1, cands.data?.items?.size)
        assertEquals(300, cands.data?.items?.first()?.oriPrice)

        val previewRaw = """
            {"status":"ok","data":{"below_min_diamond":false,"final_price":720,"mod_discounted_total":900,"original_price":900}}
        """.trimIndent()
        val preview = JSONConverter.decodeFromString<ResponseData<DiscountBundlePricePreviewVO>>(previewRaw)
        assertEquals(720, preview.data?.finalPrice)
        assertFalse(preview.data?.belowMinDiamond ?: true)

        // 验证未填字段（如未更换封面）不输出到 JSON
        val dtoJson = JSONConverter.encodeToString(
            SaveDiscountBundleDTO(titlePrefix = "苦柠", discount = 80, mods = listOf("1", "2", "3"))
        )
        assertFalse(dtoJson.contains("\"cover\""), "未传 cover 时不应序列化 cover 字段: $dtoJson")
        assertTrue(dtoJson.contains("\"title_prefix\":\"苦柠\""))
    }

    @Test
    fun bundleValidationRulesMatchOfficialConstraints() {
        assertEquals(8, calcBundleMaxPrefix("新春合辑"))
        assertEquals(5, calcBundleMaxPrefix("超长十五个字后缀名称一二三四五"))

        // 草稿：标题必填，简介可空但含 HTML 拦截
        assertNotNull(validateBundleDraft("", "新春合辑", 80, 70, 90, "", ""))
        assertNull(validateBundleDraft("苦柠", "新春合辑", 80, 70, 90, "", ""))
        assertNotNull(validateBundleDraft("苦柠", "新春合辑", 80, 70, 90, "<b>这是一段超过十五个字的短介绍文案内容</b>", ""))

        val config = DiscountBundleConfigVO(
            enabled = true,
            discountMin = 70,
            discountMax = 90,
            minDiamond = 600,
            priTypeLimit = listOf(1, 2, 3),
            titleSuffix = "新春合辑"
        )
        val validMods = (1..3).map {
            DiscountBundleModVO(itemId = "id_$it", itemName = "模组$it", priType = 2, price = 300, status = "online")
        }
        val validShort = "这是一段符合字数要求且为纯文本的合辑短介绍内容。"
        val validLong = "这是一段符合字数要求且为纯文本的合辑长介绍内容，详细说明了合辑内各个玩法模组。"

        // 模组不足 3 个
        assertNotNull(
            validateBundleForSubmit("苦柠", "新春合辑", validMods.take(2), 80, config, null, validShort, validLong, true, null)
        )
        // 缺少封面
        assertNotNull(
            validateBundleForSubmit("苦柠", "新春合辑", validMods, 80, config, null, validShort, validLong, false, null)
        )
        // 低于最低钻石数
        assertNotNull(
            validateBundleForSubmit(
                "苦柠", "新春合辑", validMods, 80, config, null, validShort, validLong, true,
                DiscountBundlePricePreviewVO(900, 900, 500, belowMinDiamond = true)
            )
        )
        // 全部合法
        assertNull(
            validateBundleForSubmit(
                "苦柠", "新春合辑", validMods, 80, config, DiscountActivityModuleVO(), validShort, validLong, true,
                DiscountBundlePricePreviewVO(900, 900, 720, belowMinDiamond = false)
            )
        )
    }

    @Test
    fun flashSaleAndSingleStatusRules() {
        assertTrue(isValidFlashSaleNum(1000))
        assertTrue(isValidFlashSaleNum(10000))
        assertFalse(isValidFlashSaleNum(500))
        assertFalse(isValidFlashSaleNum(1500))
        assertFalse(isValidFlashSaleNum(11000))

        // 2027-02-05 ~ 2027-02-21（对应 1801756800 .. 1803225600）
        assertTrue(isFlashSaleDateInRange("20270205", 1801756800L, 1803225600L))
        assertTrue(isFlashSaleDateInRange("20270221", 1801756800L, 1803225600L))
        assertFalse(isFlashSaleDateInRange("20270204", 1801756800L, 1803225600L))
        assertFalse(isFlashSaleDateInRange("20270222", 1801756800L, 1803225600L))

        val okItem = ResourceDetailVO(itemId = "1", itemName = "A", itemRealStatus = 1, priceType = "diamond", price = 300, userId = "u1")
        assertNull(validateFlashSaleCandidate(okItem, "u1"))
        assertNotNull(validateFlashSaleCandidate(okItem.copy(userId = "u2"), "u1"))
        assertNotNull(validateFlashSaleCandidate(okItem.copy(itemRealStatus = 0), "u1"))
        assertNotNull(validateFlashSaleCandidate(okItem.copy(price = 100), "u1"))
        assertNotNull(validateFlashSaleCandidate(okItem.copy(priceType = "point"), "u1"))

        val existing = listOf(DiscountFlashSaleItemVO(flashsaleId = "fs1", itemId = "1", status = "withdrawn"))
        assertNotNull(findDuplicateFlashSale(existing, "1", editingFlashSaleId = null))
        assertNull(findDuplicateFlashSale(existing, "1", editingFlashSaleId = "fs1"))

        val reasonText = formatFlashSaleUnavailableReason(
            DiscountFlashSaleSummaryVO(canApply = false, reason = "当前不在报名时间内"),
            DiscountFlashSaleConfigVO(applyBeginAt = 1798182103L, applyEndAt = 1800201600L)
        )
        assertTrue(reasonText.contains("本期征集时间"))

        assertTrue(isSingleItemReviewing("reviewing"))
        assertTrue(isSingleItemAccepted("accept"))
        assertTrue(isSingleItemAccepted("approved"))
        assertFalse(isSingleItemAccepted("reviewing"))
    }
}
