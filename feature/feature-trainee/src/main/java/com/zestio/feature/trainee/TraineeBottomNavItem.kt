package com.zestio.feature.trainee

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector

enum class TraineeTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
) {
    HOME("trainee/home", "Home", Icons.Default.Home, Icons.Default.Home),
    WORKOUT("trainee/workout", "Workout", Icons.Default.FitnessCenter, Icons.Default.FitnessCenter),
    MEAL("trainee/meal_logger", "Meals", Icons.Default.Restaurant, Icons.Default.Restaurant),
    PROGRESS("trainee/progress", "Progress", Icons.Default.TrendingUp, Icons.Default.TrendingUp),
    HEALTH("trainee/health_connect", "Health", Icons.Default.Favorite, Icons.Default.Favorite),
    PROFILE("trainee/profile", "Profile", Icons.Default.Person, Icons.Default.Person)
}
