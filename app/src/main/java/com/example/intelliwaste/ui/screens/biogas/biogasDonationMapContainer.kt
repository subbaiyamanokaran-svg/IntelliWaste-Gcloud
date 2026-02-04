package com.example.intelliwaste.ui.screens.biogas

import android.widget.Toast
import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavController
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.data.model.Donation
import com.example.intelliwaste.data.repository.DonationRepository
import com.example.intelliwaste.ui.screens.common.DonationMapScreen

@Composable
fun BiogasDonationMapContainer(
    navController: NavController
) {
    // 🔒 HARD ROLE GUARD
    if (UserSession.userType != "BIOGAS") {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Access denied")
        }
        return
    }

    val context = LocalContext.current
    var donations by remember { mutableStateOf<List<Donation>>(emptyList()) }
    var selectedDonation by remember { mutableStateOf<Donation?>(null) }

    // 🔥 FETCH ONLY BIOGAS_READY
    LaunchedEffect(Unit) {
        DonationRepository.getBiogasReadyDonations(
            onSuccess = { donations = it },
            onError = {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        )
    }

    Box {
        DonationMapScreen(donations) { donation ->
            selectedDonation = donation
        }

        selectedDonation?.let {
            BiogasDonationDetailDialog(
                donation = it,
                onClose = { selectedDonation = null }
            )
        }
    }
}
@Composable
fun BiogasDonationDetailDialog(
    donation: Donation,
    onClose: () -> Unit
) {
    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Biogas Collection") },
        text = {
            Column {
                Text("Category: ${donation.foodCategory}")
                Text("Amount: ${donation.foodAmount}")
                Text("Status: ${donation.status}")
            }
        },
        confirmButton = {
            Button(
                enabled = donation.status == "BIOGAS_READY",
                onClick = {
                    DonationRepository.markAsCollected(
                        donationId = donation.id,
                        onSuccess = {
                            Toast.makeText(
                                context,
                                "Collected for biogas processing",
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
                Text("COLLECTED")
            }
        },
        dismissButton = {
            TextButton(onClick = onClose) {
                Text("Close")
            }
        }
    )
}
