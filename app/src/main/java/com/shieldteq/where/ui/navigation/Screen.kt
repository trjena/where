package com.shieldteq.where.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    // Top-level destinations
    object UrlSetup : Screen("url_setup", "Setup Server", Icons.Default.Settings)
    object Login : Screen("login", "Login", Icons.Default.Lock)
    object MainContainer : Screen("main_container", "Where", Icons.Default.Home)

    // Tab destinations
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Friends : Screen("friends", "Friends", Icons.Default.People)
    object Groups : Screen("groups", "Groups", Icons.Default.Group)
    object Map : Screen("map", "Map", Icons.Default.Map)
}

val navTabs = listOf(
    Screen.Home,
    Screen.Friends,
    Screen.Groups,
    Screen.Map
)
