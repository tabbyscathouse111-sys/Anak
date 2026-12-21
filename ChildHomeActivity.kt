package com.parentalcontrol.app.ui

import android.Manifest
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.parentalcontrol.app.admin.ParentalDeviceAdminReceiver
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.databinding.ActivityChildHomeBinding
import com.parentalcontrol.app.service.CommandReceiver
import com.parentalcontrol.app.service.LocationTrackingService

/**
 * Layar utama di HP anak. SELALU menampilkan banner "HP ini dipantau" dan tidak bisa
 * disembunyikan. Memandu anak/orang tua mengaktifkan tiap izin satu per satu, lalu
 * mulai mendengarkan perintah dari orang tua secara real-time.
 */
class ChildHomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChildHomeBinding

    private val locationPermLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestMultiplePermissions()
    ) { refreshStatus() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChildHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.txtNoticeTitle.text = getString(com.parentalcontrol.app.R.string.child_notice_title)
        binding.txtNoticeBody.text = getString(com.parentalcontrol.app.R.string.child_notice_body)

        binding.btnGrantLocation.setOnClickListener { requestLocationPermission() }
        binding.btnEnableAccessibility.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        binding.btnEnableDeviceAdmin.setOnClickListener { requestDeviceAdmin() }

        listenForCommands()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun requestLocationPermission() {
        val perms = mutableListOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        locationPermLauncher.launch(perms.toTypedArray())
    }

    private fun requestDeviceAdmin() {
        val admin = ComponentName(this, ParentalDeviceAdminReceiver::class.java)
        val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
            putExtra(
                android.app.admin.DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Diperlukan supaya orang tua bisa mengunci HP ini dari jarak jauh."
            )
        }
        startActivity(intent)
    }

    private fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun isAccessibilityEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServices.contains(packageName)
    }

    private fun isDeviceAdminActive(): Boolean {
        val dpm = getSystemService(DevicePolicyManager::class.java)
        val admin = ComponentName(this, ParentalDeviceAdminReceiver::class.java)
        return dpm.isAdminActive(admin)
    }

    private fun refreshStatus() {
        val locationOk = hasLocationPermission()
        val accessibilityOk = isAccessibilityEnabled()
        val adminOk = isDeviceAdminActive()

        binding.btnGrantLocation.isEnabled = !locationOk
        binding.btnEnableAccessibility.isEnabled = !accessibilityOk
        binding.btnEnableDeviceAdmin.isEnabled = !adminOk

        binding.txtStatus.text = buildString {
            append(if (locationOk) "✅ Lokasi aktif\n" else "⬜ Lokasi belum aktif\n")
            append(if (accessibilityOk) "✅ Pemblokiran aplikasi aktif\n" else "⬜ Pemblokiran aplikasi belum aktif\n")
            append(if (adminOk) "✅ Kunci jarak jauh aktif" else "⬜ Kunci jarak jauh belum aktif")
        }

        if (locationOk) {
            LocationTrackingService.start(this)
        }
    }

    private fun listenForCommands() {
        val familyCode = Prefs.familyCode(this) ?: return
        val childId = Prefs.deviceId(this) ?: return
        val repo = FamilyRepository(familyCode)
        repo.listenCommand(childId) { cmd ->
            if (cmd != null) CommandReceiver.handle(applicationContext, cmd)
        }
    }
}
