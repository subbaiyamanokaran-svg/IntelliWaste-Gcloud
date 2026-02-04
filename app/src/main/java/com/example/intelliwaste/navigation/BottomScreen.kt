package com.example.intelliwaste.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.ui.screens.common.*
import com.example.intelliwaste.ui.screens.restaurant.MyDonationScreen

/* -------------------------
   Bottom Tabs Definition
------------------------- */
sealed class BottomScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object FoodRisk :
        BottomScreen("food_risk", "Analyze", Icons.Default.Home)

    object Chat :
        BottomScreen("chat", "Assistant", Icons.AutoMirrored.Filled.Chat)

    object Map :
        BottomScreen("map", "Map", Icons.Default.LocationOn)
}

/* -------------------------
   Bottom Navigation Bar
------------------------- */
@Composable
fun BottomNavBar(navController: NavHostController) {

    val isVolunteer =
        UserSession.userType == "PUBLIC" &&
                UserSession.volunteerEnabled

    val items =
        if (isVolunteer) {
            listOf(BottomScreen.Map)
        } else {
            listOf(
                BottomScreen.FoodRisk,
                BottomScreen.Chat,
                BottomScreen.Map
            )
        }

    NavigationBar {
        val currentRoute =
            navController.currentBackStackEntryAsState().value
                ?.destination?.route

        items.forEach { screen ->
            NavigationBarItem(
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(screen.icon, contentDescription = screen.title)
                },
                label = {
                    Text(screen.title)
                }
            )
        }
    }
}

/* -------------------------
   Bottom Navigation Graph
------------------------- */
@Composable
fun BottomNavGraph(navController: NavHostController) {

    val isVolunteer =
        UserSession.userType == "PUBLIC" &&
                UserSession.volunteerEnabled

    val startDestination =
        if (isVolunteer) {
            BottomScreen.Map.route
        } else {
            BottomScreen.FoodRisk.route
        }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        composable(BottomScreen.FoodRisk.route) {
            if (isVolunteer) {
                AccessDeniedScreen()
            } else {
                FoodRiskScreen()
            }
        }

        composable(BottomScreen.Chat.route) {
            ChatScreen()
        }

        composable(BottomScreen.Map.route) {
            DonationMapRouter(navController)
        }

        composable("my_donation") {
            MyDonationScreen(navController)
        }
    }
}
