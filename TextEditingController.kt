package com.ryb.keyboard.textediting

import android.view.inputmethod.InputConnection

enum class EditAction { SELECT_ALL, COPY, CUT, PASTE, UNDO, REDO, CURSOR_LEFT, CURSOR_RIGHT, CURSOR_START, CURSOR_END }

class TextEditingController {
    fun perform(ic: InputConnection, action: EditAction) {
        when (action) {
            EditAction.SELECT_ALL -> ic.performContextMenuAction(android.R.id.selectAll)
            EditAction.COPY -> ic.performContextMenuAction(android.R.id.copy)
            EditAction.CUT -> ic.performContextMenuAction(android.R.id.cut)
            EditAction.PASTE -> ic.performContextMenuAction(android.R.id.paste)
            EditAction.UNDO -> ic.performContextMenuAction(android.R.id.undo)
            EditAction.REDO -> ic.performContextMenuAction(android.R.id.redo)
            EditAction.CURSOR_START -> ic.setSelection(0, 0)
            EditAction.CURSOR_END -> {
                val end = (ic.getTextBeforeCursor(10000, 0)?.length ?: 0) + (ic.getTextAfterCursor(10000, 0)?.length ?: 0)
                ic.setSelection(end, end)
            }
            EditAction.CURSOR_LEFT -> {
                val pos = ((ic.getTextBeforeCursor(10000, 0)?.length ?: 1) - 1).coerceAtLeast(0)
                ic.setSelection(pos, pos)
            }
            EditAction.CURSOR_RIGHT -> {
                val pos = (ic.getTextBeforeCursor(10000, 0)?.length ?: 0) + 1
                ic.setSelection(pos, pos)
            }
        }
    }
}
