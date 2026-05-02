package com.example.myapplication.ui.utils

import androidx.compose.runtime.mutableStateListOf
import com.example.myapplication.Screen

class NavigationState(initialScreen: Screen) {
    private val stack = mutableStateListOf(initialScreen)
    
    val currentScreen: Screen get() = stack.lastOrNull() ?: Screen.Login

    fun navigateTo(screen: Screen, clearStack: Boolean = false) {
        if (clearStack) {
            stack.clear()
        }
        stack.add(screen)
    }

    fun navigateBack() {
        if (stack.size > 1) {
            stack.removeAt(stack.size - 1)
        }
    }

    fun hasPrevious(): Boolean = stack.size > 1
    
    fun getPrevious(): Screen? = if (stack.size > 1) stack[stack.size - 2] else null
}
