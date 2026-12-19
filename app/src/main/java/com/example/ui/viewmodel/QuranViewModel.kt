package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AnisApplication
import com.example.data.local.QuranMetadata
import com.example.data.model.AyahItem
import com.example.data.model.SurahInfo
import com.example.data.model.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuranViewModel(private val app: AnisApplication) : ViewModel() {

    private val _surahFilter = MutableStateFlow("")
    val surahFilter: StateFlow<String> = _surahFilter.asStateFlow()

    private val _filteredSurahs = MutableStateFlow(QuranMetadata.surahs)
    val filteredSurahs: StateFlow<List<SurahInfo>> = _filteredSurahs.asStateFlow()

    private val _activeSurah = MutableStateFlow(QuranMetadata.getSurah(1))
    val activeSurah: StateFlow<SurahInfo> = _activeSurah.asStateFlow()

    private val _ayahsState = MutableStateFlow<UiState<List<AyahItem>>>(UiState.Loading)
    val ayahsState: StateFlow<UiState<List<AyahItem>>> = _ayahsState.asStateFlow()

    private val _verseSearchResults = MutableStateFlow<List<AyahItem>>(emptyList())
    val verseSearchResults: StateFlow<List<AyahItem>> = _verseSearchResults.asStateFlow()

    fun updateSurahFilter(query: String) {
        _surahFilter.value = query
        val q = query.trim()
        _filteredSurahs.value = if (q.isEmpty()) {
            QuranMetadata.surahs
        } else {
            QuranMetadata.surahs.filter {
                it.arabicName.contains(q) ||
                    it.englishName.contains(q, ignoreCase = true) ||
                    it.number.toString() == q
            }
        }
    }

    fun searchInQuran(query: String) {
        viewModelScope.launch {
            _verseSearchResults.value = app.quranRepo.searchAyahs(query)
        }
    }

    fun loadSurah(surahNumber: Int) {
        val safeNumber = surahNumber.coerceIn(1, 114)
        val info = QuranMetadata.getSurah(safeNumber)
        _activeSurah.value = info
        viewModelScope.launch {
            _ayahsState.value = UiState.Loading
            val res = app.quranRepo.getSurahAyahs(safeNumber)
            _ayahsState.value = res
            if (res is UiState.Success) {
                app.preferencesRepo.saveLastRead(safeNumber, info.arabicName, 1, info.startPage)
                app.libraryRepo.logActivity(
                    title = "قراءة: سورة ${info.arabicName}",
                    subtitle = "صفحة ${info.startPage} • الجزء ${info.juz}",
                    type = "QURAN"
                )
            }
        }
    }

    fun saveReadingAyah(ayah: AyahItem) {
        viewModelScope.launch {
            val info = QuranMetadata.getSurah(ayah.surahNumber)
            app.preferencesRepo.saveLastRead(ayah.surahNumber, info.arabicName, ayah.numberInSurah, ayah.page)
        }
    }

    fun advanceKhatmahToPage(page: Int, deltaPages: Int = 1) {
        viewModelScope.launch {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            app.preferencesRepo.updateKhatmah(
                currentPage = page.coerceIn(1, 604),
                incrementPagesToday = deltaPages,
                todayKey = today
            )
            app.libraryRepo.logActivity(
                title = "تحديث الختمة: صفحة $page",
                subtitle = "المصحف الشريف",
                type = "QURAN"
            )
        }
    }

    fun toggleSavedAyah(ayah: AyahItem, isFavorite: Boolean, isBookmark: Boolean) {
        viewModelScope.launch {
            app.libraryRepo.saveAyah(
                surahNumber = ayah.surahNumber,
                numberInSurah = ayah.numberInSurah,
                text = ayah.uthmaniText,
                isFavorite = isFavorite,
                isBookmark = isBookmark
            )
        }
    }

    class Factory(private val app: AnisApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = QuranViewModel(app) as T
    }
}
