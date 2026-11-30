/* Copyright 2026 RickLou
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 */
package com.ricklou.notes.model

import com.ricklou.notes.model.NoteMetadata
import java.io.File

enum class LineEnding(val value: String, val labelRes: Int) {
    LF("\n", 0),       // Unix / Linux / macOS
    CRLF("\r\n", 0);   // Windows
}

sealed interface FileBrowserMode {
    /** Pick one or more .txt files to import */
    object ImportTxt : FileBrowserMode

    /** Pick a folder to write exported .txt files into */
    data class ExportTxt(
        val notes: List<ExportableNote>,
        val filenameFormat: FilenameFormat,
        val lineEnding: LineEnding,
    ) : FileBrowserMode

    /** Pick a single .json file to restore from backup */
    object ImportJson : FileBrowserMode

    /** Pick a folder to write the JSON backup into */
    object ExportJson : FileBrowserMode
}

data class ExportableNote(
    val metadata: NoteMetadata,
    val text: String,
)

data class FileBrowserUiState(
    val mode: FileBrowserMode,
    val currentDir: File,
    /** In ImportTxt mode, user-selected files (multi-select) */
    val selectedFiles: List<File> = emptyList(),
)
