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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.model.toArabicDigits
import com.example.ui.components.IslamicTopBar
import com.example.ui.components.ShareOptionsSheet
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.UthmanicHafsFontFamily
import com.example.ui.viewmodel.UnifiedSearchResults
import com.example.utils.ShareHelper

@Composable
fun SearchAndFavoritesScreen(
    searchResults: UnifiedSearchResults,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    onSearchQueryChange: (String) -> Unit,
    onOpenMushafLocation: (page: Int, surah: Int, ayah: Int) -> Unit,
    onDeleteBookmark: (String) -> Unit,
    onRemoveFavorite: (FavoriteEntity) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var sharePayload by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = "${strings.search} • ${strings.favoritesAndBookmarks}",
            onBack = onBack
        )

        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text(strings.search, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("${strings.favorite} (${favorites.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold) }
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
                            value = searchResults.query,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text(strings.searchHint, fontFamily = CairoFontFamily) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .testTag("unified_search_input")
                        )
                        if (searchResults.isSearching) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (searchResults.surahs.isNotEmpty() && searchResults.query.trim().length >= 2) {
                                item {
                                    Text("السور (${searchResults.surahs.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                items(searchResults.surahs.take(8), key = { "s_${it.number}" }) { s ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                            .clickable { onOpenMushafLocation(s.startPage, s.number, 1) },
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                            IslamicStarBadge(text = s.number.toArabicDigits(), size = 34.dp, tint = GoldPrimary, textColor = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(10.dp))
                                            Text("${s.nameAr} (${s.ayahCount.toArabicDigits()} آية)", fontFamily = UthmanicHafsFontFamily, fontSize = 19.sp)
                                        }
                                    }
                                }
                            }

                            if (searchResults.ayahs.isNotEmpty()) {
                                item {
                                    Text("الآيات القرآنية (${searchResults.ayahs.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                items(searchResults.ayahs, key = { "a_${it.globalNumber}" }) { ayah ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                                            .clickable { onOpenMushafLocation(ayah.page, ayah.surahNumber, ayah.numberInSurah) },
                                        color = MaterialTheme.colorScheme.surface
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(
                                                text = ayah.text,
                                                fontFamily = UthmanicHafsFontFamily,
                                                fontSize = 21.sp,
                                                lineHeight = 36.sp
                                            )
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("${ayah.surahNameAr} • آية ${ayah.numberInSurah.toArabicDigits()}", fontFamily = CairoFontFamily, fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                                                IconButton(onClick = {
                                                    sharePayload = "﴿ ${ayah.text} ﴾" to "${ayah.surahNameAr} - الآية ${ayah.numberInSurah.toArabicDigits()}"
                                                }) {
                                                    Icon(Icons.Rounded.Share, contentDescription = strings.share)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (searchResults.duas.isNotEmpty()) {
                                item {
                                    Text("الأدعية (${searchResults.duas.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                items(searchResults.duas, key = { "d_${it.id}" }) { dua ->
                                    SearchResultTextCard(dua.titleAr, dua.textAr, dua.referenceAr, onCopy = {
                                        ShareHelper.copyToClipboard(context, dua.titleAr, dua.textAr)
                                    }, onShare = {
                                        sharePayload = dua.textAr to dua.titleAr
                                    })
                                }
                            }

                            if (searchResults.adhkar.isNotEmpty()) {
                                item {
                                    Text("الأذكار (${searchResults.adhkar.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                items(searchResults.adhkar, key = { "z_${it.id}" }) { dh ->
                                    SearchResultTextCard("ذكر", dh.textAr, dh.virtueAr, onCopy = {
                                        ShareHelper.copyToClipboard(context, "ذكر", dh.textAr)
                                    }, onShare = {
                                        sharePayload = dh.textAr to dh.virtueAr
                                    })
                                }
                            }

                            if (searchResults.hadiths.isNotEmpty()) {
                                item {
                                    Text("الأحاديث النبوية (${searchResults.hadiths.size})", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                                items(searchResults.hadiths, key = { "h_${it.id}" }) { hd ->
                                    SearchResultTextCard(hd.titleAr, hd.textAr, hd.sourceAndGradeAr, onCopy = {
                                        ShareHelper.copyToClipboard(context, hd.titleAr, hd.textAr)
                                    }, onShare = {
                                        sharePayload = hd.textAr to hd.sourceAndGradeAr
                                    })
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (favorites.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("قائمة المفضلة فارغة", fontFamily = CairoFontFamily)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 720.dp)
                                .fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(favorites, key = { it.id }) { fav ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp)),
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text(fav.title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            Row {
                                                IconButton(onClick = { ShareHelper.copyToClipboard(context, fav.title, fav.content) }) {
                                                    Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copy)
                                                }
                                                IconButton(onClick = { onRemoveFavorite(fav) }) {
                                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
                                                }
                                            }
                                        }
                                        Text(
                                            text = fav.content,
                                            fontFamily = if (fav.type == "AYAH") UthmanicHafsFontFamily else NaskhFontFamily,
                                            fontSize = 18.sp,
                                            lineHeight = 32.sp
                                        )
                                        Text(fav.subtitle, fontFamily = CairoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (bookmarks.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = GoldPrimary)
                                Text("لا توجد علامات مرجعية محفوظة", fontFamily = CairoFontFamily)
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
                                        .clickable { onOpenMushafLocation(bm.pageNumber, bm.surahNumber, bm.ayahNumber) },
                                    color = MaterialTheme.colorScheme.surface
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IslamicStarBadge(text = bm.pageNumber.toArabicDigits(), size = 38.dp, tint = GoldPrimary, textColor = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${bm.surahNameAr} • آية ${bm.ayahNumber.toArabicDigits()}", fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold)
                                            Text(bm.ayahSnippet, fontFamily = UthmanicHafsFontFamily, fontSize = 17.sp, maxLines = 2)
                                        }
                                        IconButton(onClick = { onDeleteBookmark(bm.key) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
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

    val payload = sharePayload
    if (payload != null) {
        val text = "${payload.first}\n[${payload.second}]\nعبر تطبيق القرآن الكريم"
        ShareOptionsSheet(
            title = strings.share,
            previewText = text,
            onDismiss = { sharePayload = null },
            onCopy = { ShareHelper.copyToClipboard(context, payload.second, text) },
            onShareWhatsapp = { ShareHelper.shareText(context, text, "com.whatsapp") },
            onShareFacebook = { ShareHelper.shareText(context, text, "com.facebook.katana") },
            onShareSystem = { ShareHelper.shareText(context, text) }
        )
    }
}

@Composable
private fun SearchResultTextCard(
    title: String,
    body: String,
    footer: String,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 13.sp)
            Text(body, fontFamily = NaskhFontFamily, fontSize = 17.sp, lineHeight = 30.sp)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(footer, fontFamily = CairoFontFamily, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Row {
                    IconButton(onClick = onCopy) { Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy") }
                    IconButton(onClick = onShare) { Icon(Icons.Rounded.Share, contentDescription = "Share") }
                }
            }
        }
    }
}
