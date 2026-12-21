package com.parentalcontrol.app.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.ui.BlockedAppActivity

/**
 * Mendeteksi aplikasi apa yang baru dibuka di layar depan (foreground).
 * Kalau blockAllApps menyala dan paket itu TIDAK ada di whitelist (atau whitelist kosong),
 * atau paket itu ada di daftar blokir manual, layar BlockedAppActivity ditampilkan
 * dan pengguna diarahkan kembali ke Home.
 *
 * Aplikasi sendiri (com.parentalcontrol.app) dan aplikasi sistem inti (launcher, dialer,
 * settings) selalu diizinkan supaya HP tetap bisa dipakai menelepon & mengatur dasar.
 */
class AppBlockerAccessibilityService : AccessibilityService() {

    private val alwaysAllowed = setOf(
        packageNameSelf(),
        "com.android.systemui",
        "android"
    )

    private fun packageNameSelf() = applicationContext.packageName

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg in alwaysAllowed) return

        val status = BlockState.current(this) ?: return
        val blockAll = status.blockAllApps
        val whitelist = status.whitelist
        val isAllowed = if (blockAll) whitelist.contains(pkg) else !status.manualBlockList.contains(pkg)

        if (!isAllowed) {
            val intent = Intent(this, BlockedAppActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                putExtra("blockedPackage", pkg)
            }
            startActivity(intent)
            performGlobalAction(GLOBAL_ACTION_HOME)
        }
    }

    override fun onInterrupt() {}
}

/**
 * Cache status blokir di lokal (diperbarui oleh CommandReceiver saat ada perintah baru dari
 * Firestore), supaya AccessibilityService tidak perlu memanggil jaringan tiap kali ganti app.
 */
data class BlockStatus(
    val blockAllApps: Boolean,
    val whitelist: Set<String>,
    val manualBlockList: Set<String>
)

object BlockState {
    private const val FILE = "block_state"

    fun current(context: android.content.Context): BlockStatus? {
        val prefs = context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE)
        val blockAll = prefs.getBoolean("blockAll", false)
        val whitelist = prefs.getStringSet("whitelist", emptySet()) ?: emptySet()
        val manual = prefs.getStringSet("manualBlock", emptySet()) ?: emptySet()
        return BlockStatus(blockAll, whitelist, manual)
    }

    fun update(context: android.content.Context, blockAll: Boolean? = null,
               whitelist: Set<String>? = null, manualBlock: Set<String>? = null) {
        val prefs = context.getSharedPreferences(FILE, android.content.Context.MODE_PRIVATE).edit()
        blockAll?.let { prefs.putBoolean("blockAll", it) }
        whitelist?.let { prefs.putStringSet("whitelist", it) }
        manualBlock?.let { prefs.putStringSet("manualBlock", it) }
        prefs.apply()
    }
}
