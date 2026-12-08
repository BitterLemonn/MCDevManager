package com.lemon.mcdevmanagermp.data.dto.netease.work

import com.lemon.mcdevmanagermp.data.common.JSONConverter
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailChannel
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailRes
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailSyncChannel
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailTag
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailVO
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceDetailVideoInfo
import com.lemon.mcdevmanagermp.data.vo.netease.resource.ResourceRequirementData
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlin.time.Clock

@Serializable
data class WorkUpdateDTO(
    @SerialName("is_check_apply") val isCheckApply: Boolean = false,
    @SerialName("pre_review_video") val preReviewVideo: String = "{}",
    @SerialName("item_name") val itemName: String = "",
    @SerialName("item_id") val itemId: String = "",
    @SerialName("item_version") val itemVersion: String = "",
    @SerialName("normal_number") val normalNumber: String = "",
    @SerialName("mc_version") val mcVersion: List<String> = emptyList(),
    @SerialName("online_platform") val onlinePlatform: List<JsonElement> = emptyList(),
    @SerialName("label_type_list") val labelTypeList: List<Int> = emptyList(),
    @SerialName("pri_type") val priType: Int = 0,
    @SerialName("sub_type") val subType: Int = 0,
    @SerialName("mod_second_type") val modSecondType: Int = 0,
    @SerialName("mod_version") val modVersion: String = "",
    val info: String = "",
    val rarity: Int = 0,
    val tag: List<ResourceDetailTag> = emptyList(),
    @SerialName("multi_tags") val multiTags: String = "0",
    val requirement: List<JsonElement> = emptyList(),
    @SerialName("mod_id") val modId: Int = 0,
    @SerialName("java_version") val javaVersion: String = "",
    @SerialName("update_summary") val updateSummary: String = "",
    @SerialName("current_change_log") val currentChangeLog: String = "",
    @SerialName("activity_desc") val activityDesc: String = "",
    @SerialName("pe_game_introduction") val peGameIntroduction: String = "",
    @SerialName("body_type") val bodyType: String = "",
    @SerialName("vanity_number") val vanityNumber: String = "",
    @SerialName("remove_domain_server_reason") val removeDomainServerReason: String = "",

    @SerialName("price_type") val priceType: String = "",
    @SerialName("price_rank") val priceRank: Int = 0,
    @SerialName("trial_duration") val trialDuration: Int = 0,
    val price: Int = 0,
    @SerialName("ios_price") val iosPrice: Int = 0,
    @SerialName("ios_price_type") val iosPriceType: String = "",
    @SerialName("ios_jelly_id") val iosJellyId: String = "",
    @SerialName("android_price") val androidPrice: Int = 0,
    @SerialName("android_price_type") val androidPriceType: String = "",
    @SerialName("adv_obtain_num") val advObtainNum: Int = 0,
    @SerialName("force_encrypt") val forceEncrypt: Boolean = false,
    val pure: Boolean = false,
    @SerialName("claim_item_enabled") val claimItemEnabled: Boolean = false,
    @SerialName("exchange_currency") val exchangeCurrency: Int = 0,
    @SerialName("exchange_currency_type") val exchangeCurrencyType: String = "ordinary",
    @SerialName("decompose_currency") val decomposeCurrency: Int = 0,
    @SerialName("decompose_currency_type") val decomposeCurrencyType: String = "ordinary",
    val discount: List<JsonElement> = emptyList(),
    @SerialName("charge_type") val chargeType: String = "",
    @SerialName("charge_desc") val chargeDesc: String = "",

    @SerialName("lobby_min_num") val lobbyMinNum: Int = 0,
    @SerialName("lobby_max_num") val lobbyMaxNum: Int = 0,
    @SerialName("lobby_force_max_num") val lobbyForceMaxNum: Int = 0,
    @SerialName("lobby_tags") val lobbyTags: List<JsonElement> = emptyList(),
    @SerialName("lobby_camps") val lobbyCamps: List<JsonElement> = emptyList(),
    @SerialName("lobby_player_num") val lobbyPlayerNum: Int = 0,
    @SerialName("lobby_normal_mode") val lobbyNormalMode: Boolean = false,
    @SerialName("lobby_reconnect_time") val lobbyReconnectTime: Int = 0,
    @SerialName("is_lobby_competitive") val isLobbyCompetitive: Boolean = false,
    @SerialName("is_asymmetric") val isAsymmetric: Boolean = false,
    @SerialName("lobby_commercialize") val lobbyCommercialize: Boolean = false,

    @SerialName("pe_item_id") val peItemId: List<JsonElement> = emptyList(),
    @SerialName("pe_emotes_id") val peEmotesId: List<JsonElement> = emptyList(),
    @SerialName("pe_mc_item_id") val peMcItemId: List<JsonElement> = emptyList(),
    @SerialName("pe_home_cash") val peHomeCash: List<JsonElement> = emptyList(),
    @SerialName("pe_frame_id") val peFrameId: List<JsonElement> = emptyList(),
    @SerialName("pe_furniture_id") val peFurnitureId: List<JsonElement> = emptyList(),
    @SerialName("pe_six_month_vip_id") val peSixMonthVipId: List<JsonElement> = emptyList(),
    @SerialName("pe_passport_ten_id") val pePassportTenId: List<JsonElement> = emptyList(),
    @SerialName("pe_user_background_id") val peUserBackgroundId: List<JsonElement> = emptyList(),
    @SerialName("pe_activity_coupon") val peActivityCoupon: List<JsonElement> = emptyList(),
    @SerialName("pe_chat_bubble_id") val peChatBubbleId: List<JsonElement> = emptyList(),
    @SerialName("pe_one_month_vip_id") val peOneMonthVipId: List<JsonElement> = emptyList(),
    @SerialName("pe_lottery_chance") val peLotteryChance: List<JsonElement> = emptyList(),

    @SerialName("subject_id") val subjectId: JsonElement = JsonNull,
    @SerialName("is_sync") val isSync: Boolean = false,
    @SerialName("sync_pc_flag") val syncPcFlag: Boolean = false,
    @SerialName("vip_only") val vipOnly: Boolean = false,
    @SerialName("is_season_mod") val isSeasonMod: Boolean = false,
    @SerialName("activity_only") val activityOnly: Boolean = false,
    val searchable: Boolean = false,
    @SerialName("is_original") val isOriginal: Boolean = true,
    @SerialName("corp_proof_image") val corpProofImage: String? = null,
    @SerialName("anti_cheat_enable") val antiCheatEnable: Int = 0,
    @SerialName("version_compatible_enable") val versionCompatibleEnable: Boolean = false,
    @SerialName("mount_call_enabled") val mountCallEnabled: Boolean = false,
    @SerialName("is_ea") val isEa: Int = 0,
    @SerialName("achievement_enabled") val achievementEnabled: Int = 0,
    @SerialName("achievement_configs") val achievementConfigs: List<JsonElement> = emptyList(),
    @SerialName("achievement_background_url") val achievementBackgroundUrl: String = "",
    @SerialName("is_spigot") val isSpigot: Boolean = false,
    @SerialName("banner_pic") val bannerPic: String = "",
    @SerialName("season_begin") val seasonBegin: Int = 0,
    @SerialName("is_lottery_reward") val isLotteryReward: Boolean = false,
    @SerialName("item_update_push") val itemUpdatePush: Boolean = false,
    @SerialName("lottery_id") val lotteryId: Int = 0,
    @SerialName("is_persona") val isPersona: Boolean = false,
    @SerialName("is_recommend") val isRecommend: Boolean = false,
    @SerialName("need_method_uuid") val needMethodUuid: Boolean = false,
    @SerialName("need_behaviour_uuid") val needBehaviourUuid: Boolean = false,
    @SerialName("dyeing_origin") val dyeingOrigin: Boolean = false,
    @SerialName("is_vip_benefit") val isVipBenefit: Boolean = false,
    @SerialName("is_test_server") val isTestServer: Boolean = false,
    @SerialName("is_access_by_uid") val isAccessByUid: Boolean = false,
    @SerialName("is_can_comment") val isCanComment: Boolean = false,
    @SerialName("is_quick_upload") val isQuickUpload: Boolean = false,
    @SerialName("weak_offline") val weakOffline: Boolean = false,
    @SerialName("weak_offline_reason") val weakOfflineReason: String = "",
    @SerialName("running_status") val runningStatus: String = "normal",
    @SerialName("is_domain_server_item") val isDomainServerItem: Int = 0,
    @SerialName("main_city") val mainCity: Boolean = false,
    @SerialName("pe_is_add_play_plan") val peIsAddPlayPlan: Boolean,
    @SerialName("play_plan_expire_time") val playPlanExpireTime: Int? = null,
    @SerialName("play_plan_expire_month") val playPlanExpireMonth: Int? = null,

    @SerialName("dyeing_relation") val dyeingRelation: JsonObject = JsonObject(emptyMap()),
    val dyeing: String = "",
    @SerialName("persona_mtypeid") val personaMtypeid: Int = 0,
    @SerialName("persona_stypeid") val personaStypeid: Int = 0,
    @SerialName("relate_item_id") val relateItemId: Long = 0,
    @SerialName("prerequisite_item_ids") val prerequisiteItemIds: List<JsonElement> = emptyList(),
    @SerialName("prerequisite_items") val prerequisiteItems: List<JsonElement> = emptyList(),
    @SerialName("relate_item_weak_offline") val relateItemWeakOffline: Boolean = false,
    @SerialName("white_list") val whiteList: List<JsonElement> = emptyList(),
    @SerialName("silent_white_list") val silentWhiteList: List<JsonElement> = emptyList(),
    @SerialName("is_joint_activity") val isJointActivity: Boolean = false,
    @SerialName("joint_activity_detail") val jointActivityDetail: JsonObject = JsonObject(emptyMap()),
    @SerialName("joint_activity_name") val jointActivityName: String = "",
    @SerialName("joint_activity_tag") val jointActivityTag: List<JsonElement> = emptyList(),
    @SerialName("collection_id") val collectionId: String = "0",
    @SerialName("collection_name") val collectionName: String = "",
    @SerialName("is_official_item") val isOfficialItem: Boolean = false,
    @SerialName("openbeta_time") val openbetaTime: JsonElement = JsonNull,
    @SerialName("commercial_time") val commercialTime: JsonElement = JsonNull,
    val res: List<JsonObject> = emptyList(),
    val channel: List<JsonObject> = emptyList(),
    @SerialName("video_info_list") val videoInfoList: List<ResourceDetailVideoInfo> = emptyList(),
    @SerialName("dlc_info") val dlcInfo: WorkUpdateDlcInfoDTO = WorkUpdateDlcInfoDTO(),
    @SerialName("guide_list") val guideList: List<JsonElement> = emptyList(),
    @SerialName("sync_item_info") val syncItemInfo: WorkUpdateSyncItemInfoDTO? = null
)

@Serializable
data class WorkUpdateDlcInfoDTO(
    @SerialName("dlc_switch") val dlcSwitch: Boolean = false,
    @SerialName("dlc_type") val dlcType: String = "off",
    val master: JsonObject = JsonObject(emptyMap()),
    @SerialName("slave_list") val slaveList: List<JsonElement> = emptyList()
)

@Serializable
data class WorkUpdateSyncItemInfoDTO(
    @SerialName("weak_offline") val weakOffline: Boolean = false,
    @SerialName("weak_offline_reason") val weakOfflineReason: String = "",
    @SerialName("item_id") val itemId: String = "",
    @SerialName("item_name") val itemName: String = "",
    val category: String = "",
    @SerialName("include_map") val includeMap: Boolean = false,
    val tag: List<Int> = emptyList(),
    val requirement: List<ResourceRequirementData> = emptyList(),
    val brief: String = "",
    @SerialName("game_host") val gameHost: String = "",
    val info: String = "",
    @SerialName("available_scope") val availableScope: String = "",
    @SerialName("pri_type") val priType: Int = 0,
    @SerialName("label_type_list") val labelTypeList: List<Int> = emptyList(),
    @SerialName("sub_type") val subType: Int = 0,
    val channel: List<WorkUpdateSyncChannelDTO> = emptyList()
)

@Serializable
data class WorkUpdateSyncChannelDTO(
    @SerialName("channel_id") val channelId: Int = 0,
    @SerialName("channel_url") val channelUrl: JsonElement = JsonPrimitive(""),
    @SerialName("channel_required") val channelRequired: Boolean = false,
    val version: Int = 0
)

fun ResourceDetailVO.toWorkUpdateDTO(
    isCheckApply: Boolean,
    currentEpochSeconds: Long = Clock.System.now().epochSeconds
): WorkUpdateDTO {
    val isPlayPlanExpired = peIsAddPlayPlan && playPlanExpireTime > 0 && playPlanExpireTime < currentEpochSeconds
    return WorkUpdateDTO(
    isCheckApply = isCheckApply,
    preReviewVideo = preReviewVideo.ifEmpty { "{}" },
    itemName = itemName,
    itemId = itemId,
    itemVersion = itemVersion,
    normalNumber = normalNumber,
    mcVersion = mcVersion.toJsonArray().mapNotNull { (it as? JsonPrimitive)?.content },
    onlinePlatform = onlinePlatform,
    labelTypeList = labelTypeList,
    priType = priType,
    subType = subType,
    modSecondType = modSecondType,
    modVersion = modVersion,
    info = info,
    rarity = rarity,
    tag = tags,
    multiTags = multiTags.ifEmpty { "0" },
    requirement = requirement,
    modId = modId,
    javaVersion = javaVersion,
    updateSummary = updateSummary,
    currentChangeLog = currentChangeLog,
    activityDesc = activityDesc,
    peGameIntroduction = peGameIntroduction,
    bodyType = bodyType,
    vanityNumber = vanityNumber,
    removeDomainServerReason = removeDomainServerReason,
    priceType = priceType,
    priceRank = priceRank,
    trialDuration = trialDuration,
    price = price,
    iosPrice = iosPrice,
    iosPriceType = iosPriceType,
    iosJellyId = iosJellyId,
    androidPrice = androidPrice,
    androidPriceType = androidPriceType,
    advObtainNum = advObtainNum,
    forceEncrypt = forceEncrypt,
    pure = pure,
    claimItemEnabled = claimItemEnabled != 0,
    exchangeCurrency = exchangeCurrency,
    exchangeCurrencyType = exchangeCurrencyType.ifEmpty { "ordinary" },
    decomposeCurrency = decomposeCurrency,
    decomposeCurrencyType = decomposeCurrencyType.ifEmpty { "ordinary" },
    discount = discount,
    chargeType = chargeType,
    chargeDesc = chargeDesc,
    lobbyMinNum = lobbyMinNum,
    lobbyMaxNum = lobbyMaxNum,
    lobbyForceMaxNum = lobbyForceMaxNum,
    lobbyTags = lobbyTags,
    lobbyCamps = lobbyCamps,
    lobbyPlayerNum = lobbyPlayerNum,
    lobbyNormalMode = lobbyNormalMode,
    lobbyReconnectTime = lobbyReconnectTime,
    isLobbyCompetitive = isLobbyCompetitive,
    isAsymmetric = isAsymmetric,
    lobbyCommercialize = lobbyCommercialize,
    peItemId = peItemId,
    peEmotesId = peEmotesId,
    peMcItemId = peMcItemId,
    peHomeCash = peHomeCash,
    peFrameId = peFrameId,
    peFurnitureId = peFurnitureId,
    peSixMonthVipId = peSixMonthVipId,
    pePassportTenId = pePassportTenId,
    peUserBackgroundId = peUserBackgroundId,
    peActivityCoupon = peActivityCoupon,
    peChatBubbleId = peChatBubbleId,
    peOneMonthVipId = peOneMonthVipId,
    peLotteryChance = peLotteryChance,
    isSync = isSync,
    syncPcFlag = syncPcFlag,
    vipOnly = vipOnly,
    isSeasonMod = isSeasonMod,
    activityOnly = activityOnly,
    searchable = searchable,
    isOriginal = isOriginal,
    corpProofImage = corpProofImage.takeIf { it.isNotBlank() },
    antiCheatEnable = antiCheatEnable,
    versionCompatibleEnable = versionCompatibleEnable,
    mountCallEnabled = mountCallEnabled,
    isEa = isEa,
    achievementEnabled = achievementEnabled,
    achievementConfigs = achievementConfigs,
    achievementBackgroundUrl = achievementBackgroundUrl,
    isSpigot = isSpigot,
    bannerPic = bannerPic,
    seasonBegin = seasonBegin,
    isLotteryReward = isLotteryReward,
    itemUpdatePush = itemUpdatePush,
    lotteryId = lotteryId,
    isPersona = isPersona,
    isRecommend = isRecommend,
    needMethodUuid = needMethodUuid,
    needBehaviourUuid = needBehaviourUuid,
    dyeingOrigin = dyeingOrigin,
    isVipBenefit = isVipBenefit,
    isTestServer = isTestServer,
    isAccessByUid = isAccessByUid,
    isCanComment = isCanComment,
    isQuickUpload = isQuickUpload,
    weakOffline = weakOffline,
    weakOfflineReason = weakOfflineReason,
    runningStatus = runningStatus.ifEmpty { "normal" },
    isDomainServerItem = isDomainServerItem,
    mainCity = mainCity,
    peIsAddPlayPlan = peIsAddPlayPlan,
    playPlanExpireTime = if (isPlayPlanExpired) null else playPlanExpireTime,
    playPlanExpireMonth = if (isPlayPlanExpired) 0 else null,
    dyeingRelation = dyeingRelation,
    dyeing = dyeing,
    personaMtypeid = personaMtypeid,
    personaStypeid = personaStypeid,
    relateItemId = relateItemId.toLongOrNull() ?: 0L,
    prerequisiteItemIds = resolvePrerequisiteItemIds(prerequisiteItemIds, prerequisiteItems),
    prerequisiteItems = prerequisiteItems,
    relateItemWeakOffline = relateItemWeakOffline,
    whiteList = whitelist.toJsonArray(),
    silentWhiteList = silentWhiteList,
    isJointActivity = isJointActivity,
    jointActivityDetail = jointActivityDetail,
    jointActivityName = jointActivityName,
    jointActivityTag = jointActivityTag,
    collectionId = collectionId.ifEmpty { "0" },
    collectionName = collectionName,
    isOfficialItem = isOfficialItem,
    res = res.map { it.toUpdateResJson() },
    channel = channel.map { it.toUpdateChannelJson() },
    videoInfoList = videoInfoList,
    dlcInfo = WorkUpdateDlcInfoDTO(
        dlcSwitch = dlcInfo.dlcSwitch,
        dlcType = dlcInfo.dlcType.ifEmpty { "off" },
        master = dlcInfo.master.toJsonObject(),
        slaveList = dlcInfo.slaveList.toJsonArray()
    ),
    guideList = guideList,
    syncItemInfo = syncItemInfo.takeIf { syncPcFlag }?.let {
        WorkUpdateSyncItemInfoDTO(
            weakOffline = it.weakOffline,
            weakOfflineReason = it.weakOfflineReason,
            itemId = it.itemId,
            itemName = it.itemName,
            category = it.category,
            includeMap = it.includeMap,
            tag = it.tag,
            requirement = it.requirement,
            brief = it.brief,
            gameHost = it.gameHost.orEmpty(),
            info = it.info,
            availableScope = it.availableScope,
            priType = it.priType,
            subType = it.subType,
            channel = it.channel.map { channel ->
                WorkUpdateSyncChannelDTO(
                    channel.channelId,
                    channel.toUpdateChannelUrlJson(),
                    false,
                    channel.version ?: 0
                )
            }
        )
    }
)
}

private fun String?.toJsonObject(): JsonObject = runCatching {
    JSONConverter.parseToJsonElement(this.orEmpty()).jsonObject
}.getOrDefault(JsonObject(emptyMap()))

private fun String?.toJsonArray(): JsonArray = runCatching {
    JSONConverter.parseToJsonElement(this.orEmpty()).jsonArray
}.getOrElse {
    if (this.isNullOrEmpty()) JsonArray(emptyList()) else JsonArray(listOf(JsonPrimitive(this)))
}

/**
 * 解析 update 请求体的 `prerequisite_item_ids`：
 * 优先采用显式设置的 `prerequisiteItemIds`；若为空但 `prerequisiteItems` 非空（如直接回写
 * GET 详情结果进行局部资源保存），从 `prerequisiteItems[].item_id` 提取，避免覆盖清空已有前置关系。
 */
private fun resolvePrerequisiteItemIds(
    ids: List<JsonElement>,
    items: List<JsonElement>
): List<JsonElement> {
    if (ids.isNotEmpty()) return ids
    return items.mapNotNull { element ->
        ((element as? JsonObject)?.get("item_id") as? JsonPrimitive)?.contentOrNull
            ?.takeIf { it.isNotEmpty() }
            ?.let(::JsonPrimitive)
    }
}

/**
 * res 项 → update 请求体 JSON：
 * - fileInfo 非空（新上传）：res_url 为 FileInfoDTO 回执对象（与 create 的 WorkCreateRes 对齐，后端据此识别资源）。
 * - fileInfo 为空（保持原资源）：原样输出完整 ResourceDetailRes（含 cdn_info，后端据其保持原资源）。
 * ponytail: res_url 读(占位符)/写(回执)不对称，用 fileInfo 标记区分，避免引入两套 res 模型。
 */
private fun ResourceDetailRes.toUpdateResJson(): JsonObject =
    if (fileInfo != null) buildJsonObject {
        put("res_url", JSONConverter.encodeToJsonElement(fileInfo))
        put("res_name", resName)
        put("add_version", addVersion)
        put("mc_version", JSONConverter.encodeToJsonElement(mcVersion))
    } else JSONConverter.encodeToJsonElement(this).jsonObject

private fun ResourceDetailChannel.toUpdateChannelJson(): JsonObject =
    if (fileInfo != null) buildJsonObject {
        put("channel_id", channelId)
        put("channel_url", JSONConverter.encodeToJsonElement(fileInfo))
        put("version", version)
    } else JSONConverter.encodeToJsonElement(this).jsonObject

private fun ResourceDetailSyncChannel.toUpdateChannelUrlJson(): JsonElement =
    fileInfo?.let { JSONConverter.encodeToJsonElement(it) } ?: JsonPrimitive(channelUrl)
