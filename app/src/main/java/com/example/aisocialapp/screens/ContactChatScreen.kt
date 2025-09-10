package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun ContactChatScreen(navController: NavController, phone: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Chat with $phone", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        var message by remember { mutableStateOf("") }

        OutlinedTextField(
            value = message,
            onValueChange = { message = it },
            label = { Text("Type a message") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                // TODO: Save this message to Firestore under "messages" collection
                message = ""
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Text("Send")
        }

        Spacer(Modifier.height(16.dp))
        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
