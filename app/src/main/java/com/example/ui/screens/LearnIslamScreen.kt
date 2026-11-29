package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.HifzProgressEntity
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.ArabicLetter
import com.example.data.staticdata.LearnIslamData
import com.example.data.staticdata.SurahListData
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.utils.ShareCardGenerator
import com.example.utils.SoundEffects

@Composable
fun LearnIslamScreen(
    prefs: UserPreferences,
    hifzProgress: List<HifzProgressEntity>,
    onOpenSurah: (Int) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var activeTab by remember { mutableIntStateOf(0) } // 0=Kalimas, 1=Pillars, 2=Guides, 3=Kids
    var expandedGuideId by remember { mutableStateOf<String?>("wudu") }
    var selectedLetter by remember { mutableStateOf<ArabicLetter?>(LearnIslamData.arabicAlphabet.first()) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var quizScore by remember { mutableIntStateOf(0) }
    var selectedAnswer by remember { mutableStateOf<Int?>(null) }
    var quizFinished by remember { mutableStateOf(false) }

    val shortSurahNums = remember { listOf(1, 103, 108, 112, 113, 114) }
    val shortSurahs = remember {
        SurahListData.all114.filter { it.number in shortSurahNums }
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
                title = S.t("Learn Islam & Kids", "اسلامی تعلیمات و بچوں کا گوشہ", lang),
                subtitle = S.t("Kalimas, Pillars, Guides & Kids Corner", "کلمے، ارکان، وضو و نماز اور بچوں کی تعلیم", lang),
                onBack = onBack
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tabs = listOf(
                    0 to S.t("6 Kalimas", "۶ کلمے", lang),
                    1 to S.t("Pillars", "ارکان", lang),
                    2 to S.t("Guides", "طریقہ کار", lang),
                    3 to S.t("Kids Corner", "بچوں کا گوشہ", lang)
                )
                items(tabs) { (idx, label) ->
                    FilterChip(
                        selected = activeTab == idx,
                        onClick = { activeTab = idx },
                        label = { Text(label) },
                        modifier = Modifier.testTag("learn_tab_$idx"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = DeepEmerald,
                            selectedLabelColor = Ivory
                        )
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        items(LearnIslamData.sixKalimas, key = { it.number }) { k ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (lang == AppLang.UR) k.titleUr else k.titleEn,
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 21.sp,
                                        color = sahar.goldAccent
                                    )
                                    ArabicText(
                                        text = k.arabic,
                                        fontSize = (22 * prefs.arabicFontScale).sp
                                    )
                                    Text(
                                        text = k.transliteration,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = sahar.emeraldGlow
                                    )
                                    Text(
                                        text = k.english,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    UrduText(
                                        text = k.urdu,
                                        fontSize = (15 * prefs.urduFontScale).sp,
                                        color = sahar.subtleText
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText(k.titleEn, "${k.arabic}\n${k.english}\n${k.urdu}"))
                                            Toast.makeText(context, S.t("Copied", "کاپی ہو گیا", lang), Toast.LENGTH_SHORT).show()
                                        }) {
                                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Kalima", tint = sahar.subtleText)
                                        }
                                        IconButton(onClick = {
                                            ShareCardGenerator.shareIslamicCard(
                                                context,
                                                k.titleEn,
                                                k.arabic,
                                                if (lang == AppLang.UR) k.urdu else k.english,
                                                "SaharNoor • Six Kalimas"
                                            )
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = "Share Kalima", tint = sahar.goldAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item {
                            Text(
                                S.t("5 Pillars of Islam", "اسلام کے ۵ ارکان", lang),
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = sahar.goldAccent
                            )
                        }
                        items(LearnIslamData.pillarsOfIslam) { p ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        if (lang == AppLang.UR) p.titleUr else p.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.goldAccent
                                    )
                                    if (lang == AppLang.UR) {
                                        UrduText(p.descUr, fontSize = 15.sp)
                                    } else {
                                        Text(p.descEn, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                        item {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                S.t("6 Articles of Faith (Iman)", "ایمان کے ۶ بنیادی عقائد", lang),
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = sahar.goldAccent
                            )
                        }
                        items(LearnIslamData.pillarsOfIman) { p ->
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        if (lang == AppLang.UR) p.titleUr else p.titleEn,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.emeraldGlow
                                    )
                                    if (lang == AppLang.UR) {
                                        UrduText(p.descUr, fontSize = 15.sp)
                                    } else {
                                        Text(p.descEn, style = MaterialTheme.typography.bodyLarge)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        items(LearnIslamData.guides, key = { it.id }) { guide ->
                            val expanded = expandedGuideId == guide.id
                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { expandedGuideId = if (expanded) null else guide.id }
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                if (lang == AppLang.UR) guide.titleUr else guide.titleEn,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = sahar.goldAccent
                                            )
                                            Text(
                                                if (lang == AppLang.UR) guide.summaryUr else guide.summaryEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = sahar.subtleText
                                            )
                                        }
                                        Icon(
                                            if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                            contentDescription = "Expand guide",
                                            tint = sahar.goldAccent
                                        )
                                    }
                                    AnimatedVisibility(visible = expanded) {
                                        Column(
                                            modifier = Modifier.padding(top = 12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            val steps = if (lang == AppLang.UR) guide.stepsUr else guide.stepsEn
                                            steps.forEach { step ->
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                ) {
                                                    Text(
                                                        text = step,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                                        style = MaterialTheme.typography.bodyMedium
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Kids Corner
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.ChildCare, contentDescription = null, tint = Gold)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            S.t("Arabic Alphabet Explorer", "عربی حروفِ تہجی", lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = sahar.goldAccent
                                        )
                                    }
                                    selectedLetter?.let { letter ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(18.dp),
                                            color = DeepEmerald.copy(alpha = 0.35f),
                                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = letter.letter,
                                                    fontFamily = AmiriFontFamily,
                                                    fontSize = 48.sp,
                                                    color = SoftGold
                                                )
                                                Spacer(Modifier.width(18.dp))
                                                Column {
                                                    Text(
                                                        text = "${letter.nameEn} • ${letter.nameUr}",
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = Ivory
                                                    )
                                                    Text(
                                                        text = S.t("Sound: \"${letter.sound}\"", "آواز: \"${letter.sound}\"", lang),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = EmeraldGlow
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    // 4-column rows of Arabic letters
                                    val rows = LearnIslamData.arabicAlphabet.chunked(7)
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        rows.forEach { rowLetters ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                rowLetters.forEach { l ->
                                                    val active = selectedLetter?.letter == l.letter
                                                    Surface(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .height(48.dp)
                                                            .clickable {
                                                                selectedLetter = l
                                                                SoundEffects.playTasbihClick()
                                                            },
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = if (active) Gold else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = l.letter,
                                                                fontFamily = AmiriFontFamily,
                                                                fontSize = 22.sp,
                                                                color = if (active) Midnight else MaterialTheme.colorScheme.onSurface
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

                        // Short Surahs Memorization Tracker
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.MenuBook, contentDescription = null, tint = EmeraldGlow)
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            S.t("Short Surahs for Memorization", "حفظ کے لیے مختصر سورتیں", lang),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = sahar.goldAccent
                                        )
                                    }
                                    shortSurahs.forEach { s ->
                                        val hifz = hifzProgress.find { it.surahNumber == s.number }
                                        val memCount = hifz?.memorizedAyahsCsv?.split(",")?.count { it.isNotBlank() } ?: 0
                                        val pct = (memCount.toFloat() / s.ayahCount.coerceAtLeast(1)).coerceIn(0f, 1f)
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
                                                .clickable { onOpenSurah(s.number) }
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    "${s.englishName} (${s.arabicName})",
                                                    style = MaterialTheme.typography.titleSmall
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                LinearProgressIndicator(
                                                    progress = { pct },
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(CircleShape),
                                                    color = EmeraldGlow
                                                )
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Text(
                                                "$memCount/${s.ayahCount}",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = sahar.goldAccent
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Kids Islamic Quiz
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Text(
                                        S.t("Islamic Knowledge Quiz", "اسلامی کوئز", lang),
                                        fontFamily = CormorantGaramondFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = sahar.goldAccent
                                    )
                                    if (quizFinished) {
                                        Text(
                                            S.t(
                                                "MashaAllah! You scored $quizScore out of ${LearnIslamData.kidsQuiz.size}.",
                                                "ماشاءاللہ! آپ کا اسکور ${LearnIslamData.kidsQuiz.size} میں سے $quizScore ہے۔",
                                                lang
                                            ),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = EmeraldGlow
                                        )
                                        Button(
                                            onClick = {
                                                quizIndex = 0
                                                quizScore = 0
                                                selectedAnswer = null
                                                quizFinished = false
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                                            modifier = Modifier.fillMaxWidth().height(48.dp)
                                        ) {
                                            Icon(Icons.Default.Refresh, contentDescription = null)
                                            Spacer(Modifier.width(8.dp))
                                            Text(S.t("Play Again", "دوبارہ کھیلیں", lang))
                                        }
                                    } else {
                                        val q = LearnIslamData.kidsQuiz[quizIndex]
                                        Text(
                                            S.t("Question ${quizIndex + 1} of ${LearnIslamData.kidsQuiz.size}", "سوال ${quizIndex + 1} از ${LearnIslamData.kidsQuiz.size}", lang),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = sahar.subtleText
                                        )
                                        Text(
                                            if (lang == AppLang.UR) q.questionUr else q.questionEn,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        val opts = if (lang == AppLang.UR) q.optionsUr else q.optionsEn
                                        opts.forEachIndexed { idx, opt ->
                                            val chosen = selectedAnswer == idx
                                            val isCorrect = idx == q.correctIndex
                                            val bg = when {
                                                selectedAnswer == null -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                                isCorrect -> DeepEmerald.copy(alpha = 0.55f)
                                                chosen -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                                            }
                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(enabled = selectedAnswer == null) {
                                                        selectedAnswer = idx
                                                        if (idx == q.correctIndex) {
                                                            quizScore++
                                                            SoundEffects.playTargetChime()
                                                        } else {
                                                            SoundEffects.playTasbihClick()
                                                        }
                                                    },
                                                shape = RoundedCornerShape(14.dp),
                                                color = bg,
                                                border = if (chosen || (selectedAnswer != null && isCorrect)) BorderStroke(1.dp, Gold) else null
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(14.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(opt, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                                                    if (selectedAnswer != null && isCorrect) {
                                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow)
                                                    }
                                                }
                                            }
                                        }
                                        if (selectedAnswer != null) {
                                            OutlinedButton(
                                                onClick = {
                                                    if (quizIndex < LearnIslamData.kidsQuiz.lastIndex) {
                                                        quizIndex++
                                                        selectedAnswer = null
                                                    } else {
                                                        quizFinished = true
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth().height(48.dp)
                                            ) {
                                                Text(
                                                    if (quizIndex < LearnIslamData.kidsQuiz.lastIndex)
                                                        S.t("Next Question", "اگلا سوال", lang)
                                                    else
                                                        S.t("See Score", "نتیجہ دیکھیں", lang)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
