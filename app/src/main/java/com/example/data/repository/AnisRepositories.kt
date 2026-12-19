package com.example.data.repository

import com.example.R

import android.content.Context
import com.example.data.local.AnisDatabase
import com.example.data.local.CachedJsonEntity
import com.example.data.local.CachedSurahEntity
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
import com.example.data.model.AyahItem
import com.example.data.model.AyahTiming
import com.example.data.model.MoshafEdition
import com.example.data.model.PrayerTimesDay
import com.example.data.model.PrayerType
import com.example.data.model.RadioStation
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import com.example.data.remote.ConnectivityObserver
import com.example.data.remote.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class QuranRepository(
    private val db: AnisDatabase,
    private val network: NetworkModule,
    private val connectivity: ConnectivityObserver
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getSurahAyahs(surahNumber: Int): UiState<List<AyahItem>> = withContext(Dispatchers.IO) {
        val cached = db.cacheDao().getCachedSurah(surahNumber)
        if (cached != null) {
            val parsed = runCatching { json.decodeFromString<List<AyahItem>>(cached.ayahsJson) }.getOrNull()
            if (!parsed.isNullOrEmpty()) {
                return@withContext UiState.Success(parsed)
            }
        }

        if (!connectivity.isCurrentlyOnline()) {
            val fallback = offlineStarterSurah(surahNumber)
            if (fallback != null) return@withContext UiState.Success(fallback)
            return@withContext UiState.Error(
                message = "لا يوجد اتصال بالإنترنت لعرض السورة حالياً. يمكنك قراءة السور المحفوظة مسبقاً.",
                isOffline = true,
                messageRes = R.string.err_surah_offline
            )
        }

        return@withContext try {
            val response = network.alQuranCloudApi.getSurahEditions(surahNumber)
            val uthmani = response.data.getOrNull(0)?.ayahs.orEmpty()
            val tafsir = response.data.getOrNull(1)?.ayahs.orEmpty()
            val translation = response.data.getOrNull(2)?.ayahs.orEmpty()

            if (uthmani.isEmpty()) {
                UiState.Error("تعذر تحميل نص السورة من الخادم.", messageRes = R.string.err_surah_load_failed)
            } else {
                val items = uthmani.mapIndexed { idx, ayah ->
                    AyahItem(
                        globalNumber = ayah.number,
                        surahNumber = surahNumber,
                        numberInSurah = ayah.numberInSurah,
                        uthmaniText = ayah.text,
                        tafsirText = tafsir.getOrNull(idx)?.text.orEmpty(),
                        translationText = translation.getOrNull(idx)?.text.orEmpty(),
                        juz = ayah.juz,
                        page = ayah.page,
                        hizbQuarter = ayah.hizbQuarter,
                        sajda = ayah.sajda != null && ayah.sajda != false
                    )
                }
                db.cacheDao().upsertSurah(
                    CachedSurahEntity(
                        surahNumber = surahNumber,
                        ayahsJson = json.encodeToString(items),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                UiState.Success(items)
            }
        } catch (e: Exception) {
            val fallback = offlineStarterSurah(surahNumber)
            if (fallback != null) {
                UiState.Success(fallback)
            } else {
                UiState.Error("حدث خطأ أثناء تحميل السورة: ${e.localizedMessage ?: "يرجى المحاولة لاحقاً"}", messageRes = R.string.err_surah_load_error, messageArgs = listOf(e.localizedMessage ?: ""))
            }
        }
    }

    suspend fun searchAyahs(query: String): List<AyahItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()
        if (!connectivity.isCurrentlyOnline()) return@withContext emptyList()
        return@withContext try {
            val res = network.alQuranCloudApi.searchQuran(trimmed)
            res.data?.matches.orEmpty().take(30).map { match ->
                AyahItem(
                    globalNumber = match.number,
                    surahNumber = match.surah?.number ?: 1,
                    numberInSurah = match.numberInSurah,
                    uthmaniText = match.text
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun offlineStarterSurah(surahNumber: Int): List<AyahItem>? {
        return when (surahNumber) {
            1 -> listOf(
                AyahItem(1, 1, 1, "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ", "ابتداءً باسم الله الرحمن الرحيم متبركاً به.", "In the name of Allah, the Entirely Merciful, the Especially Merciful.", 1, 1, 1, false),
                AyahItem(2, 1, 2, "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", "الثناء الكامل لله وحده مالك جميع الخلائق ومربيهم.", "All praise is due to Allah, Lord of the worlds.", 1, 1, 1, false),
                AyahItem(3, 1, 3, "الرَّحْمَٰنِ الرَّحِيمِ", "ذي الرحمة الواسعة التي وسعت كل شيء.", "The Entirely Merciful, the Especially Merciful.", 1, 1, 1, false),
                AyahItem(4, 1, 4, "مَالِكِ يَوْمِ الدِّينِ", "المتصرف وحده في يوم الجزاء والحساب.", "Sovereign of the Day of Recompense.", 1, 1, 1, false),
                AyahItem(5, 1, 5, "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "نخصك وحدك بالعبادة ونطلب منك العون في كل أمر.", "It is You we worship and You we ask for help.", 1, 1, 1, false),
                AyahItem(6, 1, 6, "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ", "دلّنا وأرشدنا وثبّتنا على الطريق الواضح الموصل إليك.", "Guide us to the straight path.", 1, 1, 1, false),
                AyahItem(7, 1, 7, "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ", "طريق المنعم عليهم من النبيين والصديقين والشهداء والصالحين.", "The path of those upon whom You have bestowed favor.", 1, 1, 1, false)
            )
            112 -> listOf(
                AyahItem(6222, 112, 1, "قُلْ هُوَ اللَّهُ أَحَدٌ", "قل أيها الرسول: هو الله الواحد الأحد المتفرد بالكمال.", "Say, 'He is Allah, [who is] One.'", 30, 604, 240, false),
                AyahItem(6223, 112, 2, "اللَّهُ الصَّمَدُ", "السيد المقصود في جميع الحوائج.", "Allah, the Eternal Refuge.", 30, 604, 240, false),
                AyahItem(6224, 112, 3, "لَمْ يَلِدْ وَلَمْ يُولَدْ", "لم يتخذ ولداً ولم يولد من أحد.", "He neither begets nor is born.", 30, 604, 240, false),
                AyahItem(6225, 112, 4, "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ", "وليس له مثيل ولا نظير ولا شبيه.", "Nor is there to Him any equivalent.", 30, 604, 240, false)
            )
            else -> null
        }
    }
}

class RecitersRepository(
    private val db: AnisDatabase,
    private val network: NetworkModule,
    private val connectivity: ConnectivityObserver
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getReciters(forceRefresh: Boolean = false): UiState<List<ReciterItem>> = withContext(Dispatchers.IO) {
        val cached = db.cacheDao().getCachedJson("reciters_ar")
        val isFresh = cached != null && (System.currentTimeMillis() - cached.updatedAt < 12 * 60 * 60 * 1000L)
        if (!forceRefresh && cached != null && (isFresh || !connectivity.isCurrentlyOnline())) {
            val list = runCatching { json.decodeFromString<List<ReciterItem>>(cached.json) }.getOrNull()
            if (!list.isNullOrEmpty()) return@withContext UiState.Success(list)
        }

        if (!connectivity.isCurrentlyOnline()) {
            val fallbackList = cached?.let { runCatching { json.decodeFromString<List<ReciterItem>>(it.json) }.getOrNull() }
            if (!fallbackList.isNullOrEmpty()) return@withContext UiState.Success(fallbackList)
            return@withContext UiState.Error("تعذر جلب قائمة القرّاء بدون اتصال بالإنترنت.", isOffline = true, messageRes = R.string.err_reciters_offline)
        }

        return@withContext try {
            // Try MP3Quran v4 first, fallback gracefully to v3 which provides complete moshaf & surah_list
            val v4Result = runCatching { network.mp3QuranV4Api.getReciters("ar") }.getOrNull()
            val mapped: List<ReciterItem> = if (v4Result?.data != null && v4Result.data.any { !it.moshaf.isNullOrEmpty() || !it.recitations.isNullOrEmpty() }) {
                v4Result.data.mapNotNull { dto ->
                    val moshafs = when {
                        !dto.moshaf.isNullOrEmpty() -> dto.moshaf.map { m ->
                            MoshafEdition(
                                id = m.id,
                                name = m.name,
                                serverUrl = m.server,
                                surahTotal = m.surahTotal,
                                availableSurahs = parseSurahList(m.surahList, m.surahTotal)
                            )
                        }
                        !dto.recitations.isNullOrEmpty() -> dto.recitations.map { r ->
                            val url = r.serverUpper ?: r.server ?: ""
                            val total = r.surahsTotal ?: 114
                            MoshafEdition(
                                id = r.id,
                                name = r.name,
                                serverUrl = url,
                                surahTotal = total,
                                availableSurahs = (1..total.coerceIn(1, 114)).toList()
                            )
                        }
                        else -> emptyList()
                    }.filter { it.serverUrl.isNotBlank() }

                    if (moshafs.isEmpty()) null
                    else ReciterItem(
                        id = dto.id,
                        name = dto.name,
                        letter = dto.letter ?: dto.name.take(1),
                        moshafList = moshafs
                    )
                }
            } else {
                val v3 = network.mp3QuranV3Api.getReciters("ar")
                v3.reciters.mapNotNull { dto ->
                    val moshafs = dto.moshaf.mapNotNull { m ->
                        if (m.server.isBlank()) null
                        else MoshafEdition(
                            id = m.id,
                            name = m.name,
                            serverUrl = m.server,
                            surahTotal = m.surahTotal,
                            availableSurahs = parseSurahList(m.surahList, m.surahTotal)
                        )
                    }
                    if (moshafs.isEmpty()) null
                    else ReciterItem(
                        id = dto.id,
                        name = dto.name,
                        letter = dto.letter ?: dto.name.take(1),
                        moshafList = moshafs
                    )
                }
            }

            if (mapped.isEmpty()) {
                UiState.Error("لم يتم العثور على قرّاء من الخادم.", messageRes = R.string.err_reciters_none)
            } else {
                db.cacheDao().upsertJson(
                    CachedJsonEntity(
                        key = "reciters_ar",
                        json = json.encodeToString(mapped),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                UiState.Success(mapped)
            }
        } catch (e: Exception) {
            val cachedList = cached?.let { runCatching { json.decodeFromString<List<ReciterItem>>(it.json) }.getOrNull() }
            if (!cachedList.isNullOrEmpty()) UiState.Success(cachedList)
            else UiState.Error("تعذر الاتصال بخدمة القرّاء: ${e.localizedMessage ?: "خطأ في الشبكة"}", messageRes = R.string.err_reciters_failed, messageArgs = listOf(e.localizedMessage ?: ""))
        }
    }

    suspend fun getRadios(forceRefresh: Boolean = false): UiState<List<RadioStation>> = withContext(Dispatchers.IO) {
        val cached = db.cacheDao().getCachedJson("radios_ar")
        val isFresh = cached != null && (System.currentTimeMillis() - cached.updatedAt < 6 * 60 * 60 * 1000L)
        if (!forceRefresh && cached != null && (isFresh || !connectivity.isCurrentlyOnline())) {
            val list = runCatching { json.decodeFromString<List<RadioStation>>(cached.json) }.getOrNull()
            if (!list.isNullOrEmpty()) return@withContext UiState.Success(list)
        }

        if (!connectivity.isCurrentlyOnline()) {
            val cachedList = cached?.let { runCatching { json.decodeFromString<List<RadioStation>>(it.json) }.getOrNull() }
            if (!cachedList.isNullOrEmpty()) return@withContext UiState.Success(cachedList)
            return@withContext UiState.Error("الإذاعات المباشرة تتطلب اتصالاً بالإنترنت.", isOffline = true, messageRes = R.string.err_radio_offline)
        }

        return@withContext try {
            val v4 = runCatching { network.mp3QuranV4Api.getRadios("ar") }.getOrNull()
            val dtos = if (!v4?.data.isNullOrEmpty()) v4?.data.orEmpty() else network.mp3QuranV3Api.getRadios("ar").radios
            val stations = dtos.mapNotNull { dto ->
                val url = dto.url ?: dto.urlUpper
                if (url.isNullOrBlank()) null
                else RadioStation(
                    id = dto.id,
                    name = dto.name,
                    // Keep the provider's own scheme: forcing https breaks stations that only serve http.
                    streamUrl = url,
                    imageUrl = dto.img?.takeIf { it.isNotBlank() }
                )
            }
            if (stations.isEmpty()) {
                UiState.Error("لا توجد إذاعات متاحة حالياً.", messageRes = R.string.err_radio_none)
            } else {
                db.cacheDao().upsertJson(
                    CachedJsonEntity(
                        key = "radios_ar",
                        json = json.encodeToString(stations),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                UiState.Success(stations)
            }
        } catch (e: Exception) {
            val cachedList = cached?.let { runCatching { json.decodeFromString<List<RadioStation>>(it.json) }.getOrNull() }
            if (!cachedList.isNullOrEmpty()) UiState.Success(cachedList)
            else UiState.Error("تعذر تحميل قائمة الإذاعات: ${e.localizedMessage ?: "خطأ في الشبكة"}", messageRes = R.string.err_radio_failed, messageArgs = listOf(e.localizedMessage ?: ""))
        }
    }

    suspend fun getAyatTimings(surah: Int, moshafId: Int): List<AyahTiming> = withContext(Dispatchers.IO) {
        val cacheKey = "timing_${surah}_${moshafId}"
        val cached = db.cacheDao().getCachedJson(cacheKey)
        if (cached != null) {
            val list = runCatching { json.decodeFromString<List<AyahTiming>>(cached.json) }.getOrNull()
            if (!list.isNullOrEmpty()) return@withContext list
        }
        if (!connectivity.isCurrentlyOnline()) return@withContext emptyList()
        return@withContext try {
            val dtos = network.mp3QuranV3Api.getAyatTiming(surah = surah, readId = moshafId)
            val timings = dtos.filter { it.ayah > 0 && it.endTime > it.startTime }.map {
                AyahTiming(
                    ayah = it.ayah,
                    startTimeMs = it.startTime,
                    endTimeMs = it.endTime
                )
            }
            if (timings.isNotEmpty()) {
                db.cacheDao().upsertJson(
                    CachedJsonEntity(
                        key = cacheKey,
                        json = json.encodeToString(timings),
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            timings
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseSurahList(raw: String, fallbackTotal: Int): List<Int> {
        val parsed = raw.split(",").mapNotNull { it.trim().toIntOrNull() }.filter { it in 1..114 }
        return if (parsed.isNotEmpty()) parsed else (1..fallbackTotal.coerceIn(1, 114)).toList()
    }
}

class PrayerRepository(
    private val db: AnisDatabase,
    private val network: NetworkModule,
    private val connectivity: ConnectivityObserver
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getPrayerTimes(
        cityName: String,
        cityEn: String,
        countryEn: String,
        latitude: Double,
        longitude: Double,
        useCoords: Boolean,
        methodId: Int,
        school: Int,
        dateKey: String? = null,
        fallbackToLatest: Boolean = dateKey == null
    ): UiState<PrayerTimesDay> = withContext(Dispatchers.IO) {
        val todayKey = dateKey ?: SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
        val locationKey = if (useCoords) "gps_${latitude}_${longitude}" else "city_${cityEn}_${countryEn}"
        val cacheKey = "prayer_offset_${todayKey}_${locationKey}_${methodId}_${school}"
        val cached = db.cacheDao().getCachedJson(cacheKey)

        if (cached != null && cached.key == cacheKey) {
            val parsed = runCatching { json.decodeFromString<PrayerTimesDay>(cached.json) }.getOrNull()
            if (parsed != null) return@withContext UiState.Success(parsed)
        }

        if (!connectivity.isCurrentlyOnline()) {
            val latest = (if (fallbackToLatest) db.cacheDao().getCachedJson("prayer_latest") else null)?.let {
                runCatching { json.decodeFromString<PrayerTimesDay>(it.json) }.getOrNull()?.takeIf { day ->
                    day.dateKey == todayKey && day.city == cityName && day.country == countryEn &&
                        day.methodId == methodId &&
                        (!useCoords || (kotlin.math.abs(day.latitude - latitude) < .02 && kotlin.math.abs(day.longitude - longitude) < .02))
                }
            }
            if (latest != null) return@withContext UiState.Success(latest)
            val stale = (if (fallbackToLatest) db.cacheDao().getCachedJson("prayer_latest") else null)?.let {
                runCatching { json.decodeFromString<PrayerTimesDay>(it.json) }.getOrNull()
            }
            return@withContext if (stale != null) {
                UiState.Error("المواقيت المعروضة محفوظة من يوم سابق (${stale.dateKey}). اتصل بالإنترنت لتحديث مواقيت اليوم.", isOffline = true, messageRes = R.string.err_prayer_stale, messageArgs = listOf(stale.dateKey))
            } else {
                UiState.Error("لا يوجد اتصال بالإنترنت لجلب مواقيت الصلاة.", isOffline = true, messageRes = R.string.err_prayer_offline)
            }
        }

        return@withContext try {
            val response = if (useCoords) {
                network.alAdhanApi.getTimingsByCoords(todayKey, latitude, longitude, methodId, school)
            } else {
                network.alAdhanApi.getTimingsByCity(todayKey, cityEn, countryEn, methodId, school)
            }
            val data = response.data
            val t = data?.timings
            val d = data?.date
            if (t == null || d == null || d.gregorian?.date != todayKey) {
                UiState.Error("بيانات مواقيت الصلاة غير مكتملة.", messageRes = R.string.err_prayer_incomplete)
            } else {
                val hijri = d.hijri
                val day = PrayerTimesDay(
                    dateKey = todayKey,
                    city = cityName,
                    country = countryEn,
                    latitude = data.meta?.latitude ?: latitude,
                    longitude = data.meta?.longitude ?: longitude,
                    hijriReadable = "${hijri?.day.orEmpty()} ${hijri?.month?.ar.orEmpty()} ${hijri?.year.orEmpty()} هـ",
                    hijriDay = hijri?.day.orEmpty(),
                    hijriMonthAr = hijri?.month?.ar.orEmpty(),
                    hijriYear = hijri?.year.orEmpty(),
                    hijriWeekdayAr = hijri?.weekday?.ar.orEmpty(),
                    gregorianReadable = d.readable,
                    fajr = cleanTime(t.fajr),
                    sunrise = cleanTime(t.sunrise),
                    dhuhr = cleanTime(t.dhuhr),
                    asr = cleanTime(t.asr),
                    maghrib = cleanTime(t.maghrib),
                    isha = cleanTime(t.isha),
                    methodId = data.meta?.method?.id ?: methodId,
                    methodName = data.meta?.method?.name.orEmpty(),
                    timeZoneId = data.meta?.timezone?.takeIf { it.isNotBlank() },
                    absolutePrayerTimesMs = mapOf(
                        PrayerType.FAJR.key to t.fajr, PrayerType.SUNRISE.key to t.sunrise,
                        PrayerType.DHUHR.key to t.dhuhr, PrayerType.ASR.key to t.asr,
                        PrayerType.MAGHRIB.key to t.maghrib, PrayerType.ISHA.key to t.isha
                    ).mapNotNull { (key, value) -> parsePrayerInstant(value)?.let { key to it } }.toMap()
                )
                val encoded = json.encodeToString(day)
                db.cacheDao().upsertJson(CachedJsonEntity(cacheKey, encoded, System.currentTimeMillis()))
                if (fallbackToLatest) db.cacheDao().upsertJson(CachedJsonEntity("prayer_latest", encoded, System.currentTimeMillis()))
                UiState.Success(day)
            }
        } catch (e: Exception) {
            val latest = (if (fallbackToLatest) db.cacheDao().getCachedJson("prayer_latest") else null)?.let {
                runCatching { json.decodeFromString<PrayerTimesDay>(it.json) }.getOrNull()?.takeIf { day ->
                    day.dateKey == todayKey && day.city == cityName && day.country == countryEn &&
                        day.methodId == methodId &&
                        (!useCoords || (kotlin.math.abs(day.latitude - latitude) < .02 && kotlin.math.abs(day.longitude - longitude) < .02))
                }
            }
            if (latest != null) UiState.Success(latest)
            else UiState.Error("تعذر تحديث المواقيت: ${e.localizedMessage ?: "خطأ في الشبكة"}", messageRes = R.string.err_prayer_failed, messageArgs = listOf(e.localizedMessage ?: ""))
        }
    }

    private fun cleanTime(raw: String): String = raw.substringAfter('T', raw).substringBefore(' ').take(5).trim()

    private fun parsePrayerInstant(raw: String): Long? {
        if (!Regex("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}([+-]\\d{2}:\\d{2}|Z)$").matches(raw)) return null
        return runCatching { SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).apply {
            isLenient = false
        }.parse(raw)?.time }.getOrNull()
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val kaabaLat = Math.toRadians(21.422487)
        val kaabaLon = Math.toRadians(39.826206)
        val userLat = Math.toRadians(latitude)
        val userLon = Math.toRadians(longitude)
        val deltaLon = kaabaLon - userLon
        val y = sin(deltaLon) * cos(kaabaLat)
        val x = cos(userLat) * sin(kaabaLat) - sin(userLat) * cos(kaabaLat) * cos(deltaLon)
        val bearing = Math.toDegrees(atan2(y, x))
        return (bearing + 360.0) % 360.0
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(21.422487 - latitude)
        val dLon = Math.toRadians(39.826206 - longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(21.422487)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}

class LibraryRepository(private val db: AnisDatabase) {
    private val favDao = db.favoritesDao()
    private val dlDao = db.downloadDao()
    private val extrasDao = db.libraryExtrasDao()

    val favoriteReciters: Flow<List<FavoriteReciterEntity>> = favDao.observeFavoriteReciters()
    val favoriteSurahs: Flow<List<FavoriteSurahEntity>> = favDao.observeFavoriteSurahs()
    val savedAyahs: Flow<List<SavedAyahEntity>> = favDao.observeSavedAyahs()
    val favoriteAzkar: Flow<List<FavoriteZikrEntity>> = favDao.observeFavoriteAzkar()
    val favoriteRadios: Flow<List<FavoriteRadioEntity>> = favDao.observeFavoriteRadios()
    val downloads: Flow<List<DownloadEntity>> = dlDao.observeDownloads()
    val tasbihLogs: Flow<List<TasbihLogEntity>> = extrasDao.observeTasbihLogs()
    val playlists: Flow<List<PlaylistEntity>> = extrasDao.observePlaylists()
    val allPlaylistTracks: Flow<List<PlaylistTrackEntity>> = extrasDao.observeAllPlaylistTracks()
    val recentActivities: Flow<List<RecentActivityEntity>> = extrasDao.observeRecentActivities()

    suspend fun toggleFavoriteReciter(reciter: ReciterItem, isFav: Boolean) {
        if (isFav) favDao.removeFavoriteReciter(reciter.id)
        else favDao.addFavoriteReciter(
            FavoriteReciterEntity(
                reciterId = reciter.id,
                name = reciter.name,
                letter = reciter.letter,
                moshafCount = reciter.moshafList.size
            )
        )
    }

    suspend fun toggleFavoriteSurah(surahNumber: Int, isFav: Boolean) {
        if (isFav) favDao.removeFavoriteSurah(surahNumber)
        else favDao.addFavoriteSurah(
            FavoriteSurahEntity(
                surahNumber = surahNumber,
                arabicName = QuranMetadata.getSurah(surahNumber).arabicName
            )
        )
    }

    suspend fun saveAyah(
        surahNumber: Int,
        numberInSurah: Int,
        text: String,
        isFavorite: Boolean,
        isBookmark: Boolean
    ) {
        val key = "${surahNumber}_${numberInSurah}"
        if (!isFavorite && !isBookmark) {
            favDao.deleteSavedAyah(key)
        } else {
            favDao.upsertSavedAyah(
                SavedAyahEntity(
                    key = key,
                    surahNumber = surahNumber,
                    surahName = QuranMetadata.getSurah(surahNumber).arabicName,
                    numberInSurah = numberInSurah,
                    text = text,
                    isFavorite = isFavorite,
                    isBookmark = isBookmark
                )
            )
        }
    }

    suspend fun toggleFavoriteZikr(id: String, categoryKey: String, text: String, reference: String, isFav: Boolean) {
        if (isFav) favDao.removeFavoriteZikr(id)
        else favDao.addFavoriteZikr(FavoriteZikrEntity(id, categoryKey, text, reference))
    }

    suspend fun toggleFavoriteRadio(station: RadioStation, isFav: Boolean) {
        if (isFav) favDao.removeFavoriteRadio(station.id)
        else favDao.addFavoriteRadio(FavoriteRadioEntity(station.id, station.name, station.streamUrl))
    }

    suspend fun addTasbihLog(zikrText: String, count: Int, target: Int) {
        if (count > 0) extrasDao.insertTasbihLog(TasbihLogEntity(zikrText = zikrText, count = count, target = target))
    }

    suspend fun createPlaylist(name: String): Long {
        return extrasDao.insertPlaylist(PlaylistEntity(name = name))
    }

    suspend fun deletePlaylist(id: Long) = extrasDao.deletePlaylist(id)

    suspend fun addTrackToPlaylist(
        playlistId: Long,
        reciterId: Int,
        reciterName: String,
        moshafId: Int,
        moshafName: String,
        surahNumber: Int,
        audioUrl: String
    ) {
        extrasDao.insertPlaylistTrack(
            PlaylistTrackEntity(
                playlistId = playlistId,
                reciterId = reciterId,
                reciterName = reciterName,
                moshafId = moshafId,
                moshafName = moshafName,
                surahNumber = surahNumber,
                surahName = QuranMetadata.getSurah(surahNumber).arabicName,
                audioUrl = audioUrl
            )
        )
    }

    suspend fun removeTrackFromPlaylist(trackId: Long) = extrasDao.deletePlaylistTrack(trackId)

    suspend fun logActivity(title: String, subtitle: String, type: String) {
        extrasDao.insertActivity(RecentActivityEntity(title = title, subtitle = subtitle, type = type))
    }

    suspend fun clearCaches() {
        db.cacheDao().clearSurahCache()
        db.cacheDao().clearJsonCache()
    }
}
