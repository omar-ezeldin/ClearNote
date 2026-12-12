package com.omarezeldin.clearnote.backup

import com.omarezeldin.clearnote.data.Note
import com.omarezeldin.clearnote.data.NoteColor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupSerializerTest {
    @Test
    fun roundTripPreservesEnglishArabicAndMetadata() {
        val notes = listOf(
            Note(
                id = 10L,
                title = "Grocery List",
                content = "Milk\nBread\nOlive oil",
                color = NoteColor.SAGE,
                isPinned = true,
                createdAt = 1_700_000_000_000L,
                updatedAt = 1_700_000_100_000L
            ),
            Note(
                id = 11L,
                title = "ملاحظة مهمة",
                content = "موعد الطبيب الساعة الخامسة مساءً",
                color = NoteColor.SAND,
                isPinned = false,
                createdAt = 1_700_000_200_000L,
                updatedAt = 1_700_000_300_000L
            )
        )

        val json = BackupSerializer.exportToJson(notes, exportedAt = 1_700_000_400_000L)
        val parsed = BackupSerializer.parseFromJson(json)

        assertTrue(parsed.isSuccess)
        val restored = parsed.getOrThrow()
        assertEquals(2, restored.size)
        assertEquals("Grocery List", restored[0].title)
        assertEquals(NoteColor.SAGE, restored[0].color)
        assertTrue(restored[0].isPinned)
        assertEquals("ملاحظة مهمة", restored[1].title)
        assertEquals("موعد الطبيب الساعة الخامسة مساءً", restored[1].content)
        assertEquals(NoteColor.SAND, restored[1].color)
    }

    @Test
    fun invalidJsonReturnsFailure() {
        val bad = BackupSerializer.parseFromJson("{ \"app\": \"ClearNote\" }")
        assertTrue(bad.isFailure)

        val malformed = BackupSerializer.parseFromJson("not json")
        assertTrue(malformed.isFailure)
    }
}
