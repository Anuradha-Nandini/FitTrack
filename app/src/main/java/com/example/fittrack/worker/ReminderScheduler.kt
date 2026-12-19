package com.example.fittrack.worker

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val WORK_WORKOUT = "fittrack_daily_workout_reminder"
    private const val WORK_MEAL = "fittrack_daily_meal_reminder"

    fun scheduleWorkoutReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_WORKOUT)
            return
        }
        scheduleDaily(wm, WORK_WORKOUT, ReminderWorker.TYPE_WORKOUT, hour, minute)
    }

    fun scheduleMealReminder(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val wm = WorkManager.getInstance(context)
        if (!enabled) {
            wm.cancelUniqueWork(WORK_MEAL)
            return
        }
        scheduleDaily(wm, WORK_MEAL, ReminderWorker.TYPE_MEAL, hour, minute)
    }

    private fun scheduleDaily(
        wm: WorkManager,
        uniqueName: String,
        type: String,
        hour: Int,
        minute: Int
    ) {
        val now = LocalDateTime.now()
        var target = now.withHour(hour.coerceIn(0, 23)).withMinute(minute.coerceIn(0, 59)).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1L)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setInputData(workDataOf(ReminderWorker.KEY_TYPE to type))
            .build()

        wm.enqueueUniquePeriodicWork(
            uniqueName,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
