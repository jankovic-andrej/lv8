package com.example.animations

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(
    darkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {}
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "list",
        // TODO 6: Implementirati tranziciju unaprijed i unazad prilikom promjene zaslona.
        enterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left)
        },
        exitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left)
        },
        popEnterTransition = {
            slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right)
        },
        popExitTransition = {
            slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right)
        }
    ) {
        composable("list") {
            TaskListScreen(
                onTaskClick = { task -> navController.navigate("details/${task.id}") },
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme
            )
        }
        composable("details/{taskId}") { entry ->
            val id = entry.arguments?.getString("taskId")?.toIntOrNull()
            val task = allTasks.firstOrNull { it.id == id }

            if (task != null) {
                TaskDetailsScreen(task = task, onBack = { navController.popBackStack() })
            }
        }
    }
}