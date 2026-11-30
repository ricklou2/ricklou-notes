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

package com.ricklou.notes.data

import com.ricklou.notes.Database
import com.ricklou.notes.model.CrossRef
import com.ricklou.notes.model.Defaults
import com.ricklou.notes.model.Note
import com.ricklou.notes.model.NoteContents
import com.ricklou.notes.model.NoteMetadata
import com.ricklou.notes.model.SortOrder
import com.ricklou.notes.model.SortOrder.DateAscending
import com.ricklou.notes.model.SortOrder.DateDescending
import com.ricklou.notes.model.SortOrder.TitleAscending
import com.ricklou.notes.model.SortOrder.TitleDescending
import com.squareup.sqldelight.runtime.coroutines.asFlow
import com.squareup.sqldelight.runtime.coroutines.mapToList
import java.text.Collator
import java.util.Date
import kotlinx.coroutines.flow.map

class NotepadRepository(
    private val database: Database
) {
    val savedDraftId get() = database.noteMetadataQueries.getDraftId()
        .asFlow()
        .mapToList()
        .map {
            it.firstOrNull() ?: -1L
        }

    fun noteMetadataFlow(order: SortOrder) = with(database.noteMetadataQueries) {
        when(order) {
            DateDescending -> getSortedByDateDescending().asFlow().mapToList()
            DateAscending -> getSortedByDateAscending().asFlow().mapToList()
            TitleDescending, TitleAscending -> {
                // Use collator for locale-aware, case-insensitive sorting
                val collator = Collator.getInstance()
                getUnsorted().asFlow().mapToList().map { notes ->
                    notes.sortedWith { a, b ->
                        when {
                            // 置顶笔记始终排在最前
                            a.pinned && !b.pinned -> -1
                            !a.pinned && b.pinned -> 1
                            else -> {
                                val cmp = collator.compare(a.title, b.title)
                                if (order == TitleDescending) -cmp else cmp
                            }
                        }
                    }
                }
            }
        }
    }

    fun getNote(id: Long): Note = with(database) {
        transactionWithResult {
            val metadata = noteMetadataQueries.get(id).executeAsList().lastOrNull() ?: Defaults.metadata
            val crossRef = crossRefQueries.get(metadata.metadataId).executeAsList().lastOrNull() ?: Defaults.crossRef
            val contents = noteContentsQueries.get(crossRef.contentsId).executeAsList().lastOrNull() ?: Defaults.contents

            Note(
                metadata = metadata,
                contents = contents
            )
        }
    }

    fun getNotes(metadataList: List<NoteMetadata>): List<Note> = with(database) {
        transactionWithResult {
            val crossRefList = crossRefQueries.getMultiple(metadataList.map { it.metadataId }).executeAsList()
            val contentsList = noteContentsQueries.getMultiple(crossRefList.map { it.contentsId }).executeAsList()

            crossRefList.map { crossRef ->
                Note(
                    metadata = metadataList.find {
                        it.metadataId == crossRef.metadataId
                    } ?: Defaults.metadata,
                    contents = contentsList.find {
                        it.contentsId == crossRef.contentsId
                    } ?: Defaults.contents
                )
            }
        }
    }

    suspend fun saveNote(
        id: Long = -1,
        text: String,
        date: Date = Date(),
        draftText: String? = null,
        onSuccess: suspend (Long) -> Unit = {}
    ) = try {
        val crossRef = database.crossRefQueries.get(id).executeAsOneOrNull()

        val metadata = NoteMetadata(
            metadataId = crossRef?.metadataId ?: -1,
            title = text.substringBefore("\n"),
            date = date,
            hasDraft = draftText != null,
            pinned = database.noteMetadataQueries.get(id).executeAsOneOrNull()?.pinned ?: false
        )

        val contents = NoteContents(
            contentsId = crossRef?.contentsId ?: -1,
            text = text,
            draftText = draftText
        )

        with(database) {
            crossRef?.let {
                noteMetadataQueries.update(metadata)
                noteContentsQueries.update(contents)
                onSuccess(id)
            } ?: run {
                noteMetadataQueries.insert(metadata)
                noteContentsQueries.insert(contents)

                val newCrossRef = CrossRef(
                    metadataId = noteMetadataQueries.getIndex().executeAsOne(),
                    contentsId = noteContentsQueries.getIndex().executeAsOne()
                )

                crossRefQueries.insert(newCrossRef)
                onSuccess(newCrossRef.metadataId)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }

    fun setPinned(ids: List<Long>, pinned: Boolean) = with(database) {
        if (ids.isEmpty()) return@with
        noteMetadataQueries.setPinnedMultiple(pinned, ids)
    }

    suspend fun deleteNote(id: Long, onSuccess: suspend () -> Unit = {}) = try {
        with(database) {
            crossRefQueries.get(id).executeAsOneOrNull()?.let {
                noteMetadataQueries.delete(it.metadataId)
                noteContentsQueries.delete(it.contentsId)
                crossRefQueries.delete(id)
            }
        }

        onSuccess()
    } catch (e: Exception) {
        e.printStackTrace()
    }

    suspend fun deleteNotes(ids: List<Long>, onSuccess: suspend () -> Unit) = try {
        with(database) {
            crossRefQueries.getMultiple(ids).executeAsList().let { refs ->
                noteMetadataQueries.deleteMultiple(refs.map { it.metadataId })
                noteContentsQueries.deleteMultiple(refs.map { it.contentsId })
                crossRefQueries.deleteMultiple(ids)
            }
        }

        onSuccess()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}