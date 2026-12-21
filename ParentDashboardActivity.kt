package com.parentalcontrol.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.databinding.ActivityParentDashboardBinding

class ParentDashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityParentDashboardBinding
    private lateinit var repo: FamilyRepository
    private var childDeviceId: String = ""
    private var isLocked = false
    private var isBlockingAll = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityParentDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val familyCode = Prefs.familyCode(this) ?: return
        repo = FamilyRepository(familyCode)
        // NOTE: untuk versi dengan banyak anak, childDeviceId perlu dipilih dari daftar.
        // Untuk 1 anak, simpan childDeviceId di Firestore saat anak melakukan pairing,
        // lalu baca di sini (disederhanakan: memakai familyCode sbg lookup).
        childDeviceId = Prefs.deviceId(this) ?: ""

        binding.btnLock.setOnClickListener {
            if (!isLocked) {
                repo.sendCommand(childDeviceId, "LOCK", getString(com.parentalcontrol.app.R.string.lock_default_message))
            } else {
                repo.sendCommand(childDeviceId, "UNLOCK")
            }
        }

        binding.btnBlockAll.setOnClickListener {
            if (!isBlockingAll) repo.sendCommand(childDeviceId, "BLOCK_ALL")
            else repo.sendCommand(childDeviceId, "UNBLOCK_ALL")
        }

        binding.btnManageWhitelist.setOnClickListener {
            startActivity(Intent(this, AppPickerActivity::class.java))
        }

        binding.btnOpenMap.setOnClickListener {
            val lat = binding.txtLocation.tag as? Double ?: return@setOnClickListener
            val lng = (binding.txtLocation.tag2 as? Double) ?: return@setOnClickListener
            val uri = Uri.parse("geo:$lat,$lng?q=$lat,$lng")
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        }

        repo.listenLocation(childDeviceId) { location ->
            if (location != null) {
                val lat = location["lat"] as? Double ?: 0.0
                val lng = location["lng"] as? Double ?: 0.0
                val ts = location["timestampMillis"] as? Long ?: 0L
                binding.txtLocation.text = "Lokasi terakhir:\n$lat, $lng"
                binding.txtLocation.tag = lat
                binding.txtLocation.tag2 = lng
                binding.txtLastUpdate.text = "Diperbarui: ${java.text.DateFormat.getTimeInstance().format(java.util.Date(ts))}"
            }
        }
    }

    private var android.widget.TextView.tag2: Any?
        get() = (this.getTag(com.parentalcontrol.app.R.id.tag_lng))
        set(value) = this.setTag(com.parentalcontrol.app.R.id.tag_lng, value)
}
