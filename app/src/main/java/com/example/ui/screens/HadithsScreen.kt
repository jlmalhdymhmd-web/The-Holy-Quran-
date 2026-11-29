package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TextDecrease
import androidx.compose.material.icons.rounded.TextIncrease
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.model.HadithCollection
import com.example.data.model.HadithGrade
import com.example.data.model.HadithItem
import com.example.data.model.toArabicDigits
import com.example.ui.components.IslamicTopBar
import com.example.ui.components.ShareOptionsSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.GoldContainerLight
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldenOrnamentalDivider
import com.example.ui.theme.GradeDaifCrimson
import com.example.ui.theme.GradeHasanAmber
import com.example.ui.theme.GradeSahihGreen
import com.example.ui.theme.HadithInkBlack
import com.example.ui.theme.IslamicStarBadge
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.NaskhFontFamily
import com.example.ui.theme.PureWhite
import com.example.utils.ShareHelper

@Composable
fun HadithsScreen(
    getHadiths: (HadithCollection?) -> List<HadithItem>,
    favorites: List<FavoriteEntity>,
    fontSizeSp: Float,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onSetFontSize: (Float) -> Unit,
    onToggleFavorite: (HadithItem) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedCollection by remember { mutableStateOf<HadithCollection?>(null) }
    var shareHadith by remember { mutableStateOf<HadithItem?>(null) }

    val hadiths = remember(selectedCollection) { getHadiths(selectedCollection) }
    val bodyInkColor = if (darkTheme) MaterialTheme.colorScheme.onSurface else HadithInkBlack

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = strings.hadiths,
            subtitle = "صحيح البخاري • صحيح مسلم • الأربعين النووية",
            onBack = onBack,
            actions = {
                IconButton(
                    onClick = { onSetFontSize((fontSizeSp - 2f).coerceAtLeast(18f)) },
                    modifier = Modifier.testTag("hadith_font_dec")
                ) {
                    Icon(Icons.Rounded.TextDecrease, contentDescription = "تصغير الخط", tint = PureWhite)
                }
                IconButton(
                    onClick = { onSetFontSize((fontSizeSp + 2f).coerceAtMost(38f)) },
                    modifier = Modifier.testTag("hadith_font_inc")
                ) {
                    Icon(Icons.Rounded.TextIncrease, contentDescription = "تكبير الخط", tint = PureWhite)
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
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = selectedCollection == null,
                            onClick = { selectedCollection = null },
                            label = { Text(strings.allFilter, fontFamily = CairoFontFamily) }
                        )
                    }
                    items(HadithCollection.entries) { col ->
                        FilterChip(
                            selected = selectedCollection == col,
                            onClick = { selectedCollection = col },
                            label = { Text(col.titleAr, fontFamily = CairoFontFamily) }
                        )
                    }
                }

                // Scholarly Hadith Grade Distinction Strip (Sahih / Hasan / Da'if) + Current Font Size
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        GradeLegendPill("صحيح", GradeSahihGreen)
                        GradeLegendPill("حسن", GradeHasanAmber)
                        GradeLegendPill("ضعيف", GradeDaifCrimson)
                    }
                    Text(
                        text = "حجم الخط: ${fontSizeSp.toInt().toArabicDigits()}",
                        fontFamily = CairoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(hadiths, key = { it.id }) { item ->
                        val isFav = favorites.any { it.id == "HADITH:${item.id}" }
                        val gradeColor = when (item.grade) {
                            HadithGrade.SAHIH -> GradeSahihGreen
                            HadithGrade.HASAN -> GradeHasanAmber
                            HadithGrade.DAIF -> GradeDaifCrimson
                        }

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (darkTheme) MaterialTheme.colorScheme.surface else PureWhite
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, GoldPrimary.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = item.collection.titleAr,
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                fontFamily = CairoFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                        // Distinct Color-Coded Grade Badge (Sahih / Hasan / Daif)
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = gradeColor.copy(alpha = 0.14f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Verified,
                                                    contentDescription = item.grade.labelAr,
                                                    tint = gradeColor,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = item.grade.labelAr,
                                                    fontFamily = CairoFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.sp,
                                                    color = gradeColor
                                                )
                                            }
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { onToggleFavorite(item) }) {
                                            Icon(
                                                if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                                contentDescription = strings.favorite,
                                                tint = if (isFav) GoldPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        IconButton(onClick = {
                                            ShareHelper.copyToClipboard(
                                                context,
                                                item.titleAr,
                                                "${item.textAr}\n${strings.narratorLabel}: ${item.narratorAr}\n${item.sourceAndGradeAr}"
                                            )
                                        }) {
                                            Icon(Icons.Rounded.ContentCopy, contentDescription = strings.copy)
                                        }
                                        IconButton(onClick = { shareHadith = item }) {
                                            Icon(Icons.Rounded.Share, contentDescription = strings.share)
                                        }
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IslamicStarBadge(size = 20.dp, tint = GoldPrimary)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = item.titleAr,
                                        fontFamily = CairoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 17.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                // Clear Arabic Naskh Hadith Text in Crisp Ink Black
                                val hadithSize = (fontSizeSp * 0.85f).coerceIn(17f, 32f)
                                Text(
                                    text = item.textAr,
                                    fontFamily = NaskhFontFamily,
                                    fontSize = hadithSize.sp,
                                    lineHeight = (hadithSize * 1.75f).sp,
                                    color = bodyInkColor
                                )

                                GoldenOrnamentalDivider(color = GoldPrimary.copy(alpha = 0.4f))

                                // Distinct Narrator Display
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (darkTheme) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                    else GoldContainerLight
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Person,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "${strings.narratorLabel}: ",
                                            fontFamily = CairoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = item.narratorAr,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = bodyInkColor
                                        )
                                    }
                                }

                                Text(
                                    text = "${strings.sourceGradeLabel}: ${item.sourceAndGradeAr}",
                                    fontFamily = CairoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = gradeColor
                                )

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = strings.explanationLabel,
                                            fontFamily = CairoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = item.explanationAr,
                                            fontFamily = NaskhFontFamily,
                                            fontSize = 14.sp,
                                            lineHeight = 24.sp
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

    val sHadith = shareHadith
    if (sHadith != null) {
        val text = "${sHadith.titleAr}\n${sHadith.textAr}\n${strings.narratorLabel}: ${sHadith.narratorAr}\n${sHadith.sourceAndGradeAr}\nعبر تطبيق القرآن الكريم"
        ShareOptionsSheet(
            title = "مشاركة الحديث النبوي",
            previewText = text,
            onDismiss = { shareHadith = null },
            onCopy = { ShareHelper.copyToClipboard(context, sHadith.titleAr, text) },
            onShareWhatsapp = { ShareHelper.shareText(context, text, "com.whatsapp") },
            onShareFacebook = { ShareHelper.shareText(context, text, "com.facebook.katana") },
            onShareSystem = { ShareHelper.shareText(context, text) }
        )
    }
}

@Composable
private fun GradeLegendPill(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.12f)
    ) {
        Text(
            text = "● $label",
            fontFamily = CairoFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
