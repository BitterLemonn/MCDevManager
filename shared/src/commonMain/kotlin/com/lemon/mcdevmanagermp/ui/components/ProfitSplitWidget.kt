package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.data.vo.netease.user.OverviewVO
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import mcdevmanagermpr.shared.generated.resources.Res
import mcdevmanagermpr.shared.generated.resources.ic_diamond
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun ProfitSplitWidget(
    overview: OverviewVO?,
    isLoading: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val data = overview
    val isIncomeHidden = LocalIncomePrivacy.current.isHidden

    Column(
        modifier = modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            ProfitSingleWidget(
                icon = Res.drawable.ic_diamond,
                mainText = "本月收益",
                mainValue = data?.thisMonthDiamond.maskIncomeInt(isIncomeHidden),
                subText = "上月收益",
                subValue = data?.lastMonthDiamond.maskIncomeInt(isIncomeHidden),
                isLoading = isLoading,
                onClick = onClick,
                modifier = Modifier.weight(1f)
            )
            ProfitSingleWidget(
                iconVector = Icons.Filled.Download,
                mainText = "本月下载",
                mainValue = data?.thisMonthDownload?.toString() ?: "--",
                subText = "上月下载",
                subValue = data?.lastMonthDownload?.toString() ?: "--",
                isLoading = isLoading,
                onClick = onClick,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            ProfitSingleWidget(
                icon = Res.drawable.ic_diamond,
                mainText = "昨日收益",
                mainValue = data?.yesterdayDiamond.maskIncomeInt(isIncomeHidden),
                subText = "14日均收益",
                subValue = data?.days14AverageDiamond.maskIncomeInt(isIncomeHidden),
                isLoading = isLoading,
                onClick = onClick,
                modifier = Modifier.weight(1f)
            )
            ProfitSingleWidget(
                iconVector = Icons.Filled.Download,
                mainText = "昨日下载",
                mainValue = data?.yesterdayDownload?.toString() ?: "--",
                subText = "14日均下载",
                subValue = data?.days14AverageDownload?.toString() ?: "--",
                isLoading = isLoading,
                onClick = onClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProfitSingleWidget(
    icon: DrawableResource? = null,
    iconVector: ImageVector? = null,
    mainText: String,
    mainValue: String,
    subText: String,
    subValue: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Card(
        onClick = onClick,
        enabled = !isLoading,
        modifier = modifier
            .height(130.dp)
            .padding(4.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
    ) {
        if (!isLoading) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Text(
                    text = mainText,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (iconVector != null) {
                        Icon(
                            imageVector = iconVector,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    } else if (icon != null) {
                        Image(
                            painter = painterResource(icon),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = mainValue,
                        style = MaterialTheme.typography.headlineSmall.tabularNumbers(),
                        color = colors.onSurface,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.weight(1f))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = subText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = subValue,
                        style = MaterialTheme.typography.bodySmall.tabularNumbers(),
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                FinanceShimmerBlock(modifier = Modifier.width(64.dp).height(14.dp))
                FinanceShimmerBlock(modifier = Modifier.width(96.dp).height(26.dp))
                FinanceShimmerBlock(modifier = Modifier.width(84.dp).height(12.dp))
            }
        }
    }
}
