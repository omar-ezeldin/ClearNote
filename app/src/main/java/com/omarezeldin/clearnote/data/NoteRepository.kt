package com.omarezeldin.clearnote.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

class NoteRepository(context: Context) {
    private val dbHelper = NoteDatabaseHelper(context)
    private val mutex = Mutex()

    private val _activeNotes = MutableStateFlow<List<Note>>(emptyList())
    val activeNotes: StateFlow<List<Note>> = _activeNotes.asStateFlow()

    private val _trashedNotes = MutableStateFlow<List<Note>>(emptyList())
    val trashedNotes: StateFlow<List<Note>> = _trashedNotes.asStateFlow()

    suspend fun refresh() = withContext(Dispatchers.IO) {
        mutex.withLock {
            refreshLocked()
        }
    }

    suspend fun getNoteById(id: Long): Note? = withContext(Dispatchers.IO) {
        mutex.withLock {
            dbHelper.getNoteById(id)
        }
    }

    suspend fun getAllForBackup(): List<Note> = withContext(Dispatchers.IO) {
        mutex.withLock {
            dbHelper.getAllNotes(trashed = false)
        }
    }

    suspend fun createNote(
        title: String = "",
        content: String = "",
        color: NoteColor = NoteColor.NONE,
        isPinned: Boolean = false
    ): Note = withContext(Dispatchers.IO) {
        mutex.withLock {
            val now = System.currentTimeMillis()
            val inserted = dbHelper.insertNote(
                Note(
                    title = title,
                    content = content,
                    color = color,
                    isPinned = isPinned,
                    createdAt = now,
                    updatedAt = now,
                    deletedAt = null
                )
            )
            refreshLocked()
            inserted
        }
    }

    suspend fun saveNote(note: Note): Note = withContext(Dispatchers.IO) {
        mutex.withLock {
            val updated = note.copy(updatedAt = System.currentTimeMillis())
            if (updated.id <= 0L) {
                val inserted = dbHelper.insertNote(updated)
                refreshLocked()
                inserted
            } else {
                dbHelper.updateNote(updated)
                refreshLocked()
                updated
            }
        }
    }

    suspend fun togglePin(id: Long) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val existing = dbHelper.getNoteById(id) ?: return@withLock
            dbHelper.updateNote(
                existing.copy(
                    isPinned = !existing.isPinned,
                    updatedAt = System.currentTimeMillis()
                )
            )
            refreshLocked()
        }
    }

    suspend fun updateColor(id: Long, color: NoteColor) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val existing = dbHelper.getNoteById(id) ?: return@withLock
            dbHelper.updateNote(
                existing.copy(
                    color = color,
                    updatedAt = System.currentTimeMillis()
                )
            )
            refreshLocked()
        }
    }

    suspend fun moveToTrash(id: Long) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val existing = dbHelper.getNoteById(id) ?: return@withLock
            dbHelper.updateNote(
                existing.copy(
                    isPinned = false,
                    deletedAt = System.currentTimeMillis()
                )
            )
            refreshLocked()
        }
    }

    suspend fun restoreFromTrash(id: Long) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val existing = dbHelper.getNoteById(id) ?: return@withLock
            dbHelper.updateNote(
                existing.copy(
                    deletedAt = null,
                    updatedAt = System.currentTimeMillis()
                )
            )
            refreshLocked()
        }
    }

    suspend fun deletePermanently(id: Long) = withContext(Dispatchers.IO) {
        mutex.withLock {
            dbHelper.deleteNotePermanently(id)
            refreshLocked()
        }
    }

    suspend fun emptyTrash() = withContext(Dispatchers.IO) {
        mutex.withLock {
            dbHelper.emptyTrash()
            refreshLocked()
        }
    }

    suspend fun purgeExpiredTrash(maxAgeDays: Long = 30L): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(maxAgeDays)
            val removed = dbHelper.purgeExpiredTrash(cutoff)
            refreshLocked()
            removed
        }
    }

    suspend fun importNotes(notes: List<Note>): Int = withContext(Dispatchers.IO) {
        mutex.withLock {
            val existingKeys = dbHelper.getAllNotesIncludingTrash()
                .map { Triple(it.title, it.content, it.createdAt) }
                .toHashSet()

            val toInsert = mutableListOf<Note>()
            for (note in notes) {
                val key = Triple(note.title, note.content, note.createdAt)
                if (existingKeys.add(key)) {
                    toInsert.add(note.copy(id = 0L, deletedAt = null))
                }
            }
            if (toInsert.isNotEmpty()) {
                dbHelper.insertMany(toInsert)
                refreshLocked()
            }
            toInsert.size
        }
    }

    private fun refreshLocked() {
        _activeNotes.value = dbHelper.getAllNotes(trashed = false)
        _trashedNotes.value = dbHelper.getAllNotes(trashed = true)
    }
}
