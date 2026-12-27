package app.headflip.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import app.headflip.AppContainer
import app.headflip.ui.editor.CustomDeckEditorScreen
import app.headflip.ui.editor.CustomDeckEditorViewModel
import app.headflip.ui.game.GameScreen
import app.headflip.ui.game.GameViewModel
import app.headflip.ui.home.HomeScreen
import app.headflip.ui.home.HomeViewModel
import app.headflip.ui.result.RoundSummaryScreen
import app.headflip.ui.settings.SettingsScreen
import app.headflip.ui.settings.SettingsViewModel
import java.net.URLDecoder
import java.net.URLEncoder

private object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val GAME = "game/{deckIds}"
    const val RESULT = "result"
    const val EDITOR_NEW = "editor"
    const val EDITOR_EDIT = "editor/{deckId}"

    fun game(deckIds: List<String>): String {
        val joined = deckIds.joinToString(",")
        return "game/${URLEncoder.encode(joined, "UTF-8")}"
    }

    fun editDeck(deckId: String) = "editor/${URLEncoder.encode(deckId, "UTF-8")}"
}

@Composable
fun HeadFlipNavHost(container: AppContainer) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.HOME,
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(280)) + fadeIn(tween(220))
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(240)) + fadeOut(tween(180))
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(280)) + fadeIn(tween(220))
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(240)) + fadeOut(tween(180))
        }
    ) {
        composable(Routes.HOME) {
            val vm: HomeViewModel = viewModel(factory = HomeViewModel.Factory(container))
            HomeScreen(
                viewModel = vm,
                onStartGame = { deckIds ->
                    navController.navigate(Routes.game(deckIds))
                },
                onOpenSettings = {
                    navController.navigate(Routes.SETTINGS)
                },
                onEditCustomDeck = { deckId ->
                    navController.navigate(Routes.editDeck(deckId))
                }
            )
        }

        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("deckIds") { type = NavType.StringType })
        ) { backStackEntry ->
            val raw = backStackEntry.arguments?.getString("deckIds").orEmpty()
            val decoded = runCatching { URLDecoder.decode(raw, "UTF-8") }.getOrDefault(raw)
            val deckIds = decoded.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val vm: GameViewModel = viewModel(
                factory = GameViewModel.Factory(container, deckIds)
            )
            GameScreen(
                viewModel = vm,
                onRoundFinished = {
                    navController.navigate(Routes.RESULT) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onExitToHome = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.RESULT) {
            RoundSummaryScreen(
                summary = container.lastRoundSummary,
                onPlayAgain = { deckIds ->
                    navController.navigate(Routes.game(deckIds)) {
                        popUpTo(Routes.HOME) { inclusive = false }
                    }
                },
                onBackToDecks = {
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.EDITOR_NEW) {
            val vm: CustomDeckEditorViewModel = viewModel(
                factory = CustomDeckEditorViewModel.Factory(container, null)
            )
            CustomDeckEditorScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.EDITOR_EDIT,
            arguments = listOf(navArgument("deckId") { type = NavType.StringType })
        ) { backStackEntry ->
            val deckId = backStackEntry.arguments?.getString("deckId")
            val vm: CustomDeckEditorViewModel = viewModel(
                factory = CustomDeckEditorViewModel.Factory(container, deckId)
            )
            CustomDeckEditorScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.SETTINGS) {
            val vm: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(container))
            SettingsScreen(
                viewModel = vm,
                onNavigateBack = { navController.popBackStack() },
                onCreateCustomDeck = {
                    navController.navigate(Routes.EDITOR_NEW)
                },
                onEditCustomDeck = { deckId ->
                    navController.navigate(Routes.editDeck(deckId))
                }
            )
        }
    }
}
