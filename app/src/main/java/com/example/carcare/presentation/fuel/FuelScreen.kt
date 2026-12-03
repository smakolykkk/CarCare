package com.example.carcare.presentation.fuel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.FuelRecordEntity
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.BarChart
import com.example.carcare.presentation.components.ConfirmDeleteDialog
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.EmptyState
import com.example.carcare.presentation.components.LabeledValue
import com.example.carcare.presentation.components.NoVehicleState
import com.example.carcare.presentation.components.SectionTitle
import com.example.carcare.utils.formatConsumption
import com.example.carcare.utils.formatDate
import com.example.carcare.utils.formatDecimal
import com.example.carcare.utils.formatMileage
import com.example.carcare.utils.formatMoney

@Composable
fun FuelScreen(
    onOpenGarage: () -> Unit,
    onOpenForm: (Long) -> Unit,
    viewModel: FuelViewModel = viewModel()
) {
    val vehicle by viewModel.activeVehicle.collectAsState()
    val records by viewModel.records.collectAsState()
    val stats by viewModel.stats.collectAsState()
    // item to delete (null = no dialog)
    var recordIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Paliwo") },
        floatingActionButton = {
            if (vehicle != null) {
                FloatingActionButton(onClick = { onOpenForm(0L) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Dodaj tankowanie")
                }
            }
        }
    ) { padding ->
        if (vehicle == null) {
            NoVehicleState(onOpenGarage = onOpenGarage, modifier = Modifier.padding(padding))
        } else if (records.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.LocalGasStation,
                title = "Brak tankowań",
                message = "Dodaj pierwsze tankowanie, aby śledzić spalanie i koszty paliwa.",
                modifier = Modifier.padding(padding)
            )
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
                item { StatsCard(stats) }
                item { SectionTitle("Historia tankowań") }
                items(records, key = { it.id }) { record ->
                    FuelItem(
                        record = record,
                        onClick = { onOpenForm(record.id) },
                        onDelete = { recordIdToDelete = record.id }
                    )
                }
            }
        }
    }

    val toDelete = records.find { it.id == recordIdToDelete }
    if (toDelete != null) {
        ConfirmDeleteDialog(
            message = "Usunąć tankowanie z dnia ${formatDate(toDelete.date)}?",
            onConfirm = {
                viewModel.delete(toDelete)
                recordIdToDelete = null
            },
            onDismiss = { recordIdToDelete = null }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}

@Composable
private fun StatsCard(stats: FuelStats) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Row {
            LabeledValue("Średnie spalanie", formatConsumption(stats.average), Modifier.weight(1f))
            LabeledValue(
                label = "Koszt na 100 km",
                value = stats.costPer100Km?.let { formatMoney(it) } ?: "Brak danych",
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row {
            LabeledValue("Łączny koszt paliwa", formatMoney(stats.totalCost), Modifier.weight(1f))
            LabeledValue("Zatankowano", "${formatDecimal(stats.totalLiters)} l", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
        if (stats.segments.isEmpty()) {
            Text(
                text = "Spalanie zostanie obliczone po co najmniej dwóch tankowaniach do pełna.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            // last few consumption results
            val lastSegments = stats.segments.takeLast(8)
            Text(
                text = "Spalanie między tankowaniami do pełna (l/100 km)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            BarChart(
                values = lastSegments.map { it.consumption },
                labels = lastSegments.map { formatDecimal(it.consumption) },
                description = "Wykres spalania z ostatnich pomiarów: " +
                    lastSegments.joinToString { formatConsumption(it.consumption) }
            )
        }
    }
}

@Composable
private fun FuelItem(
    record: FuelRecordEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = formatDate(record.date), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = formatMileage(record.mileage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(text = formatMoney(record.totalCost), style = MaterialTheme.typography.titleMedium)
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Usuń")
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${formatDecimal(record.liters, 2)} l × ${formatMoney(record.pricePerLiter)}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (record.fullTank) "Do pełna" else "Częściowe",
                style = MaterialTheme.typography.labelLarge,
                color = if (record.fullTank) {
                    MaterialTheme.colorScheme.secondary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}
