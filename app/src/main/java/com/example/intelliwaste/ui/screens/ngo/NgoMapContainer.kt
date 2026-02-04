package com.example.intelliwaste.ui.screens.ngo

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavController
import androidx.compose.runtime.*
import com.example.intelliwaste.data.model.Donation
import com.example.intelliwaste.data.repository.DonationRepository
import com.example.intelliwaste.ui.screens.common.DonationMapScreen
import androidx.compose.ui.platform.LocalContext
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.ui.screens.common.AccessDeniedScreen

@Composable
fun NgoMapContainer(
    navController: NavController
) {
    val canViewNgoMap =
        UserSession.userType == "NGO" ||
                (UserSession.userType == "PUBLIC" && UserSession.volunteerEnabled)

    if (!canViewNgoMap) {
        AccessDeniedScreen()
        return
    }


    var donations by remember { mutableStateOf<List<Donation>>(emptyList()) }
    var selectedDonation by remember { mutableStateOf<Donation?>(null) }

    LaunchedEffect(Unit) {
        DonationRepository.getAvailableDonationsForNgo(
            onSuccess = { donations = it },
            onError = { }
        )
    }

    Box {
        DonationMapScreen(donations) {
            selectedDonation = it
        }

        selectedDonation?.let {
            NgoDonationDetailDialog(
                donation = it,
                onClose = { selectedDonation = null }
            )
        }
    }
}
@Composable
fun NgoDonationDetailDialog(
    donation: Donation,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val uid = UserSession.uid ?: return

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Donation Details") },
        text = {
            Column {
                Text("Category: ${donation.foodCategory}")
                Text("Amount: ${donation.foodAmount}")
                Text("Status: ${donation.status}")
            }
        },
        confirmButton = {
            Button(
                enabled = donation.status == "AVAILABLE",
                onClick = {
                    DonationRepository.acceptDonation(
                        donationId = donation.id,
                        acceptedByUid = uid,
                        acceptedByRole = "NGO",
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
            Button(

                onClick = {
                        onClose()

                }
            ) {
                Text("Cancel")
            }
        }
    )
}
