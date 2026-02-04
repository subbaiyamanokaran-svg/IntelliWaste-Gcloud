package com.example.intelliwaste.ui.screens.ngo


import android.widget.Toast
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.intelliwaste.data.model.Donation
import com.example.intelliwaste.data.repository.DonationRepository
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.*
import com.example.intelliwaste.ui.screens.restaurant.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.example.intelliwaste.core.session.UserSession
import androidx.compose.foundation.lazy.items


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NgoHomeScreen() {

    val context = LocalContext.current
    var donations by remember { mutableStateOf<List<Donation>>(emptyList()) }

    LaunchedEffect(Unit) {
        DonationRepository.getAvailableDonationsForNgo(
            onSuccess = { donations = it },
            onError = {
                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Available Food") })
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(donations) { donation ->
                NgoDonationItem(donation)
            }
        }
    }
}
@Composable
fun NgoDonationItem(donation: Donation) {

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = donation.foodCategory,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text("Quantity: ${donation.foodAmount}")

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Location: ${donation.latitude}, ${donation.longitude}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Button(
                    onClick = {
                        DonationRepository.acceptDonation(
                            donationId = donation.id,
                            acceptedByUid = UserSession.uid!!,
                            acceptedByRole = "NGO",
                            onSuccess = {
                                Toast.makeText(
                                    context,
                                    "Donation accepted",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            onError = {
                                Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                            }
                        )
                    }
                ) {
                    Text("ACCEPT")
                }
            }
        }
    }
}


