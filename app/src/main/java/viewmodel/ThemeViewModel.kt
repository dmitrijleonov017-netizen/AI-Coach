package com.example.aicoach.viewmodel

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class ThemeViewModel : ViewModel() {
    val isDarkTheme: MutableState<Boolean> = mutableStateOf(true)

    fun toggleTheme() {
        isDarkTheme.value = !isDarkTheme.value
    }

    fun setDarkTheme(isDark: Boolean) {
        isDarkTheme.value = isDark
    }
}