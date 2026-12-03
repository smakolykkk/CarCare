package com.example.carcare.presentation.garage

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.VehicleEntity
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.DropdownField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.FormScaffold
import com.example.carcare.presentation.components.MileageWarningDialog
import com.example.carcare.presentation.components.VehiclePhoto
import com.example.carcare.utils.fuelTypes
import com.example.carcare.utils.isMileageLower
import com.example.carcare.utils.validateMileage
import com.example.carcare.utils.validateOptionalPositiveInt
import com.example.carcare.utils.validateRequired
import com.example.carcare.utils.validateVin
import com.example.carcare.utils.validateYear
import kotlinx.coroutines.launch

@Composable
fun VehicleFormScreen(
    vehicleId: Long,
    onBack: () -> Unit,
    viewModel: GarageViewModel = viewModel()
) {
    var brand by rememberSaveable { mutableStateOf("") }
    var model by rememberSaveable { mutableStateOf("") }
    var year by rememberSaveable { mutableStateOf("") }
    var registration by rememberSaveable { mutableStateOf("") }
    var vin by rememberSaveable { mutableStateOf("") }
    var engineCapacity by rememberSaveable { mutableStateOf("") }
    var fuelType by rememberSaveable { mutableStateOf(fuelTypes.first()) }
    var mileage by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var isActive by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    var brandError by remember { mutableStateOf<String?>(null) }
    var modelError by remember { mutableStateOf<String?>(null) }
    var yearError by remember { mutableStateOf<String?>(null) }
    var vinError by remember { mutableStateOf<String?>(null) }
    var engineError by remember { mutableStateOf<String?>(null) }
    var mileageError by remember { mutableStateOf<String?>(null) }

    // saved mileage (when editing), for the warning
    var savedMileage by rememberSaveable { mutableStateOf<Int?>(null) }
    var showMileageWarning by rememberSaveable { mutableStateOf(false) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    val scope = rememberCoroutineScope()

    // fill the form only once when editing
    LaunchedEffect(vehicleId) {
        if (vehicleId != 0L && !loaded) {
            val vehicle = viewModel.getVehicle(vehicleId)
            if (vehicle != null) {
                brand = vehicle.brand
                model = vehicle.model
                year = vehicle.year.toString()
                registration = vehicle.registrationNumber
                vin = vehicle.vin
                engineCapacity = vehicle.engineCapacity?.toString() ?: ""
                fuelType = vehicle.fuelType
                mileage = vehicle.currentMileage.toString()
                savedMileage = vehicle.currentMileage
                photoPath = vehicle.photoPath
                isActive = vehicle.isActive
            }
            loaded = true
        }
    }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                // if it fails we keep the old photo
                val newPath = viewModel.savePhoto(uri)
                if (newPath != null) photoPath = newPath
            }
        }
    }

    fun buildVehicle() = VehicleEntity(
        id = vehicleId,
        brand = brand.trim(),
        model = model.trim(),
        year = year.trim().toInt(),
        registrationNumber = registration.trim().uppercase(),
        vin = vin.trim().uppercase(),
        engineCapacity = engineCapacity.trim().toIntOrNull(),
        fuelType = fuelType,
        currentMileage = mileage.trim().toInt(),
        photoPath = photoPath,
        isActive = isActive
    )

    fun save() {
        brandError = validateRequired(brand)
        modelError = validateRequired(model)
        yearError = validateYear(year)
        vinError = validateVin(vin)
        engineError = validateOptionalPositiveInt(engineCapacity)
        mileageError = validateMileage(mileage)

        val errors = listOf(brandError, modelError, yearError, vinError, engineError, mileageError)
        if (errors.any { it != null }) return

        // warn if the mileage is lower than before
        if (isMileageLower(mileage.trim().toInt(), savedMileage)) {
            showMileageWarning = true
        } else {
            viewModel.save(buildVehicle(), onSaved = onBack)
        }
    }

    FormScaffold(
        title = if (vehicleId == 0L) "Nowy pojazd" else "Edycja pojazdu",
        onBack = onBack,
        onSave = { save() }
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VehiclePhoto(photoPath = photoPath, modifier = Modifier.size(88.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                OutlinedButton(onClick = {
                    photoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }) {
                    Icon(Icons.Outlined.AddAPhoto, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (photoPath == null) "Dodaj zdjęcie" else "Zmień zdjęcie")
                }
                if (photoPath != null) {
                    TextButton(onClick = { photoPath = null }) { Text("Usuń zdjęcie") }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        AppTextField(brand, { brand = it }, "Marka *", error = brandError)
        AppTextField(model, { model = it }, "Model *", error = modelError)
        AppTextField(year, { year = it }, "Rok produkcji *", error = yearError, keyboardType = KeyboardType.Number)
        AppTextField(registration, { registration = it }, "Numer rejestracyjny")
        AppTextField(vin, { vin = it }, "Numer VIN", error = vinError)
        AppTextField(
            engineCapacity, { engineCapacity = it }, "Pojemność silnika (cm³)",
            error = engineError, keyboardType = KeyboardType.Number
        )
        DropdownField("Rodzaj paliwa", fuelTypes, fuelType, { fuelType = it })
        AppTextField(
            mileage, { mileage = it }, "Aktualny przebieg (km) *",
            error = mileageError, keyboardType = KeyboardType.Number
        )
    }

    val previousMileage = savedMileage
    if (showMileageWarning && previousMileage != null) {
        MileageWarningDialog(
            newMileage = mileage.trim().toInt(),
            previousMileage = previousMileage,
            onConfirm = {
                showMileageWarning = false
                viewModel.save(buildVehicle(), onSaved = onBack)
            },
            onDismiss = { showMileageWarning = false }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}
