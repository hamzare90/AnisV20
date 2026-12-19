package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AnisApplication
import com.example.audio.AudioPlayerState
import com.example.data.local.AzkarData
import com.example.data.local.DownloadEntity
import com.example.data.local.FavoriteRadioEntity
import com.example.data.local.FavoriteReciterEntity
import com.example.data.local.FavoriteSurahEntity
import com.example.data.local.FavoriteZikrEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackEntity
import com.example.data.local.QuranMetadata
import com.example.data.local.RecentActivityEntity
import com.example.data.local.SavedAyahEntity
import com.example.data.local.TasbihLogEntity
import com.example.data.model.CityPreset
import com.example.data.model.GlobalSearchCategory
import com.example.data.model.GlobalSearchResult
import com.example.data.model.MoshafEdition
import com.example.data.model.PrayerTimesDay
import com.example.data.model.PrayerType
import com.example.data.model.RadioStation
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import com.example.data.preferences.UserSettings
import com.example.notifications.PrayerAlarmScheduler
import com.example.notifications.PrayerScheduleWorker
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class NextPrayerCountdown(
    val nextPrayer: PrayerType = PrayerType.FAJR,
    val nextPrayerTime: String = "--:--",
    val remainingFormatted: String = "--:--:--",
    val progressFraction: Float = 0f
)

class MainViewModel(private val app: AnisApplication) : ViewModel() {

    val settings: StateFlow<UserSettings> = app.preferencesRepo.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings())

    val isOnline: StateFlow<Boolean> = app.connectivityObserver.isOnlineFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), app.connectivityObserver.isCurrentlyOnline())

    val audioState: StateFlow<AudioPlayerState> = app.audioManager.state
    val ambientState: StateFlow<com.example.audio.AmbientMixerState> = app.ambientSoundManager.state

    fun ensureAudioSessionReady() {
        app.audioManager.ensureReadyFromLastSession(settings.value, _recitersPreview.value)
    }

    val favoriteReciters: StateFlow<List<FavoriteReciterEntity>> = app.libraryRepo.favoriteReciters
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteSurahs: StateFlow<List<FavoriteSurahEntity>> = app.libraryRepo.favoriteSurahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val savedAyahs: StateFlow<List<SavedAyahEntity>> = app.libraryRepo.savedAyahs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteAzkar: StateFlow<List<FavoriteZikrEntity>> = app.libraryRepo.favoriteAzkar
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteRadios: StateFlow<List<FavoriteRadioEntity>> = app.libraryRepo.favoriteRadios
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val downloads: StateFlow<List<DownloadEntity>> = app.libraryRepo.downloads
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihLogs: StateFlow<List<TasbihLogEntity>> = app.libraryRepo.tasbihLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val playlists: StateFlow<List<PlaylistEntity>> = app.libraryRepo.playlists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlaylistTracks: StateFlow<List<PlaylistTrackEntity>> = app.libraryRepo.allPlaylistTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentActivities: StateFlow<List<RecentActivityEntity>> = app.libraryRepo.recentActivities
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _prayerState = MutableStateFlow<UiState<PrayerTimesDay>>(UiState.Loading)
    val prayerState: StateFlow<UiState<PrayerTimesDay>> = _prayerState.asStateFlow()

    private val _otherPrayerDays = MutableStateFlow<Map<String, PrayerTimesDay>>(emptyMap())
    val otherPrayerDays: StateFlow<Map<String, PrayerTimesDay>> = _otherPrayerDays.asStateFlow()

    private val _loadingPrayerDays = MutableStateFlow<Set<String>>(emptySet())
    val loadingPrayerDays: StateFlow<Set<String>> = _loadingPrayerDays.asStateFlow()

    /** Fetch and cache the times for one day of the week strip; no-op when already loaded. */
    fun loadPrayerDay(dateKey: String) {
        if (_otherPrayerDays.value.containsKey(dateKey) || _loadingPrayerDays.value.contains(dateKey)) return
        val s = settings.value
        _loadingPrayerDays.value = _loadingPrayerDays.value + dateKey
        viewModelScope.launch {
            val res = app.prayerRepo.getPrayerTimes(
                cityName = s.cityName,
                cityEn = s.cityEn,
                countryEn = s.countryEn,
                latitude = s.latitude,
                longitude = s.longitude,
                useCoords = s.useAutoLocation,
                methodId = s.calculationMethodId,
                school = s.asrSchool,
                dateKey = dateKey,
                fallbackToLatest = false
            )
            if (res is UiState.Success) {
                _otherPrayerDays.value = _otherPrayerDays.value + (dateKey to res.data)
            }
            _loadingPrayerDays.value = _loadingPrayerDays.value - dateKey
        }
    }

    private var nextDatedPrayerDay: PrayerTimesDay? = null
    private var prayerRefreshJob: kotlinx.coroutines.Job? = null
    private val _countdown = MutableStateFlow(NextPrayerCountdown())
    val countdown: StateFlow<NextPrayerCountdown> = _countdown.asStateFlow()

    private val _recitersPreview = MutableStateFlow<List<ReciterItem>>(emptyList())
    val recitersPreview: StateFlow<List<ReciterItem>> = _recitersPreview.asStateFlow()

    private val _radiosPreview = MutableStateFlow<List<RadioStation>>(emptyList())
    val radiosPreview: StateFlow<List<RadioStation>> = _radiosPreview.asStateFlow()

    private val _globalSearchQuery = MutableStateFlow("")
    val globalSearchQuery: StateFlow<String> = _globalSearchQuery.asStateFlow()

    private val _globalSearchCategory = MutableStateFlow(GlobalSearchCategory.ALL)
    val globalSearchCategory: StateFlow<GlobalSearchCategory> = _globalSearchCategory.asStateFlow()

    private val _globalSearchResults = MutableStateFlow<List<GlobalSearchResult>>(emptyList())
    val globalSearchResults: StateFlow<List<GlobalSearchResult>> = _globalSearchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    init {
        PrayerScheduleWorker.ensureScheduled(app)
        observeSettingsForPrayer()
        startCountdownTicker()
        preloadRecitersAndRadios()
    }

    private fun observeSettingsForPrayer() {
        viewModelScope.launch {
            var lastSignature = ""
            var lastAlarmSignature: Int? = null
            settings.collectLatest { s ->
                PrayerAlarmScheduler.scheduleWorshipReminders(app, s)
                val alarmSignature = PrayerAlarmScheduler.scheduleSignature(s)
                if (lastAlarmSignature != alarmSignature) {
                    lastAlarmSignature = alarmSignature
                    PrayerScheduleWorker.requestRefresh(app)
                }
                val sig = "${s.cityEn}_${s.countryEn}_${s.latitude}_${s.longitude}_${s.calculationMethodId}_${s.asrSchool}_${s.useAutoLocation}"
                if (sig != lastSignature) {
                    lastSignature = sig
                    refreshPrayerTimes(s)
                } else {
                    val current = (_prayerState.value as? UiState.Success)?.data
                    if (current != null) {
                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                            PrayerAlarmScheduler.scheduleDailyPrayers(app, current, s)
                        }
                        com.example.widget.AnisPrayerWidgetProvider.requestUpdate(app)
                    }
                }
            }
        }
    }

    fun refreshPrayerTimes(s: UserSettings = settings.value) {
        prayerRefreshJob?.cancel()
        prayerRefreshJob = viewModelScope.launch {
            nextDatedPrayerDay = null
            _countdown.value = NextPrayerCountdown()
            _prayerState.value = UiState.Loading
            val res = app.prayerRepo.getPrayerTimes(
                cityName = s.cityName,
                cityEn = s.cityEn,
                countryEn = s.countryEn,
                latitude = s.latitude,
                longitude = s.longitude,
                useCoords = s.useAutoLocation,
                methodId = s.calculationMethodId,
                school = s.asrSchool
            )
            _prayerState.value = res
            if (res is UiState.Success) {
                PrayerAlarmScheduler.scheduleDailyPrayers(app, res.data, s)
                updateCountdown(res.data, s)
                com.example.widget.AnisPrayerWidgetProvider.requestUpdate(app)
                val dateFmt = SimpleDateFormat("dd-MM-yyyy", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC"); isLenient = false }
                val thisDate = runCatching { dateFmt.parse(res.data.dateKey)?.time }.getOrNull() ?: return@launch
                val tomorrow = dateFmt.format(Date(thisDate + 86_400_000L))
                val next = app.prayerRepo.getPrayerTimes(
                    cityName = s.cityName, cityEn = s.cityEn, countryEn = s.countryEn,
                    latitude = s.latitude, longitude = s.longitude, useCoords = s.useAutoLocation,
                    methodId = s.calculationMethodId, school = s.asrSchool,
                    dateKey = tomorrow, fallbackToLatest = false
                )
                if (next is UiState.Success) {
                    nextDatedPrayerDay = next.data
                    updateCountdown(res.data, settings.value)
                }
            }
        }
    }

    private fun preloadRecitersAndRadios() {
        viewModelScope.launch {
            val recitersRes = app.recitersRepo.getReciters(false)
            if (recitersRes is UiState.Success) {
                _recitersPreview.value = recitersRes.data
            }
            val radiosRes = app.recitersRepo.getRadios(false)
            if (radiosRes is UiState.Success) {
                _radiosPreview.value = radiosRes.data
            }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                val day = (_prayerState.value as? UiState.Success)?.data
                if (day != null) {
                    updateCountdown(day, settings.value)
                }
                delay(1000L)
            }
        }
    }

    private fun updateCountdown(day: PrayerTimesDay, s: UserSettings) {
        val now = Calendar.getInstance()
        val nowMs = now.timeInMillis
        val prayerOrder = listOf(
            PrayerType.FAJR,
            PrayerType.SUNRISE,
            PrayerType.DHUHR,
            PrayerType.ASR,
            PrayerType.MAGHRIB,
            PrayerType.ISHA
        )
        val parsed = prayerOrder.mapNotNull { type ->
            val trigger = PrayerAlarmScheduler.triggerForPrayer(day, type, s.offsetForPrayer(type)) ?: return@mapNotNull null
            type to trigger
        }
        if (parsed.isEmpty()) return

        val nextIdx = parsed.indexOfFirst { it.second > nowMs }
        val nextDay = nextDatedPrayerDay
        val selectedDay = if (nextIdx >= 0) day else nextDay
        val (nextType, nextMs) = if (nextIdx >= 0) parsed[nextIdx] else {
            val target = nextDay?.absolutePrayerTimesMs?.get(PrayerType.FAJR.key)
                ?.plus(s.offsetForPrayer(PrayerType.FAJR) * 60_000L)
            if (target == null || target <= nowMs) {
                _countdown.value = NextPrayerCountdown()
                return
            }
            PrayerType.FAJR to target
        }

        val prevMs = if (nextIdx > 0) {
            parsed[nextIdx - 1].second
        } else if (nextIdx == 0) {
            Calendar.getInstance().apply {
                timeInMillis = parsed.last().second
                add(Calendar.DAY_OF_YEAR, -1)
            }.timeInMillis
        } else {
            parsed.last().second
        }

        val diffSec = ((nextMs - nowMs) / 1000L).coerceAtLeast(0L)
        val hrs = diffSec / 3600L
        val mins = (diffSec % 3600L) / 60L
        val secs = diffSec % 60L
        val totalSpan = (nextMs - prevMs).coerceAtLeast(1L)
        val elapsed = (nowMs - prevMs).coerceIn(0L, totalSpan)
        val fraction = elapsed.toFloat() / totalSpan.toFloat()

        val sourceClock = (selectedDay?.timeFor(nextType) ?: "").split(":")
        val minutes = sourceClock.getOrNull(0)?.toIntOrNull()?.let { it * 60 + (sourceClock.getOrNull(1)?.toIntOrNull() ?: 0) }
        val adjusted = minutes?.let { Math.floorMod(it + s.offsetForPrayer(nextType), 1440) }
        val timeFmt = adjusted?.let { String.format(Locale.US, "%02d:%02d", it / 60, it % 60) } ?: "--:--"
        _countdown.value = NextPrayerCountdown(
            nextPrayer = nextType,
            nextPrayerTime = timeFmt,
            remainingFormatted = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs),
            progressFraction = fraction
        )
    }

    @SuppressLint("MissingPermission")
    fun detectLocationAndRefresh(context: Context) {
        viewModelScope.launch {
            val client = LocationServices.getFusedLocationProviderClient(context)
            client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        viewModelScope.launch {
                            val resolvedName = withContext(Dispatchers.IO) {
                                runCatching {
                                    @Suppress("DEPRECATION")
                                    val geocoder = Geocoder(context, Locale("ar"))
                                    @Suppress("DEPRECATION")
                                    geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                                        ?.firstOrNull()
                                        ?.let { it.locality ?: it.subAdminArea ?: it.adminArea }
                                }.getOrNull()
                            } ?: "موقعي الحالي"
                            app.preferencesRepo.updateLocation(
                                cityName = resolvedName,
                                cityEn = resolvedName,
                                countryEn = "",
                                lat = loc.latitude,
                                lon = loc.longitude,
                                useAuto = true
                            )
                        }
                    }
                }
        }
    }

    fun selectCityPreset(preset: CityPreset) {
        viewModelScope.launch {
            app.preferencesRepo.updateLocation(
                cityName = preset.nameAr,
                cityEn = preset.cityEn,
                countryEn = preset.countryEn,
                lat = preset.latitude,
                lon = preset.longitude,
                useAuto = false,
                methodId = preset.defaultMethodId
            )
        }
    }

    fun resumeLastAudio() {
        val s = settings.value
        val matchedReciter = _recitersPreview.value.firstOrNull { it.id == s.lastReciterId }
        val reciter = matchedReciter ?: ReciterItem(
            id = s.lastReciterId,
            name = s.lastReciterName,
            letter = s.lastReciterName.take(1),
            moshafList = listOf(
                MoshafEdition(
                    id = s.lastMoshafId,
                    name = s.lastMoshafName,
                    serverUrl = s.lastServerUrl,
                    surahTotal = 114,
                    availableSurahs = (1..114).toList()
                )
            )
        )
        val moshaf = reciter.moshafList.firstOrNull { it.id == s.lastMoshafId } ?: reciter.moshafList.first()
        app.audioManager.playSurah(reciter, moshaf, s.lastSurahNumber, s.lastPositionMs)
    }

    fun updateGlobalSearch(query: String, category: GlobalSearchCategory = _globalSearchCategory.value) {
        _globalSearchQuery.value = query
        _globalSearchCategory.value = category
        val q = query.trim()
        if (q.isEmpty()) {
            _globalSearchResults.value = emptyList()
            return
        }

        viewModelScope.launch {
            _isSearching.value = true
            val list = mutableListOf<GlobalSearchResult>()

            if (category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.SURAHS) {
                QuranMetadata.surahs.filter {
                    it.arabicName.contains(q) || it.englishName.contains(q, ignoreCase = true) || it.number.toString() == q
                }.take(10).forEach { s ->
                    list.add(
                        GlobalSearchResult(
                            id = "surah_${s.number}",
                            title = "سورة ${s.arabicName}",
                            subtitle = "${if (s.isMakki) "مكية" else "مدنية"} • ${s.ayahCount} آية",
                            category = GlobalSearchCategory.SURAHS,
                            routeAction = "quran_reader:${s.number}:1"
                        )
                    )
                }
            }

            if (category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.RECITERS) {
                _recitersPreview.value.filter { it.name.contains(q, ignoreCase = true) }.take(10).forEach { r ->
                    list.add(
                        GlobalSearchResult(
                            id = "reciter_${r.id}",
                            title = r.name,
                            subtitle = "${r.moshafList.size} رواية صوتية",
                            category = GlobalSearchCategory.RECITERS,
                            routeAction = "reciter_detail:${r.id}"
                        )
                    )
                }
            }

            if (category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.AZKAR) {
                AzkarData.allItems.filter {
                    it.text.contains(q) || it.category.title.contains(q) || it.reference.contains(q)
                }.take(8).forEach { z ->
                    list.add(
                        GlobalSearchResult(
                            id = "zikr_${z.id}",
                            title = z.category.title,
                            subtitle = z.text.take(65) + "...",
                            category = GlobalSearchCategory.AZKAR,
                            routeAction = "azkar:${z.category.key}"
                        )
                    )
                }
            }

            if (category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.RADIOS) {
                _radiosPreview.value.filter { it.name.contains(q, ignoreCase = true) }.take(6).forEach { st ->
                    list.add(
                        GlobalSearchResult(
                            id = "radio_${st.id}",
                            title = st.name,
                            subtitle = "إذاعة مباشرة",
                            category = GlobalSearchCategory.RADIOS,
                            routeAction = "radio:${st.id}"
                        )
                    )
                }
            }

            if (category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.SETTINGS) {
                val settingItems = listOf(
                    "الوضع الداكن والفاتح والمظهر" to "settings",
                    "أصوات الأذان والإشعارات" to "settings",
                    "الخطوط وحجم القراءة" to "settings",
                    "إدارة التحميلات والتخزين" to "downloads",
                    "اتجاه القبلة والبوصلة" to "qibla",
                    "المسبحة الإلكترونية" to "tasbih"
                )
                settingItems.filter { it.first.contains(q) }.forEachIndexed { idx, pair ->
                    list.add(
                        GlobalSearchResult(
                            id = "setting_$idx",
                            title = pair.first,
                            subtitle = "انتقال سريع",
                            category = GlobalSearchCategory.SETTINGS,
                            routeAction = pair.second
                        )
                    )
                }
            }

            if ((category == GlobalSearchCategory.ALL || category == GlobalSearchCategory.AYAHS) && q.length >= 3) {
                val ayahs = app.quranRepo.searchAyahs(q)
                ayahs.take(10).forEach { a ->
                    val sName = QuranMetadata.getSurah(a.surahNumber).arabicName
                    list.add(
                        GlobalSearchResult(
                            id = "ayah_${a.globalNumber}",
                            title = "سورة $sName • آية ${a.numberInSurah}",
                            subtitle = a.uthmaniText.take(70),
                            category = GlobalSearchCategory.AYAHS,
                            routeAction = "quran_reader:${a.surahNumber}:${a.numberInSurah}"
                        )
                    )
                }
            }

            _globalSearchResults.value = list
            _isSearching.value = false
        }
    }

    fun getGreetingForCurrentHour(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 4..11 -> "صباح الخير والنور والبركة"
            in 12..15 -> "طاب يومك بذكر الله"
            in 16..18 -> "مساء الطمأنينة والسكينة"
            else -> "أمسينا وأمسى الملك لله"
        }
    }

    fun getDailyAyah(): Triple<String, String, Int> {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return QuranMetadata.dailyAyahs[dayOfYear % QuranMetadata.dailyAyahs.size]
    }

    fun getDailyZikr(): com.example.data.model.ZikrItem {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return AzkarData.allItems[dayOfYear % AzkarData.allItems.size]
    }

    class Factory(private val app: AnisApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MainViewModel(app) as T
    }
}
