package com.example.carcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carcare.data.entity.ServiceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRecordDao {

    @Query(
        "SELECT * FROM service_records " +
            "WHERE vehicleId = (SELECT id FROM vehicles WHERE isActive = 1 LIMIT 1) " +
            "ORDER BY date DESC, id DESC"
    )
    fun getForActiveVehicle(): Flow<List<ServiceRecordEntity>>

    @Query("SELECT * FROM service_records WHERE id = :id")
    suspend fun getById(id: Long): ServiceRecordEntity?

    // highest mileage before this date (without the record we are editing)
    @Query(
        "SELECT MAX(mileage) FROM service_records " +
            "WHERE vehicleId = :vehicleId AND date <= :date AND id != :skipId"
    )
    suspend fun getHighestMileage(vehicleId: Long, date: Long, skipId: Long): Int?

    @Insert
    suspend fun insert(record: ServiceRecordEntity): Long

    @Update
    suspend fun update(record: ServiceRecordEntity)

    @Delete
    suspend fun delete(record: ServiceRecordEntity)
}
