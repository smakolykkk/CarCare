package com.example.carcare.presentation.service

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.DateField
import com.example.carcare.presentation.components.DropdownField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.FieldError
import com.example.carcare.presentation.components.FormScaffold
import com.example.carcare.presentation.components.MileageWarningDialog
import com.example.carcare.utils.decimalToText
import com.example.carcare.utils.isMileageLower
import com.example.carcare.utils.parseDecimal
import com.example.carcare.utils.serviceCategories
import com.example.carcare.utils.today
import com.example.carcare.utils.validateMileage
import com.example.carcare.utils.validateNonNegativeNumber
import com.example.carcare.utils.validateNotFutureDate
import com.example.carcare.utils.validateRequired
import kotlinx.coroutines.launch

@Composable
fun ServiceFormScreen(
    recordId: Long,
    onBack: () -> Unit,
    viewModel: ServiceViewModel = viewModel()
) {
    val activeVehicle by viewModel.activeVehicle.collectAsState()

    var vehicleId by rememberSaveable { mutableStateOf(0L) }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var mileage by rememberSaveable { mutableStateOf("") }
    var cost by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(serviceCategories.first()) }
    var notes by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }

    var nameError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var mileageError by remember { mutableStateOf<String?>(null) }
    var costError by remember { mutableStateOf<String?>(null) }

    // null = warning dialog hidden
    var mileageWarning by rememberSaveable { mutableStateOf<Int?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(recordId) {
        if (recordId != 0L && !loaded) {
            val record = viewModel.getRecord(recordId)
            if (record != null) {
                vehicleId = record.vehicleId
                name = record.name
                description = record.description
                date = record.date
                mileage = record.mileage.toString()
                cost = decimalToText(record.cost)
                category = record.category
                notes = record.notes
            }
            loaded = true
        }
    }

    // new record starts with the current mileage
    LaunchedEffect(activeVehicle) {
        val vehicle = activeVehicle
        if (recordId == 0L && vehicle != null && vehicleId == 0L) {
            vehicleId = vehicle.id
            if (mileage.isBlank()) mileage = vehicle.currentMileage.toString()
        }
    }

    fun buildRecord() = ServiceRecordEntity(
        id = recordId,
        vehicleId = vehicleId,
        name = name.trim(),
        description = description.trim(),
        date = date,
        mileage = mileage.trim().toInt(),
        cost = parseDecimal(cost) ?: 0.0,
        category = category,
        notes = notes.trim()
    )

    fun save() {
        nameError = validateRequired(name)
        dateError = validateNotFutureDate(date)
        mileageError = validateMileage(mileage)
        costError = validateNonNegativeNumber(cost)

        val errors = listOf(nameError, dateError, mileageError, costError)
        if (errors.any { it != null }) return
        if (vehicleId == 0L) {
            viewModel.showError("Najpierw dodaj pojazd w garażu.")
            return
        }

        // check the mileage before saving
        val record = buildRecord()
        scope.launch {
            val previous = viewModel.previousMileage(record)
            if (isMileageLower(record.mileage, previous)) {
                mileageWarning = previous
            } else {
                viewModel.save(record, onSaved = onBack)
            }
        }
    }

    FormScaffold(
        title = if (recordId == 0L) "Nowy wpis serwisowy" else "Edycja wpisu",
        onBack = onBack,
        onSave = { save() }
    ) {
        AppTextField(name, { name = it }, "Nazwa usługi *", error = nameError)
        DropdownField("Kategoria", serviceCategories, category, { category = it })
        DateField("Data", date, { date = it })
        FieldError(dateError)
        AppTextField(
            mileage, { mileage = it }, "Przebieg (km) *",
            error = mileageError, keyboardType = KeyboardType.Number
        )
        AppTextField(
            cost, { cost = it }, "Koszt (zł) *",
            error = costError, keyboardType = KeyboardType.Decimal
        )
        AppTextField(description, { description = it }, "Opis", singleLine = false)
        AppTextField(notes, { notes = it }, "Dodatkowe notatki", singleLine = false)
    }

    val previousMileage = mileageWarning
    if (previousMileage != null) {
        MileageWarningDialog(
            newMileage = mileage.trim().toInt(),
            previousMileage = previousMileage,
            onConfirm = {
                mileageWarning = null
                viewModel.save(buildRecord(), onSaved = onBack)
            },
            onDismiss = { mileageWarning = null }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}
