package com.parentalcontrol.app.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.databinding.ActivityPairingBinding
import java.util.UUID

/**
 * Pemasangan sederhana: orang tua membuat "kode keluarga" (mis. 6 digit) saat memasang
 * di HP-nya; anak memasukkan kode yang sama di HP-nya. Kode ini yang menjadi dokumen
 * bersama di Firestore (families/{kode}).
 */
class PairingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityPairingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val role = intent.getStringExtra("role") ?: "child"
        val deviceId = Settings.Secure.getString(contentResolver, Settings.Secure.ANDROID_ID)
            ?: UUID.randomUUID().toString()

        if (role == "parent") {
            // Orang tua: buat kode acak baru untuk keluarga ini.
            val code = (100000..999999).random().toString()
            binding.txtGeneratedCode.text = code
            binding.generatedCodeGroup.visibility = android.view.View.VISIBLE
            binding.inputGroup.visibility = android.view.View.GONE

            binding.btnContinue.setOnClickListener {
                Prefs.save(this, code, "parent", deviceId)
                startActivity(Intent(this, ParentDashboardActivity::class.java))
                finish()
            }
        } else {
            binding.generatedCodeGroup.visibility = android.view.View.GONE
            binding.inputGroup.visibility = android.view.View.VISIBLE

            binding.btnContinue.setOnClickListener {
                val code = binding.inputCode.text.toString().trim()
                if (code.length == 6) {
                    Prefs.save(this, code, "child", deviceId)
                    startActivity(Intent(this, ChildHomeActivity::class.java))
                    finish()
                } else {
                    binding.inputCode.error = "Kode harus 6 digit"
                }
            }
        }
    }
}
