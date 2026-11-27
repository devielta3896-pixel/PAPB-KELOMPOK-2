package com.ormawasmart.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View

/** Diagram donat sederhana (tanpa library) untuk ringkasan status kegiatan. */
class DonutView @JvmOverloads constructor(ctx: Context, attrs: AttributeSet? = null) : View(ctx, attrs) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.BUTT }
    private val rect = RectF()
    private var data: List<Pair<Float, Int>> = emptyList()
    private val trackColor = 0xFFE7E9F1.toInt()

    fun setData(values: List<Pair<Float, Int>>) {
        data = values.filter { it.first > 0f }
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        val stroke = width * 0.17f
        paint.strokeWidth = stroke
        val pad = stroke / 2f + 2f
        rect.set(pad, pad, width - pad, height - pad)
        val total = data.sumOf { it.first.toDouble() }.toFloat()
        if (total <= 0f) {
            paint.color = trackColor
            canvas.drawArc(rect, 0f, 360f, false, paint)
            return
        }
        var start = -90f
        val gap = if (data.size > 1) 2f else 0f
        data.forEach { (v, color) ->
            val sweep = v / total * 360f
            paint.color = color
            canvas.drawArc(rect, start, (sweep - gap).coerceAtLeast(0.5f), false, paint)
            start += sweep
        }
    }
}
