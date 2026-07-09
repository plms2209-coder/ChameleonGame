package com.chameleon.game.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.chameleon.game.viewmodel.GameViewModel

@Composable
fun CustomThemeScreen(viewModel: GameViewModel) {
    var themeName by remember { mutableStateOf("") }
    var wordInput by remember { mutableStateOf("") }
    val words = remember { mutableStateListOf<String>() }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun addWord() {
        val trimmed = wordInput.trim()
        if (trimmed.isNotEmpty() && !words.any { it.equals(trimmed, ignoreCase = true) }) {
            words.add(trimmed)
        }
        wordInput = ""
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.backToSettings() }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
            }
            Spacer(Modifier.width(4.dp))
            Text("Novo Tema", style = MaterialTheme.typography.headlineMedium)
        }

        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = themeName,
            onValueChange = { themeName = it },
            label = { Text("Nome do tema") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))
        Text(
            "Palavras (mínimo 2)",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = wordInput,
                onValueChange = { wordInput = it },
                label = { Text("Palavra") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = { addWord() }, enabled = wordInput.isNotBlank()) {
                Text("Adicionar")
            }
        }

        Spacer(Modifier.height(12.dp))

        LazyColumn(modifier = Modifier.weight(1f)) {
            items(words) { word ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(word, style = MaterialTheme.typography.bodyLarge)
                        IconButton(onClick = { words.remove(word) }) {
                            Icon(Icons.Default.Close, contentDescription = "Remover palavra")
                        }
                    }
                }
            }
        }

        errorMessage?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.tertiary)
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = {
                val success = viewModel.addCustomTheme(themeName, words)
                if (success) {
                    viewModel.backToSettings()
                } else {
                    errorMessage = when {
                        themeName.isBlank() -> "Dê um nome ao tema"
                        words.size < 2 -> "Adicione ao menos 2 palavras"
                        else -> "Já existe um tema com esse nome"
                    }
                }
            },
            enabled = themeName.isNotBlank() && words.size >= 2,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text("Salvar Tema", style = MaterialTheme.typography.titleLarge)
        }
    }
}
