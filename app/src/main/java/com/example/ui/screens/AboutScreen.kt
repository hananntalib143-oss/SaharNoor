/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.SaharNoorLogoMark
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.NotoNastaliqUrduFontFamily
import com.example.ui.theme.SoftGold

/**
 * About SaharNoor v2.0 Screen:
 * Displays the premium shimmering Owner Credit Card (exact EN & UR wording),
 * copyright scope clarification, and full Sources & Credits.
 */
@Composable
fun AboutScreen(
    prefs: UserPreferences,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val lang = prefs.language
    val sahar = LocalSaharColors.current

    val shimmerTransition = rememberInfiniteTransition(label = "creditShimmer")
    val shimmerOffset by shimmerTransition.animateFloat(
        initialValue = -300f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (sahar.reduceMotion) 1 else 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerX"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("About SaharNoor", "سحر نور کا تعارف", lang),
                subtitle = "${Brand.APP_NAME} v${Brand.VERSION}",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Premium Gold Shimmer Owner Credit Card
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("about_credit_card"),
                        shape = RoundedCornerShape(28.dp),
                        border = BorderStroke(1.5.dp, Gold.copy(alpha = 0.7f)),
                        shadowElevation = 10.dp
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Midnight, DeepEmerald, Color(0xFF10223E))
                                    )
                                )
                                .background(
                                    if (sahar.reduceMotion) Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                    else Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            SoftGold.copy(alpha = 0.14f),
                                            Color.Transparent
                                        ),
                                        start = Offset(shimmerOffset, 0f),
                                        end = Offset(shimmerOffset + 340f, 340f)
                                    )
                                )
                                .padding(22.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                SaharNoorLogoMark(modifier = Modifier.size(72.dp))
                                Text(
                                    text = "${Brand.APP_NAME}  v${Brand.VERSION}",
                                    fontFamily = CormorantGaramondFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 30.sp,
                                    color = SoftGold
                                )
                                Text(
                                    text = Brand.APP_NAME_UR,
                                    fontFamily = NotoNastaliqUrduFontFamily,
                                    fontSize = 20.sp,
                                    color = Ivory
                                )
                                Text(
                                    text = "${Brand.TAGLINE_EN}  •  ${Brand.TAGLINE_UR}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Gold
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 6.dp),
                                    color = Gold.copy(alpha = 0.35f)
                                )

                                Text(
                                    text = Brand.CREATOR_EN,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Ivory,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = Brand.COPYRIGHT_EN,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SoftGold,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(Modifier.height(4.dp))

                                Text(
                                    text = Brand.CREATOR_UR,
                                    fontFamily = NotoNastaliqUrduFontFamily,
                                    fontSize = 15.sp,
                                    color = Ivory,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = Brand.COPYRIGHT_UR,
                                    fontFamily = NotoNastaliqUrduFontFamily,
                                    fontSize = 13.sp,
                                    color = SoftGold.copy(alpha = 0.9f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Copyright Scope Note
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = sahar.goldAccent)
                            Spacer(Modifier.width(12.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = S.t("Sacred Texts & Copyright Scope", "مقدس متون اور کاپی رائٹ کی وضاحت", lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (lang == AppLang.UR || lang == AppLang.AR) {
                                        Brand.COPYRIGHT_SCOPE_UR
                                    } else {
                                        Brand.COPYRIGHT_SCOPE_EN
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sahar.subtleText
                                )
                            }
                        }
                    }
                }

                // Sources & Credits
                item {
                    Text(
                        text = S.t("Sources & Credits", "ذرائع اور تشکر", lang),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = sahar.goldAccent
                    )
                }

                items(Brand.sourcesAndCredits) { source ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = sahar.goldAccent, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(source.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(source.detail, style = MaterialTheme.typography.bodySmall, color = sahar.subtleText)
                            }
                        }
                    }
                }

                // Quick Navigation to Permissions Center
                item {
                    OutlinedButton(
                        onClick = { onNavigate(Routes.PERMISSIONS) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(S.t("Open Permissions Center", "اجازتوں کا مرکز کھولیں", lang))
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
