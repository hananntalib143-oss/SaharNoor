package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.BabyNamesData
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CrimsonSoft
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors

@Composable
fun BabyNamesScreen(
    prefs: UserPreferences,
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var query by remember { mutableStateOf("") }
    var genderFilter by remember { mutableStateOf("all") } // all, boy, girl
    var onlyFavs by remember { mutableStateOf(false) }
    var letterFilter by remember { mutableStateOf("All") }

    val favSet = remember(favorites) {
        favorites.filter { it.category == "BABY" }.map { it.itemId }.toSet()
    }
    val letters = remember {
        listOf("All") + BabyNamesData.all.map { it.name.first().uppercase() }.distinct().sorted()
    }

    val filtered = remember(query, genderFilter, onlyFavs, letterFilter, favSet) {
        val q = query.trim()
        BabyNamesData.all.filter { item ->
            val matchGender = genderFilter == "all" || item.gender == genderFilter
            val matchFav = !onlyFavs || favSet.contains(item.id)
            val matchLetter = letterFilter == "All" || item.name.startsWith(letterFilter, ignoreCase = true)
            val matchQuery = q.isEmpty() ||
                item.name.contains(q, ignoreCase = true) ||
                item.meaningEn.contains(q, ignoreCase = true) ||
                item.meaningUr.contains(q) ||
                item.arabic.contains(q)
            matchGender && matchFav && matchLetter && matchQuery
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
                title = S.t("Islamic Baby Names", "بچوں کے اسلامی نام", lang),
                subtitle = S.t("${BabyNamesData.all.size} Meaningful Names", "${BabyNamesData.all.size} بابرکت اور بامعنی نام", lang),
                onBack = onBack
            )

            Column(modifier = Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().testTag("baby_names_search"),
                    placeholder = { Text(S.t("Search name or meaning...", "نام یا معنی تلاش کریں...", lang)) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = genderFilter == "all",
                            onClick = { genderFilter = "all" },
                            label = { Text(S.t("All", "سب", lang)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                        )
                    }
                    item {
                        FilterChip(
                            selected = genderFilter == "boy",
                            onClick = { genderFilter = "boy" },
                            label = { Text(S.t("Boys", "لڑکے", lang)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                        )
                    }
                    item {
                        FilterChip(
                            selected = genderFilter == "girl",
                            onClick = { genderFilter = "girl" },
                            label = { Text(S.t("Girls", "لڑکیاں", lang)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                        )
                    }
                    item {
                        FilterChip(
                            selected = onlyFavs,
                            onClick = { onlyFavs = !onlyFavs },
                            label = { Text(S.t("Favorites", "پسندیدہ", lang)) },
                            leadingIcon = { Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(14.dp)) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(letters) { ch ->
                        FilterChip(
                            selected = letterFilter == ch,
                            onClick = { letterFilter = ch },
                            label = { Text(ch) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    val isFav = favSet.contains(item.id)
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(item.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(item.arabic, fontFamily = AmiriFontFamily, fontSize = 20.sp, color = sahar.goldAccent)
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = (if (item.gender == "boy") EmeraldGlow else DawnRose).copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = if (item.gender == "boy") S.t("Boy", "لڑکا", lang) else S.t("Girl", "لڑکی", lang),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            fontSize = 11.sp,
                                            color = if (item.gender == "boy") EmeraldGlow else DawnRose
                                        )
                                    }
                                }
                                Text(item.meaningEn, style = MaterialTheme.typography.bodyMedium)
                                UrduText(item.meaningUr, fontSize = 14.sp, color = sahar.subtleText)
                                Text(item.origin, style = MaterialTheme.typography.labelSmall, color = sahar.goldAccent)
                            }
                            IconButton(
                                onClick = { onToggleFavorite(item.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Favorite name",
                                    tint = if (isFav) CrimsonSoft else sahar.subtleText
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}
