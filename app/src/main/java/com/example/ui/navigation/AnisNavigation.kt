package com.example.ui.navigation

import kotlinx.serialization.Serializable

sealed interface AnisRoute {
    @Serializable data object Home : AnisRoute
    @Serializable data object Quran : AnisRoute
    @Serializable data object Prayer : AnisRoute
    @Serializable data class Azkar(val initialCategory: String = "") : AnisRoute
    @Serializable data object Library : AnisRoute

    @Serializable data class QuranReader(val surahNumber: Int, val targetAyah: Int = 1) : AnisRoute
    @Serializable data object Reciters : AnisRoute
    @Serializable data class ReciterDetail(val reciterId: Int) : AnisRoute
    @Serializable data object Downloads : AnisRoute
    @Serializable data object Tasbih : AnisRoute
    @Serializable data object Qibla : AnisRoute
    @Serializable data object Radio : AnisRoute
    @Serializable data object Search : AnisRoute
    @Serializable data object Settings : AnisRoute
    @Serializable data object Listen : AnisRoute
    /** The ambience player and mixer. */
    @Serializable data object Ambient : AnisRoute
    @Serializable data object Favourites : AnisRoute
}
