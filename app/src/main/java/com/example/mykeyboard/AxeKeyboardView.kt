package com.example.mykeyboard

import android.content.Context
import android.graphics.*
import android.view.MotionEvent
import android.view.View

class AxeKeyboardView(context: Context, private val onKey: (String) -> Unit) : View(context) {
    private class Key(val label: String, val rect: RectF)
    private class Drop(val ch: String, val x: Float, var y: Float, var vy: Float, var rot: Float, val vr: Float)

    private val d = resources.displayMetrics.density
    private val keys = mutableListOf<Key>()
    private val drops = mutableListOf<Drop>()
    private val rows = listOf("qwertyuiop", "asdfghjkl", "zxcvbnm")

    private val bg = Paint().apply { color = 0xFF121212.toInt() }
    private val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF2B2B2B.toInt() }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE; textAlign = Paint.Align.CENTER; textSize = 20 * d
    }
    private val dropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF5722.toInt(); textAlign = Paint.Align.CENTER
        textSize = 34 * d; isFakeBoldText = true
    }

    override fun onMeasure(w: Int, h: Int) {
        setMeasuredDimension(MeasureSpec.getSize(w), (250 * d).toInt())
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        keys.clear()
        val gap = 4 * d
        val rowH = 52 * d
        val keyW = (w - gap * 11) / 10
        rows.forEachIndexed { i, row ->
            val total = row.length * keyW + (row.length + 1) * gap
            var x = (w - total) / 2 + gap
            val y = gap + i * (rowH + gap)
            row.forEach { c ->
                keys.add(Key(c.toString(), RectF(x, y, x + keyW, y + rowH)))
                x += keyW + gap
            }
        }
        val y = gap + 3 * (rowH + gap)
        val u = w - gap * 4
        keys.add(Key("⌫", RectF(gap, y, gap + u * 0.2f, y + rowH)))
        keys.add(Key("SPACE", RectF(gap * 2 + u * 0.2f, y, gap * 2 + u * 0.8f, y + rowH)))
        keys.add(Key("⏎", RectF(gap * 3 + u * 0.8f, y, w - gap, y + rowH)))
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN || e.actionMasked == MotionEvent.ACTION_POINTER_DOWN) {
            val i = e.actionIndex
            val k = keys.firstOrNull { it.rect.contains(e.getX(i), e.getY(i)) } ?: return true
            performHapticFeedback(android.view.HapticFeedbackConstants.KEYBOARD_TAP)
            onKey(k.label)
            if (k.label.length == 1 && k.label[0].isLetter()) {
                drops.add(Drop(k.label.uppercase(), k.rect.centerX(), k.rect.centerY(), 0f, 0f, (-8..8).random().toFloat()))
                postInvalidateOnAnimation()
            }
        }
        return true
    }

    override fun onDraw(c: Canvas) {
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)
        for (k in keys) {
            c.drawRoundRect(k.rect, 8 * d, 8 * d, keyPaint)
            c.drawText(k.label, k.rect.centerX(), k.rect.centerY() + 7 * d, textPaint)
        }
        val it = drops.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.vy += 1.2f * d
            p.y += p.vy
            p.rot += p.vr
            c.save()
            c.rotate(p.rot, p.x, p.y)
            c.drawText(p.ch, p.x, p.y, dropPaint)
            c.restore()
            if (p.y > height + 40 * d) it.remove()
        }
        if (drops.isNotEmpty()) postInvalidateOnAnimation()
    }
}
