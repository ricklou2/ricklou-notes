/* Copyright 2021 Braden Farmer
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.ricklou.notes.ui.content

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ricklou.notes.R
import com.ricklou.notes.ui.components.RtlTextWrapper
import com.ricklou.notes.ui.previews.EditNotePreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop

@Composable
fun EditNoteContent(
    text: String,
    baseTextStyle: TextStyle = TextStyle(),
    isLightTheme: Boolean = true,
    isPrinting: Boolean = false,
    waitForAnimation: Boolean = false,
    rtlLayout: Boolean = false,
    offset: Offset? = null,
    onTextChanged: (String) -> Unit = {},
) {
    val textStyle = if (isPrinting) {
        baseTextStyle.copy(color = Color.Black)
    } else baseTextStyle

    val focusRequester = remember { FocusRequester() }
    val state = remember {
        TextFieldState(initialText = text, initialSelection = TextRange(text.length))
    }

    // 文本变化后上报给 ViewModel。不要在 OutputTransformation 等布局阶段调用回调，
    // 那会形成「布局 -> 上报 -> 状态变化 -> 重组」的回环，打断系统选区与工具栏。
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .drop(1)
            .collect { onTextChanged(it) }
    }

    // 外部文本变化（切换笔记 / 恢复草稿）时同步到同一个实例，绝不重建 TextFieldState，
    // 否则选区会被清空、系统文本选择工具栏随之消失。
    LaunchedEffect(text) {
        if (text != state.text.toString()) {
            state.edit {
                replace(0, length, text)
                selection = TextRange(length)
            }
        }
    }

    val brush = SolidColor(
        value = when {
            isPrinting -> Color.Transparent
            isLightTheme -> Color.Black
            else -> Color.White
        }
    )

    val layoutResult = remember { mutableStateOf<TextLayoutResult?>(null) }

    RtlTextWrapper(text, rtlLayout) {
        BasicTextField(
            state = state,
            textStyle = textStyle,
            cursorBrush = brush,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences
            ),
            onTextLayout = {
                // 仅在需要按点击位置定位光标时保存布局结果，避免每次布局都写状态
                if (offset != null) layoutResult.value = it()
            },
            modifier = Modifier
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
                .fillMaxSize()
                .focusRequester(focusRequester)
        )
    }

    if (state.text.isEmpty()) {
        BasicText(
            text = stringResource(id = R.string.edit_text),
            style = TextStyle(
                fontSize = 16.sp,
                color = Color.LightGray
            ),
            modifier = Modifier
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
        )
    }

    LaunchedEffect(Unit) {
        if (waitForAnimation) {
            delay(200)
        }

        offset?.let { offset ->
            layoutResult.value?.let { layoutResult ->
                val position = layoutResult.getOffsetForPosition(offset)
                state.edit { selection = TextRange(position) }
            }
        }

        focusRequester.requestFocus()
    }
}

@Preview
@Composable
fun EditNoteContentPreview() = EditNotePreview()