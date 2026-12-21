package com.parentalcontrol.app.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Source

/**
 * Struktur data di Firestore:
 *
 * families/{familyCode}
 *   ├─ parentDeviceId: String
 *   ├─ childDeviceId: String
 *   ├─ children/{childDeviceId}
 *   │    ├─ lastLocation: { lat, lng, timestampMillis, accuracy }
 *   │    ├─ locationHistory/{autoId}  -> { lat, lng, timestampMillis }
 *   │    ├─ status: { isLocked: Bool, blockAllApps: Bool, whitelist: [packageName,...] }
 *   │    └─ command: { type: "LOCK"|"UNLOCK"|"BLOCK_ALL"|"UNBLOCK_ALL"|"SET_WHITELIST",
 *   │                  payload: Any?, issuedAtMillis: Long, consumed: Bool }
 *
 * Semua field ini terlihat / dapat dipicu dari dashboard orang tua, dan setiap perubahan
 * status langsung memunculkan notifikasi lokal di HP anak (lihat CommandReceiver).
 */
class FamilyRepository(private val familyCode: String) {

    private val db = FirebaseFirestore.getInstance()
    private fun childDoc(childDeviceId: String) =
        db.collection("families").document(familyCode)
            .collection("children").document(childDeviceId)

    fun pushLocation(childDeviceId: String, lat: Double, lng: Double, accuracy: Float) {
        val data = mapOf(
            "lat" to lat,
            "lng" to lng,
            "accuracy" to accuracy,
            "timestampMillis" to System.currentTimeMillis()
        )
        childDoc(childDeviceId).update("lastLocation", data)
        childDoc(childDeviceId).collection("locationHistory").add(data)
    }

    fun listenLocation(childDeviceId: String, onUpdate: (Map<String, Any>?) -> Unit): ListenerRegistration {
        return childDoc(childDeviceId).addSnapshotListener { snap, _ ->
            @Suppress("UNCHECKED_CAST")
            onUpdate(snap?.get("lastLocation") as? Map<String, Any>)
        }
    }

    fun listenCommand(childDeviceId: String, onCommand: (Map<String, Any>?) -> Unit): ListenerRegistration {
        return childDoc(childDeviceId).addSnapshotListener(
            com.google.firebase.firestore.MetadataChanges.EXCLUDE
        ) { snap, _ ->
            @Suppress("UNCHECKED_CAST")
            val cmd = snap?.get("command") as? Map<String, Any>
            if (cmd != null && cmd["consumed"] != true) onCommand(cmd)
        }
    }

    fun sendCommand(childDeviceId: String, type: String, payload: Any? = null) {
        val cmd = mapOf(
            "type" to type,
            "payload" to payload,
            "issuedAtMillis" to System.currentTimeMillis(),
            "consumed" to false
        )
        childDoc(childDeviceId).update("command", cmd)
    }

    fun ackCommand(childDeviceId: String) {
        childDoc(childDeviceId).update("command.consumed", true)
    }

    fun setWhitelist(childDeviceId: String, packages: List<String>) {
        childDoc(childDeviceId).update("status.whitelist", packages)
    }

    fun getStatusOnce(childDeviceId: String, onResult: (Map<String, Any>?) -> Unit) {
        childDoc(childDeviceId).get(Source.SERVER).addOnSuccessListener {
            @Suppress("UNCHECKED_CAST")
            onResult(it.get("status") as? Map<String, Any>)
        }
    }
}
