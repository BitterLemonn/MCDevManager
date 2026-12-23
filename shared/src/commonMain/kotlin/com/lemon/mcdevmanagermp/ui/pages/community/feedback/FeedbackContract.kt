package com.lemon.mcdevmanagermp.ui.pages.community.feedback

import com.lemon.mcdevmanagermp.data.vo.netease.feedback.FeedbackData
import com.lemon.mcdevmanagermp.utils.extension.IUiAction
import com.lemon.mcdevmanagermp.utils.extension.IUiEffect
import com.lemon.mcdevmanagermp.utils.extension.IUiState

data class FeedbackState(
    val feedbackList: List<FeedbackData> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isLoadOver: Boolean = false,
    val currentPage: Int = 0,
    val totalCount: Int = 0,
    val selectedFeedback: FeedbackData? = null,
    val replyText: String = "",
    val isReplying: Boolean = false,
    // Server-side filters (trigger API reload)
    val filterType: String? = null,
    val searchKey: String = "",
    // Client-side filters (applied to loaded data)
    val filterReplied: Boolean? = null, // null=all, true=replied, false=unreplied
    // UI state
    val isFilterExpanded: Boolean = false,
) : IUiState {

    /** 经过客户端回复状态过滤后的展示列表 */
    val filteredFeedbackList: List<FeedbackData>
        get() = if (filterReplied != null) {
            feedbackList.filter { (it.reply != null) == filterReplied }
        } else {
            feedbackList
        }

    /** 是否存在任意生效筛选/搜索条件 */
    val hasActiveFilters: Boolean
        get() = filterType != null || searchKey.isNotBlank() || filterReplied != null

    /** 筛选面板内已激活的筛选维度数（不含搜索关键词） */
    val activeFilterCount: Int
        get() = (if (filterType != null) 1 else 0) + (if (filterReplied != null) 1 else 0)

    /** 已加载样本中已回复条数 */
    val loadedRepliedCount: Int
        get() = feedbackList.count { it.reply != null }

    /** 已加载样本中未回复条数 */
    val loadedUnrepliedCount: Int
        get() = feedbackList.count { it.reply == null }

    /** 已加载样本中附带图片的条数 */
    val loadedWithImagesCount: Int
        get() = feedbackList.count { it.picList.isNotEmpty() }

    /** 已加载样本中附带日志文件的条数 */
    val loadedWithLogsCount: Int
        get() = feedbackList.count { it.haveLogFile }

    /** 当前过滤条件下的匹配条数（客户端回复筛选时取过滤后列表大小） */
    val displayedMatchedCount: Int
        get() = if (filterReplied != null) filteredFeedbackList.size else totalCount
}

sealed interface FeedbackAction : IUiAction {
    data object LoadFeedback : FeedbackAction
    data object LoadMore : FeedbackAction
    data object Refresh : FeedbackAction
    data class SelectFeedback(val feedback: FeedbackData?) : FeedbackAction
    data class UpdateReplyText(val text: String) : FeedbackAction
    data class SubmitReply(val feedbackId: String) : FeedbackAction
    // Server-side filter changes (trigger reload)
    data class UpdateFilterType(val type: String?) : FeedbackAction
    data class UpdateSearchKey(val key: String) : FeedbackAction
    data class FilterByWorkName(val workName: String) : FeedbackAction
    // Client-side filter changes (no reload)
    data class UpdateFilterReplied(val replied: Boolean?) : FeedbackAction
    // UI
    data object ToggleFilterPanel : FeedbackAction
    data object ClearFilters : FeedbackAction
}

sealed interface FeedbackEffect : IUiEffect {
    data class ShowToast(val message: String) : FeedbackEffect
    data object ReplySuccess : FeedbackEffect
}
