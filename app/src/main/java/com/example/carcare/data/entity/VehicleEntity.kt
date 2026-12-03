package com.example.carcare.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vehicles")
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val brand: String,
    val model: String,
    val year: Int,
    val registrationNumber: String,
    val vin: String,
    val engineCapacity: Int?,
    val fuelType: String,
    val currentMileage: Int,
    val photoPath: String? = null,
    val isActive: Boolean = false
)

fun VehicleEntity.displayName(): String = "$brand $model"
