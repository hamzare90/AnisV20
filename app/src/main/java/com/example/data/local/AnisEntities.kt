package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val ayahsJson: String,
    val updatedAt: Long
)

@Entity(tableName = "cached_json")
data class CachedJsonEntity(
    @PrimaryKey val key: String,
    val json: String,
    val updatedAt: Long
)

@Entity(tableName = "favorite_reciters")
data class FavoriteReciterEntity(
    @PrimaryKey val reciterId: Int,
    val name: String,
    val letter: String,
    val moshafCount: Int,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_surahs")
data class FavoriteSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val arabicName: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "saved_ayahs")
data class SavedAyahEntity(
    @PrimaryKey val key: String, // "${surahNumber}_${numberInSurah}"
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val text: String,
    val isFavorite: Boolean = true,
    val isBookmark: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_azkar")
data class FavoriteZikrEntity(
    @PrimaryKey val zikrId: String,
    val categoryKey: String,
    val text: String,
    val reference: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_radios")
data class FavoriteRadioEntity(
    @PrimaryKey val radioId: Int,
    val name: String,
    val streamUrl: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String, // "${reciterId}_${moshafId}_${surahNumber}"
    val reciterId: Int,
    val reciterName: String,
    val moshafId: Int,
    val moshafName: String,
    val surahNumber: Int,
    val surahName: String,
    val url: String,
    val localFilePath: String,
    val totalBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val status: String = "QUEUED",
    val qualityLabel: String = "عالية",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_logs")
data class TasbihLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val zikrText: String,
    val count: Int,
    val target: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_tracks")
data class PlaylistTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playlistId: Long,
    val reciterId: Int,
    val reciterName: String,
    val moshafId: Int,
    val moshafName: String,
    val surahNumber: Int,
    val surahName: String,
    val audioUrl: String
)

@Entity(tableName = "recent_activities")
data class RecentActivityEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subtitle: String,
    val type: String, // QURAN, AUDIO, PRAYER, AZKAR, TASBIH, RADIO
    val timestamp: Long = System.currentTimeMillis()
)
