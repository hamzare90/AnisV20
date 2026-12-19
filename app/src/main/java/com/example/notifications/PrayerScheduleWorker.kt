package com.example.notifications

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.AnisApplication
import com.example.data.model.UiState
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Refreshes actual dated prayer times. Never reuses today's times as tomorrow's schedule. */
class PrayerScheduleWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val app = applicationContext as AnisApplication
        val settings = app.preferencesRepo.settingsFlow.first()
        if (settings.enabledAdhanPrayers.isEmpty()) return Result.success()
        val sig = PrayerAlarmScheduler.scheduleSignature(settings)
        val clock = Calendar.getInstance()
        val date = SimpleDateFormat("dd-MM-yyyy", Locale.US)
        var partial = false
        repeat(3) {
            val slotDate = date.format(clock.time)
            val times = app.prayerRepo.getPrayerTimes(
                cityName = settings.cityName, cityEn = settings.cityEn, countryEn = settings.countryEn,
                latitude = settings.latitude, longitude = settings.longitude, useCoords = settings.useAutoLocation,
                methodId = settings.calculationMethodId, school = settings.asrSchool,
                dateKey = slotDate, fallbackToLatest = false
            )
            if (sig != PrayerAlarmScheduler.scheduleSignature(app.preferencesRepo.settingsFlow.first())) return Result.retry()
            if (times is UiState.Success) PrayerAlarmScheduler.scheduleDailyPrayers(app, times.data, settings)
            else partial = true
            clock.add(Calendar.DAY_OF_YEAR, 1)
        }
        return if (partial) Result.retry() else Result.success()
    }

    companion object {
        private val online = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
        fun requestRefresh(context: Context) {
            val request = OneTimeWorkRequestBuilder<PrayerScheduleWorker>().setConstraints(online)
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniqueWork("anis_prayer_window_refresh", ExistingWorkPolicy.REPLACE, request)
        }
        fun ensureScheduled(context: Context) {
            val request = PeriodicWorkRequestBuilder<PrayerScheduleWorker>(12, TimeUnit.HOURS, 2, TimeUnit.HOURS)
                .setConstraints(online).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork("anis_prayer_window_periodic", ExistingPeriodicWorkPolicy.KEEP, request)
        }
    }
}
