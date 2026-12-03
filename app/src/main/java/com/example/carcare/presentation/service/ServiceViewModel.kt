package com.example.carcare.presentation.service

import android.app.Application
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.PERIOD_ALL
import com.example.carcare.utils.isInPeriod
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

const val ALL_CATEGORIES = "Wszystkie"

class ServiceViewModel(application: Application) : BaseViewModel(application) {

    val activeVehicle = repository.activeVehicle.toState(null)

    val selectedCategory = MutableStateFlow(ALL_CATEGORIES)
    val selectedPeriod = MutableStateFlow(PERIOD_ALL)

    // list updates when data or filters change
    val records = combine(
        repository.serviceRecords,
        selectedCategory,
        selectedPeriod
    ) { records, category, period ->
        records.filter { record ->
            val categoryMatches = category == ALL_CATEGORIES || record.category == category
            categoryMatches && isInPeriod(record.date, period)
        }
    }.toState(emptyList())

    suspend fun getRecord(id: Long): ServiceRecordEntity? = loadSafely { repository.getServiceRecord(id) }

    // for the lower mileage warning
    suspend fun previousMileage(record: ServiceRecordEntity): Int? = loadSafely {
        repository.previousMileage(record.vehicleId, record.date, serviceIdToSkip = record.id)
    }

    fun save(record: ServiceRecordEntity, onSaved: () -> Unit) {
        runSafely {
            repository.saveServiceRecord(record)
            onSaved()
        }
    }

    fun delete(record: ServiceRecordEntity) {
        runSafely { repository.deleteServiceRecord(record) }
    }
}
