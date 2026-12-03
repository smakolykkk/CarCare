package com.example.carcare.presentation.dashboard

import android.app.Application
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.allExpenseItems
import com.example.carcare.utils.averageConsumption
import com.example.carcare.utils.sumForMonth
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class DashboardViewModel(application: Application) : BaseViewModel(application) {

    val vehicle = repository.activeVehicle.toState(null)

    // true until the data is loaded
    val isLoading = repository.activeVehicle
        .map { false }
        .toState(true)

    val monthExpenses = combine(
        repository.expenses,
        repository.fuelRecords,
        repository.serviceRecords
    ) { expenses, fuelRecords, serviceRecords ->
        val now = LocalDate.now()
        val items = allExpenseItems(expenses, fuelRecords, serviceRecords)
        sumForMonth(items, now.year, now.monthValue)
    }.toState(0.0)

    val fuelConsumption = repository.fuelRecords
        .map { averageConsumption(it) }
        .toState(null)

    val upcomingReminders = repository.reminders
        .map { reminders -> reminders.filter { !it.isCompleted }.take(3) }
        .toState(emptyList())

    val recentServices = repository.serviceRecords
        .map { it.take(3) }
        .toState(emptyList())
}
