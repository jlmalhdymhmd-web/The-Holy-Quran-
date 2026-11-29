package com.example

import android.content.Context
import com.example.audio.QuranAudioManager
import com.example.data.local.AppDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.IslamicContentRepository
import com.example.data.repository.QuranRepository

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext
    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val settingsDataStore: SettingsDataStore = SettingsDataStore(appContext)
    val quranRepository: QuranRepository = QuranRepository(appContext)
    val islamicContentRepository: IslamicContentRepository = IslamicContentRepository(quranRepository)
    val audioManager: QuranAudioManager = QuranAudioManager(appContext, database.downloadedSurahDao())
}
