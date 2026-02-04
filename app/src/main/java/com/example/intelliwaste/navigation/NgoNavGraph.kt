package com.example.intelliwaste.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.intelliwaste.ui.screens.ngo.NgoHomeScreen
import com.example.intelliwaste.ui.screens.ngo.NgoMapContainer



@Composable
fun NgoNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = NgoBottomScreen.Home.route
    ) {
        composable(NgoBottomScreen.Home.route) {
            NgoHomeScreen()
        }
        composable(NgoBottomScreen.Map.route) {
            NgoMapContainer(navController)
        }
    }
}
