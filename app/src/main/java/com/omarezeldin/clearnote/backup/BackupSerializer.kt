package com.omarezeldin.clearnote.backup

import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import org.json.JSONArray
import org.json.JSONObject

object BackupSerializer {
    private const val APP_NAME = "ClearNote"
    private const val SCHEMA_VERSION = 1

    fun exportToJson(
        notes: List<Note>,
        exportedAt: Long = System.currentTimeMillis()
    ): String {
        val root = JSONObject().apply {
            put("app", APP_NAME)
            put("schemaVersion", SCHEMA_VERSION)
            put("exportedAt", exportedAt)
            put("notes", JSONArray().apply {
                for (note in notes) {
                    put(JSONObject().apply {
                        put("title", note.title)
                        put("content", note.content)
                        put("color", note.color.key)
                        put("isPinned", note.isPinned)
                        put("createdAt", note.createdAt)
                        put("updatedAt", note.updatedAt)
                    })
                }
            })
        }
        return root.toString(2)
    }

    fun parseFromJson(jsonString: String): Result<List<Note>> {
        return runCatching {
            val root = JSONObject(jsonString)
            val notesArray = root.optJSONArray("notes")
                ?: throw IllegalArgumentException("Missing 'notes' array in backup file")

            val fallbackTime = System.currentTimeMillis()
            val parsed = mutableListOf<Note>()
            for (i in 0 until notesArray.length()) {
                val obj = notesArray.optJSONObject(i)
                    ?: throw IllegalArgumentException("Invalid note entry at index $i")
                val title = obj.optString("title", "")
                val content = obj.optString("content", "")
                val color = NoteColor.fromKey(obj.optString("color", "none"))
                val isPinned = obj.optBoolean("isPinned", false)
                val createdAt = obj.optLong("createdAt", fallbackTime).takeIf { it > 0L } ?: fallbackTime
                val updatedAt = obj.optLong("updatedAt", createdAt).takeIf { it > 0L } ?: createdAt
                parsed.add(
                    Note(
                        id = 0L,
                        title = title,
                        content = content,
                        color = color,
                        isPinned = isPinned,
                        createdAt = createdAt,
                        updatedAt = updatedAt,
                        deletedAt = null
                    )
                )
            }
            parsed
        }
    }
}
