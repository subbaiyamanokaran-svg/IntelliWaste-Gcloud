package com.example.intelliwaste.data.repository

import android.util.Log
import com.example.intelliwaste.data.model.Donation
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Date
import java.util.concurrent.TimeUnit

object DonationRepository {

    private val db = FirebaseFirestore.getInstance()

    /* =========================================================
       🔧 CONFIG
    ========================================================= */

    private const val RESERVATION_MINUTES = 5L

    private fun getReservationExpiry(): Timestamp {
        return Timestamp(
            Date(System.currentTimeMillis() +
                    TimeUnit.MINUTES.toMillis(RESERVATION_MINUTES))
        )
    }

    /* =========================================================
       📦 SAVE DONATION
    ========================================================= */

    fun saveDonation(
        donation: Donation,
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        val docRef = db.collection("donations").document()

        val donationWithMeta = donation.copy(
            id = docRef.id,
            status = "AVAILABLE",
            createdAt = Timestamp.now()
        )

        docRef.set(donationWithMeta)
            .addOnSuccessListener {
                Log.d("FIRESTORE", "Donation saved: ${docRef.id}")
                onSuccess()
            }
            .addOnFailureListener { e ->
                Log.e("FIRESTORE", "Save failed", e)
                onError(e)
            }
    }

    /* =========================================================
       NGO: FETCH AVAILABLE DONATIONS
    ========================================================= */

    fun getAvailableDonationsForNgo(
        onSuccess: (List<Donation>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("donations")
            .whereEqualTo("foodType", "EDIBLE")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e.message ?: "Failed to load donations")
                    return@addSnapshotListener
                }

                val donations = snapshot?.documents?.mapNotNull {
                    it.toObject(Donation::class.java)?.copy(id = it.id)
                } ?: emptyList()

                donations.forEach { autoReleaseIfExpired(it) }

                onSuccess(donations.filter { it.status == "AVAILABLE" })
            }
    }

    /* =========================================================
       NGO: ACCEPT DONATION (CONCURRENCY SAFE)
    ========================================================= */

    fun acceptDonation(
        donationId: String,
        acceptedByUid: String,
        acceptedByRole: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val donationRef = db.collection("donations").document(donationId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(donationRef)

            val status = snapshot.getString("status")
            val reservedBy = snapshot.getString("reservedByUid")

            Log.d("TX_ACCEPT", "status=$status reservedBy=$reservedBy")

            if (status != "AVAILABLE") {
                throw Exception("Donation already taken")
            }

            if (reservedBy != null) {
                throw Exception("Donation already reserved")
            }

            transaction.update(
                donationRef,
                mapOf(
                    "status" to "PENDING",
                    "reservedByUid" to acceptedByUid,
                    "reservedUntil" to getReservationExpiry(),
                    "acceptedByUid" to acceptedByUid,
                    "acceptedByRole" to acceptedByRole
                )
            )
        }.addOnSuccessListener {
            Log.d("FIRESTORE", "Donation reserved successfully")
            onSuccess()
        }.addOnFailureListener { e ->
            Log.e("FIRESTORE", "Accept failed", e)
            onError(e.message ?: "Donation already accepted")
        }
    }

    /* =========================================================
       NGO: CANCEL RESERVATION (SAFE)
    ========================================================= */

    fun cancelDonation(
        donationId: String,
        currentNgoUid: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val donationRef = db.collection("donations").document(donationId)

        db.runTransaction { transaction ->
            val snapshot = transaction.get(donationRef)

            val status = snapshot.getString("status")
            val reservedBy = snapshot.getString("reservedByUid")

            Log.d("TX_CANCEL", "status=$status reservedBy=$reservedBy")

            if (status != "PENDING" || reservedBy != currentNgoUid) {
                throw Exception("You cannot cancel this donation")
            }

            transaction.update(
                donationRef,
                mapOf(
                    "status" to "AVAILABLE",
                    "reservedByUid" to null,
                    "reservedUntil" to null,
                    "acceptedByUid" to null,
                    "acceptedByRole" to null
                )
            )
        }.addOnSuccessListener {
            Log.d("FIRESTORE", "Reservation cancelled")
            onSuccess()
        }.addOnFailureListener { e ->
            Log.e("FIRESTORE", "Cancel failed", e)
            onError(e.message ?: "Cancel failed")
        }
    }

    /* =========================================================
       RESTAURANT / PUBLIC: MY DONATIONS
    ========================================================= */

    fun getMyDonations(
        uid: String,
        callback: (List<Donation>) -> Unit
    ) {
        db.collection("donations")
            .whereEqualTo("uploadedByUid", uid)
            .addSnapshotListener { snapshot, _ ->
                val donations = snapshot?.documents?.mapNotNull {
                    it.toObject(Donation::class.java)?.copy(id = it.id)
                } ?: emptyList()

                donations.forEach { autoReleaseIfExpired(it) }

                callback(donations)
            }
    }

    /* =========================================================
       BIOGAS
    ========================================================= */

    fun getBiogasReadyDonations(
        onSuccess: (List<Donation>) -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("donations")
            .whereEqualTo("status", "BIOGAS_READY")
            .addSnapshotListener { snapshot, e ->
                if (e != null) {
                    onError(e.message ?: "Failed to load biogas donations")
                    return@addSnapshotListener
                }

                val donations = snapshot?.documents?.mapNotNull {
                    it.toObject(Donation::class.java)?.copy(id = it.id)
                } ?: emptyList()

                onSuccess(donations)
            }
    }

    fun markAsCollected(
        donationId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        db.collection("donations")
            .document(donationId)
            .update("status", "COLLECTED")
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to mark collected")
            }
    }

    /* =========================================================
       ⏱ AUTO RELEASE EXPIRED RESERVATIONS
    ========================================================= */

    private fun autoReleaseIfExpired(donation: Donation) {
        val now = Timestamp.now()

        if (
            donation.status == "PENDING" &&
            donation.reservedUntil != null &&
            donation.reservedUntil!! < now &&
            donation.acceptedByUid == null
        ) {
            Log.d("AUTO_EXPIRE", "Releasing donation ${donation.id}")

            db.collection("donations")
                .document(donation.id)
                .update(
                    mapOf(
                        "status" to "AVAILABLE",
                        "reservedByUid" to null,
                        "reservedUntil" to null
                    )
                )
        }
    }
}
