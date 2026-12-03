package com.example.carcare.presentation.reminders

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.entity.ReminderEntity
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.ConfirmDeleteDialog
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.EmptyState
import com.example.carcare.presentation.components.NoVehicleState
import com.example.carcare.utils.formatDate
import com.example.carcare.utils.formatMileage
import com.example.carcare.utils.hasNotificationPermission
import com.example.carcare.utils.reminderStatusText
import com.example.carcare.utils.today

@Composable
fun RemindersScreen(
    onOpenGarage: () -> Unit,
    onOpenForm: (Long) -> Unit,
    viewModel: RemindersViewModel = viewModel()
) {
    val vehicle by viewModel.activeVehicle.collectAsState()
    val reminders by viewModel.reminders.collectAsState()
    // item to delete (null = no dialog)
    var reminderIdToDelete by rememberSaveable { mutableStateOf<Long?>(null) }
    val errorMessage by viewModel.errorMessage.collectAsState()

    // Android 13+ needs notification permission
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(Unit) {
        if (!hasNotificationPermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = "Przypomnienia") },
        floatingActionButton = {
            if (vehicle != null) {
                FloatingActionButton(onClick = { onOpenForm(0L) }) {
                    Icon(Icons.Outlined.Add, contentDescription = "Dodaj przypomnienie")
                }
            }
        }
    ) { padding ->
        if (vehicle == null) {
            NoVehicleState(onOpenGarage = onOpenGarage, modifier = Modifier.padding(padding))
        } else if (reminders.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.Notifications,
                title = "Brak przypomnień",
                message = "Dodaj przypomnienie o przeglądzie, ubezpieczeniu lub wymianie oleju.",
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
                items(reminders, key = { it.id }) { reminder ->
                    ReminderItem(
                        reminder = reminder,
                        onClick = { onOpenForm(reminder.id) },
                        onCheckedChange = { viewModel.setCompleted(reminder, it) },
                        onDelete = { reminderIdToDelete = reminder.id }
                    )
                }
            }
        }
    }

    val toDelete = reminders.find { it.id == reminderIdToDelete }
    if (toDelete != null) {
        ConfirmDeleteDialog(
            message = "Usunąć przypomnienie „${toDelete.title}”?",
            onConfirm = {
                viewModel.delete(toDelete)
                reminderIdToDelete = null
            },
            onDismiss = { reminderIdToDelete = null }
        )
    }

    ErrorDialog(errorMessage, onDismiss = { viewModel.clearError() })
}

@Composable
private fun ReminderItem(
    reminder: ReminderEntity,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    val isOverdue = !reminder.isCompleted && reminder.dueDate < today()
    val statusColor = when {
        reminder.isCompleted -> MaterialTheme.colorScheme.secondary
        isOverdue -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    AppCard(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = reminder.isCompleted, onCheckedChange = onCheckedChange)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 4.dp)
            ) {
                Text(text = reminder.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "Termin: ${formatDate(reminder.dueDate)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val threshold = reminder.mileageThreshold
                if (threshold != null) {
                    Text(
                        text = "Przy przebiegu: ${formatMileage(threshold)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (reminder.description.isNotBlank()) {
                    Text(text = reminder.description, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = reminderStatusText(reminder),
                    style = MaterialTheme.typography.labelLarge,
                    color = statusColor
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = "Usuń")
            }
        }
    }
}
