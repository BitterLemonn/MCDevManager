package com.lemon.mcdevmanagermp.ui.pages.work

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lemon.mcdevmanagermp.data.common.NetworkState
import com.lemon.mcdevmanagermp.data.repository.OtherRepositoryImpl
import com.lemon.mcdevmanagermp.platform.BackHandler
import com.lemon.mcdevmanagermp.platform.FeaturePreferences
import com.lemon.mcdevmanagermp.ui.iconpack.IconPack
import com.lemon.mcdevmanagermp.ui.iconpack.Mod
import com.lemon.mcdevmanagermp.ui.iconpack.Profit
import com.lemon.mcdevmanagermp.ui.iconpack.Sale
import com.lemon.mcdevmanagermp.ui.iconpack.Star
import com.lemon.mcdevmanagermp.ui.pages.work.activity.ActivityPage
import com.lemon.mcdevmanagermp.ui.pages.work.activity.discount.DiscountActivityPage
import com.lemon.mcdevmanagermp.ui.pages.work.promotion.PromotionPage
import com.lemon.mcdevmanagermp.ui.pages.work.workdetail.WorkDetailPage
import com.lemon.mcdevmanagermp.ui.pages.work.workmanage.WorkManagePage
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.ripple
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

private enum class WorkSubPage { List, Activity, Discount, Promotion, WorkManage, WorkDetail }

/** 作品活动 / 折扣特卖 的"进行中"角标状态（入口 badge 用）。 */
private data class WorkBadges(
    val hasOngoingActivity: Boolean = false,
    val hasOngoingDiscount: Boolean = false
)

/**
 * 拉取红点接口，按未读数控制入口"进行中"角标。
 * unreadPeReviewActivityCount→作品活动，unreadDiscountActivityCount→折扣特卖。
 */
private suspend fun loadWorkBadges(): WorkBadges {
    val spots = when (val r = OtherRepositoryImpl.INSTANCE.getRedSpots()) {
        is NetworkState.Success -> r.data
        is NetworkState.Error -> null
    } ?: return WorkBadges()
    return WorkBadges(
        hasOngoingActivity = spots.unreadPeReviewActivityCount > 0,
        hasOngoingDiscount = spots.unreadDiscountActivityCount > 0
    )
}

@Composable
fun WorkContent() {
    var currentSubPage by remember { mutableStateOf(WorkSubPage.List) }
    var detailItemId by remember { mutableStateOf("") }
    // 详情页是否只读：由「查看详情」入口置 true，「更新」/「新增」置 false
    var detailReadOnly by remember { mutableStateOf(false) }

    BackHandler(enabled = currentSubPage != WorkSubPage.List) {
        currentSubPage = WorkSubPage.List
    }

    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    AnimatedContent(
        targetState = currentSubPage,
        transitionSpec = {
            val targetDepth = when (targetState) {
                WorkSubPage.List -> 0
                WorkSubPage.WorkDetail -> 2
                else -> 1
            }
            val initialDepth = when (initialState) {
                WorkSubPage.List -> 0
                WorkSubPage.WorkDetail -> 2
                else -> 1
            }
            AppMotion.sharedAxisX(forward = targetDepth >= initialDepth)
        },
        label = "work_subpage"
    ) { targetPage ->
        when (targetPage) {
            WorkSubPage.List -> WorkListPage(
                statusBarTop = statusBarTop,
                onNavigateToActivity = { currentSubPage = WorkSubPage.Activity },
                onNavigateToDiscount = { currentSubPage = WorkSubPage.Discount },
                onNavigateToPromotion = { currentSubPage = WorkSubPage.Promotion },
                onNavigateToWorkManage = { currentSubPage = WorkSubPage.WorkManage }
            )

            WorkSubPage.Activity -> ActivityPage(
                onBack = { currentSubPage = WorkSubPage.List }
            )

            WorkSubPage.Discount -> DiscountActivityPage(
                onBack = { currentSubPage = WorkSubPage.List }
            )

            WorkSubPage.Promotion -> PromotionPage(
                onBack = { currentSubPage = WorkSubPage.List }
            )

            WorkSubPage.WorkManage -> WorkManagePage(
                onBack = { currentSubPage = WorkSubPage.List },
                onNavigateToDetail = { id ->
                    detailItemId = id
                    detailReadOnly = false
                    currentSubPage = WorkSubPage.WorkDetail
                },
                onNavigateToViewDetail = { id ->
                    detailItemId = id
                    detailReadOnly = true
                    currentSubPage = WorkSubPage.WorkDetail
                }
            )

            WorkSubPage.WorkDetail -> WorkDetailPage(
                itemId = detailItemId,
                onBack = { currentSubPage = WorkSubPage.WorkManage },
                readOnly = detailReadOnly
            )
        }
    }
}

@Composable
private fun WorkListPage(
    statusBarTop: androidx.compose.ui.unit.Dp,
    onNavigateToActivity: () -> Unit,
    onNavigateToDiscount: () -> Unit,
    onNavigateToPromotion: () -> Unit,
    onNavigateToWorkManage: () -> Unit
) {
    val colors = LocalAppColors.current
    val promotionUnlocked = remember { FeaturePreferences().isPromotionUnlocked() }
    val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 入口"进行中"角标：进入列表时拉取一次红点接口
    val badges by produceState<WorkBadges?>(initialValue = null) {
        value = loadWorkBadges()
    }
    val b = badges ?: WorkBadges()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(top = statusBarTop)
            .padding(bottom = navBarBottom)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "作品管理",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textColor
        )

        Spacer(Modifier.height(4.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = colors.surfaceContainerHigh),
            shape = RoundedCornerShape(16.dp),

        ) {
            WorkItem(
                icon = Icons.Filled.Inventory2,
                title = "资源管理",
                subtitle = "管理作品上架、审核与本地归档",
                onClick = onNavigateToWorkManage
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = colors.outlineVariant,
                thickness = 0.5.dp
            )

            WorkItem(
                icon = Icons.Filled.Event,
                title = "作品活动",
                subtitle = "查看和参与平台作品活动",
                onClick = onNavigateToActivity,
                showBadge = b.hasOngoingActivity
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = colors.outlineVariant,
                thickness = 0.5.dp
            )

            WorkItem(
                icon = Icons.Filled.LocalOffer,
                title = "折扣特卖",
                subtitle = "参与平台折扣特卖，提升作品销量",
                onClick = onNavigateToDiscount,
                showBadge = b.hasOngoingDiscount
            )

            if (promotionUnlocked) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = colors.outlineVariant,
                    thickness = 0.5.dp
                )

                WorkItem(
                    icon = Icons.Filled.ViewCarousel,
                    title = "PE 轮播图申请",
                    subtitle = "申请首页 banner 推广位",
                    onClick = onNavigateToPromotion
                )
            }
        }
    }
}

@Composable
private fun WorkItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    showBadge: Boolean = false
) {
    val colors = LocalAppColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isHovered by interactionSource.collectIsHoveredAsState()
    val bgColor = if (isHovered) colors.primary.copy(alpha = 0.06f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .hoverable(interactionSource)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(),
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(36.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = colors.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colors.error)
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(24.dp)
        )
    }
}
