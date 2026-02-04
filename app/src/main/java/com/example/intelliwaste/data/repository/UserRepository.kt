package com.example.intelliwaste.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object UserRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun getUserId(): String? {
        return auth.currentUser?.uid
    }

    fun createUserProfile(
        uid: String,
        email: String,
        userType: String?, // 🔒 NOT nullable anymore
        onResult: (Boolean, String?) -> Unit
    ) {

        val userData = hashMapOf(
            "uid" to uid,
            "email" to email,
            "role" to "USER",          // generic auth role
            "userType" to userType,    // BUSINESS role
            "createdAt" to System.currentTimeMillis()
        )

        // 👇 ONLY for PUBLIC users
        if (userType == "PUBLIC") {
            userData["volunteerEnabled"] = false
        }

        firestore.collection("users")
            .document(uid)
            .set(userData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { e ->
                onResult(false, e.message)
            }
    }



    fun fetchUserProfile(
        onResult: (Map<String, Any>?, String?) -> Unit
    ) {
        val uid = getUserId()
        if (uid == null) {
            onResult(null, "User not logged in")
            return
        }

        firestore.collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { document ->
                onResult(document.data, null)
            }
            .addOnFailureListener { e ->
                onResult(null, e.message)
            }
    }

    fun updateVolunteerMode(enabled: Boolean) {
        val uid = getUserId() ?: return

        firestore.collection("users")
            .document(uid)
            .update("volunteerEnabled", enabled)
    }

}
