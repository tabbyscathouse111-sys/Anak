package com.parentalcontrol.app.ui

import android.os.Build
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.R
import com.parentalcontrol.app.databinding.ActivityLockScreenBinding
import java.util.Locale

/**
 * Layar kunci kustom. Tampil full-screen di atas apa pun (termasuk di atas lockscreen
 * sistem) dan langsung mengucapkan pesan yang dikirim orang tua lewat Text-to-Speech,
 * sebelum HP benar-benar dikunci oleh Device Admin.
 */
class LockScreenActivity : AppCompatActivity() {

    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityLockScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val message = intent.getStringExtra("message")
            ?: getString(R.string.lock_default_message)

        binding.txtMessage.text = message

        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("id", "ID")
                speak(message)
            }
        }

        binding.btnOk.setOnClickListener { finish() }
    }

    private fun speak(message: String) {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}
            override fun onDone(utteranceId: String?) {}
            override fun onError(utteranceId: String?) {}
        })
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "lock_message")
        } else {
            @Suppress("DEPRECATION")
            tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onBackPressed() {
        // Sengaja tidak memanggil super: anak tidak bisa menutup layar kunci dengan tombol back.
    }
}
