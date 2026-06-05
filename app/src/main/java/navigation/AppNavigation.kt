package com.example.aicoach.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.aicoach.ui.AIScreen
import com.example.aicoach.ui.DashboardScreen
import com.example.aicoach.ui.OnboardingScreen
import com.example.aicoach.ui.StatsScreen
import com.example.aicoach.viewmodel.DevelopmentViewModel
import com.example.aicoach.viewmodel.ThemeViewModel

@Composable
fun AppNavigation(
    viewModel: DevelopmentViewModel,
    themeViewModel: ThemeViewModel
) {
    val navController = rememberNavController()
    val onboardingData by viewModel.onboardingData.collectAsState()

    NavHost(
        navController = navController,
        startDestination = if (onboardingData != null) "dashboard" else "onboarding"
    ) {
        composable("onboarding") {
            OnboardingScreen(
                viewModel = viewModel,
                themeViewModel = themeViewModel,
                onFinish = {
                    navController.navigate("dashboard") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                },
                onOpenAI = {
                    navController.navigate("ai") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }
            )
        }

        composable("dashboard") {
            DashboardScreen(
                viewModel = viewModel,
                themeViewModel = themeViewModel,
                onOpenAI = { navController.navigate("ai") },
                onOpenStats = { navController.navigate("stats") },
                onBack = {
                    navController.navigate("onboarding") {
                        popUpTo("dashboard") { inclusive = true }
                    }
                }
            )
        }

        composable("stats") {
            StatsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable("ai") {
            AIScreen(
                viewModel = viewModel,
                themeViewModel = themeViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}