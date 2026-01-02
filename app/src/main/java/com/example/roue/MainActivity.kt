package com.example.roue

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.example.roue.data.GiftManager
import com.example.roue.data.HistoryManager
import com.example.roue.data.WheelViewModel
import com.example.roue.data.database.WheelDatabase
import com.example.roue.ui.screen.AdminScreen
import com.example.roue.ui.screen.ClientScreen
import com.example.roue.ui.theme.AppTheme

/**
 * Activité principale de l'application
 * Gère la navigation entre l'écran client et l'écran admin
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFF9800)
                ) {
                    WheelApp()
                }
            }
        }
    }
}

/**
 * Composant racine de l'application
 */
@Composable
fun WheelApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    // Initialisation de la base de données Room
    val database = remember {
        WheelDatabase.getDatabase(context, scope)
    }
    
    // Managers avec persistance
    val giftManager = remember { GiftManager(database.giftDao()) }
    val historyManager = remember { HistoryManager(database.historyDao()) }
    
    // État pour les cadeaux
    val gifts = giftManager.getAllGifts().collectAsState(initial = emptyList()).value.toMutableList()
    val viewModel = remember {
        WheelViewModel(
            coroutineScope = scope,
            historyManager = historyManager,
            giftManager = giftManager
        )
    }

    var showAdminDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordInput by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFF9800))
    ) {
        ClientScreen(
            gifts = gifts,
            viewModel = viewModel,
            onAdminClick = { showPasswordDialog = true }
        )

        // Dialog mot de passe
        if (showPasswordDialog) {
            PasswordDialog(
                passwordInput = passwordInput,
                onPasswordChange = { passwordInput = it },
                onConfirm = {
                    if (passwordInput == "123456") {
                        showAdminDialog = true
                        showPasswordDialog = false
                        passwordInput = ""
                    }
                },
                onDismiss = {
                    showPasswordDialog = false
                    passwordInput = ""
                }
            )
        }

        // Écran admin
        if (showAdminDialog) {
            AdminScreen(
                gifts = gifts,
                historyManager = historyManager,
                giftManager = giftManager,
                onDismiss = { showAdminDialog = false }
            )
        }
    }
}

/**
 * Dialog de saisie du mot de passe admin
 * Le mot de passe est maintenant masqué (••••••)
 */
@Composable
private fun PasswordDialog(
    passwordInput: String,
    onPasswordChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Accès Admin") },
        text = {
            OutlinedTextField(
                value = passwordInput,
                onValueChange = onPasswordChange,
                label = { Text("Mot de passe") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),  // ← C'EST ÇA QUI MASQUE LE TEXTE
                // Optionnel : ajouter une icône œil pour afficher/masquer (plus avancé)
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}

/**
 * Mot de passe admin (masqué dans le code source)
 * Valeur réelle : 123456
 */
private const val ADMIN_PASSWORD_MASKED = "******"