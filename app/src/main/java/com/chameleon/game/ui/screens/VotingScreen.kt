package com.chameleon.game.ui.screens

import androidx.compose.foundation.clickable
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
fun VotingScreen(viewModel: GameViewModel) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Votação", style = MaterialTheme.typography.headlineMedium)
            if (viewModel.chameleonCount > 1) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text("Rodada ${viewModel.currentVotingRound} de ${viewModel.chameleonCount}")
                    }
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Debatam em voz alta e escolham abaixo quem o grupo suspeita ser o Camaleão.",
            style = MaterialTheme.typography.bodyLarge
        )
        if (viewModel.caughtChameleonIds.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            Text(
                "Já descobertos: ${viewModel.caughtChameleonIds.size} de ${viewModel.chameleonCount}",
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(16.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(viewModel.votablePlayers(), key = { it.id }) { player ->
                val selected = player.id == viewModel.selectedSuspectId
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { viewModel.selectSuspect(player.id) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = if (selected)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                        else
                            MaterialTheme.colorScheme.surface
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PlayerAvatar(player.name)
                            Spacer(Modifier.width(12.dp))
                            Text(player.name, style = MaterialTheme.typography.bodyLarge)
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { viewModel.selectSuspect(player.id) }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { viewModel.confirmVote() },
            enabled = viewModel.selectedSuspectId != null,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Confirmar Voto", style = MaterialTheme.typography.titleLarge)
        }
    }
}
