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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.School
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.Routes
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DawnRose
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
        MoreTile("Qibla Compass", "قبلہ نما", "Bearing & live compass", "کعبہ شریف کی سمت", Icons.Default.Explore, EmeraldGlow, Routes.QIBLA, "more_qibla"),
        MoreTile("Islamic Calendar", "اسلامی تقویم", "Hijri dates & fasting", "ہجری تاریخ و روزے", Icons.Default.CalendarMonth, DawnRose, Routes.CALENDAR, "more_calendar"),
        MoreTile("99 Names of Allah", "اسماء الحسنیٰ", "Meaning & Tasbih practice", "معانی اور تسبیح", Icons.Default.Star, Gold, Routes.NAMES99, "more_names99")
    )

    val knowledgeTiles = listOf(
        MoreTile("Hadith Library", "احادیثِ مبارکہ", "Bukhari, Muslim, Nawawi", "مستند کتبِ حدیث", Icons.Default.MenuBook, Gold, Routes.HADITH, "more_hadith"),
        MoreTile("Learn Islam & Kids", "اسلامی تعلیمات و بچے", "Kalimas, Guides & Quiz", "کلمے، وضو، نماز اور کوئز", Icons.Default.School, EmeraldGlow, Routes.LEARN, "more_learn"),
        MoreTile("Ask SaharNoor AI", "سحر نور اے آئی", "Qur'an & Sunnah Q&A", "قرآن و سنت کے مطابق رہنمائی", Icons.Default.AutoAwesome, DawnRose, Routes.ASK_AI, "more_ask_ai"),
        MoreTile("Islamic Baby Names", "بچوں کے اسلامی نام", "50+ Arabic & Qur'anic names", "بامعنی اسلامی نام", Icons.Default.ChildCare, Gold, Routes.BABY_NAMES, "more_baby_names")
    )

    val communityTiles = listOf(
        MoreTile("Zakat & Fitrana", "زکوٰۃ اور فطرانہ", "Nisab & 2.5% calculator", "نصاب کے مطابق زکوٰۃ", Icons.Default.Balance, Gold, Routes.ZAKAT, "more_zakat"),
        MoreTile("Nearby Masjids", "قریبی مساجد", "Masjids & Halal food map", "مساجد اور حلال کھانے", Icons.Default.Mosque, EmeraldGlow, Routes.MASJIDS, "more_masjids"),
        MoreTile("Ibadah Tracker", "عبادات کا ریکارڈ", "Daily score, chart & badges", "نیک اعمال اور تسلسل", Icons.Default.TrackChanges, DawnRose, Routes.IBADAH, "more_ibadah"),
        MoreTile("Settings & Backup", "ترتیبات و بیک اپ", "Theme, RTL, JSON backup", "تھیم، زبان اور بیک اپ", Icons.Default.Settings, Gold, Routes.SETTINGS, "more_settings")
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
                    title = S.t("Worship & Daily Adhkar", "عبادات اور اذکار", lang),
                    tiles = worshipTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
            item {
                MoreSection(
                    title = S.t("Knowledge, Kids & Noor AI", "علم، بچوں کا گوشہ اور اے آئی", lang),
                    tiles = knowledgeTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
            item {
                MoreSection(
                    title = S.t("Community, Charity & Settings", "معاشرہ، زکوٰۃ اور ترتیبات", lang),
                    tiles = communityTiles,
                    lang = lang,
                    onNavigate = onNavigate
                )
            }
        }
    }
}

@Composable
private fun MoreSection(
    title: String,
    tiles: List<MoreTile>,
    lang: com.example.data.model.AppLang,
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
            }
        }
    }
}
