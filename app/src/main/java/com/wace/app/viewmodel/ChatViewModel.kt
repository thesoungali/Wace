package com.wace.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.wace.app.model.Message
import com.wace.app.model.Chat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ChatViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages

    private val _chats = MutableStateFlow<List<Chat>>(emptyList())
    val chats: StateFlow<List<Chat>> = _chats

    fun loadChats() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("chats")
            .whereArrayContains("participants", uid)
            .orderBy("lastMessageTimestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _chats.value = it.toObjects(Chat::class.java)
                }
            }
    }

    fun loadMessages(chatId: String) {
        db.collection("chats").document(chatId).collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _messages.value = it.toObjects(Message::class.java)
                }
            }
    }

    fun sendMessage(chatId: String, content: String) {
        val uid = auth.currentUser?.uid ?: return
        val message = Message(
            senderId = uid,
            content = content
        )
        db.collection("chats").document(chatId).collection("messages").add(message)
        db.collection("chats").document(chatId).update(
            "lastMessage", content,
            "lastMessageTimestamp", com.google.firebase.Timestamp.now()
        )
    }
}
