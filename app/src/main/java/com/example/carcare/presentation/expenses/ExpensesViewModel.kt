package com.example.carcare.presentation.expenses

import android.app.Application
import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.allExpenseItems
import com.example.carcare.utils.monthlySums
import com.example.carcare.utils.sumByCategory
import com.example.carcare.utils.sumForMonth
import com.example.carcare.utils.sumForYear
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

data class ExpenseSummary(
    val year: Int = LocalDate.now().year,
    val monthTotal: Double = 0.0,
    val yearTotal: Double = 0.0,
    val monthlyTotals: List<Double> = List(12) { 0.0 },
    val categoryTotals: List<Pair<String, Double>> = emptyList()
)

class ExpensesViewModel(application: Application) : BaseViewModel(application) {

    val activeVehicle = repository.activeVehicle.toState(null)

    val expenses = repository.expenses.toState(emptyList())

    // fuel and service costs are counted too
    val summary = combine(
        repository.expenses,
        repository.fuelRecords,
        repository.serviceRecords
    ) { expenses, fuelRecords, serviceRecords ->
        val now = LocalDate.now()
        val items = allExpenseItems(expenses, fuelRecords, serviceRecords)
        ExpenseSummary(
            year = now.year,
            monthTotal = sumForMonth(items, now.year, now.monthValue),
            yearTotal = sumForYear(items, now.year),
            monthlyTotals = monthlySums(items, now.year),
            categoryTotals = sumByCategory(items, now.year)
        )
    }.toState(ExpenseSummary())

    suspend fun getExpense(id: Long): ExpenseEntity? = loadSafely { repository.getExpense(id) }

    fun save(expense: ExpenseEntity, onSaved: () -> Unit) {
        runSafely {
            repository.saveExpense(expense)
            onSaved()
        }
    }

    fun delete(expense: ExpenseEntity) {
        runSafely { repository.deleteExpense(expense) }
    }
}
