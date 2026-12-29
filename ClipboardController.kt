package com.ryb.keyboard.clipboard

import android.content.ClipData
import android.content.ClipboardManager
import com.ryb.keyboard.database.ClipboardDao
import com.ryb.keyboard.database.ClipboardEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ClipboardController(
    private val dao: ClipboardDao,
    private val clipboardManager: ClipboardManager,
    private val scope: CoroutineScope,
    private var maxItems: Int = 50
) {
    private var captureEnabled = true

    init {
        clipboardManager.addPrimaryClipChangedListener {
            if (!captureEnabled) return@addPrimaryClipChangedListener
            val text = clipboardManager.primaryClip
                ?.takeIf { it.itemCount > 0 }
                ?.getItemAt(0)
                ?.text
                ?.toString()
                ?.takeIf { it.isNotEmpty() }
                ?: return@addPrimaryClipChangedListener

            scope.launch {
                dao.insertAndDeduplicate(
                    ClipboardEntity(content = text, createdAt = System.currentTimeMillis(), pinned = false)
                )
                dao.trimUnpinned(maxItems)
            }
        }
    }

    fun observeHistory(): Flow<List<ClipboardEntity>> = dao.observeAll()
    fun setCaptureEnabled(enabled: Boolean) { captureEnabled = enabled }
    fun copyText(text: String) { clipboardManager.setPrimaryClip(ClipData.newPlainText("rYb", text)) }
    fun togglePin(id: Long, currentPinned: Boolean) { scope.launch { dao.updatePinned(id, !currentPinned) } }
    fun delete(id: Long) { scope.launch { dao.deleteById(id) } }
    fun clearAll() { scope.launch { dao.clearAll() } }
}
