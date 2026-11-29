package com.example.data.repository

import com.example.data.model.DailyInspiration
import com.example.data.model.DhikrCategory
import com.example.data.model.DhikrItem
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import com.example.data.model.HadithCollection
import com.example.data.model.HadithItem
import java.util.Calendar

class IslamicContentRepository(private val quranRepository: QuranRepository) {

    fun getDhikrCategories(): List<DhikrCategory> = AdhkarData.categories

    fun getDuaCategories(): List<DuaCategory> = DuasData.categories

    fun getHadiths(collection: HadithCollection? = null): List<HadithItem> {
        return if (collection == null) HadithsData.all
        else HadithsData.all.filter { it.collection == collection }
    }

    suspend fun getDailyInspiration(): DailyInspiration {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val allSurahs = quranRepository.ensureLoaded()
        // Pick an inspiring verse deterministically by day of year
        val allAyahs = allSurahs.flatMap { it.ayahs }
        val curatedGlobalNumbers = listOf(
            262, // Ayat al-Kursi (2:255)
            293, // Rabbana atina (2:201)
            294, // 2:286 La yukallifullahu
            128, // 2:152 Fadhkuruni adhkurkum
            193, // 2:186 Wa idha sa'alaka ibadi
            484, // 3:191
            1745, // 13:28 Ala bidhikrillahi tatma'innul qulub
            2580, // 21:87 La ilaha illa anta subhanaka
            4112, // 39:53 Qul ya ibadiyalladhina asrafu
            6092, // 94:5-6 Inna ma'al usri yusra
            6222  // 112:1 Qul huwallahu ahad
        )
        val pickIndex = curatedGlobalNumbers[dayOfYear % curatedGlobalNumbers.size]
        val ayah = allAyahs.firstOrNull { it.globalNumber == pickIndex } ?: allAyahs.first()

        val hadith = HadithsData.all[dayOfYear % HadithsData.all.size]
        val allDuas = DuasData.categories.flatMap { it.items }
        val dua = allDuas[dayOfYear % allDuas.size]
        val allAdhkar = AdhkarData.categories.flatMap { it.items }
        val dhikr = allAdhkar[dayOfYear % allAdhkar.size]

        return DailyInspiration(
            ayah = ayah,
            hadith = hadith,
            dua = dua,
            dhikr = dhikr
        )
    }

    fun searchAdhkar(query: String): List<DhikrItem> {
        val norm = QuranRepository.normalizeArabic(query)
        if (norm.length < 2) return emptyList()
        return AdhkarData.categories.flatMap { it.items }.filter {
            QuranRepository.normalizeArabic(it.textAr).contains(norm) ||
                QuranRepository.normalizeArabic(it.virtueAr).contains(norm)
        }
    }

    fun searchDuas(query: String): List<DuaItem> {
        val norm = QuranRepository.normalizeArabic(query)
        if (norm.length < 2) return emptyList()
        return DuasData.categories.flatMap { it.items }.filter {
            QuranRepository.normalizeArabic(it.textAr).contains(norm) ||
                QuranRepository.normalizeArabic(it.titleAr).contains(norm)
        }
    }

    fun searchHadiths(query: String): List<HadithItem> {
        val norm = QuranRepository.normalizeArabic(query)
        if (norm.length < 2) return emptyList()
        return HadithsData.all.filter {
            QuranRepository.normalizeArabic(it.textAr).contains(norm) ||
                QuranRepository.normalizeArabic(it.titleAr).contains(norm) ||
                QuranRepository.normalizeArabic(it.explanationAr).contains(norm)
        }
    }
}
