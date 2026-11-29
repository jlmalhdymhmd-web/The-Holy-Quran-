package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.UserSettings
import com.example.data.model.DailyInspiration
import com.example.data.model.PrayerSchedule
import com.example.data.model.Surah
import com.example.data.model.toArabicDigits
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.CrescentAndStarsOrnament
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldRich
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IslamicGeometricOverlay
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.PureWhite
import com.example.ui.theme.UthmanicHafsFontFamily

private data class HomeMenuButton(
    val tag: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isAccent: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    settings: UserSettings,
    surahs: List<Surah>,
    dailyInspiration: DailyInspiration?,
    prayerSchedule: PrayerSchedule,
    onReadQuran: () -> Unit,
    onResumeLastRead: (Int, Int, Int) -> Unit,
    onListenQuran: () -> Unit,
    onOpenAdhkar: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenHadiths: () -> Unit,
    onOpenTasbih: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenSearchAndFavorites: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val lastSurah = surahs.getOrNull(settings.lastReadSurah - 1)

    val mainActions = listOf(
        HomeMenuButton(
            tag = "btn_read_quran",
            title = strings.readQuran,
            subtitle = strings.surahsCount,
            icon = Icons.Rounded.MenuBook,
            isAccent = true,
            onClick = onReadQuran
        ),
        HomeMenuButton(
            tag = "btn_listen_quran",
            title = strings.listenQuran,
            subtitle = "٥ قراء مشهورين",
            icon = Icons.Rounded.Headphones,
            isAccent = true,
            onClick = onListenQuran
        ),
        HomeMenuButton(
            tag = "btn_adhkar",
            title = strings.adhkar,
            subtitle = "الصباح والمساء والنوم",
            icon = Icons.Rounded.WbSunny,
            onClick = onOpenAdhkar
        ),
        HomeMenuButton(
            tag = "btn_duas",
            title = strings.duas,
            subtitle = "أدعية القرآن والسنة",
            icon = Icons.Rounded.VolunteerActivism,
            onClick = onOpenDuas
        ),
        HomeMenuButton(
            tag = "btn_hadiths",
            title = strings.hadiths,
            subtitle = "البخاري ومسلم والنووية",
            icon = Icons.Rounded.AutoStories,
            onClick = onOpenHadiths
        ),
        HomeMenuButton(
            tag = "btn_tasbih",
            title = strings.tasbih,
            subtitle = "عدّاد وحفظ التسبيحات",
            icon = Icons.Rounded.Fingerprint,
            onClick = onOpenTasbih
        ),
        HomeMenuButton(
            tag = "btn_prayer_times",
            title = strings.prayerTimes,
            subtitle = "${prayerSchedule.nextPrayerNameAr} • ${prayerSchedule.nextPrayerRemaining}",
            icon = Icons.Rounded.AccessTime,
            onClick = onOpenPrayerTimes
        ),
        HomeMenuButton(
            tag = "btn_qibla",
            title = strings.qiblaDirection,
            subtitle = prayerSchedule.city.nameAr,
            icon = Icons.Rounded.Explore,
            onClick = onOpenQibla
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicGeometricOverlay(
            modifier = Modifier.fillMaxSize(),
            lineColor = GoldPrimary.copy(alpha = 0.05f)
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 640.dp
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1-5: Top Real Mushaf Hero Header + Title + 3 Tasbih Phrases
                item {
                    HomeHeroHeader(
                        title = strings.appName,
                        subhanAllah = strings.subhanAllah,
                        alhamdulillah = strings.alhamdulillah,
                        allahuAkbar = strings.allahuAkbar,
                        hijriDate = prayerSchedule.hijriDateAr,
                        onOpenSearch = onOpenSearchAndFavorites,
                        onOpenSettings = onOpenSettings
                    )
                }

                // Resume Last Read Banner
                item {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        ResumeReadingCard(
                            surahName = lastSurah?.nameAr ?: "سُورَةُ ٱلْفَاتِحَةِ",
                            pageNumber = settings.lastReadPage,
                            ayahNumber = settings.lastReadAyah,
                            title = strings.continueReading,
                            onClick = {
                                onResumeLastRead(
                                    settings.lastReadPage,
                                    settings.lastReadSurah,
                                    settings.lastReadAyah
                                )
                            }
                        )
                    }
                }

                // 6-13: 8 Core Action Buttons Grid (2 cols handheld, 4 cols tablet)
                item {
                    val cols = if (isWide) 4 else 2
                    val rows = mainActions.chunked(cols)
                    Column(
                        modifier = Modifier
                            .widthIn(max = 820.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEach { btn ->
                                    HomeActionCard(
                                        button = btn,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cols - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                // Quick utility pills: Search & Favorites & About
                item {
                    Row(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        UtilityPillButton(
                            icon = Icons.Rounded.Search,
                            label = strings.search,
                            tag = "btn_home_search",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenSearchAndFavorites
                        )
                        UtilityPillButton(
                            icon = Icons.Rounded.Favorite,
                            label = strings.favoritesAndBookmarks,
                            tag = "btn_home_favorites",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenSearchAndFavorites
                        )
                        UtilityPillButton(
                            icon = Icons.Rounded.Info,
                            label = strings.aboutApp,
                            tag = "btn_home_about",
                            modifier = Modifier.weight(1f),
                            onClick = onOpenSettings
                        )
                    }
                }

                // Section 9: Daily Quran & Inspiration + Reminders
                if (dailyInspiration != null) {
                    item {
                        DailyInspirationSection(
                            inspiration = dailyInspiration,
                            onReadAyahInMushaf = {
                                onResumeLastRead(
                                    dailyInspiration.ayah.page,
                                    dailyInspiration.ayah.surahNumber,
                                    dailyInspiration.ayah.numberInSurah
                                )
                            },
                            onOpenHadiths = onOpenHadiths,
                            onOpenDuas = onOpenDuas,
                            onOpenAdhkar = onOpenAdhkar
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeHeroHeader(
    title: String,
    subhanAllah: String,
    alhamdulillah: String,
    allahuAkbar: String,
    hijriDate: String,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianBlack, EmeraldDark, EmeraldDeep)
                )
            )
    ) {
        // Real Mushaf Image at the top of the screen
        Image(
            painter = painterResource(id = R.drawable.img_mushaf_hero),
            contentDescription = stringResource(R.string.cd_mushaf_hero),
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(275.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ObsidianBlack.copy(alpha = 0.65f),
                            EmeraldDark.copy(alpha = 0.35f),
                            ObsidianBlack.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CrescentAndStarsOrnament(modifier = Modifier.size(30.dp), color = GoldBright)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = hijriDate,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = GoldBright
                    )
                }
                Row {
                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_top_search")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = GoldBright
                        )
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_top_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Settings",
                            tint = GoldBright
                        )
                    }
                }
            }

            Spacer(Modifier.height(66.dp))

            Text(
                text = title,
                fontFamily = AmiriFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 36.sp,
                color = GoldBright,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(10.dp))

            // 3 Required Tasbih Phrases prominently displayed
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(ObsidianBlack.copy(alpha = 0.72f))
                    .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DhikrChipText(subhanAllah, Modifier.weight(1f))
                Text("✦", color = GoldPrimary, fontSize = 12.sp)
                DhikrChipText(alhamdulillah, Modifier.weight(1.15f))
                Text("✦", color = GoldPrimary, fontSize = 12.sp)
                DhikrChipText(allahuAkbar, Modifier.weight(0.85f))
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun DhikrChipText(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        fontFamily = AmiriFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        color = PureWhite,
        textAlign = TextAlign.Center,
        maxLines = 2,
        modifier = modifier.padding(horizontal = 2.dp)
    )
}

@Composable
private fun ResumeReadingCard(
    surahName: String,
    pageNumber: Int,
    ayahNumber: Int,
    title: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("btn_resume_reading"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = EmeraldDeep),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IslamicStarBadge(
                text = pageNumber.toArabicDigits(),
                size = 46.dp,
                tint = GoldBright,
                textColor = PureWhite
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = GoldBright
                )
                Text(
                    text = "$surahName • آية ${ayahNumber.toArabicDigits()} • صفحة ${pageNumber.toArabicDigits()}",
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = 18.sp,
                    color = PureWhite
                )
            }
            Icon(
                imageVector = Icons.Rounded.Bookmark,
                contentDescription = null,
                tint = GoldBright
            )
        }
    }
}

@Composable
private fun HomeActionCard(
    button: HomeMenuButton,
    modifier: Modifier = Modifier
) {
    val containerColor = if (button.isAccent) {
        EmeraldRich
    } else {
        MaterialTheme.colorScheme.surface
    }
    val titleColor = if (button.isAccent) PureWhite else MaterialTheme.colorScheme.onSurface
    val subColor = if (button.isAccent) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant
    val borderColor = if (button.isAccent) GoldPrimary else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .height(112.dp)
            .clip(RoundedCornerShape(18.dp))
            .border(1.dp, borderColor.copy(alpha = 0.7f), RoundedCornerShape(18.dp))
            .clickable(onClick = button.onClick)
            .testTag(button.tag),
        color = containerColor,
        tonalElevation = 2.dp,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(
                            if (button.isAccent) GoldPrimary.copy(alpha = 0.2f)
                            else MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = button.icon,
                        contentDescription = button.title,
                        tint = if (button.isAccent) GoldBright else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IslamicStarBadge(
                    size = 18.dp,
                    tint = GoldPrimary.copy(alpha = 0.45f)
                )
            }
            Column {
                Text(
                    text = button.title,
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = titleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = button.subtitle,
                    fontFamily = CairoFontFamily,
                    fontSize = 11.sp,
                    color = subColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun UtilityPillButton(
    icon: ImageVector,
    label: String,
    tag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = CairoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DailyInspirationSection(
    inspiration: DailyInspiration,
    onReadAyahInMushaf: () -> Unit,
    onOpenHadiths: () -> Unit,
    onOpenDuas: () -> Unit,
    onOpenAdhkar: () -> Unit
) {
    val strings = LocalAppStrings.current
    Column(
        modifier = Modifier
            .widthIn(max = 720.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IslamicStarBadge(size = 24.dp, tint = GoldPrimary)
            Spacer(Modifier.width(8.dp))
            Text(
                text = strings.dailySection,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Daily Reminders Banner (Quran + Salawat)
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = ObsidianElevated)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GoldPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = GoldBright,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.dailyQuranReminder,
                        color = PureWhite,
                        fontFamily = CairoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = strings.dailySalawatReminder,
                    color = GoldBright,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp
                )
            }
        }

        // Ayah of the Day
        DailyQuoteCard(
            badge = strings.verseOfTheDay,
            body = inspiration.ayah.text,
            footer = "${inspiration.ayah.surahNameAr} • آية ${inspiration.ayah.numberInSurah.toArabicDigits()}",
            isQuranFont = true,
            onClick = onReadAyahInMushaf
        )

        // Hadith of the Day
        DailyQuoteCard(
            badge = strings.hadithOfTheDay,
            body = inspiration.hadith.textAr,
            footer = inspiration.hadith.sourceAndGradeAr,
            isQuranFont = false,
            onClick = onOpenHadiths
        )

        // Dua of the Day
        DailyQuoteCard(
            badge = strings.duaOfTheDay,
            body = inspiration.dua.textAr,
            footer = "${inspiration.dua.titleAr} • ${inspiration.dua.referenceAr}",
            isQuranFont = false,
            onClick = onOpenDuas
        )

        // Dhikr of the Day
        DailyQuoteCard(
            badge = strings.dhikrOfTheDay,
            body = inspiration.dhikr.textAr,
            footer = inspiration.dhikr.virtueAr,
            isQuranFont = false,
            onClick = onOpenAdhkar
        )
    }
}

@Composable
private fun DailyQuoteCard(
    badge: String,
    body: String,
    footer: String,
    isQuranFont: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = badge,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                text = body,
                fontFamily = if (isQuranFont) UthmanicHafsFontFamily else NaskhFontFamily,
                fontSize = if (isQuranFont) 22.sp else 17.sp,
                lineHeight = if (isQuranFont) 40.sp else 30.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = footer,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
