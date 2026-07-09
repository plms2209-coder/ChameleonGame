package com.chameleon.game

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.chameleon.game.ui.screens.CustomThemeScreen
import com.chameleon.game.ui.screens.ResultScreen
import com.chameleon.game.ui.screens.RoleDistributionScreen
import com.chameleon.game.ui.screens.RoundScreen
import com.chameleon.game.ui.screens.SettingsScreen
import com.chameleon.game.ui.screens.SetupScreen
import com.chameleon.game.ui.screens.VotingScreen
import com.chameleon.game.ui.theme.ChameleonGameTheme
import com.chameleon.game.viewmodel.GameViewModel
import com.chameleon.game.viewmodel.Screen

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ChameleonGameTheme(darkTheme = viewModel.isDarkMode) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ChameleonApp(viewModel)
                }
            }
        }
    }
}

@Composable
fun ChameleonApp(viewModel: GameViewModel) {
    when (viewModel.currentScreen) {
        Screen.SETUP -> SetupScreen(viewModel)
        Screen.SETTINGS -> SettingsScreen(viewModel)
        Screen.CUSTOM_THEME -> CustomThemeScreen(viewModel)
        Screen.DISTRIBUTION -> RoleDistributionScreen(viewModel)
        Screen.ROUND -> RoundScreen(viewModel)
        Screen.VOTING -> VotingScreen(viewModel)
        Screen.RESULT -> ResultScreen(viewModel)
    }
}
