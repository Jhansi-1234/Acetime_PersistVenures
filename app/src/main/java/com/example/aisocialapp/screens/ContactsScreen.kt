package com.example.aisocialapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.screens.User
import com.example.aisocialapp.navigation.Screen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser
    var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var showAddDialog by remember { mutableStateOf(false) }

    // Real-time listener for user's contacts
    LaunchedEffect(currentUser) {
        currentUser?.let { user ->
            db.collection("users").document(user.uid)
                .addSnapshotListener { snapshot, _ ->
                    if (snapshot != null && snapshot.exists()) {
                        val userObj = snapshot.toObject(User::class.java)
                        contacts = userObj?.contacts ?: emptyList()
                    }
                    isLoading = false
                }
        } ?: run { isLoading = false }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Saved Contacts") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Contact")
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)) {

            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                contacts.isEmpty() -> Text("No contacts found", modifier = Modifier.align(Alignment.Center))
                else -> {
                    LazyColumn {
                        items(contacts) { contact ->
                            ContactItem(
                                contact = contact,
                                onClick = {
                                    navController.navigate(
                                        Screen.Chat.createRoute(contact.phone, contact.name)
                                    )
                                },
                                onDelete = {
                                    currentUser?.let { user ->
                                        db.collection("users").document(user.uid)
                                            .update("contacts", FieldValue.arrayRemove(contact))
                                    }
                                    contacts = contacts.toMutableList().also { it.remove(contact) }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddContactDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { newContact ->
                currentUser?.let { user ->
                    db.collection("users").document(user.uid)
                        .update("contacts", FieldValue.arrayUnion(newContact))
                }
                // Update UI immediately
                contacts = contacts.toMutableList().also { it.add(newContact) }
            }
        )
    }
}

@Composable
fun ContactItem(contact: Contact, onClick: () -> Unit, onDelete: () -> Unit) {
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
        IconButton(onClick = { onDelete() }) {
            Icon(Icons.Default.Delete, contentDescription = "Delete Contact")
        }
    }
}

@Composable
fun AddContactDialog(onDismiss: () -> Unit, onAdd: (Contact) -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = { onDismiss() },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && phone.isNotBlank()) {
                    onAdd(Contact(
                        name = name.trim(),
                        phone = phone.trim(),
                        uid = "" // optional, can generate UID if needed
                    ))
                    onDismiss()
                }
            }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = { onDismiss() }) { Text("Cancel") }
        },
        title = { Text("New Contact") },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone") },
                    singleLine = true
                )
            }
        }
    )
}
