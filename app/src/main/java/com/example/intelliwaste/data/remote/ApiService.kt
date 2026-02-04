package com.example.intelliwaste.data.remote

import com.example.intelliwaste.data.model.DecisionResponse
import com.example.intelliwaste.data.model.Donation
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path


interface ApiService {



    @GET("donations")
    fun getDonations(): Call<List<Donation>>

    @POST("donation/accept/{id}")
    fun acceptDonation(@Path("id") id: String): Call<Void>
    @Multipart
    @POST("predict")
    fun uploadImage(
        @Part image: MultipartBody.Part,
        @Part("hoursPassed") hoursPassed: RequestBody,
        @Part("foodType") foodType: RequestBody,
        @Part("storageTemp") storageTemp: RequestBody,
        @Part("foodAmount") foodAmount: RequestBody
    ): Call<DecisionResponse>



}