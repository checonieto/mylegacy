package app.rork.xoa18lsfhdwhqm45gr0ar.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens.BookScreen
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens.QuestionsScreen
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens.ReviewScreen
import app.rork.xoa18lsfhdwhqm45gr0ar.ui.screens.WelcomeScreen

private object Routes {
    const val WELCOME = "welcome"
    const val QUESTIONS = "questions"
    const val REVIEW = "review"
    const val BOOK = "book"
}

private fun NavHostController.popToRoot() {
    popBackStack(Routes.WELCOME, inclusive = false)
}

private fun NavHostController.safeBack() {
    if (previousBackStackEntry != null) popBackStack()
}

@Composable
fun AppNavigation() {
    val nav = rememberNavController()

    NavHost(
        navController = nav,
        startDestination = Routes.WELCOME,
        enterTransition = { slideInHorizontally { it / 3 } + fadeIn() },
        exitTransition = { slideOutHorizontally { -it / 6 } + fadeOut() },
        popEnterTransition = { slideInHorizontally { -it / 6 } + fadeIn() },
        popExitTransition = { slideOutHorizontally { it / 3 } + fadeOut() },
    ) {
        composable(Routes.WELCOME) {
            WelcomeScreen(onOpenQuestions = { nav.navigate(Routes.QUESTIONS) { launchSingleTop = true } })
        }
        composable(Routes.QUESTIONS) {
            QuestionsScreen(
                onBack = { nav.safeBack() },
                onOpenReview = { nav.navigate(Routes.REVIEW) { launchSingleTop = true } }
            )
        }
        composable(Routes.REVIEW) {
            ReviewScreen(
                onBack = { nav.safeBack() },
                onOpenQuestions = {
                    if (!nav.popBackStack(Routes.QUESTIONS, inclusive = false)) nav.navigate(Routes.QUESTIONS)
                },
                onOpenBook = { nav.navigate(Routes.BOOK) { launchSingleTop = true } },
                onStartOver = { nav.popToRoot() }
            )
        }
        composable(Routes.BOOK) {
            BookScreen(
                onBack = { nav.safeBack() },
                onStartOver = { nav.popToRoot() }
            )
        }
    }
}
