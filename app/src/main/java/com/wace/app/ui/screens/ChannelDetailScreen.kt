package com.wace.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wace.app.model.ChannelPost
import com.wace.app.viewmodel.ChannelViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelDetailScreen(channelId: String, isAdmin: Boolean = false, viewModel: ChannelViewModel = viewModel()) {
    val posts by viewModel.posts.collectAsState()
    var postContent by remember { mutableStateOf("") }

    LaunchedEffect(channelId) {
        viewModel.loadPosts(channelId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Chaîne Detail") })
        },
        bottomBar = {
            Surface(tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier.padding(8.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = postContent,
                        onValueChange = { postContent = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Écrire un message...") }
                    )
                    IconButton(onClick = {
                        if (postContent.isNotBlank()) {
                            viewModel.postToChannel(channelId, postContent, isCertifiedByAdmin = isAdmin)
                            postContent = ""
                        }
                    }) {
                        Icon(Icons.Default.Send, contentDescription = "Envoyer")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize()) {
            items(posts) { post ->
                PostItem(post)
            }
        }
    }
}

@Composable
fun PostItem(post: ChannelPost) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (post.isCertified) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = "Certifié",
                        tint = Color(0xFF1DA1F2),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("CERTIFIÉ PAR L'ADMIN", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1DA1F2))
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(post.content, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(post.timestamp.toDate()),
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}
