package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors
import kotlinx.coroutines.delay

/**
 * 模组搜索选择项：统一各类模组（ResourceData / RequirementItemData）为 id + name。
 */
data class ModSelectOption(
    val id: String,
    val name: String
)

/**
 * 模组搜索选择字段：输入名称（350ms 防抖）触发 [onSearch]，结果在输入框下方内联面板展示，
 * 选中项以可删除 Chip 显示在输入框上方。
 *
 * - [multiSelect]=false（默认，单选）：选中后关闭面板，[onSelect] 替换、[onRemove] 清空。
 * - [multiSelect]=true（多选）：选中后保持面板继续选（已选项自动从列表排除），
 *   [onSelect] 追加、[onRemove] 移除指定项。
 *
 * 采用同窗口内联面板，避免移动端软键盘触摸被独立 Popup 窗口误判为外部点击而触发失焦。
 */
@Composable
fun ModSearchSelectField(
    label: String,
    results: List<ModSelectOption>,
    isLoading: Boolean,
    selected: List<ModSelectOption>,
    onSearch: (String) -> Unit,
    onSelect: (ModSelectOption) -> Unit,
    onRemove: (ModSelectOption) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索模组名称",
    required: Boolean = false,
    multiSelect: Boolean = false
) {
    val colors = LocalAppColors.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    // 输入防抖：query 变化后 350ms 触发搜索（取消上一次等待）
    LaunchedEffect(query) {
        delay(350)
        onSearch(query.trim())
    }

    // 多选时从结果中排除已选；单选时展示全部
    val displayResults = if (multiSelect) {
        val selectedIds = selected.map { it.id }.toSet()
        results.filter { it.id !in selectedIds }
    } else {
        results
    }

    val menuOpen = expanded && (isLoading || displayResults.isNotEmpty())

    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = label, required = required)
        if (selected.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                selected.forEach { opt ->
                    InputChip(
                        selected = false,
                        onClick = { onRemove(opt) },
                        label = {
                            Text(
                                text = opt.name.ifEmpty { opt.id },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "移除",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = query,
            onValueChange = {
                query = it
                expanded = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { expanded = it.isFocused },
            singleLine = true,
            placeholder = { Text(placeholder) },
            trailingIcon = if (isLoading || displayResults.isNotEmpty()) {
                {
                    val arrowRotation by animateFloatAsState(
                        targetValue = if (menuOpen) 180f else 0f,
                        animationSpec = AppMotion.standardFloatSpec(),
                        label = "modSearchArrow",
                    )
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = if (menuOpen) "收起搜索结果" else "展开搜索结果",
                            tint = colors.onSurfaceVariant,
                            modifier = Modifier.rotate(arrowRotation)
                        )
                    }
                }
            } else null
        )
        AnimatedVisibility(
            visible = menuOpen,
            enter = AppMotion.expandVerticallyTransition(),
            exit = AppMotion.shrinkVerticallyTransition(),
        ) {
            Column {
                Spacer(Modifier.height(4.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp),
                    shape = MaterialTheme.shapes.small,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    if (isLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                                color = colors.primary
                            )
                        }
                    } else {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            displayResults.forEach { res ->
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = res.name,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = res.id,
                                                style = MaterialTheme.typography.labelSmall.tabularNumbers(),
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    },
                                    onClick = {
                                        onSelect(res)
                                        if (!multiSelect) {
                                            // 单选：清空筛选并关闭，便于看到已选 Chip
                                            query = ""
                                            expanded = false
                                            focusManager.clearFocus()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
