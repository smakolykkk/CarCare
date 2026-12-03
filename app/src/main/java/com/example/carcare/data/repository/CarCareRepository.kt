package com.example.carcare.data.repository

import com.example.carcare.data.database.CarCareDatabase
import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.data.entity.VehicleEntity
import kotlinx.coroutines.flow.first
import java.io.File

// all ViewModels get their data from here (they don't use DAOs directly)
// lists are always for the active vehicle
class CarCareRepository(database: CarCareDatabase) {

    private val vehicleDao = database.vehicleDao()
    private val serviceDao = database.serviceRecordDao()
    private val fuelDao = database.fuelRecordDao()
    private val expenseDao = database.expenseDao()
    private val reminderDao = database.reminderDao()

    // Vehicles

    val vehicles = vehicleDao.getAll()
    val activeVehicle = vehicleDao.getActive()

    suspend fun getVehicle(id: Long) = vehicleDao.getById(id)

    suspend fun saveVehicle(vehicle: VehicleEntity) {
        if (vehicle.id == 0L) {
            // first vehicle becomes active
            val noActiveVehicle = vehicleDao.countActive() == 0
            vehicleDao.insert(vehicle.copy(isActive = noActiveVehicle))
        } else {
            vehicleDao.update(vehicle)
        }
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity) {
        vehicleDao.delete(vehicle)
        vehicle.photoPath?.let { File(it).delete() }
        if (vehicle.isActive) {
            val nextId = vehicleDao.getFirstId()
            if (nextId != null) vehicleDao.setActive(nextId)
        }
    }

    suspend fun setActiveVehicle(id: Long) = vehicleDao.setActive(id)

    // used by the demo data - records are deleted with the vehicle (CASCADE)
    suspend fun deleteAllData() {
        vehicles.first().forEach { deleteVehicle(it) }
    }

    // Service records

    val serviceRecords = serviceDao.getForActiveVehicle()

    suspend fun getServiceRecord(id: Long) = serviceDao.getById(id)

    suspend fun saveServiceRecord(record: ServiceRecordEntity) {
        if (record.id == 0L) serviceDao.insert(record) else serviceDao.update(record)
        vehicleDao.raiseMileage(record.vehicleId, record.mileage)
    }

    suspend fun deleteServiceRecord(record: ServiceRecordEntity) = serviceDao.delete(record)

    // Fuel records

    val fuelRecords = fuelDao.getForActiveVehicle()

    suspend fun getFuelRecord(id: Long) = fuelDao.getById(id)

    suspend fun saveFuelRecord(record: FuelRecordEntity) {
        if (record.id == 0L) fuelDao.insert(record) else fuelDao.update(record)
        vehicleDao.raiseMileage(record.vehicleId, record.mileage)
    }

    suspend fun deleteFuelRecord(record: FuelRecordEntity) = fuelDao.delete(record)

    // Mileage check

    // highest mileage saved before this date (refuelings + services)
    // skips the record we are editing, and if there is nothing yet we use the vehicle mileage
    suspend fun previousMileage(
        vehicleId: Long,
        date: Long,
        fuelIdToSkip: Long = 0L,
        serviceIdToSkip: Long = 0L
    ): Int? {
        val fuelMileage = fuelDao.getHighestMileage(vehicleId, date, fuelIdToSkip)
        val serviceMileage = serviceDao.getHighestMileage(vehicleId, date, serviceIdToSkip)
        val highest = listOfNotNull(fuelMileage, serviceMileage).maxOrNull()
        if (highest != null) return highest

        val isNewRecord = fuelIdToSkip == 0L && serviceIdToSkip == 0L
        return if (isNewRecord) vehicleDao.getById(vehicleId)?.currentMileage else null
    }

    // Expenses

    val expenses = expenseDao.getForActiveVehicle()

    suspend fun getExpense(id: Long) = expenseDao.getById(id)

    suspend fun saveExpense(expense: ExpenseEntity) {
        if (expense.id == 0L) expenseDao.insert(expense) else expenseDao.update(expense)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) = expenseDao.delete(expense)

    // Reminders

    val reminders = reminderDao.getForActiveVehicle()

    suspend fun getReminder(id: Long) = reminderDao.getById(id)

    suspend fun getPendingReminders() = reminderDao.getPending()

    suspend fun saveReminder(reminder: ReminderEntity) {
        if (reminder.id == 0L) reminderDao.insert(reminder) else reminderDao.update(reminder)
    }

    suspend fun deleteReminder(reminder: ReminderEntity) = reminderDao.delete(reminder)
}
