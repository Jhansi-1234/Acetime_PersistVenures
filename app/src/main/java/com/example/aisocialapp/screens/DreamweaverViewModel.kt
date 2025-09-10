package com.example.aisocialapp.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.webrtc.SurfaceViewRenderer

enum class CallMode { CREATE, JOIN }

class DreamweaverViewModel : ViewModel() {
    private val _images = MutableStateFlow<List<String>>(emptyList())
    val images: StateFlow<List<String>> = _images

    private var rtc: RTCClient? = null
    private val db by lazy { FirebaseFirestore.getInstance() }

    fun startCall(
        mode: CallMode,
        roomId: String,
        context: Context,
        localRenderer: SurfaceViewRenderer,
        remoteRenderer: SurfaceViewRenderer
    ) {
        val client = RTCClient(context, db, roomId)
        client.init(localRenderer, remoteRenderer)
        if (mode == CallMode.CREATE) client.createRoom() else client.joinRoom()
        rtc = client
    }

    fun hangUp() {
        rtc?.endCall()
        rtc = null
    }

    fun addImage(url: String) {
        _images.update { it + url }
    }

    // Replace this with your real AI image service later
    fun generateAiImage(prompt: String) {
        viewModelScope.launch {
            val url = "https://picsum.photos/512/512?random=${System.currentTimeMillis()}"
            _images.update { it + url }
        }
    }
}
