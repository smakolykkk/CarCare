package com.example.carcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carcare.data.entity.ReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Query(
        "SELECT * FROM reminders " +
            "WHERE vehicleId = (SELECT id FROM vehicles WHERE isActive = 1 LIMIT 1) " +
            "ORDER BY isCompleted, dueDate"
    )
    fun getForActiveVehicle(): Flow<List<ReminderEntity>>

    @Query("SELECT * FROM reminders WHERE id = :id")
    suspend fun getById(id: Long): ReminderEntity?

    @Query("SELECT * FROM reminders WHERE isCompleted = 0")
    suspend fun getPending(): List<ReminderEntity>

    @Insert
    suspend fun insert(record: ReminderEntity): Long

    @Update
    suspend fun update(record: ReminderEntity)

    @Delete
    suspend fun delete(record: ReminderEntity)
}
