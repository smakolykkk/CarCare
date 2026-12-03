package com.example.carcare.presentation.fuel

import android.app.Application
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.ConsumptionSegment
import com.example.carcare.utils.averageConsumption
import com.example.carcare.utils.consumptionSegments
import com.example.carcare.utils.costPer100Km
import com.example.carcare.utils.totalFuelCost
import com.example.carcare.utils.totalLiters
import kotlinx.coroutines.flow.map

data class FuelStats(
    val average: Double? = null,
    val costPer100Km: Double? = null,
    val totalCost: Double = 0.0,
    val totalLiters: Double = 0.0,
    val segments: List<ConsumptionSegment> = emptyList()
)

class FuelViewModel(application: Application) : BaseViewModel(application) {

    val activeVehicle = repository.activeVehicle.toState(null)

    val records = repository.fuelRecords.toState(emptyList())

    val stats = repository.fuelRecords
        .map { records ->
            FuelStats(
                average = averageConsumption(records),
                costPer100Km = costPer100Km(records),
                totalCost = totalFuelCost(records),
                totalLiters = totalLiters(records),
                segments = consumptionSegments(records)
            )
        }
        .toState(FuelStats())

    suspend fun getRecord(id: Long): FuelRecordEntity? = loadSafely { repository.getFuelRecord(id) }

    // for the lower mileage warning
    suspend fun previousMileage(record: FuelRecordEntity): Int? = loadSafely {
        repository.previousMileage(record.vehicleId, record.date, fuelIdToSkip = record.id)
    }

    fun save(record: FuelRecordEntity, onSaved: () -> Unit) {
        runSafely {
            repository.saveFuelRecord(record)
            onSaved()
        }
    }

    fun delete(record: FuelRecordEntity) {
        runSafely { repository.deleteFuelRecord(record) }
    }
}
