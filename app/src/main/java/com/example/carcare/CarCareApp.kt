package com.example.carcare

import android.app.Application
import androidx.room.Room
import com.example.carcare.data.database.CarCareDatabase
import com.example.carcare.data.repository.CarCareRepository
import com.example.carcare.data.settings.AppSettings
import com.example.carcare.utils.createNotificationChannel
import com.example.carcare.utils.scheduleDailyReminderCheck

class CarCareApp : Application() {

    // one database and one repository for the whole app (created on first use)
    val database: CarCareDatabase by lazy {
        Room.databaseBuilder(this, CarCareDatabase::class.java, "carcare.db").build()
    }

    val repository: CarCareRepository by lazy { CarCareRepository(database) }

    // settings: theme, notifications, app lock
    val settings: AppSettings by lazy { AppSettings(this) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel(this)
        scheduleDailyReminderCheck(this)
    }
}
