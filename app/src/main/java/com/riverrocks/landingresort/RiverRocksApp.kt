package com.riverrocks.landingresort

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riverrocks.landingresort.ui.screens.*
import com.riverrocks.landingresort.viewmodel.ResortViewModel

sealed class BottomNavItem(val route: String, val icon: ImageVector, val label: String) {
    object Home : BottomNavItem("home", Icons.Default.Home, "Home")
    object Dining : BottomNavItem("dining", Icons.Default.Restaurant, "Dining")
    object Bookings : BottomNavItem("bookings", Icons.Default.ConfirmationNumber, "Bookings")
    object Profile : BottomNavItem("profile", Icons.Default.Person, "Profile")
    object Safety : BottomNavItem("safety", Icons.Default.HealthAndSafety, "Safety")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiverRocksApp() {
    val viewModel: ResortViewModel = viewModel()

    val navItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Dining,
        BottomNavItem.Bookings,
        BottomNavItem.Profile,
        BottomNavItem.Safety
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = viewModel.selectedTab.value == index,
                        onClick = { viewModel.selectedTab.value = index }
                    )
                }
            }
        }
    ) { paddingValues ->
        when (viewModel.selectedTab.value) {
            0 -> HomeScreen(viewModel = viewModel)
            1 -> DiningScreen(viewModel = viewModel)
            2 -> BookingsScreen(viewModel = viewModel)
            3 -> ProfileScreen(viewModel = viewModel)
            4 -> SafetyLinqScreen(viewModel = viewModel)
            else -> HomeScreen(viewModel = viewModel)
        }
    }
}
