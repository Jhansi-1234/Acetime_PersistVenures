@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.aisocialapp.screens

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.navigation.Screen

@Composable
fun MessagesHomeScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Messages") }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Button(
                onClick = {
                    // ✅ Go to GroupChatList instead of directly GroupChat
                    navController.navigate(Screen.GroupChatList.route)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Group Chat")
            }

            Button(
                onClick = {
                    Log.d("MessagesHomeScreen", "PrivateChat button clicked")
                    navController.navigate(Screen.PrivateChatList.route)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Text("Private Chat")
            }


        }
    }
}

