/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.ui.theme.Gold
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.SoftGold

@Composable
fun SeerahScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val events = V2ContentData.seerahTimeline

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Seerah Timeline ﷺ", "سیرتِ نبوی ﷺ ٹائم لائن", lang),
                subtitle = S.t("Milestones from Makkah to Madinah", "مکہ مکرمہ سے مدینہ منورہ تک اہم سنگِ میل", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(events) { index, ev ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(28.dp).fillMaxHeight()
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 18.dp)
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(Gold)
                            )
                            if (index < events.lastIndex) {
                                Box(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .weight(1f)
                                        .background(Gold.copy(alpha = 0.35f))
                                )
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        GlassCard(
                            modifier = Modifier.weight(1f).padding(bottom = 4.dp),
                            cornerRadius = 18.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = DeepEmerald
                                    ) {
                                        Text(
                                            text = ev.yearLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SoftGold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = ev.hijriOrEra,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = sahar.goldAccent,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                }
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) ev.titleUr else ev.titleEn,
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp
                                )
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) ev.summaryUr else ev.summaryEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
