package com.example.carcare.utils

import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import java.time.LocalDate

// one cost from any table (expense, refueling or service)
data class ExpenseItem(
    val date: Long,
    val amount: Double,
    val category: String
)

// sums include expenses, refuelings and services
fun allExpenseItems(
    expenses: List<ExpenseEntity>,
    fuelRecords: List<FuelRecordEntity>,
    serviceRecords: List<ServiceRecordEntity>
): List<ExpenseItem> {
    val items = mutableListOf<ExpenseItem>()
    expenses.forEach { items.add(ExpenseItem(it.date, it.amount, it.category)) }
    fuelRecords.forEach { items.add(ExpenseItem(it.date, it.totalCost, CATEGORY_FUEL)) }
    serviceRecords.forEach { items.add(ExpenseItem(it.date, it.cost, CATEGORY_SERVICE)) }
    return items
}

fun sumForYear(items: List<ExpenseItem>, year: Int): Double =
    items.filter { LocalDate.ofEpochDay(it.date).year == year }.sumOf { it.amount }

fun sumForMonth(items: List<ExpenseItem>, year: Int, month: Int): Double =
    items.filter {
        val date = LocalDate.ofEpochDay(it.date)
        date.year == year && date.monthValue == month
    }.sumOf { it.amount }

// 12 values, one per month
fun monthlySums(items: List<ExpenseItem>, year: Int): List<Double> =
    (1..12).map { month -> sumForMonth(items, year, month) }

// sum per category, biggest first
fun sumByCategory(items: List<ExpenseItem>, year: Int): List<Pair<String, Double>> {
    // category -> sum
    val totals = mutableMapOf<String, Double>()
    for (item in items) {
        if (LocalDate.ofEpochDay(item.date).year != year) continue
        val sumSoFar = totals[item.category] ?: 0.0
        totals[item.category] = sumSoFar + item.amount
    }
    // second = sum
    return totals.toList().sortedByDescending { it.second }
}
