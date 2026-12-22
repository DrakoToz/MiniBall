package com.example.miniball

import android.content.Intent
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {
    private lateinit var gameView: GameView
    private lateinit var tvScore: TextView
    private lateinit var tvTime: TextView
    private lateinit var tvCombo: TextView
    private lateinit var tvLevel: TextView
    private var score = 0
    private var combo = 0
    private var maxCombo = 0
    private var difficulty = 1
    private var ballsClicked = 0
    private var tone: ToneGenerator? = null
    private var timer: CountDownTimer? = null

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_game)
        difficulty = intent.getIntExtra("difficulty", 1)
        gameView = GameView(this, difficulty)
        findViewById<FrameLayout>(R.id.gameContainer).addView(gameView)
        tvScore = findViewById(R.id.tvScore)
        tvTime = findViewById(R.id.tvTime)
        tvCombo = findViewById(R.id.tvCombo)
        tvLevel = findViewById(R.id.tvLevel)
        tone = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
        tvLevel.text = "Уровень: " + when (difficulty) {
            1 -> "Лёгкий"
            2 -> "Средний"
            else -> "Сложный"
        }
        gameView.onBallClickListener = { handle(it) }
        timer = object : CountDownTimer(45000, 1000) {
            override fun onTick(m: Long) { tvTime.text = "⏱ ${m / 1000}с" }
            override fun onFinish() { end() }
        }.start()
        update()
    }

    private fun handle(t: Ball.Type) {
        ballsClicked++
        when (t) {
            Ball.Type.NORMAL -> { score += 10; combo++; tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 80) }
            Ball.Type.GOLD -> { score += 50; combo++; tone?.startTone(ToneGenerator.TONE_PROP_ACK, 150) }
            Ball.Type.BOMB -> { score = maxOf(0, score - 30); combo = 0; tone?.startTone(ToneGenerator.TONE_PROP_NACK, 300) }
            Ball.Type.ICE -> { score += 20; combo++; tone?.startTone(ToneGenerator.TONE_PROP_BEEP2, 100) }
            Ball.Type.FIRE -> { score += 30; combo += 2; tone?.startTone(ToneGenerator.TONE_PROP_BEEP, 120) }
            Ball.Type.GHOST -> { score += 40; combo++; tone?.startTone(ToneGenerator.TONE_PROP_PROMPT, 100) }
        }
        if (combo > maxCombo) maxCombo = combo
        if (combo > 0 && combo % 5 == 0) {
            score += combo * 3
            tone?.startTone(ToneGenerator.TONE_DTMF_1, 200)
        }
        update()
    }

    private fun update() {
        tvScore.text = "⭐ $score"
        if (combo > 1) {
            tvCombo.text = "🔥 Комбо x$combo"
            tvCombo.visibility = View.VISIBLE
        } else {
            tvCombo.visibility = View.GONE
        }
    }

    private fun end() {
        timer?.cancel()
        startActivity(Intent(this, ResultActivity::class.java)
            .putExtra("score", score)
            .putExtra("maxCombo", maxCombo)
            .putExtra("difficulty", difficulty)
            .putExtra("ballsClicked", ballsClicked))
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
        tone?.release()
    }
}