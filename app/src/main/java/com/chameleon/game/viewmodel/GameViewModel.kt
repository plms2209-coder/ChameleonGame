package com.chameleon.game.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.chameleon.game.data.SettingsStore
import com.chameleon.game.model.GameData
import com.chameleon.game.model.Player
import com.chameleon.game.model.Theme
import org.json.JSONArray
import org.json.JSONObject

enum class Screen {
    SETUP,
    SETTINGS,
    CUSTOM_THEME,
    DISTRIBUTION,
    ROUND,
    VOTING,
    RESULT
}

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsStore = SettingsStore(application)

    // ---- Jogadores ----
    val players = mutableStateListOf<Player>()

    var currentScreen by mutableStateOf(Screen.SETUP)
        private set

    // ---- Preferências ----
    var isDarkMode by mutableStateOf(settingsStore.isDarkMode())
        private set

    val customThemes = mutableStateListOf<Theme>()
    val disabledThemeNames = mutableStateListOf<String>()

    // ---- Configuração de camaleões ----
    var chameleonCount by mutableStateOf(1)
        private set

    // ---- Estado da rodada ----
    var currentTheme by mutableStateOf<Theme?>(null)
        private set
    var secretWord by mutableStateOf<String?>(null)
        private set

    var chameleonIds by mutableStateOf<List<Int>>(emptyList())
        private set
    var caughtChameleonIds = mutableStateListOf<Int>()
        private set
    var remainingChameleonIds = mutableStateListOf<Int>()
        private set

    var selectedSuspectId by mutableStateOf<Int?>(null)
    var currentVotingRound by mutableStateOf(1)
        private set
    val votingRoundHits = mutableStateListOf<Boolean>()

    private var nextId = 0

    init {
        disabledThemeNames.addAll(settingsStore.getDisabledThemeNames())
        customThemes.addAll(deserializeThemes(settingsStore.getCustomThemesJson()))
    }

    // ---- Temas (built-in + personalizados) ----

    fun allThemes(): List<Theme> = GameData.themes + customThemes

    fun enabledThemes(): List<Theme> = allThemes().filter { it.name !in disabledThemeNames }

    fun toggleThemeEnabled(themeName: String) {
        val isEnabled = themeName !in disabledThemeNames
        if (isEnabled) {
            // Impede desativar o último tema restante
            if (enabledThemes().size <= 1) return
            disabledThemeNames.add(themeName)
        } else {
            disabledThemeNames.remove(themeName)
        }
        settingsStore.setDisabledThemeNames(disabledThemeNames.toSet())
    }

    fun addCustomTheme(name: String, words: List<String>): Boolean {
        val trimmedName = name.trim()
        val cleanWords = words.map { it.trim() }.filter { it.isNotEmpty() }.distinct()
        if (trimmedName.isEmpty() || cleanWords.size < 2) return false
        if (allThemes().any { it.name.equals(trimmedName, ignoreCase = true) }) return false

        customThemes.add(Theme(name = trimmedName, words = cleanWords, isCustom = true))
        persistCustomThemes()
        return true
    }

    fun removeCustomTheme(themeName: String) {
        customThemes.removeAll { it.name == themeName }
        disabledThemeNames.remove(themeName)
        persistCustomThemes()
        settingsStore.setDisabledThemeNames(disabledThemeNames.toSet())
    }

    private fun persistCustomThemes() {
        settingsStore.setCustomThemesJson(serializeThemes(customThemes))
    }

    private fun serializeThemes(themes: List<Theme>): String {
        val arr = JSONArray()
        themes.forEach { theme ->
            val obj = JSONObject()
            obj.put("name", theme.name)
            val wordsArr = JSONArray()
            theme.words.forEach { wordsArr.put(it) }
            obj.put("words", wordsArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun deserializeThemes(json: String): List<Theme> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                val name = obj.getString("name")
                val wordsArr = obj.getJSONArray("words")
                val words = (0 until wordsArr.length()).map { wordsArr.getString(it) }
                Theme(name = name, words = words, isCustom = true)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ---- Preferências visuais ----

    fun toggleDarkMode() {
        isDarkMode = !isDarkMode
        settingsStore.setDarkMode(isDarkMode)
    }

    fun openSettings() {
        currentScreen = Screen.SETTINGS
    }

    fun openCustomThemeCreator() {
        currentScreen = Screen.CUSTOM_THEME
    }

    fun backToSetup() {
        currentScreen = Screen.SETUP
    }

    fun backToSettings() {
        currentScreen = Screen.SETTINGS
    }

    // ---- Tela 1: Configuração ----

    fun addPlayer(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty() || players.size >= 10) return
        players.add(Player(id = nextId++, name = trimmed))
        clampChameleonCount()
    }

    fun removePlayer(id: Int) {
        players.removeAll { it.id == id }
        clampChameleonCount()
    }

    fun canStartGame(): Boolean = players.size in 4..10

    fun updateChameleonCount(count: Int) {
        chameleonCount = count.coerceIn(0, maxChameleonCount())
    }

    fun maxChameleonCount(): Int = (players.size - 1).coerceAtLeast(0)

    private fun clampChameleonCount() {
        chameleonCount = chameleonCount.coerceIn(0, maxChameleonCount())
    }

    fun startGame() {
        if (!canStartGame()) return
        prepareNewRound()
        currentScreen = Screen.DISTRIBUTION
    }

    // ---- Preparação de rodada ----

    private fun prepareNewRound() {
        val pool = enabledThemes().ifEmpty { GameData.themes }
        currentTheme = pool.random()
        secretWord = currentTheme?.words?.random()

        clampChameleonCount()
        val shuffled = players.shuffled()
        chameleonIds = shuffled.take(chameleonCount).map { it.id }
        remainingChameleonIds.clear()
        remainingChameleonIds.addAll(chameleonIds)
        caughtChameleonIds.clear()
        votingRoundHits.clear()
        currentVotingRound = 1
        selectedSuspectId = null

        for (i in players.indices) {
            players[i] = players[i].copy(hasSeenRole = false)
        }
    }

    // ---- Tela 2: Distribuição de papéis ----

    fun markPlayerSeen(id: Int) {
        val idx = players.indexOfFirst { it.id == id }
        if (idx != -1) players[idx] = players[idx].copy(hasSeenRole = true)
    }

    fun allPlayersSeen(): Boolean = players.isNotEmpty() && players.all { it.hasSeenRole }

    fun goToRound() {
        currentScreen = Screen.ROUND
    }

    // ---- Tela 3: Rodada em andamento ----

    fun endRound() {
        currentScreen = if (chameleonCount == 0) Screen.RESULT else Screen.VOTING
    }

    // ---- Tela 4: Votação (uma rodada de voto por camaleão) ----

    /** Jogadores ainda disponíveis para serem apontados (exclui camaleões já pegos). */
    fun votablePlayers(): List<Player> = players.filter { it.id !in caughtChameleonIds }

    fun selectSuspect(id: Int) {
        selectedSuspectId = id
    }

    fun confirmVote() {
        val suspectId = selectedSuspectId ?: return
        val isHit = suspectId in remainingChameleonIds
        votingRoundHits.add(isHit)

        if (isHit) {
            caughtChameleonIds.add(suspectId)
            remainingChameleonIds.remove(suspectId)
            // Acerto: todos que não são camaleões ganham +1 ponto
            for (i in players.indices) {
                if (players[i].id !in chameleonIds) {
                    players[i] = players[i].copy(score = players[i].score + 1)
                }
            }
        } else {
            // Erro: cada camaleão ainda não descoberto ganha +2 pontos
            for (i in players.indices) {
                if (players[i].id in remainingChameleonIds) {
                    players[i] = players[i].copy(score = players[i].score + 2)
                }
            }
        }

        selectedSuspectId = null

        val roundsDone = votingRoundHits.size
        if (roundsDone >= chameleonCount || remainingChameleonIds.isEmpty()) {
            currentScreen = Screen.RESULT
        } else {
            currentVotingRound++
        }
    }

    // ---- Tela 5: Resultado ----

    fun chameleonNames(): List<String> =
        chameleonIds.mapNotNull { id -> players.firstOrNull { it.id == id }?.name }

    fun nextRound() {
        prepareNewRound()
        currentScreen = Screen.DISTRIBUTION
    }

    fun restartGame() {
        players.clear()
        currentTheme = null
        secretWord = null
        chameleonIds = emptyList()
        caughtChameleonIds.clear()
        remainingChameleonIds.clear()
        votingRoundHits.clear()
        selectedSuspectId = null
        chameleonCount = 1
        nextId = 0
        currentScreen = Screen.SETUP
    }
}
