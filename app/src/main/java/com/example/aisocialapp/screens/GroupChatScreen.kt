@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.example.aisocialapp.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.aisocialapp.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun GroupChatScreen(
    navController: NavHostController,
    groupId: String
) {
    val db = FirebaseFirestore.getInstance()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var messages by remember { mutableStateOf<List<Message>>(emptyList()) }
    var messageText by remember { mutableStateOf("") }
    var replyTo by remember { mutableStateOf<Message?>(null) }
    var selectedMessage by remember { mutableStateOf<Message?>(null) }

    // ✅ Load messages in real time
    LaunchedEffect(groupId) {
        db.collection("groups")
            .document(groupId)
            .collection("messages")
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    messages = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Message::class.java)?.copy(id = doc.id)
                    }
                }
            }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Group Chat", style = MaterialTheme.typography.titleLarge)
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Column {
                // Reply preview
                replyTo?.let {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Replying to: ${it.text}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            TextButton(onClick = { replyTo = null }) {
                                Text("Cancel")
                            }
                        }
                    }
                }

                // Modern input bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...") },
                        colors = TextFieldDefaults.colors(
                            unfocusedContainerColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            disabledContainerColor = Color.Transparent
                        )
                    )
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                val msg = hashMapOf(
                                    "text" to messageText.trim(),
                                    "senderUid" to currentUserId,
                                    "timestamp" to FieldValue.serverTimestamp(),
                                    "deleted" to false
                                )
                                replyTo?.let { msg["replyTo"] = it.text }
                                db.collection("groups").document(groupId)
                                    .collection("messages")
                                    .add(msg)
                                messageText = ""
                                replyTo = null
                            }
                        },
                        modifier = Modifier
                            .padding(end = 4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            reverseLayout = true // newest at bottom
        ) {
            items(messages.reversed()) { msg ->
                GroupMessageBubble(
                    message = msg,
                    isMine = msg.senderUid == currentUserId,
                    onLongPress = { selectedMessage = msg }
                )
            }
        }
    }

    // ✅ Action dialog
    selectedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { selectedMessage = null },
            title = { Text("Message options") },
            text = { Text(msg.text) },
            confirmButton = {
                Column {
                    TextButton(onClick = {
                        replyTo = msg
                        selectedMessage = null
                    }) { Text("Reply") }

                    if (msg.senderUid == currentUserId) {
                        TextButton(onClick = {
                            db.collection("groups").document(groupId)
                                .collection("messages").document(msg.id)
                                .update(
                                    mapOf(
                                        "deleted" to true,
                                        "text" to "This message was deleted"
                                    )
                                )
                            selectedMessage = null
                        }) {
                            Text("Delete for all")
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedMessage = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun GroupMessageBubble(
    message: Message,
    isMine: Boolean,
    onLongPress: () -> Unit
) {
    val bubbleColor = if (isMine) Color(0xFFDCF8C6) else Color.White
    val textColor = if (isMine) Color.Black else Color.DarkGray

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = bubbleColor,
            shape = RoundedCornerShape(16.dp),
            tonalElevation = 2.dp,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongPress
                )
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                // Show reply reference if exists
                message.replyTo?.let {
                    Text(
                        "↪ $it",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                // Text or deleted message
                Text(
                    text = if (message.deleted) "This message was deleted" else message.text,
                    color = if (message.deleted) Color.Gray else textColor,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

