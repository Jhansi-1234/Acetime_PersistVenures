package com.example.aisocialapp.screens

data class ContactWithContext(
    val contact: Contact,
    var context: String = "" // persistent per-contact memory for Connect
)