package com.example.miniball

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_result)
        val score = intent.getIntExtra("score", 0)
        val maxCombo = intent.getIntExtra("maxCombo", 0)
        val diff = intent.getIntExtra("difficulty", 1)
        val clicked = intent.getIntExtra("ballsClicked", 0)
        findViewById<TextView>(R.id.tvFinalScore).text = "⭐ Ваш счёт: $score"
        findViewById<TextView>(R.id.tvMaxCombo).text = "🔥 Максимальное комбо: x$maxCombo"
        findViewById<TextView>(R.id.tvStats).text = "🎯 Поймано шариков: $clicked"
        findViewById<TextView>(R.id.tvStars).text = when {
            score >= 500 -> "⭐⭐⭐"
            score >= 300 -> "⭐⭐"
            score >= 100 -> "⭐"
            else -> "💫"
        }
        val prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE)
        if (score > prefs.getInt("highScore", 0)) {
            findViewById<TextView>(R.id.tvNewRecord).visibility = View.VISIBLE
            prefs.edit().putInt("highScore", score).apply()
        }
        findViewById<Button>(R.id.btnRestart).setOnClickListener {
            startActivity(Intent(this, GameActivity::class.java).putExtra("difficulty", diff))
            finish()
        }
        findViewById<Button>(R.id.btnMenu).setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}