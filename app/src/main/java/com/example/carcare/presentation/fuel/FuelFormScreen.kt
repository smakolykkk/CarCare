package com.example.carcare.presentation.fuel

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.DateField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.FieldError
import com.example.carcare.presentation.components.FormScaffold
import com.example.carcare.presentation.components.LabeledValue
import com.example.carcare.presentation.components.MileageWarningDialog
import com.example.carcare.utils.decimalToText
import com.example.carcare.utils.formatMoney
import com.example.carcare.utils.isMileageLower
import com.example.carcare.utils.parseDecimal
import com.example.carcare.utils.refuelingCost
import com.example.carcare.utils.today
import com.example.carcare.utils.validateMileage
import com.example.carcare.utils.validateNotFutureDate
import com.example.carcare.utils.validatePositiveNumber
import kotlinx.coroutines.launch

@Composable
fun FuelFormScreen(
    recordId: Long,
    onBack: () -> Unit,
    viewModel: FuelViewModel = viewModel()
) {
    val activeVehicle by viewModel.activeVehicle.collectAsState()

    var vehicleId by rememberSaveable { mutableStateOf(0L) }
    var date by rememberSaveable { mutableStateOf(today()) }
    var mileage by rememberSaveable { mutableStateOf("") }
    var liters by rememberSaveable { mutableStateOf("") }
    var pricePerLiter by rememberSaveable { mutableStateOf("") }
    var fullTank by rememberSaveable { mutableStateOf(true) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    var dateError by remember { mutableStateOf<String?>(null) }
    var mileageError by remember { mutableStateOf<String?>(null) }
    var litersError by remember { mutableStateOf<String?>(null) }
    var priceError by remember { mutableStateOf<String?>(null) }

    // null = warning dialog hidden
    var mileageWarning by rememberSaveable { mutableStateOf<Int?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(recordId) {
        if (recordId != 0L && !loaded) {
            val record = viewModel.getRecord(recordId)
            if (record != null) {
                vehicleId = record.vehicleId
                date = record.date
                mileage = record.mileage.toString()
                liters = decimalToText(record.liters)
                pricePerLiter = decimalToText(record.pricePerLiter)
                fullTank = record.fullTank
            }
            loaded = true
        }
    }

    LaunchedEffect(activeVehicle) {
        val vehicle = activeVehicle
        if (recordId == 0L && vehicle != null && vehicleId == 0L) {
            vehicleId = vehicle.id
        }
    }

    // total = liters * price
    val totalCost = refuelingCost(parseDecimal(liters) ?: 0.0, parseDecimal(pricePerLiter) ?: 0.0)

    fun buildRecord() = FuelRecordEntity(
        id = recordId,
        vehicleId = vehicleId,
        date = date,
        mileage = mileage.trim().toInt(),
        liters = parseDecimal(liters) ?: 0.0,
        pricePerLiter = parseDecimal(pricePerLiter) ?: 0.0,
        totalCost = totalCost,
        fullTank = fullTank
    )

    // validate all fields first, the errors are shown under the fields
    fun save() {
        dateError = validateNotFutureDate(date)
        mileageError = validateMileage(mileage)
        litersError = validatePositiveNumber(liters)
        priceError = validatePositiveNumber(pricePerLiter)

        val errors = listOf(dateError, mileageError, litersError, priceError)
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
        title = if (recordId == 0L) "Nowe tankowanie" else "Edycja tankowania",
        onBack = onBack,
        onSave = { save() }
    ) {
        DateField("Data", date, { date = it })
        FieldError(dateError)
        AppTextField(
            mileage, { mileage = it }, "Przebieg przy tankowaniu (km) *",
            error = mileageError, keyboardType = KeyboardType.Number
        )
        AppTextField(
            liters, { liters = it }, "Ilość paliwa (l) *",
            error = litersError, keyboardType = KeyboardType.Decimal
        )
        AppTextField(
            pricePerLiter, { pricePerLiter = it }, "Cena za litr (zł) *",
            error = priceError, keyboardType = KeyboardType.Decimal
        )

        AppCard(modifier = Modifier.fillMaxWidth()) {
            LabeledValue("Koszt całkowity", formatMoney(totalCost))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tankowanie do pełna",
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Switch(checked = fullTank, onCheckedChange = { fullTank = it })
        }
        Text(
            text = "Spalanie jest liczone tylko między tankowaniami do pełna.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
