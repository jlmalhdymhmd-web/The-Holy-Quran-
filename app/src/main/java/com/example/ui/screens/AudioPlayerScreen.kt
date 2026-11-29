package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.model.Reciter
import com.example.data.model.RecitersCatalog
import com.example.data.model.Surah
import com.example.data.model.toArabicDigits
import com.example.data.repository.QuranRepository
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite
import java.util.Locale

private fun formatMillis(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

@Composable
fun AudioPlayerScreen(
    surahs: List<Surah>,
    audioState: AudioPlaybackState,
    downloadedKeys: Set<String>,
    onSelectReciter: (Reciter) -> Unit,
    onPlaySurah: (Surah, Int, Boolean) -> Unit,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPrevAyah: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSkipBy: (Long) -> Unit,
    onSetRepeatCount: (Int) -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetVolume: (Float) -> Unit,
    onDownloadSurah: (Surah) -> Unit,
    onDeleteDownload: (String, Int) -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var ayahPickerSurah by remember { mutableStateOf<Surah?>(null) }

    val activeSurah = surahs.getOrNull(audioState.currentSurahNumber - 1)
    val activeDlKey = "${audioState.reciter.id}:${audioState.currentSurahNumber}"
    val activeIsDownloaded = downloadedKeys.contains(activeDlKey)
    val activeDlProgress = audioState.downloadProgress[activeDlKey]

    val filteredSurahs = remember(surahs, searchQuery) {
        val norm = QuranRepository.normalizeArabic(searchQuery)
        if (norm.isBlank()) surahs
        else surahs.filter {
            QuranRepository.normalizeArabic(it.nameAr).contains(norm) ||
                it.nameEn.contains(searchQuery.trim(), ignoreCase = true) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = strings.listenQuran,
            subtitle = audioState.reciter.nameAr,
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
            // Active Now Playing Card with SeekBar & Download Real Sheikh Audio
            item {
                Card(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianBlack)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDark, ObsidianBlack)))
                            .border(1.dp, GoldPrimary.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = null, tint = GoldBright)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = audioState.currentSurahNameAr,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                color = PureWhite
                            )
                        }
                        Text(
                            text = if (audioState.isFullSurahStream) {
                                "تلاوة متصلة للسورة كاملة • ${audioState.reciter.nameAr}"
                            } else {
                                "الآية ${audioState.currentAyahNumber.toArabicDigits()} من ${audioState.totalAyahsInSurah.toArabicDigits()} • ${audioState.reciter.nameAr}"
                            },
                            fontFamily = CairoFontFamily,
                            fontSize = 13.sp,
                            color = GoldBright
                        )

                        if (audioState.errorMessage != null) {
                            Spacer(Modifier.height(8.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable(onClick = onClearError)
                            ) {
                                Text(
                                    text = audioState.errorMessage,
                                    color = PureWhite,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Real Audio SeekBar + Time
                        if (audioState.durationMs > 0L) {
                            Spacer(Modifier.height(10.dp))
                            Slider(
                                value = audioState.positionMs.toFloat().coerceIn(0f, audioState.durationMs.toFloat()),
                                onValueChange = { onSeekTo(it.toLong()) },
                                valueRange = 0f..audioState.durationMs.toFloat(),
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldBright,
                                    activeTrackColor = GoldPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(formatMillis(audioState.positionMs), color = GoldBright, fontSize = 11.sp, fontFamily = CairoFontFamily)
                                Text(formatMillis(audioState.durationMs), color = PureWhite.copy(alpha = 0.7f), fontSize = 11.sp, fontFamily = CairoFontFamily)
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        // Transport Controls
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = onPrevAyah) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = PureWhite, modifier = Modifier.size(30.dp))
                            }
                            if (audioState.isFullSurahStream) {
                                IconButton(onClick = { onSkipBy(-10_000L) }) {
                                    Icon(Icons.Rounded.Replay10, contentDescription = "-10s", tint = GoldBright, modifier = Modifier.size(28.dp))
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(GoldPrimary)
                                    .clickable {
                                        if (audioState.isPlaying || audioState.isLoading) {
                                            onTogglePlayPause()
                                        } else {
                                            val cur = activeSurah ?: surahs.firstOrNull()
                                            if (cur != null) onPlaySurah(cur, audioState.currentAyahNumber, true)
                                        }
                                    }
                                    .testTag("audio_play_pause_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (audioState.isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = ObsidianBlack,
                                        strokeWidth = 2.5.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = if (audioState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = "Play or Pause",
                                        tint = ObsidianBlack,
                                        modifier = Modifier.size(34.dp)
                                    )
                                }
                            }
                            if (audioState.isFullSurahStream) {
                                IconButton(onClick = { onSkipBy(10_000L) }) {
                                    Icon(Icons.Rounded.Forward10, contentDescription = "+10s", tint = GoldBright, modifier = Modifier.size(28.dp))
                                }
                            }
                            IconButton(onClick = onNextAyah) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = PureWhite, modifier = Modifier.size(30.dp))
                            }
                        }

                        // Download Active Surah Button right in Player Card
                        if (activeSurah != null) {
                            Spacer(Modifier.height(10.dp))
                            if (activeDlProgress != null) {
                                LinearProgressIndicator(
                                    progress = { activeDlProgress },
                                    color = GoldBright,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = "جارٍ تنزيل صوت ${audioState.reciter.nameAr}: ${(activeDlProgress * 100).toInt()}%",
                                    color = GoldBright,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp
                                )
                            } else if (activeIsDownloaded) {
                                OutlinedButton(
                                    onClick = { onDeleteDownload(audioState.reciter.id, activeSurah.number) },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("السورة محمّلة بصوت الشيخ (تعمل دون إنترنت)", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            } else {
                                Button(
                                    onClick = { onDownloadSurah(activeSurah) },
                                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = GoldBright)
                                ) {
                                    Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("تنزيل صوت الشيخ لهذه السورة (MP3)", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        // Repeat Ayah for Memorization (Hifz)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Repeat, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.repeatAyah, color = PureWhite, fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(1 to "١×", 2 to "٢×", 3 to "٣×", 5 to "٥×", -1 to "∞").forEach { (cnt, lbl) ->
                                    FilterChip(
                                        selected = audioState.repeatCountPerAyah == cnt,
                                        onClick = { onSetRepeatCount(cnt) },
                                        label = { Text(lbl, fontSize = 11.sp, fontFamily = CairoFontFamily) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldPrimary,
                                            selectedLabelColor = ObsidianBlack,
                                            labelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }

                        // Speed Control
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, tint = GoldBright, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(strings.speed, color = PureWhite, fontFamily = CairoFontFamily, fontSize = 12.sp)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf(0.75f to "٠.٧٥×", 1.0f to "١×", 1.25f to "١.٢٥×", 1.5f to "١.٥×").forEach { (spd, lbl) ->
                                    FilterChip(
                                        selected = kotlin.math.abs(audioState.playbackSpeed - spd) < 0.05f,
                                        onClick = { onSetSpeed(spd) },
                                        label = { Text(lbl, fontSize = 11.sp, fontFamily = CairoFontFamily) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = GoldPrimary,
                                            selectedLabelColor = ObsidianBlack,
                                            labelColor = PureWhite
                                        )
                                    )
                                }
                            }
                        }

                        // Volume Slider
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = strings.volume, tint = GoldBright, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Slider(
                                value = audioState.volume,
                                onValueChange = onSetVolume,
                                colors = SliderDefaults.colors(
                                    thumbColor = GoldBright,
                                    activeTrackColor = GoldPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Reciters Selector (5 Famous Reciters)
            item {
                Column(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                ) {
                    Text(
                        text = strings.selectReciter,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(RecitersCatalog.all, key = { it.id }) { reciter ->
                            val selected = reciter.id == audioState.reciter.id
                            Surface(
                                modifier = Modifier
                                    .width(205.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) GoldPrimary else MaterialTheme.colorScheme.outline,
                                        shape = RoundedCornerShape(16.dp)
                                    )
                                    .clickable { onSelectReciter(reciter) }
                                    .testTag("reciter_card_${reciter.id}"),
                                color = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = reciter.nameAr,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = if (selected) PureWhite else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = reciter.styleAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 11.sp,
                                        color = if (selected) GoldBright else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Surah Search
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث عن سورة للاستماع أو تنزيل صوت الشيخ...", fontFamily = CairoFontFamily) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                )
            }

            // 114 Surahs Playback + Offline Download List
            items(filteredSurahs, key = { it.number }) { surah ->
                val dlKey = "${audioState.reciter.id}:${surah.number}"
                val isDownloaded = downloadedKeys.contains(dlKey)
                val progress = audioState.downloadProgress[dlKey]
                val isCurrent = audioState.currentSurahNumber == surah.number

                Surface(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            1.dp,
                            if (isCurrent) GoldPrimary else MaterialTheme.colorScheme.outline,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable { onPlaySurah(surah, 1, true) },
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IslamicStarBadge(
                                text = surah.number.toArabicDigits(),
                                size = 40.dp,
                                tint = GoldPrimary,
                                textColor = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = surah.nameAr,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp
                                )
                                Text(
                                    text = "${surah.ayahCount.toArabicDigits()} آية • ${if (isDownloaded) "محمّلة ✓ دون إنترنت" else "MP3 بصوت ${audioState.reciter.nameAr}"}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 11.sp,
                                    color = if (isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TextButton(onClick = { ayahPickerSurah = surah }) {
                                Text("آية", fontFamily = CairoFontFamily, fontSize = 11.sp)
                            }
                            if (isDownloaded) {
                                IconButton(onClick = { onDeleteDownload(audioState.reciter.id, surah.number) }) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = strings.downloadedOffline,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else if (progress != null) {
                                CircularProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.size(26.dp),
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                IconButton(onClick = { onDownloadSurah(surah) }) {
                                    Icon(
                                        Icons.Rounded.CloudDownload,
                                        contentDescription = strings.downloadOffline,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(onClick = { onPlaySurah(surah, 1, true) }) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Play Surah",
                                    tint = GoldPrimary
                                )
                            }
                        }
                        if (progress != null) {
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    val pickerSurah = ayahPickerSurah
    if (pickerSurah != null) {
        var ayahNum by remember { mutableIntStateOf(1) }
        AlertDialog(
            onDismissRequest = { ayahPickerSurah = null },
            title = { Text("تشغيل آية محددة من ${pickerSurah.nameAr}", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "اختر رقم الآية (١ إلى ${pickerSurah.ayahCount.toArabicDigits()}): ${ayahNum.toArabicDigits()}",
                        fontFamily = CairoFontFamily
                    )
                    Slider(
                        value = ayahNum.toFloat(),
                        onValueChange = { ayahNum = it.toInt().coerceIn(1, pickerSurah.ayahCount) },
                        valueRange = 1f..pickerSurah.ayahCount.toFloat().coerceAtLeast(1f)
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onPlaySurah(pickerSurah, ayahNum, false)
                    ayahPickerSurah = null
                }) {
                    Text("تشغيل الآية فقط", fontFamily = CairoFontFamily)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    onPlaySurah(pickerSurah, ayahNum, true)
                    ayahPickerSurah = null
                }) {
                    Text("بدء التلاوة منها", fontFamily = CairoFontFamily)
                }
            }
        )
    }
}
