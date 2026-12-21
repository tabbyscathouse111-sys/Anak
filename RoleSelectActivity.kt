package com.parentalcontrol.app.ui

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.databinding.ActivityRoleSelectBinding

class RoleSelectActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kalau sudah pernah dipasangkan sebelumnya, langsung lanjut ke layar yang sesuai.
        if (Prefs.isPaired(this)) {
            val target = if (Prefs.role(this) == "parent") ParentDashboardActivity::class.java
            else ChildHomeActivity::class.java
            startActivity(Intent(this, target))
            finish()
            return
        }

        val binding = ActivityRoleSelectBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnParent.setOnClickListener {
            startActivity(Intent(this, PairingActivity::class.java).putExtra("role", "parent"))
        }
        binding.btnChild.setOnClickListener {
            startActivity(Intent(this, PairingActivity::class.java).putExtra("role", "child"))
        }
    }
}
