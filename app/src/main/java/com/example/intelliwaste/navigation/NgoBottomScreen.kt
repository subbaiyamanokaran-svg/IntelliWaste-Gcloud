package com.example.intelliwaste.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.ui.graphics.vector.ImageVector

sealed class NgoBottomScreen(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : NgoBottomScreen("ngo_home", "Home", Icons.Default.Home)
    object Map : NgoBottomScreen("ngo_map", "Map", Icons.Default.Map)
}
