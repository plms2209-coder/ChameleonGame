package com.chameleon.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chameleon.game.viewmodel.GameViewModel
import kotlinx.coroutines.delay

@Composable
fun RoundScreen(viewModel: GameViewModel) {
    var seconds by remember { mutableStateOf(0) }

    // Cronômetro progressivo (conta para cima enquanto a rodada acontece)
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            seconds++
        }
    }

    val minutes = seconds / 60
    val secs = seconds % 60
    val timeText = "%02d:%02d".format(minutes, secs)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("TEMA DA RODADA", style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(8.dp))
        ElevatedCard(shape = RoundedCornerShape(20.dp)) {
            Text(
                viewModel.currentTheme?.name ?: "",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
            )
        }

        if (viewModel.chameleonCount > 1) {
            Spacer(Modifier.height(12.dp))
            Text(
                "${viewModel.chameleonCount} camaleões nesta rodada",
                color = MaterialTheme.colorScheme.secondary,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        Spacer(Modifier.height(56.dp))

        Text(timeText, style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text(
            "Debatam e tentem descobrir quem é o Camaleão!",
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(Modifier.height(72.dp))

        Button(
            onClick = { viewModel.endRound() },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.tertiary
            )
        ) {
            Text(
                if (viewModel.chameleonCount == 0) "Encerrar Partida" else "Encerrar Partida e Votar",
                style = MaterialTheme.typography.titleLarge
            )
        }
    }
}
