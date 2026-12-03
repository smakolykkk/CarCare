package com.example.carcare.presentation.navigation

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.carcare.presentation.dashboard.DashboardScreen
import com.example.carcare.presentation.expenses.ExpenseFormScreen
import com.example.carcare.presentation.expenses.ExpensesScreen
import com.example.carcare.presentation.fuel.FuelFormScreen
import com.example.carcare.presentation.fuel.FuelScreen
import com.example.carcare.presentation.garage.GarageScreen
import com.example.carcare.presentation.garage.VehicleFormScreen
import com.example.carcare.presentation.reminders.ReminderFormScreen
import com.example.carcare.presentation.reminders.RemindersScreen
import com.example.carcare.presentation.service.ServiceFormScreen
import com.example.carcare.presentation.service.ServiceScreen
import com.example.carcare.presentation.settings.SettingsScreen

object Routes {
    const val DASHBOARD = "dashboard"
    const val SERVICE = "service"
    const val FUEL = "fuel"
    const val EXPENSES = "expenses"
    const val REMINDERS = "reminders"
    const val GARAGE = "garage"
    const val SETTINGS = "settings"

    // id = 0 means a new record
    const val VEHICLE_FORM = "vehicleForm"
    const val SERVICE_FORM = "serviceForm"
    const val FUEL_FORM = "fuelForm"
    const val EXPENSE_FORM = "expenseForm"
    const val REMINDER_FORM = "reminderForm"
}

private data class BottomTab(val route: String, val label: String, val icon: ImageVector)

private val bottomTabs = listOf(
    BottomTab(Routes.DASHBOARD, "Pulpit", Icons.Outlined.Home),
    BottomTab(Routes.SERVICE, "Serwis", Icons.Outlined.Build),
    BottomTab(Routes.FUEL, "Paliwo", Icons.Outlined.LocalGasStation),
    BottomTab(Routes.EXPENSES, "Wydatki", Icons.Outlined.AccountBalanceWallet),
    BottomTab(Routes.REMINDERS, "Terminy", Icons.Outlined.Notifications)
)

@Composable
fun CarCareNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomTabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { openTab(navController, tab.route) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        // all screens of the app, the app starts on the dashboard
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding)
        ) {
            val goBack: () -> Unit = { navController.popBackStack() }
            val openGarage: () -> Unit = { navController.navigate(Routes.GARAGE) }

            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    onOpenGarage = openGarage,
                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                    onAddVehicle = { openForm(navController, Routes.VEHICLE_FORM) },
                    onAddFuel = { openForm(navController, Routes.FUEL_FORM) },
                    onAddExpense = { openForm(navController, Routes.EXPENSE_FORM) },
                    onAddService = { openForm(navController, Routes.SERVICE_FORM) },
                    onOpenReminders = { openTab(navController, Routes.REMINDERS) },
                    onOpenService = { openTab(navController, Routes.SERVICE) }
                )
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(onBack = goBack)
            }
            composable(Routes.GARAGE) {
                GarageScreen(
                    onBack = goBack,
                    onOpenForm = { id -> openForm(navController, Routes.VEHICLE_FORM, id) }
                )
            }
            composable(Routes.SERVICE) {
                ServiceScreen(
                    onOpenGarage = openGarage,
                    onOpenForm = { id -> openForm(navController, Routes.SERVICE_FORM, id) }
                )
            }
            composable(Routes.FUEL) {
                FuelScreen(
                    onOpenGarage = openGarage,
                    onOpenForm = { id -> openForm(navController, Routes.FUEL_FORM, id) }
                )
            }
            composable(Routes.EXPENSES) {
                ExpensesScreen(
                    onOpenGarage = openGarage,
                    onOpenForm = { id -> openForm(navController, Routes.EXPENSE_FORM, id) }
                )
            }
            composable(Routes.REMINDERS) {
                RemindersScreen(
                    onOpenGarage = openGarage,
                    onOpenForm = { id -> openForm(navController, Routes.REMINDER_FORM, id) }
                )
            }

            val idArgument = listOf(navArgument("id") { type = NavType.LongType })

            composable("${Routes.VEHICLE_FORM}/{id}", arguments = idArgument) { entry ->
                VehicleFormScreen(vehicleId = entry.arguments?.getLong("id") ?: 0L, onBack = goBack)
            }
            composable("${Routes.SERVICE_FORM}/{id}", arguments = idArgument) { entry ->
                ServiceFormScreen(recordId = entry.arguments?.getLong("id") ?: 0L, onBack = goBack)
            }
            composable("${Routes.FUEL_FORM}/{id}", arguments = idArgument) { entry ->
                FuelFormScreen(recordId = entry.arguments?.getLong("id") ?: 0L, onBack = goBack)
            }
            composable("${Routes.EXPENSE_FORM}/{id}", arguments = idArgument) { entry ->
                ExpenseFormScreen(expenseId = entry.arguments?.getLong("id") ?: 0L, onBack = goBack)
            }
            composable("${Routes.REMINDER_FORM}/{id}", arguments = idArgument) { entry ->
                ReminderFormScreen(reminderId = entry.arguments?.getLong("id") ?: 0L, onBack = goBack)
            }
        }
    }
}

// bottom bar - doesn't build a long back stack
private fun openTab(navController: NavHostController, route: String) {
    navController.navigate(route) {
        popUpTo(Routes.DASHBOARD) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun openForm(navController: NavHostController, formRoute: String, id: Long = 0L) {
    navController.navigate("$formRoute/$id")
}
