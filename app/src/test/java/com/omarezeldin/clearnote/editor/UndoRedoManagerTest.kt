package com.omarezeldin.clearnote.editor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UndoRedoManagerTest {
    @Test
    fun undoAndRedoRestoreSnapshotsInOrder() {
        val manager = UndoRedoManager(TextSnapshot("T", "Hello"))
        assertFalse(manager.canUndo)
        assertFalse(manager.canRedo)

        manager.record(TextSnapshot("T", "Hello world"))
        manager.record(TextSnapshot("Title", "Hello world"))

        assertTrue(manager.canUndo)
        assertEquals(TextSnapshot("T", "Hello world"), manager.undo())
        assertEquals(TextSnapshot("T", "Hello"), manager.undo())
        assertNull(manager.undo())

        assertTrue(manager.canRedo)
        assertEquals(TextSnapshot("T", "Hello world"), manager.redo())
        assertEquals(TextSnapshot("Title", "Hello world"), manager.redo())
        assertNull(manager.redo())
    }

    @Test
    fun recordingNewChangeClearsRedoStackAndIgnoresDuplicates() {
        val manager = UndoRedoManager(TextSnapshot("", "A"))
        manager.record(TextSnapshot("", "A"))
        assertFalse(manager.canUndo)

        manager.record(TextSnapshot("", "AB"))
        manager.undo()
        assertTrue(manager.canRedo)

        manager.record(TextSnapshot("", "AC"))
        assertFalse(manager.canRedo)
        assertEquals(TextSnapshot("", "A"), manager.undo())
    }

    @Test
    fun enforcesMaxHistoryCapacity() {
        val manager = UndoRedoManager(TextSnapshot("", "0"), maxHistory = 3)
        manager.record(TextSnapshot("", "1"))
        manager.record(TextSnapshot("", "2"))
        manager.record(TextSnapshot("", "3"))
        manager.record(TextSnapshot("", "4"))

        assertEquals(TextSnapshot("", "3"), manager.undo())
        assertEquals(TextSnapshot("", "2"), manager.undo())
        assertEquals(TextSnapshot("", "1"), manager.undo())
        assertNull(manager.undo())
    }
}
