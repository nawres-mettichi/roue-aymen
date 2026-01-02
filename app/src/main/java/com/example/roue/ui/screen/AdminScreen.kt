package com.example.roue.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.roue.data.GiftManager
import com.example.roue.data.HistoryManager
import com.example.roue.model.Gift
import kotlinx.coroutines.launch

/**
  * Permet de gérer les cadeaux et de consulter l'historique
 */
@Composable
fun AdminScreen(
    gifts: MutableList<Gift>,
    historyManager: HistoryManager,// ← CHANGEMENT 1 : MutableList au lieu de List    historyManager: HistoryManager,
    giftManager: GiftManager,
    onDismiss: () -> Unit
) {
    var showHistoryDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    // Pour afficher une confirmation après enregistrement
    val scope = rememberCoroutineScope()

    Dialog(
        onDismissRequest = onDismiss,
        properties = androidx.compose.ui.window.DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = Color.Transparent
            ) { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                ) {
                    // En-tête
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Gestion Admin",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(onClick = { showHistoryDialog = true }) {
                                Text("📋 Historique")
                            }
                            TextButton(onClick = onDismiss) {
                                Text("Fermer")
                            }
                        }
                    }

                    Divider(modifier = Modifier.padding(vertical = 16.dp))

                    // Liste des cadeaux
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(gifts) { index, gift ->
                            GiftEditCard(
                                gift = gift,
                                giftManager = giftManager,
                                onUpdate = { updatedGift ->
                                    // La mise à jour sera gérée par le giftManager
                                    gifts[index] = updatedGift  // ← CHANGEMENT 2 : Mise à jour directe
                             }
                            )
                        }
                    }

                    // === NOUVEAU : Bouton Enregistrer ===
                    Button(
                        onClick = {
                            scope.launch {
                                // Sauvegarder toutes les modifications dans la base de données
                                gifts.forEach { gift ->
                                    giftManager.updateGift(gift)
                                }
                                 
                                snackbarHostState.showSnackbar(
                                    message = "Modifications enregistrées avec succès !",
                                    duration = SnackbarDuration.Short
                                )
                            }
                            // Ferme l'écran admin et revient directement à la roue
                            onDismiss()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF00C853), // Vert succès
                            contentColor = Color.White
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Text(
                            text = "💾 Enregistrer les modifications",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
    // Dialog historique
    if (showHistoryDialog) {
        HistoryDialog(
            historyManager = historyManager,
            onDismiss = { showHistoryDialog = false }
        )
    }
}

 @Composable
private fun GiftEditCard(
    gift: Gift,
    giftManager: GiftManager,
    onUpdate: (Gift) -> Unit
) {
    var name by remember { mutableStateOf(gift.name) }
    var stock by remember { mutableStateOf(gift.stock.toString()) }
    var probability by remember { mutableStateOf(gift.probability.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = gift.imageResId),
                    contentDescription = gift.name,
                    modifier = Modifier.size(48.dp)
                )
                Column {
                    Text(
                        text = gift.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = if (gift.isAvailable()) "Disponible" else "Épuisé",
                        fontSize = 14.sp,
                        color = if (gift.isAvailable()) MaterialTheme.colorScheme.primary else Color.Red
                    )
                }
            }

            Divider()

            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onUpdate(gift.copy(name = it))
                },
                label = { Text("Nom") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = stock,
                onValueChange = { newValue ->
                    stock = newValue
                    val stockValue = newValue.toIntOrNull() ?: 0
                    onUpdate(gift.copy(stock = stockValue))
                },
                label = { Text("Stock") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = probability,
                onValueChange = { newValue ->
                    probability = newValue
                    val probValue = newValue.toFloatOrNull() ?: 0f
                    onUpdate(gift.copy(probability = probValue))
                },
                label = { Text("Probabilité (%)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }
    }
}

@Composable
private fun HistoryDialog(
    historyManager: HistoryManager,
    onDismiss: () -> Unit
) {
    val history by historyManager.getAllEntries().collectAsState(initial = emptyList())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Historique des gains",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            if (history.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aucun historique disponible")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(history) { _, entry ->
                        HistoryItem(entry = entry)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Fermer")
            }
        }
    )
}

@Composable
private fun HistoryItem(entry: com.example.roue.model.HistoryEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = entry.imageResId),
                contentDescription = entry.giftName,
                modifier = Modifier.size(48.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.giftName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Text(
                    text = entry.date,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Stock restant : ${entry.stockRemaining}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }
    }
}
