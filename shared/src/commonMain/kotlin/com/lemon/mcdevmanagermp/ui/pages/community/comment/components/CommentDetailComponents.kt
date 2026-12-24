package com.lemon.mcdevmanagermp.ui.pages.community.comment.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.vo.netease.comment.CommentData
import com.lemon.mcdevmanagermp.data.vo.netease.feedback.ConflictModsVO
import com.lemon.mcdevmanagermp.ui.components.CollapsingTopBar
import com.lemon.mcdevmanagermp.ui.components.FinanceBadgeTone
import com.lemon.mcdevmanagermp.ui.components.FinanceMetricTile
import com.lemon.mcdevmanagermp.ui.components.FinanceStatusBadge
import com.lemon.mcdevmanagermp.ui.components.SelectableTextContainer
import com.lemon.mcdevmanagermp.ui.components.formatGrouped
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import com.lemon.mcdevmanagermp.ui.pages.community.comment.COMMENT_REPLY_MAX_LENGTH
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentState
import com.lemon.mcdevmanagermp.ui.pages.community.comment.CommentTagOption
import com.lemon.mcdevmanagermp.ui.pages.community.comment.conflictTypeLabel
import com.lemon.mcdevmanagermp.ui.pages.community.comment.parseCommentConflict
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMetrics
import com.lemon.mcdevmanagermp.ui.pages.community.components.CommunityLayoutMode
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.extension.formatDecimal
import com.lemon.mcdevmanagermp.utils.extension.toDateTimeString

/**
 * 评论详情工作区（Compact / Medium / Expanded 统一复用）：
 * - 顶部作品上下文与筛选/复制
 * - 玩家评论主体卡（可选中复制，含 5 星可视化、组件冲突结构化渲染）
 * - 开发者回复与关联回复记录区
 * - 底部回复编辑区（100 字校验 + Emoji 自动过滤）
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun CommentDetailWorkspace(
    comment: CommentData,
    relatedReplies: List<CommentData> = emptyList(),
    replyText: String,
    isReplying: Boolean,
    showTopBackBar: Boolean,
    onBack: () -> Unit,
    onReplyTextChange: (String) -> Unit,
    onSubmitReply: () -> Unit,
    onFilterByWork: (String) -> Unit,
    onCopyText: (label: String, value: String) -> Unit,
    navBarBottom: Dp,
    modifier: Modifier = Modifier,
    layoutMode: CommunityLayoutMode = CommunityLayoutMode.COMPACT,
    queuePositionText: String? = null,
    onSelectPrev: (() -> Unit)? = null,
    onSelectNext: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val isExpanded = layoutMode == CommunityLayoutMode.EXPANDED
    val isMedium = layoutMode == CommunityLayoutMode.MEDIUM
    val conflictInfo = remember(comment.id, comment.userComment, comment.commentTag) {
        if (comment.commentTag == CommentTagOption.CONFLICT.label || comment.userComment.trimStart().startsWith("{")) {
            parseCommentConflict(comment.userComment)
        } else {
            null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (showTopBackBar) {
            CollapsingTopBar(
                title = comment.resName.ifBlank { "评论详情" },
                collapseFraction = 0f,
                onBack = onBack,
                actions = {
                    if (isMedium && (onSelectPrev != null || onSelectNext != null)) {
                        if (!queuePositionText.isNullOrBlank()) {
                            Text(
                                text = queuePositionText,
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = colors.onSurfaceVariant,
                                modifier = Modifier.padding(end = 2.dp)
                            )
                        }
                        IconButton(onClick = { onSelectPrev?.invoke() }, enabled = onSelectPrev != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "上一条",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(onClick = { onSelectNext?.invoke() }, enabled = onSelectNext != null) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "下一条",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            )
        } else {
            // Expanded 宽屏效率工具栏：标题与上一条/下一条队列导航
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = comment.resName.ifBlank { "评论详情" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (!queuePositionText.isNullOrBlank()) {
                    Text(
                        text = queuePositionText,
                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                if (onSelectPrev != null || onSelectNext != null) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        IconButton(
                            onClick = { onSelectPrev?.invoke() },
                            enabled = onSelectPrev != null,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "上一条",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { onSelectNext?.invoke() },
                            enabled = onSelectNext != null,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "下一条",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = CommunityLayoutMetrics.DETAIL_MAX_READING_WIDTH_DP.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Expanded 桌面宽屏直接平铺常用快捷操作按钮
                if (isExpanded) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (comment.resName.isNotBlank()) {
                            Surface(
                                onClick = { onFilterByWork(comment.resName) },
                                shape = RoundedCornerShape(8.dp),
                                color = colors.primaryContainer.copy(alpha = 0.7f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.FilterAlt,
                                        contentDescription = null,
                                        tint = colors.onPrimaryContainer,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "只看该组件",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.onPrimaryContainer
                                    )
                                }
                            }
                        }
                        if (comment.uid.isNotBlank()) {
                            DesktopCopyChip(
                                label = "复制 UID",
                                onClick = { onCopyText("玩家 UID", comment.uid) }
                            )
                        }
                        if (comment.iid.isNotBlank()) {
                            DesktopCopyChip(
                                label = "复制模组 ID",
                                onClick = { onCopyText("模组 ID", comment.iid) }
                            )
                        }
                        if (comment.id.isNotBlank()) {
                            DesktopCopyChip(
                                label = "复制评论 ID",
                                onClick = { onCopyText("评论 ID", comment.id) }
                            )
                        }
                    }
                }

                // 1. 作品与状态上下文头卡
                CommentWorkContextCard(
                    comment = comment,
                    onFilterByWork = onFilterByWork,
                    onCopyText = onCopyText
                )

                // 2. 玩家评价主体卡（支持长按/鼠标选中复制正文）
                SelectableTextContainer(enabled = true) {
                    CommentContentCard(
                        comment = comment,
                        conflictInfo = conflictInfo,
                        onCopyText = onCopyText
                    )
                }

                // 日志文件提示（仅当服务端返回附带日志时展示）
                if (comment.haveLogFile) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceContainerHigh)
                            .border(1.dp, colors.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AttachFile,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = comment.feedbackLogFile.takeIf { it.isNotBlank() } ?: "玩家已附带日志文件",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (comment.feedbackLogFile.isNotBlank()) {
                            Surface(
                                onClick = { onCopyText("日志信息", comment.feedbackLogFile) },
                                shape = RoundedCornerShape(6.dp),
                                color = colors.primaryContainer
                            ) {
                                Text(
                                    text = "复制",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                // 3. 开发者回复与关联回复记录区
                CommentRepliesSection(
                    comment = comment,
                    relatedReplies = relatedReplies
                )

                Spacer(Modifier.height(4.dp))
            }
        }

        // 4. 底部回复编辑器（未回复时显示；已回复时隐藏输入并展示状态条）
        if (!comment.isReplied) {
            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.7f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surface)
                    .padding(bottom = navBarBottom),
                contentAlignment = Alignment.Center
            ) {
                CommentReplyComposer(
                    nickname = comment.nickname,
                    replyText = replyText,
                    isReplying = isReplying,
                    onReplyTextChange = onReplyTextChange,
                    onSubmit = onSubmitReply,
                    enableCtrlEnterSubmit = isExpanded,
                    modifier = Modifier.widthIn(max = CommunityLayoutMetrics.DETAIL_MAX_READING_WIDTH_DP.dp)
                )
            }
        } else if (navBarBottom > 0.dp) {
            Spacer(Modifier.height(navBarBottom))
        }
    }
}

@Composable
private fun DesktopCopyChip(
    label: String,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = colors.surfaceContainerHighest
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.ContentCopy,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun CommentWorkContextCard(
    comment: CommentData,
    onFilterByWork: (String) -> Unit,
    onCopyText: (String, String) -> Unit
) {
    val colors = LocalAppColors.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = comment.resName.ifBlank { "未知组件" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (comment.iid.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onCopyText("模组 ID", comment.iid) }
                                .padding(vertical = 2.dp)
                        ) {
                            Text(
                                text = "模组 ID: ${comment.iid}",
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = colors.onSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Filled.ContentCopy,
                                contentDescription = "复制模组 ID",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.width(10.dp))
                CommentReplyBadge(isReplied = comment.isReplied)
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (comment.commentTag.isNotBlank()) {
                        FinanceStatusBadge(
                            text = comment.commentTag,
                            tone = commentTagTone(comment.commentTag)
                        )
                    }
                }

                if (comment.resName.isNotBlank()) {
                    Surface(
                        onClick = { onFilterByWork(comment.resName) },
                        shape = RoundedCornerShape(8.dp),
                        color = colors.primaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.28f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterAlt,
                                contentDescription = null,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "只看该组件",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentContentCard(
    comment: CommentData,
    conflictInfo: ConflictModsVO?,
    onCopyText: (String, String) -> Unit
) {
    val colors = LocalAppColors.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 玩家身份与发布时间（窄屏自动双行排布，避免昵称/UID 与星级挤压）
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackHeader = maxWidth.value < CommunityLayoutMetrics.DETAIL_HEADER_STACK_BREAKPOINT_DP
                if (stackHeader) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CommentAuthorAvatar(
                                nickname = comment.nickname,
                                seed = comment.uid.ifBlank { comment.id },
                                sizeDp = 42
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = comment.nickname.ifBlank { "匿名玩家" },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable { onCopyText("玩家 UID", comment.uid) }
                                ) {
                                    Text(
                                        text = "UID: ${comment.uid.ifBlank { "-" }}",
                                        style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                        color = colors.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (comment.uid.isNotBlank()) {
                                        Icon(
                                            imageVector = Icons.Filled.ContentCopy,
                                            contentDescription = "复制 UID",
                                            tint = colors.onSurfaceVariant,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = comment.publishTime.toDateTimeString(),
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                            FiveStarRow(starValue = comment.starValue)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CommentAuthorAvatar(
                            nickname = comment.nickname,
                            seed = comment.uid.ifBlank { comment.id },
                            sizeDp = 42
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = comment.nickname.ifBlank { "匿名玩家" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { onCopyText("玩家 UID", comment.uid) }
                            ) {
                                Text(
                                    text = "UID: ${comment.uid.ifBlank { "-" }}",
                                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (comment.uid.isNotBlank()) {
                                    Icon(
                                        imageVector = Icons.Filled.ContentCopy,
                                        contentDescription = "复制 UID",
                                        tint = colors.onSurfaceVariant,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = comment.publishTime.toDateTimeString(),
                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                            Spacer(Modifier.height(4.dp))
                            FiveStarRow(starValue = comment.starValue)
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.5f))

            // 评论正文或冲突解析卡
            if (conflictInfo != null) {
                ConflictDetailBlock(conflict = conflictInfo)
            } else {
                Text(
                    text = comment.userComment.trim().ifEmpty { "（该玩家未填写文字评价）" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (comment.userComment.isBlank()) colors.onSurfaceVariant else colors.onSurface,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4f
                )
            }

            // 互动指标行（点赞数、被回复数、评论 ID）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(colors.surfaceContainerHighest.copy(alpha = 0.7f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ThumbUp,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "点赞 ${comment.goodCount}",
                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "回复 ${comment.commentedCount}",
                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Text(
                    text = "#${comment.id}",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    color = colors.onSurfaceVariant.copy(alpha = 0.75f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onCopyText("评论 ID", comment.id) }
                )
            }
        }
    }
}

@Composable
private fun FiveStarRow(starValue: Int) {
    val colors = LocalAppColors.current
    if (starValue <= 0) {
        Text(
            text = "未评分",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant
        )
        return
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= starValue) Icons.Filled.Star else Icons.Filled.StarOutline,
                contentDescription = null,
                tint = if (i <= starValue) colors.gold else colors.outlineVariant,
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.width(3.dp))
        Text(
            text = "$starValue.0",
            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConflictDetailBlock(conflict: ConflictModsVO) {
    val colors = LocalAppColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(colors.scheme.errorContainer.copy(alpha = 0.36f))
            .border(1.dp, colors.scheme.error.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Warning,
                contentDescription = null,
                tint = colors.scheme.onErrorContainer,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "组件冲突报告",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.scheme.onErrorContainer
            )
        }

        if (conflict.conflictType.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                conflict.conflictType.forEach { code ->
                    FinanceStatusBadge(
                        text = conflictTypeLabel(code),
                        tone = FinanceBadgeTone.ERROR
                    )
                }
            }
        }

        if (conflict.itemList.isNotEmpty()) {
            Text(
                text = "相关模组：${conflict.itemList.joinToString("、") { it.name }}",
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurface
            )
        }

        conflict.detail?.takeIf { it.isNotBlank() }?.let { desc ->
            Text(
                text = desc,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface,
                lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.35f
            )
        }
    }
}

@Composable
private fun CommentRepliesSection(
    comment: CommentData,
    relatedReplies: List<CommentData>
) {
    val colors = LocalAppColors.current
    val developerReplies = comment.developerReply.orEmpty()
    if (developerReplies.isEmpty() && relatedReplies.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (developerReplies.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.secondaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.28f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = colors.onSecondaryContainer,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "开发者回复",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSecondaryContainer
                        )
                    }

                    SelectableTextContainer(enabled = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            developerReplies.forEachIndexed { index, reply ->
                                if (index > 0) {
                                    HorizontalDivider(color = colors.onSecondaryContainer.copy(alpha = 0.14f))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = reply.comment,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSecondaryContainer,
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.35f
                                    )
                                    if (reply.publishTime > 0L) {
                                        Text(
                                            text = "回复于 ${reply.publishTime.toDateTimeString()}",
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = colors.onSecondaryContainer.copy(alpha = 0.75f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 已按 master_id / reply_id 归组到当前主评论下的关联回复
        if (relatedReplies.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Reply,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "相关回复 (${relatedReplies.size})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.onSurface
                        )
                    }

                    SelectableTextContainer(enabled = true) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            relatedReplies.forEachIndexed { index, sub ->
                                if (index > 0) {
                                    HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = sub.nickname.ifBlank { "匿名玩家" },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = sub.publishTime.toDateTimeString(),
                                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                            color = colors.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                    Text(
                                        text = sub.userComment.trim().ifEmpty { "（无文字内容）" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface.copy(alpha = 0.9f),
                                        lineHeight = MaterialTheme.typography.bodyMedium.lineHeight * 1.35f
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 底部评论回复编辑器：100 字上限计数 + 自动 Emoji 过滤。
 */
@Composable
private fun CommentReplyComposer(
    nickname: String,
    replyText: String,
    isReplying: Boolean,
    onReplyTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    enableCtrlEnterSubmit: Boolean = false,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val charCount = replyText.length
    val isOverLimit = charCount > COMMENT_REPLY_MAX_LENGTH
    val canSubmit = !isReplying && replyText.isNotBlank() && !isOverLimit

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 文本输入 + 主操作发送按钮
        OutlinedTextField(
            value = replyText,
            onValueChange = onReplyTextChange,
            enabled = !isReplying,
            isError = isOverLimit,
            placeholder = {
                Text(
                    text = "回复 ${nickname.ifBlank { "玩家" }}...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant.copy(alpha = 0.72f)
                )
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outlineVariant,
                errorBorderColor = colors.error,
                focusedContainerColor = colors.surfaceContainerHigh,
                unfocusedContainerColor = colors.surfaceContainerHigh,
                focusedTextColor = colors.textColor,
                unfocusedTextColor = colors.textColor,
                cursorColor = colors.primary
            ),
            minLines = 2,
            maxLines = 4,
            textStyle = MaterialTheme.typography.bodyMedium,
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (enableCtrlEnterSubmit) {
                        Modifier.onPreviewKeyEvent { event ->
                            val isSubmitKey = event.type == KeyEventType.KeyDown &&
                                (event.key == Key.Enter || event.key == Key.NumPadEnter) &&
                                (event.isCtrlPressed || event.isMetaPressed)
                            if (isSubmitKey && canSubmit) {
                                onSubmit()
                                true
                            } else {
                                false
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildString {
                    if (isOverLimit) {
                        append("已超出 ${charCount - COMMENT_REPLY_MAX_LENGTH} 字（$charCount/$COMMENT_REPLY_MAX_LENGTH）")
                    } else {
                        append("$charCount / $COMMENT_REPLY_MAX_LENGTH 字")
                    }
                    if (enableCtrlEnterSubmit) {
                        append(" · Ctrl+Enter 发送")
                    }
                },
                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                color = if (isOverLimit) colors.error else colors.onSurfaceVariant,
                fontWeight = if (isOverLimit) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))

            Button(
                onClick = onSubmit,
                enabled = canSubmit,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 9.dp)
            ) {
                if (isReplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("发送中...")
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("发送回复", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Expanded 宽屏未选中评论时的工作台引导面板：展示当前队列概览。
 */
@Composable
internal fun CommentEmptyDetailWorkspace(
    state: CommentState,
    onClearFilters: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val summary = state.summary

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.widthIn(max = 460.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
            border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Forum,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = "选择评论查看详情",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSurface,
                    textAlign = TextAlign.Center
                )

                if (summary.loadedCount > 0 && (state.isFiltered || summary.averageStars != null)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (state.isFiltered) {
                            FinanceMetricTile(
                                label = "匹配总数",
                                value = state.displayedMatchedCount.formatGrouped(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        summary.averageStars?.let { avg ->
                            FinanceMetricTile(
                                label = "均分",
                                value = avg.formatDecimal(1),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (state.hasActiveFilters && onClearFilters != null) {
                    OutlinedButton(
                        onClick = onClearFilters,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("重置筛选", color = colors.onSurface)
                    }
                }
            }
        }
    }
}
