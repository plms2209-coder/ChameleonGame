package com.chameleon.game.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.chameleon.game.model.Player
import com.chameleon.game.ui.components.PlayerAvatar
import com.chameleon.game.viewmodel.GameViewModel

@Composable
fun RoleDistributionScreen(viewModel: GameViewModel) {
    var activePlayer by remember { mutableStateOf<Player?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text("Distribuição de Papéis", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Passem o celular de mão em mão. Cada jogador vê seu papel sozinho.",
            style = MaterialTheme.typography.bodyLarge
        )
        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(viewModel.players, key = { it.id }) { player ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatar(player.name)
                            Spacer(Modifier.width(12.dp))
                            Text(player.name, style = MaterialTheme.typography.bodyLarge)
                        }

                        if (player.hasSeenRole) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Pronto", color = MaterialTheme.colorScheme.primary)
                            }
                        } else {
                            Button(onClick = { activePlayer = player }) {
                                Icon(Icons.Default.RemoveRedEye, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Ver Palavra")
                            }
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        AnimatedVisibility(visible = viewModel.allPlayersSeen()) {
            Button(
                onClick = { viewModel.goToRound() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Começar Rodada", style = MaterialTheme.typography.titleLarge)
            }
        }
    }

    activePlayer?.let { player ->
        RevealDialog(
            player = player,
            viewModel = viewModel,
            onDismiss = {
                viewModel.markPlayerSeen(player.id)
                activePlayer = null
            }
        )
    }
}

@Composable
private fun RevealDialog(
    player: Player,
    viewModel: GameViewModel,
    onDismiss: () -> Unit
) {
    var revealed by remember { mutableStateOf(false) }
    val isChameleon = player.id in viewModel.chameleonIds

    Dialog(
        onDismissRequest = { /* bloqueado: só fecha pelo botão "OK, já vi" */ },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0D0D0D))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (!revealed) {
                Text(
                    "📱 Entregue o celular para",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    player.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(56.dp))
                Text(
                    "Certifique-se de que ninguém mais está olhando a tela",
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = { revealed = true },
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(56.dp)
                ) {
                    Text("Revelar", style = MaterialTheme.typography.titleLarge)
                }
            } else {
                Text("TEMA", color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    viewModel.currentTheme?.name ?: "",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(40.dp))

                if (isChameleon) {
                    Text(
                        "🦎 Você é o Camaleão!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Preste atenção na conversa e tente descobrir a palavra sem se revelar.",
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text("PALAVRA SECRETA", color = Color.Gray, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        viewModel.secretWord ?: "",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(Modifier.height(56.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(56.dp)
                ) {
                    Text("OK, já vi", style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}
