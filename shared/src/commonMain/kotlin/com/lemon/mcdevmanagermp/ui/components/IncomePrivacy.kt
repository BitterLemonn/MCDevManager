package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** 隐藏具体收益时的统一星号占位文本 */
const val MASKED_INCOME_TEXT = "****"

/**
 * 全局收益可见性状态控制器：跨首页、收益管理、收益详情、实时收益、月度汇总与数据追踪同步生效。
 */
@Stable
class IncomePrivacyState(initialHidden: Boolean = false) {
    var isHidden by mutableStateOf(initialHidden)
        private set

    fun toggle() {
        isHidden = !isHidden
    }

    fun updateHidden(hidden: Boolean) {
        isHidden = hidden
    }
}

val LocalIncomePrivacy = compositionLocalOf { IncomePrivacyState() }

/** 隐藏态时返回星号掩码，否则返回原收益文本 */
fun String.maskIncome(isHidden: Boolean, mask: String = MASKED_INCOME_TEXT): String =
    if (isHidden) mask else this

/** 隐藏态时返回星号掩码，否则返回整数文本（空值回退占位符） */
fun Int?.maskIncomeInt(isHidden: Boolean, fallback: String = "--"): String =
    if (isHidden) MASKED_INCOME_TEXT else (this?.toString() ?: fallback)

/**
 * 统一的收益显示/隐藏切换按钮：
 * - 收益可见时展示 [Icons.Filled.VisibilityOff]（点击隐藏）
 * - 收益已隐藏时展示 [Icons.Filled.Visibility]（点击显示）
 */
@Composable
fun IncomeVisibilityToggleButton(
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    iconSize: Dp = 24.dp
) {
    val privacy = LocalIncomePrivacy.current
    IconButton(
        onClick = { privacy.toggle() },
        modifier = modifier
    ) {
        Icon(
            imageVector = if (privacy.isHidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
            contentDescription = if (privacy.isHidden) "显示具体收益" else "隐藏具体收益",
            tint = tint,
            modifier = Modifier.size(iconSize)
        )
    }
}
