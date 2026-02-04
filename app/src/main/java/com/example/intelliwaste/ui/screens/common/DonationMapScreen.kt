package com.example.intelliwaste.ui.screens.common
import androidx.compose.runtime.Composable
import com.example.intelliwaste.data.model.Donation
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.model.LatLng
import androidx.navigation.NavController

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.data.repository.DonationRepository
import com.google.android.gms.maps.model.CameraPosition


@Composable
fun DonationMapScreen(
    donations: List<Donation>,
    onMarkerClick: (Donation) -> Unit
) {
    val cameraPositionState = rememberCameraPositionState()
    LaunchedEffect(donations) {
        if (donations.isNotEmpty()) {
            val first = donations.first()
            cameraPositionState.position =
                CameraPosition.fromLatLngZoom(
                    LatLng(first.latitude, first.longitude),
                    12f
                )
        }
    }

    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {

        donations.forEach { donation ->
            if (donation.latitude != 0.0 && donation.longitude != 0.0) {

                Marker(
                    state = MarkerState(
                        position = LatLng(
                            donation.latitude,
                            donation.longitude
                        )
                    ),
                    title = donation.foodCategory,   // ✅ BETTER
                    snippet = "Qty: ${donation.foodAmount}",
                    onClick = {
                        onMarkerClick(donation)
                        true
                    }
                )
            }
        }
    }
}
    @Composable
fun DonationDetailDialog(
    donation: Donation,
    navController: NavController,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Donation Details") },
        text = {
            Column {
                Text("Category: ${donation.foodCategory}")
                Text("Quantity: ${donation.foodAmount}")   // ✅ FIXED
                Text("Status: ${donation.status}")
            }
        },
        confirmButton = {
            Button(
                enabled = donation.status == "AVAILABLE",
                onClick = {
                    DonationRepository.acceptDonation(
                        donationId = donation.id,
                        acceptedByUid = UserSession.uid!!,
                        acceptedByRole =
                            if (UserSession.userType == "PUBLIC") "VOLUNTEER" else "NGO",
                        onSuccess = {
                            Toast.makeText(
                                context,
                                "Donation accepted",
                                Toast.LENGTH_LONG
                            ).show()
                            onClose()
                        },
                        onError = {
                            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            ) {
                Text("ACCEPT")
            }
        },
        dismissButton = {
            Button(onClick = onClose) {
                Text("Close")
            }
        }
    )
}





