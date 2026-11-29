package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.model.AppLang
import com.example.data.model.HadithItem
import com.example.data.model.UserPreferences
import com.example.data.staticdata.HadithData
import com.example.i18n.S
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
import com.example.utils.ShareCardGenerator
import java.util.Calendar

private data class CollectionChip(val key: String, val en: String, val ur: String)

@Composable
fun HadithScreen(
    prefs: UserPreferences,
    hadithList: List<HadithItem>,
    selectedCollection: String,
    isLoading: Boolean,
    favorites: List<FavoriteEntity>,
    onSelectCollection: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var query by remember { mutableStateOf("") }
    var onlyBookmarks by remember { mutableStateOf(false) }

    val favSet = remember(favorites) {
        favorites.filter { it.category == "HADITH" }.map { it.itemId }.toSet()
    }
    val collections = remember {
        listOf(
            CollectionChip("starter", "Curated Gems", "منتخب احادیث"),
            CollectionChip("bukhari", "Sahih al-Bukhari", "صحیح بخاری"),
            CollectionChip("muslim", "Sahih Muslim", "صحیح مسلم"),
            CollectionChip("nawawi", "40 Nawawi", "اربعین نووی"),
            CollectionChip("tirmidhi", "Jami' at-Tirmidhi", "جامع ترمذی")
        )
    }

    val hadithOfDay = remember {
        val idx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % HadithData.starterSet.size
        HadithData.starterSet[idx]
    }

    val filtered = remember(hadithList, query, onlyBookmarks, favSet) {
        val q = query.trim()
        hadithList.filter { h ->
            val matchFav = !onlyBookmarks || favSet.contains(h.id)
            val matchQuery = q.isEmpty() ||
                h.english.contains(q, ignoreCase = true) ||
                h.urdu.contains(q) ||
                h.arabic.contains(q) ||
                h.narratorEn.contains(q, ignoreCase = true) ||
                h.collection.contains(q, ignoreCase = true)
            matchFav && matchQuery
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
                title = S.t("Hadith", "احادیثِ مبارکہ", lang),
                subtitle = S.t("Authentic Prophetic Traditions ﷺ", "مستند احادیث و ارشاداتِ نبوی ﷺ", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Hadith of the Day Hero
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    S.t("Hadith of the Day", "آج کی حدیث", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (hadithOfDay.arabic.isNotBlank()) {
                                ArabicText(
                                    text = hadithOfDay.arabic,
                                    fontSize = (20 * prefs.arabicFontScale).sp
                                )
                            }
                            if (lang == AppLang.UR) {
                                UrduText(
                                    text = hadithOfDay.urdu,
                                    fontSize = (15 * prefs.urduFontScale).sp
                                )
                            } else {
                                Text(
                                    text = hadithOfDay.english,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = (15 * prefs.englishFontScale).sp
                                )
                            }
                            Text(
                                text = "${hadithOfDay.collection} • ${hadithOfDay.bookNumber} (${hadithOfDay.grading})",
                                style = MaterialTheme.typography.labelMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                // Search & Collection Filter
                item {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hadith_search_input"),
                        placeholder = { Text(S.t("Search hadith, narrator, topic...", "حدیث یا راوی تلاش کریں...", lang)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = onlyBookmarks,
                                onClick = { onlyBookmarks = !onlyBookmarks },
                                label = { Text(S.t("Bookmarks", "محفوظ", lang)) },
                                leadingIcon = {
                                    Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepEmerald,
                                    selectedLabelColor = Ivory
                                )
                            )
                        }
                        items(collections) { col ->
                            FilterChip(
                                selected = selectedCollection == col.key,
                                onClick = { onSelectCollection(col.key) },
                                label = { Text(if (lang == AppLang.UR) col.ur else col.en) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = DeepEmerald,
                                    selectedLabelColor = Ivory
                                )
                            )
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Gold)
                        }
                    }
                } else if (filtered.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    S.t("No matching hadiths found.", "کوئی حدیث نہیں ملی۔", lang),
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { h ->
                        val isFav = favSet.contains(h.id)
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = DeepEmerald.copy(alpha = 0.25f),
                                        border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.4f))
                                    ) {
                                        Text(
                                            text = "${h.collection} • ${h.bookNumber}",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = EmeraldGlow
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Gold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = h.grading,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = sahar.goldAccent
                                        )
                                    }
                                }

                                Text(
                                    text = if (lang == AppLang.UR) h.narratorUr else h.narratorEn,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = sahar.goldAccent
                                )

                                if (h.arabic.isNotBlank()) {
                                    ArabicText(
                                        text = h.arabic,
                                        fontSize = (20 * prefs.arabicFontScale).sp
                                    )
                                }

                                if (h.english.isNotBlank()) {
                                    Text(
                                        text = h.english,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontSize = (15 * prefs.englishFontScale).sp
                                    )
                                }
                                if (h.urdu.isNotBlank()) {
                                    UrduText(
                                        text = h.urdu,
                                        fontSize = (15 * prefs.urduFontScale).sp,
                                        color = sahar.subtleText
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(
                                        onClick = { onToggleFavorite(h.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                            contentDescription = "Bookmark Hadith",
                                            tint = if (isFav) Gold else sahar.subtleText
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val body = buildString {
                                                if (h.arabic.isNotBlank()) appendLine(h.arabic)
                                                if (h.english.isNotBlank()) appendLine(h.english)
                                                if (h.urdu.isNotBlank()) appendLine(h.urdu)
                                                append("— ${h.collection} (${h.bookNumber})")
                                            }
                                            cm.setPrimaryClip(ClipData.newPlainText("Hadith", body))
                                            Toast.makeText(context, S.t("Copied", "کاپی ہو گیا", lang), Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy Hadith", tint = sahar.subtleText)
                                    }
                                    IconButton(
                                        onClick = {
                                            ShareCardGenerator.shareIslamicCard(
                                                context = context,
                                                badge = h.collection,
                                                arabic = h.arabic,
                                                translation = if (lang == AppLang.UR && h.urdu.isNotBlank()) h.urdu else h.english,
                                                reference = "${h.collection} • ${h.bookNumber}"
                                            )
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = "Share Hadith", tint = sahar.goldAccent)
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
