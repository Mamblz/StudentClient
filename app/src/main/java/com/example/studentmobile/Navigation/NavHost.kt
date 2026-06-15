package com.example.studentmobile.Navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studentmobile.Presentation.Screen.AssignmentDetailScreen
import com.example.studentmobile.Presentation.Screen.AssignmentsScreen
import com.example.studentmobile.Presentation.Screen.AuthScreen
import com.example.studentmobile.Presentation.Screen.LessonDetailScreen
import com.example.studentmobile.Presentation.Screen.LessonsScreen
import com.example.studentmobile.Presentation.Screen.MainScreen
import com.example.studentmobile.Presentation.Screen.MessagesScreen
import com.example.studentmobile.Presentation.Screen.SplashScreen


@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.SPLASH,
        modifier = modifier
    ) {
        composable(NavigationRoutes.SPLASH) {
            SplashScreen(navController = navController)
        }
        composable(NavigationRoutes.AUTH) {
            AuthScreen(navController = navController)
        }
        composable(NavigationRoutes.MAIN) {
            MainScreen(navController = navController)
        }
        composable(NavigationRoutes.LESSONS) {
            LessonsScreen(navController = navController)
        }
        composable(
            route = NavigationRoutes.LESSON_DETAIL,
            arguments = listOf(navArgument("lessonId") { type = NavType.IntType })
        ) { backStackEntry ->
            val lessonId = backStackEntry.arguments?.getInt("lessonId") ?: 0
            LessonDetailScreen(navController = navController, lessonId = lessonId)
        }
        composable(
            route = NavigationRoutes.ASSIGNMENT_DETAIL,
            arguments = listOf(navArgument("assignmentId") { type = NavType.IntType })
        ) { backStackEntry ->
            val assignmentId = backStackEntry.arguments?.getInt("assignmentId") ?: 0
            AssignmentDetailScreen(navController = navController, assignmentId = assignmentId)
        }
        composable(NavigationRoutes.ASSIGNMENTS) {
            AssignmentsScreen(navController = navController)
        }
        composable(NavigationRoutes.MESSAGES) {
            MessagesScreen(navController = navController)
        }
    }
}