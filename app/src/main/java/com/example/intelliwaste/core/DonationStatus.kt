package com.example.intelliwaste.core

enum class DonationStatus {
        OPEN,        // Visible to all NGOs
        RESERVED,    // Temporarily locked by one NGO
        CONFIRMED,   // Final NGO confirmed
        COLLECTED,   // Food picked up
        BIOGAS       // Last fallback only
}