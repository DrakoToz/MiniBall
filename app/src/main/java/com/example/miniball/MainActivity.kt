package com.example.miniball

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        setContentView(R.layout.activity_main)
        val prefs = getSharedPreferences("GamePrefs", MODE_PRIVATE)
        findViewById<TextView>(R.id.tvHighScore).text = "🏆 Рекорд: ${prefs.getInt("highScore", 0)}"
        findViewById<Button>(R.id.btnEasy).setOnClickListener { start(1) }
        findViewById<Button>(R.id.btnMedium).setOnClickListener { start(2) }
        findViewById<Button>(R.id.btnHard).setOnClickListener { start(3) }
    }

    private fun start(d: Int) {
        startActivity(Intent(this, GameActivity::class.java).putExtra("difficulty", d))
    }
}