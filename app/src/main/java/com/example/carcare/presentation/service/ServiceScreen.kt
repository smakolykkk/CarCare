package com.example.carcare.presentation.service

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.ConfirmDeleteDialog
import com.example.carcare.presentation.components.DropdownField
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.EmptyState
import com.example.carcare.presentation.components.NoVehicleState
import com.example.carcare.utils.formatDate
import com.example.carcare.utils.formatMileage
import com.example.carcare.utils.formatMoney
import com.example.carcare.utils.periodOptions
import com.example.carcare.utils.serviceCategories

@Composable
fun ServiceScreen(
    onOpenGarage: () -> Unit,
    onOpenForm: (Long) -> Unit,
    viewModel: ServiceViewModel = viewModel()
) {
    val vehicle by viewModel.activeVehicle.collectAsState()
    val records by viewModel.records.collectAsState()
    val category by viewModel.selectedCategory.collectAsState()
    val period by viewModel.selectedPeriod.collectAsState()
    // item to delete (null = no dialog)
    var recordIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Historia serwisowa") },
        floatingActionButton = {
            if (vehicle != null) {
                FloatingActionButton(onClick = { onOpenForm(0L) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Dodaj wpis")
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
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DropdownField(
                            label = "Kategoria",
                            options = listOf(ALL_CATEGORIES) + serviceCategories,
                            selected = category,
                            onSelected = { viewModel.selectedCategory.value = it },
                            modifier = Modifier.weight(1f)
                        )
                        DropdownField(
                            label = "Okres",
                            options = periodOptions,
                            selected = period,
                            onSelected = { viewModel.selectedPeriod.value = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (records.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Outlined.Build,
                            title = "Brak wpisów",
                            message = "Dodaj pierwszy wpis serwisowy lub zmień filtry."
                        )
                    }
                }

                items(records, key = { it.id }) { record ->
                    ServiceItem(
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
            message = "Usunąć wpis „${toDelete.name}”?",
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
private fun ServiceItem(
    record: ServiceRecordEntity,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = record.name, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${formatDate(record.date)} • ${formatMileage(record.mileage)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Usuń")
            }
        }
        if (record.description.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = record.description, style = MaterialTheme.typography.bodyMedium)
        }
        if (record.notes.isNotBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Notatki: ${record.notes}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = record.category,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f)
            )
            Text(text = formatMoney(record.cost), style = MaterialTheme.typography.titleMedium)
        }
    }
}
