package com.lemon.mcdevmanagermp.ui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Material Design 3 动效令牌与标准转场预设。
 * 遵循 m3.material.io/styles/motion 曲线、时长与无过冲空间过渡规范。
 */
object AppMotion {
    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)
    val StandardEasing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val StandardDecelerate = CubicBezierEasing(0.0f, 0.0f, 0.0f, 1.0f)
    val StandardAccelerate = CubicBezierEasing(0.3f, 0.0f, 1.0f, 1.0f)

    const val DurationShort = 150
    const val DurationMedium = 250
    const val DurationLong = 350
    const val DurationFadeOut = 90
    const val DurationFadeIn = 210

    fun <T> standardColorSpec() = tween<T>(durationMillis = DurationShort, easing = StandardEasing)

    fun <T> standardFloatSpec() = tween<T>(durationMillis = DurationMedium, easing = StandardEasing)

    /** 数据条、仪表盘与进度指标的平滑生长缓动 */
    fun progressSpec() = tween<Float>(durationMillis = DurationLong, easing = EmphasizedDecelerate)

    /** 图标/徽章轻量空间弹入（带轻微弹性） */
    fun <T> expressiveSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    fun <T> spatialSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun itemPlacementSpec() = spring<IntOffset>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
    )

    fun sizeTransform() = SizeTransform(clip = false) { _, _ ->
        tween<IntSize>(durationMillis = DurationMedium, easing = EmphasizedDecelerate)
    }

    /** 图标/选中对勾的轻量缩放淡入淡出 */
    fun badgeEnter(): EnterTransition =
        scaleIn(initialScale = 0.6f, animationSpec = expressiveSpring()) +
            fadeIn(tween(DurationShort, easing = EmphasizedDecelerate))

    fun badgeExit(): ExitTransition =
        scaleOut(targetScale = 0.6f, animationSpec = tween(DurationFadeOut, easing = EmphasizedAccelerate)) +
            fadeOut(tween(DurationFadeOut, easing = EmphasizedAccelerate))

    /** 平行顶级页面切换（Fade Through） */
    fun fadeThrough(): ContentTransform =
        (fadeIn(
            animationSpec = tween(
                durationMillis = DurationFadeIn,
                delayMillis = DurationFadeOut,
                easing = EmphasizedDecelerate,
            )
        ) + scaleIn(
            initialScale = 0.96f,
            animationSpec = tween(
                durationMillis = DurationFadeIn,
                delayMillis = DurationFadeOut,
                easing = EmphasizedDecelerate,
            )
        )) togetherWith fadeOut(
            animationSpec = tween(
                durationMillis = DurationFadeOut,
                easing = EmphasizedAccelerate,
            )
        )

    /** 层级推进/返回切换（Shared Axis X，短距位移 + 非对称淡入淡出） */
    fun sharedAxisX(forward: Boolean): ContentTransform {
        val dir = if (forward) 1 else -1
        val enter = slideInHorizontally(
            animationSpec = tween(DurationMedium, easing = EmphasizedDecelerate),
            initialOffsetX = { (it * 0.12f * dir).toInt() },
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = DurationFadeIn,
                delayMillis = DurationFadeOut / 2,
                easing = EmphasizedDecelerate,
            )
        )
        val exit = slideOutHorizontally(
            animationSpec = tween(DurationMedium, easing = EmphasizedAccelerate),
            targetOffsetX = { (-it * 0.08f * dir).toInt() },
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = DurationFadeOut,
                easing = EmphasizedAccelerate,
            )
        )
        return enter togetherWith exit
    }

    fun navEnter(forward: Boolean): EnterTransition {
        val dir = if (forward) 1 else -1
        return slideInHorizontally(
            animationSpec = tween(DurationMedium, easing = EmphasizedDecelerate),
            initialOffsetX = { (it * 0.12f * dir).toInt() },
        ) + fadeIn(
            animationSpec = tween(
                durationMillis = DurationFadeIn,
                delayMillis = DurationFadeOut / 2,
                easing = EmphasizedDecelerate,
            )
        )
    }

    fun navExit(forward: Boolean): ExitTransition {
        val dir = if (forward) 1 else -1
        return slideOutHorizontally(
            animationSpec = tween(DurationMedium, easing = EmphasizedAccelerate),
            targetOffsetX = { (-it * 0.08f * dir).toInt() },
        ) + fadeOut(
            animationSpec = tween(
                durationMillis = DurationFadeOut,
                easing = EmphasizedAccelerate,
            )
        )
    }

    fun expandVerticallyTransition(): EnterTransition =
        expandVertically(
            animationSpec = tween(DurationMedium, easing = EmphasizedDecelerate),
            expandFrom = Alignment.Top,
        ) + fadeIn(tween(DurationFadeIn, easing = EmphasizedDecelerate))

    fun shrinkVerticallyTransition(): ExitTransition =
        shrinkVertically(
            animationSpec = tween(DurationShort, easing = EmphasizedAccelerate),
            shrinkTowards = Alignment.Top,
        ) + fadeOut(tween(DurationFadeOut, easing = EmphasizedAccelerate))

    fun dialogEnter(): EnterTransition =
        fadeIn(tween(DurationFadeIn, easing = EmphasizedDecelerate)) +
            scaleIn(
                initialScale = 0.92f,
                animationSpec = tween(DurationMedium, easing = EmphasizedDecelerate),
            )

    fun dialogExit(): ExitTransition =
        fadeOut(tween(DurationShort, easing = EmphasizedAccelerate)) +
            scaleOut(
                targetScale = 0.94f,
                animationSpec = tween(DurationShort, easing = EmphasizedAccelerate),
            )
}
