package com.example.carcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carcare.data.entity.FuelRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FuelRecordDao {

    @Query(
        "SELECT * FROM fuel_records " +
            "WHERE vehicleId = (SELECT id FROM vehicles WHERE isActive = 1 LIMIT 1) " +
            "ORDER BY date DESC, mileage DESC"
    )
    fun getForActiveVehicle(): Flow<List<FuelRecordEntity>>

    @Query("SELECT * FROM fuel_records WHERE id = :id")
    suspend fun getById(id: Long): FuelRecordEntity?

    // highest mileage before this date (without the record we are editing)
    @Query(
        "SELECT MAX(mileage) FROM fuel_records " +
            "WHERE vehicleId = :vehicleId AND date <= :date AND id != :skipId"
    )
    suspend fun getHighestMileage(vehicleId: Long, date: Long, skipId: Long): Int?

    @Insert
    suspend fun insert(record: FuelRecordEntity): Long

    @Update
    suspend fun update(record: FuelRecordEntity)

    @Delete
    suspend fun delete(record: FuelRecordEntity)
}
