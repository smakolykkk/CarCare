package com.example.carcare.utils

import com.example.carcare.data.entity.FuelRecordEntity

// distance and fuel between two full tanks
data class ConsumptionSegment(
    val endDate: Long,
    val distance: Int,
    val liters: Double
) {
    val consumption: Double get() = liters / distance * 100
}

// "full to full" method:
// fuel used = everything added after a full tank up to the next full tank
// partial refuelings in between are added too, the rest is skipped
fun consumptionSegments(records: List<FuelRecordEntity>): List<ConsumptionSegment> {
    val sorted = records.sortedBy { it.mileage }
    val segments = mutableListOf<ConsumptionSegment>()
    var lastFullMileage: Int? = null
    var litersSinceFull = 0.0

    for (record in sorted) {
        if (lastFullMileage == null) {
            if (record.fullTank) lastFullMileage = record.mileage
            continue
        }
        litersSinceFull += record.liters
        if (record.fullTank) {
            val distance = record.mileage - lastFullMileage
            if (distance > 0) {
                segments.add(ConsumptionSegment(record.date, distance, litersSinceFull))
            }
            lastFullMileage = record.mileage
            litersSinceFull = 0.0
        }
    }
    return segments
}

// average l/100 km, null if there is not enough data
fun averageConsumption(records: List<FuelRecordEntity>): Double? {
    val segments = consumptionSegments(records)
    if (segments.isEmpty()) return null
    val totalLiters = segments.sumOf { it.liters }
    val totalDistance = segments.sumOf { it.distance }
    return totalLiters / totalDistance * 100
}

fun refuelingCost(liters: Double, pricePerLiter: Double): Double = liters * pricePerLiter

fun totalFuelCost(records: List<FuelRecordEntity>): Double = records.sumOf { it.totalCost }

fun totalLiters(records: List<FuelRecordEntity>): Double = records.sumOf { it.liters }

// cost of 100 km
fun costPer100Km(records: List<FuelRecordEntity>): Double? {
    val average = averageConsumption(records) ?: return null
    val liters = totalLiters(records)
    if (liters == 0.0) return null
    val averagePrice = totalFuelCost(records) / liters
    return average * averagePrice
}
