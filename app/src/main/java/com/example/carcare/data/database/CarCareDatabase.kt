package com.example.carcare.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.carcare.data.dao.ExpenseDao
import com.example.carcare.data.dao.FuelRecordDao
import com.example.carcare.data.dao.ReminderDao
import com.example.carcare.data.dao.ServiceRecordDao
import com.example.carcare.data.dao.VehicleDao
import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.data.entity.VehicleEntity

// Room database - one table for each entity, the DAOs are below
@Database(
    entities = [
        VehicleEntity::class,
        ServiceRecordEntity::class,
        FuelRecordEntity::class,
        ExpenseEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CarCareDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun serviceRecordDao(): ServiceRecordDao
    abstract fun fuelRecordDao(): FuelRecordDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun reminderDao(): ReminderDao
}
