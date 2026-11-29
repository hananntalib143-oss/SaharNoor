package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.data.model.ChatMessage
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight

@Composable
fun AskAiScreen(
    prefs: UserPreferences,
    messages: List<ChatMessage>,
    isStreaming: Boolean,
    onAsk: (String) -> Unit,
    onClearChat: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val suggestions = remember(lang) {
        if (lang == AppLang.UR) {
            listOf(
                "بے چینی اور پریشانی کے لیے مسنون دعا بتائیں",
                "سورۃ الکہف جمعہ کے دن پڑھنے کی فضیلت کیا ہے؟",
                "نمازِ استخارہ کا مسنون طریقہ کیا ہے؟",
                "سحری و افطار کی دعا اور فضیلت بیان کریں"
            )
        } else {
            listOf(
                "What is an authentic Dua for anxiety and peace of heart?",
                "What are the virtues of reciting Surah Al-Kahf on Friday?",
                "How do I perform Salat al-Istikhara step by step?",
                "Summarize the etiquettes of making Dua in Tahajjud"
            )
        }
    }

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding()
            .imePadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Ask SaharNoor AI", "سحر نور اے آئی", lang),
                subtitle = S.t("Grounded in Qur'an & Authentic Sunnah", "قرآن و سنت کی روشنی میں رہنمائی", lang),
                onBack = onBack,
                trailing = {
                    if (messages.isNotEmpty()) {
                        IconButton(onClick = onClearChat) {
                            Icon(Icons.Default.DeleteSweep, contentDescription = "Clear Chat", tint = sahar.subtleText)
                        }
                    }
                }
            )

            // Scholar Disclaimer Banner
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                color = Gold.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, Gold.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = sahar.goldAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = S.t(
                            "Educational companion citing Qur'an & Hadith. It does not issue fatwas—please consult a qualified scholar for personal legal rulings.",
                            "یہ تعلیمی رہنمائی کے لیے ہے اور فتویٰ جاری نہیں کرتا؛ ذاتی فقہی مسائل کے لیے مستند عالمِ دین سے رجوع فرمائیں۔",
                            lang
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = sahar.subtleText
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Gold)
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        S.t("Suggested Questions", "تجویز کردہ سوالات", lang),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sahar.goldAccent
                                    )
                                }
                                suggestions.forEach { s ->
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onAsk(s) },
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                        border = BorderStroke(1.dp, sahar.glassBorder)
                                    ) {
                                        Text(
                                            text = s,
                                            modifier = Modifier.padding(12.dp),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(messages, key = { it.id }) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Surface(
                                modifier = Modifier.widthIn(max = 380.dp),
                                shape = RoundedCornerShape(
                                    topStart = 20.dp,
                                    topEnd = 20.dp,
                                    bottomStart = if (msg.isUser) 20.dp else 6.dp,
                                    bottomEnd = if (msg.isUser) 6.dp else 20.dp
                                ),
                                color = when {
                                    msg.isError -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                    msg.isUser -> DeepEmerald
                                    else -> sahar.glassSurface
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (msg.isUser) EmeraldGlow.copy(alpha = 0.45f) else sahar.glassBorder
                                )
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (msg.text.isBlank() && msg.isStreaming) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Gold)
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                S.t("Reflecting on sources...", "حوالہ جات تلاش کیے جا رہے ہیں...", lang),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = sahar.subtleText
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = msg.text,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = if (msg.isUser) Ivory else MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 22.sp
                                        )
                                        if (!msg.isUser && !msg.isStreaming && msg.text.isNotBlank()) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                                horizontalArrangement = Arrangement.End
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ContentCopy,
                                                    contentDescription = "Copy response",
                                                    tint = sahar.subtleText,
                                                    modifier = Modifier
                                                        .size(18.dp)
                                                        .clickable {
                                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                            cm.setPrimaryClip(ClipData.newPlainText("SaharNoor AI", msg.text))
                                                            Toast.makeText(context, S.t("Copied", "کاپی ہو گیا", lang), Toast.LENGTH_SHORT).show()
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Input bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ask_ai_input"),
                    placeholder = { Text(S.t("Ask about Qur'an, Hadith, or Duas...", "قرآن، حدیث یا دعاؤں کے بارے میں پوچھیں...", lang)) },
                    maxLines = 3,
                    shape = RoundedCornerShape(22.dp)
                )
                Spacer(Modifier.width(8.dp))
                Surface(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isStreaming && input.isNotBlank()) {
                            val q = input
                            input = ""
                            onAsk(q)
                        }
                        .testTag("ask_ai_send"),
                    shape = CircleShape,
                    color = if (!isStreaming && input.isNotBlank()) Gold else Gold.copy(alpha = 0.35f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isStreaming) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = Midnight)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Midnight)
                        }
                    }
                }
            }
        }
    }
}
