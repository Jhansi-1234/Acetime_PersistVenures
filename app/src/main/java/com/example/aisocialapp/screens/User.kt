//package com.example.aisocialapp.models
//
//import com.example.aisocialapp.screens.Contact
//import com.google.firebase.firestore.IgnoreExtraProperties
//
//@IgnoreExtraProperties
//data class User(
//    val uid: String = "",
//    val name: String = "",
//    val phone: String = "",
//    val context: String = "",
//    val premium: Boolean = false,
//    val contacts: List<Contact> = emptyList()   // ✅ Add this
//)
package com.example.aisocialapp.screens

import com.example.aisocialapp.screens.Contact
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    val uid: String = "",
    val name: String = "",
    val phone: String = "",
    val context: String = "",
    val premium: Boolean = false,
    val contacts: List<Contact> = emptyList()
)
