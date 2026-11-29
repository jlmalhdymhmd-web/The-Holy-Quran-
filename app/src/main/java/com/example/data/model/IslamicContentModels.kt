package com.example.data.model

data class DhikrItem(
    val id: String,
    val categoryId: String,
    val textAr: String,
    val virtueAr: String,
    val targetCount: Int = 1
)

data class DhikrCategory(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val subtitleAr: String,
    val items: List<DhikrItem>
)

data class DuaItem(
    val id: String,
    val categoryId: String,
    val titleAr: String,
    val textAr: String,
    val referenceAr: String
)

data class DuaCategory(
    val id: String,
    val titleAr: String,
    val titleEn: String,
    val items: List<DuaItem>
)

enum class HadithGrade(val labelAr: String, val descAr: String) {
    SAHIH("حديث صحيح", "ما اتصل سنده بنقل العدل الضابط من غير شذوذ ولا علة"),
    HASAN("حديث حسن", "ما اتصل سنده بنقل عدل خف ضبطه من غير شذوذ ولا علة"),
    DAIF("حديث ضعيف", "ما فقد شرطاً أو أكثر من شروط الحديث الصحيح والحسن")
}

enum class HadithCollection(val id: String, val titleAr: String, val titleEn: String) {
    BUKHARI("bukhari", "صحيح البخاري", "Sahih al-Bukhari"),
    MUSLIM("muslim", "صحيح مسلم", "Sahih Muslim"),
    NAWAWI("nawawi", "الأربعين النووية", "40 Hadith Nawawi")
}

data class HadithItem(
    val id: String,
    val collection: HadithCollection,
    val titleAr: String,
    val textAr: String,
    val narratorAr: String,
    val sourceAndGradeAr: String,
    val explanationAr: String,
    val grade: HadithGrade = HadithGrade.SAHIH
)

data class TasbihPhrase(
    val id: String,
    val textAr: String,
    val textEn: String,
    val virtueAr: String
)

object TasbihPhrasesCatalog {
    val all = listOf(
        TasbihPhrase("subhan_allah", "سبحان الله", "SubhanAllah", "تنزيه الله عن كل نقص"),
        TasbihPhrase("alhamdulillah", "الحمد لله", "Alhamdulillah", "تملأ الميزان حمداً وشكراً"),
        TasbihPhrase("allahu_akbar", "الله أكبر", "Allahu Akbar", "تعظيم الله فوق كل شيء"),
        TasbihPhrase("la_ilaha_illallah", "لا إله إلا الله", "La ilaha illAllah", "أفضل الذكر وكلمة التوحيد"),
        TasbihPhrase("astaghfirullah", "أستغفر الله العظيم", "Astaghfirullah Al-Azim", "مغفرة الذنوب وتفريج الكروب"),
        TasbihPhrase("hawqalah", "لا حول ولا قوة إلا بالله", "La hawla wa la quwwata illa billah", "كنز من كنوز الجنة")
    )
}

data class DailyInspiration(
    val ayah: Ayah,
    val hadith: HadithItem,
    val dua: DuaItem,
    val dhikr: DhikrItem
)

data class CityLocation(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeEntry(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val timeMillis: Long,
    val formattedTime: String,
    val isNext: Boolean = false
)

data class PrayerSchedule(
    val city: CityLocation,
    val hijriDateAr: String,
    val hijriDateEn: String,
    val gregorianDateAr: String,
    val prayers: List<PrayerTimeEntry>,
    val nextPrayerNameAr: String,
    val nextPrayerRemaining: String
)
