package com.example.intelliwaste.network

import android.content.Context
import android.net.Uri
import android.util.Log
import android.widget.Toast
import com.example.intelliwaste.data.model.DecisionResponse
import com.example.intelliwaste.data.remote.ApiClient
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File

fun uploadImage(
    context: Context,
    imageUri: Uri,
    hoursPassed: String,
    foodType: String,
    storageTemp: String,
    foodAmount: String,
    onResult: (DecisionResponse) -> Unit,
    onLoading: (Boolean) -> Unit
) {
    onLoading(true)

    try {
        // 🔹 Convert URI → File
        val inputStream = context.contentResolver.openInputStream(imageUri)
            ?: throw Exception("Unable to open image")

        val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")

        inputStream.use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }

        // 🔹 Multipart image
        val imagePart = MultipartBody.Part.createFormData(
            name = "image",
            filename = file.name,
            body = file.asRequestBody("image/jpeg".toMediaTypeOrNull())
        )

        // 🔹 Text fields
        val hoursBody = hoursPassed.toRequestBody("text/plain".toMediaType())
        val foodTypeBody = foodType.toRequestBody("text/plain".toMediaType())
        val tempBody = storageTemp.toRequestBody("text/plain".toMediaType())
        val amountBody = foodAmount.toRequestBody("text/plain".toMediaType())

        // 🔹 API call
        ApiClient.api.uploadImage(
            imagePart,
            hoursBody,
            foodTypeBody,
            tempBody,
            amountBody
        ).enqueue(/* callback = */ object : Callback<DecisionResponse> {

            override fun onResponse(
                call: Call<DecisionResponse>,
                response: Response<DecisionResponse>
            ) {
                onLoading(false)

                if (response.isSuccessful && response.body() != null) {
                    onResult(response.body()!!)
                } else {
                    Toast.makeText(context, "Server error", Toast.LENGTH_LONG).show()
                    Log.e("UPLOAD", "Server error: ${response.code()}")
                }
            }

            override fun onFailure(call: Call<DecisionResponse>, t: Throwable) {
                onLoading(false)
                Toast.makeText(context, t.message ?: "Network error", Toast.LENGTH_LONG).show()
                Log.e("UPLOAD", "Failure", t)
            }
        })

    } catch (e: Exception) {
        onLoading(false)
        Toast.makeText(context, e.message ?: "Unexpected error", Toast.LENGTH_LONG).show()
        Log.e("UPLOAD", "Exception", e)
    }
}
