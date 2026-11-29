package com.example.ui.viewmodel

import android.annotation.SuppressLint
import android.location.LocationManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.AppContainer
import com.example.audio.AudioPlaybackState
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.TasbihEntity
import com.example.data.local.UserSettings
import com.example.data.model.Ayah
import com.example.data.model.CityLocation
import com.example.data.model.DailyInspiration
import com.example.data.model.DhikrCategory
import com.example.data.model.DhikrItem
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import com.example.data.model.HadithCollection
import com.example.data.model.HadithItem
import com.example.data.model.MushafPage
import com.example.data.model.PrayerSchedule
import com.example.data.model.Reciter
import com.example.data.model.RecitersCatalog
import com.example.data.model.Surah
import com.example.notifications.ReminderScheduler
import com.example.notifications.SalawatVoicePlayer
import com.example.prayer.CitiesCatalog
import com.example.prayer.PrayerTimeCalculator
import com.example.remote.FirebaseRemoteControlManager
import com.example.remote.ForceUpdateState
import com.example.remote.RemoteNotificationMessage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.TimeZone

data class UnifiedSearchResults(
    val query: String = "",
    val surahs: List<Surah> = emptyList(),
    val ayahs: List<Ayah> = emptyList(),
    val adhkar: List<DhikrItem> = emptyList(),
    val duas: List<DuaItem> = emptyList(),
    val hadiths: List<HadithItem> = emptyList(),
    val isSearching: Boolean = false
)

class MainViewModel(private val container: AppContainer) : ViewModel() {

    private val quranRepo = container.quranRepository
    private val contentRepo = container.islamicContentRepository
    private val settingsStore = container.settingsDataStore
    private val bookmarkDao = container.database.bookmarkDao()
    private val favoriteDao = container.database.favoriteDao()
    private val tasbihDao = container.database.tasbihDao()
    private val downloadedDao = container.database.downloadedSurahDao()
    val audioManager = container.audioManager

    val settings: StateFlow<UserSettings> = settingsStore.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, UserSettings())

    val audioState: StateFlow<AudioPlaybackState> = audioManager.state

    val isSalawatVoicePlaying: StateFlow<Boolean> = SalawatVoicePlayer.isPlaying

    val forceUpdateState: StateFlow<ForceUpdateState> = FirebaseRemoteControlManager.forceUpdateState
    val latestPushNotification: StateFlow<RemoteNotificationMessage?> =
        FirebaseRemoteControlManager.latestPushNotification

    val bookmarks: StateFlow<List<BookmarkEntity>> = bookmarkDao.getAllBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favorites: StateFlow<List<FavoriteEntity>> = favoriteDao.getAllFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tasbihCounts: StateFlow<Map<String, TasbihEntity>> = tasbihDao.getAllCounts()
        .map { list -> list.associateBy { it.phraseId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val downloadedSurahKeys: StateFlow<Set<String>> = downloadedDao.getAllDownloaded()
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    private val _surahs = MutableStateFlow<List<Surah>>(emptyList())
    val surahs: StateFlow<List<Surah>> = _surahs.asStateFlow()

    private val _isQuranLoaded = MutableStateFlow(false)
    val isQuranLoaded: StateFlow<Boolean> = _isQuranLoaded.asStateFlow()

    private val _dailyInspiration = MutableStateFlow<DailyInspiration?>(null)
    val dailyInspiration: StateFlow<DailyInspiration?> = _dailyInspiration.asStateFlow()

    private val _searchResults = MutableStateFlow(UnifiedSearchResults())
    val searchResults: StateFlow<UnifiedSearchResults> = _searchResults.asStateFlow()

    private val _tickerMillis = MutableStateFlow(System.currentTimeMillis())

    val activeCity: StateFlow<CityLocation> = settings
        .map { s ->
            if (s.useCustomGps) {
                CityLocation(
                    id = "gps",
                    nameAr = "موقعي الحالي (GPS)",
                    nameEn = "Current Location (GPS)",
                    countryAr = "",
                    countryEn = "",
                    latitude = s.customLat,
                    longitude = s.customLng,
                    timeZoneId = TimeZone.getDefault().id
                )
            } else {
                CitiesCatalog.findById(s.selectedCityId)
            }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, CitiesCatalog.all.first())

    val prayerSchedule: StateFlow<PrayerSchedule> = combine(activeCity, _tickerMillis) { city, now ->
        PrayerTimeCalculator.computeSchedule(city, now)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        PrayerTimeCalculator.computeSchedule(CitiesCatalog.all.first())
    )

    val qiblaBearing: StateFlow<Double> = activeCity
        .map { PrayerTimeCalculator.calculateQiblaBearing(it.latitude, it.longitude) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val distanceToMeccaKm: StateFlow<Double> = activeCity
        .map { PrayerTimeCalculator.calculateDistanceToMeccaKm(it.latitude, it.longitude) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val dhikrCategories: List<DhikrCategory> = contentRepo.getDhikrCategories()
    val duaCategories: List<DuaCategory> = contentRepo.getDuaCategories()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            val loaded = quranRepo.ensureLoaded()
            _surahs.value = loaded
            audioManager.attachSurahsCatalog(loaded)
            _isQuranLoaded.value = true
            _dailyInspiration.value = contentRepo.getDailyInspiration()
        }
        viewModelScope.launch {
            settings.collect { s ->
                audioManager.setReciter(RecitersCatalog.findById(s.selectedReciterId))
            }
        }
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _tickerMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun getHadiths(collection: HadithCollection?): List<HadithItem> = contentRepo.getHadiths(collection)

    suspend fun getMushafPage(pageNumber: Int): MushafPage = quranRepo.getPage(pageNumber)

    suspend fun getJuzStartPage(juzNumber: Int): Int = quranRepo.getJuzStartPage(juzNumber)

    fun updateLastRead(surahNumber: Int, ayahNumber: Int, pageNumber: Int) {
        viewModelScope.launch {
            settingsStore.updateLastRead(surahNumber, ayahNumber, pageNumber)
        }
    }

    fun toggleBookmark(ayah: Ayah) {
        viewModelScope.launch {
            val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
            val exists = bookmarks.value.any { it.key == key }
            if (exists) {
                bookmarkDao.deleteBookmark(key)
            } else {
                bookmarkDao.insertBookmark(
                    BookmarkEntity(
                        key = key,
                        surahNumber = ayah.surahNumber,
                        ayahNumber = ayah.numberInSurah,
                        pageNumber = ayah.page,
                        surahNameAr = ayah.surahNameAr,
                        ayahSnippet = ayah.text.take(90)
                    )
                )
            }
        }
    }

    fun deleteBookmark(key: String) {
        viewModelScope.launch { bookmarkDao.deleteBookmark(key) }
    }

    fun toggleFavoriteAyah(ayah: Ayah) {
        toggleFavorite(
            id = "AYAH:${ayah.surahNumber}:${ayah.numberInSurah}",
            type = "AYAH",
            title = "${ayah.surahNameAr} - آية ${ayah.numberInSurah}",
            content = ayah.text,
            subtitle = "صفحة ${ayah.page} • الجزء ${ayah.juz}",
            surahNumber = ayah.surahNumber,
            ayahNumber = ayah.numberInSurah
        )
    }

    fun toggleFavorite(
        id: String,
        type: String,
        title: String,
        content: String,
        subtitle: String,
        surahNumber: Int = 0,
        ayahNumber: Int = 0
    ) {
        viewModelScope.launch {
            val exists = favorites.value.any { it.id == id }
            if (exists) {
                favoriteDao.deleteFavorite(id)
            } else {
                favoriteDao.insertFavorite(
                    FavoriteEntity(
                        id = id,
                        type = type,
                        title = title,
                        content = content,
                        subtitle = subtitle,
                        surahNumber = surahNumber,
                        ayahNumber = ayahNumber
                    )
                )
            }
        }
    }

    fun incrementTasbih(phraseId: String) {
        viewModelScope.launch {
            val existing = tasbihDao.getByPhraseId(phraseId)
            val nextCurrent = (existing?.currentCount ?: 0) + 1
            val nextTotal = (existing?.totalCount ?: 0L) + 1L
            tasbihDao.upsert(
                TasbihEntity(
                    phraseId = phraseId,
                    currentCount = nextCurrent,
                    totalCount = nextTotal
                )
            )
        }
    }

    fun resetTasbih(phraseId: String) {
        viewModelScope.launch {
            val existing = tasbihDao.getByPhraseId(phraseId)
            tasbihDao.upsert(
                TasbihEntity(
                    phraseId = phraseId,
                    currentCount = 0,
                    totalCount = existing?.totalCount ?: 0L
                )
            )
        }
    }

    fun performUnifiedSearch(query: String) {
        searchJob?.cancel()
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            _searchResults.value = UnifiedSearchResults(query = query)
            return
        }
        searchJob = viewModelScope.launch(Dispatchers.Default) {
            _searchResults.value = _searchResults.value.copy(query = query, isSearching = true)
            delay(180)
            val surahHits = quranRepo.searchSurahs(trimmed)
            val ayahHits = quranRepo.searchAyahs(trimmed, limit = 80)
            val adhkarHits = contentRepo.searchAdhkar(trimmed)
            val duaHits = contentRepo.searchDuas(trimmed)
            val hadithHits = contentRepo.searchHadiths(trimmed)
            _searchResults.value = UnifiedSearchResults(
                query = query,
                surahs = surahHits,
                ayahs = ayahHits,
                adhkar = adhkarHits,
                duas = duaHits,
                hadiths = hadithHits,
                isSearching = false
            )
        }
    }

    fun setDarkThemeMode(mode: String) {
        viewModelScope.launch { settingsStore.setDarkThemeMode(mode) }
    }

    fun setMushafNightMode(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setMushafNightMode(enabled) }
    }

    fun setMushafPageMode(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setMushafPageMode(enabled) }
    }

    fun setFontSize(sizeSp: Float) {
        viewModelScope.launch { settingsStore.setFontSize(sizeSp) }
    }

    fun setMushafZoom(zoom: Float) {
        viewModelScope.launch { settingsStore.setMushafZoom(zoom) }
    }

    fun setSelectedReciter(reciter: Reciter) {
        viewModelScope.launch {
            settingsStore.setSelectedReciter(reciter.id)
            audioManager.setReciter(reciter)
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch { settingsStore.setLanguage(code) }
    }

    fun setSelectedCity(city: CityLocation) {
        viewModelScope.launch {
            settingsStore.setSelectedCity(city.id)
            rescheduleAllNotifications()
        }
    }

    @SuppressLint("MissingPermission")
    fun detectLocationFromDevice(): Boolean {
        return try {
            val lm = container.appContext.getSystemService(LocationManager::class.java) ?: return false
            val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
            var bestLoc = null as android.location.Location?
            for (p in providers) {
                if (lm.isProviderEnabled(p)) {
                    val loc = lm.getLastKnownLocation(p)
                    if (loc != null) {
                        bestLoc = loc
                        break
                    }
                }
            }
            if (bestLoc != null) {
                viewModelScope.launch {
                    settingsStore.setCustomGps(bestLoc.latitude, bestLoc.longitude)
                    rescheduleAllNotifications()
                }
                true
            } else {
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    fun setPrayerNotifications(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setPrayerNotifications(enabled)
            rescheduleAllNotifications()
        }
    }

    fun setDailyQuranReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setDailyQuranReminder(enabled)
            rescheduleAllNotifications()
        }
    }

    fun setSalawatReminder(enabled: Boolean) {
        viewModelScope.launch {
            settingsStore.setSalawatReminder(enabled)
            val s = settings.value.copy(salawatReminderEnabled = enabled)
            scheduleWithSettings(s)
        }
    }

    fun setSalawatSchedule(
        mode: String,
        intervalMinutes: Int,
        customHour: Int,
        customMinute: Int
    ) {
        viewModelScope.launch {
            settingsStore.setSalawatSchedule(mode, intervalMinutes, customHour, customMinute)
            val s = settings.value.copy(
                salawatScheduleMode = if (mode == "custom_time") "custom_time" else "interval",
                salawatIntervalMinutes = intervalMinutes.coerceIn(15, 1440),
                salawatCustomHour = customHour.coerceIn(0, 23),
                salawatCustomMinute = customMinute.coerceIn(0, 59)
            )
            scheduleWithSettings(s)
        }
    }

    fun replaySalawatVoice() {
        SalawatVoicePlayer.play(container.appContext)
    }

    fun stopSalawatVoice() {
        SalawatVoicePlayer.stop()
    }

    fun triggerTestSalawatNotification(): Boolean {
        return ReminderScheduler.triggerTestSalawatNotification(container.appContext)
    }

    fun initializeFirebaseRemoteControl() {
        FirebaseRemoteControlManager.initializeAndFetch(container.appContext)
    }

    fun dismissPushNotification() {
        FirebaseRemoteControlManager.dismissIncomingPush()
    }

    fun rescheduleAllNotifications() {
        scheduleWithSettings(settings.value)
    }

    private fun scheduleWithSettings(s: UserSettings) {
        val sched = PrayerTimeCalculator.computeSchedule(activeCity.value)
        ReminderScheduler.schedulePrayerAlerts(container.appContext, sched, s.prayerNotificationsEnabled)
        ReminderScheduler.scheduleDailyReminders(
            container.appContext,
            s.dailyQuranReminderEnabled
        )
        ReminderScheduler.scheduleSalawatReminder(
            context = container.appContext,
            enabled = s.salawatReminderEnabled,
            mode = s.salawatScheduleMode,
            intervalMinutes = s.salawatIntervalMinutes,
            customHour = s.salawatCustomHour,
            customMinute = s.salawatCustomMinute
        )
    }

    fun playSurahByNumber(surahNumber: Int, ayahNumber: Int = 1, fullSurah: Boolean = true) {
        val surah = _surahs.value.getOrNull(surahNumber - 1) ?: return
        audioManager.playAyah(surah, ayahNumber, fullSurah)
    }

    fun downloadSurah(surah: Surah) {
        audioManager.downloadSurah(surah, audioState.value.reciter)
    }

    class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(container) as T
        }
    }
}
