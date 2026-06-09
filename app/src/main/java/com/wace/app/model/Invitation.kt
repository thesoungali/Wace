package com.wace.app.model

import com.google.firebase.Timestamp

data class Invitation(
    val id: String = "",
    val senderId: String = "",
    val senderUsername: String = "",
    val receiverId: String = "",
    val status: String = "PENDING", // PENDING, ACCEPTED, DECLINED
    val timestamp: Timestamp = Timestamp.now()
)
