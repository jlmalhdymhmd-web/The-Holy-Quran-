package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.SettingsDataStore
import com.example.data.model.CityLocation
import com.example.data.model.PrayerSchedule
import com.example.prayer.CitiesCatalog
import com.example.prayer.PrayerTimeCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

class IslamicReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action
        val appContext = context.applicationContext

        when (action) {
            ReminderScheduler.ACTION_REPLAY_SALAWAT -> {
                SalawatVoicePlayer.play(appContext)
                return
            }

            Intent.ACTION_BOOT_COMPLETED -> {
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val settings = SettingsDataStore(appContext).settingsFlow.first()
                        val city = if (settings.useCustomGps) {
                            CityLocation(
                                id = "gps",
                                nameAr = "موقعي الحالي (GPS)",
                                nameEn = "Current Location (GPS)",
                                countryAr = "",
                                countryEn = "",
                                latitude = settings.customLat,
                                longitude = settings.customLng,
                                timeZoneId = TimeZone.getDefault().id
                            )
                        } else {
                            CitiesCatalog.findById(settings.selectedCityId)
                        }
                        val schedule = PrayerTimeCalculator.computeSchedule(city)
                        ReminderScheduler.schedulePrayerAlerts(
                            appContext,
                            schedule,
                            settings.prayerNotificationsEnabled
                        )
                        ReminderScheduler.scheduleDailyReminders(
                            appContext,
                            settings.dailyQuranReminderEnabled
                        )
                        ReminderScheduler.scheduleSalawatReminder(
                            context = appContext,
                            enabled = settings.salawatReminderEnabled,
                            mode = settings.salawatScheduleMode,
                            intervalMinutes = settings.salawatIntervalMinutes,
                            customHour = settings.salawatCustomHour,
                            customMinute = settings.salawatCustomMinute
                        )
                    } catch (_: Exception) {
                    } finally {
                        pendingResult.finish()
                    }
                }
                return
            }

            ReminderScheduler.ACTION_SALAWAT_ALARM -> {
                ReminderScheduler.postSalawatNotification(appContext)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val settings = SettingsDataStore(appContext).settingsFlow.first()
                        if (settings.salawatReminderEnabled) {
                            ReminderScheduler.scheduleSalawatReminder(
                                context = appContext,
                                enabled = true,
                                mode = settings.salawatScheduleMode,
                                intervalMinutes = settings.salawatIntervalMinutes,
                                customHour = settings.salawatCustomHour,
                                customMinute = settings.salawatCustomMinute
                            )
                        }
                    } catch (_: Exception) {
                        val mode = intent.getStringExtra(EXTRA_SALAWAT_MODE) ?: "interval"
                        val interval = intent.getIntExtra(EXTRA_SALAWAT_INTERVAL, 60)
                        val hour = intent.getIntExtra(EXTRA_SALAWAT_HOUR, 16)
                        val minute = intent.getIntExtra(EXTRA_SALAWAT_MINUTE, 0)
                        ReminderScheduler.scheduleSalawatReminder(
                            context = appContext,
                            enabled = true,
                            mode = mode,
                            intervalMinutes = interval,
                            customHour = hour,
                            customMinute = minute
                        )
                    } finally {
                        pendingResult.finish()
                    }
                }
                return
            }
        }

        val title = intent.getStringExtra(EXTRA_TITLE) ?: "القرآن الكريم"
        val body = intent.getStringExtra(EXTRA_BODY) ?: "لا تنسَ ذكر الله وقراءة وردك اليومي."
        val notifId = intent.getIntExtra(EXTRA_ID, 1001)

        ReminderScheduler.ensureChannel(appContext)
        if (!ReminderScheduler.hasNotificationPermission(appContext)) return

        val tapIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingTap = PendingIntent.getActivity(
            appContext,
            notifId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingTap)
            .build()

        NotificationManagerCompat.from(appContext).notify(notifId, notification)
    }

    companion object {
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_SALAWAT_MODE = "extra_salawat_mode"
        const val EXTRA_SALAWAT_INTERVAL = "extra_salawat_interval"
        const val EXTRA_SALAWAT_HOUR = "extra_salawat_hour"
        const val EXTRA_SALAWAT_MINUTE = "extra_salawat_minute"
    }
}

object SalawatVoicePlayer {
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null

    @Synchronized
    fun play(context: Context) {
        stopInternal()
        try {
            val mp = MediaPlayer.create(context.applicationContext, R.raw.salawat_reminder)
            if (mp == null) {
                _isPlaying.value = false
                return
            }
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            mp.setOnCompletionListener {
                stopInternal()
            }
            mp.setOnErrorListener { _, _, _ ->
                stopInternal()
                true
            }
            mediaPlayer = mp
            _isPlaying.value = true
            mp.start()
        } catch (_: Exception) {
            stopInternal()
        }
    }

    @Synchronized
    fun stop() {
        stopInternal()
    }

    private fun stopInternal() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
        } catch (_: Exception) {
        } finally {
            mediaPlayer = null
            _isPlaying.value = false
        }
    }
}

object ReminderScheduler {
    const val CHANNEL_ID = "alquran_reminders_channel"
    const val SALAWAT_CHANNEL_ID = "salawat_voice_channel_v1"
    const val FCM_CHANNEL_ID = "alquran_fcm_channel_v1"

    const val ACTION_SALAWAT_ALARM = "com.example.notifications.ACTION_SALAWAT_ALARM"
    const val ACTION_REPLAY_SALAWAT = "com.example.notifications.ACTION_REPLAY_SALAWAT"

    const val SALAWAT_NOTIFICATION_TITLE = "تذكير بالصلاة على النبي ﷺ"
    const val SALAWAT_NOTIFICATION_BODY = "اللهم صلِّ وسلم وبارك على سيدنا محمد ﷺ ❤️"
    const val SALAWAT_VOICE_SCRIPT = "انزل صلِّ على النبي، اللهم صلِّ وسلم على سيدنا محمد ﷺ."

    private const val SALAWAT_REQUEST_CODE = 3002
    private const val SALAWAT_TEST_NOTIFICATION_ID = 3099

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun getSalawatSoundUri(context: Context): Uri {
        return Uri.parse("android.resource://${context.packageName}/${R.raw.salawat_reminder}")
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return

            val generalChannel = NotificationChannel(
                CHANNEL_ID,
                "مواقيت الصلاة والتذكيرات الإسلامية",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تنبيهات الصلوات الخمس وتذكير قراءة القرآن اليومي"
            }
            nm.createNotificationChannel(generalChannel)

            val soundUri = getSalawatSoundUri(context)
            val audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()

            val salawatChannel = NotificationChannel(
                SALAWAT_CHANNEL_ID,
                "تذكير الصلاة على النبي ﷺ (صوتي)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات صوتية تلقائية للتذكير بالصلاة على النبي محمد ﷺ"
                setSound(soundUri, audioAttributes)
                enableVibration(true)
            }
            nm.createNotificationChannel(salawatChannel)

            val fcmChannel = NotificationChannel(
                FCM_CHANNEL_ID,
                "الإشعارات والتحديثات العامة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات Firebase Cloud Messaging والتنبيهات الفورية من إدارة التطبيق"
                enableVibration(true)
            }
            nm.createNotificationChannel(fcmChannel)
        }
    }

    fun postSalawatNotification(
        context: Context,
        notificationId: Int = SALAWAT_REQUEST_CODE
    ): Boolean {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return false

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingTap = PendingIntent.getActivity(
            context,
            notificationId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val replayIntent = Intent(context, IslamicReminderReceiver::class.java).apply {
            action = ACTION_REPLAY_SALAWAT
        }
        val replayPendingIntent = PendingIntent.getBroadcast(
            context,
            notificationId + 50,
            replayIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, SALAWAT_CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(SALAWAT_NOTIFICATION_TITLE)
            .setContentText(SALAWAT_NOTIFICATION_BODY)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$SALAWAT_NOTIFICATION_BODY\n$SALAWAT_VOICE_SCRIPT")
            )
            .setSound(getSalawatSoundUri(context))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingTap)
            .addAction(
                R.drawable.ic_launcher_foreground,
                "الاستماع مرة أخرى",
                replayPendingIntent
            )
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
        return true
    }

    fun triggerTestSalawatNotification(context: Context): Boolean {
        return postSalawatNotification(context, SALAWAT_TEST_NOTIFICATION_ID)
    }

    fun schedulePrayerAlerts(context: Context, schedule: PrayerSchedule, enabled: Boolean) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val prayerIds = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")
        prayerIds.forEachIndexed { idx, pid ->
            val requestCode = 2000 + idx
            val intent = Intent(context, IslamicReminderReceiver::class.java)
            val existing = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (!enabled) {
                if (existing != null) alarmManager.cancel(existing)
                return@forEachIndexed
            }
            val entry = schedule.prayers.firstOrNull { it.id == pid } ?: return@forEachIndexed
            val triggerAt = if (entry.timeMillis > System.currentTimeMillis()) {
                entry.timeMillis
            } else {
                entry.timeMillis + 24L * 3600_000L
            }
            val fireIntent = Intent(context, IslamicReminderReceiver::class.java).apply {
                putExtra(IslamicReminderReceiver.EXTRA_ID, requestCode)
                putExtra(IslamicReminderReceiver.EXTRA_TITLE, "حان الآن موعد صلاة ${entry.nameAr}")
                putExtra(
                    IslamicReminderReceiver.EXTRA_BODY,
                    "الله أكبر — حان وقت صلاة ${entry.nameAr} في ${schedule.city.nameAr} (${entry.formattedTime})"
                )
            }
            val pending = PendingIntent.getBroadcast(
                context,
                requestCode,
                fireIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    fun scheduleDailyReminders(
        context: Context,
        quranEnabled: Boolean
    ) {
        ensureChannel(context)
        scheduleDailyRepeating(
            context = context,
            requestCode = 3001,
            hour = 9,
            minute = 0,
            enabled = quranEnabled,
            title = "وردك اليومي من القرآن الكريم",
            body = "﴿وَرَتِّلِ ٱلْقُرْءَانَ تَرْتِيلًا﴾ — خصص دقائق لتلاوة آيات من كتاب الله اليوم."
        )
    }

    fun computeNextSalawatTriggerMillis(
        nowMillis: Long,
        mode: String,
        intervalMinutes: Int,
        customHour: Int,
        customMinute: Int
    ): Long {
        return if (mode == "custom_time") {
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, customHour.coerceIn(0, 23))
                set(Calendar.MINUTE, customMinute.coerceIn(0, 59))
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= nowMillis) {
                    add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            cal.timeInMillis
        } else {
            val safeMinutes = intervalMinutes.coerceIn(15, 1440)
            nowMillis + safeMinutes * 60_000L
        }
    }

    fun scheduleSalawatReminder(
        context: Context,
        enabled: Boolean,
        mode: String,
        intervalMinutes: Int,
        customHour: Int,
        customMinute: Int
    ) {
        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, IslamicReminderReceiver::class.java).apply {
            action = ACTION_SALAWAT_ALARM
            putExtra(IslamicReminderReceiver.EXTRA_ID, SALAWAT_REQUEST_CODE)
            putExtra(IslamicReminderReceiver.EXTRA_TITLE, SALAWAT_NOTIFICATION_TITLE)
            putExtra(IslamicReminderReceiver.EXTRA_BODY, SALAWAT_NOTIFICATION_BODY)
            putExtra(IslamicReminderReceiver.EXTRA_SALAWAT_MODE, mode)
            putExtra(IslamicReminderReceiver.EXTRA_SALAWAT_INTERVAL, intervalMinutes)
            putExtra(IslamicReminderReceiver.EXTRA_SALAWAT_HOUR, customHour)
            putExtra(IslamicReminderReceiver.EXTRA_SALAWAT_MINUTE, customMinute)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            SALAWAT_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pending)
        if (!enabled) return

        val triggerAt = computeNextSalawatTriggerMillis(
            nowMillis = System.currentTimeMillis(),
            mode = mode,
            intervalMinutes = intervalMinutes,
            customHour = customHour,
            customMinute = customMinute
        )
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
    }

    private fun scheduleDailyRepeating(
        context: Context,
        requestCode: Int,
        hour: Int,
        minute: Int,
        enabled: Boolean,
        title: String,
        body: String
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, IslamicReminderReceiver::class.java).apply {
            putExtra(IslamicReminderReceiver.EXTRA_ID, requestCode)
            putExtra(IslamicReminderReceiver.EXTRA_TITLE, title)
            putExtra(IslamicReminderReceiver.EXTRA_BODY, body)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (!enabled) {
            alarmManager.cancel(pending)
            return
        }
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pending
        )
    }
}
