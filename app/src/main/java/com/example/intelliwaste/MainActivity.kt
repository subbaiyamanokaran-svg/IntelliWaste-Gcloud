package com.example.intelliwaste


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.compose.rememberNavController
import com.example.intelliwaste.data.repository.AuthRepository
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.ui.screens.auth.AuthScreen
import com.example.intelliwaste.ui.screens.common.MainScreen



class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            var isLoggedIn by remember { mutableStateOf(false) }
            var isSessionReady by remember { mutableStateOf(false) }

            val navController = rememberNavController()

            // 🔥 SIDE EFFECT (NO UI HERE)
            LaunchedEffect(Unit) {
                if (AuthRepository.isLoggedIn()) {
                    AuthRepository.loadUserSession(
                        onSuccess = {
                            isLoggedIn = true
                            isSessionReady = true
                        },
                        onError = {
                            isLoggedIn = false
                            isSessionReady = true
                        }
                    )
                } else {
                    isSessionReady = true
                }
            }

            // ✅ UI COMPOSABLE ZONE
            when {
                !isSessionReady -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                isLoggedIn -> {
                    MainScreen(
                        navController = navController,
                        onLogout = {
                            AuthRepository.signOut()
                            UserSession.clear()
                            isLoggedIn = false
                        }
                    )
                }

                else -> {
                    AuthScreen(
                        onAuthSuccess = {
                            AuthRepository.loadUserSession(
                                onSuccess = { isLoggedIn = true },
                                onError = { }
                            )
                        }
                    )
                }
            }
        }
    }
}


