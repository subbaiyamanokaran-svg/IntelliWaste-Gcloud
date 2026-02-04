package com.example.intelliwaste.ui.screens.common

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.ui.screens.biogas.BiogasDonationMapContainer
import com.example.intelliwaste.ui.screens.ngo.NgoMapContainer

@Composable
fun DonationMapRouter(navController: NavController) {
    when (UserSession.userType) {

        "NGO" -> {
            NgoMapContainer(navController)
        }

        "BIOGAS" -> {
            BiogasDonationMapContainer(navController)
        }

        "PUBLIC" -> {
            if (UserSession.volunteerEnabled) {
                NgoMapContainer(navController)
            } else {
                AccessDeniedScreen()
            }
        }

        else -> {
            AccessDeniedScreen()
        }
    }
}

