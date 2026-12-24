package com.lemon.mcdevmanagermp.ui.pages.community.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lemon.mcdevmanagermp.ui.theme.LocalAppColors

@Composable
fun ReplyInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    placeholder: String = "输入回复内容...",
    isEnabled: Boolean = true,
    enableCtrlEnterSubmit: Boolean = false,
    shortcutHint: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = LocalAppColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .then(
                        if (enableCtrlEnterSubmit) {
                            Modifier.onPreviewKeyEvent { event ->
                                val isSubmitKey = event.type == KeyEventType.KeyDown &&
                                    (event.key == Key.Enter || event.key == Key.NumPadEnter) &&
                                    (event.isCtrlPressed || event.isMetaPressed)
                                if (isSubmitKey && isEnabled && value.isNotBlank()) {
                                    onSubmit()
                                    true
                                } else {
                                    false
                                }
                            }
                        } else {
                            Modifier
                        }
                    ),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    focusedTextColor = colors.textColor,
                    focusedContainerColor = colors.surfaceContainerHigh,
                    unfocusedBorderColor = colors.outline,
                    unfocusedTextColor = colors.textColor,
                    unfocusedContainerColor = colors.surfaceContainerHigh,
                    disabledBorderColor = colors.outline.copy(alpha = 0.3f),
                    disabledTextColor = colors.onSurfaceVariant,
                    disabledContainerColor = colors.surfaceContainerHigh.copy(alpha = 0.5f),
                    disabledPlaceholderColor = colors.onSurfaceVariant.copy(alpha = 0.3f)
                ),
                enabled = isEnabled,
                maxLines = if (enableCtrlEnterSubmit) 4 else 3,
                textStyle = MaterialTheme.typography.bodyMedium
            )

            // isEnabled 由调用方传入 !isReplying，false 时显示旋转等待条
            if (!isEnabled) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(24.dp),
                    strokeWidth = 2.dp,
                    color = colors.primary
                )
            } else {
                AnimatedVisibility(
                    visible = value.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = onSubmit,
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "发送",
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        if (!shortcutHint.isNullOrBlank()) {
            Text(
                text = shortcutHint,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 4.dp, end = 6.dp)
            )
        }
    }
}
