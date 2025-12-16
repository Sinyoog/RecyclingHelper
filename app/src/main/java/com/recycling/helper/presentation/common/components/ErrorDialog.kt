// app/src/main/java/com/recycling/helper/presentation/common/components/ErrorDialog.kt
// 에러 다이얼로그 공통 컴포넌트

package com.recycling.helper.presentation.common.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * 에러 다이얼로그
 * 
 * @param title 제목
 * @param message 메시지
 * @param onDismiss 닫기 콜백
 * @param onConfirm 확인 콜백
 */
@Composable
fun ErrorDialog(
    title: String = "오류",
    message: String,
    onDismiss: () -> Unit,
    onConfirm: (() -> Unit)? = null
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Error,
                contentDescription = "Error",
                tint = Color(0xFFEF5350)
            )
        },
        title = {
            Text(text = title)
        },
        text = {
            Text(text = message)
        },
        confirmButton = {
            TextButton(onClick = onConfirm ?: onDismiss) {
                Text(if (onConfirm != null) "확인" else "닫기")
            }
        },
        dismissButton = if (onConfirm != null) {
            {
                TextButton(onClick = onDismiss) {
                    Text("취소")
                }
            }
        } else null
    )
}
