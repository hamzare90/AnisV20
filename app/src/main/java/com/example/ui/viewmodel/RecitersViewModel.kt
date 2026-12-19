package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AnisApplication
import com.example.data.model.AudioQualityOption
import com.example.data.model.MoshafEdition
import com.example.data.model.RadioStation
import com.example.data.model.ReciterItem
import com.example.data.model.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecitersViewModel(private val app: AnisApplication) : ViewModel() {

    private val _recitersState = MutableStateFlow<UiState<List<ReciterItem>>>(UiState.Loading)
    val recitersState: StateFlow<UiState<List<ReciterItem>>> = _recitersState.asStateFlow()

    private val _radiosState = MutableStateFlow<UiState<List<RadioStation>>>(UiState.Loading)
    val radiosState: StateFlow<UiState<List<RadioStation>>> = _radiosState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedRiwayahFilter = MutableStateFlow("الكل")
    val selectedRiwayahFilter: StateFlow<String> = _selectedRiwayahFilter.asStateFlow()

    private val _surahSizePreviewBytes = MutableStateFlow<Map<String, Long>>(emptyMap())
    val surahSizePreviewBytes: StateFlow<Map<String, Long>> = _surahSizePreviewBytes.asStateFlow()

    init {
        loadReciters()
        loadRadios()
    }

    fun loadReciters(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _recitersState.value = UiState.Loading
            _recitersState.value = app.recitersRepo.getReciters(forceRefresh)
        }
    }

    fun loadRadios(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _radiosState.value = UiState.Loading
            _radiosState.value = app.recitersRepo.getRadios(forceRefresh)
        }
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun updateRiwayahFilter(riwayah: String) {
        _selectedRiwayahFilter.value = riwayah
    }

    fun findReciterById(id: Int): ReciterItem? {
        return (_recitersState.value as? UiState.Success)?.data?.firstOrNull { it.id == id }
    }

    fun prefetchFileSize(reciterId: Int, moshaf: MoshafEdition, surahNumber: Int) {
        val key = "${reciterId}_${moshaf.id}_${surahNumber}"
        if (_surahSizePreviewBytes.value.containsKey(key)) return
        viewModelScope.launch {
            val size = app.downloadManager.fetchRemoteFileSize(moshaf.buildAudioUrl(surahNumber))
            if (size != null && size > 0L) {
                _surahSizePreviewBytes.value = _surahSizePreviewBytes.value + (key to size)
            }
        }
    }

    fun downloadSurah(reciter: ReciterItem, moshaf: MoshafEdition, surahNumber: Int, quality: AudioQualityOption) {
        app.downloadManager.enqueueSurahDownload(reciter, moshaf, surahNumber, quality)
    }

    fun downloadAllAvailable(reciter: ReciterItem, moshaf: MoshafEdition, quality: AudioQualityOption) {
        app.downloadManager.enqueueMultipleSurahs(reciter, moshaf, moshaf.availableSurahs, quality)
    }

    fun downloadSelectedSurahs(
        reciter: ReciterItem,
        moshaf: MoshafEdition,
        surahs: List<Int>,
        quality: AudioQualityOption
    ) {
        app.downloadManager.enqueueMultipleSurahs(reciter, moshaf, surahs, quality)
    }

    class Factory(private val app: AnisApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = RecitersViewModel(app) as T
    }
}
