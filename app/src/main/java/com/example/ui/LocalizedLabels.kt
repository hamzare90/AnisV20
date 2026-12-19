package com.example.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import com.example.data.model.PrayerTimesDay
import com.example.data.model.PrayerType
import com.example.data.model.UiState
import androidx.compose.ui.res.stringResource
import com.example.R
import com.example.ui.theme.AccentTheme
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode

/** True when the interface is running in Arabic. */
@Composable
fun isArabicUi(): Boolean =
    LocalConfiguration.current.locales.get(0)?.language?.let { it == "ar" } ?: true

@Composable
fun PrayerType.displayName(): String = if (isArabicUi()) arabicName else englishName

@Composable
fun com.example.audio.AmbientSoundId.displayTitle(): String = if (isArabicUi()) titleAr else titleEn

@Composable
fun com.example.audio.AmbientSoundId.displaySubtitle(): String = if (isArabicUi()) subtitleAr else subtitleEn

@Composable
fun com.example.audio.AmbientPreset.displayName(): String =
    if (!isArabicUi() && nameEn.isNotBlank()) nameEn else name

@Composable
fun com.example.audio.RepeatSetting.displayLabel(): String = if (isArabicUi()) label else labelEn

@Composable
fun ThemeMode.displayLabel(): String = if (isArabicUi()) label else englishLabel

@Composable
fun AccentTheme.displayLabel(): String = if (isArabicUi()) label else englishLabel

@Composable
fun ArabicFontChoice.displayLabel(): String =
    if (isArabicUi()) displayName.substringBefore(" (") else englishName

private val hijriMonthsEn = listOf(
    "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani", "Jumada al-Awwal", "Jumada al-Thani",
    "Rajab", "Sha'ban", "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
)

private val hijriMonthsAr = listOf(
    "محرم", "صفر", "ربيع الأول", "ربيع الآخر", "جمادى الأولى", "جمادى الآخرة",
    "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
)

/**
 * The Hijri line for the header. The API hands the month back as an Arabic name, so English is
 * built from the same numbers with the English month name rather than left in Arabic.
 */
@Composable
fun PrayerTimesDay.hijriLine(): String {
    if (isArabicUi()) return hijriReadable
    val monthIndex = hijriMonthsAr.indexOfFirst { hijriMonthAr.contains(it) }
    val month = if (monthIndex >= 0) hijriMonthsEn[monthIndex] else hijriMonthAr
    return listOf(hijriDay, month, hijriYear, "AH").filter { it.isNotBlank() }.joinToString(" ")
}

/** Error text for a failed load: the localized resource when the source supplied one. */
@Composable
fun errorText(error: UiState.Error): String =
    if (error.messageRes != 0) {
        stringResource(error.messageRes, *error.messageArgs.toTypedArray())
    } else {
        error.message
    }

/** The city to show: the Arabic name in Arabic, the English name when the interface is English. */
@Composable
fun cityLabel(cityName: String, cityEn: String): String =
    if (isArabicUi()) cityName else cityEn.ifBlank { cityName }
