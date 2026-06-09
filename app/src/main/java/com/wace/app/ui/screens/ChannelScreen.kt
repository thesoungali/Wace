package com.wace.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Star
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
import com.wace.app.model.Channel
import com.wace.app.viewmodel.ChannelViewModel

import com.wace.app.model.CertificationType
import androidx.compose.foundation.shape.RoundedCornerShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelScreen(
    onChannelClick: (String) -> Unit, 
    isAdmin: Boolean = false,
    viewModel: ChannelViewModel = viewModel()
) {
    val channels by viewModel.channels.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadChannels()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Chaînes") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Créer une chaîne")
            }
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(channels) { channel ->
                ChannelItem(channel, onClick = { onChannelClick(channel.id) })
            }
        }
    }

    if (showCreateDialog) {
        CreateChannelDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, desc, isBusiness ->
                viewModel.createChannel(name, desc, isCertifiedByAdmin = isAdmin, isBusiness = isBusiness)
                showCreateDialog = false
            }
        )
    }
}

@Composable
fun ChannelItem(channel: Channel, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier.size(50.dp),
            shape = MaterialTheme.shapes.medium,
            color = if (channel.isPromoted) Color(0xFFFFD700).copy(alpha = 0.2f) else MaterialTheme.colorScheme.secondaryContainer
        ) {
            Icon(
                if (channel.isPromoted) Icons.Default.Star else Icons.Default.Campaign,
                contentDescription = null,
                modifier = Modifier.padding(12.dp),
                tint = if (channel.isPromoted) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(channel.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                
                if (channel.isCertified || channel.certificationType != CertificationType.NONE) {
                    val certColor = when (channel.certificationType) {
                        CertificationType.YELLOW -> Color(0xFFFFD700) // Or / Jaune pour Entreprises
                        CertificationType.BLUE -> Color(0xFF1DA1F2)   // Bleu pour Personnes
                        else -> Color(0xFF1DA1F2)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        Icons.Default.Verified, 
                        contentDescription = "Certifié", 
                        tint = certColor, 
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (channel.isBusiness) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            "PRO", 
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), 
                            fontSize = 10.sp, 
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (channel.isPromoted) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = Color(0xFFFFD700),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text("PROMU", modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    }
                }
            }
            Text("${channel.subscribers} abonnés", fontSize = 12.sp, color = Color.Gray)
            Text(channel.description, fontSize = 14.sp, maxLines = 1)
        }
    }
}

@Composable
fun CreateChannelDialog(onDismiss: () -> Unit, onCreate: (String, String, Boolean) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var isBusiness by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Créer une nouvelle chaîne") },
        text = {
            Column {
                TextField(
                    value = name, 
                    onValueChange = { name = it }, 
                    label = { Text("Nom") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = desc, 
                    onValueChange = { desc = it }, 
                    label = { Text("Description") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { isBusiness = !isBusiness }
                ) {
                    Checkbox(checked = isBusiness, onCheckedChange = { isBusiness = it })
                    Text("Chaîne Entreprise")
                }
                
                if (isBusiness) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD700).copy(alpha = 0.1f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                "Certification Jaune incluse", 
                                fontWeight = FontWeight.Bold, 
                                color = Color(0xFFB8860B),
                                fontSize = 12.sp
                            )
                            Text(
                                "300 € / mois", 
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Réduction de 15% sur l'abonnement annuel", 
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onCreate(name, desc, isBusiness) }) { Text("Créer") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuler") }
        }
    )
}
