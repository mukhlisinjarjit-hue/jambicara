package com.bantu.jambicara

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.text.TextUtils
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
        }

        val titleText = TextView(this).apply {
            text = "Jam Bicara"
            textSize = 28f
            gravity = Gravity.CENTER
        }

        statusText = TextView(this).apply {
            text = "Memeriksa status layanan..."
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 32, 0, 48)
        }

        val btnAccessibility = Button(this).apply {
            text = "1. Aktifkan Layanan Tombol Volume"
            textSize = 16f
            setPadding(32, 32, 32, 32)
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnTestVoice = Button(this).apply {
            text = "2. Tes Suara Sekarang"
            textSize = 16f
            setPadding(32, 32, 32, 32)
            setOnClickListener {
                speakCurrentTime()
            }
        }

        val spacer = TextView(this).apply { height = 32 }

        layout.addView(titleText)
        layout.addView(statusText)
        layout.addView(btnAccessibility)
        layout.addView(spacer)
        layout.addView(btnTestVoice)

        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        if (isAccessibilityEnabled()) {
            statusText.text = "STATUS: AKTIF\n\nTekan singkat tombol Volume Bawah kapan saja untuk mendengar jam."
        } else {
            statusText.text = "STATUS: BELUM AKTIF\n\nTekan tombol di bawah, cari 'Jam Bicara' di menu Aksesibilitas, lalu aktifkan."
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expectedService = "$packageName/${VolumeKeyService::class.java.canonicalName}"
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSplitter = TextUtils.SimpleStringSplitter(':')
        colonSplitter.setString(enabledServices)
        while (colonSplitter.hasNext()) {
            if (colonSplitter.next().equals(expectedService, ignoreCase = true)) {
                return true
            }
        }
        return false
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale("id", "ID")
        }
    }

    private fun speakCurrentTime() {
        val jam = SimpleDateFormat("HH", Locale.getDefault()).format(Date()).toInt()
        val menit = SimpleDateFormat("mm", Locale.getDefault()).format(Date()).toInt()
        val teks = if (menit == 0) {
            "Sekarang jam $jam tepat"
        } else {
            "Sekarang jam $jam lewat $menit menit"
        }
        tts?.speak(teks, TextToSpeech.QUEUE_FLUSH, null, "TEST_TIME")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
