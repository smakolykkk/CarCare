package com.example.carcare.presentation.reminders

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.DateField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.FormScaffold
import com.example.carcare.utils.reminderSuggestions
import com.example.carcare.utils.today
import com.example.carcare.utils.validateOptionalMileage
import com.example.carcare.utils.validateRequired

@Composable
fun ReminderFormScreen(
    reminderId: Long,
    onBack: () -> Unit,
    viewModel: RemindersViewModel = viewModel()
) {
    val activeVehicle by viewModel.activeVehicle.collectAsState()

    var vehicleId by rememberSaveable { mutableStateOf(0L) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dueDate by rememberSaveable { mutableStateOf(today() + 30) }
    var mileageThreshold by rememberSaveable { mutableStateOf("") }
    var isCompleted by rememberSaveable { mutableStateOf(false) }
    var loaded by rememberSaveable { mutableStateOf(false) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var mileageError by remember { mutableStateOf<String?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(reminderId) {
        if (reminderId != 0L && !loaded) {
            val reminder = viewModel.getReminder(reminderId)
            if (reminder != null) {
                vehicleId = reminder.vehicleId
                title = reminder.title
                description = reminder.description
                dueDate = reminder.dueDate
                mileageThreshold = reminder.mileageThreshold?.toString() ?: ""
                isCompleted = reminder.isCompleted
            }
            loaded = true
        }
    }

    LaunchedEffect(activeVehicle) {
        val vehicle = activeVehicle
        if (reminderId == 0L && vehicle != null && vehicleId == 0L) {
            vehicleId = vehicle.id
        }
    }

    fun save() {
        titleError = validateRequired(title)
        mileageError = validateOptionalMileage(mileageThreshold)

        if (titleError != null || mileageError != null) return
        if (vehicleId == 0L) {
            viewModel.showError("Najpierw dodaj pojazd w garażu.")
            return
        }

        val reminder = ReminderEntity(
            id = reminderId,
            vehicleId = vehicleId,
            title = title.trim(),
            description = description.trim(),
            dueDate = dueDate,
            mileageThreshold = mileageThreshold.trim().toIntOrNull(),
            isCompleted = isCompleted
        )
        viewModel.save(reminder, onSaved = onBack)
    }

    FormScaffold(
        title = if (reminderId == 0L) "Nowe przypomnienie" else "Edycja przypomnienia",
        onBack = onBack,
        onSave = { save() }
    ) {
        // quick titles
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            reminderSuggestions.forEach { suggestion ->
                AssistChip(onClick = { title = suggestion }, label = { Text(suggestion) })
            }
        }

        AppTextField(title, { title = it }, "Tytuł *", error = titleError)
        AppTextField(description, { description = it }, "Opis", singleLine = false)
        DateField("Termin", dueDate, { dueDate = it })
        AppTextField(
            mileageThreshold, { mileageThreshold = it }, "Przebieg graniczny (km, opcjonalnie)",
            error = mileageError, keyboardType = KeyboardType.Number
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}
