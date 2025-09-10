@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.models.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun PrivateChatScreen(
    navController: NavController,
    contactUid: String,
    contactName: String
) {
    val db = FirebaseFirestore.getInstance()
    val currentUser = FirebaseAuth.getInstance().currentUser ?: return
    val currentUid = currentUser.uid

    // Unique chatId
    val chatId = if (currentUid < contactUid) {
        "${currentUid}_$contactUid"
    } else {
        "${contactUid}_$currentUid"
    }

    val chatDoc = db.collection("privateChats").document(chatId)
    val messagesCollection = chatDoc.collection("messages")

    var messages by remember { mutableStateOf(listOf<Message>()) }
    var newMessage by remember { mutableStateOf("") }
    var isOtherTyping by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    var typingJob by remember { mutableStateOf<Job?>(null) }

    // Ensure chat doc exists
    LaunchedEffect(chatId) {
        chatDoc.get().addOnSuccessListener { doc ->
            if (!doc.exists()) {
                chatDoc.set(
                    mapOf(
                        "members" to listOf(currentUid, contactUid),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "typing" to mapOf(currentUid to false, contactUid to false)
                    )
                )
            }
        }
    }

    // Listen to chat messages in real-time
    LaunchedEffect(chatId) {
        messagesCollection.orderBy("timestamp").addSnapshotListener { snapshot, _ ->
            if (snapshot != null) {
                messages = snapshot.documents.mapNotNull { it.toObject(Message::class.java) }
            }
        }
    }

    // Listen to typing state
    LaunchedEffect(chatId) {
        chatDoc.addSnapshotListener { snapshot, _ ->
            if (snapshot != null && snapshot.exists()) {
                val typingMap = snapshot.get("typing") as? Map<String, Boolean>
                isOtherTyping = typingMap?.get(contactUid) == true
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(contactName)
                        if (isOtherTyping) {
                            Text("typing...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("< Back")
                    }
                }
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = newMessage,
                    onValueChange = {
                        newMessage = it

                        // Update typing = true
                        chatDoc.update("typing.$currentUid", true)

                        // Reset typing state after delay
                        typingJob?.cancel()
                        typingJob = scope.launch {
                            delay(1500)
                            chatDoc.update("typing.$currentUid", false)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type a message...") }
                )
                Button(
                    onClick = {
                        if (newMessage.isNotBlank()) {
                            val msg = mapOf(
                                "text" to newMessage,
                                "sender" to (currentUser.displayName ?: currentUser.email ?: "Unknown"),
                                "senderUid" to currentUid,
                                "recipient" to contactUid,
                                "timestamp" to FieldValue.serverTimestamp()
                            )
                            messagesCollection.add(msg)

                            // Reset typing = false after sending
                            chatDoc.update("typing.$currentUid", false)
                            newMessage = ""
                        }
                    }
                ) {
                    Text("Send")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            items(messages) { msg ->
                ChatBubble(msg, isMine = msg.senderUid == currentUid)
            }
        }
    }
}
@Composable
fun ChatBubble(message: Message, isMine: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (isMine) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            modifier = Modifier.widthIn(max = 250.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                if (!isMine) {
                    Text(
                        message.sender ?: "",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Text(message.text)
            }
        }
    }
}
