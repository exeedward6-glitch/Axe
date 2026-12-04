package com.example.mykeyboard
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View

class MyKeyboardService : InputMethodService() {
    override fun onCreateInputView(): View {
        return AxeKeyboardView(this) { key ->
            when (key) {
                "⌫" -> currentInputConnection?.deleteSurroundingText(1, 0)
                "SPACE" -> currentInputConnection?.commitText(" ", 1)
                "⏎" -> sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
                else -> currentInputConnection?.commitText(key, 1)
            }
        }
    }
}
