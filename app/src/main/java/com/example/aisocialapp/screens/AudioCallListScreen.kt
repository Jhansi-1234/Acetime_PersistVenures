package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun AudioCallListScreen(
    navController: NavController,
    contacts: List<Contact>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Title
        Text(
            text = "Start an Audio Call",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // List of contacts with call button
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(contacts) { contact ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = contact.name, style = MaterialTheme.typography.bodyLarge)
                            Text(text = contact.phone, style = MaterialTheme.typography.bodyMedium)
                        }

                        Button(
                            onClick = {
                                // ✅ Navigate to CallScreen with unique roomId
                                val roomId = generateRoomId(contact)
                                navController.navigate("call_screen/$roomId")
                            },
                            colors = ButtonDefaults.buttonColors(MaterialTheme.colorScheme.primary)
                        ) {
                            Text("Audio Call")
                        }
                    }
                }
            }
        }
    }
}

// 🔑 Helper function to create a unique roomId for each pair of users
fun generateRoomId(contact: Contact): String {
    val currentUserId = "IKcr2GabXFa4srorVADeUit84ru1" // replace with FirebaseAuth.getInstance().currentUser?.uid
    return if (currentUserId < contact.phone) {
        "${currentUserId}_${contact.phone}"
    } else {
        "${contact.phone}_${currentUserId}"
    }
}
