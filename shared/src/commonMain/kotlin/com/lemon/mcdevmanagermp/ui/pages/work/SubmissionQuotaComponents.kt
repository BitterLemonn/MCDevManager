package com.lemon.mcdevmanagermp.ui.pages.work

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemon.mcdevmanagermp.data.vo.netease.work.SubmissionQuotaItemVO
import com.lemon.mcdevmanagermp.ui.components.FinanceBadgeTone
import com.lemon.mcdevmanagermp.ui.components.resolveColors
import com.lemon.mcdevmanagermp.ui.components.tabularNumbers
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.runtime.getValue
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * 新作品首次提审时的额度提示摘要（纯逻辑模型，便于 UI 与测试共用）。
 */
internal data class FirstReviewQuotaSummary(
    val pePool: String,
    val peQuota: SubmissionQuotaItemVO?,
    val pcQuota: SubmissionQuotaItemVO?,
    val syncPc: Boolean,
    val isAnyExhausted: Boolean,
    val quotaLines: List<String>,
    val ruleNote: String
)

/** 根据 PE 资源类别（pri_type）查找对应的额度池项。 */
internal fun List<SubmissionQuotaItemVO>.findQuotaForPePriType(priType: Int): SubmissionQuotaItemVO? {
    val targetPool = SubmissionQuotaItemVO.poolForPePriType(priType)
    return firstOrNull { it.pool == targetPool }
}

/**
 * 构造新作品首次提审提示摘要。
 * 结合当前类别对应的 PE/PC 月度额度及是否双端同步，生成面向用户的清晰说明。
 */
internal fun buildFirstReviewQuotaSummary(
    priType: Int,
    syncPc: Boolean,
    peQuotas: List<SubmissionQuotaItemVO>,
    pcQuotas: List<SubmissionQuotaItemVO> = emptyList()
): FirstReviewQuotaSummary {
    val targetPool = SubmissionQuotaItemVO.poolForPePriType(priType)
    val peQuota = peQuotas.firstOrNull { it.pool == targetPool }
    // PC 端同步提交通常走非皮肤类模组池；若列表仅含对应池则按目标池匹配，否则回退 non_skin
    val pcQuota = if (syncPc) {
        pcQuotas.firstOrNull { it.pool == targetPool }
            ?: pcQuotas.firstOrNull { it.pool == SubmissionQuotaItemVO.POOL_NON_SKIN }
    } else {
        null
    }

    val lines = buildList {
        if (peQuota != null) {
            val detail = if (peQuota.isUnlimited) {
                "不限制"
            } else {
                "已用 ${peQuota.used} / 上限 ${peQuota.limit}（剩余 ${peQuota.remaining ?: 0}）"
            }
            val prefix = if (syncPc) "手游${peQuota.poolLabel}" else peQuota.poolLabel
            add("$prefix：$detail")
        }
        if (syncPc) {
            if (pcQuota != null) {
                val detail = if (pcQuota.isUnlimited) {
                    "不限制"
                } else {
                    "已用 ${pcQuota.used} / 上限 ${pcQuota.limit}（剩余 ${pcQuota.remaining ?: 0}）"
                }
                add("端游${pcQuota.poolLabel}：$detail")
            } else {
                add("已开启双端同步，将分别占用手游与端游对应类别的月度额度")
            }
        }
    }

    val isExhausted = (peQuota?.isExhausted == true) || (pcQuota?.isExhausted == true)
    val ruleNote = if (isExhausted) {
        "当前分类本月首次提审额度已用完，继续提交可能被平台拒绝；草稿会保留，额度于每月 1 日自动刷新。"
    } else {
        "新作品首次进入正式审核后扣减 1 次当月额度（未通过前置机审不扣减），驳回、撤回或删除不退还；每月 1 日刷新且不结转。"
    }

    return FirstReviewQuotaSummary(
        pePool = targetPool,
        peQuota = peQuota,
        pcQuota = pcQuota,
        syncPc = syncPc,
        isAnyExhausted = isExhausted,
        quotaLines = lines,
        ruleNote = ruleNote
    )
}

/** 根据额度占用比例选择语义色阶：不限制=中性，已满=错误，>=80%=强调预警，常规=主色。 */
internal fun SubmissionQuotaItemVO.badgeTone(): FinanceBadgeTone = when {
    isUnlimited -> FinanceBadgeTone.NEUTRAL
    isExhausted -> FinanceBadgeTone.ERROR
    limit > 0 && used * 5 >= limit * 4 -> FinanceBadgeTone.TERTIARY
    else -> FinanceBadgeTone.PRIMARY
}

/**
 * 窄屏紧凑额度条（Compact 头部内嵌）：单行横向胶囊展示，避免挤占列表首屏空间。
 */
@Composable
internal fun CompactSubmissionQuotaBar(
    quotas: List<SubmissionQuotaItemVO>,
    modifier: Modifier = Modifier
) {
    if (quotas.isEmpty()) return
    val colors = LocalAppColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "月首审额度",
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
        quotas.forEach { quota ->
            val toneColors = quota.badgeTone().resolveColors()
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(toneColors.container.copy(alpha = 0.72f))
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(toneColors.accent)
                )
                Text(
                    text = "${quota.shortPoolLabel} ${quota.compactQuotaText}",
                    style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = toneColors.content,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * 中等屏概览卡内嵌额度条（Medium 布局使用）：展示各分类池的已用与上限。
 */
@Composable
internal fun SubmissionQuotaStrip(
    quotas: List<SubmissionQuotaItemVO>,
    modifier: Modifier = Modifier
) {
    if (quotas.isEmpty()) return
    val colors = LocalAppColors.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "本月新作品首次提审额度",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "每月 1 日刷新",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.75f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quotas.forEach { quota ->
                val toneColors = quota.badgeTone().resolveColors()
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceContainerHighest)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(toneColors.accent)
                            )
                            Text(
                                text = quota.poolLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = quota.quotaText,
                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                            fontWeight = FontWeight.SemiBold,
                            color = if (quota.isExhausted) toneColors.accent else colors.onSurface,
                            maxLines = 1
                        )
                    }
                    if (!quota.isUnlimited) {
                        QuotaProgressTrack(
                            used = quota.used,
                            limit = quota.limit,
                            tone = quota.badgeTone()
                        )
                    }
                }
            }
        }
    }
}

/**
 * 桌面端左侧边栏额度卡片（Expanded 布局使用）：风格与状态概览卡保持一致。
 */
@Composable
internal fun SubmissionQuotaSidebarCard(
    quotas: List<SubmissionQuotaItemVO>,
    modifier: Modifier = Modifier
) {
    if (quotas.isEmpty()) return
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surfaceContainerHigh)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "本月首次提审额度",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = colors.onSurfaceVariant
            )
            Text(
                text = "每月 1 日刷新",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.72f)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            quotas.forEach { quota ->
                val tone = quota.badgeTone()
                val toneColors = tone.resolveColors()
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceContainerHighest)
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(toneColors.accent)
                            )
                            Text(
                                text = quota.poolLabel,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Medium,
                                color = colors.onSurface
                            )
                        }
                        Text(
                            text = quota.quotaText,
                            style = MaterialTheme.typography.labelMedium.tabularNumbers(),
                            fontWeight = FontWeight.SemiBold,
                            color = if (quota.isExhausted) toneColors.accent else colors.onSurface
                        )
                    }

                    if (!quota.isUnlimited) {
                        QuotaProgressTrack(
                            used = quota.used,
                            limit = quota.limit,
                            tone = tone
                        )
                        val remainingText = if (quota.isExhausted) {
                            "当月额度已用完"
                        } else {
                            "剩余 ${quota.remaining ?: 0} 次"
                        }
                        Text(
                            text = remainingText,
                            style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                            color = if (quota.isExhausted) toneColors.accent else colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuotaProgressTrack(
    used: Int,
    limit: Int,
    tone: FinanceBadgeTone,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current
    val toneColors = tone.resolveColors()
    val targetFraction = if (limit > 0) (used.toFloat() / limit.toFloat()).coerceIn(0f, 1f) else 0f
    val fraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = AppMotion.progressSpec(),
        label = "quotaProgress",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(5.dp)
            .clip(RoundedCornerShape(50))
            .background(colors.outlineVariant.copy(alpha = 0.45f))
    ) {
        if (fraction > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(50))
                    .background(toneColors.accent)
            )
        }
    }
}

/**
 * 新作品首次提审弹窗内嵌提示卡：展示对应分类额度余量及扣减规则。
 */
@Composable
internal fun FirstReviewQuotaNoticeCard(
    priType: Int,
    syncPc: Boolean,
    peQuotas: List<SubmissionQuotaItemVO>,
    pcQuotas: List<SubmissionQuotaItemVO> = emptyList(),
    modifier: Modifier = Modifier
) {
    val summary = buildFirstReviewQuotaSummary(
        priType = priType,
        syncPc = syncPc,
        peQuotas = peQuotas,
        pcQuotas = pcQuotas
    )
    val colors = LocalAppColors.current
    val tone = if (summary.isAnyExhausted) FinanceBadgeTone.ERROR else FinanceBadgeTone.TERTIARY
    val toneColors = tone.resolveColors()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(toneColors.container.copy(alpha = 0.65f))
            .border(
                width = 1.dp,
                color = toneColors.accent.copy(alpha = 0.35f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (summary.isAnyExhausted) Icons.Filled.Warning else Icons.Filled.Info,
                contentDescription = null,
                tint = toneColors.accent,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = if (summary.isAnyExhausted) {
                    "本月新作品首次提审额度已用完"
                } else {
                    "新作品首次提审额度提示"
                },
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = toneColors.content
            )
        }

        summary.quotaLines.forEach { line ->
            Text(
                text = line,
                style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                fontWeight = FontWeight.Medium,
                color = toneColors.content
            )
        }

        Text(
            text = summary.ruleNote,
            style = MaterialTheme.typography.labelSmall,
            color = colors.onSurfaceVariant,
            lineHeight = 16.sp
        )
    }
}

/**
 * 服务端返回月度提审额度超限错误时的提示弹窗（对齐官方平台弹窗提示）。
 */
@Composable
internal fun SubmissionQuotaExceededDialog(
    message: String,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("提审额度提示") },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("确定") }
        }
    )
}
