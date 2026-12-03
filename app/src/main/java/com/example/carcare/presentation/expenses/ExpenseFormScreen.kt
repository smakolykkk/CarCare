package com.example.carcare.presentation.expenses

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.presentation.components.AppTextField
import com.example.carcare.presentation.components.DateField
import com.example.carcare.presentation.components.DropdownField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.FieldError
import com.example.carcare.presentation.components.FormScaffold
import com.example.carcare.utils.decimalToText
import com.example.carcare.utils.expenseCategories
import com.example.carcare.utils.parseDecimal
import com.example.carcare.utils.today
import com.example.carcare.utils.validateNotFutureDate
import com.example.carcare.utils.validatePositiveNumber
import com.example.carcare.utils.validateRequired

@Composable
fun ExpenseFormScreen(
    expenseId: Long,
    onBack: () -> Unit,
    viewModel: ExpensesViewModel = viewModel()
) {
    val activeVehicle by viewModel.activeVehicle.collectAsState()

    var vehicleId by rememberSaveable { mutableStateOf(0L) }
    var title by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var amount by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("Ubezpieczenie") }
    var notes by rememberSaveable { mutableStateOf("") }
    var loaded by rememberSaveable { mutableStateOf(false) }

    var titleError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    LaunchedEffect(expenseId) {
        if (expenseId != 0L && !loaded) {
            val expense = viewModel.getExpense(expenseId)
            if (expense != null) {
                vehicleId = expense.vehicleId
                title = expense.title
                date = expense.date
                amount = decimalToText(expense.amount)
                category = expense.category
                notes = expense.notes
            }
            loaded = true
        }
    }

    LaunchedEffect(activeVehicle) {
        val vehicle = activeVehicle
        if (expenseId == 0L && vehicle != null && vehicleId == 0L) {
            vehicleId = vehicle.id
        }
    }

    fun save() {
        titleError = validateRequired(title)
        dateError = validateNotFutureDate(date)
        amountError = validatePositiveNumber(amount)

        val errors = listOf(titleError, dateError, amountError)
        if (errors.any { it != null }) return
        if (vehicleId == 0L) {
            viewModel.showError("Najpierw dodaj pojazd w garażu.")
            return
        }

        val expense = ExpenseEntity(
            id = expenseId,
            vehicleId = vehicleId,
            title = title.trim(),
            date = date,
            amount = parseDecimal(amount) ?: 0.0,
            category = category,
            notes = notes.trim()
        )
        viewModel.save(expense, onSaved = onBack)
    }

    FormScaffold(
        title = if (expenseId == 0L) "Nowy wydatek" else "Edycja wydatku",
        onBack = onBack,
        onSave = { save() }
    ) {
        AppTextField(title, { title = it }, "Nazwa wydatku *", error = titleError)
        DropdownField("Kategoria", expenseCategories, category, { category = it })
        DateField("Data", date, { date = it })
        FieldError(dateError)
        AppTextField(
            amount, { amount = it }, "Kwota (zł) *",
            error = amountError, keyboardType = KeyboardType.Decimal
        )
        AppTextField(notes, { notes = it }, "Notatki", singleLine = false)
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}
