package com.example.carcare.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.carcare.data.settings.THEME_DARK
import com.example.carcare.data.settings.THEME_LIGHT
import com.example.carcare.data.settings.THEME_SYSTEM
import com.example.carcare.presentation.components.AppCard
import com.example.carcare.presentation.components.AppTopBar
import com.example.carcare.presentation.components.ErrorDialog
import com.example.carcare.presentation.components.SectionTitle

// saved value -> label on the screen
private val themeOptions = listOf(
    THEME_SYSTEM to "Jak w telefonie",
    THEME_LIGHT to "Jasny",
    THEME_DARK to "Ciemny"
)

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel()
) {
    val theme by viewModel.theme.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()
    val appLockEnabled by viewModel.appLockEnabled.collectAsState()
    val demoDataLoaded by viewModel.demoDataLoaded.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    SettingsContent(
        theme = theme,
        notificationsEnabled = notificationsEnabled,
        appLockEnabled = appLockEnabled,
        canUseAppLock = viewModel.canUseAppLock,
        demoDataLoaded = demoDataLoaded,
        onBack = onBack,
        onThemeChange = { viewModel.setTheme(it) },
        onNotificationsChange = { viewModel.setNotificationsEnabled(it) },
        onAppLockChange = { viewModel.setAppLockEnabled(it) },
        onLoadDemoData = { viewModel.loadDemoData() }
    )

    ErrorDialog(message = errorMessage, onDismiss = { viewModel.clearError() })
}

// separate function without the ViewModel, so it can be tested
@Composable
fun SettingsContent(
    theme: String,
    notificationsEnabled: Boolean,
    appLockEnabled: Boolean,
    canUseAppLock: Boolean,
    demoDataLoaded: Boolean,
    onBack: () -> Unit,
    onThemeChange: (String) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onAppLockChange: (Boolean) -> Unit,
    onLoadDemoData: () -> Unit
) {
    // ask first because it deletes the current data
    var showDemoDialog by rememberSaveable { mutableStateOf(false) }


    Scaffold(topBar = { AppTopBar(title = "Ustawienia", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .wrapContentWidth()
                .widthIn(max = 600.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SectionTitle("Wygląd")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                themeOptions.forEach { (value, label) ->
                    // whole row is clickable
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = theme == value,
                                onClick = { onThemeChange(value) },
                                role = Role.RadioButton
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = theme == value, onClick = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }

            SectionTitle("Powiadomienia")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                SwitchRow(
                    title = "Przypomnienia o terminach",
                    description = "Raz dziennie sprawdza przeglądy, ubezpieczenia i inne terminy.",
                    checked = notificationsEnabled,
                    enabled = true,
                    onCheckedChange = onNotificationsChange
                )
            }

            SectionTitle("Bezpieczeństwo")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                SwitchRow(
                    title = "Blokada aplikacji",
                    description = if (canUseAppLock) {
                        "Przy uruchomieniu aplikacja poprosi o odcisk palca albo blokadę ekranu telefonu."
                    } else {
                        "Najpierw ustaw blokadę ekranu w ustawieniach telefonu."
                    },
                    checked = appLockEnabled,
                    enabled = canUseAppLock,
                    onCheckedChange = onAppLockChange
                )
            }

            SectionTitle("Prezentacja")
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Text("Przykładowe dane", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Wstawia przykładowe pojazdy, tankowania, serwisy, wydatki i przypomnienia. " +
                        "Obecne dane zostaną usunięte.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedButton(onClick = { showDemoDialog = true }) {
                    Text("Wczytaj przykładowe dane")
                }
                if (demoDataLoaded) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Przykładowe dane zostały wczytane.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }

    if (showDemoDialog) {
        AlertDialog(
            onDismissRequest = { showDemoDialog = false },
            title = { Text("Wczytać przykładowe dane?") },
            text = { Text("Wszystkie obecne pojazdy i wpisy zostaną usunięte i zastąpione przykładowymi danymi.") },
            confirmButton = {
                TextButton(onClick = {
                    showDemoDialog = false
                    onLoadDemoData()
                }) { Text("Wczytaj") }
            },
            dismissButton = {
                TextButton(onClick = { showDemoDialog = false }) { Text("Anuluj") }
            }
        )
    }
}

@Composable
private fun SwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Switch,
                onValueChange = onCheckedChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}
