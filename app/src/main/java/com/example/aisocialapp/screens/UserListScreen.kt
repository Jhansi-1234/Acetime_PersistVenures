package com.example.aisocialapp.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.auth.FirebaseAuth

data class AppUser(
    val uid: String = "",
    val name: String = "",
    val email: String = ""
)

@Composable
fun UserListScreen(navController: NavController) {
    val db = FirebaseFirestore.getInstance()
    var users by remember { mutableStateOf(listOf<AppUser>()) }
    val currentUid = FirebaseAuth.getInstance().currentUser?.uid

    LaunchedEffect(Unit) {
        db.collection("users")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    users = snapshot.documents
                        .mapNotNull { it.toObject(AppUser::class.java) }
                        .filter { it.uid != currentUid } // exclude self
                }
            }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Select a user to chat privately", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))
        LazyColumn {
            items(users) { user ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            // Navigate to Private Chat screen
                            navController.navigate("privateChat/${user.uid}/${user.name}")
                        }
                        .padding(12.dp)
                ) {
                    Text(user.name)
                }
            }
        }
    }
}
