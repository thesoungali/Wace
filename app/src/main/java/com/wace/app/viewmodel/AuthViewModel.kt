package com.wace.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.wace.app.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FieldValue
import com.wace.app.model.Invitation

class AuthViewModel : ViewModel() {
    private val auth = Firebase.auth
    private val db = Firebase.firestore

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser

    private val _invitations = MutableStateFlow<List<Invitation>>(emptyList())
    val invitations: StateFlow<List<Invitation>> = _invitations

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        checkUser()
    }

    private fun checkUser() {
        viewModelScope.launch {
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                val userDoc = db.collection("users").document(firebaseUser.uid).get().await()
                if (userDoc.exists()) {
                    _currentUser.value = userDoc.toObject(User::class.java)
                    listenForInvitations(firebaseUser.uid)
                } else {
                    // Create user doc if it doesn't exist but auth exists (shouldn't happen with correct flow)
                    val newUser = User(
                        uid = firebaseUser.uid,
                        displayName = firebaseUser.displayName ?: "",
                        email = firebaseUser.email ?: "",
                        photoUrl = firebaseUser.photoUrl?.toString() ?: ""
                    )
                    db.collection("users").document(firebaseUser.uid).set(newUser).await()
                    _currentUser.value = newUser
                }
            }
            _isLoading.value = false
        }
    }

    private fun listenForInvitations(uid: String) {
        db.collection("invitations")
            .whereEqualTo("receiverId", uid)
            .whereEqualTo("status", "PENDING")
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _invitations.value = it.toObjects(Invitation::class.java)
                }
            }
    }

    fun sendInvitation(targetUsername: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                val query = db.collection("users").whereEqualTo("username", targetUsername).get().await()
                if (query.isEmpty) {
                    onComplete(false, "Utilisateur non trouvé")
                    return@launch
                }
                
                val targetUser = query.documents[0].toObject(User::class.java)!!
                val currentUser = _currentUser.value ?: return@launch

                val invitation = Invitation(
                    senderId = currentUser.uid,
                    senderUsername = currentUser.username,
                    receiverId = targetUser.uid
                )
                
                db.collection("invitations").add(invitation).await()
                onComplete(true, null)
            } catch (e: Exception) {
                onComplete(false, e.message)
            }
        }
    }

    fun acceptInvitation(invitation: Invitation) {
        viewModelScope.launch {
            try {
                // Update invitation status
                db.collection("invitations").document(invitation.id).update("status", "ACCEPTED").await()
                
                // Add connections to both users
                db.collection("users").document(invitation.senderId)
                    .update("connections", FieldValue.arrayUnion(invitation.receiverId)).await()
                db.collection("users").document(invitation.receiverId)
                    .update("connections", FieldValue.arrayUnion(invitation.senderId)).await()
                
                // Update local state
                _currentUser.value = _currentUser.value?.let {
                    it.copy(connections = it.connections + invitation.senderId)
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }

    fun signInWithGoogle(idToken: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                val authResult = auth.signInWithCredential(credential).await()
                val firebaseUser = authResult.user
                
                if (firebaseUser != null) {
                    val userDoc = db.collection("users").document(firebaseUser.uid).get().await()
                    if (!userDoc.exists()) {
                        val newUser = User(
                            uid = firebaseUser.uid,
                            displayName = firebaseUser.displayName ?: "",
                            email = firebaseUser.email ?: "",
                            photoUrl = firebaseUser.photoUrl?.toString() ?: ""
                        )
                        db.collection("users").document(firebaseUser.uid).set(newUser).await()
                        _currentUser.value = newUser
                    } else {
                        _currentUser.value = userDoc.toObject(User::class.java)
                    }
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }

    fun setUsername(username: String, onComplete: (Boolean) -> Unit) {
        val uid = auth.currentUser?.uid ?: return
        viewModelScope.launch {
            try {
                db.collection("users").document(uid).update("username", username).await()
                _currentUser.value = _currentUser.value?.copy(username = username)
                onComplete(true)
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }
}
