package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.PrayerTimesDay
import com.example.data.model.PrayerType
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.preferences.UserSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object PrayerNotificationChannels {
    const val CHANNEL_ADHAN = "anis_adhan_notice_v2"
    const val CHANNEL_ADHAN_PLAYBACK = "anis_adhan_playback"
    const val CHANNEL_PRE_PRAYER = "anis_pre_prayer_channel"
    const val CHANNEL_AZKAR = "anis_azkar_channel"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val adhan = NotificationChannel(
                CHANNEL_ADHAN,
                context.getString(R.string.notification_channel_adhan),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_adhan_desc)
                setSound(null, null)
                enableVibration(false)
            }
            val prePrayer = NotificationChannel(
                CHANNEL_PRE_PRAYER,
                context.getString(R.string.notification_channel_pre_prayer),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_pre_prayer_desc)
            }
            val azkar = NotificationChannel(
                CHANNEL_AZKAR,
                context.getString(R.string.notification_channel_azkar),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_azkar_desc)
            }
            val playback = NotificationChannel(CHANNEL_ADHAN_PLAYBACK, "تشغيل الأذان", NotificationManager.IMPORTANCE_LOW).apply {
                setSound(null, null)
                enableVibration(false)
            }
            nm.createNotificationChannels(listOf(adhan, playback, prePrayer, azkar))
        }
    }
}

object PrayerAlarmScheduler {
    const val WINDOW_SLOTS = 5

    fun scheduleSignature(settings: UserSettings): Int = listOf(
        settings.useAutoLocation, settings.cityEn, settings.countryEn, settings.latitude, settings.longitude,
        settings.calculationMethodId, settings.asrSchool, settings.enabledAdhanPrayers, settings.prayerOffsets,
        settings.adhanTonePerPrayer, settings.prePrayerAlertMinutes
    ).hashCode()

    fun triggerForPrayer(day: PrayerTimesDay, prayer: PrayerType, offsetMinutes: Int = 0): Long? {
        val offset = TimeUnit.MINUTES.toMillis(offsetMinutes.toLong())
        day.absolutePrayerTimesMs[prayer.key]?.let { return it + offset }
        val zone = day.timeZoneId?.let { TimeZone.getTimeZone(it) } ?: TimeZone.getDefault()
        val value = "${day.dateKey} ${day.timeFor(prayer)}"
        val parser = SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.US).apply { isLenient = false; timeZone = zone }
        return runCatching { parser.parse(value)?.time?.plus(offset) }.getOrNull()
    }

    private fun windowSlot(day: PrayerTimesDay): Int? {
        val parser = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { isLenient = false; timeZone = TimeZone.getTimeZone("UTC") }
        val date = runCatching { parser.parse(day.dateKey)?.time }.getOrNull() ?: return null
        return Math.floorMod(TimeUnit.MILLISECONDS.toDays(date), WINDOW_SLOTS.toLong()).toInt()
    }

    private fun requestCode(prayer: PrayerType, slot: Int, pre: Boolean): Int =
        (if (pre) 3000 else 2000) + prayer.ordinal + slot * 10

    fun scheduleDailyPrayers(context: Context, day: PrayerTimesDay, settings: UserSettings): Boolean {
        if (day.city != settings.cityName || day.country != settings.countryEn || day.methodId != settings.calculationMethodId) {
            // The day we were handed belongs to a different configuration. Do not skip silently:
            // ask for a refresh so the user still gets alarms for the settings they chose.
            PrayerScheduleWorker.requestRefresh(context)
            return false
        }
        PrayerNotificationChannels.ensureCreated(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val slot = windowSlot(day) ?: return false
        val now = System.currentTimeMillis()
        val signature = scheduleSignature(settings)
        PrayerType.entries.filter { it.isAdhanPrayer }.forEach { prayer ->
            val absolute = day.absolutePrayerTimesMs[prayer.key] ?: return@forEach
            val trigger = absolute + TimeUnit.MINUTES.toMillis(settings.offsetForPrayer(prayer).toLong())
            val preMinutes = settings.prePrayerAlertMinutes
            listOf(false, true).forEach { pre ->
                val expected = if (pre) trigger - TimeUnit.MINUTES.toMillis(preMinutes.toLong()) else trigger
                val alarmIntent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                    putExtra("prayer_key", prayer.key)
                    putExtra("prayer_name", prayer.arabicName)
                    putExtra("is_pre_prayer", pre)
                    putExtra("pre_minutes", preMinutes)
                    putExtra("schedule_signature", signature)
                    putExtra("expected_at", expected)
                }
                val pending = PendingIntent.getBroadcast(context, requestCode(prayer, slot, pre), alarmIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                if (settings.isAdhanEnabled(prayer) && expected > now && (!pre || preMinutes > 0)) {
                    scheduleAlarmCompat(alarmManager, expected, pending)
                } else alarmManager.cancel(pending)
            }
        }
        return true
    }

    fun scheduleWorshipReminders(context: Context, settings: UserSettings) {
        PrayerNotificationChannels.ensureCreated(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = System.currentTimeMillis()

        // 1. Morning Azkar (daily)
        val morningIntent = Intent(context, WorshipReminderReceiver::class.java).apply {
            putExtra("reminder_type", "morning_azkar")
        }
        val morningPending = PendingIntent.getBroadcast(
            context,
            6001,
            morningIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.azkarDailyReminderEnabled && settings.morningAzkarEnabled) {
            val trigger = nextDailyTriggerMs(settings.morningAzkarHour, settings.morningAzkarMinute, now)
            scheduleAlarmCompat(alarmManager, trigger, morningPending)
        } else {
            alarmManager.cancel(morningPending)
        }

        // 2. Evening Azkar (daily)
        val eveningIntent = Intent(context, WorshipReminderReceiver::class.java).apply {
            putExtra("reminder_type", "evening_azkar")
        }
        val eveningPending = PendingIntent.getBroadcast(
            context,
            6002,
            eveningIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.azkarDailyReminderEnabled && settings.eveningAzkarEnabled) {
            val trigger = nextDailyTriggerMs(settings.eveningAzkarHour, settings.eveningAzkarMinute, now)
            scheduleAlarmCompat(alarmManager, trigger, eveningPending)
        } else {
            alarmManager.cancel(eveningPending)
        }

        // 3. Friday Al-Kahf (weekly)
        val kahfIntent = Intent(context, WorshipReminderReceiver::class.java).apply {
            putExtra("reminder_type", "friday_kahf")
        }
        val kahfPending = PendingIntent.getBroadcast(
            context,
            6003,
            kahfIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (settings.fridayKahfEnabled) {
            val trigger = nextFridayTriggerMs(settings.fridayKahfHour, settings.fridayKahfMinute, now)
            scheduleAlarmCompat(alarmManager, trigger, kahfPending)
        } else {
            alarmManager.cancel(kahfPending)
        }
    }

    fun nextDailyTriggerMs(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMs) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun nextFridayTriggerMs(hour: Int, minute: Int, nowMs: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.FRIDAY || cal.timeInMillis <= nowMs) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun scheduleAlarmCompat(alarmManager: AlarmManager, triggerAtMs: Long, pendingIntent: PendingIntent) {
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }
        try {
            if (canExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
        }
    }

    fun parseTimeToCalendar(hhmm: String): Calendar? {
        val parts = hhmm.trim().split(":")
        val h = parts.getOrNull(0)?.toIntOrNull() ?: return null
        val m = parts.getOrNull(1)?.take(2)?.toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, h)
            set(Calendar.MINUTE, m)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }
}

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        PrayerNotificationChannels.ensureCreated(context)

        val prayerName = intent.getStringExtra("prayer_name") ?: "الصلاة"
        val isPrePrayer = intent.getBooleanExtra("is_pre_prayer", false)
        val preMinutes = intent.getIntExtra("pre_minutes", 10)
        val prayerType = PrayerType.entries.firstOrNull { it.key == intent.getStringExtra("prayer_key") }
        val expectedAt = intent.getLongExtra("expected_at", 0L)
        val alarmSignature = intent.getIntExtra("schedule_signature", 0)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = UserPreferencesRepository(context).settingsFlow.first()
                if (prayerType == null || !settings.isAdhanEnabled(prayerType) ||
                    alarmSignature != PrayerAlarmScheduler.scheduleSignature(settings)) return@launch
                val delayMs = System.currentTimeMillis() - expectedAt
                if (expectedAt <= 0L || delayMs < -60_000L || delayMs > 30 * 60_000L) return@launch
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val inDnd = nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL

                val openAppIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("anis_nav_target", "prayer")
                }
                val contentPending = PendingIntent.getActivity(
                    context,
                    4001,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val title = if (isPrePrayer) "اقترب وقت صلاة $prayerName" else "حان الآن موعد صلاة $prayerName"
                val text = if (isPrePrayer) "متبقي $preMinutes دقائق على الأذان — استعد للصلاة" else "حي على الصلاة، حي على الفلاح"

                val notif = NotificationCompat.Builder(
                    context,
                    if (isPrePrayer) PrayerNotificationChannels.CHANNEL_PRE_PRAYER else PrayerNotificationChannels.CHANNEL_ADHAN
                )
                    .setSmallIcon(R.drawable.ic_stat_anis)
                    .setContentTitle(title)
                    .setContentText(text)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setAutoCancel(true)
                    .setContentIntent(contentPending)
                    .build()

                try {
                    NotificationManagerCompat.from(context).notify(
                        if (isPrePrayer) 5002 else 5001,
                        notif
                    )
                } catch (_: SecurityException) {
                    // POST_NOTIFICATIONS not granted
                }

                if (!isPrePrayer && delayMs <= 5 * 60_000L && !(settings.respectDnd && inDnd)) {
                    if (settings.adhanVibrationOnly) {
                        triggerGentleVibration(context)
                    } else {
                        AdhanPlaybackService.start(context, prayerName, settings.toneForPrayer(prayerType), settings.adhanVolume)
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun triggerGentleVibration(context: Context) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(500)
            }
        }
    }
}

class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED &&
            intent.action != AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED &&
            intent.action != Intent.ACTION_MY_PACKAGE_REPLACED) return
        PrayerScheduleWorker.ensureScheduled(context)
        PrayerScheduleWorker.requestRefresh(context)
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? com.example.AnisApplication ?: return@launch
                val settings = app.preferencesRepo.settingsFlow.first()
                val result = app.prayerRepo.getPrayerTimes(
                    cityName = settings.cityName,
                    cityEn = settings.cityEn,
                    countryEn = settings.countryEn,
                    latitude = settings.latitude,
                    longitude = settings.longitude,
                    useCoords = settings.useAutoLocation,
                    methodId = settings.calculationMethodId,
                    school = settings.asrSchool
                )
                if (result is com.example.data.model.UiState.Success) {
                    PrayerAlarmScheduler.scheduleDailyPrayers(context, result.data, settings)
                }
                PrayerAlarmScheduler.scheduleWorshipReminders(context, settings)
                com.example.widget.AnisPrayerWidgetProvider.requestUpdate(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

class WorshipReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        PrayerNotificationChannels.ensureCreated(context)
        val type = intent.getStringExtra("reminder_type") ?: "morning_azkar"

        val (title, text, navTarget, notifId) = when (type) {
            "evening_azkar" -> Quad(
                "أذكار المساء",
                "حصّن نفسك بذكر الله وطمئن قلبك بأذكار المساء",
                "azkar:evening",
                5012
            )
            "friday_kahf" -> Quad(
                "جمعة مباركة • سورة الكهف",
                "نورٌ ما بين الجمعتين — اضغط لقراءة سورة الكهف والإكثار من الصلاة على النبي ﷺ",
                "quran_reader:18:1",
                5013
            )
            else -> Quad(
                "أذكار الصباح",
                "ابدأ يومك بالبركة والحفظ مع أذكار الصباح الموثقة",
                "azkar:morning",
                5011
            )
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("anis_nav_target", navTarget)
        }
        val contentPending = PendingIntent.getActivity(
            context,
            notifId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, PrayerNotificationChannels.CHANNEL_AZKAR)
            .setSmallIcon(R.drawable.ic_stat_anis)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentPending)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notif)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val settings = UserPreferencesRepository(context).settingsFlow.first()
                PrayerAlarmScheduler.scheduleWorshipReminders(context, settings)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private data class Quad(val title: String, val text: String, val navTarget: String, val notifId: Int)
}
