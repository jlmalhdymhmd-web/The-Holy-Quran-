package com.example

import android.app.NotificationManager
import android.content.Context
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.UserSettings
import com.example.data.model.RecitersCatalog
import com.example.data.repository.AdhkarData
import com.example.data.repository.DuasData
import com.example.data.repository.HadithsData
import com.example.data.repository.QuranRepository
import com.example.notifications.ReminderScheduler
import com.example.prayer.CitiesCatalog
import com.example.prayer.PrayerTimeCalculator
import com.example.remote.FirebaseRemoteControlManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    @Test
    fun `app name matches Al-Quran Al-Kareem`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("القرآن الكريم", appName)
    }

    @Test
    fun `quran repository loads all 114 surahs and 6236 ayahs and strips bismillah properly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = QuranRepository(context)
        val surahs = repo.ensureLoaded()
        assertEquals(114, surahs.size)
        assertEquals(6236, surahs.sumOf { it.ayahCount })
        val page1 = repo.getPage(1)
        assertTrue(page1.ayahs.isNotEmpty())
        val page604 = repo.getPage(604)
        assertTrue(page604.ayahs.isNotEmpty())

        // Al-Fatihah ayah 1 IS Bismillah and must be preserved
        val fatihah1 = repo.getSurah(1)!!.ayahs.first()
        assertTrue(QuranRepository.normalizeArabic(QuranRepository.stripBismillahIfInline(fatihah1)).contains("بسم الله الرحمن الرحيم"))

        // Surahs 2, 95 (At-Tin), and 97 (Al-Qadr) must strip inline Bismillah cleanly
        for (sNum in listOf(2, 95, 97)) {
            val firstAyah = repo.getSurah(sNum)!!.ayahs.first()
            val stripped = QuranRepository.stripBismillahIfInline(firstAyah)
            assertFalse(
                "Surah $sNum ayah 1 still contains Bismillah",
                QuranRepository.normalizeArabic(stripped).startsWith("بسم الله الرحمن الرحيم")
            )
            assertTrue("Surah $sNum ayah 1 became empty", stripped.isNotBlank())
        }

        val hits = repo.searchAyahs("قل هو الله أحد")
        assertTrue(hits.any { it.surahNumber == 112 && it.numberInSurah == 1 })
    }

    @Test
    fun `all hadiths are strictly sahih from Bukhari or Muslim`() {
        assertTrue(HadithsData.all.size >= 20)
        for (h in HadithsData.all) {
            assertEquals(com.example.data.model.HadithGrade.SAHIH, h.grade)
            assertTrue("Hadith ${h.id} must be labeled Sahih", h.sourceAndGradeAr.contains("حديث صحيح"))
            assertTrue(
                "Hadith ${h.id} must cite Bukhari or Muslim",
                h.sourceAndGradeAr.contains("صحيح البخاري") || h.sourceAndGradeAr.contains("صحيح مسلم")
            )
        }
    }

    @Test
    fun `all 5 reciters have valid mp3quran and everyayah URLs`() {
        assertEquals(5, RecitersCatalog.all.size)
        for (r in RecitersCatalog.all) {
            val surahUrl = r.buildSurahUrl(1)
            val ayahUrl = r.buildAyahUrl(1, 1)
            assertTrue(surahUrl.startsWith("https://") && surahUrl.endsWith("/001.mp3"))
            assertTrue(ayahUrl.startsWith("https://") && ayahUrl.endsWith("/001001.mp3"))
        }
    }

    @Test
    fun `islamic content datasets and prayer calculator are valid`() {
        assertEquals(9, AdhkarData.categories.size)
        assertEquals(10, DuasData.categories.size)

        val cairo = CitiesCatalog.findById("cairo")
        val qibla = PrayerTimeCalculator.calculateQiblaBearing(cairo.latitude, cairo.longitude)
        assertTrue(qibla in 130.0..145.0)
        val schedule = PrayerTimeCalculator.computeSchedule(cairo)
        assertEquals(6, schedule.prayers.size)
    }

    @Test
    fun `salawat voice notification resources channel and schedule are properly configured`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Verify raw voice recording exists and is non-empty
        val audioBytes = context.resources.openRawResource(R.raw.salawat_reminder).use { it.readBytes() }
        assertTrue("salawat_reminder.mp3 must be present and non-empty", audioBytes.size > 10_000)

        // Verify luxury 1:1 Mushaf cover drawable exists and decodes cleanly
        val coverBitmap = BitmapFactory.decodeResource(context.resources, R.drawable.img_mushaf_icon_cover)
        assertTrue("img_mushaf_icon_cover must decode properly", coverBitmap != null && coverBitmap.width > 0)

        // Verify Salawat notification channel is created with custom sound URI
        ReminderScheduler.ensureChannel(context)
        val nm = context.getSystemService(NotificationManager::class.java)
        val channel = nm?.getNotificationChannel(ReminderScheduler.SALAWAT_CHANNEL_ID)
        assertTrue("Salawat voice notification channel must exist", channel != null)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, channel!!.importance)
        assertTrue(
            "Salawat channel sound URI must point to salawat_reminder",
            channel.sound?.toString()?.contains(R.raw.salawat_reminder.toString()) == true
        )

        // Verify interval & custom time scheduling logic
        val now = 1_700_000_000_000L
        assertEquals(
            now + 60 * 60_000L,
            ReminderScheduler.computeNextSalawatTriggerMillis(now, "interval", 60, 16, 0)
        )
        assertEquals(
            now + 120 * 60_000L,
            ReminderScheduler.computeNextSalawatTriggerMillis(now, "interval", 120, 16, 0)
        )
        assertEquals(
            now + 180 * 60_000L,
            ReminderScheduler.computeNextSalawatTriggerMillis(now, "interval", 180, 16, 0)
        )
        val customNext = ReminderScheduler.computeNextSalawatTriggerMillis(now, "custom_time", 60, 16, 30)
        assertTrue("Custom daily trigger must be in the future", customNext > now)

        val defaults = UserSettings()
        assertTrue(defaults.salawatReminderEnabled)
        assertEquals("interval", defaults.salawatScheduleMode)
        assertEquals(60, defaults.salawatIntervalMinutes)
    }

    @Test
    fun `firebase remote config force update logic and fcm channel work cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Verify FCM channel exists
        ReminderScheduler.ensureChannel(context)
        val nm = context.getSystemService(NotificationManager::class.java)
        val fcmChannel = nm?.getNotificationChannel(ReminderScheduler.FCM_CHANNEL_ID)
        assertTrue("FCM notification channel must exist", fcmChannel != null)
        assertEquals(NotificationManager.IMPORTANCE_HIGH, fcmChannel!!.importance)

        // Verify Force Update evaluation with min_version_code & update_url
        val notRequired = FirebaseRemoteControlManager.evaluateForceUpdate(
            currentVersionCode = 5L,
            minVersionCode = 5L,
            updateUrl = "https://play.google.com/store/apps/details?id=com.aistudio.alquran.hdkwrm"
        )
        assertFalse(notRequired.isUpdateRequired)

        val required = FirebaseRemoteControlManager.evaluateForceUpdate(
            currentVersionCode = 1L,
            minVersionCode = 2L,
            updateUrl = "https://play.google.com/store/apps/details?id=com.aistudio.alquran.hdkwrm"
        )
        assertTrue(required.isUpdateRequired)
        assertEquals(2L, required.minVersionCode)
        assertTrue(FirebaseRemoteControlManager.isValidUpdateUrl(required.updateUrl))
        assertFalse(FirebaseRemoteControlManager.isValidUpdateUrl("javascript:alert(1)"))
        assertFalse(FirebaseRemoteControlManager.isValidUpdateUrl(""))

        // Verify safe initialization when google-services.json is absent in test environment
        FirebaseRemoteControlManager.initializeAndFetch(context)

        // Verify share_app_url resolution and fallback when offline/blank
        assertEquals(
            "https://example.com/quran-app",
            FirebaseRemoteControlManager.resolveShareAppUrl("https://example.com/quran-app")
        )
        assertEquals(
            FirebaseRemoteControlManager.DEFAULT_SHARE_APP_URL,
            FirebaseRemoteControlManager.resolveShareAppUrl("")
        )
        assertEquals(
            FirebaseRemoteControlManager.DEFAULT_SHARE_APP_URL,
            FirebaseRemoteControlManager.resolveShareAppUrl("not-a-valid-url")
        )
        val shareMessage = FirebaseRemoteControlManager.buildShareAppMessage("")
        assertTrue(shareMessage.contains("القرآن الكريم"))
        assertTrue(shareMessage.contains(FirebaseRemoteControlManager.DEFAULT_SHARE_APP_URL))
    }
}
