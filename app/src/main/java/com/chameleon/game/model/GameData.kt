package com.chameleon.game.model

data class Theme(
    val name: String,
    val words: List<String>,
    val isCustom: Boolean = false
)

/**
 * Banco de temas padrão do jogo. Temas criados pelo usuário ficam
 * separados (ver GameViewModel.customThemes) e são combinados com
 * estes na hora de sortear a rodada.
 */
object GameData {
    val themes = listOf(
        Theme(
            name = "Animais",
            words = listOf("Leão", "Cachorro", "Gato", "Elefante", "Girafa", "Tubarão")
        ),
        Theme(
            name = "Frutas",
            words = listOf("Banana", "Maçã", "Abacaxi", "Morango", "Manga", "Uva")
        ),
        Theme(
            name = "Profissões",
            words = listOf("Médico", "Professor", "Engenheiro", "Bombeiro", "Advogado", "Cozinheiro")
        ),
        Theme(
            name = "Lugares",
            words = listOf("Praia", "Escola", "Hospital", "Aeroporto", "Cinema", "Biblioteca")
        ),
        Theme(
            name = "Esportes",
            words = listOf("Futebol", "Vôlei", "Natação", "Basquete", "Tênis", "Corrida")
        )
    )
}
