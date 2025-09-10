package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import java.util.UUID

@Composable
fun DreamweaverScreen(navController: NavController) {
    var roomToJoin by remember { mutableStateOf("") }
    val newRoomId = remember { UUID.randomUUID().toString().take(8) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("AI Dreamweaving Assistant", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                navController.navigate("dreamweaver_call/$newRoomId/CREATE")
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Start Video Call (create room)") }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = roomToJoin,
            onValueChange = { roomToJoin = it },
            label = { Text("Enter Room ID to join") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                if (roomToJoin.isNotBlank()) {
                    navController.navigate("dreamweaver_call/$roomToJoin/JOIN")
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Join Video Call") }

        Spacer(Modifier.height(24.dp))
        Text("Tip: share Room ID \"$newRoomId\" with a friend to test.")
    }
}
