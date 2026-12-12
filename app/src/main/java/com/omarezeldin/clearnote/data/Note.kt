package com.omarezeldin.clearnote.data

enum class NoteColor(val key: String) {
    NONE("none"),
    SAND("sand"),
    SAGE("sage"),
    SKY("sky"),
    BLUSH("blush"),
    LAVENDER("lavender");

    companion object {
        fun fromKey(key: String?): NoteColor {
            if (key.isNullOrBlank()) return NONE
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: NONE
        }
    }
}

enum class SortOrder(val key: String) {
    UPDATED_DESC("updated_desc"),
    CREATED_DESC("created_desc"),
    TITLE_ASC("title_asc");

    companion object {
        fun fromKey(key: String?): SortOrder {
            return entries.firstOrNull { it.key == key } ?: UPDATED_DESC
        }
    }
}

enum class AppThemeMode(val key: String) {
    WARM_PAPER("warm_paper"),
    LIGHT("light"),
    DARK("dark"),
    SYSTEM("system");

    companion object {
        fun fromKey(key: String?): AppThemeMode {
            return entries.firstOrNull { it.key == key } ?: WARM_PAPER
        }
    }
}

enum class FontSizePreset(val key: String, val scale: Float) {
    SMALL("small", 0.90f),
    NORMAL("normal", 1.05f),
    LARGE("large", 1.22f),
    EXTRA_LARGE("extra_large", 1.42f);

    companion object {
        fun fromKey(key: String?): FontSizePreset {
            return entries.firstOrNull { it.key == key } ?: NORMAL
        }
    }
}

enum class LayoutMode(val key: String) {
    LIST("list"),
    GRID("grid");

    companion object {
        fun fromKey(key: String?): LayoutMode {
            return entries.firstOrNull { it.key == key } ?: LIST
        }
    }
}

enum class AppLanguage(val tag: String) {
    SYSTEM(""),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            val normalized = tag?.trim()?.lowercase().orEmpty()
            return when {
                normalized.startsWith("ar") -> ARABIC
                normalized.startsWith("en") -> ENGLISH
                else -> SYSTEM
            }
        }
    }
}

data class Note(
    val id: Long = 0L,
    val title: String = "",
    val content: String = "",
    val color: NoteColor = NoteColor.NONE,
    val isPinned: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val deletedAt: Long? = null
) {
    val isBlankNote: Boolean
        get() = title.isBlank() && content.isBlank()
}
