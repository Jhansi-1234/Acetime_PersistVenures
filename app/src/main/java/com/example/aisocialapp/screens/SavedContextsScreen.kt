package com.example.aisocialapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.runtime.LaunchedEffect

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun SavedContextsScreen(navController: NavController, viewModel: ConnectViewModel) {
//    val savedContexts by viewModel.savedContexts.collectAsState()
//
//    LaunchedEffect(Unit) {
//        viewModel.loadSavedContexts()
//    }
//
//    Scaffold(
//        topBar = {
//            TopAppBar(
//                title = { Text("Saved Contexts") },
//                navigationIcon = {
//                    IconButton(onClick = { navController.popBackStack() }) {
//                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
//                    }
//                }
//            )
//        },
//        content = { innerPadding ->
//            LazyColumn(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(innerPadding)
//                    .padding(16.dp)
//            ) {
//                items(savedContexts) { contextItem ->
//                    Card(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 6.dp),
//                        elevation = CardDefaults.cardElevation(4.dp)
//                    ) {
//                        Column(
//                            modifier = Modifier.padding(16.dp)
//                        ) {
//                            Text("Name: ${contextItem.contact.name}")
//                            Text("Phone: ${contextItem.contact.phone}")
//                            Text("Context: ${contextItem.context}")
//
//                            Spacer(modifier = Modifier.height(8.dp))
//
//                            Button(
//                                onClick = {
//                                    // Remove from UI immediately
//                                    viewModel.removeContextLocally(contextItem.id)
//                                    // Delete from database asynchronously
//                                    viewModel.deleteContext(contextItem.id)
//                                },
//                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
//                            ) {
//                                Text("Delete", color = MaterialTheme.colorScheme.onError)
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    )
//}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedContextsScreen(navController: NavController, viewModel: ConnectViewModel) {
    val savedContexts by viewModel.savedContexts.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadSavedContexts()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Saved Contexts") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        content = { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                items(savedContexts) { contextItem ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Name: ${contextItem.contact.name}")
                            Text("Phone: ${contextItem.contact.phone}")
                            Text("Context: ${contextItem.context}")

                            Spacer(modifier = Modifier.height(8.dp))

                            // Delete Button
                            Button(
                                onClick = {
                                    // Use uid as unique identifier
                                    viewModel.removeContextLocally(contextItem.contact.uid)
                                    viewModel.deleteContext(contextItem.contact.uid)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Delete", color = MaterialTheme.colorScheme.onError)
                            }
                        }
                    }
                }
            }
        }
    )
}





