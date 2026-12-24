package com.yugbelani.medtrack.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

/**
 * Small local-first JSON store for the personal V1.
 * Writes go to a temporary file and are renamed into place to reduce partial-write risk.
 */
class JsonMedicationStore(context: Context) {
    private val directory = File(context.filesDir, "medtrack").apply { mkdirs() }
    private val medicationsFile = File(directory, "medications.json")
    private val historyFile = File(directory, "dose-history.json")

    @Synchronized
    fun getMedications(): List<Medication> {
        val array = readArray(medicationsFile)
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(
                    Medication(
                        id = item.optString("id"),
                        name = item.optString("name"),
                        dosage = item.optString("dosage"),
                        times = item.optJSONArray("times").toStringList(),
                        instructions = item.optString("instructions"),
                        active = item.optBoolean("active", true)
                    )
                )
            }
        }
    }

    @Synchronized
    fun saveMedication(medication: Medication) {
        val all = getMedications().filterNot { it.id == medication.id } + medication
        val array = JSONArray()
        all.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("dosage", item.dosage)
                    .put("times", JSONArray(item.times))
                    .put("instructions", item.instructions)
                    .put("active", item.active)
            )
        }
        writeAtomically(medicationsFile, array)
    }

    @Synchronized
    fun deleteMedication(id: String) {
        val array = JSONArray()
        getMedications().filterNot { it.id == id }.forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("name", item.name)
                    .put("dosage", item.dosage)
                    .put("times", JSONArray(item.times))
                    .put("instructions", item.instructions)
                    .put("active", item.active)
            )
        }
        writeAtomically(medicationsFile, array)
    }

    @Synchronized
    fun getHistory(): List<DoseRecord> {
        val array = readArray(historyFile)
        return buildList {
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                add(
                    DoseRecord(
                        id = item.optString("id"),
                        medicationId = item.optString("medicationId"),
                        medicationName = item.optString("medicationName"),
                        scheduledTime = item.optString("scheduledTime"),
                        status = item.optString("status"),
                        recordedAt = item.optLong("recordedAt")
                    )
                )
            }
        }.sortedByDescending { it.recordedAt }
    }

    @Synchronized
    fun recordDose(record: DoseRecord) {
        val all = getHistory()
        val array = JSONArray()
        (all + record).forEach { item ->
            array.put(
                JSONObject()
                    .put("id", item.id)
                    .put("medicationId", item.medicationId)
                    .put("medicationName", item.medicationName)
                    .put("scheduledTime", item.scheduledTime)
                    .put("status", item.status)
                    .put("recordedAt", item.recordedAt)
            )
        }
        writeAtomically(historyFile, array)
    }

    private fun readArray(file: File): JSONArray {
        if (!file.exists()) return JSONArray()
        return runCatching { JSONArray(file.readText()) }.getOrElse { JSONArray() }
    }

    private fun writeAtomically(destination: File, data: JSONArray) {
        val temporary = File(directory, "${destination.name}.tmp")
        temporary.writeText(data.toString(2))
        if (destination.exists() && !destination.delete()) {
            throw IllegalStateException("Could not replace ${destination.name}")
        }
        if (!temporary.renameTo(destination)) {
            temporary.copyTo(destination, overwrite = true)
            temporary.delete()
        }
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (index in 0 until length()) {
                val value = optString(index).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }

    companion object {
        fun newId(): String = UUID.randomUUID().toString()
    }
}
