package com.example.mykeyboard

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import kotlin.random.Random

class MyKeyboardService : InputMethodService() {

    private val handler = Handler(Looper.getMainLooper())
    private var numbersMode = false
    private var autoNums = false
    private var autoAlpha = false
    private var autoWords = false
    private var delayMs = 100L

    private lateinit var keysArea: LinearLayout
    private lateinit var panel: LinearLayout

    private val words = listOf("hello", "nice", "good", "night", "happy", "pink", "love", "star", "king", "cool")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    override fun onCreateInputView(): View {
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#1C1C1E"))
        root.setPadding(dp(4), dp(4), dp(4), dp(4))

        panel = buildPanel()
        panel.visibility = View.GONE

        keysArea = LinearLayout(this)
        keysArea.orientation = LinearLayout.VERTICAL

        root.addView(panel)
        root.addView(keysArea)
        rebuildKeys()
        return root
    }

    private fun btn(label: String, w: Float = 1f, color: String = "#3A3A3C", onClick: () -> Unit): Button {
        val b = Button(this)
        b.text = label
        b.setTextColor(Color.WHITE)
        b.setAllCaps(false)
        b.textSize = 16f
        val bg = GradientDrawable()
        bg.cornerRadius = dp(8).toFloat()
        bg.setColor(Color.parseColor(color))
        b.background = bg
        val lp = LinearLayout.LayoutParams(0, dp(48), w)
        lp.setMargins(dp(2), dp(3), dp(2), dp(3))
        b.layoutParams = lp
        b.setOnClickListener { onClick() }
        return b
    }

    private fun row(vararg views: View): LinearLayout {
        val r = LinearLayout(this)
        r.orientation = LinearLayout.HORIZONTAL
        for (v in views) r.addView(v)
        return r
    }

    private fun buildPanel(): LinearLayout {
        val p = LinearLayout(this)
        p.orientation = LinearLayout.VERTICAL
        p.setPadding(dp(12), dp(8), dp(12), dp(8))
        p.setBackgroundColor(Color.parseColor("#2C2C2E"))

        fun sw(text: String, onChange: (Boolean) -> Unit): Switch {
            val s = Switch(this)
            s.text = text
            s.setTextColor(Color.WHITE)
            s.setOnCheckedChangeListener { _, c -> onChange(c) }
            return s
        }

        p.addView(sw("Auto Nums (4 digits)") { autoNums = it })
        p.addView(sw("Auto Alpha (3 letters)") { autoAlpha = it })
        p.addView(sw("Auto Words") { autoWords = it })

        val delayLabel = TextView(this)
        delayLabel.setTextColor(Color.WHITE)
        delayLabel.gravity = android.view.Gravity.CENTER
        delayLabel.text = "Delay: ${delayMs}ms"
        delayLabel.layoutParams = LinearLayout.LayoutParams(0, dp(48), 2f)

        val minus = btn("-10") {
            delayMs = (delayMs - 10).coerceAtLeast(0)
            delayLabel.text = "Delay: ${delayMs}ms"
        }
        val plus = btn("+10") {
            delayMs += 10
            delayLabel.text = "Delay: ${delayMs}ms"
        }
        p.addView(row(minus, delayLabel, plus))
        return p
    }

    private fun rebuildKeys() {
        keysArea.removeAllViews()

        keysArea.addView(row(btn("FIRE (send selected)", 1f, "#2ECC71") { fire() }))

        if (numbersMode) {
            val rows = listOf("123", "456", "789")
            for (r in rows) {
                keysArea.addView(row(*r.map { c -> btn(c.toString()) { typeText(c.toString()) } }.toTypedArray()))
            }
            keysArea.addView(row(
                btn(".") { typeText(".") },
                btn("0") { typeText("0") },
                btn("DEL") { backspace() }
            ))
        } else {
            val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")
            for (r in rows) {
                keysArea.addView(row(*r.map { c -> btn(c.toString()) { typeText(c.toString()) } }.toTypedArray()))
            }
        }

        keysArea.addView(row(
            btn(if (numbersMode) "abc" else "123", 1.3f) { numbersMode = !numbersMode; rebuildKeys() },
            btn("Set", 1.3f, "#2ECC71") {
                panel.visibility = if (panel.visibility == View.GONE) View.VISIBLE else View.GONE
            },
            btn("space", 4f) { typeText(" ") },
            btn("DEL", 1.3f) { backspace() },
            btn("Send", 1.5f, "#3478F6") { sendAction() }
        ))
    }

    private fun typeText(t: String) {
        currentInputConnection?.commitText(t, 1)
    }

    private fun backspace() {
        currentInputConnection?.deleteSurroundingText(1, 0)
    }

    private fun sendAction() {
        val ic = currentInputConnection ?: return
        if (!ic.performEditorAction(EditorInfo.IME_ACTION_SEND)) {
            sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
        }
    }

    private fun randomNums(): String =
        (1..4).map { Random.nextInt(10) }.joinToString("")

    private fun randomAlpha(): String =
        (1..3).map { ('a'.code + Random.nextInt(26)).toChar() }.joinToString("")

    private fun fire() {
        val items = mutableListOf<String>()
        if (autoNums) items.add(randomNums())
        if (autoAlpha) items.add(randomAlpha())
        if (autoWords) items.add(words.random())

        items.forEachIndexed { i, text ->
            handler.postDelayed({
                val ic = currentInputConnection
                if (ic != null) {
                    ic.commitText(text, 1)
                    sendAction()
                }
            }, delayMs * (i + 1))
        }
    }
}
