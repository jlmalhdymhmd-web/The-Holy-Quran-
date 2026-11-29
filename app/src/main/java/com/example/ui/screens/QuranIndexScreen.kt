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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.model.Surah
import com.example.data.model.toArabicDigits
import com.example.data.repository.QuranRepository
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.UthmanicHafsFontFamily
import kotlinx.coroutines.launch

@Composable
fun QuranIndexScreen(
    surahs: List<Surah>,
    bookmarks: List<BookmarkEntity>,
    onBack: () -> Unit,
    onOpenPage: (page: Int, surah: Int, ayah: Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    getJuzStartPage: suspend (Int) -> Int
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var selectedTab by remember { mutableIntStateOf(0) }
    var revelationFilter by remember { mutableIntStateOf(0) } // 0 = All, 1 = Meccan, 2 = Medinan
    var searchQuery by remember { mutableStateOf("") }
    var showJumpDialog by remember { mutableStateOf(false) }

    val filteredSurahs = remember(surahs, revelationFilter, searchQuery) {
        val norm = QuranRepository.normalizeArabic(searchQuery)
        surahs.filter { s ->
            val matchType = when (revelationFilter) {
                1 -> s.isMeccan
                2 -> !s.isMeccan
                else -> true
            }
            val matchSearch = norm.isBlank() ||
                QuranRepository.normalizeArabic(s.nameAr).contains(norm) ||
                s.nameEn.contains(searchQuery.trim(), ignoreCase = true) ||
                s.number.toString() == searchQuery.trim()
            matchType && matchSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = strings.readQuran,
            subtitle = strings.surahsCount,
            onBack = onBack,
            actions = {
                TextButton(
                    onClick = { showJumpDialog = true },
                    modifier = Modifier.testTag("btn_open_jump_dialog")
                ) {
                    Text(
                        text = strings.jumpToPageOrAyah,
                        color = GoldPrimary,
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.surahTab, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.juzTab, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = { selectedTab = 2 },
                text = { Text("${strings.bookmarksTab} (${bookmarks.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            when (selectedTab) {
                0 -> {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize()
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("ابحث باسم السورة أو رقمها...", fontFamily = CairoFontFamily) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("surah_search_input")
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = revelationFilter == 0,
                                onClick = { revelationFilter = 0 },
                                label = { Text("${strings.allFilter} (١١٤)", fontFamily = CairoFontFamily) }
                            )
                            FilterChip(
                                selected = revelationFilter == 1,
                                onClick = { revelationFilter = 1 },
                                label = { Text(strings.meccan, fontFamily = CairoFontFamily) }
                            )
                            FilterChip(
                                selected = revelationFilter == 2,
                                onClick = { revelationFilter = 2 },
                                label = { Text(strings.medinan, fontFamily = CairoFontFamily) }
                            )
                        }

                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                SurahIndexRow(
                                    surah = surah,
                                    onClick = { onOpenPage(surah.startPage, surah.number, 1) }
                                )
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier
                            .widthIn(max = 720.dp)
                            .fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items((1..30).toList()) { juz ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                    .clickable {
                                        scope.launch {
                                            val startPage = getJuzStartPage(juz)
                                            onOpenPage(startPage, 0, 0)
                                        }
                                    },
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IslamicStarBadge(
                                        text = juz.toArabicDigits(),
                                        size = 42.dp,
                                        tint = GoldPrimary,
                                        textColor = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = "${strings.juzLabel} ${juz.toArabicDigits()}",
                                        fontFamily = AmiriFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (bookmarks.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Rounded.Bookmark,
                                    contentDescription = null,
                                    tint = GoldPrimary,
                                    modifier = Modifier.size(56.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "لا توجد علامات مرجعية محفوظة بعد",
                                    fontFamily = CairoFontFamily,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "اضغط على أي آية أثناء القراءة لحفظها هنا",
                                    fontFamily = CairoFontFamily,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(bookmarks, key = { it.key }) { bm ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                        .clickable { onOpenPage(bm.pageNumber, bm.surahNumber, bm.ayahNumber) },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IslamicStarBadge(
                                            text = bm.pageNumber.toArabicDigits(),
                                            size = 40.dp,
                                            tint = GoldPrimary,
                                            textColor = MaterialTheme.colorScheme.primary
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${bm.surahNameAr} • آية ${bm.ayahNumber.toArabicDigits()}",
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = bm.ayahSnippet,
                                                fontFamily = UthmanicHafsFontFamily,
                                                fontSize = 17.sp,
                                                maxLines = 2
                                            )
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.key) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.removeBookmark,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showJumpDialog) {
        JumpToLocationDialog(
            surahs = surahs,
            onDismiss = { showJumpDialog = false },
            onJumpToPage = { page ->
                showJumpDialog = false
                onOpenPage(page.coerceIn(1, 604), 0, 0)
            },
            onJumpToSurahAyah = { surahNum, ayahNum ->
                showJumpDialog = false
                val s = surahs.getOrNull(surahNum - 1)
                val targetAyah = s?.ayahs?.getOrNull((ayahNum - 1).coerceIn(0, (s.ayahCount - 1).coerceAtLeast(0)))
                val page = targetAyah?.page ?: s?.startPage ?: 1
                onOpenPage(page, surahNum, targetAyah?.numberInSurah ?: 1)
            }
        )
    }
}

@Composable
private fun SurahIndexRow(
    surah: Surah,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("surah_row_${surah.number}"),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IslamicStarBadge(
                text = surah.number.toArabicDigits(),
                size = 44.dp,
                tint = GoldPrimary,
                textColor = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = surah.nameAr,
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = 21.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${if (surah.isMeccan) strings.meccan else strings.medinan} • ${surah.ayahCount.toArabicDigits()} آية • ${strings.pageLabel} ${surah.startPage.toArabicDigits()}",
                    fontFamily = CairoFontFamily,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = surah.nameEn,
                fontFamily = CairoFontFamily,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun JumpToLocationDialog(
    surahs: List<Surah>,
    onDismiss: () -> Unit,
    onJumpToPage: (Int) -> Unit,
    onJumpToSurahAyah: (Int, Int) -> Unit
) {
    var pageInput by remember { mutableStateOf("") }
    var surahInput by remember { mutableStateOf("1") }
    var ayahInput by remember { mutableStateOf("1") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("الانتقال السريع", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("الانتقال إلى رقم الصفحة (١ - ٦٠٤):", fontFamily = CairoFontFamily, fontSize = 13.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = pageInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) pageInput = it },
                        label = { Text("الصفحة", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            val p = pageInput.toIntOrNull()
                            if (p != null) onJumpToPage(p)
                        }
                    ) {
                        Text("فتح", fontFamily = CairoFontFamily)
                    }
                }

                Text("أو الانتقال برقم السورة (١ - ١١٤) والآية:", fontFamily = CairoFontFamily, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = surahInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) surahInput = it },
                        label = { Text("رقم السورة", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ayahInput,
                        onValueChange = { if (it.all { ch -> ch.isDigit() }) ayahInput = it },
                        label = { Text("رقم الآية", fontFamily = CairoFontFamily) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                val sNum = surahInput.toIntOrNull()?.coerceIn(1, 114) ?: 1
                val sName = surahs.getOrNull(sNum - 1)?.nameAr ?: ""
                if (sName.isNotEmpty()) {
                    Text(
                        text = "$sName (${surahs.getOrNull(sNum - 1)?.ayahCount ?: 0} آية)",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val s = surahInput.toIntOrNull()?.coerceIn(1, 114) ?: 1
                    val a = ayahInput.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    onJumpToSurahAyah(s, a)
                }
            ) {
                Text("انتقال للآية", fontFamily = CairoFontFamily)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إغلاق", fontFamily = CairoFontFamily)
            }
        }
    )
}
