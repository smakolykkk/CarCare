package com.example.carcare

import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.utils.CATEGORY_FUEL
import com.example.carcare.utils.CATEGORY_SERVICE
import com.example.carcare.utils.ExpenseItem
import com.example.carcare.utils.allExpenseItems
import com.example.carcare.utils.monthlySums
import com.example.carcare.utils.sumByCategory
import com.example.carcare.utils.sumForMonth
import com.example.carcare.utils.sumForYear
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class ExpenseCalculatorTest {

    private fun day(year: Int, month: Int, dayOfMonth: Int) =
        LocalDate.of(year, month, dayOfMonth).toEpochDay()

    private val items = listOf(
        ExpenseItem(day(2025, 3, 5), 100.0, "Ubezpieczenie"),
        ExpenseItem(day(2025, 3, 20), 50.0, CATEGORY_FUEL),
        ExpenseItem(day(2025, 4, 1), 200.0, CATEGORY_FUEL),
        ExpenseItem(day(2024, 3, 10), 999.0, "Opony")
    )

    @Test
    fun sumForMonth_countsOnlyThatMonthAndYear() {
        assertEquals(150.0, sumForMonth(items, 2025, 3), 0.001)
    }

    @Test
    fun sumForMonth_withoutExpenses_isZero() {
        assertEquals(0.0, sumForMonth(items, 2025, 7), 0.001)
    }

    @Test
    fun sumForYear_countsOnlyThatYear() {
        assertEquals(350.0, sumForYear(items, 2025), 0.001)
        assertEquals(999.0, sumForYear(items, 2024), 0.001)
    }

    @Test
    fun monthlySums_returnsTwelveValues() {
        val sums = monthlySums(items, 2025)
        assertEquals(12, sums.size)
        assertEquals(150.0, sums[2], 0.001)
        assertEquals(200.0, sums[3], 0.001)
        assertEquals(0.0, sums[0], 0.001)
    }

    @Test
    fun sumByCategory_groupsAndSortsFromHighest() {
        val result = sumByCategory(items, 2025)
        assertEquals(2, result.size)
        assertEquals(CATEGORY_FUEL, result[0].first)
        assertEquals(250.0, result[0].second, 0.001)
        assertEquals("Ubezpieczenie", result[1].first)
    }

    @Test
    fun allExpenseItems_joinsExpensesFuelAndService() {
        val expense = ExpenseEntity(
            vehicleId = 1, title = "OC", date = day(2025, 1, 10),
            amount = 800.0, category = "Ubezpieczenie", notes = ""
        )
        val refueling = FuelRecordEntity(
            vehicleId = 1, date = day(2025, 1, 12), mileage = 10000,
            liters = 40.0, pricePerLiter = 6.0, totalCost = 240.0, fullTank = true
        )
        val service = ServiceRecordEntity(
            vehicleId = 1, name = "Wymiana oleju", description = "", date = day(2025, 1, 15),
            mileage = 10100, cost = 350.0, category = "Wymiana oleju", notes = ""
        )

        val result = allExpenseItems(listOf(expense), listOf(refueling), listOf(service))

        assertEquals(3, result.size)
        assertEquals(1390.0, sumForMonth(result, 2025, 1), 0.001)
        assertEquals(240.0, result.first { it.category == CATEGORY_FUEL }.amount, 0.001)
        assertEquals(350.0, result.first { it.category == CATEGORY_SERVICE }.amount, 0.001)
    }
}
