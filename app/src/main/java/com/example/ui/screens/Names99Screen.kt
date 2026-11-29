package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.model.AppLang
import com.example.data.model.NameOfAllah
import com.example.data.model.UserPreferences
import com.example.data.staticdata.Names99Data
import com.example.i18n.S
import com.example.ui.components.ArabicText
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Names99Screen(
    prefs: UserPreferences,
    favorites: List<FavoriteEntity>,
    onToggleFavorite: (String) -> Unit,
    onPracticeWithTasbih: (NameOfAllah) -> Unit,
    onBack: () -> Unit
) {
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var query by remember { mutableStateOf("") }
    var onlyFavorites by remember { mutableStateOf(false) }
    var selectedName by remember { mutableStateOf<NameOfAllah?>(null) }

    val favSet = remember(favorites) {
        favorites.filter { it.category == "NAME99" }.map { it.itemId }.toSet()
    }
    val nameOfDay = remember {
        val idx = Calendar.getInstance().get(Calendar.DAY_OF_YEAR) % Names99Data.all.size
        Names99Data.all[idx]
    }
    val filtered = remember(query, onlyFavorites, favSet) {
        val q = query.trim()
        Names99Data.all.filter { n ->
            val matchFav = !onlyFavorites || favSet.contains(n.number.toString())
            val matchQ = q.isEmpty() ||
                n.transliteration.contains(q, true) ||
                n.meaningEn.contains(q, true) ||
                n.meaningUr.contains(q, true) ||
                n.arabic.contains(q) ||
                n.number.toString() == q
            matchFav && matchQ
        }
    }

    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
        SubScreenHeader(
            title = S.t("99 Names of Allah", "اللہ تعالیٰ کے ۹۹ نام", lang),
            subtitle = "Al-Asma-ul-Husna",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Name of the Day Hero
            item {
                GlassCard(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    onClick = { selectedName = nameOfDay }
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            S.t("NAME OF THE DAY", "آج کا اسمِ الٰہی", lang),
                            style = MaterialTheme.typography.labelLarge,
                            color = sahar.goldAccent
                        )
                        Spacer(Modifier.height(6.dp))
                        ArabicText(text = nameOfDay.arabic, fontSize = 36.sp, textAlign = TextAlign.Center, color = sahar.goldAccent)
                        Text(nameOfDay.transliteration, style = MaterialTheme.typography.titleLarge)
                        Text(
                            if (lang == AppLang.UR) nameOfDay.meaningUr else nameOfDay.meaningEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = sahar.subtleText
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text(S.t("Search name or meaning...", "نام تلاش کریں...", lang)) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )
                    FilterChip(
                        selected = onlyFavorites,
                        onClick = { onlyFavorites = !onlyFavorites },
                        label = { Text(S.t("Saved", "پسندیدہ", lang)) }
                    )
                }
            }

            items(filtered.chunked(2)) { pair ->
                Row(
                    modifier = Modifier.widthIn(max = 540.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { item ->
                        val isFav = favSet.contains(item.number.toString())
                        GlassCard(
                            modifier = Modifier.weight(1f),
                            cornerRadius = 20.dp,
                            onClick = { selectedName = item }
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("#${item.number}", style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                                    Icon(
                                        if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                        contentDescription = "Favorite",
                                        tint = if (isFav) sahar.goldAccent else sahar.subtleText,
                                        modifier = Modifier.size(16.dp).clickable { onToggleFavorite(item.number.toString()) }
                                    )
                                }
                                ArabicText(text = item.arabic, fontSize = 28.sp, textAlign = TextAlign.Center, color = sahar.goldAccent)
                                Text(item.transliteration, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                                Text(
                                    if (lang == AppLang.UR) item.meaningUr else item.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                    if (pair.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }

    selectedName?.let { name ->
        val isFav = favSet.contains(name.number.toString())
        ModalBottomSheet(onDismissRequest = { selectedName = null }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("#${name.number}", style = MaterialTheme.typography.labelLarge, color = sahar.subtleText)
                    IconButton(onClick = { onToggleFavorite(name.number.toString()) }) {
                        Icon(
                            if (isFav) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = sahar.goldAccent
                        )
                    }
                }
                ArabicText(text = name.arabic, fontSize = 44.sp, textAlign = TextAlign.Center, color = sahar.goldAccent)
                Text(
                    name.transliteration,
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp
                )
                Text(name.meaningEn, style = MaterialTheme.typography.titleMedium, color = sahar.emeraldGlow)
                UrduText(text = name.meaningUr, fontSize = 18.sp, textAlign = TextAlign.Center)
                Text(
                    if (lang == AppLang.UR) name.reflectionUr else name.reflectionEn,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = sahar.subtleText
                )
                Spacer(Modifier.height(6.dp))
                Button(
                    onClick = {
                        selectedName = null
                        onPracticeWithTasbih(name)
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(S.t("Practice with Tasbih", "تسبیح کے ساتھ ورد کریں", lang), fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
