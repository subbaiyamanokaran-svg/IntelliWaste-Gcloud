package com.example.intelliwaste.ui.screens.common
import androidx.compose.material3.Card
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.core.content.ContextCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import coil.compose.rememberAsyncImagePainter
import android.Manifest
import android.app.Activity
import java.io.File
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.core.app.ActivityCompat
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.data.model.Donation
import com.example.intelliwaste.data.repository.DonationRepository
import com.example.intelliwaste.data.remote.uploadImage
import com.google.android.gms.location.LocationServices

@Composable
fun FoodRiskScreen() {

    val context = LocalContext.current
    val scrollState = rememberScrollState()

    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var resultText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    var hoursPassed by remember { mutableStateOf("") }
    var foodType by remember { mutableStateOf("") }
    var storageTemp by remember { mutableStateOf("") }
    var foodAmount by remember { mutableStateOf("") }
    var showImagePicker by remember { mutableStateOf(false) }
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                selectedImageUri = cameraImageUri
            }
        }

    val canUpload =
        UserSession.userType == "RESTAURANT" ||
                (UserSession.userType == "PUBLIC" && UserSession.volunteerEnabled)
    if (!canUpload) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "You are not allowed to upload food.",
                color = Color.Gray,
                fontSize = 16.sp
            )
        }
        return
    }

    val cameraPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                cameraImageUri = createCameraUri(context)
                cameraImageUri?.let {
                    cameraLauncher.launch(it)
                }
            } else {
                Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
            }
        }

    val galleryLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            selectedImageUri = uri
        }

    if (showImagePicker) {
        AlertDialog(
            onDismissRequest = { showImagePicker = false },
            title = { Text("Upload Food Image") },
            text = { Text("Choose image source") },

            confirmButton = {
                TextButton(onClick = {
                    if (ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                    ) {
                        cameraImageUri = createCameraUri(context)
                        cameraImageUri?.let { uri ->
                            cameraLauncher.launch(uri)
                        }
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }

                    showImagePicker = false
                }) {
                    Text("Camera")
                }

            },

            dismissButton = {
                TextButton(onClick = {
                    galleryLauncher.launch("image/*")        // ✅ FIXED
                    showImagePicker = false
                }) {
                    Text("Gallery")
                }
            }
        )
    }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        // 🌟 Header
        Text(
            text = "Food Risk Detection",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "AI-powered food safety analysis",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 🖼 Image Card
        Text(
            text = "Upload image of food",
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clickable { showImagePicker = true },   // 👈 TAP ANYWHERE
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color(0xFFCCE3D6)),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize()
            ) {
                if (selectedImageUri == null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            tint = Color(0xFF2E7D32),
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Tap to upload image",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    Image(
                        painter = rememberAsyncImagePainter(selectedImageUri),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))

        // 🧾 Input Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text(
                    "Food Details",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = foodType,
                    onValueChange = { foodType = it },
                    label = { Text("Food type") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = hoursPassed,
                    onValueChange = { hoursPassed = it },
                    label = { Text("Hours since cooking") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = storageTemp,
                    onValueChange = { storageTemp = it },
                    label = { Text("Storage temperature") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = foodAmount,
                    onValueChange = { foodAmount = it },
                    label = { Text("Food quantity") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // 🚀 Analyze Button
        Button(
            onClick = {
                if (selectedImageUri == null ||
                    hoursPassed.isBlank() ||
                    foodType.isBlank() ||
                    storageTemp.isBlank() ||
                    foodAmount.isBlank()
                ) {
                    Toast.makeText(context, "Fill all fields", Toast.LENGTH_LONG).show()
                    return@Button
                }

                uploadImage(
                    context = context,
                    imageUri = selectedImageUri!!,
                    hoursPassed = hoursPassed,
                    foodType = foodType,
                    storageTemp = storageTemp,
                    foodAmount = foodAmount,

                    onResult = { result ->

                        resultText = "${result.decision}\n${result.reason}"

                        if (result.decision == "ACCEPTED") {

                            val activity = context as Activity

                            if (ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                ) != PackageManager.PERMISSION_GRANTED
                            ) {
                                ActivityCompat.requestPermissions(
                                    activity,
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                                    100
                                )
                                Toast.makeText(
                                    context,
                                    "Please allow location permission",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@uploadImage
                            }

                            val fusedLocationClient =
                                LocationServices.getFusedLocationProviderClient(context)

                            fusedLocationClient.lastLocation.addOnSuccessListener { location ->

                                val lat = location?.latitude ?: 0.0
                                val lon = location?.longitude ?: 0.0

                                val donation = Donation(
                                    uploadedByUid = UserSession.uid ?: "",
                                    uploadedByRole = UserSession.userType ?: "",
                                    foodCategory = foodType.uppercase(),
                                    foodType = "EDIBLE",
                                    foodAmount = foodAmount,
                                    imageUrl = result.imageUrl,
                                    latitude = lat,
                                    longitude = lon,
                                    status = "AVAILABLE",
                                    hoursPassed = hoursPassed.toInt(),
                                    storageTemp = storageTemp
                                )

                                DonationRepository.saveDonation(
                                    donation = donation,
                                    onSuccess = {
                                        Toast.makeText(
                                            context,
                                            "Donation posted successfully",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    },
                                    onError = {
                                        Toast.makeText(
                                            context,
                                            "Failed to save donation",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                )
                            }
                        }
                    },

                    onLoading = { loading ->
                        isLoading = loading
                    },

                    onError = { errorMessage ->
                        Toast.makeText(context, errorMessage, Toast.LENGTH_LONG).show()
                        resultText = errorMessage
                    }
                )



            },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isLoading) "Analyzing..." else "Analyze Food")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(resultText, fontSize = 18.sp, color = Color.DarkGray)
    }
}

fun createCameraUri(context: Context): Uri {
    val file = File(
        context.cacheDir,
        "food_${System.currentTimeMillis()}.jpg"
    )

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}





