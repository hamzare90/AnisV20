package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        CachedSurahEntity::class,
        CachedJsonEntity::class,
        FavoriteReciterEntity::class,
        FavoriteSurahEntity::class,
        SavedAyahEntity::class,
        FavoriteZikrEntity::class,
        FavoriteRadioEntity::class,
        DownloadEntity::class,
        TasbihLogEntity::class,
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        RecentActivityEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AnisDatabase : RoomDatabase() {
    abstract fun cacheDao(): CacheDao
    abstract fun favoritesDao(): FavoritesDao
    abstract fun downloadDao(): DownloadDao
    abstract fun libraryExtrasDao(): LibraryExtrasDao

    companion object {
        @Volatile
        private var INSTANCE: AnisDatabase? = null

        fun getInstance(context: Context): AnisDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnisDatabase::class.java,
                    "anis_database.db"
                ).fallbackToDestructiveMigration(false).build().also { INSTANCE = it }
            }
        }
    }
}
