package com.example.quizapp

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val nome = intent.getStringExtra("USER_NAME")
        val score = intent.getIntExtra("SCORE", 0)

        val tvResultado = findViewById<TextView>(R.id.tvResultado)
        val btnVoltar = findViewById<Button>(R.id.btnVoltar)

        val sharedPreferences = getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE)
        val recordeAtual = sharedPreferences.getInt("RECORD", 0)

        if (score > recordeAtual) {
            val editor = sharedPreferences.edit()
            editor.putInt("RECORD", score)
            editor.apply()
            tvResultado.text = "Parabéns $nome!\nNovo Recorde: $score pontos!"
        } else {
            tvResultado.text = "$nome, você fez $score pontos!\nRecorde atual: $recordeAtual"
        }

        btnVoltar.setOnClickListener {
            finish()
        }
    }
}