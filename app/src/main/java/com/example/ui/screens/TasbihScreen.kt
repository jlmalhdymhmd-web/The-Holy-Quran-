package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TasbihEntity
import com.example.data.model.TasbihPhrasesCatalog
import com.example.data.model.toArabicDigits
import com.example.ui.components.IslamicTopBar
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.PureWhite

@Composable
fun TasbihScreen(
    tasbihCounts: Map<String, TasbihEntity>,
    onIncrement: (String) -> Unit,
    onReset: (String) -> Unit,
    onBack: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedPhrase by remember { mutableStateOf(TasbihPhrasesCatalog.all.first()) }
    var targetCycle by remember { mutableIntStateOf(33) }
    var vibrationEnabled by remember { mutableStateOf(true) }

    val entity = tasbihCounts[selectedPhrase.id]
    val currentCount = entity?.currentCount ?: 0
    val totalCount = entity?.totalCount ?: 0L
    val grandTotal = tasbihCounts.values.sumOf { it.totalCount }

    val cycleValue = if (targetCycle > 0) (currentCount % targetCycle) else currentCount
    val progress = if (targetCycle > 0) {
        if (currentCount > 0 && currentCount % targetCycle == 0) 1f else cycleValue.toFloat() / targetCycle.toFloat()
    } else 1f
    val animatedProgress by animateFloatAsState(targetValue = progress, label = "tasbih_ring")

    fun triggerVibration(isMilestone: Boolean) {
        if (!vibrationEnabled) return
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    val duration = if (isMilestone) 75L else 22L
                    vibrator.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(if (isMilestone) 75L else 22L)
                }
            }
        } catch (_: Exception) {
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        IslamicTopBar(
            title = strings.tasbih,
            subtitle = "${strings.totalCount}: ${grandTotal.toInt().toArabicDigits()}",
            onBack = onBack,
            actions = {
                IconButton(onClick = { vibrationEnabled = !vibrationEnabled }) {
                    Icon(
                        imageVector = Icons.Rounded.Vibration,
                        contentDescription = "Toggle vibration",
                        tint = if (vibrationEnabled) GoldBright else PureWhite.copy(alpha = 0.4f)
                    )
                }
            }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 6 Required Dhikr Phrases Selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(TasbihPhrasesCatalog.all, key = { it.id }) { phrase ->
                    val selected = phrase.id == selectedPhrase.id
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .border(
                                1.dp,
                                if (selected) GoldPrimary else MaterialTheme.colorScheme.outline,
                                RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedPhrase = phrase }
                            .testTag("tasbih_phrase_${phrase.id}"),
                        color = if (selected) EmeraldDeep else MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = phrase.textAr,
                                fontFamily = AmiriFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = if (selected) GoldBright else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // Target Cycle Selector (33, 100, ∞)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.targetCycle, fontFamily = CairoFontFamily, fontSize = 13.sp)
                listOf(33 to "٣٣", 100 to "١٠٠", 0 to "∞").forEach { (tgt, lbl) ->
                    FilterChip(
                        selected = targetCycle == tgt,
                        onClick = { targetCycle = tgt },
                        label = { Text(lbl, fontFamily = CairoFontFamily) }
                    )
                }
            }

            // Active Phrase Banner
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = selectedPhrase.textAr,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = selectedPhrase.virtueAr,
                    fontFamily = CairoFontFamily,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Large Circular Interactive Tasbih Button
            val interactionSource = remember { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .size(256.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(EmeraldDeep, EmeraldDark, ObsidianBlack)
                        )
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = ripple(color = GoldBright)
                    ) {
                        val nextCount = currentCount + 1
                        val isMilestone = targetCycle > 0 && nextCount % targetCycle == 0
                        triggerVibration(isMilestone)
                        onIncrement(selectedPhrase.id)
                    }
                    .testTag("tasbih_tap_circle"),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                    drawArc(
                        color = GoldPrimary.copy(alpha = 0.18f),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = GoldBright,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedProgress,
                        useCenter = false,
                        style = Stroke(width = 16f, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = currentCount.toArabicDigits(),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 54.sp,
                        color = GoldBright
                    )
                    if (targetCycle > 0) {
                        Text(
                            text = "من ${targetCycle.toArabicDigits()}",
                            fontFamily = CairoFontFamily,
                            fontSize = 14.sp,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "اضغط للتسبيح",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = GoldBright.copy(alpha = 0.85f)
                    )
                }
            }

            // Saved Stats & Reset Button
            Row(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "مجموع هذا الذكر",
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = totalCount.toInt().toArabicDigits(),
                        fontFamily = CairoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(
                    onClick = { onReset(selectedPhrase.id) },
                    modifier = Modifier.testTag("tasbih_reset_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = strings.reset, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.reset, fontFamily = CairoFontFamily)
                }
            }
        }
    }
}
