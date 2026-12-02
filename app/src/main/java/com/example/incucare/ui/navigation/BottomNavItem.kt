package com.example.incucare.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : BottomNavItem("dashboard", "Dashboard", Icons.Filled.Speed)
    object Controls : BottomNavItem("controls", "Controls", Icons.Filled.Tune)
    object AICandling : BottomNavItem("ai_candling", "AI Candling", Icons.Filled.CameraAlt)
    object HealthLogs : BottomNavItem("health_logs", "Health Logs", Icons.Filled.Assessment)
}
