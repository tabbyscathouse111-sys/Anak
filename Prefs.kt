package com.parentalcontrol.app.data

import android.content.Context

/** Penyimpanan lokal sederhana: peran (orang tua/anak), kode keluarga, dan device id. */
object Prefs {
    private const val FILE = "parental_control_prefs"

    fun save(context: Context, familyCode: String, role: String, deviceId: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit()
            .putString("familyCode", familyCode)
            .putString("role", role)
            .putString("deviceId", deviceId)
            .apply()
    }

    fun familyCode(context: Context): String? =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("familyCode", null)

    fun role(context: Context): String? =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("role", null)

    fun deviceId(context: Context): String? =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString("deviceId", null)

    fun isPaired(context: Context): Boolean = familyCode(context) != null
}
