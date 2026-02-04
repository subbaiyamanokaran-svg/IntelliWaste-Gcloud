package com.example.intelliwaste.ui.screens.restaurant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.data.model.Donation
import androidx.compose.foundation.lazy.items
import com.example.intelliwaste.data.repository.DonationRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyDonationScreen(
    navController: NavController
) {
    val context = LocalContext.current
    var donations by remember { mutableStateOf<List<Donation>>(emptyList()) }

    val canViewMyDonations =
        UserSession.userType == "RESTAURANT" ||
                (UserSession.userType == "PUBLIC" && UserSession.volunteerEnabled)

    if (!canViewMyDonations) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("You are not allowed to view this screen")
        }
        return
    }

    LaunchedEffect(Unit) {
        DonationRepository.getMyDonations(
            uid = UserSession.uid!!,
            callback = { donations = it }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Donations") })
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(donations) { donation ->
                MyDonationItem(donation)
            }

        }
    }
}
@Composable
fun MyDonationItem(donation: Donation) {

    val statusColor = when (donation.status) {
        "AVAILABLE" -> Color(0xFF4CAF50)
        "ACCEPTED" -> Color(0xFF2196F3)
        "BIOGAS_READY" -> Color(0xFFF44336)
        else -> Color.Gray
    }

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

            Text("Quantity: ${donation.foodAmount}")

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = donation.status,
                color = statusColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}