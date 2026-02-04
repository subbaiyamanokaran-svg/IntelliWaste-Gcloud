package com.example.intelliwaste.ui.drawer



import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.clickable
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable


fun AppDrawer(
    onCloseClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface) // 🔑 THIS
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {

        Column {
            Text(
                text = "Close",
                modifier = Modifier
                    .clickable { onCloseClick() }
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Logout",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .clickable { onLogoutClick() }
                    .padding(12.dp)
            )
        }

        Text(
            text = "v1.0",
            style = MaterialTheme.typography.bodySmall
        )
    }
}


