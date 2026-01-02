package com.example.roue.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.roue.data.WheelViewModel
import com.example.roue.model.Gift
import com.example.roue.ui.components.Pointer
import com.example.roue.ui.components.ResultDialog
import com.example.roue.ui.components.Wheel

/**
 * Écran principal du client
 * Affiche une roue très grande et adaptative (optimisée tablette)
 */
@Composable
fun ClientScreen(
    gifts: List<Gift>,
    viewModel: WheelViewModel,
    onAdminClick: () -> Unit
) {
    val isSpinning = viewModel.isSpinning
    val winningGift = viewModel.winningGift
    val rotation = viewModel.rotationState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFF9800)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween  // Maximise l'espace vertical
    ) {
        // Bouton Admin (en haut à gauche)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            TextButton(
                onClick = onAdminClick,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "⚙️ Admin",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Roue très grande + pointeur
        Box(
            modifier = Modifier
                .weight(1f)              // Prend tout l'espace disponible
                .aspectRatio(1f)         // Garde la forme carrée → cercle parfait
                .padding(24.dp),         // Petite marge autour
            contentAlignment = Alignment.Center
        ) {
            // La roue occupe presque tout l'espace disponible
            Wheel(
                gifts = gifts,
                rotation = rotation,
                modifier = Modifier.fillMaxSize()  // Utilise la modification du Wheel pour fillMaxSize
            )

            // Poiteur fixe en haut
            Pointer(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-28).dp)  // Légèrement ajusté pour les grandes tailles
            )
        }

        // Bouton TOURNER en bas
        Button(
            onClick = {
                viewModel.spinWheel(gifts) {
                    // Callback appelé lorsque la rotation est terminée
                }
            },
            enabled = !isSpinning,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6F00),
                contentColor = Color.White,
                disabledContainerColor = Color(0xFFFFB74D),
                disabledContentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 40.dp)
                .padding(bottom = 32.dp)
                .height(70.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = if (isSpinning) "TOURNE..." else "TOURNER LA ROUE",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }

    // Dialog de résultat (inchangé)
    ResultDialog(
        gift = winningGift,
        onDismiss = {
            viewModel.clearWinningGift()
        }
    )
}