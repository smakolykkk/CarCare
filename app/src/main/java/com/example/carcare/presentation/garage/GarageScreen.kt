package com.example.carcare.presentation.garage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.VehicleEntity
import com.example.carcare.data.entity.displayName
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.ConfirmDeleteDialog
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.EmptyState
import com.example.carcare.presentation.components.VehiclePhoto
import com.example.carcare.utils.formatMileage

@Composable
fun GarageScreen(
    onBack: () -> Unit,
    onOpenForm: (Long) -> Unit,
    viewModel: GarageViewModel = viewModel()
) {
    val vehicles by viewModel.vehicles.collectAsState()
    // item to delete (null = no dialog)
    var vehicleIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = { AppTopBar(title = "Garaż", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onOpenForm(0L) }) {
                Icon(Icons.Outlined.Add, contentDescription = "Dodaj pojazd")
            }
        }
    ) { padding ->
        if (vehicles.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.DirectionsCar,
                title = "Garaż jest pusty",
                message = "Dodaj pojazd przyciskiem w prawym dolnym rogu.",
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
                items(vehicles, key = { it.id }) { vehicle ->
                    VehicleItem(
                        vehicle = vehicle,
                        onSelect = { viewModel.setActive(vehicle) },
                        onEdit = { onOpenForm(vehicle.id) },
                        onDelete = { vehicleIdToDelete = vehicle.id }
                    )
                }
            }
        }
    }

    val toDelete = vehicles.find { it.id == vehicleIdToDelete }
    if (toDelete != null) {
        ConfirmDeleteDialog(
            message = "Usunąć pojazd ${toDelete.displayName()}? " +
                "Zostaną usunięte także jego tankowania, serwisy, wydatki i przypomnienia.",
            onConfirm = {
                viewModel.delete(toDelete)
                vehicleIdToDelete = null
            },
            onDismiss = { vehicleIdToDelete = null }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}

@Composable
private fun VehicleItem(
    vehicle: VehicleEntity,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val cardColor = if (vehicle.isActive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }

    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onSelect, containerColor = cardColor) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VehiclePhoto(photoPath = vehicle.photoPath, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = vehicle.displayName(), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${vehicle.year} • ${vehicle.fuelType}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (vehicle.registrationNumber.isNotBlank()) {
                    Text(
                        text = vehicle.registrationNumber,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatMileage(vehicle.currentMileage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = vehicle.isActive, onClick = onSelect)
            Text(
                text = if (vehicle.isActive) "Aktywny pojazd" else "Ustaw jako aktywny",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEdit) {
                Icon(Icons.Outlined.Edit, contentDescription = "Edytuj")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Usuń")
            }
        }
    }
}
