package com.parentalcontrol.app.service

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.parentalcontrol.app.admin.ParentalDeviceAdminReceiver
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.ui.LockScreenActivity

/**
 * Dipanggil saat HP anak menerima perintah baru dari Firestore (lewat listener yang berjalan
 * di ChildHomeActivity/foreground service). Setiap perintah yang diterima memicu notifikasi
 * lokal, supaya anak selalu tahu kapan orang tua mengunci/membuka/memblokir HP-nya.
 */
object CommandReceiver {

    fun handle(context: Context, command: Map<String, Any>) {
        val type = command["type"] as? String ?: return
        val familyCode = Prefs.familyCode(context) ?: return
        val childId = Prefs.deviceId(context) ?: return
        val repo = FamilyRepository(familyCode)

        when (type) {
            "LOCK" -> {
                val message = command["payload"] as? String
                lockDevice(context, message)
            }
            "UNLOCK" -> {
                // Layar kunci ditutup sendiri oleh pengguna/admin; di sini cukup tandai status.
            }
            "BLOCK_ALL" -> BlockState.update(context, blockAll = true)
            "UNBLOCK_ALL" -> BlockState.update(context, blockAll = false)
            "SET_WHITELIST" -> {
                @Suppress("UNCHECKED_CAST")
                val list = (command["payload"] as? List<String>)?.toSet() ?: emptySet()
                BlockState.update(context, whitelist = list)
            }
        }
        repo.ackCommand(childId)
    }

    private fun lockDevice(context: Context, customMessage: String?) {
        val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val admin = ComponentName(context, ParentalDeviceAdminReceiver::class.java)

        // Tampilkan dulu layar kunci kustom kita (yang mengucapkan pesan TTS),
        // baru kunci layar sistemnya.
        val intent = Intent(context, LockScreenActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            putExtra("message", customMessage)
        }
        context.startActivity(intent)

        if (dpm.isAdminActive(admin)) {
            dpm.lockNow()
        }
    }
}
