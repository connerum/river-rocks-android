package com.riverrocks.landingresort

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import com.riverrocks.landingresort.ui.screens.BookingsScreen
import com.riverrocks.landingresort.ui.screens.DiningScreen
import com.riverrocks.landingresort.ui.screens.HomeScreen
import com.riverrocks.landingresort.ui.screens.ProfileScreen
import com.riverrocks.landingresort.ui.screens.SafetyLinqTab
import com.riverrocks.landingresort.viewmodel.ResortViewModel

private data class BottomNavItem(val index: Int, val icon: ImageVector, val label: String)

@Composable
fun RiverRocksApp() {
    val viewModel: ResortViewModel = viewModel()
    val selectedTab by viewModel.selectedTab.collectAsState()

    val navItems = listOf(
        BottomNavItem(0, Icons.Default.Home, "Home"),
        BottomNavItem(1, Icons.Default.Restaurant, "Dining"),
        BottomNavItem(2, Icons.Default.CalendarMonth, "Bookings"),
        BottomNavItem(3, Icons.Default.Map, "SafetyLinq"),
        BottomNavItem(4, Icons.Default.Person, "Profile"),
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                        selected = selectedTab == item.index,
                        onClick = { viewModel.navigateTo(item.index) },
                    )
                }
            }
        },
    ) { paddingValues ->
        val modifier = Modifier.padding(paddingValues)
        when (selectedTab) {
            0 -> HomeScreen(viewModel = viewModel, modifier = modifier)
            1 -> DiningScreen(viewModel = viewModel, modifier = modifier)
            2 -> BookingsScreen(viewModel = viewModel, modifier = modifier)
            3 -> SafetyLinqTab(viewModel = viewModel, modifier = modifier)
            4 -> ProfileScreen(viewModel = viewModel, modifier = modifier)
            else -> HomeScreen(viewModel = viewModel, modifier = modifier)
        }
    }
}
