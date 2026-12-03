package com.example.carcare.presentation.expenses

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ExpenseEntity
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.BarChart
import com.example.carcare.presentation.components.ConfirmDeleteDialog
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.LabeledValue
import com.example.carcare.presentation.components.NoVehicleState
import com.example.carcare.presentation.components.SectionTitle
import com.example.carcare.presentation.components.ShareBar
import com.example.carcare.utils.formatDate
import com.example.carcare.utils.formatMoney
import com.example.carcare.utils.monthLabels

@Composable
fun ExpensesScreen(
    onOpenGarage: () -> Unit,
    onOpenForm: (Long) -> Unit,
    viewModel: ExpensesViewModel = viewModel()
) {
    val vehicle by viewModel.activeVehicle.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val summary by viewModel.summary.collectAsState()
    // item to delete (null = no dialog)
    var expenseIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Wydatki") },
        floatingActionButton = {
            if (vehicle != null) {
                FloatingActionButton(onClick = { onOpenForm(0L) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Dodaj wydatek")
                }
            }
        }
    ) { padding ->
        if (vehicle == null) {
            NoVehicleState(onOpenGarage = onOpenGarage, modifier = Modifier.padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .wrapContentWidth()
                    .widthIn(max = 600.dp),
                contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item { SummaryCard(summary) }
                item { MonthlyChartCard(summary) }
                if (summary.categoryTotals.isNotEmpty()) {
                    item { CategoryCard(summary) }
                }

                item { SectionTitle("Historia wydatków") }
                if (expenses.isEmpty()) {
                    item {
                        Text(
                            text = "Brak zapisanych wydatków. Dodaj pierwszy przyciskiem „+”.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                items(expenses, key = { it.id }) { expense ->
                    ExpenseCard(
                        expense = expense,
                        onClick = { onOpenForm(expense.id) },
                        onDelete = { expenseIdToDelete = expense.id }
                    )
                }
            }
        }
    }

    val toDelete = expenses.find { it.id == expenseIdToDelete }
    if (toDelete != null) {
        ConfirmDeleteDialog(
            message = "Usunąć wydatek „${toDelete.title}”?",
            onConfirm = {
                viewModel.delete(toDelete)
                expenseIdToDelete = null
            },
            onDismiss = { expenseIdToDelete = null }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}

@Composable
private fun SummaryCard(summary: ExpenseSummary) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row {
            LabeledValue("Ten miesiąc", formatMoney(summary.monthTotal), Modifier.weight(1f))
            LabeledValue("Rok ${summary.year}", formatMoney(summary.yearTotal), Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Podsumowania obejmują także tankowania i wpisy serwisowe.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun MonthlyChartCard(summary: ExpenseSummary) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Wydatki miesięczne w ${summary.year} r.",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(12.dp))
        BarChart(
            values = summary.monthlyTotals,
            labels = monthLabels,
            description = "Wykres wydatków od stycznia do grudnia: " +
                summary.monthlyTotals.joinToString { formatMoney(it) }
        )
    }
}

@Composable
private fun CategoryCard(summary: ExpenseSummary) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Kategorie w ${summary.year} r.",
            style = MaterialTheme.typography.titleMedium
        )
        summary.categoryTotals.forEach { (category, total) ->
            Spacer(modifier = Modifier.height(12.dp))
            ShareBar(
                label = category,
                valueText = formatMoney(total),
                fraction = if (summary.yearTotal > 0) (total / summary.yearTotal).toFloat() else 0f
            )
        }
    }
}

@Composable
private fun ExpenseCard(
    expense: ExpenseEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = expense.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${formatDate(expense.date)} • ${expense.category}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = formatMoney(expense.amount), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Usuń")
            }
        }
        if (expense.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = expense.notes,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
