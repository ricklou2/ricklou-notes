/* Copyright 2026 RickLou
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package com.ricklou.notes.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.Button
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ricklou.notes.model.FileBrowserMode
import com.ricklou.notes.model.FileBrowserUiState
import java.io.File

@Composable
fun FileBrowserDialog(
    state: FileBrowserUiState,
    onDirChange: (File) -> Unit,
    onToggleSelect: (File) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val entries = remember(state.currentDir) {
        state.currentDir.listFiles()?.toList() ?: emptyList()
    }
    // Folders first, then files; do NOT filter dot-files, do NOT skip .nomedia-marked dirs
    val sorted = remember(entries) {
        entries.sortedWith(
            compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() }
        )
    }

    androidx.compose.ui.window.Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false,
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colors.background)
                .padding(16.dp)
        ) {
            // Top bar: back + path
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    val parent = state.currentDir.parentFile
                    if (parent != null && parent.canRead()) onDirChange(parent)
                }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Up")
                }
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when (state.mode) {
                            is FileBrowserMode.ImportTxt -> "选择要导入的 .txt 文件"
                            is FileBrowserMode.ImportJson -> "选择备份 .json 文件"
                            is FileBrowserMode.ExportTxt -> "选择导出目标文件夹"
                            is FileBrowserMode.ExportJson -> "选择备份保存文件夹"
                        },
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = state.currentDir.absolutePath,
                        fontSize = 12.sp,
                        color = androidx.compose.ui.graphics.Color.Gray,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) {
                items(sorted) { file ->
                    val selected = state.selectedFiles.contains(file)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                when {
                                    file.isDirectory -> onDirChange(file)
                                    state.mode is FileBrowserMode.ImportTxt ||
                                    state.mode is FileBrowserMode.ImportJson -> onToggleSelect(file)
                                }
                            }
                            .background(
                                if (selected) MaterialTheme.colors.primary.copy(alpha = 0.15f)
                                else androidx.compose.ui.graphics.Color.Transparent
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (file.isDirectory) Icons.Default.Folder
                            else Icons.Default.InsertDriveFile,
                            contentDescription = null,
                            tint = if (file.isDirectory) MaterialTheme.colors.primary
                            else androidx.compose.ui.graphics.Color.Gray,
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(file.name.ifEmpty { file.absolutePath })
                            if (file.isFile) {
                                Text(
                                    text = "${file.length() / 1024} KB",
                                    fontSize = 11.sp,
                                    color = androidx.compose.ui.graphics.Color.Gray,
                                )
                            }
                        }
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null,
                                tint = MaterialTheme.colors.primary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(onClick = onDismiss) { Text("取消") }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onConfirm,
                    enabled = when (state.mode) {
                        is FileBrowserMode.ExportTxt, is FileBrowserMode.ExportJson -> true
                        else -> state.selectedFiles.isNotEmpty()
                    }
                ) {
                    Text(
                        when (state.mode) {
                            is FileBrowserMode.ExportTxt, is FileBrowserMode.ExportJson ->
                                "导出到此文件夹"
                            else -> "打开 (${state.selectedFiles.size})"
                        }
                    )
                }
            }
        }
    }
}
