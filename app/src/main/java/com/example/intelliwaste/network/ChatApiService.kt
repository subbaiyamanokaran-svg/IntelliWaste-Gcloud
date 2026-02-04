package com.example.intelliwaste.network

import com.example.intelliwaste.data.model.ChatReply
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ChatApiService {

    @Multipart
    @POST("/upload")
    suspend fun uploadReceipt(
        @Part bill: MultipartBody.Part
    ): Response<Unit>

    @POST("/chat/query")
    suspend fun askQuestion(
        @Body body: Map<String, String>
    ): Response<ChatReply>
}
