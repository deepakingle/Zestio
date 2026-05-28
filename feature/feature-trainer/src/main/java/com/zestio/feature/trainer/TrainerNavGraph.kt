package com.zestio.feature.trainer

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navigation
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioPrimaryContainer
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.feature.trainer.chat.ChatScreen
import com.zestio.feature.trainer.payroll.PayrollScreen
import com.zestio.feature.trainer.program.EditProgramScreen
import com.zestio.feature.trainer.program.ProgramBuilderScreen
import com.zestio.feature.trainer.roster.RosterScreen

private enum class TrainerTab(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    ROSTER("trainer/roster", "Clients", Icons.Default.Group),
    PROGRAMS("trainer/programs", "Programs", Icons.Default.FitnessCenter),
    CHAT("trainer/chat", "Chat", Icons.AutoMirrored.Filled.Chat),
    PAYROLL("trainer/payroll", "Payroll", Icons.Default.AccountBalanceWallet)
}

@Composable
fun TrainerScaffold(onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    // Determine if a tab is selected (hide bottom bar on sub-screens)
    val showBottomBar = TrainerTab.entries.any { it.route == currentRoute }

    Scaffold(
        containerColor = ZestioBackground,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = ZestioSurface,
                    tonalElevation = 0.dp
                ) {
                    TrainerTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(TrainerTab.ROSTER.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(imageVector = tab.icon, contentDescription = tab.label)
                            },
                            label = {
                                Text(text = tab.label, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ZestioPrimary,
                                selectedTextColor = ZestioPrimary,
                                unselectedIconColor = ZestioTextSecondary,
                                unselectedTextColor = ZestioTextSecondary,
                                indicatorColor = ZestioPrimaryContainer
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = TrainerTab.ROSTER.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(TrainerTab.ROSTER.route) { RosterScreen(onLogout = onLogout) }
            composable(TrainerTab.PROGRAMS.route) {
                ProgramBuilderScreen(
                    onEditProgram = { programId ->
                        navController.navigate("trainer/programs/edit/$programId")
                    }
                )
            }
            composable(TrainerTab.CHAT.route) { ChatScreen() }
            composable(TrainerTab.PAYROLL.route) { PayrollScreen() }
            composable("trainer/programs/edit/{programId}") { backStackEntry ->
                val programId = backStackEntry.arguments?.getString("programId") ?: return@composable
                EditProgramScreen(
                    programId = programId,
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}

fun NavGraphBuilder.trainerNavGraph(navController: NavHostController, onLogout: () -> Unit = {}) {
    navigation(
        startDestination = "trainer/scaffold",
        route = "trainer_graph"
    ) {
        composable("trainer/scaffold") {
            TrainerScaffold(onLogout = onLogout)
        }
    }
}
