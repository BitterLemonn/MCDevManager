package com.lemon.mcdevmanagermp.ui.pages.splash

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.ui.graphics.graphicsLayer
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.lemon.mcdevmanagermp.ui.components.AppScaffold
import com.lemon.mcdevmanagermp.ui.components.collectUiEffect
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import mcdevmanagermpr.shared.generated.resources.Res
import mcdevmanagermpr.shared.generated.resources.ic_icon
import org.jetbrains.compose.resources.painterResource

@Composable
fun SplashPage(
    onNavigateToLogin: () -> Unit,
    onNavigateToMain: () -> Unit
) {
    val viewModel = remember { SplashViewModel() }
    val state by viewModel.state.collectAsState()
    var hasNavigated by remember { mutableStateOf(false) }

    // 从后台恢复时重新发送导航 Effect（防止 SharedFlow replay=0 丢失）
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            viewModel.dispatch(SplashAction.RetryCheck)
        }
    }

    viewModel.effect.collectUiEffect { effect ->
        if (!hasNavigated) {
            hasNavigated = true
            when (effect) {
                SplashEffect.NavigateToLogin -> onNavigateToLogin()
                SplashEffect.NavigateToMain -> onNavigateToMain()
            }
        }
    }

    AppScaffold { _ ->
        val colors = LocalAppColors.current
        var contentVisible by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) { contentVisible = true }
        val entryAlpha by animateFloatAsState(
            targetValue = if (contentVisible) 1f else 0f,
            animationSpec = AppMotion.progressSpec(),
            label = "splashAlpha",
        )
        val entryScale by animateFloatAsState(
            targetValue = if (contentVisible) 1f else 0.92f,
            animationSpec = AppMotion.spatialSpring(),
            label = "splashScale",
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.graphicsLayer {
                    alpha = entryAlpha
                    scaleX = entryScale
                    scaleY = entryScale
                },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_icon),
                    contentDescription = "icon",
                    modifier = Modifier.size(64.dp).clip(MaterialTheme.shapes.large)
                )
                Text(
                    text = "开发者内容管理器",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onPrimaryContainer
                )
                AnimatedVisibility(
                    visible = state.isLoading,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(32.dp),
                        color = colors.onPrimaryContainer,
                        trackColor = colors.onPrimaryContainer.copy(alpha = 0.2f),
                        strokeWidth = 2.dp
                    )
                }
            }
        }
    }
}
