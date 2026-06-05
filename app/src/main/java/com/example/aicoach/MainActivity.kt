package com.example.aicoach

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aicoach.ui.theme.AICoachTheme
import com.example.aicoach.viewmodel.DevelopmentViewModel
import com.example.aicoach.viewmodel.ThemeViewModel
import com.example.aicoach.navigation.AppNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val devViewModel: DevelopmentViewModel = viewModel()
            val themeViewModel: ThemeViewModel = viewModel()

            AICoachTheme(darkTheme = themeViewModel.isDarkTheme.value) {
                AppNavigation(devViewModel, themeViewModel)
            }
        }
    }
}