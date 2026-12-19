package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.local.AnisDatabase
import com.example.data.local.QuranMetadata
import com.example.data.model.PrayerTimesDay
import com.example.data.model.PrayerType
import com.example.data.preferences.UserPreferencesRepository
import com.example.notifications.PrayerAlarmScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AnisPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                updateAllWidgets(context, appWidgetManager, appWidgetIds)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun requestUpdate(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, AnisPrayerWidgetProvider::class.java)
            val ids = appWidgetManager.getAppWidgetIds(component)
            if (ids.isEmpty()) return
            CoroutineScope(Dispatchers.IO).launch {
                updateAllWidgets(context, appWidgetManager, ids)
            }
        }

        private suspend fun updateAllWidgets(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetIds: IntArray
        ) {
            val settings = UserPreferencesRepository(context).settingsFlow.first()
            val db = AnisDatabase.getInstance(context)
            val cachedLatest = db.cacheDao().getCachedJson("prayer_latest")
            val day = cachedLatest?.let { runCatching { json.decodeFromString<PrayerTimesDay>(it.json) }.getOrNull() }

            val (nextName, nextTime) = resolveNextPrayer(day, settings.prayerOffsets)
            val hijriCity = buildString {
                if (day != null && day.hijriReadable.isNotBlank()) {
                    append(day.hijriReadable)
                    append(" • ")
                }
                append(settings.cityName)
            }

            val wirdSurah = QuranMetadata.getSurahByPage(settings.khatmahCurrentPage)
            val quranTarget = "quran_reader:${wirdSurah.number}:1"
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val azkarTarget = if (hour in 4..14) "azkar:morning" else "azkar:evening"

            appWidgetIds.forEach { widgetId ->
                val views = RemoteViews(context.packageName, R.layout.widget_anis_prayer)
                views.setTextViewText(R.id.widget_hijri_city, hijriCity)
                views.setTextViewText(R.id.widget_next_prayer, nextName)
                views.setTextViewText(R.id.widget_next_time, nextTime)
                views.setTextViewText(
                    R.id.widget_btn_quran,
                    if (settings.khatmahEnabled) "الورد: ص ${settings.khatmahCurrentPage}" else "القرآن الكريم"
                )

                views.setOnClickPendingIntent(
                    R.id.widget_root,
                    createLaunchIntent(context, "prayer", 7101)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_btn_quran,
                    createLaunchIntent(context, quranTarget, 7102)
                )
                views.setOnClickPendingIntent(
                    R.id.widget_btn_azkar,
                    createLaunchIntent(context, azkarTarget, 7103)
                )
                appWidgetManager.updateAppWidget(widgetId, views)
            }
        }

        private fun createLaunchIntent(context: Context, routeTarget: String, reqCode: Int): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("anis_nav_target", routeTarget)
            }
            return PendingIntent.getActivity(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        fun resolveNextPrayer(day: PrayerTimesDay?, offsets: Map<String, Int>): Pair<String, String> {
            if (day == null) return "افتح أنيس" to "--:--"
            val nowMs = System.currentTimeMillis()
            val prayerOrder = listOf(
                PrayerType.FAJR,
                PrayerType.SUNRISE,
                PrayerType.DHUHR,
                PrayerType.ASR,
                PrayerType.MAGHRIB,
                PrayerType.ISHA
            )
            val parsed = prayerOrder.mapNotNull { type ->
                val cal = PrayerAlarmScheduler.parseTimeToCalendar(day.timeFor(type)) ?: return@mapNotNull null
                cal.add(Calendar.MINUTE, offsets[type.key] ?: 0)
                type to cal.timeInMillis
            }
            if (parsed.isEmpty()) return "الفجر" to day.fajr
            val next = parsed.firstOrNull { it.second > nowMs }
            val (type, timeMs) = next ?: run {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = parsed.first().second
                    add(Calendar.DAY_OF_YEAR, 1)
                }
                PrayerType.FAJR to cal.timeInMillis
            }
            val fmt = SimpleDateFormat("HH:mm", Locale.US).format(Date(timeMs))
            return type.arabicName to fmt
        }
    }
}
