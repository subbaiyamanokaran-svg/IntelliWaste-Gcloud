package com.example.intelliwaste.ui.screens.auth
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.intelliwaste.data.UserRepository
import com.example.intelliwaste.data.repository.AuthRepository
import androidx.compose.material3.MenuAnchorType


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit
) {
    val context = LocalContext.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLogin by remember { mutableStateOf(true) }

    // 🔑 Business role
    var userType by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = if (isLogin) "Login" else "Create Account",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth()
        )

        // 👇 ONLY DURING SIGNUP
        if (!isLogin) {
            Spacer(Modifier.height(16.dp))

            Text("Select User Type")

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = userType.ifEmpty { "Choose user type" },
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded)
                    }
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    listOf(
                        "RESTAURANT",
                        "PUBLIC",
                        "NGO",
                        "BIOGAS"
                    ).forEach {
                        DropdownMenuItem(
                            text = { Text(it) },
                            onClick = {
                                userType = it
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = {

                if (email.isBlank() || password.isBlank()) {
                    Toast.makeText(context, "Fill all fields", Toast.LENGTH_LONG).show()
                    return@Button
                }

                if (!isLogin && userType.isBlank()) {
                    Toast.makeText(context, "Select user type", Toast.LENGTH_LONG).show()
                    return@Button
                }

                if (isLogin) {
                    // 🔐 LOGIN
                    AuthRepository.signIn(
                        email,
                        password,
                        onSuccess = {
                            AuthRepository.loadUserSession(
                                onSuccess = onAuthSuccess,
                                onError = {
                                    Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                                }
                            )
                        },
                        onError = {
                            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                        }
                    )
                } else {
                    // 📝 SIGNUP
                    AuthRepository.signUp(
                        email,
                        password,
                        onSuccess = {
                            val uid = AuthRepository.getUserId()!!

                            UserRepository.createUserProfile(
                                uid = uid,
                                email = email,
                                userType = userType,

                            ) { success, error ->
                                if (success) {
                                    AuthRepository.loadUserSession(
                                        onSuccess = onAuthSuccess,
                                        onError = {
                                            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                                        }
                                    )
                                } else {
                                    Toast.makeText(
                                        context,
                                        error ?: "Profile creation failed",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        },
                        onError = {
                            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                        }
                    )
                }
            }
        ) {
            Text(if (isLogin) "Login" else "Sign Up")
        }

        Spacer(Modifier.height(12.dp))

        TextButton(onClick = { isLogin = !isLogin }) {
            Text(
                if (isLogin)
                    "Create new account"
                else
                    "Already have an account?"
            )
        }
    }
}
