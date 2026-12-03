/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.data.staticdata.V2ContentData
import com.example.i18n.S
import com.example.motion.SaharHaptics
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors

@Composable
fun HajjUmrahScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0=Counters & Guide, 1=Packing
    var tawafRounds by remember { mutableIntStateOf(0) }
    var saiLaps by remember { mutableIntStateOf(0) }
    var checkedPacking by remember { mutableStateOf(setOf<Int>()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Hajj & Umrah Companion", "حج و عمرہ گائیڈ", lang),
                subtitle = S.t("Step-by-step rituals, counters & checklist", "مناسکِ حج و عمرہ، طواف کاؤنٹر اور چیک لسٹ", lang),
                onBack = onBack
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text(S.t("Rituals & Counters", "مناسک و کاؤنٹر", lang)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text(S.t("Packing Checklist", "سفر کی تیاری", lang)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (selectedTab == 0) {
                    // Tawaf & Sa'i Counters
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RoundCounterCard(
                                modifier = Modifier.weight(1f),
                                title = S.t("Tawaf", "طواف", lang),
                                count = tawafRounds,
                                maxCount = 7,
                                onIncrement = {
                                    if (tawafRounds < 7) {
                                        tawafRounds++
                                        SaharHaptics.trigger(
                                            context,
                                            if (tawafRounds == 7) SaharHaptics.Pattern.MILESTONE else SaharHaptics.Pattern.TAP,
                                            prefs.tasbihHaptics
                                        )
                                    }
                                },
                                onReset = { tawafRounds = 0 },
                                tag = "tawaf_counter_btn"
                            )
                            RoundCounterCard(
                                modifier = Modifier.weight(1f),
                                title = S.t("Sa'i", "سعی", lang),
                                count = saiLaps,
                                maxCount = 7,
                                onIncrement = {
                                    if (saiLaps < 7) {
                                        saiLaps++
                                        SaharHaptics.trigger(
                                            context,
                                            if (saiLaps == 7) SaharHaptics.Pattern.MILESTONE else SaharHaptics.Pattern.TAP,
                                            prefs.tasbihHaptics
                                        )
                                    }
                                },
                                onReset = { saiLaps = 0 },
                                tag = "sai_counter_btn"
                            )
                        }
                    }

                    itemsIndexed(V2ContentData.hajjGuides) { _, guide ->
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) guide.titleUr else guide.titleEn,
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = sahar.goldAccent
                                )
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) guide.summaryUr else guide.summaryEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                                val steps = if (lang == AppLang.UR || lang == AppLang.AR) guide.stepsUr else guide.stepsEn
                                steps.forEach { step ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = sahar.glassSurface,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(V2ContentData.hajjPackingChecklist) { idx, pair ->
                        val checked = idx in checkedPacking
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                checkedPacking = if (checked) checkedPacking - idx else checkedPacking + idx
                            }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (checked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (checked) EmeraldGlow else Gold
                                )
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) pair.second else pair.first,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoundCounterCard(
    modifier: Modifier,
    title: String,
    count: Int,
    maxCount: Int,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    tag: String
) {
    val sahar = LocalSaharColors.current
    GlassCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                IconButton(onClick = onReset, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset $title", modifier = Modifier.size(18.dp))
                }
            }
            Text(
                text = "$count / $maxCount",
                fontFamily = CormorantGaramondFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                color = if (count >= maxCount) EmeraldGlow else MaterialTheme.colorScheme.onSurface
            )
            Button(
                onClick = onIncrement,
                enabled = count < maxCount,
                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag(tag)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (count >= maxCount) "Done" else "+1 Round")
            }
        }
    }
}
