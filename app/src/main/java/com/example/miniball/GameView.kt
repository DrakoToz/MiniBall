package com.example.miniball

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView(context: Context, var difficulty: Int = 1) : View(context) {
    constructor(c: Context, a: AttributeSet?) : this(c, 1)

    private val balls = ArrayList<Ball>()
    private val particles = ArrayList<Particle>()
    private val stars = ArrayList<Star>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val random = Random.Default
    var onBallClickListener: ((Ball.Type) -> Unit)? = null
    private var shakeAmount = 0f
    private var flashAlpha = 0f
    private var flashColor = Color.WHITE

    init {
        for (i in 0 until 50) stars.add(Star.createRandom(1000, 2000))
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        super.onSizeChanged(w, h, ow, oh)
        if (balls.isEmpty()) spawnBall()
    }

    private fun spawnBall() {
        if (width == 0 || height == 0) return
        val r = 35 + random.nextInt(25)
        val x = (r + random.nextInt((width - 2 * r).coerceAtLeast(1))).toFloat()
        val y = (r + random.nextInt((height - 2 * r).coerceAtLeast(1))).toFloat()
        val sm = difficulty * 1.5f
        val vx = (random.nextFloat() - 0.5f) * sm * 2
        val vy = (random.nextFloat() - 0.5f) * sm * 2
        val type = when (val q = random.nextFloat()) {
            in 0f..0.55f -> Ball.Type.NORMAL
            in 0.55f..0.75f -> Ball.Type.GOLD
            in 0.75f..0.85f -> Ball.Type.BOMB
            in 0.85f..0.92f -> Ball.Type.ICE
            in 0.92f..0.97f -> Ball.Type.FIRE
            else -> Ball.Type.GHOST
        }
        balls.add(Ball(x, y, vx, vy, r, type))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        if (shakeAmount > 0) {
            canvas.translate((random.nextFloat() - 0.5f) * shakeAmount, (random.nextFloat() - 0.5f) * shakeAmount)
            shakeAmount *= 0.9f
            if (shakeAmount < 0.5f) shakeAmount = 0f
        }
        drawBg(canvas)
        for (s in stars) { s.update(height); s.draw(canvas, paint) }
        for (b in balls) if (b.isVisible) drawBall(canvas, b)
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            if (p.update()) p.draw(canvas, paint) else it.remove()
        }
        for (b in balls) b.update(width, height)
        balls.removeAll { !it.isVisible }
        if (balls.isEmpty()) spawnBall()
        if (flashAlpha > 0) {
            paint.color = flashColor
            paint.alpha = (flashAlpha * 100).toInt()
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
            flashAlpha -= 0.05f
        }
        canvas.restore()
        invalidate()
    }

    private fun drawBg(c: Canvas) {
        paint.shader = LinearGradient(0f, 0f, 0f, height.toFloat(),
            Color.rgb(15, 15, 40), Color.rgb(40, 20, 60), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
        paint.shader = null
    }

    private fun drawBall(c: Canvas, b: Ball) {
        c.save()
        c.translate(b.x, b.y)
        c.scale(b.scale, b.scale)
        c.rotate(b.rotation)
        paint.alpha = (b.alpha * 255).toInt()
        when (b.type) {
            Ball.Type.NORMAL -> norm(c, b)
            Ball.Type.GOLD -> gold(c, b)
            Ball.Type.BOMB -> bomb(c, b)
            Ball.Type.ICE -> ice(c, b)
            Ball.Type.FIRE -> fire(c, b)
            Ball.Type.GHOST -> ghost(c, b)
        }
        c.restore()
    }

    private fun glow(c: Canvas, b: Ball, ar: Int, rr: Int, gg: Int, bb: Int, mul: Float) {
        paint.shader = RadialGradient(0f, 0f, b.radius * mul,
            Color.argb(ar, rr, gg, bb), Color.TRANSPARENT, Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, b.radius * mul, paint)
    }

    private fun body(c: Canvas, b: Ball, c1: Int, c2: Int) {
        paint.shader = RadialGradient(-b.radius / 3f, -b.radius / 3f, b.radius.toFloat(),
            c1, c2, Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, b.radius.toFloat(), paint)
        paint.shader = null
    }

    private fun shine(c: Canvas, b: Ball, a: Int) {
        paint.color = Color.argb(a, 255, 255, 255)
        c.drawCircle(-b.radius / 3f, -b.radius / 3f, b.radius / 4f, paint)
    }

    private fun norm(c: Canvas, b: Ball) {
        glow(c, b, 80, 255, 100, 100, 1.3f)
        body(c, b, Color.rgb(255, 200, 200), Color.rgb(220, 50, 50))
        shine(c, b, 180)
    }

    private fun gold(c: Canvas, b: Ball) {
        glow(c, b, 100, 255, 215, 0, 1.5f)
        body(c, b, Color.rgb(255, 255, 200), Color.rgb(255, 180, 0))
        paint.color = Color.WHITE
        star(c, 0f, 0f, b.radius / 3f)
        shine(c, b, 200)
    }

    private fun bomb(c: Canvas, b: Ball) {
        glow(c, b, 100, 255, 50, 50, 1.4f)
        body(c, b, Color.rgb(100, 100, 100), Color.rgb(20, 20, 20))
        paint.color = Color.rgb(150, 100, 50)
        paint.strokeWidth = 4f
        c.drawLine(0f, -b.radius.toFloat(), b.radius / 2f, -b.radius * 1.3f, paint)
        paint.color = Color.rgb(255, 200, 50)
        c.drawCircle(b.radius / 2f, -b.radius * 1.3f, 4f, paint)
        paint.color = Color.rgb(200, 200, 200)
        paint.strokeWidth = 3f
        val s = b.radius / 3f
        c.drawLine(-s, -s, s, s, paint)
        c.drawLine(-s, s, s, -s, paint)
    }

    private fun ice(c: Canvas, b: Ball) {
        glow(c, b, 80, 100, 200, 255, 1.4f)
        body(c, b, Color.rgb(220, 240, 255), Color.rgb(50, 150, 220))
        paint.color = Color.argb(150, 255, 255, 255)
        paint.strokeWidth = 2f
        for (i in 0 until 6) {
            val a = Math.PI * 2 * i / 6
            c.drawLine(0f, 0f,
                (Math.cos(a) * b.radius * 0.5).toFloat(),
                (Math.sin(a) * b.radius * 0.5).toFloat(), paint)
        }
        shine(c, b, 200)
    }

    private fun fire(c: Canvas, b: Ball) {
        glow(c, b, 120, 255, 100, 0, 1.6f)
        paint.shader = RadialGradient(0f, 0f, b.radius.toFloat(),
            Color.rgb(255, 255, 100), Color.rgb(255, 100, 0), Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, b.radius.toFloat(), paint)
        paint.shader = null
        paint.color = Color.argb(180, 255, 200, 50)
        for (i in 0 until 8) {
            val a = Math.PI * 2 * i / 8 + System.currentTimeMillis() / 500.0
            c.drawCircle(
                (Math.cos(a) * b.radius * 0.7).toFloat(),
                (Math.sin(a) * b.radius * 0.7).toFloat(),
                b.radius / 5f, paint)
        }
    }

    private fun ghost(c: Canvas, b: Ball) {
        glow(c, b, (100 * b.alpha).toInt(), 200, 100, 255, 1.5f)
        paint.shader = RadialGradient(0f, 0f, b.radius.toFloat(),
            Color.argb((200 * b.alpha).toInt(), 220, 180, 255),
            Color.argb((100 * b.alpha).toInt(), 100, 50, 150), Shader.TileMode.CLAMP)
        c.drawCircle(0f, 0f, b.radius.toFloat(), paint)
        paint.shader = null
        paint.color = Color.argb((255 * b.alpha).toInt(), 255, 255, 255)
        c.drawCircle(-b.radius / 3f, -b.radius / 6f, b.radius / 6f, paint)
        c.drawCircle(b.radius / 3f, -b.radius / 6f, b.radius / 6f, paint)
        paint.color = Color.argb((255 * b.alpha).toInt(), 0, 0, 0)
        c.drawCircle(-b.radius / 3f, -b.radius / 6f, b.radius / 10f, paint)
        c.drawCircle(b.radius / 3f, -b.radius / 6f, b.radius / 10f, paint)
    }

    private fun star(c: Canvas, x: Float, y: Float, sz: Float) {
        paint.color = Color.WHITE
        val p = Path()
        for (i in 0 until 10) {
            val a = Math.PI / 2 + Math.PI * 2 * i / 10
            val r = if (i % 2 == 0) sz else sz / 2
            val px = (x + Math.cos(a) * r).toFloat()
            val py = (y - Math.sin(a) * r).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        c.drawPath(p, paint)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.action == MotionEvent.ACTION_DOWN) {
            for (i in balls.indices.reversed()) {
                val b = balls[i]
                if (b.isVisible && b.contains(e.x, e.y)) {
                    b.isVisible = false
                    val pc = when (b.type) {
                        Ball.Type.NORMAL -> Color.rgb(255, 100, 100)
                        Ball.Type.GOLD -> Color.rgb(255, 215, 0)
                        Ball.Type.BOMB -> Color.rgb(255, 50, 50)
                        Ball.Type.ICE -> Color.rgb(100, 200, 255)
                        Ball.Type.FIRE -> Color.rgb(255, 150, 0)
                        Ball.Type.GHOST -> Color.rgb(200, 150, 255)
                    }
                    particles.addAll(Particle.createExplosion(b.x, b.y, pc, 25))
                    when (b.type) {
                        Ball.Type.BOMB -> { shakeAmount = 20f; flashColor = Color.RED; flashAlpha = 1f }
                        Ball.Type.GOLD -> { flashColor = Color.YELLOW; flashAlpha = 0.7f }
                        Ball.Type.FIRE -> { flashColor = Color.rgb(255, 100, 0); flashAlpha = 0.5f }
                        else -> {}
                    }
                    onBallClickListener?.invoke(b.type)
                    break
                }
            }
            return true
        }
        return super.onTouchEvent(e)
    }
}