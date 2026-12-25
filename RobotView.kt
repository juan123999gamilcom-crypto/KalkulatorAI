package com.example.kalkulatorai

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.View

class RobotView(context: Context) : View(context) {

    private var floatOffset = 0f

    private val blue = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#38BDF8") }
    private val sky = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0EA5E9") }
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0369A1"); style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val dark = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") }
    private val mouth = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A"); style = Paint.Style.STROKE; strokeWidth = 3f
        strokeCap = Paint.Cap.ROUND
    }
    private val antenna = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8"); style = Paint.Style.STROKE; strokeWidth = 3f
    }
    private val red = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F43F5E") }
    private val yellow = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FDE047") }

    init {
        ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2400
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            addUpdateListener {
                floatOffset = (it.animatedValue as Float) * 12f * resources.displayMetrics.density
                invalidate()
            }
            start()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val d = resources.displayMetrics.density
        setMeasuredDimension((100 * d).toInt(), (120 * d).toInt())
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = width / 100f
        canvas.save()
        canvas.translate(0f, -floatOffset)
        canvas.scale(s, s)

        canvas.drawLine(50f, 8f, 50f, 22f, antenna)
        canvas.drawCircle(50f, 6f, 5f, red)

        val head = RectF(18f, 22f, 82f, 72f)
        canvas.drawRoundRect(head, 14f, 14f, blue)
        canvas.drawRoundRect(head, 14f, 14f, outline)

        canvas.drawRoundRect(RectF(32f, 36f, 44f, 50f), 3f, 3f, dark)
        canvas.drawRoundRect(RectF(56f, 36f, 68f, 50f), 3f, 3f, dark)

        val smile = Path().apply {
            moveTo(38f, 56f)
            quadTo(50f, 64f, 62f, 56f)
        }
        canvas.drawPath(smile, mouth)

        val body = RectF(28f, 76f, 72f, 108f)
        canvas.drawRoundRect(body, 8f, 8f, sky)
        canvas.drawRoundRect(body, 8f, 8f, outline)
        canvas.drawCircle(50f, 92f, 5f, yellow)

        canvas.drawRoundRect(RectF(8f, 80f, 22f, 90f), 5f, 5f, sky)
        canvas.drawRoundRect(RectF(78f, 80f, 92f, 90f), 5f, 5f, sky)

        canvas.restore()
    }
}
