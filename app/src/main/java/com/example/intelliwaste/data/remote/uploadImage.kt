package com.example.intelliwaste.data.remote

import android.content.Context
import android.net.Uri
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import com.example.intelliwaste.data.model.DecisionResponse

import okhttp3.MediaType.Companion.toMediaType


fun uploadImage(
    context: Context,
    imageUri: Uri,
    hoursPassed: String,
    foodType: String,
    storageTemp: String,
    foodAmount: String,
    onResult: (DecisionResponse) -> Unit,
    onLoading: (Boolean) -> Unit,
    onError: (String) -> Unit
) {
    onLoading(true)

    try {
        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw Exception("Cannot open image")

        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")

        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        val imagePart = MultipartBody.Part.createFormData(
            "image",
            file.name,
            file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        )

        val hoursBody = hoursPassed.toRequestBody("text/plain".toMediaType())
        val foodBody = foodType.toRequestBody("text/plain".toMediaType())
        val tempBody = storageTemp.toRequestBody("text/plain".toMediaType())
        val amountBody = foodAmount.toRequestBody("text/plain".toMediaType())

        ApiClient.api.uploadImage(
            imagePart,
            hoursBody,
            foodBody,
            tempBody,
            amountBody
        ).enqueue(object : Callback<DecisionResponse> {

            override fun onResponse(
                call: Call<DecisionResponse>,
                response: Response<DecisionResponse>
            ) {
                onLoading(false)
                if (response.isSuccessful && response.body() != null) {
                    onResult(response.body()!!)
                } else {
                    onError("Server error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<DecisionResponse>, t: Throwable) {
                onLoading(false)
                onError(t.message ?: "Network error")
            }
        })

    } catch (e: Exception) {
        onLoading(false)
        onError(e.message ?: "Unexpected error")
    }
}