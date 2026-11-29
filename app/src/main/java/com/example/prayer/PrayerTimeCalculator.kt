package com.example.prayer

import android.icu.util.IslamicCalendar
import com.example.data.model.CityLocation
import com.example.data.model.PrayerSchedule
import com.example.data.model.PrayerTimeEntry
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

object CitiesCatalog {
    val all = listOf(
        CityLocation("mecca", "مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("medina", "المدينة المنورة", "Madinah", "السعودية", "Saudi Arabia", 24.4672, 39.6111, "Asia/Riyadh"),
        CityLocation("riyadh", "الرياض", "Riyadh", "السعودية", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("jeddah", "جدة", "Jeddah", "السعودية", "Saudi Arabia", 21.4858, 39.1925, "Asia/Riyadh"),
        CityLocation("cairo", "القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("alexandria", "الإسكندرية", "Alexandria", "مصر", "Egypt", 31.2001, 29.9187, "Africa/Cairo"),
        CityLocation("dubai", "دبي", "Dubai", "الإمارات", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("abudhabi", "أبوظبي", "Abu Dhabi", "الإمارات", "UAE", 24.4539, 54.3773, "Asia/Dubai"),
        CityLocation("doha", "الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("kuwait", "الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
        CityLocation("manama", "المنامة", "Manama", "البحرين", "Bahrain", 26.2285, 50.5860, "Asia/Bahrain"),
        CityLocation("muscat", "مسقط", "Muscat", "عُمان", "Oman", 23.5880, 58.3829, "Asia/Muscat"),
        CityLocation("amman", "عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("jerusalem", "القدس الشريف", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("beirut", "بيروت", "Beirut", "لبنان", "Lebanon", 33.8938, 35.5018, "Asia/Beirut"),
        CityLocation("damascus", "دمشق", "Damascus", "سوريا", "Syria", 33.5138, 36.2765, "Asia/Damascus"),
        CityLocation("baghdad", "بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
        CityLocation("sanaa", "صنعاء", "Sana'a", "اليمن", "Yemen", 15.3694, 44.1910, "Asia/Aden"),
        CityLocation("khartoum", "الخرطوم", "Khartoum", "السودان", "Sudan", 15.5007, 32.5599, "Africa/Khartoum"),
        CityLocation("tripoli", "طرابلس", "Tripoli", "ليبيا", "Libya", 32.8872, 13.1913, "Africa/Tripoli"),
        CityLocation("tunis", "تونس", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815, "Africa/Tunis"),
        CityLocation("algiers", "الجزائر", "Algiers", "الجزائر", "Algeria", 36.7538, 3.0588, "Africa/Algiers"),
        CityLocation("rabat", "الرباط", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416, "Africa/Casablanca"),
        CityLocation("casablanca", "الدار البيضاء", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("nouakchott", "نواكشوط", "Nouakchott", "موريتانيا", "Mauritania", 18.0735, -15.9582, "Africa/Nouakchott"),
        CityLocation("istanbul", "إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("jakarta", "جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("kualalumpur", "كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("karachi", "كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("london", "لندن", "London", "المملكة المتحدة", "UK", 51.5074, -0.1278, "Europe/London"),
        CityLocation("paris", "باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("newyork", "نيويورك", "New York", "الولايات المتحدة", "USA", 40.7128, -74.0060, "America/New_York"),
        CityLocation("toronto", "تورونتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832, "America/Toronto")
    )

    fun findById(id: String): CityLocation = all.firstOrNull { it.id == id } ?: all.first()
}

object PrayerTimeCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    fun calculateQiblaBearing(lat: Double, lng: Double): Double {
        val phi1 = Math.toRadians(lat)
        val phi2 = Math.toRadians(KAABA_LAT)
        val dLambda = Math.toRadians(KAABA_LNG - lng)
        val y = sin(dLambda) * cos(phi2)
        val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLambda)
        val deg = Math.toDegrees(atan2(y, x))
        return (deg + 360.0) % 360.0
    }

    fun calculateDistanceToMeccaKm(lat: Double, lng: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - lat)
        val dLng = Math.toRadians(KAABA_LNG - lng)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat)) * cos(Math.toRadians(KAABA_LAT)) *
            sin(dLng / 2) * sin(dLng / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }

    fun computeSchedule(city: CityLocation, nowMillis: Long = System.currentTimeMillis()): PrayerSchedule {
        val tz = TimeZone.getTimeZone(city.timeZoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = nowMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzHours = tz.getOffset(nowMillis) / 3600000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        // Astronomical parameters (PrayTimes / USNO equations)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - fixHour(ra)

        val dhuhrHour = fixHour(12.0 + tzHours - city.longitude / 15.0 - eqTime)

        fun sunAngleTime(angle: Double, afterNoon: Boolean): Double {
            val top = -sinDeg(angle) - sinDeg(decl) * sinDeg(city.latitude)
            val bot = cosDeg(decl) * cosDeg(city.latitude)
            val ratio = (top / bot).coerceIn(-0.999, 0.999)
            val t = acosDeg(ratio) / 15.0
            return if (afterNoon) dhuhrHour + t else dhuhrHour - t
        }

        fun asrTime(factor: Double = 1.0): Double {
            val angle = -atanDeg(1.0 / (factor + tanDeg(kotlin.math.abs(city.latitude - decl))))
            return sunAngleTime(angle, afterNoon = true)
        }

        val fajrHour = sunAngleTime(18.5, afterNoon = false) // Umm Al-Qura / MWL ~18.5
        val sunriseHour = sunAngleTime(0.833, afterNoon = false)
        val asrHour = asrTime(1.0)
        val maghribHour = sunAngleTime(0.833, afterNoon = true)
        val ishaHour = maghribHour + 1.5 // 90 min (Umm Al-Qura standard)

        fun toMillis(hourDecimal: Double): Long {
            val c = Calendar.getInstance(tz).apply {
                set(year, month - 1, day, 0, 0, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val totalMinutes = (hourDecimal * 60.0).roundToInt()
            c.add(Calendar.MINUTE, totalMinutes)
            return c.timeInMillis
        }

        val timeFormat = SimpleDateFormat("hh:mm a", Locale("ar")).apply { timeZone = tz }

        val rawEntries = listOf(
            Triple("fajr", "الفجر" to "Fajr", toMillis(fajrHour)),
            Triple("sunrise", "الشروق" to "Sunrise", toMillis(sunriseHour)),
            Triple("dhuhr", "الظهر" to "Dhuhr", toMillis(dhuhrHour)),
            Triple("asr", "العصر" to "Asr", toMillis(asrHour)),
            Triple("maghrib", "المغرب" to "Maghrib", toMillis(maghribHour)),
            Triple("isha", "العشاء" to "Isha", toMillis(ishaHour))
        )

        var nextIdx = rawEntries.indexOfFirst { it.third > nowMillis }
        var nextMillis = if (nextIdx >= 0) rawEntries[nextIdx].third else rawEntries.first().third + 24 * 3600_000L
        if (nextIdx < 0) nextIdx = 0

        val entries = rawEntries.mapIndexed { index, (id, names, millis) ->
            PrayerTimeEntry(
                id = id,
                nameAr = names.first,
                nameEn = names.second,
                timeMillis = millis,
                formattedTime = timeFormat.format(Date(millis)),
                isNext = index == nextIdx
            )
        }

        val diffSec = ((nextMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val remH = diffSec / 3600
        val remM = (diffSec % 3600) / 60
        val remStr = String.format(Locale("ar"), "%02d:%02d", remH, remM)

        val hijri = formatHijri(nowMillis, tz)
        val gregFmt = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).apply { timeZone = tz }

        return PrayerSchedule(
            city = city,
            hijriDateAr = hijri.first,
            hijriDateEn = hijri.second,
            gregorianDateAr = gregFmt.format(Date(nowMillis)),
            prayers = entries,
            nextPrayerNameAr = rawEntries[nextIdx].second.first,
            nextPrayerRemaining = remStr
        )
    }

    private fun formatHijri(millis: Long, tz: TimeZone): Pair<String, String> {
        val isl = IslamicCalendar().apply {
            timeZone = android.icu.util.TimeZone.getTimeZone(tz.id)
            timeInMillis = millis
        }
        val day = isl.get(IslamicCalendar.DAY_OF_MONTH)
        val monthIdx = isl.get(IslamicCalendar.MONTH)
        val year = isl.get(IslamicCalendar.YEAR)

        val monthsAr = listOf(
            "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
            "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
            "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
        )
        val monthsEn = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
        )
        val mAr = monthsAr.getOrElse(monthIdx) { "" }
        val mEn = monthsEn.getOrElse(monthIdx) { "" }
        return "$day $mAr $year هـ" to "$day $mEn $year AH"
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun fixAngle(a: Double): Double = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(a: Double): Double = (a % 24.0 + 24.0) % 24.0
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x))
    private fun atanDeg(x: Double): Double = Math.toDegrees(kotlin.math.atan(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
