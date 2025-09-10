package com.example.aisocialapp.screens


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ConnectViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _contacts = MutableStateFlow<List<Contact>>(emptyList())
    val contacts: StateFlow<List<Contact>> = _contacts

    private val _savedContexts = MutableStateFlow<List<ContactWithContext>>(emptyList())
    val savedContexts: StateFlow<List<ContactWithContext>> = _savedContexts

    fun loadContacts() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val userObj = snapshot.toObject(User::class.java)
                    _contacts.value = userObj?.contacts ?: emptyList()
                }
            }
    }

    fun addContext(contact: Contact, context: String) {
        val uid = auth.currentUser?.uid ?: return
        val contactWithContext = ContactWithContext(contact, context)

        // Save in Firestore in a separate field/collection
        db.collection("users").document(uid)
            .update("savedContexts", FieldValue.arrayUnion(contactWithContext))
            .addOnSuccessListener {
                _savedContexts.value = _savedContexts.value + contactWithContext
            }
    }

    fun loadSavedContexts() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {
                    val contexts = snapshot.get("savedContexts") as? List<Map<String, Any>> ?: emptyList()
                    _savedContexts.value = contexts.mapNotNull {
                        val name = it["contact"]?.let { (it as Map<*, *>)["name"] as? String }
                        val phone = it["contact"]?.let { (it as Map<*, *>)["phone"] as? String }
                        val ctx = it["context"] as? String
                        if (name != null && phone != null && ctx != null) {
                            ContactWithContext(Contact(name = name, phone = phone), ctx)
                        } else null
                    }
                }
            }
    }
    fun removeContextLocally(uid: String) {
        _savedContexts.value = _savedContexts.value.filter { it.contact.uid != uid }
    }

    fun deleteContext(uid: String) {
        val currentUserUid = auth.currentUser?.uid ?: return

        // Get the current list of saved contexts
        val contextToDelete = _savedContexts.value.find { it.contact.uid == uid } ?: return

        // Remove from Firestore array
        db.collection("users").document(currentUserUid)
            .update("savedContexts", FieldValue.arrayRemove(contextToDelete))
            .addOnSuccessListener {
                // Optionally, log success
            }
            .addOnFailureListener { e ->
                // Optionally, log failure
            }
    }
}




