package com.example.miniball

class Ball(
    var x: Float, var y: Float,
    var velocityX: Float, var velocityY: Float,
    var radius: Int, var type: Type,
    var isVisible: Boolean = true,
    var scale: Float = 0.1f, var alpha: Float = 1f, var rotation: Float = 0f
) {
    enum class Type { NORMAL, GOLD, BOMB, ICE, FIRE, GHOST }

    fun update(w: Int, h: Int) {
        x += velocityX
        y += velocityY
        rotation += 2f
        if (scale < 1f) {
            scale += 0.1f
            if (scale > 1f) scale = 1f
        }
        if (type == Type.GHOST) {
            alpha = 0.5f + 0.3f * kotlin.math.sin(System.currentTimeMillis() / 200f).toFloat()
        }
        if (x - radius < 0 || x + radius > w) velocityX = -velocityX
        if (y - radius < 0 || y + radius > h) velocityY = -velocityY
    }

    fun contains(tx: Float, ty: Float): Boolean {
        val dx = x - tx
        val dy = y - ty
        return Math.sqrt((dx * dx + dy * dy).toDouble()) <= radius
    }
}