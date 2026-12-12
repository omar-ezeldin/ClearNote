package com.omarezeldin.clearnote.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class NoteDatabaseHelper(context: Context) : SQLiteOpenHelper(
    context.applicationContext,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {
    override fun onConfigure(db: SQLiteDatabase) {
        super.onConfigure(db)
        db.enableWriteAheadLogging()
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_NOTES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_CONTENT TEXT NOT NULL,
                $COL_COLOR TEXT NOT NULL DEFAULT 'none',
                $COL_IS_PINNED INTEGER NOT NULL DEFAULT 0,
                $COL_CREATED_AT INTEGER NOT NULL,
                $COL_UPDATED_AT INTEGER NOT NULL,
                $COL_DELETED_AT INTEGER
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE INDEX idx_notes_list
            ON $TABLE_NOTES($COL_DELETED_AT, $COL_IS_PINNED DESC, $COL_UPDATED_AT DESC)
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Schema v1; future migrations go here cleanly without dropping user notes.
    }

    fun getAllNotes(trashed: Boolean): List<Note> {
        val whereClause = if (trashed) "$COL_DELETED_AT IS NOT NULL" else "$COL_DELETED_AT IS NULL"
        val orderBy = if (trashed) {
            "$COL_DELETED_AT DESC"
        } else {
            "$COL_IS_PINNED DESC, $COL_UPDATED_AT DESC"
        }

        val results = mutableListOf<Note>()
        readableDatabase.query(
            TABLE_NOTES,
            ALL_COLUMNS,
            whereClause,
            null,
            null,
            null,
            orderBy
        ).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(cursor.toNote())
            }
        }
        return results
    }

    fun getAllNotesIncludingTrash(): List<Note> {
        val results = mutableListOf<Note>()
        readableDatabase.query(
            TABLE_NOTES,
            ALL_COLUMNS,
            null,
            null,
            null,
            null,
            "$COL_CREATED_AT ASC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                results.add(cursor.toNote())
            }
        }
        return results
    }

    fun getNoteById(id: Long): Note? {
        readableDatabase.query(
            TABLE_NOTES,
            ALL_COLUMNS,
            "$COL_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.toNote() else null
        }
    }

    fun insertNote(note: Note): Note {
        val values = note.toContentValues(includeId = false)
        val newId = writableDatabase.insertOrThrow(TABLE_NOTES, null, values)
        return note.copy(id = newId)
    }

    fun updateNote(note: Note) {
        writableDatabase.update(
            TABLE_NOTES,
            note.toContentValues(includeId = false),
            "$COL_ID = ?",
            arrayOf(note.id.toString())
        )
    }

    fun deleteNotePermanently(id: Long) {
        writableDatabase.delete(
            TABLE_NOTES,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )
    }

    fun emptyTrash() {
        writableDatabase.delete(
            TABLE_NOTES,
            "$COL_DELETED_AT IS NOT NULL",
            null
        )
    }

    fun purgeExpiredTrash(cutoffEpochMillis: Long): Int {
        return writableDatabase.delete(
            TABLE_NOTES,
            "$COL_DELETED_AT IS NOT NULL AND $COL_DELETED_AT < ?",
            arrayOf(cutoffEpochMillis.toString())
        )
    }

    fun insertMany(notes: List<Note>) {
        if (notes.isEmpty()) return
        val db = writableDatabase
        db.beginTransaction()
        try {
            for (note in notes) {
                db.insertOrThrow(TABLE_NOTES, null, note.toContentValues(includeId = false))
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun Cursor.toNote(): Note {
        val deletedIdx = getColumnIndexOrThrow(COL_DELETED_AT)
        return Note(
            id = getLong(getColumnIndexOrThrow(COL_ID)),
            title = getString(getColumnIndexOrThrow(COL_TITLE)),
            content = getString(getColumnIndexOrThrow(COL_CONTENT)),
            color = NoteColor.fromKey(getString(getColumnIndexOrThrow(COL_COLOR))),
            isPinned = getInt(getColumnIndexOrThrow(COL_IS_PINNED)) != 0,
            createdAt = getLong(getColumnIndexOrThrow(COL_CREATED_AT)),
            updatedAt = getLong(getColumnIndexOrThrow(COL_UPDATED_AT)),
            deletedAt = if (isNull(deletedIdx)) null else getLong(deletedIdx)
        )
    }

    private fun Note.toContentValues(includeId: Boolean): ContentValues {
        return ContentValues().apply {
            if (includeId && id > 0L) put(COL_ID, id)
            put(COL_TITLE, title)
            put(COL_CONTENT, content)
            put(COL_COLOR, color.key)
            put(COL_IS_PINNED, if (isPinned) 1 else 0)
            put(COL_CREATED_AT, createdAt)
            put(COL_UPDATED_AT, updatedAt)
            if (deletedAt != null) {
                put(COL_DELETED_AT, deletedAt)
            } else {
                putNull(COL_DELETED_AT)
            }
        }
    }

    companion object {
        private const val DATABASE_NAME = "clearnote.db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_NOTES = "notes"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_CONTENT = "content"
        private const val COL_COLOR = "color"
        private const val COL_IS_PINNED = "is_pinned"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_UPDATED_AT = "updated_at"
        private const val COL_DELETED_AT = "deleted_at"

        private val ALL_COLUMNS = arrayOf(
            COL_ID,
            COL_TITLE,
            COL_CONTENT,
            COL_COLOR,
            COL_IS_PINNED,
            COL_CREATED_AT,
            COL_UPDATED_AT,
            COL_DELETED_AT
        )
    }
}
