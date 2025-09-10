package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.aisocialapp.navigation.Screen
import com.example.aisocialapp.screens.RTCClient

@Composable
fun CallActionScreen(
    navController: NavController,
    rtcClient: RTCClient
) {
    Button(onClick = {
        val roomId = "room_${System.currentTimeMillis()}"
        rtcClient.initAudioOnly()
        rtcClient.createRoom()
        navController.navigate(Screen.Call.createRoute(roomId))
    }) {
        Text("Start Audio Call")
    }
}
