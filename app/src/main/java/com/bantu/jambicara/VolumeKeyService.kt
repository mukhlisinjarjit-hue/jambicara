package com.bantu.jambicara

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class VolumeKeyService : AccessibilityService(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private var isLongPress = false
    private val handler = Handler(Looper.getMainLooper())

    private val longPressRunnable = Runnable {
        isLongPress = true
        val audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        audioManager.adjustStreamVolume(
            AudioManager.STREAM_MUSIC,
            AudioManager.ADJUST_LOWER,
            AudioManager.FLAG_SHOW_UI
        )
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        tts = TextToSpeech(this, this)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("id", "ID"))
            isTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                    result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) {
                        isLongPress = false
                        handler.postDelayed(longPressRunnable, 500)
                    }
                    return true
                }
                KeyEvent.ACTION_UP -> {
                    handler.removeCallbacks(longPressRunnable)
                    if (!isLongPress) {
                        vibrateShort()
                        announceTime()
                    }
                    return true
                }
            }
        }
        return super.onKeyEvent(event)
    }

    private fun announceTime() {
        if (!isTtsReady) return

        val now = Date()
        val jam = SimpleDateFormat("HH", Locale.getDefault()).format(now).toInt()
        val menit = SimpleDateFormat("mm", Locale.getDefault()).format(now).toInt()

        val kalimat = when {
            menit == 0 -> "Sekarang jam $jam tepat"
            else -> "Sekarang jam $jam lewat $menit menit"
        }

        tts?.speak(kalimat, TextToSpeech.QUEUE_FLUSH, null, "ANNOUNCE_TIME")
    }

    private fun vibrateShort() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(60, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(60)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {
        tts?.stop()
    }

    override fun onDestroy() {
        handler.removeCallbacks(longPressRunnable)
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
