package com.focusguard.app.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.*
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.focusguard.app.presentation.analytics.AnalyticsDashboard
import com.focusguard.app.presentation.blocking.BlockingScreen
import com.focusguard.app.presentation.task.*

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Tasks     : Screen("tasks",     "Tasks",     Icons.Default.CheckCircle)
    object Blocking  : Screen("blocking",  "Blocking",  Icons.Default.Block)
    object Analytics : Screen("analytics", "Analytics", Icons.Default.BarChart)
}
private val bottomScreens = listOf(Screen.Tasks, Screen.Blocking, Screen.Analytics)

@Composable
fun AppNavGraph() {
    val nav = rememberNavController()
    val backEntry by nav.currentBackStackEntryAsState()
    val current = backEntry?.destination
    val showBottom = bottomScreens.any { it.route == current?.route }
    Scaffold(bottomBar = {
        if (showBottom) NavigationBar {
            bottomScreens.forEach { s ->
                NavigationBarItem(
                    icon = { Icon(s.icon, s.label) }, label = { Text(s.label) },
                    selected = current?.hierarchy?.any { it.route == s.route } == true,
                    onClick = { nav.navigate(s.route) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } }
                )
            }
        }
    }) { _ ->
        NavHost(nav, Screen.Tasks.route) {
            composable(Screen.Tasks.route) { TaskListScreen { nav.navigate("task_detail/$it") } }
            composable("task_detail/{taskId}", listOf(navArgument("taskId") { type = NavType.StringType })) { backEntry ->
                TaskDetailScreen(backEntry.arguments?.getString("taskId") ?: "", { nav.popBackStack() })
            }
            composable(Screen.Blocking.route)  { BlockingScreen() }
            composable(Screen.Analytics.route) { AnalyticsDashboard() }
        }
    }
}
