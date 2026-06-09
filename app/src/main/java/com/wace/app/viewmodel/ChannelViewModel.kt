package com.wace.app.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.ktx.auth
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.wace.app.model.Channel
import com.wace.app.model.ChannelPost
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

import com.wace.app.model.CertificationType

class ChannelViewModel : ViewModel() {
    private val db = Firebase.firestore
    private val auth = Firebase.auth

    companion object {
        const val BUSINESS_CERTIFICATION_MONTHLY_PRICE = 300.0
        const val ANNUAL_DISCOUNT_PERCENT = 15
        val BUSINESS_CERTIFICATION_ANNUAL_PRICE = (BUSINESS_CERTIFICATION_MONTHLY_PRICE * 12) * (1 - ANNUAL_DISCOUNT_PERCENT / 100.0)

        // Tarifs Certification Personnelle
        const val PERSONAL_FIRST_MONTH_PRICE = 1.0
        const val PERSONAL_STANDARD_MONTHLY_PRICE = 15.0
        const val PERSONAL_PREMIUM_MONTHLY_PRICE = 20.0
        const val PERSONAL_PRO_MONTHLY_PRICE = 30.0
    }

    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels

    private val _posts = MutableStateFlow<List<ChannelPost>>(emptyList())
    val posts: StateFlow<List<ChannelPost>> = _posts

    fun loadChannels() {
        db.collection("channels")
            .orderBy("isPromoted", Query.Direction.DESCENDING)
            .orderBy("subscribers", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _channels.value = it.toObjects(Channel::class.java)
                }
            }
    }

    fun loadPosts(channelId: String) {
        db.collection("channels").document(channelId).collection("posts")
            .orderBy("isCertified", Query.Direction.DESCENDING)
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    _posts.value = it.toObjects(ChannelPost::class.java)
                }
            }
    }

    fun createChannel(
        name: String, 
        description: String, 
        isCertifiedByAdmin: Boolean = false,
        isBusiness: Boolean = false
    ) {
        val uid = auth.currentUser?.uid ?: return
        
        // Toutes les chaînes entreprise reçoivent une certification jaune
        val certType = if (isBusiness) CertificationType.YELLOW else {
            if (isCertifiedByAdmin) CertificationType.BLUE else CertificationType.NONE
        }

        val channel = Channel(
            name = name,
            description = description,
            ownerId = uid,
            subscribers = 0,
            isCertified = isCertifiedByAdmin || isBusiness,
            isBusiness = isBusiness,
            certificationType = certType
        )
        db.collection("channels").add(channel)
    }

    fun postToChannel(channelId: String, content: String, isCertifiedByAdmin: Boolean = false) {
        val post = ChannelPost(
            channelId = channelId,
            content = content,
            isCertified = isCertifiedByAdmin
        )
        db.collection("channels").document(channelId).collection("posts").add(post)
    }

    fun promoteChannel(channelId: String, promote: Boolean) {
        db.collection("channels").document(channelId).update("isPromoted", promote)
    }
}
