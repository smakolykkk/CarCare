package com.example.carcare

import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.utils.isInPeriod
import com.example.carcare.utils.isReminderDue
import com.example.carcare.utils.PERIOD_ALL
import com.example.carcare.utils.PERIOD_LAST_YEAR
import com.example.carcare.utils.PERIOD_THIS_MONTH
import com.example.carcare.utils.PERIOD_THIS_YEAR
import com.example.carcare.utils.reminderStatusText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ReminderRulesTest {

    private val today = 20000L

    private fun reminder(dueDate: Long, mileageThreshold: Int? = null, completed: Boolean = false) =
        ReminderEntity(
            vehicleId = 1,
            title = "Wymiana oleju",
            description = "",
            dueDate = dueDate,
            mileageThreshold = mileageThreshold,
            isCompleted = completed
        )

    @Test
    fun reminderWithDistantDate_isNotDue() {
        assertFalse(isReminderDue(reminder(today + 30), currentMileage = 50000, today = today))
    }

    @Test
    fun reminderWithinSevenDays_isDue() {
        assertTrue(isReminderDue(reminder(today + 7), currentMileage = 50000, today = today))
    }

    @Test
    fun overdueReminder_isDue() {
        assertTrue(isReminderDue(reminder(today - 3), currentMileage = 50000, today = today))
    }

    @Test
    fun reminderCloseToMileageThreshold_isDue() {
        val oilChange = reminder(today + 200, mileageThreshold = 60000)
        assertTrue(isReminderDue(oilChange, currentMileage = 59600, today = today))
        assertFalse(isReminderDue(oilChange, currentMileage = 55000, today = today))
    }

    @Test
    fun completedReminder_isNeverDue() {
        assertFalse(isReminderDue(reminder(today - 3, completed = true), 50000, today))
    }

    @Test
    fun statusText_describesDaysLeft() {
        assertEquals("Dzisiaj", reminderStatusText(reminder(today), today))
        assertEquals("Jutro", reminderStatusText(reminder(today + 1), today))
        assertEquals("Za 5 dni", reminderStatusText(reminder(today + 5), today))
        assertEquals("Po terminie", reminderStatusText(reminder(today - 1), today))
        assertEquals("Wykonane", reminderStatusText(reminder(today - 1, completed = true), today))
    }

    @Test
    fun periodFilter_matchesMonthAndYear() {
        val now = LocalDate.of(2025, 5, 15)
        val thisMonth = LocalDate.of(2025, 5, 1).toEpochDay()
        val thisYear = LocalDate.of(2025, 1, 20).toEpochDay()
        val lastYear = LocalDate.of(2024, 5, 15).toEpochDay()

        assertTrue(isInPeriod(thisMonth, PERIOD_THIS_MONTH, now))
        assertFalse(isInPeriod(thisYear, PERIOD_THIS_MONTH, now))
        assertTrue(isInPeriod(thisYear, PERIOD_THIS_YEAR, now))
        assertFalse(isInPeriod(lastYear, PERIOD_THIS_YEAR, now))
        assertTrue(isInPeriod(lastYear, PERIOD_LAST_YEAR, now))
        assertTrue(isInPeriod(lastYear, PERIOD_ALL, now))
    }
}
