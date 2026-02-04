package com.example.intelliwaste.ui.screens.common

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Menu
import androidx.navigation.NavHostController
import kotlinx.coroutines.launch
import com.example.intelliwaste.navigation.BottomNavBar
import com.example.intelliwaste.navigation.BottomNavGraph
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.ui.Alignment
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.filled.Close
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.data.UserRepository
import com.example.intelliwaste.ui.screens.biogas.BiogasDonationMapContainer
import com.example.intelliwaste.ui.screens.ngo.NgoRootScreen
import androidx.compose.ui.platform.LocalContext
import com.example.intelliwaste.navigation.BottomScreen
@Composable
fun MainDrawer(
    onCloseClick: () -> Unit,
    onLogoutClick: () -> Unit,
    onVolunteerModeChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val isPublicUser = UserSession.userType == "PUBLIC"

    var volunteerEnabled by remember {
        mutableStateOf(UserSession.volunteerEnabled)
    }

    ModalDrawerSheet {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("IntelliWaste", style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = onCloseClick) {
                    Icon(Icons.Default.Close, contentDescription = null)
                }
            }

            Spacer(Modifier.height(24.dp))

            if (isPublicUser) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Volunteer Mode", modifier = Modifier.weight(1f))

                    Switch(
                        checked = volunteerEnabled,
                        onCheckedChange = { enabled ->
                            volunteerEnabled = enabled
                            UserSession.volunteerEnabled = enabled
                            UserRepository.updateVolunteerMode(enabled)

                            onVolunteerModeChanged(enabled) // 🔥 SIGNAL ONLY

                            Toast.makeText(
                                context,
                                if (enabled) "Volunteer mode enabled"
                                else "Volunteer mode disabled",
                                Toast.LENGTH_SHORT
                            ).show()

                            onCloseClick()
                        }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            NavigationDrawerItem(
                label = { Text("Logout") },
                selected = false,
                onClick = onLogoutClick,
                icon = {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    navController: NavHostController,
    onLogout: () -> Unit
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    val userType = UserSession.userType
    val isVolunteer = UserSession.volunteerEnabled
    var volunteerModeChanged by remember { mutableStateOf<Boolean?>(null) }

    val showBottomNav =
        userType == "RESTAURANT" || userType == "PUBLIC"

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }
    LaunchedEffect(volunteerModeChanged) {
        volunteerModeChanged?.let { enabled ->

            val route =
                if (enabled) {
                    BottomScreen.Map.route
                } else {
                    BottomScreen.FoodRisk.route
                }

            navController.navigate(route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }

            volunteerModeChanged = null
        }
    }

    LaunchedEffect(navBackStackEntry?.destination?.route) {
        drawerState.close()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = false,
        drawerContent = {
            MainDrawer(
                onCloseClick = { scope.launch { drawerState.close() } },
                onLogoutClick = {
                    scope.launch { drawerState.close() }
                    onLogout()
                },
                onVolunteerModeChanged = {
                    volunteerModeChanged = it
                }
            )

        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("IntelliWaste") },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    scrollBehavior = scrollBehavior
                )
            },
            bottomBar = {
                if (showBottomNav) {
                    BottomNavBar(navController)
                }
            }
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {

                when (userType) {

                    "PUBLIC", "RESTAURANT" -> {
                        BottomNavGraph(navController)
                    }

                    "NGO" -> {
                        NgoRootScreen()
                    }

                    "BIOGAS" -> {
                        BiogasDonationMapContainer(navController)
                    }

                    else -> {
                        AccessDeniedScreen()
                    }
                }
            }

        }
    }
}
