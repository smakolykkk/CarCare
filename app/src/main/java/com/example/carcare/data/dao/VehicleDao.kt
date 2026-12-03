package com.example.carcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.carcare.data.entity.VehicleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {

    @Query("SELECT * FROM vehicles ORDER BY brand, model")
    fun getAll(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE isActive = 1 LIMIT 1")
    fun getActive(): Flow<VehicleEntity?>

    @Query("SELECT * FROM vehicles WHERE id = :id")
    suspend fun getById(id: Long): VehicleEntity?

    @Query("SELECT COUNT(*) FROM vehicles WHERE isActive = 1")
    suspend fun countActive(): Int

    @Query("SELECT id FROM vehicles ORDER BY id LIMIT 1")
    suspend fun getFirstId(): Long?

    @Insert
    suspend fun insert(vehicle: VehicleEntity): Long

    @Update
    suspend fun update(vehicle: VehicleEntity)

    @Delete
    suspend fun delete(vehicle: VehicleEntity)

    // only one vehicle can be active
    @Query("UPDATE vehicles SET isActive = (id = :id)")
    suspend fun setActive(id: Long)

    // mileage can only go up
    @Query("UPDATE vehicles SET currentMileage = :mileage WHERE id = :id AND currentMileage < :mileage")
    suspend fun raiseMileage(id: Long, mileage: Int)
}
