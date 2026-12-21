package com.parentalcontrol.app.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import com.parentalcontrol.app.R
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs
import com.parentalcontrol.app.ui.ChildHomeActivity

/**
 * Service ini SELALU menampilkan notifikasi permanen ("Lokasi sedang dibagikan ke orang tua")
 * selama aktif. Ini bukan bisa dimatikan diam-diam — notifikasi wajib ada selama foreground
 * service berjalan (aturan Android), dan memang itu tujuannya: transparansi ke anak.
 */
class LocationTrackingService : Service() {

    private lateinit var fusedClient: FusedLocationProviderClient
    private lateinit var callback: LocationCallback
    private var repo: FamilyRepository? = null
    private var childDeviceId: String? = null

    companion object {
        const val CHANNEL_ID = "location_sharing_channel"
        const val NOTIF_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, LocationTrackingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent)
            else context.startService(intent)
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, LocationTrackingService::class.java))
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedClient = LocationServices.getFusedLocationProviderClient(this)
        val familyCode = Prefs.familyCode(this)
        childDeviceId = Prefs.deviceId(this)
        if (familyCode != null) repo = FamilyRepository(familyCode)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createChannel()
        startForeground(NOTIF_ID, buildNotification(), foregroundServiceType())
        beginLocationUpdates()
        return START_STICKY
    }

    private fun foregroundServiceType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION else 0

    private fun buildNotification(): Notification {
        val openApp = PendingIntent.getActivity(
            this, 0, Intent(this, ChildHomeActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_location)
            .setContentTitle(getString(R.string.notif_location_title))
            .setContentText(getString(R.string.notif_location_text))
            .setOngoing(true)
            .setContentIntent(openApp)
            .build()
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID, getString(R.string.notif_location_channel),
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun beginLocationUpdates() {
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 30_000L)
            .setMinUpdateIntervalMillis(15_000L)
            .build()

        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                val id = childDeviceId ?: return
                repo?.pushLocation(id, loc.latitude, loc.longitude, loc.accuracy)
            }
        }

        try {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            // Izin lokasi belum diberikan; UI harus meminta izin sebelum menyalakan service ini.
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::callback.isInitialized) fusedClient.removeLocationUpdates(callback)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
