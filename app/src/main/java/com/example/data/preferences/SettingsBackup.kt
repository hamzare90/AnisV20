package com.example.data.preferences

import com.example.ui.theme.AccentTheme
import com.example.ui.theme.ArabicFontChoice
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/**
 * Plain-JSON export of the settings a person would miss after reinstalling. Only preferences are
 * written: no recitations, no downloaded adhan files, no Quran bookmarks.
 */
object SettingsBackup {

    private const val VERSION = 1

    fun toJson(settings: UserSettings): String = buildJsonObject {
        put("version", VERSION)
        put("themeMode", settings.themeMode.key)
        put("accentTheme", settings.accentTheme.key)
        put("uiFont", settings.uiFontChoice.key)
        put("quranFont", settings.quranFontChoice.key)
        put("fontScale", settings.fontScale)
        put("quranFontSizeSp", settings.quranFontSizeSp)
        put("cityName", settings.cityName)
        put("cityEn", settings.cityEn)
        put("countryEn", settings.countryEn)
        put("latitude", settings.latitude)
        put("longitude", settings.longitude)
        put("useAutoLocation", settings.useAutoLocation)
        put("calculationMethodId", settings.calculationMethodId)
        put("defaultAdhanToneId", settings.defaultAdhanToneId)
        put("wifiOnlyDownloads", settings.wifiOnlyDownloads)
    }.toString()

    /** Returns true when the file was readable and applied. Unknown keys are ignored. */
    suspend fun apply(repo: UserPreferencesRepository, raw: String): Boolean {
        val root = runCatching { Json.parseToJsonElement(raw).jsonObject }.getOrNull() ?: return false
        val current = repo.settingsFlow.first()

        root.string("themeMode")?.let { key ->
            ThemeMode.entries.firstOrNull { it.key == key }?.let { repo.updateThemeMode(it) }
        }
        root.string("accentTheme")?.let { key ->
            AccentTheme.entries.firstOrNull { it.key == key }?.let { repo.updateAccentTheme(it) }
        }
        root.string("uiFont")?.let { key ->
            ArabicFontChoice.entries.firstOrNull { it.key == key }?.let { repo.updateUiFont(it) }
        }
        root.string("quranFont")?.let { key ->
            ArabicFontChoice.entries.firstOrNull { it.key == key }?.let { repo.updateQuranFont(it) }
        }
        root.float("fontScale")?.let { repo.updateFontScale(it) }
        root.float("quranFontSizeSp")?.let { repo.updateQuranAppearance(fontSizeSp = it) }

        val city = root.string("cityName")
        if (city != null) {
            repo.updateLocation(
                cityName = city,
                cityEn = root.string("cityEn") ?: current.cityEn,
                countryEn = root.string("countryEn") ?: current.countryEn,
                lat = root.float("latitude")?.toDouble() ?: current.latitude,
                lon = root.float("longitude")?.toDouble() ?: current.longitude,
                useAuto = root.boolean("useAutoLocation") ?: current.useAutoLocation,
                methodId = root.int("calculationMethodId")
            )
        }
        root.string("defaultAdhanToneId")?.let { repo.setDefaultAdhanTone(it) }
        root.boolean("wifiOnlyDownloads")?.let { repo.updateWifiOnlyDownloads(it) }
        return true
    }

    private fun JsonObject.string(key: String): String? =
        runCatching { this[key]?.jsonPrimitive?.content }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun JsonObject.float(key: String): Float? =
        runCatching { this[key]?.jsonPrimitive?.floatOrNull }.getOrNull()

    private fun JsonObject.int(key: String): Int? =
        runCatching { this[key]?.jsonPrimitive?.intOrNull }.getOrNull()

    private fun JsonObject.boolean(key: String): Boolean? =
        runCatching { this[key]?.jsonPrimitive?.booleanOrNull }.getOrNull()
}
