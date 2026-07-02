package com.example.quizapp

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.CountDownTimer
import android.os.IBinder

class TimerService : Service() {

    private val binder = LocalBinder()
    private var timeLeft: Long = 30
    var onTickCallback: ((Long) -> Unit)? = null
    var onFinishCallback: (() -> Unit)? = null
    private var timer: CountDownTimer? = null

    inner class LocalBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    override fun onBind(intent: Intent?): IBinder {
        startTimer()
        return binder
    }

    private fun startTimer() {
        timer = object : CountDownTimer(30000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = millisUntilFinished / 1000
                onTickCallback?.invoke(timeLeft)
            }

            override fun onFinish() {
                onFinishCallback?.invoke()
            }
        }.start()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }
}