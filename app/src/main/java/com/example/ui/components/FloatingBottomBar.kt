/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.i18n.S
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.utils.AudioPlaybackState
import com.example.utils.QuranAudioPlayer

object Routes {
    const val HOME = "home"
    const val QURAN = "quran"
    const val SURAH_READER = "surah_reader/{surahNumber}"
    const val TASBIH = "tasbih"
    const val PRAYER = "prayer"
    const val MORE = "more"
    const val DUAS = "duas"
    const val QIBLA = "qibla"
    const val CALENDAR = "calendar"
    const val NAMES99 = "names99"
    const val HADITH = "hadith"
    const val LEARN = "learn"
    const val ZAKAT = "zakat"
    const val MASJIDS = "masjids"
    const val IBADAH = "ibadah"
    const val ASK_AI = "ask_ai"
    const val BABY_NAMES = "baby_names"
    const val SETTINGS = "settings"

    // v2.0 Routes
    const val ABOUT = "about"
    const val PERMISSIONS = "permissions"
    const val CARD_STUDIO = "card_studio"
    const val HAJJ_UMRAH = "hajj_umrah"
    const val SEERAH = "seerah"
    const val QAIDA = "qaida"
    const val SADAQAH = "sadaqah"
    const val JOURNAL = "journal"
    const val SAKINAH = "sakinah"
    const val DAILY_QUIZ = "daily_quiz"

    fun surahReader(num: Int) = "surah_reader/$num"
}

private data class NavTabItem(
    val route: String,
    val label: String,
    val filledIcon: ImageVector,
    val outlinedIcon: ImageVector,
    val tag: String
)

@Composable
fun SaharFloatingBottomBar(
    currentRoute: String?,
    lang: AppLang,
    audioState: AudioPlaybackState,
    easyMode: Boolean = false,
    applyNavigationBarsPadding: Boolean = true,
    onNavigate: (String) -> Unit,
    onOpenPlayingSurah: (Int) -> Unit
) {
    val sahar = LocalSaharColors.current
    val tabs = listOf(
        NavTabItem(Routes.HOME, S.navHome(lang), Icons.Filled.Home, Icons.Outlined.Home, "tab_home"),
        NavTabItem(Routes.QURAN, S.navQuran(lang), Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "tab_quran"),
        NavTabItem(Routes.TASBIH, S.navTasbih(lang), Icons.Filled.TouchApp, Icons.Filled.TouchApp, "tab_tasbih"),
        NavTabItem(Routes.PRAYER, S.navPrayer(lang), Icons.Filled.AccessTime, Icons.Outlined.AccessTime, "tab_prayer"),
        NavTabItem(Routes.MORE, S.navMore(lang), Icons.Filled.GridView, Icons.Outlined.GridView, "tab_more")
    )

    val barHeight = if (easyMode) 76.dp else 66.dp
    val iconSize = if (easyMode) 26.dp else 22.dp
    val labelSize = if (easyMode) 13.sp else 11.sp

    val navPaddingModifier = if (applyNavigationBarsPadding) {
        Modifier.navigationBarsPadding()
    } else {
        Modifier
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(navPaddingModifier)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Persistent Mini Quran Audio Player
        AnimatedVisibility(
            visible = audioState.surahNumber > 0,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            Surface(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clickable { onOpenPlayingSurah(audioState.surahNumber) },
                shape = RoundedCornerShape(20.dp),
                color = if (sahar.isDark) Color(0xEE132544) else Color(0xF2FFFFFF),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                tonalElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(DeepEmerald),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = SoftGold,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${audioState.surahTitle} • Ayah ${audioState.ayahInSurah}",
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (audioState.error != null) {
                            Text(
                                text = audioState.error,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.error,
                                maxLines = 1
                            )
                        }
                    }
                    IconButton(
                        onClick = { QuranAudioPlayer.togglePlayPause() },
                        modifier = Modifier.size(48.dp)
                    ) {
                        if (audioState.isBuffering) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Gold)
                        } else {
                            Icon(
                                if (audioState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = sahar.goldAccent
                            )
                        }
                    }
                    IconButton(
                        onClick = { QuranAudioPlayer.skipNext() },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.SkipNext, contentDescription = "Next Ayah", tint = sahar.goldAccent)
                    }
                    IconButton(
                        onClick = { QuranAudioPlayer.stop() },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Audio", tint = sahar.subtleText)
                    }
                }
            }
        }

        // Floating Glass Bottom Navigation Bar
        Box(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight),
                shape = RoundedCornerShape(32.dp),
                color = if (sahar.isDark) Color(0xE6101C36) else Color(0xF5FFFFFF),
                border = BorderStroke(1.dp, sahar.glassBorder),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        if (tab.route == Routes.TASBIH) {
                            Spacer(modifier = Modifier.width(68.dp))
                        } else {
                            val tint by animateColorAsState(
                                targetValue = if (selected) sahar.goldAccent else sahar.subtleText,
                                label = "tabTint"
                            )
                            val scale by animateFloatAsState(
                                targetValue = if (selected && !sahar.reduceMotion) 1.05f else 1.0f,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "tabScale"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(if (easyMode) 64.dp else 54.dp)
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(
                                        if (selected) sahar.goldAccent.copy(alpha = 0.14f)
                                        else Color.Transparent
                                    )
                                    .clickable { onNavigate(tab.route) }
                                    .scale(scale)
                                    .testTag(tab.tag),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(iconSize)
                                )
                                Text(
                                    text = tab.label,
                                    fontSize = labelSize,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Raised Luminous Tasbih Center Button
            val tasbihSelected = currentRoute == Routes.TASBIH
            val orbScale by animateFloatAsState(
                targetValue = if (tasbihSelected && !sahar.reduceMotion) 1.08f else 1.0f,
                animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                label = "tasbihOrb"
            )
            Column(
                modifier = Modifier
                    .offset(y = (-12).dp)
                    .scale(orbScale)
                    .clickable { onNavigate(Routes.TASBIH) }
                    .testTag("tab_tasbih"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(if (easyMode) 66.dp else 60.dp)
                        .shadow(14.dp, CircleShape, ambientColor = Gold, spotColor = EmeraldGlow)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = if (tasbihSelected) {
                                    listOf(SoftGold, Gold)
                                } else {
                                    listOf(DeepEmerald, Color(0xFF14755E))
                                }
                            )
                        )
                        .border(2.dp, SoftGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = S.navTasbih(lang),
                        tint = if (tasbihSelected) Midnight else SoftGold,
                        modifier = Modifier.size(if (easyMode) 30.dp else 26.dp)
                    )
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = S.navTasbih(lang),
                    fontSize = labelSize,
                    fontWeight = if (tasbihSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (tasbihSelected) sahar.goldAccent else sahar.subtleText
                )
            }
        }
    }
}
