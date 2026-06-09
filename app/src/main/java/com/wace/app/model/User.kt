package com.wace.app.model

data class User(
    val uid: String = "",
    val displayName: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val isCertified: Boolean = false,
    val isAdministrator: Boolean = false,
    val connections: List<String> = emptyList()
)
