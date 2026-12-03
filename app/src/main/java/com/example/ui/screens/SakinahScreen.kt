/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.V2ContentData
import com.example.i18n.S
import com.example.motion.SaharHaptics
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SakinahScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val context = LocalContext.current

    var selectedMood by remember { mutableStateOf(V2ContentData.sakinahMoods[1]) } // Default Anxious -> Peace
    var dhikrTapCount by remember(selectedMood.id) { mutableIntStateOf(0) }
    val pairedDua = remember(selectedMood.duaId) {
        DuasData.all.find { it.id == selectedMood.duaId }
    }

    val breathTransition = rememberInfiniteTransition(label = "sakinahBreath")
    val breathPhase by breathTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathScale"
    )
    val scale = if (sahar.reduceMotion) 1f else (0.86f + 0.18f * breathPhase)
    val breathLabel = if (breathPhase < 0.5f) {
        S.t("Breathe in • Remember Allah", "سانس اندر لیں • ذکرِ الٰہی", lang)
    } else {
        S.t("Breathe out • Trust in Allah", "سانس باہر چھوڑیں • توکل", lang)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Sakinah • Heart Calm", "سکینہ • دل کا اطمینان", lang),
                subtitle = S.t("Breath-paced dhikr, verified Ayah & paired Dua", "سانس کے ساتھ ذکر، قرآنی آیت اور مسنون دعا", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(S.t("How is your heart feeling?", "آپ کی کیفیت کیسی ہے؟", lang), style = MaterialTheme.typography.titleSmall, color = sahar.goldAccent)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                V2ContentData.sakinahMoods.forEach { mood ->
                                    FilterChip(
                                        selected = selectedMood.id == mood.id,
                                        onClick = { selectedMood = mood },
                                        label = {
                                            Text(if (lang == AppLang.UR || lang == AppLang.AR) mood.titleUr else mood.titleEn)
                                        },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                        }
                    }
                }

                // Breath-Paced Dhikr Circle
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(breathLabel, color = sahar.emeraldGlow, fontWeight = FontWeight.SemiBold)
                            Box(
                                modifier = Modifier
                                    .size(196.dp)
                                    .scale(scale)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(EmeraldGlow.copy(alpha = 0.25f), DeepEmerald.copy(alpha = 0.7f))
                                        )
                                    )
                                    .border(2.dp, Gold.copy(alpha = 0.7f), CircleShape)
                                    .clickable {
                                        dhikrTapCount++
                                        SaharHaptics.trigger(
                                            context,
                                            if (dhikrTapCount % 33 == 0) SaharHaptics.Pattern.MILESTONE else SaharHaptics.Pattern.TAP,
                                            prefs.tasbihHaptics
                                        )
                                    }
                                    .testTag("sakinah_breath_orb"),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = "$dhikrTapCount",
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 40.sp,
                                        color = SoftGold
                                    )
                                    Text(
                                        text = selectedMood.translit,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Ivory,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2
                                    )
                                }
                            }
                            ArabicText(
                                text = selectedMood.arabicDhikr,
                                fontSize = (24 * prefs.arabicFontScale).sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Matched Ayah
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(selectedMood.ayahRef, style = MaterialTheme.typography.labelLarge, color = sahar.goldAccent)
                            ArabicText(text = selectedMood.ayahArabic, fontSize = (24 * prefs.arabicFontScale).sp)
                            if (lang == AppLang.UR || lang == AppLang.AR) {
                                UrduText(text = selectedMood.ayahUr, fontSize = (16 * prefs.urduFontScale).sp)
                            } else {
                                Text(selectedMood.ayahEn, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                }

                // Paired Dua
                pairedDua?.let { dua ->
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) dua.titleUr else dua.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                                ArabicText(text = dua.arabic, fontSize = (22 * prefs.arabicFontScale).sp)
                                Text(dua.transliteration, style = MaterialTheme.typography.bodySmall, color = sahar.subtleText)
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) dua.urdu else dua.english,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(dua.reference, style = MaterialTheme.typography.labelSmall, color = sahar.emeraldGlow)
                            }
                        }
                    }
                }
            }
        }
    }
}
