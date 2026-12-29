package com.ryb.keyboard.keyboard

import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.inputmethodservice.InputMethodService
import android.view.View
import android.view.inputmethod.EditorInfo
import com.ryb.keyboard.clipboard.ClipboardController
import com.ryb.keyboard.clipboardviewer.LookViewerWindow
import com.ryb.keyboard.database.RybDatabase
import com.ryb.keyboard.security.PasswordFieldGuard
import com.ryb.keyboard.textediting.TextEditingController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

class RybInputMethodService : InputMethodService() {
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var clipboardController: ClipboardController
    private lateinit var lookViewer: LookViewerWindow
    private lateinit var editingController: TextEditingController
    private var isSensitiveField = false

    override fun onCreate() {
        super.onCreate()
        val db = RybDatabase.getInstance(applicationContext)
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboardController = ClipboardController(db.clipboardDao(), cm, serviceScope)
        editingController = TextEditingController()
        lookViewer = LookViewerWindow(this)
    }

    override fun onCreateInputView(): View {
        return RybKeyboardRootView(
            context = this,
            onCommitText = { text -> currentInputConnection?.commitText(text, 1) },
            onDeleteBack = { currentInputConnection?.deleteSurroundingText(1, 0) },
            onLookRequested = { entry, anchor ->
                lookViewer.show(
                    text = entry.content,
                    anchorView = anchor,
                    onCopyAll = { clipboardController.copyText(it) },
                    onPasteAll = { currentInputConnection?.commitText(it, 1) }
                )
            },
            onEditAction = { action ->
                currentInputConnection?.let { editingController.perform(it, action) }
            }
        )
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        isSensitiveField = PasswordFieldGuard.isPasswordOrSensitive(attribute)
        clipboardController.setCaptureEnabled(!isSensitiveField)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        isSensitiveField = PasswordFieldGuard.isPasswordOrSensitive(info)
        clipboardController.setCaptureEnabled(!isSensitiveField)
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        lookViewer.dismiss()
        super.onConfigurationChanged(newConfig)
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        lookViewer.dismiss()
        super.onFinishInputView(finishingInput)
    }

    override fun onFinishInput() {
        lookViewer.dismiss()
        super.onFinishInput()
    }

    override fun onDestroy() {
        lookViewer.dismiss()
        serviceScope.cancel()
        super.onDestroy()
    }
}
