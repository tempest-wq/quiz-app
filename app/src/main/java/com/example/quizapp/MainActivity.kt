package com.example.quizapp

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNome = findViewById<EditText>(R.id.etNome)
        val btnIniciar = findViewById<Button>(R.id.btnIniciar)
        val tvRecorde = findViewById<TextView>(R.id.tvRecorde)

        val sharedPreferences = getSharedPreferences("QuizPrefs", Context.MODE_PRIVATE)
        val maiorPontuacao = sharedPreferences.getInt("RECORD", 0)
        tvRecorde.text = "Maior Pontuação: $maiorPontuacao"

        btnIniciar.setOnClickListener {
            val nomeUsuario = etNome.text.toString()
            if (nomeUsuario.isNotEmpty()) {
                val intent = Intent(this, QuizActivity::class.java)
                intent.putExtra("USER_NAME", nomeUsuario)
                startActivity(intent)
            }
        }
    }
}