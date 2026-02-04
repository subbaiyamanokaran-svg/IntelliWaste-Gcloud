package com.example.intelliwaste.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ChatApiClient {

    private const val BASE_URL = "http://10.54.83.138:3001/"

    val api: ChatApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ChatApiService::class.java)
    }
}
