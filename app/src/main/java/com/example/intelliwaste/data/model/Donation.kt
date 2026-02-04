package com.example.intelliwaste.data.model

import com.google.firebase.Timestamp

data class Donation(
    val id: String = "",
    val uploadedByUid: String = "",
    val uploadedByRole: String = "", // RESTAURANT or PUBLIC
    val foodCategory: String = "",   // COOKED / PACKED / VEG / BAKERY
    val foodType: String = "EDIBLE", // always EDIBLE here
    val foodAmount: String = "",
    val imageUrl: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,

    val status: String = "AVAILABLE",

    val acceptedByUid: String? = null,
    val acceptedByRole: String? = null,

    val reservedByUid: String? = null,
    val reservedUntil: Timestamp? = null,


    val expiryTime: Timestamp? = null, // SYSTEM will set this
    val createdAt: Timestamp = Timestamp.now(),
    val hoursPassed: Int = 0,
    val storageTemp: String = "",
)
