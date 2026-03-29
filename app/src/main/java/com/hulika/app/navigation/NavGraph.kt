package com.hulika.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hulika.app.ui.screens.home.HomeScreen
import com.hulika.app.ui.screens.home.HowToPlayScreen
import com.hulika.app.ui.screens.home.WordBrowseScreen
import com.hulika.app.ui.screens.lobby.CreateRoomScreen
import com.hulika.app.ui.screens.lobby.JoinRoomScreen
import com.hulika.app.ui.screens.lobby.LobbyScreen
import com.hulika.app.ui.screens.game.OnlineGameScreen
import com.hulika.app.ui.screens.passplay.PassPlayGameScreen
import com.hulika.app.ui.screens.passplay.PassPlaySetupScreen

object Routes {
    const val HOME = "home"
    const val CREATE_ROOM = "create_room"
    const val JOIN_ROOM = "join_room"
    const val LOBBY = "lobby/{roomCode}"
    const val ONLINE_GAME = "online_game/{roomCode}"
    const val PASS_PLAY_SETUP = "pass_play_setup"
    const val PASS_PLAY_GAME = "pass_play_game/{players}/{impostors}/{timer}/{category}"

    fun passPlayGame(players: String, impostors: Int, timer: Int, category: String) =
        "pass_play_game/$players/$impostors/$timer/$category"
    const val HOW_TO_PLAY = "how_to_play"
    const val WORD_BROWSE = "word_browse"
    const val SETTINGS = "settings"

    fun lobby(roomCode: String) = "lobby/$roomCode"
    fun onlineGame(roomCode: String) = "online_game/$roomCode"
}

@Composable
fun HuliKaNavHost() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(navController = navController)
        }

        composable(Routes.CREATE_ROOM) {
            CreateRoomScreen(navController = navController)
        }

        composable(Routes.JOIN_ROOM) {
            JoinRoomScreen(navController = navController)
        }

        composable(
            Routes.LOBBY,
            arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
            LobbyScreen(navController = navController, roomCode = roomCode)
        }

        composable(Routes.PASS_PLAY_SETUP) {
            PassPlaySetupScreen(navController = navController)
        }

        composable(
            Routes.PASS_PLAY_GAME,
            arguments = listOf(
                navArgument("players") { type = NavType.StringType },
                navArgument("impostors") { type = NavType.IntType },
                navArgument("timer") { type = NavType.IntType },
                navArgument("category") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val players = backStackEntry.arguments?.getString("players") ?: ""
            val impostors = backStackEntry.arguments?.getInt("impostors") ?: 1
            val timer = backStackEntry.arguments?.getInt("timer") ?: 5
            val category = backStackEntry.arguments?.getString("category") ?: "all"
            PassPlayGameScreen(
                navController = navController,
                playerNames = players.split(","),
                impostorCount = impostors,
                timerMinutes = timer,
                category = category
            )
        }

        composable(Routes.HOW_TO_PLAY) {
            HowToPlayScreen(navController = navController)
        }

        composable(Routes.WORD_BROWSE) {
            WordBrowseScreen(navController = navController)
        }

        composable(
            Routes.ONLINE_GAME,
            arguments = listOf(navArgument("roomCode") { type = NavType.StringType })
        ) { backStackEntry ->
            val roomCode = backStackEntry.arguments?.getString("roomCode") ?: ""
            OnlineGameScreen(navController = navController, roomCode = roomCode)
        }
    }
}
