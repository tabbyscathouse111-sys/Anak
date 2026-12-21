package com.parentalcontrol.app.service

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.parentalcontrol.app.data.FamilyRepository
import com.parentalcontrol.app.data.Prefs

/**
 * Menerima push notification singkat ("ada perintah baru") dari FCM, lalu membaca isi
 * perintah lengkap dari Firestore dan menjalankannya lewat CommandReceiver. FCM dipakai
 * hanya sebagai "bel", bukan untuk mengirim data sensitif.
 */
class ParentalFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        val familyCode = Prefs.familyCode(this) ?: return
        val childId = Prefs.deviceId(this) ?: return
        val repo = FamilyRepository(familyCode)

        repo.getStatusOnce(childId) { /* no-op, memastikan koneksi aktif */ }

        repo.listenCommand(childId) { cmd ->
            if (cmd != null) CommandReceiver.handle(applicationContext, cmd)
        }
    }

    override fun onNewToken(token: String) {
        // TODO: simpan token ini ke Firestore pada families/{code}/children/{id}.fcmToken
        // supaya dashboard orang tua bisa mengirim push ke device yang benar.
    }
}
