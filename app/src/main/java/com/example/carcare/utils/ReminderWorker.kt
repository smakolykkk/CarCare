package com.example.carcare.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.carcare.CarCareApp
import com.example.carcare.data.entity.displayName
import java.util.concurrent.TimeUnit

// runs in the background, sends notifications for close reminders
class ReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as CarCareApp
        // notifications turned off in settings
        if (!app.settings.notificationsEnabled.value) return Result.success()

        val repository = app.repository

        for (reminder in repository.getPendingReminders()) {
            val vehicle = repository.getVehicle(reminder.vehicleId) ?: continue
            if (isReminderDue(reminder, vehicle.currentMileage)) {
                showReminderNotification(applicationContext, reminder, vehicle.displayName())
            }
        }
        return Result.success()
    }
}

// once a day, even when the app is closed
fun scheduleDailyReminderCheck(context: Context) {
    val request = PeriodicWorkRequestBuilder<ReminderWorker>(1, TimeUnit.DAYS).build()
    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        "daily_reminder_check",
        ExistingPeriodicWorkPolicy.KEEP,
        request
    )
}

// run the check right after saving a reminder
fun checkRemindersNow(context: Context) {
    val request = OneTimeWorkRequestBuilder<ReminderWorker>().build()
    WorkManager.getInstance(context).enqueue(request)
}
