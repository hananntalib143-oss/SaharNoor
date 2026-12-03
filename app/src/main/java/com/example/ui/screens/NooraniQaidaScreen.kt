/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.V2ContentData
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NooraniQaidaScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var selectedLessonIndex by remember { mutableIntStateOf(0) }
    val lesson = V2ContentData.qaidaLessons[selectedLessonIndex]
    var lastSpoken by remember { mutableStateOf("") }
    var quizTargetIdx by remember { mutableIntStateOf(0) }
    var starsEarned by remember { mutableIntStateOf(0) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }

    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale("ar")
                ttsReady = true
            }
        }
        engine
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun speakSymbol(arabic: String, label: String) {
        lastSpoken = "$arabic • $label"
        if (ttsReady) {
            tts.speak(arabic, TextToSpeech.QUEUE_FLUSH, null, "qaida_$label")
        }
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
                title = S.t("Noorani Qaida", "نورانی قاعدہ", lang),
                subtitle = S.t("Tap any letter or harakah to hear it", "تلفظ سننے کے لیے کسی بھی حرف پر ٹیپ کریں", lang),
                onBack = onBack
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(V2ContentData.qaidaLessons) { item ->
                    val idx = item.number - 1
                    FilterChip(
                        selected = selectedLessonIndex == idx,
                        onClick = {
                            selectedLessonIndex = idx
                            quizTargetIdx = 0
                            quizFeedback = null
                        },
                        label = {
                            Text(
                                "${item.number}. ${if (lang == AppLang.UR || lang == AppLang.AR) item.titleUr else item.titleEn}"
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(lesson.subtitleEn, style = MaterialTheme.typography.bodyMedium, color = sahar.subtleText)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Star, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("$starsEarned", color = Gold, fontWeight = FontWeight.Bold)
                                }
                            }

                            if (lastSpoken.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = DeepEmerald.copy(alpha = 0.25f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Gold, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(lastSpoken, color = sahar.goldAccent, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                lesson.items.forEach { (glyph, label) ->
                                    GlassCard(
                                        modifier = Modifier.width(96.dp).testTag("qaida_glyph_$label"),
                                        cornerRadius = 16.dp,
                                        onClick = { speakSymbol(glyph, label) }
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            ArabicText(
                                                text = glyph,
                                                fontSize = (28 * prefs.arabicFontScale).sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(label, style = MaterialTheme.typography.labelMedium, color = sahar.goldAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Letter Recognition Practice
                item {
                    val targetPair = lesson.items[quizTargetIdx.coerceIn(0, lesson.items.lastIndex)]
                    val options = remember(lesson.id, quizTargetIdx) {
                        (listOf(targetPair) + lesson.items.filter { it != targetPair }.shuffled().take(2)).shuffled()
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Quick Practice", "فوری مشق", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            Text(
                                S.t("Which letter/sound is \"${targetPair.second}\"?", "\"${targetPair.second}\" کون سا حرف ہے؟", lang),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Button(
                                onClick = { speakSymbol(targetPair.first, targetPair.second) },
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory)
                            ) {
                                Icon(Icons.Default.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(S.t("Hear Sound", "آواز سنیں", lang))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                options.forEach { opt ->
                                    OutlinedButton(
                                        onClick = {
                                            if (opt == targetPair) {
                                                starsEarned++
                                                quizFeedback = S.t("MashaAllah! Correct.", "ماشاء اللہ! درست جواب۔", lang)
                                                quizTargetIdx = (quizTargetIdx + 1) % lesson.items.size
                                            } else {
                                                quizFeedback = S.t("Try again — tap to hear.", "دوبارہ کوشش کریں۔", lang)
                                            }
                                        },
                                        modifier = Modifier.weight(1f).height(56.dp)
                                    ) {
                                        Text(opt.first, fontSize = 22.sp)
                                    }
                                }
                            }
                            quizFeedback?.let { fb ->
                                Text(fb, color = EmeraldGlow, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
