package com.chameleon.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chameleon.game.ui.components.PlayerAvatar
import com.chameleon.game.viewmodel.GameViewModel

@Composable
fun SetupScreen(viewModel: GameViewModel) {
    var nameInput by remember { mutableStateOf("") }

    fun tryAdd() {
        if (nameInput.isNotBlank() && viewModel.players.size < 10) {
            viewModel.addPlayer(nameInput)
            nameInput = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("🦎 Jogo do Camaleão", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Adicione de 4 a 10 jogadores",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            IconButton(onClick = { viewModel.openSettings() }) {
                Icon(Icons.Default.Settings, contentDescription = "Configurações")
            }
        }

        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("Nome do jogador") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            FilledIconButton(
                onClick = { tryAdd() },
                enabled = nameInput.isNotBlank() && viewModel.players.size < 10,
                modifier = Modifier.size(56.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Adicionar")
            }
        }

        Spacer(Modifier.height(20.dp))
        Text(
            "Jogadores: ${viewModel.players.size} / 10",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(viewModel.players, key = { it.id }) { player ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatar(player.name)
                            Spacer(Modifier.width(12.dp))
                            Text(player.name, style = MaterialTheme.typography.bodyLarge)
                        }
                        IconButton(onClick = { viewModel.removePlayer(player.id) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remover jogador")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // ---- Seletor de número de camaleões ----
        ElevatedCard(shape = RoundedCornerShape(16.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    "Número de Camaleões",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "De 0 até ${viewModel.maxChameleonCount()} (um a menos que o total de jogadores)",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilledTonalIconButton(
                        onClick = { viewModel.updateChameleonCount(viewModel.chameleonCount - 1) },
                        enabled = viewModel.chameleonCount > 0
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "Diminuir")
                    }
                    Text(
                        "${viewModel.chameleonCount}",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.padding(horizontal = 32.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalIconButton(
                        onClick = { viewModel.updateChameleonCount(viewModel.chameleonCount + 1) },
                        enabled = viewModel.chameleonCount < viewModel.maxChameleonCount()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Aumentar")
                    }
                }
                if (viewModel.chameleonCount == 0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Sem camaleões: rodada apenas cooperativa, sem votação.",
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        if (!viewModel.canStartGame()) {
            Text(
                text = if (viewModel.players.size < 4)
                    "É preciso de no mínimo 4 jogadores"
                else
                    "Máximo de 10 jogadores atingido",
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = { viewModel.startGame() },
            enabled = viewModel.canStartGame(),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Iniciar Jogo", style = MaterialTheme.typography.titleLarge)
        }
    }
}
