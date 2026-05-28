package com.zestio.feature.owner

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.People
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
import com.zestio.feature.owner.branding.GymBrandingScreen
import com.zestio.feature.owner.dashboard.DashboardScreen
import com.zestio.feature.owner.members.AddMemberScreen
import com.zestio.feature.owner.members.AtRiskMembersScreen
import com.zestio.feature.owner.members.MembersScreen
import com.zestio.feature.owner.pos.PosPaymentScreen
import com.zestio.feature.owner.schedule.ScheduleScreen
import com.zestio.feature.owner.staff.AddStaffScreen
import com.zestio.feature.owner.staff.StaffScreen

private enum class OwnerTab(
    val route: String,
    val label: String
) {
    DASHBOARD("owner/dashboard", "Dashboard"),
    MEMBERS("owner/membership", "Members"),
    POS("owner/pos", "POS"),
    STAFF("owner/staff", "Staff"),
    SCHEDULE("owner/schedule", "Schedule")
}

// Routes that should hide the bottom nav (detail / full-screen screens)
private val hiddenNavRoutes = setOf(
    "owner/add_member",
    "owner/add_staff",
    "owner/at_risk",
    "owner/branding"
)

@Composable
fun OwnerScaffold(onLogout: () -> Unit = {}) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val icons = listOf(
        Icons.Default.Dashboard,
        Icons.Default.People,
        Icons.Default.Payment,
        Icons.Default.Group,
        Icons.Default.CalendarMonth
    )

    val showBottomNav = currentRoute !in hiddenNavRoutes

    Scaffold(
        containerColor = ZestioBackground,
        bottomBar = {
            if (showBottomNav) {
                NavigationBar(
                    containerColor = ZestioSurface,
                    tonalElevation = 0.dp
                ) {
                    OwnerTab.entries.forEachIndexed { i, tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(OwnerTab.DASHBOARD.route) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = icons[i],
                                    contentDescription = tab.label
                                )
                            },
                            label = {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelSmall
                                )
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
            startDestination = OwnerTab.DASHBOARD.route,
            modifier = Modifier.padding(padding)
        ) {
            // ── Tab screens ────────────────────────────────────────────────
            composable(OwnerTab.DASHBOARD.route) {
                DashboardScreen(
                    onLogout = onLogout,
                    onAtRiskClick = { navController.navigate("owner/at_risk") },
                    onBrandingClick = { navController.navigate("owner/branding") }
                )
            }
            composable(OwnerTab.MEMBERS.route) {
                MembersScreen(
                    onBack = { navController.navigateUp() },
                    onAddMember = { navController.navigate("owner/add_member") }
                )
            }
            composable(OwnerTab.POS.route) {
                PosPaymentScreen(onBack = { navController.navigateUp() })
            }
            composable(OwnerTab.STAFF.route) {
                StaffScreen(
                    onBack = { navController.navigateUp() },
                    onAddStaff = { navController.navigate("owner/add_staff") }
                )
            }
            composable(OwnerTab.SCHEDULE.route) {
                ScheduleScreen()
            }

            // ── Detail / modal screens (no bottom nav) ─────────────────────
            composable("owner/add_member") {
                AddMemberScreen(onBack = { navController.navigateUp() })
            }
            composable("owner/add_staff") {
                AddStaffScreen(onBack = { navController.navigateUp() })
            }
            composable("owner/at_risk") {
                AtRiskMembersScreen(onBack = { navController.navigateUp() })
            }
            composable("owner/branding") {
                GymBrandingScreen(onBack = { navController.navigateUp() })
            }
        }
    }
}

fun NavGraphBuilder.ownerNavGraph(
    navController: NavHostController,
    onLogout: () -> Unit = {}
) {
    navigation(startDestination = "owner/scaffold", route = "owner_graph") {
        composable("owner/scaffold") {
            OwnerScaffold(onLogout = onLogout)
        }
    }
}
