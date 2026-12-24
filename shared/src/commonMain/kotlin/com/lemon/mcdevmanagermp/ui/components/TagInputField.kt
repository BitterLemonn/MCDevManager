package com.lemon.mcdevmanagermp.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.theme.AppMotion
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

/**
 * 标签输入：聚焦在输入框下方内联展开默认标签列表（可直接选择 / 输入筛选），
 * 回车、逗号或点击右侧添加按钮均可添加自定义标签；已选标签以可删除 Chip 展示。
 *
 * - [suggestions] 为默认标签源；输入为空时展示全部（排除已选），输入时按包含筛选。
 * - 建议列表采用同窗口内联面板，避免移动端软键盘触摸被独立 Popup 窗口误判为外部点击而触发失焦；
 *   超长可内部滚动，点击项即选用并保持展开，便于连续选择多个。
 * - [readOnly]=true 时仅以 Chip 展示已选标签，隐藏输入框与删除按钮。
 */
@Composable
fun TagInputField(
    label: String,
    tags: List<String>,
    onAdd: (String) -> Unit,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "输入标签后回车 / 逗号添加",
    required: Boolean = false,
    suggestions: List<String> = emptyList(),
    // false：仅可从 suggestions 选用，输入仅用于筛选列表，回车/逗号不添加自定义标签
    allowCustom: Boolean = true,
    readOnly: Boolean = false
) {
    val colors = LocalAppColors.current
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }
    var input by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    if (readOnly) {
        Column(modifier = modifier.fillMaxWidth()) {
            FieldLabel(text = label, required = required)
            Spacer(Modifier.height(6.dp))
            if (tags.isEmpty()) {
                Text(
                    text = "—",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    tags.forEach { tag ->
                        InputChip(
                            selected = false,
                            onClick = {},
                            enabled = false,
                            label = { Text(tag) }
                        )
                    }
                }
            }
        }
        return
    }

    // 输入为空 → 全部默认标签（可直接选择）；非空 → 按包含筛选；均排除已选
    val displayList = remember(input, suggestions, tags) {
        val query = input.trim().lowercase()
        val base = if (query.isEmpty()) suggestions
        else suggestions.filter { it.lowercase().contains(query) }
        base.filter { it !in tags }.distinct()
    }

    fun commit(source: String = input) {
        if (allowCustom) {
            source.split(',', '，', '\n')
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { onAdd(it) }
        }
        input = ""
    }

    val menuOpen = expanded && displayList.isNotEmpty()
    val canQuickAdd = allowCustom && input.isNotBlank()

    Column(modifier = modifier.fillMaxWidth()) {
        FieldLabel(text = label, required = required)
        if (tags.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tags.forEachIndexed { index, tag ->
                    InputChip(
                        selected = false,
                        onClick = { onRemove(index) },
                        label = { Text(tag) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "删除标签",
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
            value = input,
            onValueChange = { raw ->
                if (raw.endsWith(',') || raw.endsWith('，') || raw.endsWith('\n')) {
                    commit(raw)
                } else {
                    input = raw
                    if (displayList.isNotEmpty()) expanded = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { expanded = it.isFocused },
            singleLine = true,
            placeholder = { Text(placeholder) },
            trailingIcon = when {
                canQuickAdd -> {
                    {
                        IconButton(onClick = { commit() }) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "添加标签",
                                tint = colors.primary
                            )
                        }
                    }
                }

                displayList.isNotEmpty() -> {
                    {
                        val arrowRotation by animateFloatAsState(
                            targetValue = if (menuOpen) 180f else 0f,
                            animationSpec = AppMotion.standardFloatSpec(),
                            label = "tagSuggestArrow",
                        )
                        IconButton(onClick = { expanded = !expanded }) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = if (menuOpen) "收起推荐标签" else "展开推荐标签",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.rotate(arrowRotation)
                            )
                        }
                    }
                }

                else -> null
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = {
                commit()
                expanded = false
                keyboard?.hide()
                focusManager.clearFocus()
            })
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
                        .heightIn(max = 220.dp),
                    shape = MaterialTheme.shapes.small,
                    color = colors.surfaceContainerLow,
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        displayList.forEach { tag ->
                            DropdownMenuItem(
                                text = { Text(tag) },
                                onClick = {
                                    onAdd(tag)
                                    input = ""
                                    focusRequester.requestFocus()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
