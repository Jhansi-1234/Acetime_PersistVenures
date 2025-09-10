package com.example.aisocialapp.models

import com.google.firebase.Timestamp
import java.util.Date

data class Message(
    val id: String = "",
    val text: String = "",
    val sender: String? = null,
    val senderUid: String? = null,
    val replyTo: String? = null,
    val recipient: String? = null,
    val timestamp: Any? = null,
    val deleted: Boolean = false
) {
    fun toTimestamp(): Timestamp? {
        return when (timestamp) {
            is Timestamp -> timestamp
            is Long -> {
                // Firestore usually stores in milliseconds
                val millis = if (timestamp < 10000000000L) {
                    // probably seconds → convert to millis
                    timestamp * 1000
                } else {
                    // already millis
                    timestamp
                }
                Timestamp(Date(millis))
            }
            else -> null
        }
    }
}
