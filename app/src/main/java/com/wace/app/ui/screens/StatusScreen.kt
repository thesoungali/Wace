package com.wace.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StatusUpdate(val userName: String, val time: String, val imageUrl: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusScreen() {
    val statuses = listOf(
        StatusUpdate("Jean Dupont", "Il y a 10 minutes", ""),
        StatusUpdate("Marie Curie", "Il y a 1 heure", ""),
        StatusUpdate("Wace Admin", "Il y a 3 heures", "")
    )

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Statuts") })
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            item {
                MyStatusItem()
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    "Mises à jour récentes",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(statuses) { status ->
                StatusItem(status)
            }
        }
    }
}

@Composable
fun MyStatusItem() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = Color.LightGray
            ) {}
            Surface(
                modifier = Modifier.size(20.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                border = BorderStroke(2.dp, Color.White)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text("Mon statut", fontWeight = FontWeight.Bold)
            Text("Appuyez pour ajouter une mise à jour", fontSize = 14.sp, color = Color.Gray)
        }
    }
}

@Composable
fun StatusItem(status: StatusUpdate) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .size(56.dp)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                .padding(3.dp),
            shape = CircleShape,
            color = Color.LightGray
        ) {}
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(status.userName, fontWeight = FontWeight.Bold)
            Text(status.time, fontSize = 14.sp, color = Color.Gray)
        }
    }
}
