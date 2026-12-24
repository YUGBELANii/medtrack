package com.yugbelani.medtrack.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.yugbelani.medtrack.reminders.ReminderScheduler

data class MedicationUiState(
    val medications: List<Medication> = emptyList(),
    val history: List<DoseRecord> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

class MedicationViewModel(application: Application) : AndroidViewModel(application) {
    private val store = JsonMedicationStore(application)
    private val _state = MutableStateFlow(MedicationUiState())
    val state: StateFlow<MedicationUiState> = _state.asStateFlow()

    init { refresh() }

    fun refresh() {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    store.getMedications() to store.getHistory()
                }
            }.onSuccess { (medications, history) ->
                _state.value = MedicationUiState(medications, history, isLoading = false)
            }.onFailure { error ->
                _state.value = _state.value.copy(isLoading = false, error = error.message ?: "Could not load local data")
            }
        }
    }

    fun saveMedication(name: String, dosage: String, timesText: String, instructions: String) {
        val cleanName = name.trim()
        val cleanDosage = dosage.trim()
        val times = timesText.split(",", "\n").map { it.trim() }.filter { it.matches(Regex("^([01]?[0-9]|2[0-3]):[0-5][0-9]$")) }.distinct()
        if (cleanName.isEmpty() || cleanDosage.isEmpty() || times.isEmpty()) {
            _state.value = _state.value.copy(error = "Enter a medicine name, dosage instructions and at least one valid time (HH:MM).")
            return
        }
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    val medication = Medication(JsonMedicationStore.newId(), cleanName, cleanDosage, times, instructions.trim())
                    store.saveMedication(medication)
                    ReminderScheduler.scheduleMedication(getApplication(), medication)
                    store.getMedications() to store.getHistory()
                }
            }.onSuccess { (medications, history) ->
                _state.value = MedicationUiState(medications, history, isLoading = false)
            }.onFailure { _state.value = _state.value.copy(error = it.message ?: "Could not save medicine") }
        }
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    store.getMedications().firstOrNull { it.id == id }?.let { ReminderScheduler.cancelMedication(getApplication(), it) }
                    store.deleteMedication(id)
                    store.getMedications() to store.getHistory()
                }
            }.onSuccess { (medications, history) ->
                _state.value = MedicationUiState(medications, history, isLoading = false)
            }.onFailure { _state.value = _state.value.copy(error = it.message ?: "Could not delete medicine") }
        }
    }

    fun recordDose(medication: Medication, status: String, scheduledTime: String) {
        viewModelScope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    store.recordDose(
                        DoseRecord(
                            id = JsonMedicationStore.newId(),
                            medicationId = medication.id,
                            medicationName = medication.name,
                            scheduledTime = scheduledTime,
                            status = status,
                            recordedAt = System.currentTimeMillis()
                        )
                    )
                    store.getMedications() to store.getHistory()
                }
            }.onSuccess { (medications, history) ->
                _state.value = MedicationUiState(medications, history, isLoading = false)
            }.onFailure { _state.value = _state.value.copy(error = it.message ?: "Could not record dose") }
        }
    }

    fun clearError() { _state.value = _state.value.copy(error = null) }
}
