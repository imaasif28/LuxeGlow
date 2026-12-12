package com.example.luxeglow.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.tooling.preview.Preview
import com.example.luxeglow.domain.model.User
import com.example.luxeglow.domain.model.UserRole
import com.example.luxeglow.presentation.alerts.RestockAlertsScreen
import com.example.luxeglow.presentation.auth.AuthScreen
import com.example.luxeglow.presentation.catalog.CatalogScreen
import com.example.luxeglow.presentation.inventory.InventoryScreen
import com.example.luxeglow.presentation.reports.ReportsScreen
import com.example.luxeglow.presentation.theme.LuxeGlowTheme
import com.example.luxeglow.presentation.users.UsersScreen

private enum class LuxeGlowTab(val label: String, val icon: ImageVector) {
    SHOP("Shop / POS", Icons.Default.Storefront),
    INVENTORY("Inventory", Icons.Default.Inventory2),
    ALERTS("Alerts", Icons.Default.Notifications),
    REPORTS("Reports", Icons.Default.BarChart),
    USERS("Users", Icons.Default.People)
}

@Composable
fun LuxeGlowRoot(mainViewModel: MainViewModel = hiltViewModel()) {
    val user by mainViewModel.currentUser.collectAsStateWithLifecycle()
    val alertCount by mainViewModel.unacknowledgedAlertCount.collectAsStateWithLifecycle()

    LuxeGlowRootContent(
        user = user,
        alertCount = alertCount,
        onSignOut = mainViewModel::signOut
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LuxeGlowRootContent(
    user: User?,
    alertCount: Int,
    onSignOut: () -> Unit = {}
) {
    if (user == null) {
        AuthScreen()
        return
    }

    val visibleTabs = remember(user.role) {
        buildList {
            add(LuxeGlowTab.SHOP)
            if (user.role.canManageInventory) add(LuxeGlowTab.INVENTORY)
            if (user.role.canViewRestockAlerts) add(LuxeGlowTab.ALERTS)
            if (user.role.canViewReports) add(LuxeGlowTab.REPORTS)
            if (user.role.canManageUsers) add(LuxeGlowTab.USERS)
        }
    }

    var selectedTab by remember(user.id) { mutableStateOf(LuxeGlowTab.SHOP) }
    if (selectedTab !in visibleTabs) {
        selectedTab = LuxeGlowTab.SHOP
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "${selectedTab.label} • ${user.role.displayName}",
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                actions = {
                    IconButton(onClick = onSignOut) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Sign Out")
                    }
                }
            )
        },
        bottomBar = {
            if (visibleTabs.size > 1) {
                NavigationBar {
                    visibleTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == selectedTab,
                            onClick = { selectedTab = tab },
                            icon = {
                                if (tab == LuxeGlowTab.ALERTS && alertCount > 0) {
                                    BadgedBox(badge = { Badge { Text(alertCount.toString()) } }) {
                                        Icon(tab.icon, contentDescription = tab.label)
                                    }
                                } else {
                                    Icon(tab.icon, contentDescription = tab.label)
                                }
                            },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedTab) {
                LuxeGlowTab.SHOP -> CatalogScreen()
                LuxeGlowTab.INVENTORY -> InventoryScreen()
                LuxeGlowTab.ALERTS -> RestockAlertsScreen()
                LuxeGlowTab.REPORTS -> ReportsScreen()
                LuxeGlowTab.USERS -> UsersScreen()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LuxeGlowRootPreview() {
    LuxeGlowTheme {
        LuxeGlowRootContent(
            user = User(
                id = "user-admin",
                name = "Maya Lin",
                email = "maya.admin@aafiyaglam.com",
                role = UserRole.ADMIN
            ),
            alertCount = 3
        )
    }
}
