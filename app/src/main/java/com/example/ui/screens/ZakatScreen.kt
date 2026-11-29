package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLang
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.utils.ShareCardGenerator
import java.text.NumberFormat
import java.util.Locale

private data class CurrencyPreset(
    val code: String,
    val defaultGoldPerGram: String,
    val defaultSilverPerGram: String,
    val defaultFitrana: String
)

@Composable
fun ZakatScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    val currencies = remember {
        listOf(
            CurrencyPreset("PKR", "23500", "285", "300"),
            CurrencyPreset("USD", "85", "1.05", "12"),
            CurrencyPreset("SAR", "320", "3.90", "25"),
            CurrencyPreset("AED", "312", "3.85", "25"),
            CurrencyPreset("GBP", "67", "0.82", "10"),
            CurrencyPreset("EUR", "78", "0.96", "10"),
            CurrencyPreset("INR", "7200", "90", "100")
        )
    }

    var selectedCurrency by remember { mutableStateOf(currencies.first()) }
    var useSilverNisab by remember { mutableStateOf(true) } // Silver 612.36g or Gold 87.48g
    var goldPriceText by remember { mutableStateOf(selectedCurrency.defaultGoldPerGram) }
    var silverPriceText by remember { mutableStateOf(selectedCurrency.defaultSilverPerGram) }

    var cashText by remember { mutableStateOf("") }
    var bankText by remember { mutableStateOf("") }
    var goldGramsText by remember { mutableStateOf("") }
    var silverGramsText by remember { mutableStateOf("") }
    var businessStockText by remember { mutableStateOf("") }
    var investmentsText by remember { mutableStateOf("") }
    var receivablesText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }

    var familyMembersText by remember { mutableStateOf("4") }
    var fitranaRateText by remember { mutableStateOf(selectedCurrency.defaultFitrana) }

    fun num(s: String): Double = s.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val goldPerGram = num(goldPriceText)
    val silverPerGram = num(silverPriceText)
    val goldValue = num(goldGramsText) * goldPerGram
    val silverValue = num(silverGramsText) * silverPerGram

    val totalAssets = num(cashText) + num(bankText) + goldValue + silverValue +
        num(businessStockText) + num(investmentsText) + num(receivablesText)
    val totalDebts = num(debtsText)
    val netWealth = (totalAssets - totalDebts).coerceAtLeast(0.0)

    val nisabThreshold = if (useSilverNisab) 612.36 * silverPerGram else 87.48 * goldPerGram
    val isEligible = netWealth >= nisabThreshold && nisabThreshold > 0.0
    val zakatDue = if (isEligible) netWealth * 0.025 else 0.0

    val fitranaTotal = (familyMembersText.toIntOrNull()?.coerceAtLeast(0) ?: 0) * num(fitranaRateText)

    val fmt = remember { NumberFormat.getNumberInstance(Locale.US).apply { maximumFractionDigits = 2 } }
    fun money(v: Double): String = "${selectedCurrency.code} ${fmt.format(v)}"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxSize()) {
            SubScreenHeader(
                title = S.t("Zakat & Fitrana", "زکوٰۃ اور فطرانہ کیلکولیٹر", lang),
                subtitle = S.t("Purify wealth with clarity", "نصاب کے مطابق سالانہ زکوٰۃ کا حساب", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Result Summary Hero Card
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Balance, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    S.t("Estimated Zakat Due (2.5%)", "واجب الادا زکوٰۃ (۲.۵٪)", lang),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = sahar.goldAccent
                                )
                            }
                            Text(
                                text = money(zakatDue),
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                color = if (isEligible) EmeraldGlow else sahar.subtleText
                            )
                            Text(
                                text = if (isEligible) {
                                    S.t("Above Nisab (${money(nisabThreshold)}) — Zakat is obligatory if held for 1 lunar year.", "نصاب (${money(nisabThreshold)}) سے زائد — ایک قمری سال گزرنے پر زکوٰۃ فرض ہے۔", lang)
                                } else {
                                    S.t("Below Nisab threshold (${money(nisabThreshold)}).", "آپ کا مال نصاب (${money(nisabThreshold)}) سے کم ہے۔", lang)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                            HorizontalDivider(color = sahar.glassBorder)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(S.t("Total Assets", "کل اثاثے", lang), style = MaterialTheme.typography.bodyMedium)
                                Text(money(totalAssets), fontWeight = FontWeight.SemiBold)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(S.t("Less Debts", "منہا قرض", lang), style = MaterialTheme.typography.bodyMedium)
                                Text("- ${money(totalDebts)}", color = sahar.subtleText)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(S.t("Net Zakatable Wealth", "خالص مالِ زکوٰۃ", lang), fontWeight = FontWeight.Bold)
                                Text(money(netWealth), fontWeight = FontWeight.Bold, color = sahar.goldAccent)
                            }
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    ShareCardGenerator.shareIslamicCard(
                                        context = context,
                                        badge = "Zakat Summary",
                                        arabic = "وَأَقِيمُوا الصَّلَاةَ وَآتُوا الزَّكَاةَ",
                                        translation = "Net Zakatable Wealth: ${money(netWealth)}\nNisab (${if (useSilverNisab) "Silver 612.36g" else "Gold 87.48g"}): ${money(nisabThreshold)}\nZakat Due (2.5%): ${money(zakatDue)}\nFitrana (${familyMembersText} members): ${money(fitranaTotal)}",
                                        reference = "SaharNoor Zakat Calculator"
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("share_zakat_card"),
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Share Summary Card", "خلاصہ کارڈ شیئر کریں", lang), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Currency & Nisab Settings
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Currency & Nisab Standard", "کرنسی اور معیارِ نصاب", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(currencies) { cur ->
                                    FilterChip(
                                        selected = selectedCurrency.code == cur.code,
                                        onClick = {
                                            selectedCurrency = cur
                                            goldPriceText = cur.defaultGoldPerGram
                                            silverPriceText = cur.defaultSilverPerGram
                                            fitranaRateText = cur.defaultFitrana
                                        },
                                        label = { Text(cur.code) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(
                                    selected = useSilverNisab,
                                    onClick = { useSilverNisab = true },
                                    label = { Text(S.t("Silver (612.36g)", "چاندی (۶۱۲.۳۶ گرام)", lang)) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                )
                                FilterChip(
                                    selected = !useSilverNisab,
                                    onClick = { useSilverNisab = false },
                                    label = { Text(S.t("Gold (87.48g)", "سونا (۸۷.۴۸ گرام)", lang)) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DecimalInputField(
                                    label = S.t("Gold / gram (${selectedCurrency.code})", "سونا فی گرام", lang),
                                    value = goldPriceText,
                                    onValueChange = { goldPriceText = it },
                                    modifier = Modifier.weight(1f)
                                )
                                DecimalInputField(
                                    label = S.t("Silver / gram (${selectedCurrency.code})", "چاندی فی گرام", lang),
                                    value = silverPriceText,
                                    onValueChange = { silverPriceText = it },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Assets & Liabilities Inputs
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Your Assets & Deductions", "اثاثے اور واجب الادا قرض", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            DecimalInputField(S.t("Cash in Hand", "نقد رقم", lang), cashText, { cashText = it }, Modifier.fillMaxWidth().testTag("zakat_cash_input"))
                            DecimalInputField(S.t("Bank Savings & Accounts", "بینک بیلنس", lang), bankText, { bankText = it })
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DecimalInputField(S.t("Gold (grams)", "سونا (گرام)", lang), goldGramsText, { goldGramsText = it }, Modifier.weight(1f))
                                DecimalInputField(S.t("Silver (grams)", "چاندی (گرام)", lang), silverGramsText, { silverGramsText = it }, Modifier.weight(1f))
                            }
                            DecimalInputField(S.t("Business Goods / Inventory", "تجارتی مال", lang), businessStockText, { businessStockText = it })
                            DecimalInputField(S.t("Investments / Shares", "سرمایہ کاری / شیئرز", lang), investmentsText, { investmentsText = it })
                            DecimalInputField(S.t("Receivables (Expected Return)", "وصول طلب رقم", lang), receivablesText, { receivablesText = it })
                            DecimalInputField(S.t("Short-term Debts to Deduct", "واجب الادا قرض (منہا)", lang), debtsText, { debtsText = it })
                        }
                    }
                }

                // Fitrana Calculator
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Sadaqat al-Fitr (Fitrana)", "صدقہ فطر (فطرانہ)", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                DecimalInputField(S.t("Family Members", "افرادِ خانہ", lang), familyMembersText, { familyMembersText = it }, Modifier.weight(1f))
                                DecimalInputField(S.t("Rate / Person (${selectedCurrency.code})", "فی کس رقم", lang), fitranaRateText, { fitranaRateText = it }, Modifier.weight(1f))
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DeepEmerald.copy(alpha = 0.28f),
                                border = BorderStroke(1.dp, EmeraldGlow.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(S.t("Total Fitrana Due", "کل فطرانہ", lang), style = MaterialTheme.typography.titleMedium)
                                    Text(money(fitranaTotal), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = EmeraldGlow)
                                }
                            }
                        }
                    }
                }

                // Scholar Note
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = Gold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(10.dp))
                            Text(
                                S.t(
                                    "This calculator provides general guidance based on standard 2.5% rules. Please consult a qualified scholar for complex business structures, agricultural produce, or school-specific rulings.",
                                    "یہ کیلکولیٹر عمومی رہنمائی کے لیے ہے۔ پیچیدہ کاروباری معاملات یا مخصوص فقہی مسائل کے لیے مستند عالمِ دین سے رجوع فرمائیں۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun DecimalInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.all { it.isDigit() || it == '.' }) onValueChange(input)
        },
        modifier = modifier,
        label = { Text(label, maxLines = 1) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(14.dp)
    )
}
