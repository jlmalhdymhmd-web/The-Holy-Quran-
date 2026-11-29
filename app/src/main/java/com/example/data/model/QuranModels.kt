package com.example.data.model

data class Ayah(
    val globalNumber: Int,
    val surahNumber: Int,
    val surahNameAr: String,
    val surahNameEn: String,
    val numberInSurah: Int,
    val text: String,
    val juz: Int,
    val page: Int,
    val hizbQuarter: Int,
    val hasSajda: Boolean
)

data class Surah(
    val number: Int,
    val nameAr: String,
    val nameEn: String,
    val englishTranslation: String,
    val revelationType: String, // "Meccan" or "Medinan"
    val ayahs: List<Ayah>,
    val startPage: Int
) {
    val isMeccan: Boolean get() = revelationType.equals("Meccan", ignoreCase = true)
    val ayahCount: Int get() = ayahs.size
}

data class MushafPage(
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbNumber: Int,
    val ayahs: List<Ayah>
)

data class Reciter(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val styleAr: String,
    val styleEn: String,
    val everyAyahFolder: String,
    val mp3QuranBaseUrl: String
) {
    fun buildAyahUrl(surahNumber: Int, ayahNumber: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        val a = ayahNumber.toString().padStart(3, '0')
        return "https://everyayah.com/data/$everyAyahFolder/$s$a.mp3"
    }

    fun buildSurahUrl(surahNumber: Int): String {
        val s = surahNumber.toString().padStart(3, '0')
        return "$mp3QuranBaseUrl/$s.mp3"
    }
}

object RecitersCatalog {
    val all = listOf(
        Reciter(
            id = "alafasy",
            nameAr = "الشيخ مشاري العفاسي",
            nameEn = "Sheikh Mishary Al-Afasy",
            styleAr = "مرتل - حفص عن عاصم",
            styleEn = "Murattal • Hafs",
            everyAyahFolder = "Alafasy_128kbps",
            mp3QuranBaseUrl = "https://server8.mp3quran.net/afs"
        ),
        Reciter(
            id = "sudais",
            nameAr = "الشيخ عبد الرحمن السديس",
            nameEn = "Sheikh Abdul Rahman Al-Sudais",
            styleAr = "إمام الحرم المكي - مرتل",
            styleEn = "Imam of Makkah • Murattal",
            everyAyahFolder = "Abdurrahmaan_As-Sudais_192kbps",
            mp3QuranBaseUrl = "https://server11.mp3quran.net/sds"
        ),
        Reciter(
            id = "muaiqly",
            nameAr = "الشيخ ماهر المعيقلي",
            nameEn = "Sheikh Maher Al-Muaiqly",
            styleAr = "إمام الحرم المكي - مرتل",
            styleEn = "Imam of Makkah • Murattal",
            everyAyahFolder = "MaherAlMuaiqly128kbps",
            mp3QuranBaseUrl = "https://server12.mp3quran.net/maher"
        ),
        Reciter(
            id = "abdulbasit",
            nameAr = "الشيخ عبد الباسط عبد الصمد",
            nameEn = "Sheikh Abdul Basit Abdul Samad",
            styleAr = "الترتيل الخاشع",
            styleEn = "Classic Murattal",
            everyAyahFolder = "Abdul_Basit_Murattal_192kbps",
            mp3QuranBaseUrl = "https://server7.mp3quran.net/basit"
        ),
        Reciter(
            id = "husary",
            nameAr = "الشيخ محمود خليل الحصري",
            nameEn = "Sheikh Mahmoud Khalil Al-Husary",
            styleAr = "المصحف المرتل",
            styleEn = "Classic Murattal",
            everyAyahFolder = "Husary_128kbps",
            mp3QuranBaseUrl = "https://server13.mp3quran.net/husr"
        )
    )

    fun findById(id: String): Reciter = all.firstOrNull { it.id == id } ?: all.first()
}

fun Int.toArabicDigits(): String {
    val digits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')
    return this.toString().map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}
