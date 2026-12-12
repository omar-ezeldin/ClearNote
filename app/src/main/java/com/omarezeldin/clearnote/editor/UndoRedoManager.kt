package com.omarezeldin.clearnote.editor

data class TextSnapshot(
    val title: String,
    val content: String
)

class UndoRedoManager(
    initial: TextSnapshot = TextSnapshot("", ""),
    private val maxHistory: Int = 100
) {
    private val undoStack = ArrayDeque<TextSnapshot>()
    private val redoStack = ArrayDeque<TextSnapshot>()

    var current: TextSnapshot = initial
        private set

    val canUndo: Boolean
        get() = undoStack.isNotEmpty()

    val canRedo: Boolean
        get() = redoStack.isNotEmpty()

    fun reset(initial: TextSnapshot) {
        undoStack.clear()
        redoStack.clear()
        current = initial
    }

    fun record(snapshot: TextSnapshot) {
        if (snapshot == current) return
        undoStack.addLast(current)
        while (undoStack.size > maxHistory) {
            undoStack.removeFirst()
        }
        current = snapshot
        redoStack.clear()
    }

    fun undo(): TextSnapshot? {
        if (undoStack.isEmpty()) return null
        redoStack.addLast(current)
        current = undoStack.removeLast()
        return current
    }

    fun redo(): TextSnapshot? {
        if (redoStack.isEmpty()) return null
        undoStack.addLast(current)
        current = redoStack.removeLast()
        return current
    }
}
