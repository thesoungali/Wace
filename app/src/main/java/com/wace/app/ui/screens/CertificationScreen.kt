package com.wace.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificationScreen(isAdmin: Boolean = false) {
    var requestStatus by remember { mutableStateOf("NOT_STARTED") }
    
    // Mock data for admin
    val pendingRequests = listOf("Alice", "Bob", "Charlie")

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(if (isAdmin) "Gestion des Certifications" else "Certification Wace") })
        }
    ) { padding ->
        if (isAdmin) {
            AdminRequestsList(pendingRequests, modifier = Modifier.padding(padding))
        } else {
            UserCertificationStatus(requestStatus, onRequested = { requestStatus = "PENDING" }, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
fun UserCertificationStatus(status: String, onRequested: () -> Unit, modifier: Modifier = Modifier) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (status == "NOT_STARTED") {
            if (selectedCategory == null) {
                Text(
                    "Certification Wace",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )

                // Option Personnelle
                CertificationCategoryCard(
                    title = "Personnelle (Badge Bleu)",
                    icon = Icons.Default.Verified,
                    iconColor = Color(0xFF1DA1F2),
                    description = "Pour les particuliers. 1€ le premier mois !",
                    onSelect = { selectedCategory = "PERSONAL" }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Option Entreprise
                CertificationCategoryCard(
                    title = "Entreprise (Badge Jaune)",
                    icon = Icons.Default.Verified,
                    iconColor = Color(0xFFFFD700),
                    description = "Pour les organisations et entreprises.",
                    onSelect = { selectedCategory = "BUSINESS" }
                )
            } else if (selectedCategory == "PERSONAL") {
                PersonalTiersList(
                    onBack = { selectedCategory = null },
                    onSelectTier = onRequested
                )
            } else if (selectedCategory == "BUSINESS") {
                BusinessTierDetails(
                    onBack = { selectedCategory = null },
                    onSelect = onRequested
                )
            }
        } else {
            // Statuts PENDING / APPROVED
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = null,
                        modifier = Modifier.size(100.dp),
                        tint = if (status == "APPROVED") Color(0xFF1DA1F2) else Color.Gray
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        if (status == "PENDING") "Demande en cours d'examen" else "Vous êtes certifié !",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (status == "PENDING") {
                        Text("Nous vérifions vos informations de paiement et d'identité.", textAlign = TextAlign.Center)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    TextButton(onClick = { /* Annuler ou modifier */ }) { Text("Retour") }
                }
            }
        }
    }
}

@Composable
fun CertificationCategoryCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, iconColor: Color, description: String, onSelect: () -> Unit) {
    Card(
        onClick = onSelect,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
fun PersonalTiersList(onBack: () -> Unit, onSelectTier: () -> Unit) {
    Column {
        TextButton(onClick = onBack) { Text("← Retour") }
        Text("Choisir votre forfait Personnel", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("1 € le premier mois pour tous les forfaits", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))

        CertificationTierItem("Standard", "15 € / mois", "Fonctionnalités de base et badge bleu", onSelectTier)
        Spacer(modifier = Modifier.height(8.dp))
        CertificationTierItem("Premium", "20 € / mois", "Visibilité accrue et support prioritaire", onSelectTier)
        Spacer(modifier = Modifier.height(8.dp))
        CertificationTierItem("Pro", "30 € / mois", "Outils d'analyse et personnalisation avancée", onSelectTier)
    }
}

@Composable
fun BusinessTierDetails(onBack: () -> Unit, onSelect: () -> Unit) {
    Column {
        TextButton(onClick = onBack) { Text("← Retour") }
        Text("Certification Entreprise", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Badge Jaune / Or", fontWeight = FontWeight.Bold, color = Color(0xFFB8860B))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Le badge ultime pour les marques et institutions officielles sur Wace.")
                Spacer(modifier = Modifier.height(16.dp))
                Text("300 € / mois", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text("Réduction de 15% sur l'abonnement annuel", color = Color.Gray)
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onSelect, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black)) {
                    Text("Souscrire")
                }
            }
        }
    }
}

@Composable
fun CertificationTierItem(name: String, price: String, desc: String, onSelect: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = onSelect) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Text(name, fontWeight = FontWeight.Bold)
                Text(price, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
            Text(desc, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun AdminRequestsList(requests: List<String>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Text(
                "Demandes en attente",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(16.dp)
            )
        }
        items(requests) { name ->
            ListItem(
                headlineContent = { Text(name) },
                supportingContent = { Text("Demande de certification") },
                trailingContent = {
                    Row {
                        IconButton(onClick = { /* Reject */ }) {
                            Icon(Icons.Default.Clear, contentDescription = "Refuser", tint = Color.Red)
                        }
                        IconButton(onClick = { /* Approve */ }) {
                            Icon(Icons.Default.Check, contentDescription = "Approuver", tint = Color.Green)
                        }
                    }
                }
            )
        }
    }
}
