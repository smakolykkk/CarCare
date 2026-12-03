package com.example.carcare

import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.utils.averageConsumption
import com.example.carcare.utils.consumptionSegments
import com.example.carcare.utils.costPer100Km
import com.example.carcare.utils.refuelingCost
import com.example.carcare.utils.totalFuelCost
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FuelCalculatorTest {

    private fun refueling(mileage: Int, liters: Double, fullTank: Boolean = true, price: Double = 6.0) =
        FuelRecordEntity(
            vehicleId = 1,
            date = 20000L + mileage / 100,
            mileage = mileage,
            liters = liters,
            pricePerLiter = price,
            totalCost = refuelingCost(liters, price),
            fullTank = fullTank
        )

    @Test
    fun noRecords_givesNoAverage() {
        assertNull(averageConsumption(emptyList()))
    }

    @Test
    fun singleFullTank_isNotEnoughToCalculate() {
        assertNull(averageConsumption(listOf(refueling(10000, 40.0))))
    }

    @Test
    fun twoFullTanks_useDistanceAndSecondRefueling() {
        val records = listOf(refueling(10000, 40.0), refueling(10500, 30.0))
        // 30 l on 500 km = 6 l/100 km
        assertEquals(6.0, averageConsumption(records)!!, 0.001)
    }

    @Test
    fun partialRefueling_isAddedToTheNextFullTank() {
        val records = listOf(
            refueling(10000, 40.0),
            refueling(10300, 15.0, fullTank = false),
            refueling(10600, 27.0)
        )
        // (15 + 27) l on 600 km = 7 l/100 km
        assertEquals(7.0, averageConsumption(records)!!, 0.001)
        assertEquals(1, consumptionSegments(records).size)
    }

    @Test
    fun recordsBeforeFirstFullTankAndAfterLastOne_areIgnored() {
        val records = listOf(
            refueling(9800, 20.0, fullTank = false),
            refueling(10000, 40.0),
            refueling(10400, 28.0),
            refueling(10700, 10.0, fullTank = false)
        )
        // only 28 l on 400 km counts
        assertEquals(7.0, averageConsumption(records)!!, 0.001)
    }

    @Test
    fun orderOfRecords_doesNotMatter() {
        val records = listOf(refueling(10500, 30.0), refueling(10000, 40.0))
        assertEquals(6.0, averageConsumption(records)!!, 0.001)
    }

    @Test
    fun average_isWeightedByDistance() {
        val records = listOf(
            refueling(10000, 40.0),
            refueling(10200, 20.0),
            refueling(11000, 40.0)
        )
        // 60 l on 1000 km = 6 l/100 km (not the mean of 10 and 5)
        assertEquals(6.0, averageConsumption(records)!!, 0.001)
        assertEquals(2, consumptionSegments(records).size)
    }

    @Test
    fun onlyPartialRefuelings_giveNoAverage() {
        val records = listOf(
            refueling(10000, 20.0, fullTank = false),
            refueling(10300, 20.0, fullTank = false)
        )
        assertNull(averageConsumption(records))
    }

    @Test
    fun refuelingCost_multipliesLitersByPrice() {
        assertEquals(259.6, refuelingCost(40.0, 6.49), 0.001)
    }

    @Test
    fun totalFuelCost_sumsAllRecords() {
        val records = listOf(
            refueling(10000, 40.0, price = 6.0),
            refueling(10500, 30.0, price = 7.0)
        )
        assertEquals(450.0, totalFuelCost(records), 0.001)
    }

    @Test
    fun costPer100Km_usesAverageConsumptionAndAveragePrice() {
        val records = listOf(
            refueling(10000, 40.0, price = 6.0),
            refueling(10500, 30.0, price = 6.0)
        )
        // 6 l/100 km * 6 zł = 36 zł
        assertEquals(36.0, costPer100Km(records)!!, 0.001)
    }
}
