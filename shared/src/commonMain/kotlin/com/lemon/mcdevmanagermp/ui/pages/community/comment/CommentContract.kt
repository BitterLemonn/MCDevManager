package com.lemon.mcdevmanagermp.ui.pages.community.comment

import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentData
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.ConflictModsVO
import com.lemon.mcdevmanagermp.utils.extension.IUiAction
import com.lemon.mcdevmanagermp.utils.extension.IUiEffect
import com.lemon.mcdevmanagermp.utils.extension.IUiState
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.json.Json
import kotlin.time.Clock

/** 官方评论回复字数上限 */
const val COMMENT_REPLY_MAX_LENGTH = 100

/**
 * 网易开发者平台官方评论类型枚举（`comment_tag` 查询编码，支持 `__` 拼接多选）。
 */
enum class CommentTagOption(val apiCode: String, val label: String) {
    DEFAULT("0", "默认类型"),
    HELP("10", "问题求助"),
    REVIEW("20", "模组评测"),
    GUIDE("30", "玩法攻略"),
    SUGGESTION("40", "建议反馈"),
    DISCUSSION("50", "其他讨论"),
    CONFLICT("60", "组件冲突");

    companion object {
        fun fromLabel(label: String): CommentTagOption? =
            entries.find { it.label == label.trim() }
    }
}

/**
 * 回复状态服务端筛选枚举（对应 `comment_state` 参数）。
 */
enum class CommentReplyStateFilter(val apiValue: Int?, val label: String) {
    ALL(null, "全部"),
    UNREPLIED(0, "未回复"),
    REPLIED(1, "已回复")
}

/**
 * 评论时间排序枚举（对应 `order` 参数）。
 */
enum class CommentSortOrder(val apiValue: String, val label: String) {
    DESC("DESC", "最新优先"),
    ASC("ASC", "最早优先")
}

/**
 * 日期范围预设枚举（提交服务端时格式化为 `yyyyMMdd`）。
 */
enum class CommentDatePreset(val label: String, val daysBack: Int?) {
    ALL("全部日期", null),
    TODAY("今天", 0),
    WEEK("近 7 天", 7),
    MONTH("近 30 天", 30),
    QUARTER("近 90 天", 90),
    CUSTOM("自定义", null)
}

/**
 * 评论概览统计数据（服务端命中总数 + 当前已加载样本的聚合指标）。
 */
data class CommentSummary(
    val serverTotalCount: Int = 0,
    val loadedCount: Int = 0,
    val displayedCount: Int = 0,
    val loadedRepliedCount: Int = 0,
    val loadedUnrepliedCount: Int = 0,
    val averageStars: Double? = null,
    val ratedCount: Int = 0
)

/** 将多选评论类型编码为官方服务端要求的 `__` 拼接格式（空集返回 null）。 */
fun buildCommentTagQuery(tags: Set<CommentTagOption>): String? {
    if (tags.isEmpty()) return null
    return CommentTagOption.entries
        .filter { it in tags }
        .joinToString("__") { it.apiCode }
}

/** 将 LocalDate 格式化为网易评论接口要求的 `yyyyMMdd` 参数。 */
fun LocalDate.toNeteaseDateParam(): String {
    val y = year.toString().padStart(4, '0')
    val m = month.number.toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "$y$m$d"
}

/** 将 LocalDate 格式化为界面展示的 `yyyy-MM-dd`。 */
fun LocalDate.toDisplayDate(): String {
    val y = year.toString().padStart(4, '0')
    val m = month.number.toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "$y-$m-$d"
}

/** 计算快捷日期预设对应的 (startDate, endDate)，基于东八区自然日。 */
fun resolveCommentDatePreset(
    preset: CommentDatePreset,
    today: LocalDate = Clock.System.now().toLocalDateTime(TimeZone.of("Asia/Shanghai")).date
): Pair<LocalDate?, LocalDate?> {
    val days = preset.daysBack ?: return null to null
    val start = if (days == 0) today else today.minus(days, DateTimeUnit.DAY)
    return start to today
}

/**
 * 过滤网易评论回复接口不支持的 Emoji 与变体选择符，保留中英文、数字与常见标点。
 */
fun sanitizeCommentReply(input: String): String {
    if (input.isEmpty()) return input
    val sb = StringBuilder(input.length)
    var i = 0
    while (i < input.length) {
        val ch = input[i]
        // 跳过 UTF-16 代理对（补充平面字符，涵盖绝大多数现代 Emoji）
        if (ch.isHighSurrogate()) {
            i += if (i + 1 < input.length && input[i + 1].isLowSurrogate()) 2 else 1
            continue
        }
        val code = ch.code
        val isBlockedSymbol =
            code == 0xFE0F || // Variation Selector-16
                code == 0x200D || // Zero Width Joiner
                code == 0x20E3 || // Combining Enclosing Keycap
                code in 0x2600..0x27BF || // Misc Symbols & Dingbats
                code in 0x2300..0x23FF || // Misc Technical (watch/hourglass etc.)
                code in 0x2B00..0x2BFF || // Misc Symbols and Arrows
                code in 0x2190..0x21FF || // Arrows
                code in 0x25A0..0x25FF || // Geometric shapes used as emoji
                code == 0x00A9 || code == 0x00AE || code == 0x2122 || code == 0x2139 ||
                code == 0x203C || code == 0x2049 || code == 0x3030 || code == 0x303D ||
                code == 0x3297 || code == 0x3299
        if (!isBlockedSymbol) {
            sb.append(ch)
        }
        i++
    }
    return sb.toString()
}

private val commentConflictJson = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

/**
 * 尝试将组件冲突类型评论的 JSON 正文解析为结构化 [ConflictModsVO]。
 */
fun parseCommentConflict(rawContent: String): ConflictModsVO? {
    val trimmed = rawContent.trim()
    if (!trimmed.startsWith("{")) return null
    return runCatching { commentConflictJson.decodeFromString<ConflictModsVO>(trimmed) }.getOrNull()
}

/** 评论冲突类型编码映射（与网易开发者后台保持一致） */
fun conflictTypeLabel(code: Int): String = when (code) {
    0 -> "界面元素遮挡"
    1 -> "内容缺失"
    2 -> "功能互相影响"
    3 -> "其他"
    else -> "未知类型($code)"
}

/**
 * 评论线程归组结果：
 * - [rootComments] 为顶层展示列表（不含已归入主评论的关联回复）
 * - [relatedRepliesByParent] 为按主评论 `_id` 聚合的关联回复列表（按发布时间升序）
 */
data class CommentThreadGrouping(
    val rootComments: List<CommentData>,
    val relatedRepliesByParent: Map<String, List<CommentData>>
)

/**
 * 根据 `master_id` / `reply_id` 将同列表内的关联回复自动归组到对应主评论下方。
 * 若某条子回复的父评论不在当前列表中，则保留在顶层列表中避免数据丢失。
 */
fun groupCommentThreads(comments: List<CommentData>): CommentThreadGrouping {
    if (comments.isEmpty()) {
        return CommentThreadGrouping(emptyList(), emptyMap())
    }
    val idSet = comments.mapTo(HashSet(comments.size)) { it.id }
    val parentById = HashMap<String, String>()
    for (item in comments) {
        val candidate = item.masterId.trim().takeIf { it.isNotEmpty() && it != "0" && it != item.id && it in idSet }
            ?: item.replyId.trim().takeIf { it.isNotEmpty() && it != "0" && it != item.id && it in idSet }
        if (candidate != null) {
            parentById[item.id] = candidate
        }
    }
    if (parentById.isEmpty()) {
        return CommentThreadGrouping(comments, emptyMap())
    }

    // 解析多层链式引用至最终根评论（带访问集合防环）
    fun resolveRoot(id: String): String {
        var cur = id
        val visited = HashSet<String>()
        while (cur in parentById && visited.add(cur)) {
            cur = parentById.getValue(cur)
        }
        return cur
    }

    val grouped = LinkedHashMap<String, MutableList<CommentData>>()
    val roots = ArrayList<CommentData>(comments.size)
    for (item in comments) {
        if (item.id in parentById) {
            val rootId = resolveRoot(item.id)
            if (rootId != item.id) {
                grouped.getOrPut(rootId) { mutableListOf() }.add(item)
            } else {
                roots.add(item)
            }
        } else {
            roots.add(item)
        }
    }
    val sortedMap = grouped.mapValues { (_, list) ->
        list.sortedBy { it.publishTime }
    }
    return CommentThreadGrouping(rootComments = roots, relatedRepliesByParent = sortedMap)
}

data class CommentState(
    val commentList: List<CommentData> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadOver: Boolean = false,
    val currentPage: Int = 0,
    val totalCount: Int = 0,
    val selectedCommentId: String? = null,
    val replyText: String = "",
    val isReplying: Boolean = false,
    val errorMessage: String? = null,
    // 服务端查询条件（变更后触发重新请求）
    val searchKey: String = "",
    val selectedTags: Set<CommentTagOption> = emptySet(),
    val replyStateFilter: CommentReplyStateFilter = CommentReplyStateFilter.ALL,
    val sortOrder: CommentSortOrder = CommentSortOrder.DESC,
    val datePreset: CommentDatePreset = CommentDatePreset.ALL,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    // 客户端本地即时筛选（作用于当前已加载列表）
    val filterStars: Set<Int> = emptySet(),
    // 界面展开态
    val isFilterExpanded: Boolean = false
) : IUiState {

    /** 按 master_id / reply_id 自动归组后的主评论与关联回复映射 */
    val threadGrouping: CommentThreadGrouping
        get() = groupCommentThreads(commentList)

    /** 经过归组与客户端星级筛选后的最终展示列表 */
    val displayedComments: List<CommentData>
        get() {
            val roots = threadGrouping.rootComments
            return if (filterStars.isEmpty()) {
                roots
            } else {
                roots.filter { it.starValue in filterStars }
            }
        }

    /** 获取指定主评论下自动关联的子回复列表 */
    fun relatedRepliesFor(commentId: String): List<CommentData> =
        threadGrouping.relatedRepliesByParent[commentId].orEmpty()

    /** 当前选中的评论对象（始终与列表内最新状态保持一致） */
    val selectedComment: CommentData?
        get() = selectedCommentId?.let { id -> commentList.find { it.id == id } }

    /** 是否存在过滤条件（不含纯排序切换） */
    val isFiltered: Boolean
        get() = searchKey.isNotBlank() ||
            selectedTags.isNotEmpty() ||
            replyStateFilter != CommentReplyStateFilter.ALL ||
            startDate != null ||
            endDate != null ||
            filterStars.isNotEmpty()

    /** 当前过滤条件下的匹配条数（本地星级筛选时取过滤后展示条数） */
    val displayedMatchedCount: Int
        get() = if (filterStars.isNotEmpty()) displayedComments.size else totalCount

    /** 高级筛选抽屉中当前已激活的条件数量 */
    val activeAdvancedFilterCount: Int
        get() {
            var count = 0
            if (selectedTags.isNotEmpty()) count += selectedTags.size
            if (startDate != null || endDate != null) count += 1
            if (sortOrder != CommentSortOrder.DESC) count += 1
            if (filterStars.isNotEmpty()) count += filterStars.size
            return count
        }

    /** 是否已按组件关键词/ID 进行筛选 */
    val isComponentFiltered: Boolean
        get() = searchKey.isNotBlank()

    /** 是否存在任何生效的筛选/搜索条件 */
    val hasActiveFilters: Boolean
        get() = searchKey.isNotBlank() ||
            selectedTags.isNotEmpty() ||
            replyStateFilter != CommentReplyStateFilter.ALL ||
            sortOrder != CommentSortOrder.DESC ||
            startDate != null ||
            endDate != null ||
            filterStars.isNotEmpty()

    /** 概览统计数据（均分仅在按组件筛选后统计） */
    val summary: CommentSummary
        get() {
            val loaded = commentList
            val replied = loaded.count { it.isReplied }
            val rated = loaded.mapNotNull { it.starValue.takeIf { s -> s in 1..5 } }
            val avg = if (isComponentFiltered && rated.isNotEmpty()) rated.average() else null
            return CommentSummary(
                serverTotalCount = totalCount,
                loadedCount = loaded.size,
                displayedCount = displayedComments.size,
                loadedRepliedCount = replied,
                loadedUnrepliedCount = (loaded.size - replied).coerceAtLeast(0),
                averageStars = avg,
                ratedCount = if (isComponentFiltered) rated.size else 0
            )
        }

    /** 当前日期范围的展示标签 */
    val dateRangeDisplayLabel: String?
        get() = when {
            startDate != null && endDate != null -> {
                if (datePreset != CommentDatePreset.CUSTOM && datePreset != CommentDatePreset.ALL) {
                    "${datePreset.label} (${startDate.toDisplayDate()} ~ ${endDate.toDisplayDate()})"
                } else {
                    "${startDate.toDisplayDate()} ~ ${endDate.toDisplayDate()}"
                }
            }
            startDate != null -> "${startDate.toDisplayDate()} 起"
            endDate != null -> "截至 ${endDate.toDisplayDate()}"
            else -> null
        }
}

sealed interface CommentAction : IUiAction {
    data object LoadComments : CommentAction
    data object LoadMore : CommentAction
    data object Refresh : CommentAction
    data class SelectComment(val commentId: String?) : CommentAction
    data class UpdateReplyText(val text: String) : CommentAction
    data class SubmitReply(val commentId: String) : CommentAction
    // 服务端筛选与排序
    data class UpdateSearchKey(val key: String) : CommentAction
    data class FilterByWorkName(val workName: String) : CommentAction
    data class ToggleTag(val tag: CommentTagOption) : CommentAction
    data class SelectReplyState(val filter: CommentReplyStateFilter) : CommentAction
    data class SelectSortOrder(val order: CommentSortOrder) : CommentAction
    data class SelectDatePreset(val preset: CommentDatePreset) : CommentAction
    data class SetCustomDateRange(val startDate: LocalDate?, val endDate: LocalDate?) : CommentAction
    data object ClearDateRange : CommentAction
    // 客户端本地筛选
    data class ToggleStar(val star: Int) : CommentAction
    // 界面操作
    data object ToggleFilterPanel : CommentAction
    data object ClearFilters : CommentAction
}

sealed interface CommentEffect : IUiEffect {
    data class ShowToast(val message: String) : CommentEffect
    data object ReplySuccess : CommentEffect
}
