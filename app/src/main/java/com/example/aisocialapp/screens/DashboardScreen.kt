

package com.example.aisocialapp.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.aisocialapp.navigation.Screen
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.firebase.auth.FirebaseAuth
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Acetime Features") },
                actions = {
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Dashboard.route) { inclusive = true }
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.Logout,
                            contentDescription = "Logout"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            // Grid layout (2 columns)
            Column(
                verticalArrangement = Arrangement.spacedBy(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Row 1
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FeatureButton(
                        icon = Icons.Default.Group,
                        text = "Messaging",
                        onClick = { navController.navigate(Screen.MessagesHome.route) }
                    )
                    FeatureButton(
                        icon = Icons.Default.Call,
                        text = "Audio Call",
                        onClick = { navController.navigate(Screen.AudioContacts.route) }
                    )

                }
                // Row 2
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FeatureButton(
                        icon = Icons.Default.AutoAwesome,
                        text = "Dreamweaver",
                        onClick = {
                            navController.navigate(Screen.DreamweaverCall.create("testroom",
                                "CREATE"))
                        }
                    )
                    FeatureButton(
                        icon = Icons.Default.PersonAdd,
                        text = "Connect",
                        onClick = { navController.navigate(Screen.Connect.route) }
                    )
                }
                // Row 3
                Row(
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    FeatureButton(
                        icon = Icons.Default.Contacts,
                        text = "Contacts",
                        onClick = { navController.navigate(Screen.Contacts.route) }
                    )
                }
            }
        }
    }
}
@Composable
fun FeatureButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(8.dp)
    ) {
        FilledIconButton(
            onClick = onClick,
            modifier = Modifier.size(72.dp)
        ) {
            Icon(icon, contentDescription = text, modifier = Modifier.size(32.dp))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}