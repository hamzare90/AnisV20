package com.example.data.preferences

import android.content.Context
import kotlinx.coroutines.launch
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AudioQualityOption
import com.example.data.model.CalculationMethodOption
import com.example.data.model.PrayerType
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "anis_prefs")

data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accentTheme: AccentTheme = AccentTheme.EMERALD_GOLD,
    val uiFontChoice: ArabicFontChoice = ArabicFontChoice.CAIRO,
    val quranFontChoice: ArabicFontChoice = ArabicFontChoice.SCHEHERAZADE,
    val fontScale: Float = 1.0f,
    val glassIntensity: Float = 0.75f,
    val quranFontSizeSp: Float = 26f,
    val quranNightMode: Boolean = true,
    val showTafsir: Boolean = true,
    val showTranslation: Boolean = false,
    val showWaqfMarks: Boolean = true,
    val mushafHorizontalMode: Boolean = false,
    val appLanguage: String = "ar",
    // Khatmah & Daily Wird
    val khatmahEnabled: Boolean = true,
    val khatmahTargetDays: Int = 30,
    val khatmahCurrentPage: Int = 1,
    val khatmahPagesToday: Int = 0,
    val khatmahLastDate: String = "",
    // Reading & Playback resume
    val lastReadSurah: Int = 1,
    val lastReadSurahName: String = "الفاتحة",
    val lastReadAyah: Int = 1,
    val lastReadPage: Int = 1,
    val displayName: String = "حمزة",
    val lastReciterId: Int = 123,
    val lastReciterName: String = "مشاري راشد العفاسي",
    val lastMoshafId: Int = 1,
    val lastMoshafName: String = "حفص عن عاصم",
    val lastServerUrl: String = "https://server8.mp3quran.net/afs/",
    val lastSurahNumber: Int = 1,
    val lastSurahName: String = "الفاتحة",
    val lastPositionMs: Long = 0L,
    // Prayer & Location
    val useAutoLocation: Boolean = false,
    val cityName: String = "مكة المكرمة",
    val cityEn: String = "Makkah",
    val countryEn: String = "Saudi Arabia",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val calculationMethodId: Int = CalculationMethodOption.UMM_AL_QURA.id,
    val asrSchool: Int = 0, // 0 = Shafi/Majority, 1 = Hanafi
    val prayerOffsets: Map<String, Int> = emptyMap(),
    val enabledAdhanPrayers: Set<String> = setOf("fajr", "dhuhr", "asr", "maghrib", "isha"),
    val adhanTonePerPrayer: Map<String, String> = emptyMap(),
    val defaultAdhanToneId: String = "makkah_style",
    val prePrayerAlertMinutes: Int = 10,
    val adhanVolume: Float = 0.85f,
    val adhanVibrationOnly: Boolean = false,
    val respectDnd: Boolean = true,
    val azkarDailyReminderEnabled: Boolean = true,
    val morningAzkarEnabled: Boolean = true,
    val morningAzkarHour: Int = 6,
    val morningAzkarMinute: Int = 30,
    val eveningAzkarEnabled: Boolean = true,
    val eveningAzkarHour: Int = 17,
    val eveningAzkarMinute: Int = 30,
    val fridayKahfEnabled: Boolean = true,
    val fridayKahfHour: Int = 9,
    val fridayKahfMinute: Int = 30,
    // Tasbih
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihZikr: String = "سبحان الله",
    val tasbihVibrate: Boolean = true,
    val tasbihSound: Boolean = false,
    // Azkar daily completion map (zikrId -> current count)
    val azkarProgressDate: String = "",
    val azkarProgressMap: Map<String, Int> = emptyMap(),
    // Downloads
    val downloadQuality: AudioQualityOption = AudioQualityOption.HIGH,
    // Ambient Mixer
    val wifiOnlyDownloads: Boolean = false,
    val welcomeSeen: Boolean = false,
    val listeningScene: String = "mountains",
    val ambientMixerJson: String = "",
    val ambientCustomPresetsJson: String = ""
) {
    fun toneForPrayer(type: PrayerType): String = adhanTonePerPrayer[type.key] ?: defaultAdhanToneId
    fun offsetForPrayer(type: PrayerType): Int = prayerOffsets[type.key] ?: 0
    fun isAdhanEnabled(type: PrayerType): Boolean = type.isAdhanPrayer && enabledAdhanPrayers.contains(type.key)
    val khatmahDailyGoalPages: Int get() = kotlin.math.ceil(604.0 / khatmahTargetDays.coerceAtLeast(1)).toInt()
    val khatmahProgressFraction: Float get() = (khatmahCurrentPage.coerceIn(1, 604) / 604f)
    val khatmahRemainingPages: Int get() = (604 - khatmahCurrentPage).coerceAtLeast(0)
}

class UserPreferencesRepository(private val context: Context) {
    private val migrationScope = kotlinx.coroutines.CoroutineScope(
        kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO
    )

    init {
        // Anis 3.0 arrives with a new default palette. Existing installs that never picked an
        // accent move to it once; every palette stays selectable in settings.
        migrationScope.launch {
            runCatching {
                context.dataStore.edit { prefs ->
                    if (prefs[Keys.ANIS3_PALETTE] != true) {
                        prefs[Keys.ANIS3_PALETTE] = true
                        if (prefs[Keys.ACCENT_THEME].isNullOrBlank()) {
                            prefs[Keys.ACCENT_THEME] = AccentTheme.NIGHT_PURPLE.key
                        }
                    }
                }
            }
        }
    }

    private val json = Json { ignoreUnknownKeys = true }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT_THEME = stringPreferencesKey("accent_theme")
        val ANIS3_PALETTE = booleanPreferencesKey("anis3_palette")
        val UI_FONT = stringPreferencesKey("ui_font")
        val QURAN_FONT = stringPreferencesKey("quran_font")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val GLASS_INTENSITY = floatPreferencesKey("glass_intensity")
        val QURAN_FONT_SIZE = floatPreferencesKey("quran_font_size")
        val QURAN_NIGHT_MODE = booleanPreferencesKey("quran_night_mode")
        val SHOW_TAFSIR = booleanPreferencesKey("show_tafsir")
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation")
        val SHOW_WAQF = booleanPreferencesKey("show_waqf")
        val MUSHAF_HORIZONTAL = booleanPreferencesKey("mushaf_horizontal")
        val LANGUAGE = stringPreferencesKey("app_language")
        val KHATMAH_ENABLED = booleanPreferencesKey("khatmah_enabled")
        val KHATMAH_TARGET_DAYS = intPreferencesKey("khatmah_target_days")
        val KHATMAH_CURRENT_PAGE = intPreferencesKey("khatmah_current_page")
        val KHATMAH_PAGES_TODAY = intPreferencesKey("khatmah_pages_today")
        val KHATMAH_LAST_DATE = stringPreferencesKey("khatmah_last_date")

        val LAST_READ_SURAH = intPreferencesKey("last_read_surah")
        val LAST_READ_SURAH_NAME = stringPreferencesKey("last_read_surah_name")
        val LAST_READ_AYAH = intPreferencesKey("last_read_ayah")
        val LAST_READ_PAGE = intPreferencesKey("last_read_page")

        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val LAST_RECITER_ID = intPreferencesKey("last_reciter_id")
        val LAST_RECITER_NAME = stringPreferencesKey("last_reciter_name")
        val LAST_MOSHAF_ID = intPreferencesKey("last_moshaf_id")
        val LAST_MOSHAF_NAME = stringPreferencesKey("last_moshaf_name")
        val LAST_SERVER_URL = stringPreferencesKey("last_server_url")
        val LAST_SURAH_NUM = intPreferencesKey("last_surah_num")
        val LAST_SURAH_NAME = stringPreferencesKey("last_surah_name")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")

        val USE_AUTO_LOCATION = booleanPreferencesKey("use_auto_location")
        val CITY_NAME = stringPreferencesKey("city_name")
        val CITY_EN = stringPreferencesKey("city_en")
        val COUNTRY_EN = stringPreferencesKey("country_en")
        val LATITUDE = doublePreferencesKey("latitude")
        val LONGITUDE = doublePreferencesKey("longitude")
        val CALC_METHOD = intPreferencesKey("calc_method")
        val ASR_SCHOOL = intPreferencesKey("asr_school")
        val PRAYER_OFFSETS_JSON = stringPreferencesKey("prayer_offsets_json")
        val ENABLED_ADHAN_JSON = stringPreferencesKey("enabled_adhan_json")
        val DEFAULT_ADHAN_TONE = stringPreferencesKey("default_adhan_tone_id")
        val ADHAN_TONES_JSON = stringPreferencesKey("adhan_tones_json")
        val PRE_PRAYER_MINS = intPreferencesKey("pre_prayer_mins")
        val ADHAN_VOLUME = floatPreferencesKey("adhan_volume")
        val ADHAN_VIBRATION_ONLY = booleanPreferencesKey("adhan_vibration_only")
        val RESPECT_DND = booleanPreferencesKey("respect_dnd")
        val WIFI_ONLY_DOWNLOADS = booleanPreferencesKey("wifi_only_downloads")
        val WELCOME_SEEN = booleanPreferencesKey("welcome_seen")
        val LISTENING_SCENE = stringPreferencesKey("listening_scene")
        val AZKAR_REMINDER = booleanPreferencesKey("azkar_reminder")
        val MORNING_AZKAR_ENABLED = booleanPreferencesKey("morning_azkar_enabled")
        val MORNING_AZKAR_HOUR = intPreferencesKey("morning_azkar_hour")
        val MORNING_AZKAR_MINUTE = intPreferencesKey("morning_azkar_minute")
        val EVENING_AZKAR_ENABLED = booleanPreferencesKey("evening_azkar_enabled")
        val EVENING_AZKAR_HOUR = intPreferencesKey("evening_azkar_hour")
        val EVENING_AZKAR_MINUTE = intPreferencesKey("evening_azkar_minute")
        val FRIDAY_KAHF_ENABLED = booleanPreferencesKey("friday_kahf_enabled")
        val FRIDAY_KAHF_HOUR = intPreferencesKey("friday_kahf_hour")
        val FRIDAY_KAHF_MINUTE = intPreferencesKey("friday_kahf_minute")

        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_ZIKR = stringPreferencesKey("tasbih_zikr")
        val TASBIH_VIBRATE = booleanPreferencesKey("tasbih_vibrate")
        val TASBIH_SOUND = booleanPreferencesKey("tasbih_sound")

        val AZKAR_DATE = stringPreferencesKey("azkar_date")
        val AZKAR_PROGRESS_JSON = stringPreferencesKey("azkar_progress_json")
        val DOWNLOAD_QUALITY = stringPreferencesKey("download_quality")
        val AMBIENT_MIXER_JSON = stringPreferencesKey("ambient_mixer_json")
        val AMBIENT_CUSTOM_PRESETS_JSON = stringPreferencesKey("ambient_custom_presets_json")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val offsets = prefs[Keys.PRAYER_OFFSETS_JSON]?.let {
            runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull()
        } ?: emptyMap()
        val enabledPrayers = prefs[Keys.ENABLED_ADHAN_JSON]?.let {
            runCatching { json.decodeFromString<Set<String>>(it) }.getOrNull()
        } ?: setOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        val tonesMap = prefs[Keys.ADHAN_TONES_JSON]?.let {
            runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
        } ?: emptyMap()
        val azkarProgress = prefs[Keys.AZKAR_PROGRESS_JSON]?.let {
            runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull()
        } ?: emptyMap()

        UserSettings(
            themeMode = ThemeMode.entries.firstOrNull { it.key == prefs[Keys.THEME_MODE] } ?: ThemeMode.DARK,
            accentTheme = AccentTheme.entries.firstOrNull { it.key == prefs[Keys.ACCENT_THEME] } ?: AccentTheme.NIGHT_PURPLE,
            uiFontChoice = ArabicFontChoice.entries.firstOrNull { it.key == prefs[Keys.UI_FONT] } ?: ArabicFontChoice.CAIRO,
            quranFontChoice = ArabicFontChoice.entries.firstOrNull { it.key == prefs[Keys.QURAN_FONT] } ?: ArabicFontChoice.SCHEHERAZADE,
            fontScale = prefs[Keys.FONT_SCALE] ?: 1.0f,
            glassIntensity = prefs[Keys.GLASS_INTENSITY] ?: 0.75f,
            quranFontSizeSp = prefs[Keys.QURAN_FONT_SIZE] ?: 26f,
            quranNightMode = prefs[Keys.QURAN_NIGHT_MODE] ?: true,
            showTafsir = prefs[Keys.SHOW_TAFSIR] ?: true,
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: false,
            showWaqfMarks = prefs[Keys.SHOW_WAQF] ?: true,
            mushafHorizontalMode = prefs[Keys.MUSHAF_HORIZONTAL] ?: false,
            appLanguage = prefs[Keys.LANGUAGE] ?: "ar",
            khatmahEnabled = prefs[Keys.KHATMAH_ENABLED] ?: true,
            khatmahTargetDays = prefs[Keys.KHATMAH_TARGET_DAYS] ?: 30,
            khatmahCurrentPage = prefs[Keys.KHATMAH_CURRENT_PAGE] ?: 1,
            khatmahPagesToday = prefs[Keys.KHATMAH_PAGES_TODAY] ?: 0,
            khatmahLastDate = prefs[Keys.KHATMAH_LAST_DATE] ?: "",
            lastReadSurah = prefs[Keys.LAST_READ_SURAH] ?: 1,
            lastReadSurahName = prefs[Keys.LAST_READ_SURAH_NAME] ?: "الفاتحة",
            lastReadAyah = prefs[Keys.LAST_READ_AYAH] ?: 1,
            lastReadPage = prefs[Keys.LAST_READ_PAGE] ?: 1,
            displayName = prefs[Keys.DISPLAY_NAME] ?: "حمزة",
            lastReciterId = prefs[Keys.LAST_RECITER_ID] ?: 123,
            lastReciterName = prefs[Keys.LAST_RECITER_NAME] ?: "مشاري راشد العفاسي",
            lastMoshafId = prefs[Keys.LAST_MOSHAF_ID] ?: 1,
            lastMoshafName = prefs[Keys.LAST_MOSHAF_NAME] ?: "حفص عن عاصم",
            lastServerUrl = prefs[Keys.LAST_SERVER_URL] ?: "https://server8.mp3quran.net/afs/",
            lastSurahNumber = prefs[Keys.LAST_SURAH_NUM] ?: 1,
            lastSurahName = prefs[Keys.LAST_SURAH_NAME] ?: "الفاتحة",
            lastPositionMs = prefs[Keys.LAST_POSITION_MS] ?: 0L,
            useAutoLocation = prefs[Keys.USE_AUTO_LOCATION] ?: false,
            cityName = prefs[Keys.CITY_NAME] ?: "مكة المكرمة",
            cityEn = prefs[Keys.CITY_EN] ?: "Makkah",
            countryEn = prefs[Keys.COUNTRY_EN] ?: "Saudi Arabia",
            latitude = prefs[Keys.LATITUDE] ?: 21.4225,
            longitude = prefs[Keys.LONGITUDE] ?: 39.8262,
            calculationMethodId = prefs[Keys.CALC_METHOD] ?: CalculationMethodOption.UMM_AL_QURA.id,
            asrSchool = prefs[Keys.ASR_SCHOOL] ?: 0,
            prayerOffsets = offsets,
            enabledAdhanPrayers = enabledPrayers,
            adhanTonePerPrayer = tonesMap,
            defaultAdhanToneId = prefs[Keys.DEFAULT_ADHAN_TONE] ?: "makkah_style",
            prePrayerAlertMinutes = prefs[Keys.PRE_PRAYER_MINS] ?: 10,
            adhanVolume = prefs[Keys.ADHAN_VOLUME] ?: 0.85f,
            adhanVibrationOnly = prefs[Keys.ADHAN_VIBRATION_ONLY] ?: false,
            respectDnd = prefs[Keys.RESPECT_DND] ?: true,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY_DOWNLOADS] ?: false,
            welcomeSeen = prefs[Keys.WELCOME_SEEN] ?: false,
            listeningScene = prefs[Keys.LISTENING_SCENE] ?: "mountains",
            azkarDailyReminderEnabled = prefs[Keys.AZKAR_REMINDER] ?: true,
            morningAzkarEnabled = prefs[Keys.MORNING_AZKAR_ENABLED] ?: true,
            morningAzkarHour = prefs[Keys.MORNING_AZKAR_HOUR] ?: 6,
            morningAzkarMinute = prefs[Keys.MORNING_AZKAR_MINUTE] ?: 30,
            eveningAzkarEnabled = prefs[Keys.EVENING_AZKAR_ENABLED] ?: true,
            eveningAzkarHour = prefs[Keys.EVENING_AZKAR_HOUR] ?: 17,
            eveningAzkarMinute = prefs[Keys.EVENING_AZKAR_MINUTE] ?: 30,
            fridayKahfEnabled = prefs[Keys.FRIDAY_KAHF_ENABLED] ?: true,
            fridayKahfHour = prefs[Keys.FRIDAY_KAHF_HOUR] ?: 9,
            fridayKahfMinute = prefs[Keys.FRIDAY_KAHF_MINUTE] ?: 30,
            tasbihCount = prefs[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = prefs[Keys.TASBIH_TARGET] ?: 33,
            tasbihZikr = prefs[Keys.TASBIH_ZIKR] ?: "سبحان الله",
            tasbihVibrate = prefs[Keys.TASBIH_VIBRATE] ?: true,
            tasbihSound = prefs[Keys.TASBIH_SOUND] ?: false,
            azkarProgressDate = prefs[Keys.AZKAR_DATE] ?: "",
            azkarProgressMap = azkarProgress,
            downloadQuality = AudioQualityOption.entries.firstOrNull { it.key == prefs[Keys.DOWNLOAD_QUALITY] } ?: AudioQualityOption.HIGH,
            ambientMixerJson = prefs[Keys.AMBIENT_MIXER_JSON] ?: "",
            ambientCustomPresetsJson = prefs[Keys.AMBIENT_CUSTOM_PRESETS_JSON] ?: ""
        )
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun updateAccentTheme(accent: AccentTheme) {
        context.dataStore.edit { it[Keys.ACCENT_THEME] = accent.key }
    }

    suspend fun updateUiFont(font: ArabicFontChoice) {
        context.dataStore.edit { it[Keys.UI_FONT] = font.key }
    }

    suspend fun updateQuranFont(font: ArabicFontChoice) {
        context.dataStore.edit { it[Keys.QURAN_FONT] = font.key }
    }

    suspend fun updateFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun updateListeningScene(sceneId: String) {
        context.dataStore.edit { it[Keys.LISTENING_SCENE] = sceneId }
    }

    suspend fun updateWelcomeSeen(seen: Boolean) {
        context.dataStore.edit { it[Keys.WELCOME_SEEN] = seen }
    }

    suspend fun updateWifiOnlyDownloads(enabled: Boolean) {
        context.dataStore.edit { it[Keys.WIFI_ONLY_DOWNLOADS] = enabled }
    }

    suspend fun updateGlassIntensity(intensity: Float) {
        context.dataStore.edit { it[Keys.GLASS_INTENSITY] = intensity.coerceIn(0.35f, 1.0f) }
    }

    suspend fun updateQuranAppearance(
        fontSizeSp: Float? = null,
        nightMode: Boolean? = null,
        showTafsir: Boolean? = null,
        showTranslation: Boolean? = null,
        showWaqf: Boolean? = null,
        horizontalMode: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            fontSizeSp?.let { prefs[Keys.QURAN_FONT_SIZE] = it.coerceIn(18f, 40f) }
            nightMode?.let { prefs[Keys.QURAN_NIGHT_MODE] = it }
            showTafsir?.let { prefs[Keys.SHOW_TAFSIR] = it }
            showTranslation?.let { prefs[Keys.SHOW_TRANSLATION] = it }
            showWaqf?.let { prefs[Keys.SHOW_WAQF] = it }
            horizontalMode?.let { prefs[Keys.MUSHAF_HORIZONTAL] = it }
        }
    }

    suspend fun updateKhatmah(
        enabled: Boolean? = null,
        targetDays: Int? = null,
        currentPage: Int? = null,
        incrementPagesToday: Int = 0,
        todayKey: String? = null
    ) {
        context.dataStore.edit { prefs ->
            enabled?.let { prefs[Keys.KHATMAH_ENABLED] = it }
            targetDays?.let { prefs[Keys.KHATMAH_TARGET_DAYS] = it.coerceIn(3, 365) }
            currentPage?.let { prefs[Keys.KHATMAH_CURRENT_PAGE] = it.coerceIn(1, 604) }
            if (todayKey != null) {
                val prevDate = prefs[Keys.KHATMAH_LAST_DATE] ?: ""
                val existingToday = if (prevDate == todayKey) (prefs[Keys.KHATMAH_PAGES_TODAY] ?: 0) else 0
                prefs[Keys.KHATMAH_LAST_DATE] = todayKey
                prefs[Keys.KHATMAH_PAGES_TODAY] = (existingToday + incrementPagesToday).coerceAtLeast(0)
            }
        }
    }

    suspend fun updateLanguage(lang: String) {
        // Mirror into SharedPreferences: MainActivity.attachBaseContext needs the value
        // synchronously, before the DataStore flow is readable.
        context.getSharedPreferences("anis_locale", android.content.Context.MODE_PRIVATE)
            .edit().putString("lang", lang).apply()
        context.dataStore.edit { it[Keys.LANGUAGE] = lang }
    }

    suspend fun saveLastRead(surahNumber: Int, surahName: String, ayahNumber: Int, pageNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_READ_SURAH] = surahNumber
            prefs[Keys.LAST_READ_SURAH_NAME] = surahName
            prefs[Keys.LAST_READ_AYAH] = ayahNumber
            prefs[Keys.LAST_READ_PAGE] = pageNumber
        }
    }

    suspend fun saveLastListened(
        reciterId: Int,
        reciterName: String,
        moshafId: Int,
        moshafName: String,
        serverUrl: String,
        surahNumber: Int,
        surahName: String,
        positionMs: Long
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_RECITER_ID] = reciterId
            prefs[Keys.LAST_RECITER_NAME] = reciterName
            prefs[Keys.LAST_MOSHAF_ID] = moshafId
            prefs[Keys.LAST_MOSHAF_NAME] = moshafName
            prefs[Keys.LAST_SERVER_URL] = serverUrl
            prefs[Keys.LAST_SURAH_NUM] = surahNumber
            prefs[Keys.LAST_SURAH_NAME] = surahName
            prefs[Keys.LAST_POSITION_MS] = positionMs
        }
    }

    suspend fun updateLocation(
        cityName: String,
        cityEn: String,
        countryEn: String,
        lat: Double,
        lon: Double,
        useAuto: Boolean,
        methodId: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.CITY_NAME] = cityName
            prefs[Keys.CITY_EN] = cityEn
            prefs[Keys.COUNTRY_EN] = countryEn
            prefs[Keys.LATITUDE] = lat
            prefs[Keys.LONGITUDE] = lon
            prefs[Keys.USE_AUTO_LOCATION] = useAuto
            if (methodId != null) prefs[Keys.CALC_METHOD] = methodId
        }
    }

    suspend fun updatePrayerSettings(
        methodId: Int? = null,
        asrSchool: Int? = null,
        prePrayerMinutes: Int? = null,
        adhanVolume: Float? = null,
        vibrationOnly: Boolean? = null,
        respectDnd: Boolean? = null,
        azkarReminder: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            methodId?.let { prefs[Keys.CALC_METHOD] = it }
            asrSchool?.let { prefs[Keys.ASR_SCHOOL] = it }
            prePrayerMinutes?.let { prefs[Keys.PRE_PRAYER_MINS] = it }
            adhanVolume?.let { prefs[Keys.ADHAN_VOLUME] = it }
            vibrationOnly?.let { prefs[Keys.ADHAN_VIBRATION_ONLY] = it }
            respectDnd?.let { prefs[Keys.RESPECT_DND] = it }
            azkarReminder?.let {
                prefs[Keys.AZKAR_REMINDER] = it
                prefs[Keys.MORNING_AZKAR_ENABLED] = it
                prefs[Keys.EVENING_AZKAR_ENABLED] = it
            }
        }
    }

    suspend fun updateWorshipReminders(
        morningEnabled: Boolean? = null,
        morningHour: Int? = null,
        morningMinute: Int? = null,
        eveningEnabled: Boolean? = null,
        eveningHour: Int? = null,
        eveningMinute: Int? = null,
        fridayKahfEnabled: Boolean? = null,
        fridayKahfHour: Int? = null,
        fridayKahfMinute: Int? = null
    ) {
        context.dataStore.edit { prefs ->
            morningEnabled?.let { prefs[Keys.MORNING_AZKAR_ENABLED] = it }
            morningHour?.let { prefs[Keys.MORNING_AZKAR_HOUR] = it.coerceIn(0, 23) }
            morningMinute?.let { prefs[Keys.MORNING_AZKAR_MINUTE] = it.coerceIn(0, 59) }
            eveningEnabled?.let { prefs[Keys.EVENING_AZKAR_ENABLED] = it }
            eveningHour?.let { prefs[Keys.EVENING_AZKAR_HOUR] = it.coerceIn(0, 23) }
            eveningMinute?.let { prefs[Keys.EVENING_AZKAR_MINUTE] = it.coerceIn(0, 59) }
            fridayKahfEnabled?.let { prefs[Keys.FRIDAY_KAHF_ENABLED] = it }
            fridayKahfHour?.let { prefs[Keys.FRIDAY_KAHF_HOUR] = it.coerceIn(0, 23) }
            fridayKahfMinute?.let { prefs[Keys.FRIDAY_KAHF_MINUTE] = it.coerceIn(0, 59) }
            val mOn = prefs[Keys.MORNING_AZKAR_ENABLED] ?: true
            val eOn = prefs[Keys.EVENING_AZKAR_ENABLED] ?: true
            prefs[Keys.AZKAR_REMINDER] = mOn || eOn
        }
    }

    suspend fun updatePrayerOffset(type: PrayerType, minutes: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.PRAYER_OFFSETS_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull()
            }?.toMutableMap() ?: mutableMapOf()
            current[type.key] = minutes.coerceIn(-30, 30)
            prefs[Keys.PRAYER_OFFSETS_JSON] = json.encodeToString(current)
        }
    }

    suspend fun toggleAdhanEnabled(type: PrayerType, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ENABLED_ADHAN_JSON]?.let {
                runCatching { json.decodeFromString<Set<String>>(it) }.getOrNull()
            }?.toMutableSet() ?: mutableSetOf("fajr", "dhuhr", "asr", "maghrib", "isha")
            if (enabled) current.add(type.key) else current.remove(type.key)
            prefs[Keys.ENABLED_ADHAN_JSON] = json.encodeToString(current)
        }
    }

    suspend fun setDefaultAdhanTone(toneId: String) {
        context.dataStore.edit { it[Keys.DEFAULT_ADHAN_TONE] = toneId }
    }

    suspend fun setAdhanToneForPrayer(type: PrayerType, toneId: String?) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.ADHAN_TONES_JSON]?.let {
                runCatching { json.decodeFromString<Map<String, String>>(it) }.getOrNull()
            }?.toMutableMap() ?: mutableMapOf()
            if (toneId == null) current.remove(type.key) else current[type.key] = toneId
            prefs[Keys.ADHAN_TONES_JSON] = json.encodeToString(current)
        }
    }

    suspend fun updateTasbih(
        count: Int? = null,
        target: Int? = null,
        zikr: String? = null,
        vibrate: Boolean? = null,
        sound: Boolean? = null
    ) {
        context.dataStore.edit { prefs ->
            count?.let { prefs[Keys.TASBIH_COUNT] = it }
            target?.let { prefs[Keys.TASBIH_TARGET] = it }
            zikr?.let { prefs[Keys.TASBIH_ZIKR] = it }
            vibrate?.let { prefs[Keys.TASBIH_VIBRATE] = it }
            sound?.let { prefs[Keys.TASBIH_SOUND] = it }
        }
    }

    suspend fun updateAzkarProgress(dateKey: String, zikrId: String, newCount: Int) {
        context.dataStore.edit { prefs ->
            val existingDate = prefs[Keys.AZKAR_DATE] ?: ""
            val map = if (existingDate == dateKey) {
                prefs[Keys.AZKAR_PROGRESS_JSON]?.let {
                    runCatching { json.decodeFromString<Map<String, Int>>(it) }.getOrNull()
                }?.toMutableMap() ?: mutableMapOf()
            } else {
                mutableMapOf()
            }
            map[zikrId] = newCount
            prefs[Keys.AZKAR_DATE] = dateKey
            prefs[Keys.AZKAR_PROGRESS_JSON] = json.encodeToString(map)
        }
    }

    suspend fun updateDownloadQuality(quality: AudioQualityOption) {
        context.dataStore.edit { it[Keys.DOWNLOAD_QUALITY] = quality.key }
    }

    suspend fun saveAmbientMixerJson(jsonStr: String) {
        context.dataStore.edit { it[Keys.AMBIENT_MIXER_JSON] = jsonStr }
    }

    suspend fun saveAmbientCustomPresetsJson(jsonStr: String) {
        context.dataStore.edit { it[Keys.AMBIENT_CUSTOM_PRESETS_JSON] = jsonStr }
    }
}
