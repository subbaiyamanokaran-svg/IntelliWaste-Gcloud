package com.example.intelliwaste.data.remote

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

data class ChatReply(
    val reply: String
)

interface ChatApiService {

    // Receipt upload
    @Multipart
    @POST("upload")
    suspend fun uploadReceipt(
        @Part bill: MultipartBody.Part
    ): Response<Unit>

    // Chat
    @POST("chat/query")
    suspend fun askQuestion(
        @Body body: Map<String, String>
    ): Response<ChatReply>
}
