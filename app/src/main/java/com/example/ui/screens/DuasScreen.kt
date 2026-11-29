package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.data.local.FavoriteEntity
import com.example.data.model.DuaCategory
import com.example.data.model.DuaItem
import com.example.data.model.toArabicDigits
import com.example.data.repository.QuranRepository
import com.example.ui.components.IslamicTopBar
import com.example.ui.components.ShareOptionsSheet
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldenOrnamentalDivider
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.utils.ShareHelper

@Composable
fun DuasScreen(
    categories: List<DuaCategory>,
    favorites: List<FavoriteEntity>,
    fontSizeSp: Float,
    onSetFontSize: (Float) -> Unit,
    onOpenTasbih: () -> Unit,
    onToggleFavorite: (DuaItem) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf<DuaCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var shareDua by remember { mutableStateOf<DuaItem?>(null) }

    if (selectedCategory != null) {
        BackHandler { selectedCategory = null }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val activeCat = selectedCategory
        IslamicTopBar(
            title = activeCat?.titleAr ?: strings.duas,
            subtitle = if (activeCat == null) "مكتبة الأدعية من القرآن والسنة" else activeCat.titleEn,
            onBack = { if (activeCat != null) selectedCategory = null else onBack() },
            actions = {
                IconButton(onClick = { onSetFontSize((fontSizeSp - 2f).coerceAtLeast(18f)) }) {
                    Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = GoldBright)
                }
                IconButton(onClick = { onSetFontSize((fontSizeSp + 2f).coerceAtMost(38f)) }) {
                    Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = GoldBright)
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("ابحث في الأدعية...", fontFamily = CairoFontFamily) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                )

                val norm = QuranRepository.normalizeArabic(searchQuery)
                if (activeCat == null && norm.isBlank()) {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            TasbihQuickAccessBanner(onClick = onOpenTasbih)
                        }

                        items(categories, key = { it.id }) { cat ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                                    .clickable { selectedCategory = cat }
                                    .testTag("dua_cat_${cat.id}"),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IslamicStarBadge(
                                        text = cat.items.size.toArabicDigits(),
                                        size = 42.dp,
                                        tint = GoldPrimary,
                                        textColor = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.titleAr,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 17.sp
                                        )
                                        Text(
                                            text = cat.titleEn,
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val itemsToShow = remember(activeCat, norm, categories) {
                        val base = activeCat?.items ?: categories.flatMap { it.items }
                        if (norm.isBlank()) base
                        else base.filter {
                            QuranRepository.normalizeArabic(it.textAr).contains(norm) ||
                                QuranRepository.normalizeArabic(it.titleAr).contains(norm)
                        }
                    }

                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            TasbihQuickAccessBanner(onClick = onOpenTasbih)
                        }

                        items(itemsToShow, key = { it.id }) { dua ->
                            val isFav = favorites.any { it.id == "DUA:${dua.id}" }
                            val textSize = (fontSizeSp * 0.85f).coerceIn(17f, 30f)

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.2.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            IslamicStarBadge(size = 20.dp, tint = GoldPrimary)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = dua.titleAr,
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { onToggleFavorite(dua) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = strings.favorite,
                                                tint = if (isFav) GoldPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Text(
                                        text = dua.textAr,
                                        fontFamily = NaskhFontFamily,
                                        fontSize = textSize.sp,
                                        lineHeight = (textSize * 1.75f).sp
                                    )

                                    GoldenOrnamentalDivider(color = GoldPrimary.copy(alpha = 0.35f))

                                    Text(
                                        text = dua.referenceAr,
                                        fontFamily = CairoFontFamily,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                ShareHelper.copyToClipboard(context, dua.titleAr, "${dua.textAr}\n(${dua.referenceAr})")
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("نسخ الدعاء", fontFamily = CairoFontFamily, fontSize = 12.sp)
                                        }
                                        OutlinedButton(
                                            onClick = { shareDua = dua },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("مشاركة الدعاء", fontFamily = CairoFontFamily, fontSize = 12.sp)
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

    val sDua = shareDua
    if (sDua != null) {
        val text = "${sDua.titleAr}\n${sDua.textAr}\n(${sDua.referenceAr})\nعبر تطبيق القرآن الكريم"
        ShareOptionsSheet(
            title = "مشاركة الدعاء",
            previewText = text,
            onDismiss = { shareDua = null },
            onCopy = { ShareHelper.copyToClipboard(context, sDua.titleAr, text) },
            onShareWhatsapp = { ShareHelper.shareText(context, text, "com.whatsapp") },
            onShareFacebook = { ShareHelper.shareText(context, text, "com.facebook.katana") },
            onShareSystem = { ShareHelper.shareText(context, text) }
        )
    }
}
