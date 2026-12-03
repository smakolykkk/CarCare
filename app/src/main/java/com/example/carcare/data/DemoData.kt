package com.example.carcare.data

import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.data.entity.VehicleEntity
import com.example.carcare.data.repository.CarCareRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate

// example data for the presentation (Settings -> "Wczytaj przykładowe dane")
// dates are counted from today, so the data always looks current

private fun daysAgo(days: Long) = LocalDate.now().minusDays(days).toEpochDay()

private fun daysFromNow(days: Long) = LocalDate.now().plusDays(days).toEpochDay()

suspend fun insertDemoData(repository: CarCareRepository) {
    // delete old data first
    repository.deleteAllData()

    // first vehicle = active one
    repository.saveVehicle(
        VehicleEntity(
            brand = "Toyota", model = "Corolla", year = 2019, registrationNumber = "WX 4821K",
            vin = "SB1K93BE10E123456", engineCapacity = 1798, fuelType = "Hybryda", currentMileage = 81_900
        )
    )
    repository.saveVehicle(
        VehicleEntity(
            brand = "Skoda", model = "Fabia", year = 2015, registrationNumber = "KR 7Z310",
            vin = "TMBEN25J0F3012345", engineCapacity = 999, fuelType = "Benzyna", currentMileage = 142_300
        )
    )
    val carId = repository.vehicles.first().first { it.brand == "Toyota" }.id

    // refuelings every ~600 km, two of them not full tank
    addFuel(repository, carId, daysAgo(180), 84_350, 38.2, 6.29, fullTank = true)
    addFuel(repository, carId, daysAgo(155), 84_960, 40.1, 6.35, fullTank = true)
    addFuel(repository, carId, daysAgo(131), 85_610, 41.6, 6.19, fullTank = true)
    addFuel(repository, carId, daysAgo(105), 86_200, 37.4, 6.09, fullTank = false)
    addFuel(repository, carId, daysAgo(80), 86_840, 41.0, 6.15, fullTank = true)
    addFuel(repository, carId, daysAgo(55), 87_430, 38.3, 6.24, fullTank = true)
    addFuel(repository, carId, daysAgo(30), 88_050, 40.2, 6.05, fullTank = true)
    addFuel(repository, carId, daysAgo(5), 88_670, 39.9, 5.98, fullTank = true)
    addFuel(repository, carId, daysAgo(1), 88_910, 15.4, 5.95, fullTank = false)

    // services
    addService(repository, carId, "Wymiana oleju i filtrów", "Olej 0W-20, filtr oleju, filtr kabinowy", daysAgo(263), 82_400, 420.0, "Wymiana oleju")
    addService(repository, carId, "Przegląd w ASO", "Przegląd po 5 latach", daysAgo(196), 84_100, 690.0, "Przegląd okresowy")
    addService(repository, carId, "Klocki i tarcze przód", "", daysAgo(85), 86_700, 780.0, "Hamulce")
    addService(repository, carId, "Wymiana opon na zimowe", "Wymiana i wyważenie", daysAgo(27), 88_100, 160.0, "Opony")

    // other expenses
    addExpense(repository, carId, "Ubezpieczenie OC/AC", daysAgo(308), 1_840.0, "Ubezpieczenie")
    addExpense(repository, carId, "Badanie techniczne", daysAgo(195), 99.0, "Przegląd techniczny")
    addExpense(repository, carId, "Opony zimowe", daysAgo(28), 1_380.0, "Opony")
    addExpense(repository, carId, "Myjnia", daysAgo(11), 45.0, "Inne")
    addExpense(repository, carId, "Płyn do spryskiwaczy", daysAgo(1), 32.0, "Inne")

    // reminders (3 upcoming, 1 done)
    repository.saveReminder(ReminderEntity(vehicleId = carId, title = "Ubezpieczenie OC", description = "Odnowić polisę", dueDate = daysFromNow(26), mileageThreshold = null))
    repository.saveReminder(ReminderEntity(vehicleId = carId, title = "Wymiana oleju", description = "Co 15 000 km", dueDate = daysFromNow(102), mileageThreshold = 97_400))
    repository.saveReminder(ReminderEntity(vehicleId = carId, title = "Przegląd techniczny", description = "", dueDate = daysFromNow(170), mileageThreshold = null))
    repository.saveReminder(ReminderEntity(vehicleId = carId, title = "Wymiana opon na zimowe", description = "", dueDate = daysAgo(27), mileageThreshold = null, isCompleted = true))
}

private suspend fun addFuel(
    repository: CarCareRepository, vehicleId: Long, date: Long, mileage: Int,
    liters: Double, pricePerLiter: Double, fullTank: Boolean
) {
    val totalCost = Math.round(liters * pricePerLiter * 100) / 100.0
    repository.saveFuelRecord(
        FuelRecordEntity(
            vehicleId = vehicleId, date = date, mileage = mileage, liters = liters,
            pricePerLiter = pricePerLiter, totalCost = totalCost, fullTank = fullTank
        )
    )
}

private suspend fun addService(
    repository: CarCareRepository, vehicleId: Long, name: String, description: String,
    date: Long, mileage: Int, cost: Double, category: String
) {
    repository.saveServiceRecord(
        ServiceRecordEntity(
            vehicleId = vehicleId, name = name, description = description, date = date,
            mileage = mileage, cost = cost, category = category, notes = ""
        )
    )
}

private suspend fun addExpense(
    repository: CarCareRepository, vehicleId: Long, title: String, date: Long, amount: Double, category: String
) {
    repository.saveExpense(
        ExpenseEntity(vehicleId = vehicleId, title = title, date = date, amount = amount, category = category, notes = "")
    )
}
