package com.example.miniball

import android.graphics.Canvas
import android.graphics.Paint
import kotlin.random.Random

class Particle(
    var x: Float, var y: Float,
    var vx: Float, var vy: Float,
    var radius: Float, var color: Int,
    var life: Float = 1f
) {
    fun update(): Boolean {
        x += vx
        y += vy
        vy += 0.5f
        life -= 0.02f
        radius *= 0.98f
        return life > 0
    }

    fun draw(c: Canvas, p: Paint) {
        p.color = color
        p.alpha = (life * 255).toInt()
        c.drawCircle(x, y, radius, p)
    }

    companion object {
        fun createExplosion(x: Float, y: Float, color: Int, n: Int = 25): List<Particle> {
            val list = mutableListOf<Particle>()
            for (i in 0 until n) {
                val a = (Math.PI * 2 * i / n).toFloat()
                val s = 3f + Random.nextFloat() * 5f
                list.add(Particle(
                    x, y,
                    Math.cos(a.toDouble()).toFloat() * s,
                    Math.sin(a.toDouble()).toFloat() * s,
                    3f + Random.nextFloat() * 4f,
                    color
                ))
            }
            return list
        }
    }
}