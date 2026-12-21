package com.parentalcontrol.app.admin

import android.app.admin.DeviceAdminReceiver
import android.content.Context
import android.content.Intent

class ParentalDeviceAdminReceiver : DeviceAdminReceiver() {
    override fun onEnabled(context: Context, intent: Intent) {
        super.onEnabled(context, intent)
    }
}
