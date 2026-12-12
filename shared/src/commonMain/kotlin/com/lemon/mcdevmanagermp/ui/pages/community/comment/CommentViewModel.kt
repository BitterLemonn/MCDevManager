package com.lemon.mcdevmanagermp.ui.pages.community.comment

import androidx.lifecycle.viewModelScope
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.repository.CommentRepositoryImpl
import com.lemon.mcdevmanagermp.data.vo.netease.comment.DeveloperReplyData
import com.lemon.mcdevmanagermp.domain.comment.CommentUseCase
import com.lemon.mcdevmanagermp.ui.base.BaseViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Clock

class CommentViewModel(
    private val commentUseCase: CommentUseCase = CommentUseCase(
        commentRepository = CommentRepositoryImpl.INSTANCE
    ),
    autoLoad: Boolean = true
) : BaseViewModel<CommentState, CommentAction, CommentEffect>(CommentState()) {

    companion object {
        private const val PAGE_SIZE = 20
        private const val SEARCH_DEBOUNCE_MS = 380L
    }

    private var searchJob: Job? = null
    private var loadJob: Job? = null
    private var requestVersion: Long = 0L

    init {
        if (autoLoad) {
            dispatch(CommentAction.LoadComments)
        }
    }

    override fun dispatch(action: CommentAction) {
        when (action) {
            CommentAction.LoadComments -> loadComments(isRefresh = true)
            CommentAction.LoadMore -> loadComments(isRefresh = false)
            CommentAction.Refresh -> {
                setState { copy(isRefreshing = true, errorMessage = null) }
                loadComments(isRefresh = true)
            }

            is CommentAction.SelectComment -> {
                val changed = state.value.selectedCommentId != action.commentId
                setState {
                    copy(
                        selectedCommentId = action.commentId,
                        replyText = if (changed) "" else replyText
                    )
                }
            }

            is CommentAction.UpdateReplyText -> {
                val cleaned = sanitizeCommentReply(action.text)
                if (cleaned != action.text) {
                    sendEffect(CommentEffect.ShowToast("评论回复暂不支持 Emoji，已自动过滤"))
                }
                setState { copy(replyText = cleaned) }
            }

            is CommentAction.SubmitReply -> replyComment(action.commentId, state.value.replyText)

            is CommentAction.UpdateSearchKey -> {
                setState { copy(searchKey = action.key) }
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(SEARCH_DEBOUNCE_MS)
                    loadComments(isRefresh = true)
                }
            }

            is CommentAction.FilterByWorkName -> {
                searchJob?.cancel()
                setState { copy(searchKey = action.workName) }
                loadComments(isRefresh = true)
            }

            is CommentAction.ToggleTag -> {
                setState {
                    val next = selectedTags.toMutableSet()
                    if (!next.add(action.tag)) next.remove(action.tag)
                    copy(selectedTags = next)
                }
                loadComments(isRefresh = true)
            }

            is CommentAction.SelectReplyState -> {
                if (state.value.replyStateFilter == action.filter) return
                setState { copy(replyStateFilter = action.filter) }
                loadComments(isRefresh = true)
            }

            is CommentAction.SelectSortOrder -> {
                if (state.value.sortOrder == action.order) return
                setState { copy(sortOrder = action.order) }
                loadComments(isRefresh = true)
            }

            is CommentAction.SelectDatePreset -> {
                if (action.preset == CommentDatePreset.CUSTOM) {
                    setState { copy(datePreset = CommentDatePreset.CUSTOM) }
                    return
                }
                val (start, end) = resolveCommentDatePreset(action.preset)
                setState {
                    copy(
                        datePreset = action.preset,
                        startDate = start,
                        endDate = end
                    )
                }
                loadComments(isRefresh = true)
            }

            is CommentAction.SetCustomDateRange -> {
                val normalizedStart = action.startDate
                val normalizedEnd = action.endDate
                val (orderedStart, orderedEnd) = if (
                    normalizedStart != null && normalizedEnd != null && normalizedStart > normalizedEnd
                ) {
                    normalizedEnd to normalizedStart
                } else {
                    normalizedStart to normalizedEnd
                }
                val nextPreset = if (orderedStart == null && orderedEnd == null) {
                    CommentDatePreset.ALL
                } else {
                    CommentDatePreset.CUSTOM
                }
                setState {
                    copy(
                        datePreset = nextPreset,
                        startDate = orderedStart,
                        endDate = orderedEnd
                    )
                }
                loadComments(isRefresh = true)
            }

            CommentAction.ClearDateRange -> {
                if (state.value.startDate == null && state.value.endDate == null &&
                    state.value.datePreset == CommentDatePreset.ALL
                ) return
                setState {
                    copy(
                        datePreset = CommentDatePreset.ALL,
                        startDate = null,
                        endDate = null
                    )
                }
                loadComments(isRefresh = true)
            }

            is CommentAction.ToggleStar -> {
                setState {
                    val next = filterStars.toMutableSet()
                    if (!next.add(action.star)) next.remove(action.star)
                    copy(filterStars = next)
                }
            }

            CommentAction.ToggleFilterPanel -> {
                setState { copy(isFilterExpanded = !isFilterExpanded) }
            }

            CommentAction.ClearFilters -> {
                searchJob?.cancel()
                setState {
                    copy(
                        searchKey = "",
                        selectedTags = emptySet(),
                        replyStateFilter = CommentReplyStateFilter.ALL,
                        sortOrder = CommentSortOrder.DESC,
                        datePreset = CommentDatePreset.ALL,
                        startDate = null,
                        endDate = null,
                        filterStars = emptySet(),
                        isFilterExpanded = false
                    )
                }
                loadComments(isRefresh = true)
            }
        }
    }

    private fun loadComments(isRefresh: Boolean) {
        val snapshot = state.value
        if (!isRefresh) {
            if (snapshot.isLoadOver || snapshot.isLoading || snapshot.isLoadingMore) return
            if (snapshot.totalCount > 0 && snapshot.commentList.size >= snapshot.totalCount) {
                setState { copy(isLoadOver = true) }
                return
            }
        }

        val version = ++requestVersion
        if (isRefresh) {
            loadJob?.cancel()
            setState {
                copy(
                    isLoading = true,
                    isLoadingMore = false,
                    currentPage = 0,
                    isLoadOver = false,
                    errorMessage = null
                )
            }
        } else {
            setState { copy(isLoadingMore = true, errorMessage = null) }
        }

        val page = if (isRefresh) 0 else snapshot.currentPage
        val queryKey = snapshot.searchKey.trim().takeIf { it.isNotEmpty() }
        val queryTag = buildCommentTagQuery(snapshot.selectedTags)
        val queryState = snapshot.replyStateFilter.apiValue
        val queryStartDate = snapshot.startDate?.toNeteaseDateParam()
        val queryEndDate = snapshot.endDate?.toNeteaseDateParam()
        val queryOrder = snapshot.sortOrder.apiValue

        loadJob = viewModelScope.launch {
            val result = commentUseCase.getCommentList(
                start = page * PAGE_SIZE,
                span = PAGE_SIZE,
                key = queryKey,
                tag = queryTag,
                state = queryState,
                startDate = queryStartDate,
                endDate = queryEndDate,
                order = queryOrder
            )

            // 忽略过期请求，防止快速切换筛选条件时旧响应覆盖新列表
            if (version != requestVersion) return@launch

            when (result) {
                is NetworkState.Success -> {
                    val data = result.data
                    if (data != null) {
                        setState {
                            val merged = if (isRefresh) {
                                data.data
                            } else {
                                val existingIds = commentList.mapTo(HashSet(commentList.size)) { it.id }
                                commentList + data.data.filter { it.id !in existingIds }
                            }
                            val nextSelectedId = selectedCommentId?.takeIf { id ->
                                merged.any { it.id == id }
                            }
                            val reachedEnd = data.data.isEmpty() || merged.size >= data.count
                            copy(
                                commentList = merged,
                                totalCount = data.count,
                                currentPage = page + 1,
                                selectedCommentId = nextSelectedId,
                                isLoadOver = reachedEnd,
                                isLoading = false,
                                isLoadingMore = false,
                                isRefreshing = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        setState {
                            copy(
                                isLoading = false,
                                isLoadingMore = false,
                                isRefreshing = false,
                                isLoadOver = true
                            )
                        }
                    }
                }

                is NetworkState.Error -> {
                    setState {
                        copy(
                            isLoading = false,
                            isLoadingMore = false,
                            isRefreshing = false,
                            errorMessage = result.msg
                        )
                    }
                    sendEffect(CommentEffect.ShowToast(result.msg))
                }
            }
        }
    }

    private fun replyComment(commentId: String, rawContent: String) {
        val cleaned = sanitizeCommentReply(rawContent).trim()
        if (cleaned.isEmpty()) {
            sendEffect(CommentEffect.ShowToast("请输入回复内容"))
            return
        }
        if (cleaned.length > COMMENT_REPLY_MAX_LENGTH) {
            sendEffect(CommentEffect.ShowToast("回复内容不能超过 $COMMENT_REPLY_MAX_LENGTH 字"))
            return
        }
        val target = state.value.commentList.find { it.id == commentId }
        if (target?.isReplied == true) {
            sendEffect(CommentEffect.ShowToast("该评论已回复，暂不支持重复回复"))
            return
        }

        setState { copy(isReplying = true) }
        viewModelScope.launch {
            when (val result = commentUseCase.replyComment(commentId, cleaned)) {
                is NetworkState.Success -> {
                    val nowSec = Clock.System.now().epochSeconds
                    val replyEntry = DeveloperReplyData(
                        id = "local_${commentId}_$nowSec",
                        comment = cleaned,
                        publishTime = nowSec
                    )
                    setState {
                        val updatedList = commentList.map { item ->
                            if (item.id == commentId) {
                                val nextCount = (item.commentedCount + 1).toString()
                                item.copy(
                                    developerReply = listOf(replyEntry),
                                    commentedNum = nextCount
                                )
                            } else {
                                item
                            }
                        }
                        copy(
                            commentList = updatedList,
                            replyText = "",
                            isReplying = false
                        )
                    }
                    sendEffect(CommentEffect.ReplySuccess)
                    sendEffect(CommentEffect.ShowToast("回复成功，将同步提醒玩家"))
                }

                is NetworkState.Error -> {
                    setState { copy(isReplying = false) }
                    sendEffect(CommentEffect.ShowToast(result.msg.ifBlank { "回复失败，请稍后重试" }))
                }
            }
        }
    }
}
