package com.example.intelliwaste.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.intelliwaste.data.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class ChatViewModel : ViewModel() {

    // UI STATES
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _reply = MutableStateFlow<String?>(null)
    val reply: StateFlow<String?> = _reply

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    // -------------------------
    // Upload grocery receipt
    // -------------------------
    fun uploadReceipt(imageFile: File) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = ChatRepository.uploadReceipt(imageFile)

            _isLoading.value = false

            result.onFailure {
                _error.value = it.message ?: "Upload failed"
            }
        }
    }

    // -------------------------
    // Ask chat question
    // -------------------------
    fun askQuestion(question: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            val result = ChatRepository.askQuestion(question)

            _isLoading.value = false

            result.onSuccess {
                _reply.value = it
            }.onFailure {
                _error.value = it.message ?: "Chat failed"
            }
        }
    }

    fun clearReply() {
        _reply.value = null
    }
}
