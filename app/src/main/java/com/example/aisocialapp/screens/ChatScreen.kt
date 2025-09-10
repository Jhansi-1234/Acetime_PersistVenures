@file:OptIn(ExperimentalFoundationApi::class)

package com.example.aisocialapp.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    navController: NavController,
    contactUid: String,
    contactName: String
) {
    val db = FirebaseFirestore.getInstance()
    val auth = FirebaseAuth.getInstance()
    val user = auth.currentUser
    val coroutineScope = rememberCoroutineScope()

    if (user == null) return // Ensure user is logged in

    // ✅ Unique chatId for two users
    val chatId = if (user.uid < contactUid) {
        "${user.uid}_$contactUid"
    } else {
        "${contactUid}_${user.uid}"
    }

    // Firestore collection for messages
    val messagesCollection = db.collection("privateChats")
        .document(chatId)
        .collection("messages")

    var messages by remember { mutableStateOf(listOf<Message>()) }
    var message by remember { mutableStateOf("") }
    var replyToMessage by remember { mutableStateOf<Message?>(null) }

    val listState = rememberLazyListState()

    // 🔥 Real-time listener for messages
    LaunchedEffect(chatId) {
        messagesCollection
            .orderBy("timestamp")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    messages = snapshot.documents.map { doc ->
                        doc.toObject(Message::class.java)!!.copy(
                            id = doc.id // preserve Firestore doc ID
                        )
                    }
                }
            }
    }

    // Auto-scroll to latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    // Send normal message
    fun sendMessage() {
        if (message.isNotBlank()) {
            val msgMap = mapOf(
                "text" to message.trim(),
                "sender" to (user.email ?: "Unknown"),
                "senderUid" to user.uid,
                "recipient" to contactUid,
                "replyTo" to replyToMessage?.text,
                "timestamp" to FieldValue.serverTimestamp()
            )
            coroutineScope.launch {
                messagesCollection.add(msgMap)
                message = ""
                replyToMessage = null
            }
        }
    }

    // Send broadcast message (long press)
    fun sendMessageToAll() {
        if (message.isNotBlank()) {
            val msgMap = mapOf(
                "text" to message.trim(),
                "sender" to (user.email ?: "Unknown"),
                "senderUid" to user.uid,
                "recipient" to "all", // broadcast
                "replyTo" to replyToMessage?.text,
                "timestamp" to FieldValue.serverTimestamp()
            )
            coroutineScope.launch {
                messagesCollection.add(msgMap)
                message = ""
                replyToMessage = null
            }
        }
    }
    fun deleteMessageForEveryone(messageId: String) {
        messagesCollection.document(messageId)
            .update(
                mapOf(
                    "text" to "🚫 This message was deleted",
                    "deleted" to true
                )
            )
    }


    // ---------- UI ----------
    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("Chat with $contactName", style = MaterialTheme.typography.titleLarge)

        // Message list
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f)
        ) {
            items(messages) { msg ->
                val isOwnMessage = msg.senderUid == user.uid

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .combinedClickable(
                            onClick = { replyToMessage = msg },
                            onLongClick = {
                                if (isOwnMessage) {
                                    // show confirm delete dialog
                                    coroutineScope.launch {
                                        deleteMessageForEveryone(msg.id)
                                    }
                                }
                            }
                        ),
                    horizontalAlignment = if (isOwnMessage) Alignment.End else Alignment.Start
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isOwnMessage)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.surfaceVariant
                        ),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            if (!isOwnMessage) {
                                Text(msg.sender ?: "Unknown", style = MaterialTheme.typography.labelMedium)
                            }
                            if (msg.replyTo != null) {
                                Text("↪ ${msg.replyTo}", style = MaterialTheme.typography.labelSmall)
                            }

                            // 🔥 Check if deleted
                            if (msg.deleted) {
                                Text("🚫 This message was deleted", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            } else {
                                Text(msg.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

        }

        // Reply preview
        if (replyToMessage != null) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Replying to: ${replyToMessage!!.text.take(30)}...",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
                TextButton(onClick = { replyToMessage = null }) {
                    Text("Cancel")
                }
            }
        }

        // Send box
        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = message,
                onValueChange = { message = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Button(
                onClick = { sendMessage() },
                modifier = Modifier.combinedClickable(
                    onClick = { sendMessage() },
                    onLongClick = { sendMessageToAll() }
                )
            ) {
                Text("Send")
            }
        }
    }
}
