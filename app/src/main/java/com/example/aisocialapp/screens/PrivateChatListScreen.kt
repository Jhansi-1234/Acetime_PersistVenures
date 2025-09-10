@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.aisocialapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PrivateChatListScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    // Real-time listener for user's contacts
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            db.collection("users").document(user.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val userObj = snapshot.toObject(User::class.java)
                        contacts = userObj?.contacts ?: emptyList()
                        isLoading = false
                    } else {
                        isLoading = false
                    }
                }
        } ?: run { isLoading = false }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Private Chats") }) }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                contacts.isEmpty() -> {
                    Text("No contacts found", modifier = Modifier.align(Alignment.Center))
                }
                else -> {
                    LazyColumn {
                        items(contacts) { contact ->
                            ContactItem(
                                contact = contact,
                                onClick = {
                                    navController.navigate(
                                        Screen.Chat.createRoute(contact.phone, contact.name)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ContactItem(contact: Contact, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(text = contact.name, style = MaterialTheme.typography.titleMedium)
            Text(text = contact.phone, style = MaterialTheme.typography.bodySmall)
        }
    }
}
