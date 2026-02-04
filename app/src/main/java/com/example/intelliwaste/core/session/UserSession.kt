package com.example.intelliwaste.core.session

object UserSession {

    var uid: String? = null
    var userType: String? = null
    var volunteerEnabled: Boolean = false

    fun clear() {
        uid = null
        userType = null
        volunteerEnabled = false
    }
}