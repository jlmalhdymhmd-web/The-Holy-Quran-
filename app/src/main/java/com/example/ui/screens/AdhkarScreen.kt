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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.model.DhikrCategory
import com.example.data.model.DhikrItem
import com.example.data.model.toArabicDigits
import com.example.ui.components.IslamicTopBar
import com.example.ui.components.ShareOptionsSheet
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldenOrnamentalDivider
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.PureWhite
import com.example.utils.ShareHelper

@Composable
fun AdhkarScreen(
    categories: List<DhikrCategory>,
    favorites: List<FavoriteEntity>,
    fontSizeSp: Float,
    onSetFontSize: (Float) -> Unit,
    onOpenTasbih: () -> Unit,
    onToggleFavorite: (DhikrItem, String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current

    var selectedCategory by remember { mutableStateOf<DhikrCategory?>(null) }
    val remainingCounts = remember { mutableStateMapOf<String, Int>() }
    var shareItem by remember { mutableStateOf<DhikrItem?>(null) }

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
            title = activeCat?.titleAr ?: strings.adhkar,
            subtitle = activeCat?.subtitleAr ?: "٩ أقسام للأذكار اليومية المأثورة",
            onBack = {
                if (activeCat != null) selectedCategory = null else onBack()
            },
            actions = {
                IconButton(onClick = { onSetFontSize((fontSizeSp - 2f).coerceAtLeast(18f)) }) {
                    Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = GoldBright)
                }
                IconButton(onClick = { onSetFontSize((fontSizeSp + 2f).coerceAtMost(38f)) }) {
                    Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = GoldBright)
                }
                if (activeCat != null) {
                    IconButton(onClick = {
                        activeCat.items.forEach { remainingCounts[it.id] = it.targetCount }
                    }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = strings.reset, tint = GoldBright)
                    }
                }
            }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            if (activeCat == null) {
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Electronic Tasbih Counter Card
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
                                .testTag("adhkar_cat_${cat.id}"),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IslamicStarBadge(
                                    text = cat.items.size.toArabicDigits(),
                                    size = 44.dp,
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
                                        text = cat.subtitleAr,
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
                LazyColumn(
                    modifier = Modifier
                        .widthIn(max = 720.dp)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        TasbihQuickAccessBanner(onClick = onOpenTasbih)
                    }

                    items(activeCat.items, key = { it.id }) { item ->
                        val rem = remainingCounts[item.id] ?: item.targetCount
                        val done = rem == 0
                        val progress = 1f - (rem.toFloat() / item.targetCount.toFloat().coerceAtLeast(1f))
                        val isFav = favorites.any { it.id == "DHIKR:${item.id}" }
                        val textSize = (fontSizeSp * 0.85f).coerceIn(17f, 30f)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (rem > 0) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        remainingCounts[item.id] = rem - 1
                                    }
                                },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (done) EmeraldDeep.copy(alpha = 0.12f)
                                else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.2.dp,
                                        if (done) GoldPrimary else GoldPrimary.copy(alpha = 0.5f),
                                        RoundedCornerShape(18.dp)
                                    )
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = item.textAr,
                                    fontFamily = NaskhFontFamily,
                                    fontSize = textSize.sp,
                                    lineHeight = (textSize * 1.75f).sp
                                )
                                GoldenOrnamentalDivider(color = GoldPrimary.copy(alpha = 0.35f))
                                Text(
                                    text = item.virtueAr,
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (done) GoldPrimary else EmeraldDeep,
                                        modifier = Modifier.clickable {
                                            if (rem > 0) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                remainingCounts[item.id] = rem - 1
                                            }
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            if (done) {
                                                Icon(Icons.Rounded.Check, contentDescription = "Done", tint = PureWhite, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("اكتمل", color = PureWhite, fontFamily = CairoFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            } else {
                                                Text(
                                                    text = "التكرار: ${rem.toArabicDigits()} / ${item.targetCount.toArabicDigits()}",
                                                    color = GoldBright,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }

                                    Row {
                                        IconButton(onClick = { remainingCounts[item.id] = item.targetCount }) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = strings.reset)
                                        }
                                        IconButton(onClick = { onToggleFavorite(item, activeCat.titleAr) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = strings.favorite,
                                                tint = if (isFav) GoldPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(onClick = {
                                            ShareHelper.copyToClipboard(context, activeCat.titleAr, item.textAr)
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copy)
                                        }
                                        IconButton(onClick = { shareItem = item }) {
                                            Icon(Icons.Rounded.Share, contentDescription = strings.share)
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

    val sItem = shareItem
    if (sItem != null) {
        val text = "${sItem.textAr}\n(${sItem.virtueAr})\nعبر تطبيق القرآن الكريم"
        ShareOptionsSheet(
            title = "مشاركة الذكر",
            previewText = text,
            onDismiss = { shareItem = null },
            onCopy = { ShareHelper.copyToClipboard(context, "ذكر", text) },
            onShareWhatsapp = { ShareHelper.shareText(context, text, "com.whatsapp") },
            onShareFacebook = { ShareHelper.shareText(context, text, "com.facebook.katana") },
            onShareSystem = { ShareHelper.shareText(context, text) }
        )
    }
}

@Composable
fun TasbihQuickAccessBanner(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GoldPrimary.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        color = EmeraldDeep
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.Fingerprint,
                    contentDescription = null,
                    tint = GoldBright,
                    modifier = Modifier.size(26.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = "المسبحة الإلكترونية",
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = PureWhite
                    )
                    Text(
                        text = "سبّح واحفظ عدد تسبيحاتك بسهولة",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = GoldBright
                    )
                }
            }
            IslamicStarBadge(size = 28.dp, tint = GoldBright)
        }
    }
}
