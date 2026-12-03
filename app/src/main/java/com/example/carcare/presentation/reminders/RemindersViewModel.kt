package com.example.carcare.presentation.reminders

import android.app.Application
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.checkRemindersNow

class RemindersViewModel(application: Application) : BaseViewModel(application) {

    val activeVehicle = repository.activeVehicle.toState(null)

    val reminders = repository.reminders.toState(emptyList())

    suspend fun getReminder(id: Long): ReminderEntity? = loadSafely { repository.getReminder(id) }

    fun save(reminder: ReminderEntity, onSaved: () -> Unit) {
        runSafely {
            repository.saveReminder(reminder)
            // check right away if the date is close
            checkRemindersNow(getApplication())
            onSaved()
        }
    }

    fun setCompleted(reminder: ReminderEntity, completed: Boolean) {
        runSafely { repository.saveReminder(reminder.copy(isCompleted = completed)) }
    }

    fun delete(reminder: ReminderEntity) {
        runSafely { repository.deleteReminder(reminder) }
    }
}
