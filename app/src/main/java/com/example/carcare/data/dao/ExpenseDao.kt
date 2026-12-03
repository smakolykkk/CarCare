package com.example.carcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carcare.data.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query(
        "SELECT * FROM expenses " +
            "WHERE vehicleId = (SELECT id FROM vehicles WHERE isActive = 1 LIMIT 1) " +
            "ORDER BY date DESC, id DESC"
    )
    fun getForActiveVehicle(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: Long): ExpenseEntity?

    @Insert
    suspend fun insert(record: ExpenseEntity): Long

    @Update
    suspend fun update(record: ExpenseEntity)

    @Delete
    suspend fun delete(record: ExpenseEntity)
}
