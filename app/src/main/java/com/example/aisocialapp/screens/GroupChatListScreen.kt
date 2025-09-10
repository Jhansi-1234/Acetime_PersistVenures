package com.example.aisocialapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items


@Composable
fun GroupChatListScreen(
    navController: NavController,
    db: FirebaseFirestore,
    contacts: List<Contact>
) {
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var groups by remember { mutableStateOf<List<Map<String, Any>>>(emptyList()) }

    var showDialog by remember { mutableStateOf(false) }
    var groupName by remember { mutableStateOf("") }
    val selectedContacts = remember { mutableStateListOf<Contact>() }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var groupToDelete by remember { mutableStateOf<String?>(null) }

    // Load groups user is part of
    LaunchedEffect(currentUid) {
        db.collection("groups")
            .whereArrayContains("members", currentUid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    groups = snapshot.documents.mapNotNull { it.data?.plus("id" to it.id) }
                }
            }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "New Group")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Text(
                text = "Groups",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(16.dp)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(groups) { group ->
                    val groupId = group["id"] as String
                    val name = group["name"] as String

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f) // square card
                            .clickable { navController.navigate("groupChat/$groupId") },
                        elevation = CardDefaults.cardElevation(6.dp),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Icon(
                                imageVector = Icons.Default.Groups,
                                contentDescription = "Group Icon",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = name,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1
                            )
                            IconButton(
                                onClick = {
                                    groupToDelete = groupId
                                    showDeleteDialog = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete Group",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // ✅ Dialog for creating group
    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Create Group") },
            text = {
                Column {
                    OutlinedTextField(
                        value = groupName,
                        onValueChange = { groupName = it },
                        label = { Text("Group Name") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(12.dp))
                    Text("Select Contacts:")

                    LazyColumn(
                        modifier = Modifier.height(200.dp)
                    ) {
                        items(contacts) { contact ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (selectedContacts.contains(contact)) {
                                            selectedContacts.remove(contact)
                                        } else {
                                            selectedContacts.add(contact)
                                        }
                                    }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = selectedContacts.contains(contact),
                                    onCheckedChange = {
                                        if (it) selectedContacts.add(contact)
                                        else selectedContacts.remove(contact)
                                    }
                                )
                                Text("${contact.name} (${contact.phone})")
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (groupName.isNotBlank() && selectedContacts.isNotEmpty()) {
                            val groupData = hashMapOf(
                                "name" to groupName,
                                "createdBy" to currentUid,
                                "members" to listOf(currentUid) + selectedContacts.map { it.phone },
                                "timestamp" to FieldValue.serverTimestamp()
                            )
                            db.collection("groups").add(groupData)
                                .addOnSuccessListener { doc ->
                                    showDialog = false
                                    groupName = ""
                                    selectedContacts.clear()
                                    navController.navigate("groupChat/${doc.id}")
                                }
                        }
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // ✅ Delete confirmation dialog
    if (showDeleteDialog && groupToDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Group") },
            text = { Text("Are you sure you want to delete this group? This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        groupToDelete?.let { id ->
                            db.collection("groups").document(id).delete()
                        }
                        showDeleteDialog = false
                        groupToDelete = null
                    }
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
