package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class SurahInfo(
    val number: Int,
    val arabicName: String,
    val englishName: String,
    val ayahCount: Int,
    val isMakki: Boolean,
    val startPage: Int,
    val juz: Int
)

@Serializable
data class AyahItem(
    val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val uthmaniText: String,
    val tafsirText: String = "",
    val translationText: String = "",
    val juz: Int = 1,
    val page: Int = 1,
    val hizbQuarter: Int = 1,
    val sajda: Boolean = false
)

@Serializable
data class MoshafEdition(
    val id: Int,
    val name: String,
    val serverUrl: String,
    val surahTotal: Int,
    val availableSurahs: List<Int>
) {
    fun buildAudioUrl(surahNumber: Int): String {
        val base = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
        val padded = surahNumber.toString().padStart(3, '0')
        return "$base$padded.mp3"
    }
}

@Serializable
data class ReciterItem(
    val id: Int,
    val name: String,
    val letter: String,
    val bio: String = "",
    val imageUrl: String? = null,
    val moshafList: List<MoshafEdition>
)

@Serializable
data class RadioStation(
    val id: Int,
    val name: String,
    val streamUrl: String,
    val imageUrl: String? = null
)

@Serializable
data class AyahTiming(
    val ayah: Int,
    val startTimeMs: Long,
    val endTimeMs: Long
)

enum class PrayerType(
    val key: String,
    val arabicName: String,
    val isAdhanPrayer: Boolean,
    val englishName: String = arabicName
) {
    FAJR("fajr", "الفجر", true, "Fajr"),
    SUNRISE("sunrise", "الشروق", false, "Sunrise"),
    DHUHR("dhuhr", "الظهر", true, "Dhuhr"),
    ASR("asr", "العصر", true, "Asr"),
    MAGHRIB("maghrib", "المغرب", true, "Maghrib"),
    ISHA("isha", "العشاء", true, "Isha")
}

@Serializable
data class PrayerTimesDay(
    val dateKey: String,
    val city: String,
    val country: String,
    val latitude: Double,
    val longitude: Double,
    val hijriReadable: String,
    val hijriDay: String,
    val hijriMonthAr: String,
    val hijriYear: String,
    val hijriWeekdayAr: String,
    val gregorianReadable: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val methodId: Int,
    val methodName: String,
    val timeZoneId: String? = null,
    val absolutePrayerTimesMs: Map<String, Long> = emptyMap()
) {
    fun timeFor(type: PrayerType): String = when (type) {
        PrayerType.FAJR -> fajr
        PrayerType.SUNRISE -> sunrise
        PrayerType.DHUHR -> dhuhr
        PrayerType.ASR -> asr
        PrayerType.MAGHRIB -> maghrib
        PrayerType.ISHA -> isha
    }
}

enum class CalculationMethodOption(val id: Int, val arabicName: String) {
    UMM_AL_QURA(4, "أم القرى - مكة المكرمة"),
    MWL(3, "رابطة العالم الإسلامي"),
    EGYPT(5, "الهيئة المصرية العامة للمساحة"),
    ISNA(2, "الجمعية الإسلامية لأمريكا الشمالية (ISNA)"),
    KARACHI(1, "جامعة العلوم الإسلامية بكراتشي"),
    DIYANET(13, "رئاسة الشؤون الدينية التركية"),
    DUBAI(16, "دبي / الإمارات"),
    KUWAIT(9, "الكويت"),
    QATAR(10, "قطر")
}

@Serializable
data class CityPreset(
    val nameAr: String,
    val cityEn: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val defaultMethodId: Int
)

enum class ZikrCategory(val key: String, val title: String, val subtitle: String) {
    MORNING("morning", "أذكار الصباح", "تُقرأ بعد الفجر حتى الشروق"),
    EVENING("evening", "أذكار المساء", "تُقرأ بعد العصر حتى المغرب"),
    SLEEP("sleep", "أذكار النوم", "حصن المسلم قبل المنام"),
    WAKEUP("wakeup", "أذكار الاستيقاظ", "حمد الله عند الاستيقاظ"),
    AFTER_PRAYER("after_prayer", "أذكار بعد الصلاة", "التسبيح والدعاء بعد الفريضة"),
    ENTRY_EXIT("entry_exit", "الدخول والخروج", "أذكار المنزل والمسجد"),
    QURANIC_DUAS("quranic_duas", "أدعية قرآنية", "أدعية مباركة من كتاب الله"),
    PROPHETIC_DUAS("prophetic_duas", "أدعية نبوية", "جوامع الدعاء من السنة الصحيحة"),
    RUQYAH("ruqyah", "الرقية الشرعية", "آيات وأدعية الشفاء والحفظ")
}

@Serializable
data class ZikrItem(
    val id: String,
    val category: ZikrCategory,
    val text: String,
    val reference: String,
    val virtue: String,
    val repeatCount: Int
)

enum class DownloadStatus {
    QUEUED,
    DOWNLOADING,
    PAUSED,
    COMPLETED,
    FAILED
}

enum class AudioQualityOption(val key: String, val label: String) {
    HIGH("high", "جودة أصلية (عالية)"),
    STANDARD("standard", "جودة متوسطة (توفير المساحة)")
}

data class AdhanToneOption(
    val id: String,
    val title: String,
    val description: String,
    val baseFreqHz: Double,
    val patternType: String
)

enum class GlobalSearchCategory(val title: String) {
    ALL("الكل"),
    SURAHS("السور"),
    AYAHS("الآيات"),
    RECITERS("القرّاء"),
    AZKAR("الأذكار"),
    RADIOS("الإذاعات"),
    SETTINGS("الإعدادات")
}

data class GlobalSearchResult(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: GlobalSearchCategory,
    val routeAction: String
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(
        val message: String,
        val isOffline: Boolean = false,
        /** Resource id for the message; 0 means the raw [message] is the only text available. */
        val messageRes: Int = 0,
        val messageArgs: List<String> = emptyList()
    ) : UiState<Nothing>
}
