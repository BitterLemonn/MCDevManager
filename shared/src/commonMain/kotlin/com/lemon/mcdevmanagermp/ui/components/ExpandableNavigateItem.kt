package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.panpf.sketch.AsyncImage
import com.github.panpf.sketch.rememberAsyncImageState
import com.github.panpf.sketch.request.ComposableImageOptions
import com.github.panpf.sketch.request.error
import com.github.panpf.sketch.request.fallback
import com.github.panpf.sketch.request.placeholder
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import mcdevmanagermpr.shared.generated.resources.Res
import mcdevmanagermpr.shared.generated.resources.img_avatar
import org.jetbrains.compose.resources.painterResource

@Composable
fun ExpandableNavigateItem(
    title: String,
    titleColor: Color = LocalAppColors.current.onSurface,
    titleWeight: FontWeight = FontWeight.Normal,
    icon: ImageVector? = null,
    avatarUrl: String? = null,
    iconModifier: Modifier = Modifier,
    isTinted: Boolean = true,
    expanded: Boolean = false,
    showLabel: Boolean = false,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalAppColors.current
    val indicatorColor by animateColorAsState(
        targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
        animationSpec = AppMotion.standardColorSpec(),
        label = "navIndicatorColor",
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant,
        animationSpec = AppMotion.standardColorSpec(),
        label = "navIconTint",
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.onSurface else colors.onSurfaceVariant,
        animationSpec = AppMotion.standardColorSpec(),
        label = "navLabelColor",
    )

    if (showLabel && !expanded) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 4.dp)
                .clip(MaterialTheme.shapes.medium)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick
                )
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .height(32.dp)
                    .clip(CircleShape)
                    .background(indicatorColor),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isTinted) iconTint else Color.Unspecified,
                        modifier = iconModifier.then(Modifier.size(24.dp))
                    )
                } else if (avatarUrl != null) {
                    AsyncImage(
                        uri = avatarUrl,
                        state = rememberAsyncImageState(
                            ComposableImageOptions {
                                placeholder(Res.drawable.img_avatar)
                                fallback(Res.drawable.img_avatar)
                                crossfade()
                                error(Res.drawable.img_avatar)
                                sizeMultiplier(2.0f)
                            }
                        ),
                        contentDescription = title,
                        modifier = iconModifier
                            .then(Modifier.size(24.dp))
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = labelColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                textAlign = TextAlign.Center
            )
        }
    } else {
        val drawerContainerColor by animateColorAsState(
            targetValue = if (selected) colors.secondaryContainer else Color.Transparent,
            animationSpec = AppMotion.standardColorSpec(),
            label = "drawerContainerColor",
        )
        Row(
            modifier = Modifier
                .padding(vertical = 2.dp, horizontal = 12.dp)
                .fillMaxWidth()
                .height(48.dp)
                .clip(CircleShape)
                .background(drawerContainerColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClick = onClick
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (isTinted) iconTint else Color.Unspecified,
                        modifier = iconModifier.then(Modifier.size(24.dp))
                    )
                } else if (avatarUrl != null) {
                    AsyncImage(
                        uri = avatarUrl,
                        state = rememberAsyncImageState(ComposableImageOptions {
                            placeholder(Res.drawable.img_avatar)
                            fallback(Res.drawable.img_avatar)
                            crossfade()
                            error(Res.drawable.img_avatar)
                            sizeMultiplier(2.0f)
                        }),
                        contentDescription = title,
                        modifier = iconModifier
                            .then(Modifier.size(32.dp))
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Image(
                        painter = painterResource(Res.drawable.img_avatar),
                        contentDescription = "用户头像",
                        contentScale = ContentScale.Crop,
                        modifier = iconModifier
                            .then(Modifier.size(32.dp))
                            .clip(CircleShape),
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally(),
                modifier = Modifier.padding(end = 16.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.onSecondaryContainer else titleColor,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    fontWeight = if (selected) FontWeight.SemiBold else titleWeight
                )
            }
        }
    }
}
