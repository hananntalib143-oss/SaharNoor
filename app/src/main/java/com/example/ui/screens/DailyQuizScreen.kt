/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.V2ContentData
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import java.util.Calendar

@Composable
fun DailyQuizScreen(
    prefs: UserPreferences,
    onRecordQuizCompletion: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val questions = V2ContentData.dailyQuizQuestions
    val initialIndex = remember {
        Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % questions.size
    }

    var currentIndex by remember { mutableIntStateOf(initialIndex) }
    var selectedOption by remember(currentIndex) { mutableStateOf<Int?>(null) }
    var sessionScore by remember { mutableIntStateOf(0) }

    val q = questions[currentIndex % questions.size]
    val options = if (lang == AppLang.UR || lang == AppLang.AR) q.optionsUr else q.optionsEn

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Daily Islamic Quiz", "روزانہ اسلامی کوئز", lang),
                subtitle = S.t("Test & grow your Islamic knowledge", "اپنا اسلامی علم بڑھائیں", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    S.t("Streak: ${prefs.quizStreak}d", "تسلسل: ${prefs.quizStreak} دن", lang),
                                    fontWeight = FontWeight.Bold,
                                    color = sahar.goldAccent
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = EmeraldGlow)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    S.t("Session Score: $sessionScore", "اسکور: $sessionScore", lang),
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldGlow
                                )
                            }
                        }
                    }
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = S.t("Question ${(currentIndex % questions.size) + 1} of ${questions.size}", "سوال ${(currentIndex % questions.size) + 1}", lang),
                                style = MaterialTheme.typography.labelLarge,
                                color = sahar.goldAccent
                            )
                            Text(
                                text = if (lang == AppLang.UR || lang == AppLang.AR) q.questionUr else q.questionEn,
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )

                            options.forEachIndexed { idx, optText ->
                                val answered = selectedOption != null
                                val isChosen = selectedOption == idx
                                val isRight = idx == q.correctIndex
                                val bgColor = when {
                                    answered && isRight -> DeepEmerald.copy(alpha = 0.45f)
                                    answered && isChosen && !isRight -> MaterialTheme.colorScheme.error.copy(alpha = 0.2f)
                                    else -> sahar.glassSurface
                                }
                                val borderColor = when {
                                    answered && isRight -> EmeraldGlow
                                    answered && isChosen && !isRight -> MaterialTheme.colorScheme.error
                                    else -> sahar.glassBorder
                                }

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(enabled = !answered) {
                                            selectedOption = idx
                                            val correct = idx == q.correctIndex
                                            if (correct) sessionScore++
                                            onRecordQuizCompletion(correct)
                                        }
                                        .testTag("quiz_option_$idx"),
                                    color = bgColor,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, borderColor)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(optText, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                        if (answered && isRight) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            if (selectedOption != null) {
                                val correct = selectedOption == q.correctIndex
                                Text(
                                    text = if (correct) {
                                        S.t("MashaAllah! Correct answer.", "ماشاء اللہ! بالکل درست جواب۔", lang)
                                    } else {
                                        S.t("Correct answer: ${options[q.correctIndex]}", "درست جواب: ${options[q.correctIndex]}", lang)
                                    },
                                    color = if (correct) EmeraldGlow else Color(0xFFF3DC9A),
                                    fontWeight = FontWeight.SemiBold
                                )
                                Button(
                                    onClick = { currentIndex = (currentIndex + 1) % questions.size },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                    modifier = Modifier.fillMaxWidth().height(48.dp)
                                ) {
                                    Text(S.t("Next Question", "اگلا سوال", lang))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
