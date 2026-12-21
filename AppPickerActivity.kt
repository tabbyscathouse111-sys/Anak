package com.parentalcontrol.app.ui

import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.databinding.ActivityAppPickerBinding

/**
 * Orang tua memilih aplikasi mana yang BOLEH dibuka anak saat mode "blokir semua" aktif.
 * Daftar ini dikirim ke Firestore sebagai whitelist, lalu dipakai AppBlockerAccessibilityService
 * di HP anak.
 */
class AppPickerActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityAppPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pm = packageManager
        val apps = pm.getInstalledApplications(0)
            .filter { it.flags and ApplicationInfo.FLAG_SYSTEM == 0 }
            .sortedBy { pm.getApplicationLabel(it).toString() }

        val labels = apps.map { pm.getApplicationLabel(it).toString() }
        val checked = BooleanArray(apps.size)

        binding.listApps.adapter = ArrayAdapter(
            this, android.R.layout.simple_list_item_multiple_choice, labels
        )
        binding.listApps.choiceMode = android.widget.ListView.CHOICE_MODE_MULTIPLE

        binding.btnSave.setOnClickListener {
            val familyCode = Prefs.familyCode(this) ?: return@setOnClickListener
            val childId = Prefs.deviceId(this) ?: return@setOnClickListener
            val selected = apps.indices
                .filter { binding.listApps.isItemChecked(it) }
                .map { apps[it].packageName }

            FamilyRepository(familyCode).setWhitelist(childId, selected)
            finish()
        }
    }
}
