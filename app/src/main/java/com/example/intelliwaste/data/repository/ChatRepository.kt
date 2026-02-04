package com.example.intelliwaste.data.repository

import com.example.intelliwaste.data.remote.ChatApiClient
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

object ChatRepository {

    private val api = ChatApiClient.api

    suspend fun uploadReceipt(
        file: File
    ): Result<Unit> {
        return try {
            val requestBody =
                file.asRequestBody("image/*".toMediaType())

            val part =
                MultipartBody.Part.createFormData(
                    name = "bill",
                    filename = file.name,
                    body = requestBody
                )

            val response = api.uploadReceipt(part)

            if (response.isSuccessful)
                Result.success(Unit)
            else
                Result.failure(Exception("Receipt upload failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun askQuestion(
        question: String
    ): Result<String> {
        return try {
            val response =
                api.askQuestion(mapOf("question" to question))

            if (response.isSuccessful)
                Result.success(response.body()?.reply ?: "")
            else
                Result.failure(Exception("Chat failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
