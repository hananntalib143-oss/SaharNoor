/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.i18n.S
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors

/**
 * First-use AI Privacy & Accuracy Consent Bottom Sheet.
 * All AI tools stay disabled until the user explicitly taps "Enable AI".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiConsentSheet(
    lang: AppLang,
    onEnableAi: () -> Unit,
    onDecline: () -> Unit
) {
    val sahar = LocalSaharColors.current

    ModalBottomSheet(
        onDismissRequest = onDecline,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DeepEmerald.copy(alpha = 0.25f)
                ) {
                    Icon(
                        Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = Gold,
                        modifier = Modifier.padding(10.dp).size(24.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = S.t4(
                        "SaharNoor AI Assistant",
                        "سحر نور اے آئی کی اجازت",
                        "SaharNoor AI Consent",
                        "موافقة الذكاء الاصطناعي",
                        lang
                    ),
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = sahar.cardElevated
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        Icons.Default.Security,
                        contentDescription = null,
                        tint = sahar.goldAccent,
                        modifier = Modifier.padding(top = 2.dp).size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = S.t(
                            "• Only the question or verse you choose is sent to Google Gemini via Firebase AI Logic.\n" +
                                "• Your location, city, personal name, journal entries, and prayer logs are NEVER shared.\n" +
                                "• AI responses are assistive summaries—they can make mistakes. Always verify important religious rulings with qualified scholars.",
                            "• صرف آپ کا لکھا ہوا سوال یا منتخب کردہ آیت گوگل جیمنائی (Firebase AI Logic) کو بھیجی جاتی ہے۔\n" +
                                "• آپ کی لوکیشن، شہر، نام، جرنل یا عبادات کا ریکارڈ کبھی شیئر نہیں کیا جاتا۔\n" +
                                "• اے آئی کی رہنمائی معاونت کے لیے ہے اور غلطی ہو سکتی ہے؛ اہم شرعی مسائل مستند علماء سے تصدیق کریں۔",
                            lang
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_consent_decline"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(S.t4("Not now", "ابھی نہیں", "Abhi Nahi", "ليس الآن", lang))
                }
                Button(
                    onClick = onEnableAi,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("ai_consent_enable"),
                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(S.t4("Enable AI", "اے آئی فعال کریں", "AI On Karein", "تفعيل AI", lang))
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
