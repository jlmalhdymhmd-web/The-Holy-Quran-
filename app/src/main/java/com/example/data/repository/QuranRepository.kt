package com.example.data.repository

import android.content.Context
import com.example.data.model.Ayah
import com.example.data.model.MushafPage
import com.example.data.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray

class QuranRepository(private val context: Context) {

    private val loadMutex = Mutex()

    @Volatile
    private var cachedSurahs: List<Surah>? = null

    @Volatile
    private var cachedPages: Map<Int, MushafPage>? = null

    @Volatile
    private var cachedAyahSearchIndex: List<Pair<Ayah, String>>? = null

    suspend fun ensureLoaded(): List<Surah> {
        cachedSurahs?.let { return it }
        return loadMutex.withLock {
            cachedSurahs?.let { return it }
            withContext(Dispatchers.IO) {
                val jsonText = context.assets.open("quran_uthmani.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val rootArray = JSONArray(jsonText)
                val surahs = ArrayList<Surah>(114)
                val pageMap = HashMap<Int, ArrayList<Ayah>>(604)
                val searchIndex = ArrayList<Pair<Ayah, String>>(6236)

                for (i in 0 until rootArray.length()) {
                    val sObj = rootArray.getJSONObject(i)
                    val sNum = sObj.getInt("n")
                    val nameAr = sObj.getString("ar")
                    val nameEn = sObj.getString("en")
                    val enTrans = sObj.getString("enT")
                    val rev = sObj.getString("rev")
                    val ayahsArr = sObj.getJSONArray("ayahs")
                    val ayahsList = ArrayList<Ayah>(ayahsArr.length())

                    for (j in 0 until ayahsArr.length()) {
                        val aObj = ayahsArr.getJSONObject(j)
                        val rawText = aObj.getString("t").replace("\uFEFF", "").trim()
                        val page = aObj.getInt("p")
                        val ayah = Ayah(
                            globalNumber = aObj.getInt("g"),
                            surahNumber = sNum,
                            surahNameAr = nameAr,
                            surahNameEn = nameEn,
                            numberInSurah = aObj.getInt("n"),
                            text = rawText,
                            juz = aObj.getInt("j"),
                            page = page,
                            hizbQuarter = aObj.getInt("h"),
                            hasSajda = aObj.getBoolean("s")
                        )
                        ayahsList.add(ayah)
                        pageMap.getOrPut(page) { ArrayList() }.add(ayah)
                        searchIndex.add(ayah to normalizeArabic(rawText))
                    }

                    val startPage = ayahsList.firstOrNull()?.page ?: 1
                    surahs.add(
                        Surah(
                            number = sNum,
                            nameAr = nameAr,
                            nameEn = nameEn,
                            englishTranslation = enTrans,
                            revelationType = rev,
                            ayahs = ayahsList,
                            startPage = startPage
                        )
                    )
                }

                val builtPages = HashMap<Int, MushafPage>(604)
                for (p in 1..604) {
                    val pageAyahs = pageMap[p].orEmpty()
                    val first = pageAyahs.firstOrNull()
                    val juz = first?.juz ?: 1
                    val hizb = ((first?.hizbQuarter ?: 1) - 1) / 4 + 1
                    builtPages[p] = MushafPage(
                        pageNumber = p,
                        juzNumber = juz,
                        hizbNumber = hizb,
                        ayahs = pageAyahs
                    )
                }

                cachedSurahs = surahs
                cachedPages = builtPages
                cachedAyahSearchIndex = searchIndex
                surahs
            }
        }
    }

    suspend fun getSurah(surahNumber: Int): Surah? {
        val list = ensureLoaded()
        return list.getOrNull(surahNumber - 1)
    }

    suspend fun getPage(pageNumber: Int): MushafPage {
        ensureLoaded()
        val safePage = pageNumber.coerceIn(1, 604)
        return cachedPages?.get(safePage) ?: MushafPage(safePage, 1, 1, emptyList())
    }

    suspend fun getJuzStartPage(juzNumber: Int): Int {
        val surahs = ensureLoaded()
        val target = juzNumber.coerceIn(1, 30)
        for (s in surahs) {
            for (a in s.ayahs) {
                if (a.juz == target) return a.page
            }
        }
        return 1
    }

    suspend fun getAllAyahsFlat(): List<Ayah> {
        return ensureLoaded().flatMap { it.ayahs }
    }

    suspend fun searchSurahs(query: String): List<Surah> {
        val surahs = ensureLoaded()
        val norm = normalizeArabic(query)
        if (norm.isBlank()) return surahs
        return surahs.filter { s ->
            normalizeArabic(s.nameAr).contains(norm) ||
                s.nameEn.contains(query.trim(), ignoreCase = true) ||
                s.number.toString() == query.trim()
        }
    }

    suspend fun searchAyahs(query: String, limit: Int = 80): List<Ayah> {
        ensureLoaded()
        val norm = normalizeArabic(query)
        if (norm.length < 2) return emptyList()
        val index = cachedAyahSearchIndex ?: return emptyList()
        val results = ArrayList<Ayah>(limit)
        for ((ayah, normalizedText) in index) {
            if (normalizedText.contains(norm)) {
                results.add(ayah)
                if (results.size >= limit) break
            }
        }
        return results
    }

    companion object {
        const val BISMILLAH_PREFIX = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

        fun stripBismillahIfInline(ayah: Ayah): String {
            if (ayah.surahNumber == 1 || ayah.surahNumber == 9 || ayah.numberInSurah != 1) {
                return ayah.text
            }
            val words = ayah.text.trim().split(Regex("\\s+"))
            if (words.size > 4) {
                val firstFourNorm = normalizeArabic(words.take(4).joinToString(" "))
                if (firstFourNorm == "بسم الله الرحمن الرحيم") {
                    return words.drop(4).joinToString(" ").trim()
                }
            }
            return ayah.text
        }

        fun normalizeArabic(input: String): String {
            val sb = StringBuilder(input.length)
            for (ch in input) {
                when (ch) {
                    in '\u064B'..'\u065F',
                    '\u0670',
                    in '\u06D6'..'\u06ED',
                    '\u0640',
                    '\uFEFF' -> Unit
                    'أ', 'إ', 'آ', 'ٱ' -> sb.append('ا')
                    'ة' -> sb.append('ه')
                    'ى' -> sb.append('ي')
                    'ؤ' -> sb.append('و')
                    'ئ' -> sb.append('ي')
                    else -> sb.append(ch)
                }
            }
            return sb.toString().trim()
        }
    }
}
