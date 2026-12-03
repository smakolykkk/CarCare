package com.example.carcare.presentation.garage

import android.app.Application
import android.net.Uri
import com.example.carcare.data.entity.VehicleEntity
import com.example.carcare.presentation.BaseViewModel
import com.example.carcare.utils.saveVehiclePhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class GarageViewModel(application: Application) : BaseViewModel(application) {

    val vehicles = repository.vehicles.toState(emptyList())

    suspend fun getVehicle(id: Long): VehicleEntity? = loadSafely { repository.getVehicle(id) }

    fun save(vehicle: VehicleEntity, onSaved: () -> Unit) {
        runSafely {
            repository.saveVehicle(vehicle)
            onSaved()
        }
    }

    fun delete(vehicle: VehicleEntity) {
        runSafely { repository.deleteVehicle(vehicle) }
    }

    fun setActive(vehicle: VehicleEntity) {
        runSafely { repository.setActiveVehicle(vehicle.id) }
    }

    // scaling the photo takes a while, so not on the main thread
    suspend fun savePhoto(uri: Uri): String? {
        val path = withContext(Dispatchers.IO) {
            try {
                saveVehiclePhoto(getApplication(), uri)
            } catch (e: Exception) {
                null
            }
        }
        if (path == null) showError("Nie udało się wczytać wybranego zdjęcia.")
        return path
    }
}
