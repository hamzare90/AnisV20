package com.example

import android.app.Application
import kotlinx.coroutines.launch
import androidx.work.Configuration
import com.example.audio.AnisAudioManager
import com.example.data.local.AnisDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.remote.ConnectivityObserver
import com.example.data.remote.NetworkModule
import com.example.data.repository.LibraryRepository
import com.example.data.repository.PrayerRepository
import com.example.data.repository.QuranRepository
import com.example.data.repository.RecitersRepository
import com.example.downloads.RecitationDownloadManager
import com.example.notifications.PrayerNotificationChannels

class AnisApplication : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration by lazy { Configuration.Builder().build() }
    val database by lazy { AnisDatabase.getInstance(this) }
    val networkModule by lazy { NetworkModule(this) }
    val connectivityObserver by lazy { ConnectivityObserver(this) }
    val preferencesRepo by lazy { UserPreferencesRepository(this) }

    val quranRepo by lazy { QuranRepository(database, networkModule, connectivityObserver) }
    val recitersRepo by lazy { RecitersRepository(database, networkModule, connectivityObserver) }
    val prayerRepo by lazy { PrayerRepository(database, networkModule, connectivityObserver) }
    val libraryRepo by lazy { LibraryRepository(database) }

    val downloadManager by lazy { RecitationDownloadManager(this, database, networkModule.okHttpClient) }
    val ambientSoundManager by lazy { com.example.audio.AmbientSoundManager(this, preferencesRepo) }
    val audioManager by lazy {
        AnisAudioManager(this, database, quranRepo, recitersRepo, libraryRepo, preferencesRepo, ambientSoundManager)
    }

    override fun onCreate() {
        super.onCreate()
        PrayerNotificationChannels.ensureCreated(this)
        // Downloads left mid-flight by a killed process must not stay DOWNLOADING forever.
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            runCatching { database.downloadDao().resetStaleDownloads() }
        }
    }
}
