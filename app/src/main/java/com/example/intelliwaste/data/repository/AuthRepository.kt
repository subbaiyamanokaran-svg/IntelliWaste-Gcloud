package com.example.intelliwaste.data.repository

import com.example.intelliwaste.core.session.UserSession
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    fun isLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    fun getUserId(): String? {
        return auth.currentUser?.uid
    }

    fun signUp(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Signup failed")
            }
    }

    fun signIn(
        email: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener {
                onError(it.message ?: "Login failed")
            }
    }

    // 🔑 THIS IS WHAT YOU WERE ADDING
    fun loadUserSession(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onError("Not logged in")
            return
        }

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    onError("User profile not found")
                    return@addOnSuccessListener
                }

                // 🔥 Populate UserSession here
                UserSession.uid = uid
                UserSession.userType = doc.getString("userType")
                UserSession.volunteerEnabled =
                    doc.getBoolean("volunteerEnabled") ?: false

                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e.message ?: "Failed to load session")
            }
    }



    fun signOut() {
        UserSession.clear()
        auth.signOut()
    }
}
