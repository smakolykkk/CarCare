package com.example.carcare.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// date = number of days since 1970-01-01 (LocalDate.toEpochDay())
// foreign key to vehicles - deleting a car deletes its refuelings too
@Entity(
    tableName = "fuel_records",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId")]
)
data class FuelRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val date: Long,
    val mileage: Int,
    val liters: Double,
    val pricePerLiter: Double,
    val totalCost: Double,
    val fullTank: Boolean
)
