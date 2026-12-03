/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.SadaqahLogEntity
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.Routes
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SadaqahTrackerScreen(
    prefs: UserPreferences,
    sadaqahLogs: List<SadaqahLogEntity>,
    onAddSadaqah: (Double, String, String, String) -> Unit,
    onDeleteSadaqah: (String) -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var amountInput by remember { mutableStateOf("") }
    var currency by remember { mutableStateOf("PKR") }
    var category by remember { mutableStateOf("Sadaqah") }
    var note by remember { mutableStateOf("") }

    val currencies = listOf("PKR", "USD", "GBP", "SAR", "EUR")
    val categories = listOf("Sadaqah", "Zakat", "Fitrana", "Orphan/Aid", "Masjid")

    val groupedTotals = remember(sadaqahLogs) {
        sadaqahLogs.groupBy { it.currency }.mapValues { (_, list) -> list.sumOf { it.amount } }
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
                title = S.t("Sadaqah & Zakat Log", "صدقہ و زکوٰۃ ریکارڈ", lang),
                subtitle = S.t("Track charity & annual Zakat anniversary", "صدقہ خیرات اور سالانہ زکوٰۃ کی تاریخ محفوظ رکھیں", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Totals Summary + Zakat Reminder
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Recorded Charity", "مجموعی صدقہ", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            if (groupedTotals.isEmpty()) {
                                Text(
                                    S.t("No entries yet. Even a small kindness counts!", "ابھی کوئی اندراج نہیں۔ تھوڑا سا صدقہ بھی باعثِ برکت ہے۔", lang),
                                    color = sahar.subtleText
                                )
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    groupedTotals.forEach { (curr, total) ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = DeepEmerald.copy(alpha = 0.25f)
                                        ) {
                                            Text(
                                                text = "$curr ${String.format(Locale.US, "%,.0f", total)}",
                                                fontFamily = CormorantGaramondFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = EmeraldGlow,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                S.t(
                                    "Annual Zakat Date: ${prefs.zakatHijriDay} ${S.hijriMonthName(prefs.zakatHijriMonth, lang)}",
                                    "سالانہ زکوٰۃ کی تاریخ: ${prefs.zakatHijriDay} ${S.hijriMonthName(prefs.zakatHijriMonth, lang)}",
                                    lang
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = sahar.goldAccent
                            )

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items((1..12).toList()) { m ->
                                    FilterChip(
                                        selected = prefs.zakatHijriMonth == m,
                                        onClick = { onUpdatePrefs { it.copy(zakatHijriMonth = m) } },
                                        label = { Text(S.hijriMonthName(m, lang).take(8), fontSize = 11.sp) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(1, 10, 15, 20, 27).forEach { d ->
                                    FilterChip(
                                        selected = prefs.zakatHijriDay == d,
                                        onClick = { onUpdatePrefs { it.copy(zakatHijriDay = d) } },
                                        label = { Text("$d") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = { onNavigate(Routes.ZAKAT) },
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Icon(Icons.Default.Balance, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Open Zakat Calculator", "زکوٰۃ کیلکولیٹر کھولیں", lang))
                            }
                        }
                    }
                }

                // Add Form
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Log Charity", "نیا صدقہ درج کریں", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            OutlinedTextField(
                                value = amountInput,
                                onValueChange = { amountInput = it },
                                label = { Text(S.t("Amount", "رقم", lang)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("sadaqah_amount_input")
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(currencies) { c ->
                                    FilterChip(
                                        selected = currency == c,
                                        onClick = { currency = c },
                                        label = { Text(c) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(categories) { cat ->
                                    FilterChip(
                                        selected = category == cat,
                                        onClick = { category = cat },
                                        label = { Text(cat) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = note,
                                onValueChange = { note = it },
                                label = { Text(S.t("Optional note / intention", "نیت یا مختصر نوٹ", lang)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    val amt = amountInput.toDoubleOrNull()
                                    if (amt != null && amt > 0.0) {
                                        onAddSadaqah(amt, currency, category, note)
                                        amountInput = ""
                                        note = ""
                                    }
                                },
                                enabled = (amountInput.toDoubleOrNull() ?: 0.0) > 0.0,
                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("sadaqah_add_btn")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(S.t("Add Sadaqah Entry", "صدقہ محفوظ کریں", lang))
                            }
                        }
                    }
                }

                // History
                items(sadaqahLogs, key = { it.id }) { log ->
                    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${log.currency} ${String.format(Locale.US, "%,.0f", log.amount)} • ${log.category}",
                                    fontWeight = FontWeight.Bold,
                                    color = sahar.goldAccent
                                )
                                Text(log.dateKey, style = MaterialTheme.typography.labelSmall, color = sahar.subtleText)
                                if (log.note.isNotBlank()) {
                                    Text(log.note, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                            IconButton(onClick = { onDeleteSadaqah(log.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Sadaqah", tint = sahar.subtleText)
                            }
                        }
                    }
                }
            }
        }
    }
}
