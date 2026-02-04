package com.example.intelliwaste.ui.screens.common

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.intelliwaste.core.session.UserSession
import com.example.intelliwaste.ui.viewmodel.ChatViewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.intelliwaste.ui.util.uriToFile


@Composable
fun ChatScreen(
    chatViewModel: ChatViewModel = viewModel()
) {
    val context = LocalContext.current

    // 🔒 BLOCK PUBLIC VOLUNTEERS
    if (
        UserSession.userType == "PUBLIC" &&
        UserSession.volunteerEnabled
    ) {
        AccessDeniedScreen(
            message = "Disable volunteer mode to use Food Assistant"
        )
        return
    }

    val isLoading by chatViewModel.isLoading.collectAsState()
    val reply by chatViewModel.reply.collectAsState()
    val error by chatViewModel.error.collectAsState()
    val replyScrollState = rememberScrollState()

    var question by remember { mutableStateOf("") }
    var receiptUploaded by remember { mutableStateOf(false) }

    // Image picker
    val imagePicker =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            uri?.let {
                val file = uriToFile(context, it)
                chatViewModel.uploadReceipt(file)
                receiptUploaded = true
            }
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Food Assistant",
            style = MaterialTheme.typography.titleLarge
        )

        // Upload receipt
        Button(
            onClick = { imagePicker.launch("image/*") },
            enabled = !isLoading
        ) {
            Text("Upload Grocery Bill")
        }

        if (receiptUploaded) {
            Text(
                text = "Receipt uploaded successfully",
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Ask question
        OutlinedTextField(
            value = question,
            onValueChange = { question = it },
            label = { Text("Ask something (e.g. What should I cook today?)") },
            modifier = Modifier.fillMaxWidth(),
            enabled = !isLoading
        )

        Button(
            onClick = {
                if (question.isNotBlank()) {
                    chatViewModel.askQuestion(question)
                }
            },
            enabled = !isLoading && question.isNotBlank()
        ) {
            Text("Ask Assistant")
        }

        // Loading
        if (isLoading) {
            CircularProgressIndicator()
        }

        // Error
        error?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        // Reply
        reply?.let {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 120.dp, max = 320.dp)
            ) {
                Text(
                    text = it,
                    modifier = Modifier
                        .padding(16.dp)
                        .verticalScroll(replyScrollState),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

    }
}
