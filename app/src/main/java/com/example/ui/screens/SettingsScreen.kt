package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Security
import androidx.core.content.FileProvider
import com.example.data.Brand
import com.example.data.model.AdhanTone
import com.example.data.model.AppLang
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.HighLatRule
import com.example.data.model.ThemeMode
import com.example.data.model.UserPreferences
import com.example.data.remote.CitySearchResult
import com.example.i18n.S
import com.example.ui.components.CityPickerBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.Routes
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.utils.SoundEffects
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    cityResults: List<CitySearchResult>,
    locationBusy: Boolean,
    locationMessage: String?,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRequestGps: () -> Unit,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String, (Boolean) -> Unit) -> Unit,
    onClearAllData: () -> Unit,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit = {},
    onClearAiHistory: () -> Unit = {}
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language
    val scope = rememberCoroutineScope()

    var showCitySheet by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importJsonText by remember { mutableStateOf("") }
    var showClearDialog by remember { mutableStateOf(false) }
    var nameEdit by remember(prefs.userName) { mutableStateOf(prefs.userName) }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                onImportJson(content) { ok ->
                    Toast.makeText(
                        context,
                        if (ok) S.t("Backup restored!", "بیک اپ بحال ہو گیا!", lang)
                        else S.t("Invalid backup file", "غلط بیک اپ فائل", lang),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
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
                title = S.t("Settings", "ترتیبات", lang),
                subtitle = "SaharNoor • ${S.appTagline(lang)}",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Profile & Language & Theme
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(S.t("Profile, Language & Theme", "پروفائل، زبان اور تھیم", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = nameEdit,
                                    onValueChange = { nameEdit = it },
                                    label = { Text(S.t("Your Name", "آپ کا نام", lang)) },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp)
                                )
                                Button(
                                    onClick = {
                                        onUpdatePrefs { it.copy(userName = nameEdit.trim()) }
                                        Toast.makeText(context, S.save(lang), Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text(S.save(lang))
                                }
                            }

                            Text(S.t("Language (Instant RTL for UR/AR)", "زبان منتخب کریں", lang), style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val langs = listOf(
                                    AppLang.EN to "English",
                                    AppLang.UR to "اردو (RTL)",
                                    AppLang.ROMAN_UR to "Roman Urdu",
                                    AppLang.AR to "العربية (RTL)"
                                )
                                items(langs) { (lOpt, label) ->
                                    FilterChip(
                                        selected = prefs.language == lOpt,
                                        onClick = { onUpdatePrefs { it.copy(language = lOpt) } },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("settings_lang_${lOpt.name.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Text(S.t("Theme", "تھیم", lang), style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val themes = listOf(
                                    ThemeMode.NIGHT_NOOR to S.t("Night Noor", "نائٹ نور", lang),
                                    ThemeMode.SAHAR_LIGHT to S.t("Sahar Light", "سحر لائٹ", lang),
                                    ThemeMode.AUTO to S.t("Auto", "آٹو", lang),
                                    ThemeMode.OLED_BLACK to S.t("OLED Black", "خالص سیاہ", lang),
                                    ThemeMode.SEPIA to S.t("Sepia Parchment", "سیپیا", lang)
                                )
                                items(themes) { (mode, label) ->
                                    FilterChip(
                                        selected = prefs.themeMode == mode,
                                        onClick = { onUpdatePrefs { it.copy(themeMode = mode) } },
                                        label = { Text(label) },
                                        modifier = Modifier.testTag("settings_theme_${mode.name.lowercase()}"),
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }
                        }
                    }
                }

                // Typography Font Scales
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(S.t("Font Sizes", "حروف کا سائز", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            Text("${S.t("Arabic Script", "عربی رسم الخط", lang)}: ${(prefs.arabicFontScale * 100).toInt()}%")
                            Slider(
                                value = prefs.arabicFontScale,
                                onValueChange = { v -> onUpdatePrefs { it.copy(arabicFontScale = v) } },
                                valueRange = 0.8f..1.6f
                            )
                            Text("${S.t("Urdu Script", "اردو متن", lang)}: ${(prefs.urduFontScale * 100).toInt()}%")
                            Slider(
                                value = prefs.urduFontScale,
                                onValueChange = { v -> onUpdatePrefs { it.copy(urduFontScale = v) } },
                                valueRange = 0.8f..1.5f
                            )
                            Text("${S.t("English Text", "انگریزی متن", lang)}: ${(prefs.englishFontScale * 100).toInt()}%")
                            Slider(
                                value = prefs.englishFontScale,
                                onValueChange = { v -> onUpdatePrefs { it.copy(englishFontScale = v) } },
                                valueRange = 0.85f..1.4f
                            )
                        }
                    }
                }

                // Location & Prayer Calculation
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Location & Prayer Calculation", "مقام اور حسابِ نماز", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(8.dp))
                                Text(prefs.cityName)
                            }

                            Text(S.t("Calculation Method", "حساب کا طریقہ", lang), style = MaterialTheme.typography.labelLarge)
                            CalcMethod.entries.forEach { method ->
                                val sel = prefs.calcMethod == method
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (sel) DeepEmerald.copy(alpha = 0.35f) else Color.Transparent)
                                        .clickable { onUpdatePrefs { it.copy(calcMethod = method) } }
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        if (lang == AppLang.UR) method.ur else method.en,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    if (sel) Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                                }
                            }

                            Text(S.t("Asr Juristic School", "مسلکِ عصر", lang), style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AsrSchool.entries.forEach { s ->
                                    FilterChip(
                                        selected = prefs.asrSchool == s,
                                        onClick = { onUpdatePrefs { it.copy(asrSchool = s) } },
                                        label = { Text(if (lang == AppLang.UR) s.ur else s.en, fontSize = 12.sp) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Text(S.t("High Latitude Rule", "زیادہ عرض البلد کا اصول", lang), style = MaterialTheme.typography.labelLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(HighLatRule.entries) { rule ->
                                    FilterChip(
                                        selected = prefs.highLatRule == rule,
                                        onClick = { onUpdatePrefs { it.copy(highLatRule = rule) } },
                                        label = { Text(if (lang == AppLang.UR) rule.ur else rule.en) },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                                    )
                                }
                            }

                            Text(S.t("Adhan Tone & Volume", "اذان کی دھن اور آواز", lang), style = MaterialTheme.typography.labelLarge)
                            AdhanTone.entries.forEach { tone ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(if (prefs.adhanTone == tone) DeepEmerald.copy(alpha = 0.35f) else Color.Transparent)
                                        .clickable { onUpdatePrefs { it.copy(adhanTone = tone) } }
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(if (lang == AppLang.UR) tone.ur else tone.en, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { SoundEffects.playAdhanChime(tone, prefs.adhanVolume) }) {
                                        Icon(Icons.Default.PlayArrow, contentDescription = "Preview Adhan Tone", tint = Gold)
                                    }
                                }
                            }
                            Slider(
                                value = prefs.adhanVolume,
                                onValueChange = { v -> onUpdatePrefs { it.copy(adhanVolume = v) } }
                            )
                        }
                    }
                }

                // Display & Experience Toggles
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(S.t("Display, Accessibility & v2.0 Modes", "نمائش، رسائی اور جدید سہولیات", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            SettingSwitchRow(S.t("Easy Mode (Larger text & targets)", "آسان موڈ (بڑے حروف)", lang), prefs.easyMode) { v -> onUpdatePrefs { it.copy(easyMode = v) } }
                            SettingSwitchRow(S.t("Reduce Motion & Animations", "کم اینیمیشن", lang), prefs.reduceMotion) { v -> onUpdatePrefs { it.copy(reduceMotion = v) } }
                            SettingSwitchRow(S.t("Card Creator Watermark", "شیئر کارڈ پر واٹر مارک", lang), prefs.cardWatermarkEnabled) { v -> onUpdatePrefs { it.copy(cardWatermarkEnabled = v) } }
                            SettingSwitchRow(S.t("Preview Ramadan Mode", "رمضان موڈ دیکھیں", lang), prefs.previewRamadan) { v -> onUpdatePrefs { it.copy(previewRamadan = v) } }
                            SettingSwitchRow(S.t("Enable SaharNoor AI", "سحر نور اے آئی فعال کریں", lang), prefs.aiEnabled) { v -> onUpdatePrefs { it.copy(aiEnabled = v, aiConsentAsked = true) } }
                            SettingSwitchRow(S.t("24-Hour Clock", "۲۴ گھنٹے کا وقت", lang), prefs.use24Hour) { v -> onUpdatePrefs { it.copy(use24Hour = v) } }
                            SettingSwitchRow(S.t("Distance in Kilometers", "فاصلہ کلومیٹر میں", lang), prefs.useKm) { v -> onUpdatePrefs { it.copy(useKm = v) } }
                            SettingSwitchRow(S.t("Show Makruh Windows", "مکروہ اوقات دکھائیں", lang), prefs.showMakruh) { v -> onUpdatePrefs { it.copy(showMakruh = v) } }
                            SettingSwitchRow(S.t("Tasbih Click Sound", "تسبیح کلک آواز", lang), prefs.tasbihSound) { v -> onUpdatePrefs { it.copy(tasbihSound = v) } }
                            SettingSwitchRow(S.t("Tasbih Haptics", "تسبیح وائبریشن", lang), prefs.tasbihHaptics) { v -> onUpdatePrefs { it.copy(tasbihHaptics = v) } }
                            SettingSwitchRow(S.t("Keep Screen Awake", "اسکرین جاگتی رکھیں", lang), prefs.keepScreenAwake) { v -> onUpdatePrefs { it.copy(keepScreenAwake = v) } }
                        }
                    }
                }

                // Backup, Privacy, About
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(S.t("Data Backup & Privacy", "ڈیٹا بیک اپ اور رازداری", lang), style = MaterialTheme.typography.titleMedium, color = sahar.goldAccent)
                            Text(
                                S.t(
                                    "All prayers, tasbih counts, bookmarks, and preferences are stored strictly on your device with zero tracking.",
                                    "آپ کا تمام ڈیٹا محفوظ طریقے سے صرف آپ کے فون پر رہتا ہے، کوئی ٹریکنگ یا اکاؤنٹ درکار نہیں۔",
                                    lang
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        scope.launch {
                                            val json = onExportJson()
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("SaharNoor Backup", json))

                                            val dir = File(context.cacheDir, "share").apply { mkdirs() }
                                            val file = File(dir, "saharnoor_backup.json")
                                            file.writeText(json)
                                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "application/json"
                                                putExtra(Intent.EXTRA_STREAM, uri)
                                                putExtra(Intent.EXTRA_TEXT, json)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Export SaharNoor Backup"))
                                        }
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("export_backup_button")
                                ) {
                                    Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Export JSON", "بیک اپ نکالیں", lang), fontSize = 13.sp)
                                }

                                OutlinedButton(
                                    onClick = { showImportDialog = true },
                                    modifier = Modifier.weight(1f).height(48.dp).testTag("import_backup_button")
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Import JSON", "بحال کریں", lang), fontSize = 13.sp)
                                }
                            }

                            HorizontalDivider(color = sahar.glassBorder)

                            OutlinedButton(
                                onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(
                                            Intent.EXTRA_TEXT,
                                            "SaharNoor — Har Sahar, Ek Noor (ہر سحر، ایک نور)\nCalm Islamic companion for Prayer Times, Qur'an, Tasbih, Duas, Qibla & more."
                                        )
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Share SaharNoor"))
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Share SaharNoor", "سحر نور شیئر کریں", lang))
                            }

                            OutlinedButton(
                                onClick = {
                                    onClearAiHistory()
                                    Toast.makeText(context, S.t("AI history cleared", "اے آئی تاریخ صاف ہو گئی", lang), Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp)
                            ) {
                                Text(S.t("Clear SaharNoor AI Chat History", "اے آئی چیٹ صاف کریں", lang))
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onNavigate(Routes.PERMISSIONS) },
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("Permissions", "اجازتیں", lang), fontSize = 13.sp)
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(Routes.ABOUT) },
                                    modifier = Modifier.weight(1f).height(46.dp)
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(S.t("About v2.0", "تعارف v2.0", lang), fontSize = 13.sp)
                                }
                            }

                            Button(
                                onClick = { showClearDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("clear_all_data_button")
                            ) {
                                Icon(Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Clear All Device Data", "تمام ڈیٹا صاف کریں", lang))
                            }

                            HorizontalDivider(color = sahar.glassBorder)

                            Text(
                                text = "${Brand.APP_NAME} v${Brand.VERSION} • ${Brand.TAGLINE_EN}",
                                fontFamily = CormorantGaramondFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = sahar.goldAccent
                            )
                            Text(
                                text = Brand.creatorLine(lang),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = Brand.copyrightLine(lang),
                                style = MaterialTheme.typography.labelSmall,
                                color = sahar.subtleText
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showCitySheet) {
        CityPickerBottomSheet(
            lang = lang,
            results = cityResults,
            busy = locationBusy,
            message = locationMessage,
            onSearch = onSearchCities,
            onSelectCity = onSelectCity,
            onRequestGps = onRequestGps,
            onDismiss = { showCitySheet = false }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text(S.t("Restore JSON Backup", "بیک اپ بحال کریں", lang)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showImportDialog = false
                            openDocLauncher.launch(arrayOf("application/json", "text/*"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(S.t("Pick .json File", "فائل منتخب کریں", lang))
                    }
                    OutlinedTextField(
                        value = importJsonText,
                        onValueChange = { importJsonText = it },
                        label = { Text(S.t("Or paste JSON backup here", "یا JSON پیسٹ کریں", lang)) },
                        maxLines = 5,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onImportJson(importJsonText) { ok ->
                        Toast.makeText(
                            context,
                            if (ok) S.t("Backup restored!", "بیک اپ بحال ہو گیا!", lang)
                            else S.t("Invalid JSON format", "غلط JSON فارمیٹ", lang),
                            Toast.LENGTH_SHORT
                        ).show()
                        if (ok) showImportDialog = false
                    }
                }) { Text(S.t("Restore", "بحال کریں", lang)) }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) { Text(S.cancel(lang)) }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(S.t("Clear All Device Data?", "تمام ڈیٹا حذف کریں؟", lang)) },
            text = {
                Text(
                    S.t(
                        "This resets Tasbih counts, prayer logs, bookmarks, notes, and preferences on this device.",
                        "اس سے آپ کا تسبیح، نمازوں کا ریکارڈ، نوٹس اور تمام ترتیبات صاف ہو جائیں گی۔",
                        lang
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onClearAllData()
                    showClearDialog = false
                }) {
                    Text(S.t("Confirm Clear", "صاف کریں", lang), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text(S.cancel(lang)) }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
