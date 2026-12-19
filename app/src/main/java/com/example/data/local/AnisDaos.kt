package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CacheDao {
    @Query("SELECT * FROM cached_surahs WHERE surahNumber = :surahNumber")
    suspend fun getCachedSurah(surahNumber: Int): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurah(entity: CachedSurahEntity)

    @Query("SELECT * FROM cached_json WHERE `key` = :key")
    suspend fun getCachedJson(key: String): CachedJsonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJson(entity: CachedJsonEntity)

    @Query("DELETE FROM cached_surahs")
    suspend fun clearSurahCache()

    @Query("DELETE FROM cached_json")
    suspend fun clearJsonCache()
}

@Dao
interface FavoritesDao {
    @Query("SELECT * FROM favorite_reciters ORDER BY addedAt DESC")
    fun observeFavoriteReciters(): Flow<List<FavoriteReciterEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteReciter(entity: FavoriteReciterEntity)

    @Query("DELETE FROM favorite_reciters WHERE reciterId = :reciterId")
    suspend fun removeFavoriteReciter(reciterId: Int)

    @Query("SELECT * FROM favorite_surahs ORDER BY surahNumber ASC")
    fun observeFavoriteSurahs(): Flow<List<FavoriteSurahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteSurah(entity: FavoriteSurahEntity)

    @Query("DELETE FROM favorite_surahs WHERE surahNumber = :surahNumber")
    suspend fun removeFavoriteSurah(surahNumber: Int)

    @Query("SELECT * FROM saved_ayahs ORDER BY updatedAt DESC")
    fun observeSavedAyahs(): Flow<List<SavedAyahEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedAyah(entity: SavedAyahEntity)

    @Query("DELETE FROM saved_ayahs WHERE `key` = :key")
    suspend fun deleteSavedAyah(key: String)

    @Query("SELECT * FROM favorite_azkar ORDER BY addedAt DESC")
    fun observeFavoriteAzkar(): Flow<List<FavoriteZikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteZikr(entity: FavoriteZikrEntity)

    @Query("DELETE FROM favorite_azkar WHERE zikrId = :zikrId")
    suspend fun removeFavoriteZikr(zikrId: String)

    @Query("SELECT * FROM favorite_radios ORDER BY addedAt DESC")
    fun observeFavoriteRadios(): Flow<List<FavoriteRadioEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteRadio(entity: FavoriteRadioEntity)

    @Query("DELETE FROM favorite_radios WHERE radioId = :radioId")
    suspend fun removeFavoriteRadio(radioId: Int)
}

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY updatedAt DESC")
    fun observeDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun getById(id: String): DownloadEntity?

    @Query("SELECT * FROM downloads WHERE reciterId = :reciterId AND moshafId = :moshafId AND surahNumber = :surahNumber AND status = 'COMPLETED' LIMIT 1")
    suspend fun getCompletedDownload(reciterId: Int, moshafId: Int, surahNumber: Int): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownload(entity: DownloadEntity)

    @Query("UPDATE downloads SET downloadedBytes = :downloaded, totalBytes = :total, status = :status, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateProgress(id: String, downloaded: Long, total: Long, status: String, updatedAt: Long = System.currentTimeMillis())

    @Query("UPDATE downloads SET status = 'QUEUED' WHERE status = 'DOWNLOADING'")
    suspend fun resetStaleDownloads()

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownload(id: String)

    @Query("DELETE FROM downloads")
    suspend fun deleteAll()
}

@Dao
interface LibraryExtrasDao {
    @Query("SELECT * FROM tasbih_logs ORDER BY timestamp DESC LIMIT 50")
    fun observeTasbihLogs(): Flow<List<TasbihLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTasbihLog(entity: TasbihLogEntity)

    @Query("DELETE FROM tasbih_logs")
    suspend fun clearTasbihLogs()

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(entity: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("SELECT * FROM playlist_tracks WHERE playlistId = :playlistId ORDER BY id ASC")
    fun observeTracksForPlaylist(playlistId: Long): Flow<List<PlaylistTrackEntity>>

    @Query("SELECT * FROM playlist_tracks ORDER BY id ASC")
    fun observeAllPlaylistTracks(): Flow<List<PlaylistTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylistTrack(entity: PlaylistTrackEntity)

    @Query("DELETE FROM playlist_tracks WHERE id = :id")
    suspend fun deletePlaylistTrack(id: Long)

    @Query("SELECT * FROM recent_activities ORDER BY timestamp DESC LIMIT 20")
    fun observeRecentActivities(): Flow<List<RecentActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActivity(entity: RecentActivityEntity)
}
