package com.example.carcare.presentation.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.data.entity.ServiceRecordEntity
import com.example.carcare.data.entity.VehicleEntity
import com.example.carcare.data.entity.displayName
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.EmptyState
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.LabeledValue
import com.example.carcare.presentation.components.SectionTitle
import com.example.carcare.presentation.components.VehiclePhoto
import com.example.carcare.utils.formatConsumption
import com.example.carcare.utils.formatDate
import com.example.carcare.utils.formatMileage
import com.example.carcare.utils.formatMoney
import com.example.carcare.utils.reminderStatusText

@Composable
fun DashboardScreen(
    onOpenGarage: () -> Unit,
    onOpenSettings: () -> Unit,
    onAddVehicle: () -> Unit,
    onAddFuel: () -> Unit,
    onAddExpense: () -> Unit,
    onAddService: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenService: () -> Unit,
    viewModel: DashboardViewModel = viewModel()
) {
    val vehicle by viewModel.vehicle.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val monthExpenses by viewModel.monthExpenses.collectAsState()
    val fuelConsumption by viewModel.fuelConsumption.collectAsState()
    val reminders by viewModel.upcomingReminders.collectAsState()
    val services by viewModel.recentServices.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            AppTopBar(
                title = "CarCare",
                actions = {
                    IconButton(onClick = onOpenGarage) {
                        Icon(Icons.Outlined.DirectionsCar, contentDescription = "Garaż")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Ustawienia")
                    }
                }
            )
        }
    ) { padding ->
        val currentVehicle = vehicle

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize().padding(padding))
        } else if (currentVehicle == null) {
            EmptyState(
                icon = Icons.Outlined.DirectionsCar,
                title = "Witaj w CarCare",
                message = "Dodaj swój pierwszy pojazd, aby zacząć zapisywać tankowania, serwis i wydatki.",
                modifier = Modifier.padding(padding),
                actionLabel = "Dodaj pojazd",
                onAction = onAddVehicle
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .wrapContentWidth()
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VehicleCard(vehicle = currentVehicle, onClick = onOpenGarage)

                Row(
                    modifier = Modifier.height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AppCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        LabeledValue("Wydatki w tym miesiącu", formatMoney(monthExpenses))
                    }
                    AppCard(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        LabeledValue("Średnie spalanie", formatConsumption(fuelConsumption))
                    }
                }

                SectionTitle("Szybkie akcje")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickAction("Tankowanie", Icons.Outlined.LocalGasStation, onAddFuel, Modifier.weight(1f))
                    QuickAction("Wydatek", Icons.Outlined.AccountBalanceWallet, onAddExpense, Modifier.weight(1f))
                    QuickAction("Serwis", Icons.Outlined.Build, onAddService, Modifier.weight(1f))
                }

                SectionTitle("Nadchodzące przypomnienia")
                AppCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenReminders) {
                    if (reminders.isEmpty()) {
                        EmptyHint("Brak zaplanowanych przypomnień")
                    } else {
                        reminders.forEachIndexed { index, reminder ->
                            if (index > 0) ListDivider()
                            ReminderRow(reminder)
                        }
                    }
                }

                SectionTitle("Ostatnie wpisy serwisowe")
                AppCard(modifier = Modifier.fillMaxWidth(), onClick = onOpenService) {
                    if (services.isEmpty()) {
                        EmptyHint("Brak wpisów serwisowych")
                    } else {
                        services.forEachIndexed { index, record ->
                            if (index > 0) ListDivider()
                            ServiceRow(record)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}

@Composable
private fun VehicleCard(vehicle: VehicleEntity, onClick: () -> Unit) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primaryContainer
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            VehiclePhoto(photoPath = vehicle.photoPath, modifier = Modifier.size(72.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Wybrany pojazd",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = vehicle.displayName(),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Przebieg: ${formatMileage(vehicle.currentMileage)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = null)
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
        }
    }
}

@Composable
private fun ReminderRow(reminder: ReminderEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = reminder.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = formatDate(reminder.dueDate),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = reminderStatusText(reminder),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
private fun ServiceRow(record: ServiceRecordEntity) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = record.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "${formatDate(record.date)} • ${formatMileage(record.mileage)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(text = formatMoney(record.cost), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun EmptyHint(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun ListDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 10.dp),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}
