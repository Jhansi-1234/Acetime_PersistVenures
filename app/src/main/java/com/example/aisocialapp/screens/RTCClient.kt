package com.example.aisocialapp.screens

import android.content.Context
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.webrtc.*
import java.nio.ByteBuffer

class RTCClient(
    private val context: Context,
    private val db: FirebaseFirestore,
    private val roomId: String
) : PeerConnection.Observer {

    private val scope = CoroutineScope(Dispatchers.Main)

    private val eglBase: EglBase = EglBase.create()
    private lateinit var peerConnectionFactory: PeerConnectionFactory
    private var peerConnection: PeerConnection? = null

    private var videoCapturer: VideoCapturer? = null
    private var videoSource: VideoSource? = null
    private var audioSource: AudioSource? = null

    private var localVideoTrack: VideoTrack? = null
    private var localAudioTrack: AudioTrack? = null

    private var localRenderer: SurfaceViewRenderer? = null
    private var remoteRenderer: SurfaceViewRenderer? = null

    // ✅ DataChannel (for messages + AI overlay)
    private var localDataChannel: DataChannel? = null
    private var remoteDataChannel: DataChannel? = null

    // ✅ Callbacks for transcription, AI summaries, in-call messages
    var onTranscription: ((String) -> Unit)? = null
    var onAISummary: ((String) -> Unit)? = null
    var onDataMessage: ((String) -> Unit)? = null

    // 🔊 Init for Audio-only calls (no video setup)
    fun initAudioOnly() {
        val initOptions = PeerConnectionFactory.InitializationOptions
            .builder(context)
            .createInitializationOptions()
        PeerConnectionFactory.initialize(initOptions)

        val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
        val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)

        peerConnectionFactory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()

        // --- Audio Source + Track only ---
        audioSource = peerConnectionFactory.createAudioSource(MediaConstraints())
        localAudioTrack = peerConnectionFactory.createAudioTrack("LOCAL_AUDIO", audioSource)

        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
        )
        peerConnection = peerConnectionFactory.createPeerConnection(iceServers, this)

        localAudioTrack?.let { peerConnection?.addTrack(it, listOf("stream")) }
    }

    // 🎥 Init for Video + Audio calls
    fun init(local: SurfaceViewRenderer, remote: SurfaceViewRenderer) {
        localRenderer = local
        remoteRenderer = remote

        local.init(eglBase.eglBaseContext, null)
        local.setMirror(true)
        remote.init(eglBase.eglBaseContext, null)

        val initOptions = PeerConnectionFactory.InitializationOptions
            .builder(context)
            .createInitializationOptions()
        PeerConnectionFactory.initialize(initOptions)

        val encoderFactory = DefaultVideoEncoderFactory(eglBase.eglBaseContext, true, true)
        val decoderFactory = DefaultVideoDecoderFactory(eglBase.eglBaseContext)

        peerConnectionFactory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(encoderFactory)
            .setVideoDecoderFactory(decoderFactory)
            .createPeerConnectionFactory()

        val cameraEnumerator = Camera2Enumerator(context)
        val deviceName = cameraEnumerator.deviceNames.firstOrNull { cameraEnumerator.isFrontFacing(it) }
            ?: cameraEnumerator.deviceNames.first()

        videoCapturer = cameraEnumerator.createCapturer(deviceName, null)
        videoSource = peerConnectionFactory.createVideoSource(false)
        val surfaceHelper = SurfaceTextureHelper.create("CaptureThread", eglBase.eglBaseContext)
        videoCapturer?.initialize(surfaceHelper, context, videoSource!!.capturerObserver)
        videoCapturer?.startCapture(720, 1280, 30)

        localVideoTrack = peerConnectionFactory.createVideoTrack("LOCAL_VIDEO", videoSource)
        localVideoTrack?.addSink(local)

        audioSource = peerConnectionFactory.createAudioSource(MediaConstraints())
        localAudioTrack = peerConnectionFactory.createAudioTrack("LOCAL_AUDIO", audioSource)

        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer()
        )

        peerConnection = peerConnectionFactory.createPeerConnection(iceServers, this)

        localVideoTrack?.let { peerConnection?.addTrack(it, listOf("stream")) }
        localAudioTrack?.let { peerConnection?.addTrack(it, listOf("stream")) }
    }

    /** Caller creates room (video offer) */
    fun createRoom(onReady: () -> Unit = {}) {
        createRoomInternal(video = true, onReady = onReady)
    }

    /** Callee joins room (video) */
    fun joinRoom(onReady: () -> Unit = {}) {
        joinRoomInternal(video = true, onReady = onReady)
    }

    /** Caller creates room (audio-only offer) */
    fun createRoomAudio(onReady: () -> Unit = {}) {
        createRoomInternal(video = false, onReady = onReady)
    }

    /** Callee joins room (audio-only) */
    fun joinRoomAudio(onReady: () -> Unit = {}) {
        joinRoomInternal(video = false, onReady = onReady)
    }

    // ✅ DataChannel setup
    private fun createDataChannel() {
        val init = DataChannel.Init()
        localDataChannel = peerConnection?.createDataChannel("ai_channel", init)
        localDataChannel?.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(prev: Long) {}
            override fun onStateChange() {}
            override fun onMessage(buffer: DataChannel.Buffer) {
                val bytes = ByteArray(buffer.data.remaining())
                buffer.data.get(bytes)
                val message = String(bytes, Charsets.UTF_8)
                onDataMessage?.invoke(message)
            }
        })
    }

    fun sendMessage(message: String) {
        val buffer = DataChannel.Buffer(
            ByteBuffer.wrap(message.toByteArray(Charsets.UTF_8)), false
        )
        localDataChannel?.send(buffer)
    }

    // ✅ Live transcription (stubbed for now)
    fun startTranscription() {
        scope.launch {
            onTranscription?.invoke("🔊 Live transcription started (replace with real STT)")
        }
    }

    // ✅ AI summary generator
    fun generateSummary(contactId: String) {
        scope.launch {
            val fakeSummary = "AI summary of conversation with $contactId"
            onAISummary?.invoke(fakeSummary)

            db.collection("contacts")
                .document(contactId)
                .collection("summaries")
                .add(
                    mapOf(
                        "summary" to fakeSummary,
                        "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                    )
                )
        }
    }

    private fun createRoomInternal(video: Boolean, onReady: () -> Unit) {
        val pc = peerConnection ?: return
        createDataChannel() // ✅ attach data channel for caller

        val roomRef = db.collection("calls").document(roomId)

        val sdpConstraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", video.toString()))
        }

        pc.createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(desc: SessionDescription) {
                pc.setLocalDescription(SdpObserverAdapter(), desc)
                val roomWithOffer = hashMapOf(
                    "offer" to mapOf("type" to desc.type.canonicalForm(), "sdp" to desc.description),
                    "createdAt" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                )
                roomRef.set(roomWithOffer)

                db.collection("calls").document(roomId).collection("callerCandidates")
                onReady()

                roomRef.addSnapshotListener { snap, _ ->
                    val answerMap = snap?.get("answer") as? Map<*, *>
                    if (answerMap != null && pc.remoteDescription == null) {
                        val answer = SessionDescription(
                            SessionDescription.Type.ANSWER,
                            answerMap["sdp"] as String
                        )
                        pc.setRemoteDescription(SdpObserverAdapter(), answer)
                    }
                }

                roomRef.collection("calleeCandidates").addSnapshotListener { s, _ ->
                    s?.documentChanges?.forEach {
                        val d = it.document
                        val cand = IceCandidate(
                            d.getString("sdpMid"),
                            (d.getLong("sdpMLineIndex") ?: 0L).toInt(),
                            d.getString("candidate")
                        )
                        pc.addIceCandidate(cand)
                    }
                }
            }
        }, sdpConstraints)
    }

    private fun joinRoomInternal(video: Boolean, onReady: () -> Unit) {
        val pc = peerConnection ?: return
        val roomRef = db.collection("calls").document(roomId)

        roomRef.get().addOnSuccessListener { doc ->
            val offer = doc.get("offer") as Map<*, *>
            val offerDesc = SessionDescription(
                SessionDescription.Type.OFFER,
                offer["sdp"] as String
            )
            pc.setRemoteDescription(SdpObserverAdapter(), offerDesc)

            val sdpConstraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", video.toString()))
            }

            pc.createAnswer(object : SdpObserverAdapter() {
                override fun onCreateSuccess(desc: SessionDescription) {
                    pc.setLocalDescription(SdpObserverAdapter(), desc)
                    roomRef.update(
                        "answer",
                        mapOf("type" to desc.type.canonicalForm(), "sdp" to desc.description)
                    )
                    onReady()
                }
            }, sdpConstraints)

            roomRef.collection("callerCandidates").addSnapshotListener { s, _ ->
                s?.documentChanges?.forEach {
                    val d = it.document
                    val cand = IceCandidate(
                        d.getString("sdpMid"),
                        (d.getLong("sdpMLineIndex") ?: 0L).toInt(),
                        d.getString("candidate")
                    )
                    pc.addIceCandidate(cand)
                }
            }
        }
    }

    fun toggleMic(enable: Boolean) {
        localAudioTrack?.setEnabled(enable)
    }

    fun endCall() {
        try {
            db.collection("calls").document(roomId).delete()
        } catch (_: Exception) { }
        videoCapturer?.stopCapture()
        localRenderer?.release()
        remoteRenderer?.release()
        peerConnection?.close()
        videoSource?.dispose()
        audioSource?.dispose()
        eglBase.release()
    }

    // ✅ End call + auto summary
    fun endCallWithSummary(contactId: String) {
        endCall()
        generateSummary(contactId)
    }

    override fun onIceCandidate(candidate: IceCandidate) {
        val pc = peerConnection ?: return
        scope.launch {
            val roomRef = db.collection("calls").document(roomId)
            val field = if (pc.localDescription?.type == SessionDescription.Type.OFFER)
                "callerCandidates" else "calleeCandidates"

            roomRef.collection(field).add(
                mapOf(
                    "candidate" to candidate.sdp,
                    "sdpMid" to candidate.sdpMid,
                    "sdpMLineIndex" to candidate.sdpMLineIndex
                )
            )
        }
    }

    override fun onAddStream(stream: MediaStream) {
        if (stream.videoTracks.isNotEmpty()) {
            val track = stream.videoTracks.first()
            remoteRenderer?.let { track.addSink(it) }
        }
        // ✅ For audio, playback is automatic
    }

    override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {}
    override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
    override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
    override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
    override fun onDataChannel(dc: DataChannel?) {
        remoteDataChannel = dc
        remoteDataChannel?.registerObserver(object : DataChannel.Observer {
            override fun onBufferedAmountChange(prev: Long) {}
            override fun onStateChange() {}
            override fun onMessage(buffer: DataChannel.Buffer) {
                val bytes = ByteArray(buffer.data.remaining())
                buffer.data.get(bytes)
                val message = String(bytes, Charsets.UTF_8)
                onDataMessage?.invoke(message)
            }
        })
    }
    override fun onRenegotiationNeeded() {}
    override fun onRemoveStream(stream: MediaStream?) {}
    override fun onConnectionChange(newState: PeerConnection.PeerConnectionState?) {}
    override fun onSelectedCandidatePairChanged(event: CandidatePairChangeEvent?) {}
    override fun onIceConnectionReceivingChange(p0: Boolean) {}
}

/** ✅ Helper class for SDP observer */
open class SdpObserverAdapter : SdpObserver {
    override fun onCreateSuccess(sdp: SessionDescription) {}
    override fun onSetSuccess() {}
    override fun onCreateFailure(error: String) {}
    override fun onSetFailure(error: String) {}
}
