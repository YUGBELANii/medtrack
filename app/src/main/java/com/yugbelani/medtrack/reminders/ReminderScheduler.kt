package com.yugbelani.medtrack.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.yugbelani.medtrack.data.JsonMedicationStore
import com.yugbelani.medtrack.data.Medication
import java.util.Calendar

object ReminderScheduler {
    const val EXTRA_MEDICATION_ID = "medication_id"
    const val EXTRA_MEDICATION_NAME = "medication_name"
    const val EXTRA_DOSAGE = "dosage"
    const val EXTRA_TIME = "scheduled_time"
    const val ACTION_REMINDER = "com.yugbelani.medtrack.ACTION_MEDICATION_REMINDER"

    fun scheduleAll(context: Context) {
        JsonMedicationStore(context).getMedications().filter { it.active }.forEach { scheduleMedication(context, it) }
    }

    fun scheduleMedication(context: Context, medication: Medication) {
        medication.times.forEach { time ->
            val (hour, minute) = time.split(":").map { it.toInt() }
            val trigger = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
                set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }.timeInMillis
            val pending = pendingIntent(context, medication.id, medication.name, medication.dosage, time)
            setAlarm(context, trigger, pending)
        }
    }

    fun cancelMedication(context: Context, medication: Medication) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        medication.times.forEach { time ->
            val pending = pendingIntent(context, medication.id, medication.name, medication.dosage, time)
            alarm.cancel(pending); pending.cancel()
        }
    }

    fun scheduleNext(context: Context, intent: Intent) {
        val id = intent.getStringExtra(EXTRA_MEDICATION_ID) ?: return
        val name = intent.getStringExtra(EXTRA_MEDICATION_NAME) ?: return
        val dosage = intent.getStringExtra(EXTRA_DOSAGE) ?: return
        val time = intent.getStringExtra(EXTRA_TIME) ?: return
        val (hour, minute) = time.split(":").map { it.toInt() }
        val next = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, hour); set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        setAlarm(context, next, pendingIntent(context, id, name, dosage, time))
    }

    private fun setAlarm(context: Context, trigger: Long, pending: PendingIntent) {
        val alarm = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarm.canScheduleExactAlarms()) {
                alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
            } else {
                alarm.setExact(AlarmManager.RTC_WAKEUP, trigger, pending)
            }
        } catch (_: SecurityException) {
            alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, pending)
        }
    }

    private fun pendingIntent(context: Context, id: String, name: String, dosage: String, time: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_MEDICATION_ID, id); putExtra(EXTRA_MEDICATION_NAME, name)
            putExtra(EXTRA_DOSAGE, dosage); putExtra(EXTRA_TIME, time)
        }
        return PendingIntent.getBroadcast(context, 31 * id.hashCode() + time.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }
}
