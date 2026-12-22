package com.example.miniball

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.random.Random

class Star(
    var x: Float, var y: Float,
    var radius: Float, var alpha: Float = 1f,
    var speed: Float = 0.02f + Random.nextFloat() * 0.03f
) {
    fun update(h: Int) {
        alpha += speed
        if (alpha > 1f || alpha < 0.2f) speed = -speed
    }

    fun draw(c: Canvas, p: Paint) {
        p.color = Color.WHITE
        p.alpha = (alpha * 255).toInt()
        c.drawCircle(x, y, radius, p)
    }

    companion object {
        fun createRandom(w: Int, h: Int) = Star(
            Random.nextFloat() * w,
            Random.nextFloat() * h,
            1f + Random.nextFloat() * 2f
        )
    }
}