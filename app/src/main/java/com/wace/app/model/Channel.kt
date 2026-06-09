package com.wace.app.model

import com.google.firebase.Timestamp

enum class CertificationType {
    NONE,
    BLUE,   // Pour les personnes
    YELLOW  // Pour les entreprises
}

enum class PersonalCertificationTier {
    NONE,
    STANDARD,
    PREMIUM,
    PRO
}

data class Channel(
    val id: String = "",
    val name: String = "",
    val subscribers: Int = 0,
    val description: String = "",
    val ownerId: String = "",
    val category: String = "",
    val isPromoted: Boolean = false,
    val isCertified: Boolean = false,
    val certificationType: CertificationType = CertificationType.NONE,
    val personalTier: PersonalCertificationTier = PersonalCertificationTier.NONE,
    val isBusiness: Boolean = false
)

data class ChannelPost(
    val id: String = "",
    val channelId: String = "",
    val content: String = "",
    val imageUrl: String? = null,
    val timestamp: Timestamp = Timestamp.now(),
    val likes: Int = 0,
    val isCertified: Boolean = false
)
