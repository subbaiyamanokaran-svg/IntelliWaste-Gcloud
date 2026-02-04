package com.example.intelliwaste.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.intelliwaste.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class UserViewModel : ViewModel() {

    private val _userData = MutableStateFlow<Map<String, Any>?>(null)
    val userData: StateFlow<Map<String, Any>?> = _userData

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadUserProfile() {
        UserRepository.fetchUserProfile { data, message ->
            if (message != null) {
                _error.value = message
            } else {
                _userData.value = data
            }
        }
    }
}
