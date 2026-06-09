package com.wace.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wace.app.navigation.Screen
import com.wace.app.ui.theme.WaceBackground
import com.wace.app.ui.theme.WacePrimary
import com.wace.app.ui.theme.WaceSurface
import com.wace.app.viewmodel.AuthViewModel
import com.wace.app.model.Invitation

@Composable
fun HomeScreen(isAdmin: Boolean = false, currentUserId: String = "", authViewModel: AuthViewModel = viewModel()) {
    val navController = rememberNavController()
    var selectedItem by remember { mutableIntStateOf(0) }
    val items = listOf("Messages", "Chaînes", "Statuts", "Certification")
    val icons = listOf(Icons.Default.Chat, Icons.Default.Groups, Icons.Default.History, Icons.Default.Verified)

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = {
                            if (selectedItem != index) {
                                selectedItem = index
                                val route = when (index) {
                                    0 -> Screen.Home.route
                                    1 -> Screen.Channels.route
                                    2 -> Screen.Status.route
                                    3 -> Screen.Certification.route
                                    else -> Screen.Home.route
                                }
                                navController.navigate(route) {
                                    popUpTo(navController.graph.startDestinationId)
                                    launchSingleTop = true
                                }
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { 
                MessagesListScreen(
                    onChatClick = { chatId ->
                        navController.navigate(Screen.ChatDetail.createRoute(chatId))
                    },
                    authViewModel = authViewModel
                ) 
            }
            composable(Screen.Channels.route) { 
                ChannelScreen(
                    onChannelClick = { channelId ->
                        navController.navigate(Screen.ChannelDetail.createRoute(channelId))
                    },
                    isAdmin = isAdmin
                ) 
            }
            composable(Screen.Status.route) { StatusScreen() }
            composable(Screen.Certification.route) { CertificationScreen(isAdmin = isAdmin) }
            
            composable(
                route = Screen.ChatDetail.route,
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                ChatScreen(chatId = chatId, currentUserId = currentUserId)
            }
            
            composable(
                route = Screen.ChannelDetail.route,
                arguments = listOf(navArgument("channelId") { type = NavType.StringType })
            ) { backStackEntry ->
                val channelId = backStackEntry.arguments?.getString("channelId") ?: ""
                ChannelDetailScreen(channelId = channelId, isAdmin = isAdmin)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessagesListScreen(onChatClick: (String) -> Unit, authViewModel: AuthViewModel) {
    val invitations by authViewModel.invitations.collectAsState()
    var showInviteDialog by remember { mutableStateOf(false) }
    
    val chats = listOf(
        Pair("Alice", true), 
        Pair("Bob", false), 
        Pair("Projet Wace", true),
        Pair("Sonia", false)
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Wace", fontWeight = FontWeight.ExtraBold, fontSize = 24.sp) },
                actions = {
                    IconButton(onClick = { showInviteDialog = true }) {
                        Icon(Icons.Default.PersonAdd, contentDescription = "Inviter")
                    }
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scanner QR")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = WaceBackground
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (invitations.isNotEmpty()) {
                item {
                    Text("Invitations en attente", style = MaterialTheme.typography.labelLarge, color = WacePrimary)
                }
                items(invitations) { invitation ->
                    InvitationItem(invitation, onAccept = { authViewModel.acceptInvitation(invitation) })
                }
            }

            item {
                Text(
                    "Messages Récents",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            items(chats) { chat ->
                ChatListItem(name = chat.first, isCertified = chat.second, onClick = { onChatClick(chat.first) })
            }
        }
    }

    if (showInviteDialog) {
        InviteUserDialog(
            onDismiss = { showInviteDialog = false },
            onInvite = { username ->
                authViewModel.sendInvitation(username) { success, error ->
                    if (success) showInviteDialog = false
                }
            }
        )
    }
}

@Composable
fun InvitationItem(invitation: Invitation, onAccept: () -> Unit) {
    Surface(
        color = WaceSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(invitation.senderUsername, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Button(onClick = onAccept) {
                Text("Accepter")
            }
        }
    }
}

@Composable
fun InviteUserDialog(onDismiss: () -> Unit, onInvite: (String) -> Unit) {
    var username by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Inviter un utilisateur") },
        text = {
            TextField(value = username, onValueChange = { username = it }, label = { Text("Nom d'utilisateur") })
        },
        confirmButton = {
            Button(onClick = { onInvite(username) }) { Text("Envoyer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}

@Composable
fun ChatListItem(name: String, isCertified: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = WaceSurface,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = CircleShape,
                    color = Color.DarkGray
                ) {}
                if (isCertified) {
                    Icon(
                        Icons.Default.Verified,
                        contentDescription = null,
                        tint = Color(0xFF1DA1F2),
                        modifier = Modifier.size(18.dp).align(Alignment.BottomEnd)
                            .background(WaceSurface, CircleShape).padding(2.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                }
                Text("Salut ! On se voit quand ?", fontSize = 14.sp, color = Color.Gray, maxLines = 1)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("14:45", fontSize = 12.sp, color = WacePrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    color = WacePrimary,
                    shape = CircleShape,
                    modifier = Modifier.size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("2", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
