package com.chaosconnect.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.chaosconnect.app.ui.FileUploadState
import com.chaosconnect.app.ui.formatFileSize
import com.chaosconnect.app.ui.theme.LocalShellColors

@Composable
fun FileUploadStatusCard(
    upload: FileUploadState,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = LocalShellColors.current
    if (!upload.active && upload.message == null) return
    Column(
        modifier
            .fillMaxWidth()
            .background(c.card, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Label(
            upload.message ?: "正在上传…",
            15,
            bold = upload.active,
            modifier = Modifier.testTag("files_upload_status"),
        )
        if (upload.remotePath.isNotEmpty()) {
            Label("目标路径：${upload.remotePath}", 12, muted = true)
        }
        if (upload.active && upload.total > 0L) {
            val pct = (upload.progress * 100f).toInt().coerceIn(0, 100)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(c.outline),
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(upload.progress)
                        .fillMaxHeight()
                        .background(c.accent, RoundedCornerShape(4.dp)),
                )
            }
            Label("${formatFileSize(upload.completed)} / ${formatFileSize(upload.total)} ($pct%)", 12, muted = true)
        }
        if (upload.active) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .testTag("files_upload_cancel")
                    .background(c.accentContainer)
                    .clickable(onClick = onCancel)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Label("取消上传", 14, bold = true, color = c.text)
            }
        }
    }
}

@Composable
fun FileOverwriteDialog(
    upload: FileUploadState,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!upload.confirmOverwrite) return
    val c = LocalShellColors.current
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(c.card, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Label("覆盖同名文件？", 20, bold = true, modifier = Modifier.testTag("files_overwrite_dialog"))
            Label("目标路径：${upload.remotePath}", 13, muted = true)
            Label("手环当前目录已存在同名文件（${formatFileSize(upload.total)}），确认后将覆盖原文件。", 14, muted = true)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("files_overwrite_cancel")
                        .background(c.outline)
                        .clickable(onClick = onDismiss)
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                ) {
                    Label("取消", 15, color = c.text)
                }
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .testTag("files_overwrite_confirm")
                        .background(c.accent)
                        .clickable(onClick = onConfirm)
                        .padding(vertical = 14.dp, horizontal = 12.dp),
                ) {
                    Label("覆盖上传", 15, bold = true, color = c.onAccent)
                }
            }
        }
    }
}
