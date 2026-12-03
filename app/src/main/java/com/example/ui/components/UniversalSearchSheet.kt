/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.SearchHit
import com.example.data.remote.QuranApi
import com.example.data.staticdata.BabyNamesData
import com.example.data.staticdata.DuasData
import com.example.data.staticdata.HadithData
import com.example.data.staticdata.Names99Data
import com.example.data.staticdata.SurahListData
import com.example.data.staticdata.V2ContentData
import com.example.i18n.S
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold

/**
 * Universal in-app search across Surahs, Duas, Hadith, 99 Names, Baby Names, Seerah,
 * Daily Amal, and all v1 + v2 features. Normalizes Arabic harakat automatically.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversalSearchSheet(
    lang: AppLang,
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sahar = LocalSaharColors.current
    var query by remember { mutableStateOf("") }

    val featureHits = remember(lang) {
        listOf(
            SearchHit("feat_quran", "Feature", S.t("Noble Qur'an & Mushaf", "قرآن مجید اور مصحف", lang), "Surahs, Tafsir, Tajweed, Hifz", route = Routes.QURAN),
            SearchHit("feat_tasbih", "Feature", S.t("Digital Tasbih & Wird", "ڈیجیٹل تسبیح و ورد", lang), "5 Skins, Voice Tasbih, Challenges", route = Routes.TASBIH),
            SearchHit("feat_prayer", "Feature", S.t("Prayer Times & Ramadan", "اوقاتِ نماز و رمضان", lang), "Jamaat, Qaza, Ramadan 2.0", route = Routes.PRAYER),
            SearchHit("feat_duas", "Feature", S.t("Masnoon Duas & Adhkar", "مسنون دعائیں", lang), "Morning & Evening Adhkar", route = Routes.DUAS),
            SearchHit("feat_qibla", "Feature", S.t("Qibla Compass & AR", "قبلہ نما اور اے آر", lang), "Live bearing to Makkah", route = Routes.QIBLA),
            SearchHit("feat_sakinah", "Feature", S.t("Sakinah Breath & Mood", "سکینہ اور ذہنی سکون", lang), "Dhikr breathing & heart ease", route = Routes.SAKINAH),
            SearchHit("feat_card_studio", "Feature", S.t("Islamic Card Studio", "اسلامی کارڈ اسٹوڈیو", lang), "Create & share verse cards", route = Routes.CARD_STUDIO),
            SearchHit("feat_hajj", "Feature", S.t("Hajj & Umrah Companion", "حج و عمرہ گائیڈ", lang), "Tawaf/Sa'i counter & checklist", route = Routes.HAJJ_UMRAH),
            SearchHit("feat_seerah", "Feature", S.t("Seerah Timeline ﷺ", "سیرت النبی ﷺ ٹائم لائن", lang), "Life of Prophet Muhammad ﷺ", route = Routes.SEERAH),
            SearchHit("feat_qaida", "Feature", S.t("Noorani Qaida", "نورانی قاعدہ", lang), "Tajweed basics & pronunciation", route = Routes.QAIDA),
            SearchHit("feat_sadaqah", "Feature", S.t("Sadaqah & Zakat Reminder", "صدقہ و زکوٰۃ ریکارڈ", lang), "Charity log & Nisab reminder", route = Routes.SADAQAH),
            SearchHit("feat_journal", "Feature", S.t("Shukr & Dua Journal", "شکر و دعا جرنل", lang), "Private reflections with PIN lock", route = Routes.JOURNAL),
            SearchHit("feat_quiz", "Feature", S.t("Daily Islamic Quiz", "روزانہ اسلامی کوئز", lang), "Knowledge challenge & streaks", route = Routes.DAILY_QUIZ),
            SearchHit("feat_zakat", "Feature", S.t("Zakat Calculator", "زکوٰۃ کیلکولیٹر", lang), "Nisab & Fitrana calculator", route = Routes.ZAKAT),
            SearchHit("feat_masjids", "Feature", S.t("Nearby Masjids & Halal", "قریبی مساجد", lang), "OpenStreetMap places finder", route = Routes.MASJIDS),
            SearchHit("feat_about", "Feature", S.t("About & Credits", "تعارف اور کریڈٹس", lang), "Creator credit & sources", route = Routes.ABOUT),
            SearchHit("feat_perms", "Feature", S.t("Permissions Center", "اجازتوں کا مرکز", lang), "Manage GPS, Mic, Camera", route = Routes.PERMISSIONS)
        )
    }

    val results = remember(query, featureHits) {
        val raw = query.trim()
        if (raw.isEmpty()) {
            featureHits.take(10)
        } else {
            val qLower = raw.lowercase()
            val qNorm = QuranApi.stripArabicHarakat(raw).lowercase()
            val hits = mutableListOf<SearchHit>()

            featureHits.filter {
                it.title.lowercase().contains(qLower) || it.subtitle.lowercase().contains(qLower)
            }.let { hits.addAll(it) }

            SurahListData.all114.filter {
                it.englishName.lowercase().contains(qLower) ||
                    it.englishMeaning.lowercase().contains(qLower) ||
                    it.urduName.contains(raw) ||
                    QuranApi.stripArabicHarakat(it.arabicName).contains(qNorm) ||
                    it.number.toString() == qLower
            }.take(8).forEach { s ->
                hits.add(
                    SearchHit(
                        id = "surah_${s.number}",
                        category = "Surah",
                        title = "${s.number}. ${s.englishName} (${s.englishMeaning})",
                        subtitle = "${s.ayahCount} Ayahs • ${if (s.isMeccan) "Meccan" else "Medinan"}",
                        arabic = s.arabicName,
                        route = Routes.surahReader(s.number)
                    )
                )
            }

            DuasData.all.filter {
                it.titleEn.lowercase().contains(qLower) ||
                    it.titleUr.contains(raw) ||
                    it.english.lowercase().contains(qLower) ||
                    QuranApi.stripArabicHarakat(it.arabic).contains(qNorm)
            }.take(6).forEach { d ->
                hits.add(
                    SearchHit(
                        id = "dua_${d.id}",
                        category = "Dua",
                        title = S.t(d.titleEn, d.titleUr, lang),
                        subtitle = d.reference,
                        arabic = d.arabic.take(60),
                        route = Routes.DUAS
                    )
                )
            }

            Names99Data.all.filter {
                it.transliteration.lowercase().contains(qLower) ||
                    it.meaningEn.lowercase().contains(qLower) ||
                    it.meaningUr.contains(raw) ||
                    QuranApi.stripArabicHarakat(it.arabic).contains(qNorm)
            }.take(5).forEach { n ->
                hits.add(
                    SearchHit(
                        id = "name99_${n.number}",
                        category = "99 Names",
                        title = "${n.number}. ${n.transliteration} — ${S.t(n.meaningEn, n.meaningUr, lang)}",
                        subtitle = S.t(n.reflectionEn, n.reflectionUr, lang),
                        arabic = n.arabic,
                        route = Routes.NAMES99
                    )
                )
            }

            HadithData.starterSet.filter {
                it.english.lowercase().contains(qLower) ||
                    it.urdu.contains(raw) ||
                    it.collection.lowercase().contains(qLower)
            }.take(4).forEach { h ->
                hits.add(
                    SearchHit(
                        id = "hadith_${h.id}",
                        category = "Hadith",
                        title = "${h.collection} ${h.bookNumber}",
                        subtitle = h.english.take(90),
                        route = Routes.HADITH
                    )
                )
            }

            BabyNamesData.all.filter {
                it.name.lowercase().contains(qLower) ||
                    it.meaningEn.lowercase().contains(qLower) ||
                    it.meaningUr.contains(raw)
            }.take(4).forEach { b ->
                hits.add(
                    SearchHit(
                        id = "baby_${b.id}",
                        category = "Baby Name",
                        title = "${b.name} (${b.gender})",
                        subtitle = S.t(b.meaningEn, b.meaningUr, lang),
                        arabic = b.arabic,
                        route = Routes.BABY_NAMES
                    )
                )
            }

            V2ContentData.seerahTimeline.filter {
                it.titleEn.lowercase().contains(qLower) || it.summaryEn.lowercase().contains(qLower)
            }.take(3).forEach { ev ->
                hits.add(
                    SearchHit(
                        id = "seerah_${ev.yearLabel}",
                        category = "Seerah",
                        title = S.t(ev.titleEn, ev.titleUr, lang),
                        subtitle = "${ev.yearLabel} • ${ev.hijriOrEra}",
                        route = Routes.SEERAH
                    )
                )
            }

            hits.take(30)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = S.t4("Universal Search", "مکمل تلاش", "Har Cheez Talash Karein", "البحث الشامل", lang),
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp
            )
            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("universal_search_input"),
                placeholder = {
                    Text(
                        S.t4(
                            "Search Surahs, Duas, Names, Seerah, tools...",
                            "سورتیں، دعائیں، اسماء، سیرت یا فیچرز تلاش کریں...",
                            "Surah, Dua, Names, tools search karein...",
                            "ابحث عن السور والأدعية والأسماء...",
                            lang
                        )
                    )
                },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Default.Close, contentDescription = S.close(lang))
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(Modifier.height(12.dp))
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results, key = { it.id }) { hit ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onDismiss()
                                onNavigate(hit.route)
                            }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = DeepEmerald.copy(alpha = 0.25f)
                        ) {
                            Text(
                                text = hit.category,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SoftGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = hit.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = hit.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = sahar.subtleText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (hit.arabic.isNotBlank()) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = hit.arabic,
                                fontFamily = AmiriFontFamily,
                                fontSize = 18.sp,
                                color = sahar.goldAccent,
                                maxLines = 1
                            )
                        }
                    }
                }
                if (results.isEmpty()) {
                    item {
                        Text(
                            text = S.t("No matches found offline.", "کوئی نتیجہ نہیں ملا۔", lang),
                            color = sahar.subtleText,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
        }
    }
}
