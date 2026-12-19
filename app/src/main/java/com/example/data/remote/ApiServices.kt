package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// ==================== MP3QURAN API (v3 & v4) ====================

interface Mp3QuranV4ApiService {
    @GET("reciters")
    suspend fun getReciters(@Query("locale") locale: String = "ar"): Mp3QuranV4RecitersResponse

    @GET("radios")
    suspend fun getRadios(@Query("locale") locale: String = "ar"): Mp3QuranV4RadiosResponse
}

interface Mp3QuranV3ApiService {
    @GET("reciters")
    suspend fun getReciters(@Query("language") language: String = "ar"): Mp3QuranV3RecitersResponse

    @GET("radios")
    suspend fun getRadios(@Query("language") language: String = "ar"): Mp3QuranV3RadiosResponse

    @GET("ayat_timing")
    suspend fun getAyatTiming(
        @Query("surah") surah: Int,
        @Query("read") readId: Int
    ): List<AyatTimingDto>
}

data class Mp3QuranV4RecitersResponse(
    val data: List<V4ReciterDto>? = null
)

data class V4ReciterDto(
    val id: Int = 0,
    val code: String? = null,
    val name: String = "",
    val letter: String? = null,
    val recitations: List<V4RecitationDto>? = null,
    val moshaf: List<V3MoshafDto>? = null
)

data class V4RecitationDto(
    val id: Int = 0,
    val code: String? = null,
    val name: String = "",
    @Json(name = "surahs_total") val surahsTotal: Int? = null,
    @Json(name = "Server") val serverUpper: String? = null,
    val server: String? = null
)

data class Mp3QuranV4RadiosResponse(
    val data: List<RadioDto>? = null
)

data class Mp3QuranV3RecitersResponse(
    val reciters: List<V3ReciterDto> = emptyList()
)

data class V3ReciterDto(
    val id: Int = 0,
    val name: String = "",
    val letter: String? = null,
    val moshaf: List<V3MoshafDto> = emptyList()
)

data class V3MoshafDto(
    val id: Int = 0,
    val name: String = "",
    val server: String = "",
    @Json(name = "surah_total") val surahTotal: Int = 0,
    @Json(name = "surah_list") val surahList: String = ""
)

data class Mp3QuranV3RadiosResponse(
    val radios: List<RadioDto> = emptyList()
)

data class RadioDto(
    val id: Int = 0,
    val name: String = "",
    val url: String? = null,
    @Json(name = "URL") val urlUpper: String? = null,
    val img: String? = null
)

data class AyatTimingDto(
    val ayah: Int = 0,
    @Json(name = "start_time") val startTime: Long = 0L,
    @Json(name = "end_time") val endTime: Long = 0L
)

// ==================== ALADHAN API v1 ====================

interface AlAdhanApiService {
    @GET("timings/{date}")
    suspend fun getTimingsByCoords(
        @Path("date") date: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int,
        @Query("school") school: Int = 0,
        @Query("iso8601") iso8601: Boolean = true
    ): AlAdhanTimingsResponse

    @GET("timingsByCity/{date}")
    suspend fun getTimingsByCity(
        @Path("date") date: String,
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int,
        @Query("school") school: Int = 0,
        @Query("iso8601") iso8601: Boolean = true
    ): AlAdhanTimingsResponse

    @GET("qibla/{latitude}/{longitude}")
    suspend fun getQibla(
        @Path("latitude") latitude: Double,
        @Path("longitude") longitude: Double
    ): AlAdhanQiblaResponse
}

data class AlAdhanTimingsResponse(
    val code: Int = 0,
    val status: String = "",
    val data: AlAdhanDataDto? = null
)

data class AlAdhanDataDto(
    val timings: AlAdhanTimingsDto? = null,
    val date: AlAdhanDateDto? = null,
    val meta: AlAdhanMetaDto? = null
)

data class AlAdhanTimingsDto(
    @Json(name = "Fajr") val fajr: String = "",
    @Json(name = "Sunrise") val sunrise: String = "",
    @Json(name = "Dhuhr") val dhuhr: String = "",
    @Json(name = "Asr") val asr: String = "",
    @Json(name = "Maghrib") val maghrib: String = "",
    @Json(name = "Isha") val isha: String = ""
)

data class AlAdhanDateDto(
    val readable: String = "",
    val gregorian: AlAdhanGregorianDto? = null,
    val hijri: AlAdhanHijriDto? = null
)

data class AlAdhanGregorianDto(
    val date: String = "",
    val day: String = "",
    val year: String = ""
)

data class AlAdhanHijriDto(
    val date: String = "",
    val day: String = "",
    val year: String = "",
    val weekday: AlAdhanLocalizedDto? = null,
    val month: AlAdhanHijriMonthDto? = null
)

data class AlAdhanLocalizedDto(
    val en: String = "",
    val ar: String = ""
)

data class AlAdhanHijriMonthDto(
    val number: Int = 1,
    val en: String = "",
    val ar: String = ""
)

data class AlAdhanMetaDto(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val timezone: String = "",
    val method: AlAdhanMethodDto? = null
)

data class AlAdhanMethodDto(
    val id: Int = 4,
    val name: String = ""
)

data class AlAdhanQiblaResponse(
    val code: Int = 0,
    val data: AlAdhanQiblaDataDto? = null
)

data class AlAdhanQiblaDataDto(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val direction: Double = 0.0
)

// ==================== ALQURAN CLOUD / ISLAMIC NETWORK API ====================

interface AlQuranCloudApiService {
    @GET("surah/{surah}/editions/{editions}")
    suspend fun getSurahEditions(
        @Path("surah") surah: Int,
        @Path("editions") editions: String = "quran-uthmani,ar.muyassar,en.sahih"
    ): AlQuranMultiEditionResponse

    @GET("search/{keyword}/{surah}/{edition}")
    suspend fun searchQuran(
        @Path("keyword") keyword: String,
        @Path("surah") surah: String = "all",
        @Path("edition") edition: String = "quran-uthmani"
    ): AlQuranSearchResponse
}

data class AlQuranMultiEditionResponse(
    val code: Int = 0,
    val status: String = "",
    val data: List<AlQuranSurahEditionDto> = emptyList()
)

data class AlQuranSurahEditionDto(
    val number: Int = 1,
    val name: String = "",
    val englishName: String = "",
    val numberOfAyahs: Int = 0,
    val ayahs: List<AlQuranAyahDto> = emptyList()
)

data class AlQuranAyahDto(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0,
    val juz: Int = 1,
    val page: Int = 1,
    val hizbQuarter: Int = 1,
    val sajda: Any? = null
)

data class AlQuranSearchResponse(
    val code: Int = 0,
    val data: AlQuranSearchDataDto? = null
)

data class AlQuranSearchDataDto(
    val count: Int = 0,
    val matches: List<AlQuranSearchMatchDto> = emptyList()
)

data class AlQuranSearchMatchDto(
    val number: Int = 0,
    val text: String = "",
    val numberInSurah: Int = 0,
    val surah: AlQuranMatchSurahDto? = null
)

data class AlQuranMatchSurahDto(
    val number: Int = 1,
    val name: String = ""
)
