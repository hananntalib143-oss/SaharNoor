/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Abc
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Brand
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.Routes
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DawnViolet
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.LocalSaharColors

private data class MoreTile(
    val titleEn: String,
    val titleUr: String,
    val subEn: String,
    val subUr: String,
    val icon: ImageVector,
    val accent: Color,
    val route: String,
    val tag: String
)

@Composable
fun MoreHubScreen(
    prefs: UserPreferences,
    onNavigate: (String) -> Unit
) {
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    val worshipTiles = listOf(
        MoreTile("Duas & Adhkar", "مسنون دعائیں و اذکار", "40+ Hisnul Muslim duas", "۴۰ سے زائد مسنون دعائیں", Icons.Default.VolunteerActivism, Gold, Routes.DUAS, "more_duas"),
        MoreTile("Qibla & AR", "قبلہ نما اور اے آر", "2D compass & AR Beta", "سمتِ کعبہ اور اے آر", Icons.Default.Explore, EmeraldGlow, Routes.QIBLA, "more_qibla"),
        MoreTile("Islamic Calendar", "اسلامی تقویم", "Hijri, fasts & .ics export", "ہجری تاریخ و برآمد", Icons.Default.CalendarMonth, DawnRose, Routes.CALENDAR, "more_calendar"),
        MoreTile("99 Names of Allah", "اسماء الحسنیٰ", "Meaning & Tasbih practice", "معانی اور تسبیح", Icons.Default.Star, Gold, Routes.NAMES99, "more_names99"),
        MoreTile("Sakinah Heart Calm", "سکینہ و اطمینان", "Breath dhikr & matched Dua", "سانس کے ساتھ ذکر", Icons.Default.Favorite, EmeraldGlow, Routes.SAKINAH, "more_sakinah"),
        MoreTile("Hajj & Umrah", "حج و عمرہ گائیڈ", "Tawaf/Sa'i & packing list", "طواف کاؤنٹر و مناسک", Icons.Default.Mosque, Gold, Routes.HAJJ_UMRAH, "more_hajj")
    )

    val knowledgeTiles = listOf(
        MoreTile("Hadith Library", "احادیثِ مبارکہ", "Bukhari, Muslim, Nawawi", "مستند کتبِ حدیث", Icons.Default.MenuBook, Gold, Routes.HADITH, "more_hadith"),
        MoreTile("Seerah Timeline ﷺ", "سیرتِ نبوی ﷺ", "Chronological milestones", "سیرت کے اہم واقعات", Icons.Default.HistoryEdu, DawnRose, Routes.SEERAH, "more_seerah"),
        MoreTile("Noorani Qaida", "نورانی قاعدہ", "Tap letters for Arabic audio", "عربی تلفظ اور مشق", Icons.Default.Abc, EmeraldGlow, Routes.QAIDA, "more_qaida"),
        MoreTile("Learn Islam & Kids", "اسلامی تعلیمات و بچے", "Kalimas & Wudu/Salah guides", "کلمے، وضو اور نماز", Icons.Default.School, Gold, Routes.LEARN, "more_learn"),
        MoreTile("Daily Quiz", "روزانہ کوئز", "Knowledge & streaks", "علمی سوالات و تسلسل", Icons.Default.Quiz, EmeraldGlow, Routes.DAILY_QUIZ, "more_quiz"),
        MoreTile("Ask SaharNoor AI", "سحر نور اے آئی", "Q&A, Dua Finder & Planner", "رہنمائی، دعا اور پلانر", Icons.Default.AutoAwesome, DawnViolet, Routes.ASK_AI, "more_ask_ai")
    )

    val personalTiles = listOf(
        MoreTile("Islamic Card Studio", "اسلامی کارڈ اسٹوڈیو", "Design & share verse PNGs", "خوبصورت کارڈ بنائیں", Icons.Default.Palette, Gold, Routes.CARD_STUDIO, "more_card_studio"),
        MoreTile("Shukr & Dua Journal", "شکر و دعا جرنل", "Private notes with PIN lock", "پن لاک کے ساتھ ڈائری", Icons.Default.EditNote, EmeraldGlow, Routes.JOURNAL, "more_journal"),
        MoreTile("Sadaqah & Zakat Log", "صدقہ و زکوٰۃ ریکارڈ", "Charity log & Hijri reminder", "صدقہ ریکارڈ و زکوٰۃ", Icons.Default.VolunteerActivism, DawnRose, Routes.SADAQAH, "more_sadaqah"),
        MoreTile("Zakat & Fitrana", "زکوٰۃ اور فطرانہ", "Nisab & 2.5% calculator", "نصاب کے مطابق زکوٰۃ", Icons.Default.Balance, Gold, Routes.ZAKAT, "more_zakat"),
        MoreTile("Nearby Masjids", "قریبی مساجد", "Masjids & Halal food map", "مساجد اور حلال کھانے", Icons.Default.Mosque, EmeraldGlow, Routes.MASJIDS, "more_masjids"),
        MoreTile("Ibadah Tracker", "عبادات کا ریکارڈ", "Daily score, chart & badges", "نیک اعمال اور تسلسل", Icons.Default.TrackChanges, DawnRose, Routes.IBADAH, "more_ibadah"),
        MoreTile("Islamic Baby Names", "بچوں کے اسلامی نام", "50+ Arabic & Qur'anic names", "بامعنی اسلامی نام", Icons.Default.ChildCare, Gold, Routes.BABY_NAMES, "more_baby_names"),
        MoreTile("Permissions Center", "اجازتوں کا مرکز", "GPS, Mic & Camera toggles", "اجازتیں منظم کریں", Icons.Default.Security, EmeraldGlow, Routes.PERMISSIONS, "more_permissions"),
        MoreTile("Settings & Backup", "ترتیبات و بیک اپ", "Themes, RTL, Easy Mode", "تھیم، زبان اور بیک اپ", Icons.Default.Settings, Gold, Routes.SETTINGS, "more_settings"),
        MoreTile("About SaharNoor", "تعارف سحر نور", "Creator credit & sources", "تخلیق کار اور حوالہ جات", Icons.Default.Info, DawnRose, Routes.ABOUT, "more_about")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LazyColumn(
            modifier = Modifier.widthIn(max = 560.dp).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = S.t("Explore SaharNoor", "مزید خصوصیات", lang),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = S.appTagline(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = sahar.goldAccent
                    )
                }
            }

            item {
                MoreSection(
                    title = S.t("Worship, Calm & Pilgrimage", "عبادات، سکینہ اور حج و عمرہ", lang),
                    tiles = worshipTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
            item {
                MoreSection(
                    title = S.t("Knowledge, Seerah & Noor AI", "علم، سیرت اور سحر نور اے آئی", lang),
                    tiles = knowledgeTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
            item {
                MoreSection(
                    title = S.t("Studio, Charity, Journal & Settings", "اسٹوڈیو، صدقہ، جرنل اور ترتیبات", lang),
                    tiles = personalTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${Brand.APP_NAME} v${Brand.VERSION} • ${Brand.TAGLINE_EN}",
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = sahar.goldAccent
                    )
                    Text(
                        text = Brand.creatorLine(lang),
                        style = MaterialTheme.typography.labelMedium,
                        color = sahar.subtleText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = Brand.copyrightLine(lang),
                        style = MaterialTheme.typography.labelSmall,
                        color = sahar.subtleText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreSection(
    title: String,
    tiles: List<MoreTile>,
    lang: AppLang,
    onNavigate: (String) -> Unit
) {
    val sahar = LocalSaharColors.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = sahar.goldAccent,
            fontWeight = FontWeight.Bold
        )
        tiles.chunked(2).forEach { rowTiles ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowTiles.forEach { tile ->
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(tile.tag),
                        onClick = { onNavigate(tile.route) }
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(40.dp),
                                shape = CircleShape,
                                color = DeepEmerald.copy(alpha = 0.35f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = S.t(tile.titleEn, tile.titleUr, lang),
                                        tint = tile.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = S.t(tile.titleEn, tile.titleUr, lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Text(
                                text = S.t(tile.subEn, tile.subUr, lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = sahar.subtleText,
                                maxLines = 2
                            )
                        }
                    }
                }
                if (rowTiles.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
