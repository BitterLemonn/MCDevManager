package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import com.lemon.mcdevmanagermp.utils.ProfitData
import com.lemon.mcdevmanagermp.utils.extension.formatDecimal
import com.lemon.mcdevmanagermp.utils.getTaxMoney

/**
 * 首页收益速算卡片。
 * @param showTaxEstimate 是否展示按个人劳务报酬预估的"含扣税"金额；企业开发者自行开票缴税，传 false 隐藏
 */
@Composable
fun ProfitCard(
    title: String,
    profitData: ProfitData,
    isLoading: Boolean = true,
    showTaxEstimate: Boolean = true,
    expanded: Boolean = false,
    onToggleExpand: () -> Unit = {},
    onNavigateToDetail: (() -> Unit)? = null
) {
    val colors = LocalAppColors.current
    val isIncomeHidden = LocalIncomePrivacy.current.isHidden

    Crossfade(
        targetState = isLoading,
        animationSpec = tween(AppMotion.DurationShort, easing = AppMotion.StandardEasing),
        label = "profitCardLoad",
    ) { loading ->
        if (!loading) {
            Card(
                onClick = onToggleExpand,
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Payments,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.onSurface
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (onNavigateToDetail != null) {
                            IconButton(onClick = onNavigateToDetail) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "查看详情",
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = profitData.totalProfit.formatDecimal(2).maskIncome(isIncomeHidden),
                                style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                            if (showTaxEstimate) {
                                val afterTaxText = (profitData.totalProfit - getTaxMoney(profitData.totalProfit))
                                    .formatDecimal(2)
                                    .maskIncome(isIncomeHidden)
                                Text(
                                    text = "含扣税 $afterTaxText",
                                    style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = expanded,
                        enter = AppMotion.expandVerticallyTransition(),
                        exit = AppMotion.shrinkVerticallyTransition()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .padding(bottom = 12.dp)
                                .heightIn(max = 280.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DetailSection(
                                color = colors.surfaceContainerHighest,
                                rows = listOf(
                                    "月总流水(元)" to (profitData.sumProfit / 100.0).formatDecimal(2).maskIncome(isIncomeHidden),
                                    "开发者分成(元)" to (profitData.developerProfit / 100.0).formatDecimal(2).maskIncome(isIncomeHidden)
                                )
                            )

                            if (profitData.subsidyProfit.isNotEmpty()) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(colors.surfaceContainerHighest, MaterialTheme.shapes.small)
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "模组激励",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    profitData.subsidyProfit.entries.forEach { (name, value) ->
                                        DetailRow(
                                            label = name,
                                            value = "${value.toInt()}".maskIncome(isIncomeHidden),
                                            labelColor = colors.onSurfaceVariant,
                                            valueColor = colors.onSurface
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DetailSection(
                                    modifier = Modifier.weight(1f),
                                    color = colors.surfaceContainerHighest,
                                    rows = listOf(
                                        "流水激励" to "${profitData.profitSubsidy.toInt()}".maskIncome(isIncomeHidden)
                                    )
                                )
                                DetailSection(
                                    modifier = Modifier.weight(1f),
                                    color = colors.surfaceContainerHighest,
                                    rows = listOf(
                                        "分成返还" to "${(profitData.subsidyPercent * 100).toInt()}%"
                                    )
                                )
                            }
                        }
                    }
                }
            }
        } else {
            ShimmerProfitCard()
        }
    }
}

@Composable
private fun ShimmerProfitCard() {
    val colors = LocalAppColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "shimmer")
    val shimmerOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerOffset"
    )
    val shimmerColors = listOf(
        colors.shimmer,
        colors.shimmer.copy(alpha = 0.3f),
        colors.shimmer
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(Brush.linearGradient(shimmerColors, start = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f), end = androidx.compose.ui.geometry.Offset(shimmerOffset + 300f, 0f)))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(16.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(Brush.linearGradient(shimmerColors, start = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f), end = androidx.compose.ui.geometry.Offset(shimmerOffset + 300f, 0f)))
            )
            Spacer(modifier = Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Box(
                    modifier = Modifier
                        .width(72.dp)
                        .height(24.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(Brush.linearGradient(shimmerColors, start = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f), end = androidx.compose.ui.geometry.Offset(shimmerOffset + 300f, 0f)))
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(96.dp)
                        .height(12.dp)
                        .clip(MaterialTheme.shapes.extraSmall)
                        .background(Brush.linearGradient(shimmerColors, start = androidx.compose.ui.geometry.Offset(shimmerOffset, 0f), end = androidx.compose.ui.geometry.Offset(shimmerOffset + 300f, 0f)))
                )
            }
        }
    }
}

@Composable
private fun DetailSection(
    modifier: Modifier = Modifier,
    color: androidx.compose.ui.graphics.Color,
    rows: List<Pair<String, String>>
) {
    val colors = LocalAppColors.current
    Column(
        modifier = modifier
            .background(color, MaterialTheme.shapes.small)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        rows.forEach { (label, value) ->
            DetailRow(
                label = label,
                value = value,
                labelColor = colors.onSurfaceVariant,
                valueColor = colors.onSurface
            )
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    labelColor: androidx.compose.ui.graphics.Color,
    valueColor: androidx.compose.ui.graphics.Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = labelColor
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.tabularNumbers(),
            fontWeight = FontWeight.Medium,
            color = valueColor
        )
    }
}
