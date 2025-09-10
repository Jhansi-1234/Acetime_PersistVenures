
package com.example.aisocialapp.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberPermissionState
import org.webrtc.SurfaceViewRenderer
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.draw.clip
import com.google.accompanist.permissions.isGranted
import androidx.compose.material3.ExtendedFloatingActionButton

@OptIn(ExperimentalPermissionsApi::class)

@Composable
fun DreamweaverCallScreen(
    navController: NavController,
    roomId: String,
    mode: String,
    viewModel: DreamweaverViewModel = viewModel()
) {
    val context = LocalContext.current
    val images by viewModel.images.collectAsState()

    // Runtime permissions
    val camPerm = rememberPermissionState(Manifest.permission.CAMERA)
    val micPerm = rememberPermissionState(Manifest.permission.RECORD_AUDIO)

    LaunchedEffect(Unit) {
        if (!camPerm.status.isGranted) camPerm.launchPermissionRequest()
        if (!micPerm.status.isGranted) micPerm.launchPermissionRequest()
    }

    // WebRTC renderers
    val localRenderer = remember { SurfaceViewRenderer(context) }
    val remoteRenderer = remember { SurfaceViewRenderer(context) }

    // Start call once permissions are granted
    LaunchedEffect(camPerm.status.isGranted, micPerm.status.isGranted) {
        val granted = camPerm.status.isGranted &&
                micPerm.status.isGranted &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED &&
                ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            val callMode = if (mode == "CREATE") CallMode.CREATE else CallMode.JOIN
            viewModel.startCall(callMode, roomId, context, localRenderer, remoteRenderer)
        }
    }

    Box(Modifier.fillMaxSize()) {

        // Local user takes 3/4 screen
        AndroidView(
            factory = { localRenderer },
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.50f) // 3/4 of screen height
                .align(Alignment.TopCenter)
                .background(Color.DarkGray)
        )

        // Remote video takes 1/4 screen
        AndroidView(
            factory = { remoteRenderer },
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.50f) // 1/4 of screen height
                .align(Alignment.BottomCenter)
                .background(Color.Black)
        )

        // Generate image FAB
        ExtendedFloatingActionButton(
            onClick = { viewModel.generateAiImage("sketch during call") },
            icon = { Icon(Icons.Default.Add, contentDescription = "Generate") },
            text = { Text("Generate ✨") },
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        )

        // Images bottom sheet
        if (images.isNotEmpty()) {
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.92f))
                    .padding(8.dp)
            ) {
                Text("AI Dreamweaving", style = MaterialTheme.typography.titleMedium)
                LazyRow {
                    items(images) { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            modifier = Modifier
                                .size(120.dp)
                                .padding(4.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    }
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { viewModel.addImage("https://picsum.photos/400/200?random=${images.size}") }) {
                        Text("Add Sample")
                    }
                    TextButton(onClick = {
                        viewModel.hangUp()
                        navController.popBackStack()
                    }) { Text("Hang up") }
                }
            }
        }
    }
}
