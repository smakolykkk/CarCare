package com.example.carcare.utils

import com.example.carcare.data.entity.ReminderEntity

const val NOTIFY_DAYS_BEFORE = 7
const val NOTIFY_KM_BEFORE = 500

// true if the date or mileage is close (or already passed)
fun isReminderDue(reminder: ReminderEntity, currentMileage: Int, today: Long = today()): Boolean {
    if (reminder.isCompleted) return false
    val dateIsClose = reminder.dueDate - today <= NOTIFY_DAYS_BEFORE
    val threshold = reminder.mileageThreshold
    val mileageIsClose = threshold != null && currentMileage >= threshold - NOTIFY_KM_BEFORE
    return dateIsClose || mileageIsClose
}

fun reminderStatusText(reminder: ReminderEntity, today: Long = today()): String {
    val daysLeft = reminder.dueDate - today
    return when {
        reminder.isCompleted -> "Wykonane"
        daysLeft < 0 -> "Po terminie"
        daysLeft == 0L -> "Dzisiaj"
        daysLeft == 1L -> "Jutro"
        else -> "Za $daysLeft dni"
    }
}
