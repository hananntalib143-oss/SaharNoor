/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLang
import com.example.data.model.DailyInspirations
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.utils.CardAspectRatio
import com.example.utils.CardPaletteStyle
import com.example.utils.CardPatternStyle
import com.example.utils.ShareCardGenerator

@Composable
fun CardStudioScreen(
    prefs: UserPreferences,
    inspirations: DailyInspirations,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var selectedPreset by remember { mutableStateOf("ayah") }
    var badge by remember { mutableStateOf("Ayah of the Day") }
    var arabic by remember { mutableStateOf(inspirations.ayahArabic) }
    var translation by remember {
        mutableStateOf(if (lang == AppLang.UR) inspirations.ayahUr else inspirations.ayahEn)
    }
    var reference by remember { mutableStateOf(inspirations.ayahRef) }

    var aspect by remember { mutableStateOf(CardAspectRatio.PORTRAIT) }
    var palette by remember { mutableStateOf(CardPaletteStyle.MIDNIGHT_EMERALD) }
    var pattern by remember { mutableStateOf(CardPatternStyle.EIGHT_POINT_STAR) }
    var showWatermark by remember(prefs.cardWatermarkEnabled) { mutableStateOf(prefs.cardWatermarkEnabled) }

    val previewBitmap = remember(
        badge, arabic, translation, reference, showWatermark, aspect, palette, pattern
    ) {
        ShareCardGenerator.renderIslamicCardBitmap(
            context = context,
            badge = badge.ifBlank { "SaharNoor" },
            arabic = arabic,
            translation = translation,
            reference = reference,
            showWatermark = showWatermark,
            aspectRatio = aspect,
            palette = palette,
            pattern = pattern
        )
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
                title = S.t("Islamic Card Studio", "اسلامی کارڈ اسٹوڈیو", lang),
                subtitle = S.t("Design & share high-res verse cards", "خوبصورت قرآنی و حدیث کارڈ بنائیں", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Live Preview
                item {
                    val ratio = when (aspect) {
                        CardAspectRatio.SQUARE -> 1f
                        CardAspectRatio.PORTRAIT -> 4f / 5f
                        CardAspectRatio.STORY -> 9f / 16f
                    }
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                bitmap = previewBitmap.asImageBitmap(),
                                contentDescription = "Islamic card preview",
                                modifier = Modifier
                                    .widthIn(max = 300.dp)
                                    .fillMaxWidth()
                                    .aspectRatio(ratio)
                                    .clip(RoundedCornerShape(18.dp)),
                                contentScale = ContentScale.Fit
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        ShareCardGenerator.shareIslamicCard(
                                            context = context,
                                            badge = badge.ifBlank { "SaharNoor" },
                                            arabic = arabic,
                                            translation = translation,
                                            reference = reference,
                                            showWatermark = showWatermark,
                                            aspectRatio = aspect,
                                            palette = palette,
                                            pattern = pattern
                                        )
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("card_share_btn")
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Share PNG", "شیئر کریں", lang))
                                }
                                OutlinedButton(
                                    onClick = {
                                        val ok = ShareCardGenerator.saveCardToPictures(context, previewBitmap)
                                        Toast.makeText(
                                            context,
                                            if (ok) S.t("Saved to Pictures/SaharNoor!", "تصویر محفوظ ہو گئی!", lang)
                                            else S.t("Could not save image", "محفوظ نہیں ہو سکا", lang),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("card_save_btn")
                                ) {
                                    Icon(Icons.Default.Download, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Save PNG", "محفوظ کریں", lang))
                                }
                            }
                        }
                    }
                }

                // Preset Selector
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(S.t("Quick Presets", "فوری انتخاب", lang), style = MaterialTheme.typography.titleSmall, color = sahar.goldAccent)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedPreset == "ayah",
                                        onClick = {
                                            selectedPreset = "ayah"
                                            badge = "Ayah of the Day"
                                            arabic = inspirations.ayahArabic
                                            translation = if (lang == AppLang.UR) inspirations.ayahUr else inspirations.ayahEn
                                            reference = inspirations.ayahRef
                                        },
                                        label = { Text(S.t("Daily Ayah", "آج کی آیت", lang)) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = selectedPreset == "hadith",
                                        onClick = {
                                            selectedPreset = "hadith"
                                            badge = "Prophetic Wisdom"
                                            arabic = inspirations.hadith.arabic
                                            translation = if (lang == AppLang.UR) inspirations.hadith.urdu else inspirations.hadith.english
                                            reference = inspirations.hadith.bookNumber
                                        },
                                        label = { Text(S.t("Daily Hadith", "آج کی حدیث", lang)) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = selectedPreset == "dua",
                                        onClick = {
                                            selectedPreset = "dua"
                                            badge = "Masnoon Dua"
                                            arabic = inspirations.dua.arabic
                                            translation = if (lang == AppLang.UR) inspirations.dua.urdu else inspirations.dua.english
                                            reference = inspirations.dua.reference
                                        },
                                        label = { Text(S.t("Daily Dua", "آج کی دعا", lang)) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                        }
                    }
                }

                // Style Controls
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Style & Format", "انداز اور سائز", lang), style = MaterialTheme.typography.titleSmall, color = sahar.goldAccent)

                            Text(S.t("Aspect Ratio", "تناسب", lang), style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CardAspectRatio.entries) { ratioOpt ->
                                    FilterChip(
                                        selected = aspect == ratioOpt,
                                        onClick = { aspect = ratioOpt },
                                        label = { Text(ratioOpt.label) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Text(S.t("Palette", "رنگ", lang), style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CardPaletteStyle.entries) { pal ->
                                    FilterChip(
                                        selected = palette == pal,
                                        onClick = { palette = pal },
                                        label = { Text(pal.label) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Text(S.t("Geometric Pattern", "اسلامی نقش", lang), style = MaterialTheme.typography.labelMedium)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CardPatternStyle.entries) { pat ->
                                    FilterChip(
                                        selected = pattern == pat,
                                        onClick = { pattern = pat },
                                        label = { Text(pat.label) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(S.t("SaharNoor Creator Watermark", "سحر نور واٹر مارک", lang), modifier = Modifier.weight(1f))
                                Switch(checked = showWatermark, onCheckedChange = { showWatermark = it })
                            }
                        }
                    }
                }

                // Custom Text Editor
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Customize Text", "متن تبدیل کریں", lang), style = MaterialTheme.typography.titleSmall, color = sahar.goldAccent, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = badge,
                                onValueChange = { badge = it },
                                label = { Text(S.t("Badge Header", "عنوان", lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = arabic,
                                onValueChange = { arabic = it },
                                label = { Text(S.t("Arabic Text", "عربی متن", lang)) },
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = translation,
                                onValueChange = { translation = it },
                                label = { Text(S.t("Translation / Quote", "ترجمہ / اقتباس", lang)) },
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = reference,
                                onValueChange = { reference = it },
                                label = { Text(S.t("Reference", "حوالہ", lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
