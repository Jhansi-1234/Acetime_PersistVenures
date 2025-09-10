package com.example.aisocialapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aisocialapp.screens.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.example.aisocialapp.screens.Contact
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


sealed class Screen(val route: String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object MessagesHome : Screen("messagesHome")
    object UserList : Screen("userList")
    object Dreamweaver : Screen("dreamweaver")
    object Connect : Screen("connect_screen")
    object DreamweaverCall : Screen("dreamweaver_call/{roomId}/{mode}") {
        fun create(roomId: String, mode: String) = "dreamweaver_call/$roomId/$mode"
    }

    object GroupChatList : Screen("groupChatList")
    object GroupChat : Screen("groupChat/{groupId}") {
        fun createRoute(groupId: String) = "groupChat/$groupId"
    }
    object CallAction : Screen("callAction")
    object Call : Screen("call_screen/{roomId}") {
        fun createRoute(roomId: String) = "call_screen/$roomId"
    }

    object Chat : Screen("chat_screen/{contactUid}/{contactName}") {
        fun createRoute(contactUid: String, contactName: String) =
            "chat_screen/$contactUid/$contactName"
    }
    object ContactChat : Screen("contact_chat_screen/{phone}") {
        fun createRoute(phone: String) = "contact_chat_screen/$phone"
    }
    object AudioCallList : Screen("audio_call_list")

    object Contacts : Screen("contacts")
    object PrivateChatList : Screen("privateChatList")
    object AudioContacts : Screen("audio_contacts")
    object AudioCall : Screen("audio_call/{roomId}/{phone}") {
        fun createRoute(roomId: String, phone: String) = "audio_call/$roomId/$phone"
    }
}

@Composable
fun NavGraph() {
    val navController: NavHostController = rememberNavController()
    val context = LocalContext.current
    val db = FirebaseFirestore.getInstance()
    val contacts = listOf<Contact>()

    // ✅ Shared RTC client with required params
    val rtcClient = remember {
        RTCClient(
            context = context,
            db = db,
            roomId = "default_room" // TODO: replace with dynamic roomId
        )
    }

    // ✅ Keep me signed in logic
    val auth = FirebaseAuth.getInstance()
    val startDestination = if (auth.currentUser != null) {
        Screen.Dashboard.route
    } else {
        Screen.Welcome.route
    }

    NavHost(navController = navController, startDestination = startDestination) {

        // ---------- Authentication ----------
        composable(Screen.Welcome.route) { WelcomeScreen(navController) }
        composable(Screen.Login.route) { LoginScreen(navController) }
        composable(Screen.Register.route) { RegisterScreen(navController) }
        composable(Screen.Dashboard.route) { DashboardScreen(navController) }

        // ---------- Messaging ----------
        composable(Screen.MessagesHome.route) { MessagesHomeScreen(navController) }
        composable(Screen.UserList.route) { UserListScreen(navController) }
        composable(Screen.PrivateChatList.route) { PrivateChatListScreen(navController) }

        // ---------- Private Chat ----------
        composable(Screen.Chat.route) { backStackEntry ->
            val contactUid = backStackEntry.arguments?.getString("contactUid") ?: ""
            val contactName = backStackEntry.arguments?.getString("contactName") ?: ""
            ChatScreen(navController, contactUid, contactName)
        }

        // ---------- Group Chats ----------
        composable(Screen.GroupChatList.route) {
            GroupChatListScreen(
                navController = navController,
                db = db,
                contacts = contacts
            )
        }
        composable(Screen.GroupChat.route) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getString("groupId") ?: ""
            GroupChatScreen(navController, groupId)
        }

        // ---------- Calls ----------
        composable(Screen.CallAction.route) {
            CallActionScreen(navController, rtcClient)
        }

        composable(Screen.Call.route) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            CallScreen(navController, roomId)
        }

        composable(Screen.DreamweaverCall.route) { backStackEntry ->
            val roomId = backStackEntry.arguments?.getString("roomId") ?: ""
            val mode = backStackEntry.arguments?.getString("mode") ?: ""
            DreamweaverCallScreen(navController, roomId, mode)
        }

        // ---------- Connect ----------
        // ---------- Connect ----------
        composable(Screen.Connect.route) {
            val viewModel: ConnectViewModel = viewModel()
            ConnectScreen(navController, viewModel)
        }

        // ---------- Contacts ----------
        composable(Screen.Contacts.route) {
            ContactsScreen(navController)
        }
        composable(Screen.AudioContacts.route) {  // Use AudioContacts route
            // Fetch contacts from Firestore
            val db = FirebaseFirestore.getInstance()
            val currentUser = FirebaseAuth.getInstance().currentUser
            var contacts by remember { mutableStateOf<List<Contact>>(emptyList()) }

            LaunchedEffect(currentUser) {
                currentUser?.let { user ->
                    db.collection("users").document(user.uid)
                        .addSnapshotListener { snapshot, _ ->
                            if (snapshot != null && snapshot.exists()) {
                                val userObj = snapshot.toObject(User::class.java)
                                contacts = userObj?.contacts ?: emptyList()
                            }
                        }
                }
            }

            AudioCallListScreen(navController = navController, contacts = contacts)
        }
        composable("view_saved_contexts") {
            val viewModel: ConnectViewModel = viewModel()
            SavedContextsScreen(navController, viewModel)
        }

        // ---------- Optional Contact Chat ----------
        composable(Screen.ContactChat.route) { backStackEntry ->
            val phone = backStackEntry.arguments?.getString("phone") ?: ""
            ContactChatScreen(navController = navController, phone = phone)
        }

    }
}
