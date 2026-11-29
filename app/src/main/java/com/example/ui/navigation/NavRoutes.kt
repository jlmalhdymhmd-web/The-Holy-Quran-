package com.example.ui.navigation

object NavRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val QURAN_INDEX = "quran_index"
    const val MUSHAF_READER = "mushaf_reader/{page}/{highlightSurah}/{highlightAyah}"
    const val AUDIO_PLAYER = "audio_player"
    const val ADHKAR = "adhkar"
    const val DUAS = "duas"
    const val HADITHS = "hadiths"
    const val TASBIH = "tasbih"
    const val PRAYER_TIMES = "prayer_times"
    const val QIBLA = "qibla"
    const val SEARCH_FAVORITES = "search_favorites"
    const val SETTINGS_ABOUT = "settings_about"

    fun mushafReader(page: Int, highlightSurah: Int = 0, highlightAyah: Int = 0): String =
        "mushaf_reader/$page/$highlightSurah/$highlightAyah"
}
