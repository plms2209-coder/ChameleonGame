package com.chameleon.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chameleon.game.ui.components.PlayerAvatar
import com.chameleon.game.viewmodel.GameViewModel

@Composable
fun ResultScreen(viewModel: GameViewModel) {
    val noChameleon = viewModel.chameleonCount == 0
    val totalHits = viewModel.votingRoundHits.count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        if (noChameleon) {
            Text(
                "🎉 Não havia Camaleão nesta rodada!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "Rodada só para curtir o tema \"${viewModel.currentTheme?.name}\" sem pontuação.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            val allCaught = totalHits == viewModel.chameleonCount
            Text(
                if (allCaught) "✅ Todos os camaleões foram descobertos!" else "❌ Nem todos os camaleões foram descobertos",
                style = MaterialTheme.typography.headlineMedium,
                color = if (allCaught) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))
            Text(
                "Camaleões desta rodada: ${viewModel.chameleonNames().joinToString(", ")}",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Tema: ${viewModel.currentTheme?.name ?: ""}  •  Palavra: ${viewModel.secretWord ?: ""}",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(Modifier.height(12.dp))
            Text(
                "Resultado por rodada de votação:",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold
            )
            viewModel.votingRoundHits.forEachIndexed { index, hit ->
                Text(
                    if (hit)
                        "Rodada ${index + 1}: ✅ acertaram (+1 ponto a cada jogador não-camaleão)"
                    else
                        "Rodada ${index + 1}: ❌ erraram (+2 pontos ao(s) camaleão(ões) restante(s))",
                    color = if (hit) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text("Placar Geral", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(
                viewModel.players.sortedByDescending { it.score },
                key = { it.id }
            ) { player ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp)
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
                        Text(
                            "${player.score} pts",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { viewModel.restartGame() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Reiniciar Jogo")
            }
            Button(
                onClick = { viewModel.nextRound() },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp)
            ) {
                Text("Próxima Rodada")
            }
        }
    }
}
