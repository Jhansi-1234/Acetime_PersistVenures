package com.example.aisocialapp.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.aisocialapp.screens.RTCClient
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff

@Composable
fun CallScreen(
    navController: NavController,
    roomId: String
) {
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val rtcClient = remember { RTCClient(context, db, roomId) }

    var micEnabled by remember { mutableStateOf(true) }
    var callStatus by remember { mutableStateOf("Calling...") }

    // Init Audio Only
    LaunchedEffect(Unit) {
        rtcClient.initAudioOnly()
        rtcClient.createRoom() // Use joinRoom() for callee
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxHeight()
        ) {
            // ---------- Title & Status ----------
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Voice Call",
                    color = Color.White,
                    fontSize = 28.sp,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = callStatus,
                    color = Color.Gray,
                    fontSize = 16.sp
                )
            }

            // ---------- Call Controls ----------
            Row(
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                // Mic Button (Neumorphic)
                IconButton(
                    onClick = {
                        micEnabled = !micEnabled
                        rtcClient.toggleMic(micEnabled)
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(8.dp, CircleShape)
                        .background(Color(0xFF1E1E1E), CircleShape)
                ) {
                    Icon(
                        imageVector = if (micEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                        contentDescription = "Toggle Mic",
                        tint = if (micEnabled) Color(0xFF4CAF50) else Color.Red,
                        modifier = Modifier.size(40.dp)
                    )
                }

                // End Call Button (Red)
                IconButton(
                    onClick = {
                        rtcClient.endCall()
                        navController.popBackStack()
                    },
                    modifier = Modifier
                        .size(80.dp)
                        .shadow(8.dp, CircleShape)
                        .background(Color(0xFFD32F2F), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }
            }
        }
    }
}
