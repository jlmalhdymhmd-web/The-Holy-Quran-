package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioPlaybackState
import com.example.data.local.BookmarkEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.UserSettings
import com.example.data.model.Ayah
import com.example.data.model.MushafPage
import com.example.data.model.Surah
import com.example.data.model.toArabicDigits
import com.example.data.repository.QuranRepository
import com.example.ui.components.ShareOptionsSheet
import com.example.ui.theme.AyahEndRosetteBadge
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainerLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldenOrnamentalDivider
import com.example.ui.theme.InkDark
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.MushafNightBg
import com.example.ui.theme.MushafNightBorder
import com.example.ui.theme.MushafNightText
import com.example.ui.theme.MushafPaperWarm
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurahOrnamentalBanner
import com.example.ui.theme.UthmanicHafsFontFamily
import com.example.utils.ShareHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafReaderScreen(
    initialPage: Int,
    highlightSurah: Int,
    highlightAyah: Int,
    surahs: List<Surah>,
    settings: UserSettings,
    bookmarks: List<BookmarkEntity>,
    favorites: List<FavoriteEntity>,
    audioState: AudioPlaybackState,
    getPage: suspend (Int) -> MushafPage,
    onUpdateLastRead: (surah: Int, ayah: Int, page: Int) -> Unit,
    onToggleNightMode: (Boolean) -> Unit,
    onTogglePageMode: (Boolean) -> Unit,
    onSetFontSize: (Float) -> Unit,
    onToggleBookmark: (Ayah) -> Unit,
    onToggleFavoriteAyah: (Ayah) -> Unit,
    onPlaySingleAyah: (Ayah) -> Unit,
    onPlayFromAyah: (Ayah) -> Unit,
    onPlayFullSurah: (Surah) -> Unit,
    onRepeatAyah: (Ayah) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()

    var surahFocusMode by remember(highlightSurah) { mutableStateOf(highlightSurah > 0) }
    var activeSurahNumber by remember(highlightSurah) { mutableIntStateOf(if (highlightSurah > 0) highlightSurah else 1) }

    val pagerState = rememberPagerState(
        initialPage = (initialPage - 1).coerceIn(0, 603),
        pageCount = { 604 }
    )

    var isFullscreen by remember { mutableStateOf(false) }
    var zoomScale by remember(settings.mushafZoom) { mutableFloatStateOf(settings.mushafZoom.coerceIn(0.85f, 2.2f)) }
    var selectedAyahForSheet by remember { mutableStateOf<Ayah?>(null) }
    var shareTargetAyah by remember { mutableStateOf<Ayah?>(null) }

    val currentPageNumber = pagerState.currentPage + 1
    val currentPageData by produceState<MushafPage?>(initialValue = null, currentPageNumber) {
        value = getPage(currentPageNumber)
    }

    val activeSurah = surahs.getOrNull((activeSurahNumber - 1).coerceIn(0, (surahs.size - 1).coerceAtLeast(0)))

    LaunchedEffect(currentPageData, surahFocusMode, activeSurahNumber) {
        if (surahFocusMode) {
            if (activeSurah != null) {
                onUpdateLastRead(activeSurah.number, 1, activeSurah.startPage)
            }
        } else {
            val firstAyah = currentPageData?.ayahs?.firstOrNull()
            if (firstAyah != null) {
                activeSurahNumber = firstAyah.surahNumber
                onUpdateLastRead(firstAyah.surahNumber, firstAyah.numberInSurah, currentPageNumber)
            }
        }
    }

    val isNight = settings.mushafNightMode || when (settings.darkThemeMode) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    val pageBg = if (isNight) MushafNightBg else ParchmentLight // #FDF8EC Ivory Mushaf paper
    val outerBg = if (isNight) Color(0xFF060A08) else MushafPaperWarm
    val pageText = if (isNight) MushafNightText else InkDark
    val pageBorder = if (isNight) MushafNightBorder else GoldPrimary
    val effectiveFontSizeSp = (settings.fontSizeSp * zoomScale).coerceIn(17f, 44f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(outerBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!isFullscreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDark)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GoldBright
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        val surahTitle = if (surahFocusMode) {
                            activeSurah?.nameAr ?: "المصحف الشريف"
                        } else {
                            currentPageData?.ayahs?.firstOrNull()?.surahNameAr ?: "المصحف الشريف"
                        }
                        Text(
                            text = surahTitle,
                            fontFamily = UthmanicHafsFontFamily,
                            fontSize = 19.sp,
                            color = PureWhite
                        )
                        val subtitleText = if (surahFocusMode && activeSurah != null) {
                            "حفص عن عاصم • ${if (activeSurah.isMeccan) strings.meccan else strings.medinan} • ${activeSurah.ayahCount.toArabicDigits()} آية"
                        } else {
                            val j = currentPageData?.juzNumber ?: 1
                            val h = currentPageData?.hizbNumber ?: 1
                            "${strings.juzLabel} ${j.toArabicDigits()} • ${strings.hizbLabel} ${h.toArabicDigits()} • ${strings.pageLabel} ${currentPageNumber.toArabicDigits()}/٦٠٤"
                        }
                        Text(
                            text = subtitleText,
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = GoldBright
                        )
                    }

                    if (surahFocusMode && activeSurah != null) {
                        IconButton(
                            onClick = { onPlayFullSurah(activeSurah) },
                            modifier = Modifier.testTag("btn_play_current_surah")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "استماع للسورة كاملة",
                                tint = GoldBright
                            )
                        }
                    }

                    // Toggle between Complete Surah Mode & 604-Page Mushaf Mode
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                if (surahFocusMode && activeSurah != null) {
                                    surahFocusMode = false
                                    scope.launch { pagerState.scrollToPage((activeSurah.startPage - 1).coerceIn(0, 603)) }
                                } else {
                                    surahFocusMode = true
                                }
                            }
                            .padding(horizontal = 2.dp),
                        color = GoldPrimary.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = if (surahFocusMode) "المصحف" else "السورة",
                            color = GoldBright,
                            fontFamily = CairoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        )
                    }

                    if (!surahFocusMode) {
                        IconButton(
                            onClick = { onTogglePageMode(!settings.mushafPageMode) },
                            modifier = Modifier.testTag("btn_toggle_mushaf_mode")
                        ) {
                            Icon(
                                imageVector = if (settings.mushafPageMode) Icons.Rounded.FormatListBulleted else Icons.Rounded.MenuBook,
                                contentDescription = if (settings.mushafPageMode) strings.listMode else strings.mushafMode,
                                tint = GoldBright
                            )
                        }
                    }

                    IconButton(
                        onClick = { onToggleNightMode(!settings.mushafNightMode) },
                        modifier = Modifier.testTag("btn_toggle_mushaf_night")
                    ) {
                        Icon(
                            imageVector = if (isNight) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = if (isNight) strings.dayMode else strings.nightMode,
                            tint = GoldBright
                        )
                    }

                    IconButton(
                        onClick = { isFullscreen = true },
                        modifier = Modifier.testTag("btn_mushaf_fullscreen")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Fullscreen,
                            contentDescription = strings.fullScreen,
                            tint = GoldBright
                        )
                    }
                }
            }

            if (surahFocusMode && activeSurah != null) {
                CompleteSurahReaderView(
                    surah = activeSurah,
                    highlightAyah = if (highlightSurah == activeSurah.number) highlightAyah else 0,
                    fontSizeSp = effectiveFontSizeSp,
                    isNight = isNight,
                    pageBg = pageBg,
                    pageText = pageText,
                    pageBorder = pageBorder,
                    playingSurah = if (audioState.isPlaying) audioState.currentSurahNumber else 0,
                    playingAyah = if (audioState.isPlaying) audioState.currentAyahNumber else 0,
                    bookmarkedKeys = bookmarks.map { it.key }.toSet(),
                    onAyahTapped = { selectedAyahForSheet = it },
                    onPrevSurah = if (activeSurah.number > 1) {
                        { activeSurahNumber = activeSurah.number - 1 }
                    } else null,
                    onNextSurah = if (activeSurah.number < 114) {
                        { activeSurahNumber = activeSurah.number + 1 }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            } else {
                // 604-Page Horizontal Pager (swipes right-to-left naturally in RTL)
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) { pageIndex ->
                    val pageNum = pageIndex + 1
                    val pageState by produceState<MushafPage?>(initialValue = null, pageNum) {
                        value = getPage(pageNum)
                    }

                    val pageData = pageState
                    if (pageData == null) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("جارٍ تحميل الصفحة...", fontFamily = CairoFontFamily)
                        }
                    } else if (settings.mushafPageMode) {
                        MushafPageCanvasView(
                            page = pageData,
                            fontSizeSp = effectiveFontSizeSp,
                            onPinchZoomFactor = { factor ->
                                zoomScale = (zoomScale * factor).coerceIn(0.85f, 2.2f)
                            },
                            onDoubleTapZoom = {
                                zoomScale = if (zoomScale > 1.15f) 1f else 1.45f
                            },
                            isNight = isNight,
                            pageBg = pageBg,
                            pageText = pageText,
                            pageBorder = pageBorder,
                            highlightSurah = highlightSurah,
                            highlightAyah = highlightAyah,
                            playingSurah = if (audioState.isPlaying) audioState.currentSurahNumber else 0,
                            playingAyah = if (audioState.isPlaying) audioState.currentAyahNumber else 0,
                            bookmarkedKeys = bookmarks.map { it.key }.toSet(),
                            onAyahTapped = { selectedAyahForSheet = it }
                        )
                    } else {
                        MushafAyahListView(
                            page = pageData,
                            fontSizeSp = effectiveFontSizeSp,
                            isNight = isNight,
                            pageBg = pageBg,
                            pageText = pageText,
                            pageBorder = pageBorder,
                            bookmarks = bookmarks,
                            onAyahTapped = { selectedAyahForSheet = it }
                        )
                    }
                }
            }

            if (!isFullscreen) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isNight) EmeraldDark else ParchmentLight)
                        .border(1.dp, pageBorder.copy(alpha = 0.35f))
                        .navigationBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Crisp Typography Size Controls (Zero Glyph Distortion)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onSetFontSize((settings.fontSizeSp - 2f).coerceAtLeast(18f))
                            },
                            modifier = Modifier.testTag("btn_mushaf_font_dec")
                        ) {
                            Icon(
                                Icons.Rounded.TextDecrease,
                                contentDescription = "تصغير الخط",
                                tint = if (isNight) GoldBright else EmeraldDeep
                            )
                        }
                        IconButton(
                            onClick = {
                                onSetFontSize((settings.fontSizeSp + 2f).coerceAtMost(38f))
                            },
                            modifier = Modifier.testTag("btn_mushaf_font_inc")
                        ) {
                            Icon(
                                Icons.Rounded.TextIncrease,
                                contentDescription = "تكبير الخط",
                                tint = if (isNight) GoldBright else EmeraldDeep
                            )
                        }
                        IconButton(onClick = { zoomScale = (zoomScale - 0.12f).coerceAtLeast(0.85f) }) {
                            Icon(Icons.Rounded.ZoomOut, contentDescription = "تصغير الصفحة", tint = if (isNight) GoldBright else EmeraldDeep)
                        }
                        Text(
                            text = "${(zoomScale * 100).toInt()}%",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = if (isNight) PureWhite else InkDark
                        )
                        IconButton(onClick = { zoomScale = (zoomScale + 0.12f).coerceAtMost(2.2f) }) {
                            Icon(Icons.Rounded.ZoomIn, contentDescription = "تكبير الصفحة", tint = if (isNight) GoldBright else EmeraldDeep)
                        }
                    }

                    if (surahFocusMode && activeSurah != null) {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onPlayFullSurah(activeSurah) },
                            color = EmeraldDeep
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = GoldBright,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "تلاوة السورة",
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = GoldBright
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "خط مصحف المدينة",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isNight) GoldBright else EmeraldDeep
                        )
                    }
                }
            }
        }

        if (isFullscreen) {
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(12.dp)
                    .clip(CircleShape)
                    .clickable { isFullscreen = false },
                color = EmeraldDark.copy(alpha = 0.85f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.FullscreenExit,
                    contentDescription = "Exit Fullscreen",
                    tint = GoldBright,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }

    // Ayah Actions Sheet
    val tappedAyah = selectedAyahForSheet
    if (tappedAyah != null) {
        val bmKey = "${tappedAyah.surahNumber}:${tappedAyah.numberInSurah}"
        val isBookmarked = bookmarks.any { it.key == bmKey }
        val isFav = favorites.any { it.id == "AYAH:$bmKey" }
        ModalBottomSheet(onDismissRequest = { selectedAyahForSheet = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${tappedAyah.surahNameAr} • الآية ${tappedAyah.numberInSurah.toArabicDigits()}",
                    fontFamily = CairoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = tappedAyah.text,
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = 23.sp,
                    lineHeight = 42.sp
                )
                HorizontalDivider()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AyahQuickAction(Icons.Rounded.PlayArrow, "تشغيل الآية") {
                        onPlaySingleAyah(tappedAyah)
                        selectedAyahForSheet = null
                    }
                    AyahQuickAction(Icons.Rounded.Repeat, "تكرار للحفظ") {
                        onRepeatAyah(tappedAyah)
                        selectedAyahForSheet = null
                    }
                    AyahQuickAction(
                        if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        if (isBookmarked) strings.removeBookmark else strings.bookmark
                    ) {
                        onToggleBookmark(tappedAyah)
                    }
                    AyahQuickAction(
                        if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        strings.favorite
                    ) {
                        onToggleFavoriteAyah(tappedAyah)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    AyahQuickAction(Icons.Rounded.PlayArrow, "تلاوة متواصلة") {
                        onPlayFromAyah(tappedAyah)
                        selectedAyahForSheet = null
                    }
                    AyahQuickAction(Icons.Rounded.ContentCopy, strings.copy) {
                        ShareHelper.copyToClipboard(
                            context,
                            "القرآن الكريم",
                            "﴿ ${tappedAyah.text} ﴾ [${tappedAyah.surahNameAr}: ${tappedAyah.numberInSurah}]"
                        )
                        selectedAyahForSheet = null
                    }
                    AyahQuickAction(Icons.Rounded.Image, "مشاركة صورة") {
                        ShareHelper.shareAyahAsIslamicImage(
                            context,
                            tappedAyah.text,
                            "${tappedAyah.surahNameAr} • الآية ${tappedAyah.numberInSurah.toArabicDigits()}"
                        )
                        selectedAyahForSheet = null
                    }
                    AyahQuickAction(Icons.Rounded.Share, strings.share) {
                        shareTargetAyah = tappedAyah
                        selectedAyahForSheet = null
                    }
                }
            }
        }
    }

    val shareAyah = shareTargetAyah
    if (shareAyah != null) {
        val fullShareText = "﴿ ${shareAyah.text} ﴾\n[${shareAyah.surahNameAr} - الآية ${shareAyah.numberInSurah.toArabicDigits()}]\nعبر تطبيق القرآن الكريم"
        ShareOptionsSheet(
            title = "مشاركة الآية الكريمة",
            previewText = fullShareText,
            onDismiss = { shareTargetAyah = null },
            onCopy = { ShareHelper.copyToClipboard(context, "آية كريمة", fullShareText) },
            onShareWhatsapp = { ShareHelper.shareText(context, fullShareText, "com.whatsapp") },
            onShareFacebook = { ShareHelper.shareText(context, fullShareText, "com.facebook.katana") },
            onShareSystem = { ShareHelper.shareText(context, fullShareText) },
            onShareAsImage = {
                ShareHelper.shareAyahAsIslamicImage(
                    context,
                    shareAyah.text,
                    "${shareAyah.surahNameAr} • الآية ${shareAyah.numberInSurah.toArabicDigits()}"
                )
            }
        )
    }
}

@Composable
private fun CompleteSurahReaderView(
    surah: Surah,
    highlightAyah: Int,
    fontSizeSp: Float,
    isNight: Boolean,
    pageBg: Color,
    pageText: Color,
    pageBorder: Color,
    playingSurah: Int,
    playingAyah: Int,
    bookmarkedKeys: Set<String>,
    onAyahTapped: (Ayah) -> Unit,
    onPrevSurah: (() -> Unit)?,
    onNextSurah: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(surah.number, highlightAyah) {
        if (highlightAyah > 1) {
            listState.scrollToItem((highlightAyah).coerceIn(0, surah.ayahs.size))
        } else {
            listState.scrollToItem(0)
        }
    }

    val rosetteSizeSp = (fontSizeSp * 1.15f).coerceIn(22f, 44f)
    val rosetteFill = if (isNight) EmeraldDark else GoldContainerLight
    val rosetteText = if (isNight) GoldBright else EmeraldDark

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .background(pageBg),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // First item: Surah Ornamental Banner + "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ" at the very top
        item(key = "header_${surah.number}") {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .background(pageBg, RoundedCornerShape(16.dp))
                    .border(2.dp, pageBorder, RoundedCornerShape(16.dp))
                    .padding(4.dp)
                    .border(0.8.dp, pageBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SurahOrnamentalBanner(
                    surahName = surah.nameAr,
                    subtitle = "رواية حفص عن عاصم • مصحف المدينة النبوية",
                    isNightMode = isNight
                )

                if (surah.number != 9 && surah.number != 1) {
                    Text(
                        text = QuranRepository.BISMILLAH_PREFIX,
                        fontFamily = UthmanicHafsFontFamily,
                        fontSize = (fontSizeSp * 1.04f).coerceIn(22f, 38f).sp,
                        lineHeight = (fontSizeSp * 1.85f).sp,
                        color = pageText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        items(surah.ayahs, key = { it.globalNumber }) { ayah ->
            val displayText = QuranRepository.stripBismillahIfInline(ayah)
            val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
            val isBm = bookmarkedKeys.contains(key)
            val isHighlighted = (ayah.surahNumber == playingSurah && ayah.numberInSurah == playingAyah) ||
                (highlightAyah > 0 && ayah.numberInSurah == highlightAyah)

            val inlineContent = remember(ayah.globalNumber, rosetteSizeSp, isNight) {
                mapOf(
                    "ayah_end" to InlineTextContent(
                        Placeholder(
                            width = rosetteSizeSp.sp,
                            height = rosetteSizeSp.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        AyahEndRosetteBadge(
                            numberText = ayah.numberInSurah.toArabicDigits(),
                            ringColor = pageBorder,
                            fillColor = rosetteFill,
                            textColor = rosetteText,
                            size = rosetteSizeSp.dp
                        )
                    }
                )
            }

            val annotatedAyah = remember(displayText, ayah.globalNumber) {
                buildAnnotatedString {
                    append(displayText)
                    append(" ")
                    appendInlineContent("ayah_end", "[${ayah.numberInSurah}]")
                }
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (isHighlighted) GoldPrimary.copy(alpha = 0.14f) else pageBg
                    )
                    .border(
                        1.dp,
                        if (isHighlighted) GoldPrimary
                        else if (isNight) MushafNightBorder.copy(alpha = 0.4f)
                        else ParchmentBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onAyahTapped(ayah) }
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AyahEndRosetteBadge(
                        numberText = ayah.numberInSurah.toArabicDigits(),
                        ringColor = pageBorder,
                        fillColor = rosetteFill,
                        textColor = rosetteText,
                        size = 30.dp
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "الجزء ${ayah.juz.toArabicDigits()} • صفحة ${ayah.page.toArabicDigits()}",
                            fontFamily = CairoFontFamily,
                            fontSize = 11.sp,
                            color = pageText.copy(alpha = 0.62f)
                        )
                        if (isBm) {
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Rounded.Bookmark,
                                contentDescription = "Bookmarked",
                                tint = GoldPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = annotatedAyah,
                    inlineContent = inlineContent,
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.95f).sp,
                    color = pageText,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Previous / Next Surah Navigation Footer
        item(key = "footer_${surah.number}") {
            Row(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (onPrevSurah != null) {
                    OutlinedButton(onClick = onPrevSurah) {
                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = null)
                        Text("السورة السابقة", fontFamily = CairoFontFamily)
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                if (onNextSurah != null) {
                    Button(
                        onClick = onNextSurah,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldDeep, contentColor = GoldBright)
                    ) {
                        Text("السورة التالية", fontFamily = CairoFontFamily)
                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = null)
                    }
                }
            }
        }
    }
}

@Composable
private fun AyahQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MushafPageCanvasView(
    page: MushafPage,
    fontSizeSp: Float,
    onPinchZoomFactor: (Float) -> Unit,
    onDoubleTapZoom: () -> Unit,
    isNight: Boolean,
    pageBg: Color,
    pageText: Color,
    pageBorder: Color,
    highlightSurah: Int,
    highlightAyah: Int,
    playingSurah: Int,
    playingAyah: Int,
    bookmarkedKeys: Set<String>,
    onAyahTapped: (Ayah) -> Unit
) {
    val scrollState = rememberScrollState()
    val rosetteSizeSp = (fontSizeSp * 1.12f).coerceIn(22f, 44f)
    val rosetteFill = if (isNight) EmeraldDark else GoldContainerLight
    val rosetteText = if (isNight) GoldBright else EmeraldDark

    val surahGroups = remember(page.ayahs) {
        val groups = ArrayList<List<Ayah>>()
        var current = ArrayList<Ayah>()
        var lastSurah = -1
        for (a in page.ayahs) {
            if (a.surahNumber != lastSurah && current.isNotEmpty()) {
                groups.add(current)
                current = ArrayList()
            }
            current.add(a)
            lastSurah = a.surahNumber
        }
        if (current.isNotEmpty()) groups.add(current)
        groups
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 8.dp, vertical = 6.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.size >= 2) {
                            val zoomFactor = event.calculateZoom()
                            if (zoomFactor != 1f) {
                                onPinchZoomFactor(zoomFactor)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onDoubleTapZoom() })
            }
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize()
                .align(Alignment.Center)
                .background(pageBg, RoundedCornerShape(16.dp))
                .border(2.dp, pageBorder, RoundedCornerShape(16.dp))
                .padding(5.dp)
                .border(1.dp, pageBorder.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Top Page Metadata Strip (Juz, Surah, Hizb)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "الجزء ${page.juzNumber.toArabicDigits()}",
                        fontFamily = UthmanicHafsFontFamily,
                        fontSize = 15.sp,
                        color = pageBorder
                    )
                    Text(
                        text = page.ayahs.firstOrNull()?.surahNameAr ?: "",
                        fontFamily = UthmanicHafsFontFamily,
                        fontSize = 17.sp,
                        color = pageText
                    )
                    Text(
                        text = "الحزب ${page.hizbNumber.toArabicDigits()}",
                        fontFamily = UthmanicHafsFontFamily,
                        fontSize = 15.sp,
                        color = pageBorder
                    )
                }
                GoldenOrnamentalDivider(color = pageBorder.copy(alpha = 0.5f))

                surahGroups.forEach { group ->
                    val first = group.first()
                    val bringIntoViewRequester = remember { BringIntoViewRequester() }
                    LaunchedEffect(highlightSurah) {
                        if (highlightSurah > 0 && first.surahNumber == highlightSurah) {
                            bringIntoViewRequester.bringIntoView()
                        }
                    }

                    Column(
                        modifier = Modifier.bringIntoViewRequester(bringIntoViewRequester),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (first.numberInSurah == 1) {
                            SurahOrnamentalBanner(
                                surahName = first.surahNameAr,
                                isNightMode = isNight
                            )
                            if (first.surahNumber != 1 && first.surahNumber != 9) {
                                Text(
                                    text = QuranRepository.BISMILLAH_PREFIX,
                                    fontFamily = UthmanicHafsFontFamily,
                                    fontSize = (fontSizeSp * 0.98f).sp,
                                    color = pageText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                )
                            }
                        }

                        val inlineMarkers = remember(group, rosetteSizeSp, isNight) {
                            group.associate { ayah ->
                                val tag = "ayah_${ayah.globalNumber}"
                                tag to InlineTextContent(
                                    Placeholder(
                                        width = rosetteSizeSp.sp,
                                        height = rosetteSizeSp.sp,
                                        placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                    )
                                ) {
                                    AyahEndRosetteBadge(
                                        numberText = ayah.numberInSurah.toArabicDigits(),
                                        ringColor = pageBorder,
                                        fillColor = rosetteFill,
                                        textColor = rosetteText,
                                        size = rosetteSizeSp.dp
                                    )
                                }
                            }
                        }

                        val annotated = buildAnnotatedString {
                            group.forEachIndexed { idx, ayah ->
                                val cleanText = QuranRepository.stripBismillahIfInline(ayah)
                                val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
                                val isHighlighted = (ayah.surahNumber == highlightSurah && ayah.numberInSurah == highlightAyah) ||
                                    (ayah.surahNumber == playingSurah && ayah.numberInSurah == playingAyah)
                                val isBookmarked = bookmarkedKeys.contains(key)

                                pushStringAnnotation(tag = "AYAH", annotation = idx.toString())
                                withStyle(
                                    SpanStyle(
                                        color = if (isHighlighted) GoldPrimary else pageText,
                                        background = if (isHighlighted) GoldPrimary.copy(alpha = 0.16f)
                                        else if (isBookmarked) EmeraldDeep.copy(alpha = 0.12f)
                                        else Color.Transparent
                                    )
                                ) {
                                    append(cleanText)
                                    append(" ")
                                    appendInlineContent("ayah_${ayah.globalNumber}", "[${ayah.numberInSurah}]")
                                    append(" ")
                                }
                                pop()
                            }
                        }

                        var layoutResult by remember(group) { mutableStateOf<TextLayoutResult?>(null) }

                        Text(
                            text = annotated,
                            inlineContent = inlineMarkers,
                            style = TextStyle(
                                fontFamily = UthmanicHafsFontFamily,
                                fontSize = fontSizeSp.sp,
                                lineHeight = (fontSizeSp * 1.95f).sp,
                                textAlign = TextAlign.Start,
                                color = pageText
                            ),
                            onTextLayout = { layoutResult = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .pointerInput(group) {
                                    detectTapGestures(
                                        onTap = { tapOffset ->
                                            val layout = layoutResult ?: return@detectTapGestures
                                            val pos = layout.getOffsetForPosition(tapOffset)
                                            annotated.getStringAnnotations("AYAH", pos, pos)
                                                .firstOrNull()?.let { ann ->
                                                    val idx = ann.item.toIntOrNull()
                                                    if (idx != null && idx in group.indices) {
                                                        onAyahTapped(group[idx])
                                                    }
                                                }
                                        },
                                        onDoubleTap = { onDoubleTapZoom() }
                                    )
                                }
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    IslamicStarBadge(
                        text = page.pageNumber.toArabicDigits(),
                        size = 40.dp,
                        tint = pageBorder,
                        textColor = pageText
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafAyahListView(
    page: MushafPage,
    fontSizeSp: Float,
    isNight: Boolean,
    pageBg: Color,
    pageText: Color,
    pageBorder: Color,
    bookmarks: List<BookmarkEntity>,
    onAyahTapped: (Ayah) -> Unit
) {
    val rosetteSizeSp = (fontSizeSp * 1.12f).coerceIn(22f, 44f)
    val rosetteFill = if (isNight) EmeraldDark else GoldContainerLight
    val rosetteText = if (isNight) GoldBright else EmeraldDark

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(page.ayahs, key = { it.globalNumber }) { ayah ->
            val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
            val isBm = bookmarks.any { it.key == key }
            val displayText = QuranRepository.stripBismillahIfInline(ayah)

            val inlineContent = remember(ayah.globalNumber, rosetteSizeSp, isNight) {
                mapOf(
                    "ayah_end" to InlineTextContent(
                        Placeholder(
                            width = rosetteSizeSp.sp,
                            height = rosetteSizeSp.sp,
                            placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                        )
                    ) {
                        AyahEndRosetteBadge(
                            numberText = ayah.numberInSurah.toArabicDigits(),
                            ringColor = pageBorder,
                            fillColor = rosetteFill,
                            textColor = rosetteText,
                            size = rosetteSizeSp.dp
                        )
                    }
                )
            }
            val annotated = remember(displayText, ayah.globalNumber) {
                buildAnnotatedString {
                    append(displayText)
                    append(" ")
                    appendInlineContent("ayah_end", "[${ayah.numberInSurah}]")
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(
                        1.dp,
                        if (isNight) MushafNightBorder.copy(alpha = 0.5f) else ParchmentBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onAyahTapped(ayah) }
                    .padding(14.dp)
            ) {
                if (ayah.numberInSurah == 1) {
                    SurahOrnamentalBanner(surahName = ayah.surahNameAr, isNightMode = isNight)
                    if (ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = QuranRepository.BISMILLAH_PREFIX,
                            fontFamily = UthmanicHafsFontFamily,
                            fontSize = fontSizeSp.sp,
                            color = pageText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AyahEndRosetteBadge(
                        numberText = ayah.numberInSurah.toArabicDigits(),
                        ringColor = pageBorder,
                        fillColor = rosetteFill,
                        textColor = rosetteText,
                        size = 30.dp
                    )
                    if (isBm) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bookmarked",
                            tint = GoldPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = annotated,
                    inlineContent = inlineContent,
                    fontFamily = UthmanicHafsFontFamily,
                    fontSize = fontSizeSp.sp,
                    lineHeight = (fontSizeSp * 1.95f).sp,
                    color = pageText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
