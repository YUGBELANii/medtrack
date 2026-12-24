package com.yugbelani.medtrack.data

data class Medication(
    val id: String,
    val name: String,
    val dosage: String,
    val times: List<String>,
    val instructions: String = "",
    val active: Boolean = true
)

data class DoseRecord(
    val id: String,
    val medicationId: String,
    val medicationName: String,
    val scheduledTime: String,
    val status: String,
    val recordedAt: Long
)
