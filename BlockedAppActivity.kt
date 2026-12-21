package com.parentalcontrol.app.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.parentalcontrol.app.databinding.ActivityBlockedAppBinding

class BlockedAppActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val binding = ActivityBlockedAppBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.btnClose.setOnClickListener { finish() }
    }
}
