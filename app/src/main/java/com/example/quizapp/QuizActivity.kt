package com.example.quizapp

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class QuizActivity : AppCompatActivity() {

    private var nomeUsuario: String? = null
    private var pontuacao = 0
    private var perguntaAtual = 0

    private val perguntas = listOf("Kotlin é baseada em qual ecossistema?", "Qual componente roda sem interface visual?", "O que a barata diz que tem?")
    private val alternativas = listOf(listOf("JS", "JVM", "Python"), listOf("Activity", "Service", "Intent"), listOf("10 saias de filó", "4 saias de filó", "7 saias de filó"))
    private val respostasCorretas = listOf(1, 1, 2)

    private lateinit var tvPergunta: TextView
    private lateinit var tvTimer: TextView
    private lateinit var btnOpt1: Button
    private lateinit var btnOpt2: Button
    private lateinit var btnOpt3: Button

    private var timerService: TimerService? = null
    private var isBound = false

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as TimerService.LocalBinder
            timerService = binder.getService()
            isBound = true

            timerService?.onTickCallback = { tempoRestante ->
                runOnUiThread { tvTimer.text = "Tempo: $tempoRestante s" }
            }
            timerService?.onFinishCallback = {
                runOnUiThread { finalizarQuiz() }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quiz)

        nomeUsuario = intent.getStringExtra("USER_NAME")

        tvPergunta = findViewById(R.id.tvPergunta)
        tvTimer = findViewById(R.id.tvTimer)
        btnOpt1 = findViewById(R.id.btnOpt1)
        btnOpt2 = findViewById(R.id.btnOpt2)
        btnOpt3 = findViewById(R.id.btnOpt3)

        exibirPergunta()

        val cliqueResposta = { opcaoSelecionada: Int ->
            if (opcaoSelecionada == respostasCorretas[perguntaAtual]) {
                pontuacao++
            }
            perguntaAtual++
            if (perguntaAtual < perguntas.size) {
                exibirPergunta()
            } else {
                finalizarQuiz()
            }
        }

        btnOpt1.setOnClickListener { cliqueResposta(0) }
        btnOpt2.setOnClickListener { cliqueResposta(1) }
        btnOpt3.setOnClickListener { cliqueResposta(2) }

        val intentService = Intent(this, TimerService::class.java)
        startService(intentService)
        bindService(intentService, serviceConnection, Context.BIND_AUTO_CREATE)
    }

    private fun exibirPergunta() {
        tvPergunta.text = perguntas[perguntaAtual]
        btnOpt1.text = alternativas[perguntaAtual][0]
        btnOpt2.text = alternativas[perguntaAtual][1]
        btnOpt3.text = alternativas[perguntaAtual][2]
    }

    private fun finalizarQuiz() {
        if (isBound) {
            unbindService(serviceConnection)
            isBound = false
        }
        val intentResult = Intent(this, ResultActivity::class.java)
        intentResult.putExtra("USER_NAME", nomeUsuario)
        intentResult.putExtra("SCORE", pontuacao)
        startActivity(intentResult)
        finish()
    }

    override fun onDestroy() {
        if (isBound) unbindService(serviceConnection)
        super.onDestroy()
    }
}