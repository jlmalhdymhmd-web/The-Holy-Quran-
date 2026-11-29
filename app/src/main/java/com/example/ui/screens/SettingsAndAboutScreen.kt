package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.UserSettings
import com.example.data.model.Reciter
import com.example.data.model.RecitersCatalog
import com.example.notifications.ReminderScheduler
import com.example.remote.FirebaseRemoteControlManager
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldenOrnamentalDivider
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import com.google.firebase.analytics.FirebaseAnalytics
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsAndAboutScreen(
    settings: UserSettings,
    downloadedSurahsCount: Int,
    isSalawatVoicePlaying: Boolean,
    onSetDarkThemeMode: (String) -> Unit,
    onSetMushafNightMode: (Boolean) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onSetMushafZoom: (Float) -> Unit,
    onSetReciter: (Reciter) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetPrayerNotifications: (Boolean) -> Unit,
    onSetDailyQuranReminder: (Boolean) -> Unit,
    onSetSalawatReminder: (Boolean) -> Unit,
    onSetSalawatSchedule: (mode: String, intervalMinutes: Int, customHour: Int, customMinute: Int) -> Unit,
    onReplaySalawatVoice: () -> Unit,
    onStopSalawatVoice: () -> Unit,
    onTestSalawatNotification: () -> Boolean,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasNotificationPermission by remember {
        mutableStateOf(ReminderScheduler.hasNotificationPermission(context))
    }
    var pendingActionAfterPermission by remember { mutableStateOf<(() -> Unit)?>(null) }
    var customPanelExpanded by remember(settings.salawatScheduleMode, settings.salawatIntervalMinutes) {
        mutableStateOf(
            settings.salawatScheduleMode == "custom_time" ||
                settings.salawatIntervalMinutes !in listOf(60, 120, 180)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = ReminderScheduler.hasNotificationPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || ReminderScheduler.hasNotificationPermission(context)
        if (hasNotificationPermission) {
            pendingActionAfterPermission?.invoke()
            Toast.makeText(context, "تم تفعيل إذن الإشعارات بنجاح", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(
                context,
                "يرجى السماح بالإشعارات من إعدادات الهاتف لتعمل التذكيرات تلقائياً",
                Toast.LENGTH_LONG
            ).show()
        }
        pendingActionAfterPermission = null
    }

    fun runWithNotificationPermission(action: () -> Unit) {
        if (ReminderScheduler.hasNotificationPermission(context)) {
            hasNotificationPermission = true
            action()
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pendingActionAfterPermission = action
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            action()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = "${strings.settings} • ${strings.aboutApp}",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Salawat Automatic Voice Reminder System
            item {
                SettingsCard(
                    title = "نظام التذكير بالصلاة على النبي ﷺ",
                    icon = Icons.Rounded.Favorite
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "تفعيل التذكير الصوتي التلقائي",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "يعمل حتى عند إغلاق التطبيق مع تشغيل الصوت التلقائي",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Switch(
                            checked = settings.salawatReminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission { onSetSalawatReminder(true) }
                                } else {
                                    onSetSalawatReminder(false)
                                }
                            },
                            modifier = Modifier.testTag("salawat_reminder_switch")
                        )
                    }

                    if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f))
                                .border(
                                    1.dp,
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f),
                                    RoundedCornerShape(12.dp)
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "إذن الإشعارات غير مفعّل حالياً، ولن تظهر التذكيرات الصوتية حتى يتم منحه.",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("grant_notification_permission_button")
                                ) {
                                    Text("السماح بالإشعارات", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                                TextButton(
                                    onClick = {
                                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                                        }
                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text("إعدادات الهاتف", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    // Preview of the Notification & Voice Script
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldDark))
                            )
                            .border(1.dp, GoldPrimary.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = ReminderScheduler.SALAWAT_NOTIFICATION_BODY,
                            fontFamily = NaskhFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = GoldBright
                        )
                        Text(
                            text = "الصوت المسموع: «${ReminderScheduler.SALAWAT_VOICE_SCRIPT}»",
                            fontFamily = CairoFontFamily,
                            fontSize = 12.sp,
                            color = PureWhite.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "صوت قارئ هادئ ومرخّص مدمج للعمل بدون إنترنت",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = GoldBright.copy(alpha = 0.85f)
                        )
                    }

                    // Schedule Frequency Options
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "تكرار التذكير:",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        val is1h = !customPanelExpanded &&
                            settings.salawatScheduleMode == "interval" &&
                            settings.salawatIntervalMinutes == 60
                        val is2h = !customPanelExpanded &&
                            settings.salawatScheduleMode == "interval" &&
                            settings.salawatIntervalMinutes == 120
                        val is3h = !customPanelExpanded &&
                            settings.salawatScheduleMode == "interval" &&
                            settings.salawatIntervalMinutes == 180

                        FilterChip(
                            selected = is1h,
                            onClick = {
                                customPanelExpanded = false
                                onSetSalawatSchedule("interval", 60, settings.salawatCustomHour, settings.salawatCustomMinute)
                            },
                            label = { Text("كل ساعة", fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("salawat_interval_1h")
                        )
                        FilterChip(
                            selected = is2h,
                            onClick = {
                                customPanelExpanded = false
                                onSetSalawatSchedule("interval", 120, settings.salawatCustomHour, settings.salawatCustomMinute)
                            },
                            label = { Text("كل ساعتين", fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("salawat_interval_2h")
                        )
                        FilterChip(
                            selected = is3h,
                            onClick = {
                                customPanelExpanded = false
                                onSetSalawatSchedule("interval", 180, settings.salawatCustomHour, settings.salawatCustomMinute)
                            },
                            label = { Text("كل ٣ ساعات", fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("salawat_interval_3h")
                        )
                        FilterChip(
                            selected = customPanelExpanded,
                            onClick = { customPanelExpanded = true },
                            label = { Text("تحديد وقت مخصص", fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("salawat_interval_custom")
                        )
                    }

                    if (customPanelExpanded) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = settings.salawatScheduleMode == "interval",
                                    onClick = {
                                        onSetSalawatSchedule(
                                            "interval",
                                            settings.salawatIntervalMinutes,
                                            settings.salawatCustomHour,
                                            settings.salawatCustomMinute
                                        )
                                    },
                                    label = { Text("فترة مخصصة", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                )
                                FilterChip(
                                    selected = settings.salawatScheduleMode == "custom_time",
                                    onClick = {
                                        onSetSalawatSchedule(
                                            "custom_time",
                                            settings.salawatIntervalMinutes,
                                            settings.salawatCustomHour,
                                            settings.salawatCustomMinute
                                        )
                                    },
                                    label = { Text("وقت يومي محدد", fontFamily = CairoFontFamily, fontSize = 12.sp) }
                                )
                            }

                            if (settings.salawatScheduleMode == "interval") {
                                val mins = settings.salawatIntervalMinutes
                                val label = when {
                                    mins % 60 == 0 -> "كل ${mins / 60} ساعة"
                                    mins > 60 -> "كل ${mins / 60} س و ${mins % 60} د"
                                    else -> "كل $mins دقيقة"
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalIconButton(
                                            onClick = {
                                                val next = (mins - 15).coerceAtLeast(15)
                                                onSetSalawatSchedule("interval", next, settings.salawatCustomHour, settings.salawatCustomMinute)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص المدة")
                                        }
                                        FilledTonalIconButton(
                                            onClick = {
                                                val next = (mins + 15).coerceAtMost(720)
                                                onSetSalawatSchedule("interval", next, settings.salawatCustomHour, settings.salawatCustomMinute)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "زيادة المدة")
                                        }
                                    }
                                }
                            } else {
                                val formattedTime = String.format(
                                    Locale.US,
                                    "%02d:%02d",
                                    settings.salawatCustomHour,
                                    settings.salawatCustomMinute
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "الوقت اليومي: $formattedTime",
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        FilledTonalIconButton(
                                            onClick = {
                                                val nextHour = (settings.salawatCustomHour + 23) % 24
                                                onSetSalawatSchedule("custom_time", settings.salawatIntervalMinutes, nextHour, settings.salawatCustomMinute)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الساعة")
                                        }
                                        Text("س", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                        FilledTonalIconButton(
                                            onClick = {
                                                val nextHour = (settings.salawatCustomHour + 1) % 24
                                                onSetSalawatSchedule("custom_time", settings.salawatIntervalMinutes, nextHour, settings.salawatCustomMinute)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "زيادة الساعة")
                                        }
                                        Spacer(Modifier.width(4.dp))
                                        FilledTonalIconButton(
                                            onClick = {
                                                val nextMin = (settings.salawatCustomMinute + 55) % 60
                                                onSetSalawatSchedule("custom_time", settings.salawatIntervalMinutes, settings.salawatCustomHour, nextMin)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "إنقاص الدقائق")
                                        }
                                        Text("د", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                        FilledTonalIconButton(
                                            onClick = {
                                                val nextMin = (settings.salawatCustomMinute + 5) % 60
                                                onSetSalawatSchedule("custom_time", settings.salawatIntervalMinutes, settings.salawatCustomHour, nextMin)
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "زيادة الدقائق")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Replay Voice & Test Notification Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isSalawatVoicePlaying) onStopSalawatVoice() else onReplaySalawatVoice()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldDeep,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("replay_salawat_voice_button")
                        ) {
                            Icon(
                                imageVector = if (isSalawatVoicePlaying) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                contentDescription = "الاستماع إلى الصوت مرة أخرى",
                                tint = GoldBright,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSalawatVoicePlaying) "إيقاف الصوت" else "الاستماع إلى الصوت مرة أخرى",
                                fontFamily = CairoFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                runWithNotificationPermission {
                                    val posted = onTestSalawatNotification()
                                    if (posted) {
                                        Toast.makeText(
                                            context,
                                            "تم إرسال إشعار الصلاة على النبي ﷺ",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("test_salawat_notification_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = "تجربة الإشعار",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "تجربة الإشعار",
                                fontFamily = CairoFontFamily,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // General Prayer & Quran Notifications
            item {
                SettingsCard(title = strings.notifications, icon = Icons.Rounded.Notifications) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.prayerNotifications, fontFamily = CairoFontFamily, fontSize = 14.sp)
                        Switch(
                            checked = settings.prayerNotificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission { onSetPrayerNotifications(true) }
                                } else {
                                    onSetPrayerNotifications(false)
                                }
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("تذكير يومي بقراءة القرآن", fontFamily = CairoFontFamily, fontSize = 14.sp)
                        Switch(
                            checked = settings.dailyQuranReminderEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    runWithNotificationPermission { onSetDailyQuranReminder(true) }
                                } else {
                                    onSetDailyQuranReminder(false)
                                }
                            }
                        )
                    }
                }
            }

            // Font Size & Mushaf Page Zoom
            item {
                SettingsCard(title = strings.fontSize, icon = Icons.Rounded.FormatSize) {
                    Text(
                        text = "﴿ بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴾ (${settings.fontSizeSp.toInt()} sp)",
                        fontFamily = AmiriFontFamily,
                        fontSize = settings.fontSizeSp.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                    Slider(
                        value = settings.fontSizeSp,
                        onValueChange = onSetFontSize,
                        valueRange = 18f..36f
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.ZoomIn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("${strings.mushafZoom}: ${(settings.mushafZoom * 100).toInt()}%", fontFamily = CairoFontFamily, fontSize = 13.sp)
                    }
                    Slider(
                        value = settings.mushafZoom,
                        onValueChange = onSetMushafZoom,
                        valueRange = 1.0f..2.0f
                    )
                }
            }

            // Theme & Night Mode
            item {
                SettingsCard(title = strings.nightMode, icon = Icons.Rounded.DarkMode) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("system" to "تلقائي", "light" to strings.dayMode, "dark" to strings.nightMode).forEach { (mode, lbl) ->
                            FilterChip(
                                selected = settings.darkThemeMode == mode,
                                onClick = { onSetDarkThemeMode(mode) },
                                label = { Text(lbl, fontFamily = CairoFontFamily) }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("الوضع الليلي للمصحف الشريف", fontFamily = CairoFontFamily, fontSize = 14.sp)
                        Switch(
                            checked = settings.mushafNightMode,
                            onCheckedChange = onSetMushafNightMode
                        )
                    }
                }
            }

            // Language (Arabic / English)
            item {
                SettingsCard(title = strings.language, icon = Icons.Rounded.Language) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = settings.languageCode == "ar",
                            onClick = { onSetLanguage("ar") },
                            label = { Text(strings.arabicLang, fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("lang_ar_chip")
                        )
                        FilterChip(
                            selected = settings.languageCode == "en",
                            onClick = { onSetLanguage("en") },
                            label = { Text(strings.englishLang, fontFamily = CairoFontFamily) },
                            modifier = Modifier.testTag("lang_en_chip")
                        )
                    }
                }
            }

            // Default Reciter Selection
            item {
                SettingsCard(title = strings.selectReciter, icon = Icons.Rounded.RecordVoiceOver) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        RecitersCatalog.all.forEach { reciter ->
                            val selected = reciter.id == settings.selectedReciterId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) EmeraldDeep else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .clickable { onSetReciter(reciter) }
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = reciter.nameAr,
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface
                                )
                                if (selected) {
                                    Text("مُختار", fontFamily = CairoFontFamily, fontSize = 11.sp, color = GoldBright)
                                }
                            }
                        }
                    }
                }
            }

            // Offline Capability Status
            item {
                SettingsCard(title = "الاستخدام دون إنترنت", icon = Icons.Rounded.OfflinePin) {
                    Text(
                        text = strings.offlineReady,
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "السور الصوتية المحمّلة على الجهاز: $downloadedSurahsCount",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Share App via Android Share Sheet & Remote Config (share_app_url)
            item {
                SettingsCard(title = "مشاركة التطبيق", icon = Icons.Rounded.Share) {
                    Text(
                        text = "ساهم في نشر كتاب الله وشارك تطبيق «القرآن الكريم» مع الأهل والأصدقاء لتكون لك صدقة جارية.",
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            val shareUrl = FirebaseRemoteControlManager.getShareAppUrl(context)
                            val promoText = FirebaseRemoteControlManager.buildShareAppMessage(shareUrl)
                            FirebaseRemoteControlManager.logEvent(
                                context,
                                FirebaseAnalytics.Event.SHARE,
                                Bundle().apply {
                                    putString(FirebaseAnalytics.Param.CONTENT_TYPE, "app_share")
                                    putString(FirebaseAnalytics.Param.ITEM_ID, shareUrl)
                                }
                            )
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, strings.appName)
                                putExtra(Intent.EXTRA_TEXT, promoText)
                            }
                            try {
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "مشاركة تطبيق القرآن الكريم")
                                )
                            } catch (_: Exception) {
                                Toast.makeText(
                                    context,
                                    "تعذّر فتح نافذة المشاركة على هذا الجهاز",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmeraldDeep,
                            contentColor = PureWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("share_app_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "مشاركة التطبيق",
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "مشاركة التطبيق",
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Section 13: Credits, Cover Showcase & Sadaqah Jariyah
            item {
                Card(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .testTag("about_credits_card"),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianBlack)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldDark, ObsidianBlack)))
                            .border(1.5.dp, GoldPrimary, RoundedCornerShape(22.dp))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .border(2.dp, GoldBright, RoundedCornerShape(24.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_mushaf_icon_cover),
                                contentDescription = strings.appName,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Text(
                            text = strings.developerTitle,
                            fontFamily = AmiriFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = GoldBright
                        )
                        GoldenOrnamentalDivider(color = GoldPrimary.copy(alpha = 0.6f))
                        Text(
                            text = strings.developerName,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = PureWhite,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.sadaqahText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 20.sp,
                            lineHeight = 32.sp,
                            color = GoldBright,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(18.dp)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            content()
        }
    }
}
