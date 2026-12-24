package com.yugbelani.medtrack.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.app.AlarmManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yugbelani.medtrack.data.Medication
import com.yugbelani.medtrack.data.MedicationViewModel
import java.text.DateFormat
import java.util.Date

private data class Destination(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

private val destinations = listOf(
    Destination("Today", Icons.Default.Home),
    Destination("Medicines", Icons.Default.Medication),
    Destination("History", Icons.Default.CalendarMonth),
    Destination("Settings", Icons.Default.Settings)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedTrackApp() {
    var selectedDestination by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    val model: MedicationViewModel = viewModel()
    val state by model.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("MedTrack", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Your treatment, organized", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            )
        },
        floatingActionButton = {
            if (selectedDestination == 0 || selectedDestination == 1) {
                FloatingActionButton(onClick = { showAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add medicine")
                }
            }
        },
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(
                        selected = selectedDestination == index,
                        onClick = { selectedDestination = index },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding)) {
            state.error?.let { message ->
                Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
                    Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(message, modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                        TextButton(onClick = model::clearError) { Text("Dismiss") }
                    }
                }
            }
            when (selectedDestination) {
                0 -> TodayScreen(state.medications, model, Modifier.weight(1f))
                1 -> MedicinesScreen(state.medications, model, Modifier.weight(1f))
                2 -> HistoryScreen(state.history.map { it }, Modifier.weight(1f))
                else -> SettingsScreen(Modifier.weight(1f))
            }
        }
    }

    if (showAddDialog) {
        AddMedicationDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, dosage, times, instructions ->
                model.saveMedication(name, dosage, times, instructions)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun TodayScreen(
    medications: List<Medication>,
    model: MedicationViewModel,
    modifier: Modifier = Modifier
) {
    val active = medications.filter { it.active }
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(Modifier.height(8.dp))
            Text("Today's overview", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Your medication plan, in one place.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Text("Active medicines", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(active.size.toString(), style = MaterialTheme.typography.headlineLarge)
                    Text("Medicines saved on this device", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item { Text("Your medicines", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        if (active.isEmpty()) {
            item { EmptyCard("No medicines added yet", "Tap + to enter the medicines and schedule prescribed by your hematologist.") }
        } else {
            items(active, key = { it.id }) { medication ->
                MedicationCard(medication, onTaken = { model.recordDose(medication, "TAKEN", it) }, onSkipped = { model.recordDose(medication, "SKIPPED", it) }, onDelete = { model.deleteMedication(medication.id) })
            }
        }
        item {
            Text(
                "MedTrack records the instructions you enter. It does not prescribe medicines or recommend dose changes.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MedicinesScreen(medications: List<Medication>, model: MedicationViewModel, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Medicines", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item { Text("Saved locally on this phone. No account or internet connection required.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        if (medications.isEmpty()) {
            item { EmptyCard("Your medicine list is empty", "Use the + button to add your prescribed medicines.") }
        } else {
            items(medications, key = { it.id }) { medicine ->
                MedicationCard(medicine, onTaken = { model.recordDose(medicine, "TAKEN", it) }, onSkipped = { model.recordDose(medicine, "SKIPPED", it) }, onDelete = { model.deleteMedication(medicine.id) })
            }
        }
    }
}

@Composable
private fun MedicationCard(
    medication: Medication,
    onTaken: (String) -> Unit,
    onSkipped: (String) -> Unit,
    onDelete: () -> Unit
) {
    var selectedTime by remember(medication.id) { mutableStateOf(medication.times.firstOrNull().orEmpty()) }
    var confirmDelete by remember { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text(medication.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(medication.dosage, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, contentDescription = "Delete medicine") }
            }
            Text("Scheduled: ${medication.times.joinToString(" · ")}", style = MaterialTheme.typography.bodyMedium)
            if (medication.instructions.isNotBlank()) Text(medication.instructions, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Record a dose", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                medication.times.forEach { time ->
                    if (selectedTime == time) Button(onClick = { selectedTime = time }) { Text(time) }
                    else OutlinedButton(onClick = { selectedTime = time }) { Text(time) }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (selectedTime.isNotBlank()) onTaken(selectedTime) }, enabled = selectedTime.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Taken") }
                OutlinedButton(onClick = { if (selectedTime.isNotBlank()) onSkipped(selectedTime) }, enabled = selectedTime.isNotBlank(), modifier = Modifier.weight(1f)) { Text("Skipped") }
            }
        }
    }
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete ${medication.name}?") },
            text = { Text("This removes the medicine from your active list. Existing dose history is retained.") },
            confirmButton = { TextButton(onClick = { onDelete(); confirmDelete = false }) { Text("Delete") } },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AddMedicationDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var times by remember { mutableStateOf("") }
    var instructions by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add medicine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Medicine name") }, singleLine = true)
                OutlinedTextField(dosage, { dosage = it }, label = { Text("Dosage instructions") }, singleLine = true, placeholder = { Text("As prescribed") })
                OutlinedTextField(times, { times = it }, label = { Text("Times (24-hour format)") }, placeholder = { Text("08:00, 20:00") }, supportingText = { Text("Separate multiple times with commas. Example: 08:00, 20:00") })
                OutlinedTextField(instructions, { instructions = it }, label = { Text("Additional instructions (optional)") })
            }
        },
        confirmButton = { Button(onClick = { onSave(name, dosage, times, instructions) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun HistoryScreen(history: List<com.yugbelani.medtrack.data.DoseRecord>, modifier: Modifier = Modifier) {
    LazyColumn(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Dose history", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        if (history.isEmpty()) {
            item { EmptyCard("No dose records yet", "When you mark a dose as taken or skipped, it will appear here.") }
        } else {
            items(history, key = { it.id }) { record ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text(record.medicationName, fontWeight = FontWeight.SemiBold)
                        Text("${record.status} · Scheduled ${record.scheduledTime}")
                        Text(DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(record.recordedAt)), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as AlarmManager
    val exactAlarmAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Reminder reliability", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(if (exactAlarmAllowed) "Exact alarms: allowed" else "Exact alarms: not allowed",
                    color = if (exactAlarmAllowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold)
                Text("Allow exact alarms so Android can deliver medicine reminders close to the times you set. If unavailable, the app uses a less precise fallback.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmAllowed) {
                    Button(onClick = {
                        context.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                            data = Uri.parse("package:${'

@Composable
private fun EmptyCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
}{context.packageName}")
                        })
                    }) { Text("Allow exact alarms") }
                }
                OutlinedButton(onClick = {
                    context.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    })
                }) { Text("Notification settings") }
            }
        }
        Text("Your data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Stored on this phone", fontWeight = FontWeight.SemiBold)
                Text("Medicine names, schedules and dose history stay in MedTrack's private app storage. No account or cloud sync is used.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("Important: Android battery controls and manufacturer-specific background restrictions can still delay reminders. Keep MedTrack notifications enabled. MedTrack is a reminder and tracking aid, not a substitute for medical advice.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun EmptyCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable
private fun SettingsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val alarmManager = context.getSystemService(android.content.Context.ALARM_SERVICE) as AlarmManager
    val exactAlarmAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()

    Column(modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Reminder reliability", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    if (exactAlarmAllowed) "Exact alarms: allowed" else "Exact alarms: not allowed",
                    color = if (exactAlarmAllowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "Allow exact alarms so Android can deliver medicine reminders close to the times you set. If unavailable, the app uses a less precise fallback.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !exactAlarmAllowed) {
                    Button(onClick = {
                        val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
                        intent.data = Uri.parse("package:" + context.packageName)
                        context.startActivity(intent)
                    }) {
                        Text("Allow exact alarms")
                    }
                }
                OutlinedButton(onClick = {
                    val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    context.startActivity(intent)
                }) {
                    Text("Notification settings")
                }
            }
        }

        Text("Your data", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Stored on this phone", fontWeight = FontWeight.SemiBold)
                Text(
                    "Medicine names, schedules and dose history stay in MedTrack's private app storage. No account or cloud sync is used.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(
            "Important: Android battery controls and manufacturer-specific background restrictions can still delay reminders. Keep MedTrack notifications enabled. MedTrack is a reminder and tracking aid, not a substitute for medical advice.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EmptyCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
