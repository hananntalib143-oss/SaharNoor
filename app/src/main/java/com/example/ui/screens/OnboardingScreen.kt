package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLang
import com.example.data.model.AsrSchool
import com.example.data.model.CalcMethod
import com.example.data.model.UserPreferences
import com.example.data.remote.CitySearchResult
import com.example.i18n.S
import com.example.ui.components.CityPickerBottomSheet
import com.example.ui.components.GlassCard
import com.example.ui.components.IslamicStarPatternOverlay
import com.example.ui.components.SaharNoorLogoMark
import com.example.ui.components.UrduText
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(
    prefs: UserPreferences,
    cityResults: List<CitySearchResult>,
    locationBusy: Boolean,
    locationMessage: String?,
    onUpdatePrefs: ((UserPreferences) -> UserPreferences) -> Unit,
    onSearchCities: (String) -> Unit,
    onSelectCity: (CitySearchResult) -> Unit,
    onRequestGps: () -> Unit,
    onFinish: () -> Unit
) {
    var showSplash by remember { mutableStateOf(true) }
    var showSetup by remember { mutableStateOf(false) }
    var showCitySheet by remember { mutableStateOf(false) }
    var nameInput by remember { mutableStateOf(prefs.userName) }
    var notifStatusText by remember { mutableStateOf<String?>(null) }

    val raysAnim = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }

    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifStatusText = if (granted) {
            S.t("Prayer reminders enabled", "نماز کی یاددہانی فعال ہو گئی", prefs.language)
        } else {
            S.t("In-app alerts will still guide you gently", "ایپ کے اندر یاددہانی دستیاب رہے گی", prefs.language)
        }
    }

    LaunchedEffect(Unit) {
        raysAnim.animateTo(1f, tween(950, easing = FastOutSlowInEasing))
        titleAlpha.animateTo(1f, tween(700))
        delay(850)
        showSplash = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Midnight, Color(0xFF0C222D), Midnight)))
    ) {
        IslamicStarPatternOverlay(modifier = Modifier.fillMaxSize(), alpha = 0.05f, tint = Gold)

        if (showSplash) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showSplash = false }
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                SaharNoorLogoMark(
                    modifier = Modifier.size(144.dp),
                    raysProgress = raysAnim.value
                )
                Spacer(Modifier.height(28.dp))
                Text(
                    text = "SaharNoor",
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    color = SoftGold,
                    modifier = Modifier.alpha(titleAlpha.value)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Har Sahar, Ek Noor",
                    style = MaterialTheme.typography.titleMedium,
                    color = Ivory.copy(alpha = 0.85f),
                    modifier = Modifier.alpha(titleAlpha.value)
                )
                Spacer(Modifier.height(8.dp))
                UrduText(
                    text = "ہر سحر، ایک نور",
                    fontSize = 20.sp,
                    color = Gold.copy(alpha = titleAlpha.value),
                    textAlign = TextAlign.Center
                )
            }
        } else if (!showSetup) {
            val slides = listOf(
                Triple(
                    S.t("Dawn Serenity & Prayer", "سحر کا سکون اور اوقاتِ نماز", prefs.language),
                    S.t(
                        "Living-sky prayer countdowns tailored to Karachi, MWL, ISNA, or Umm al-Qura with Qibla precision.",
                        "آپ کے شہر کے عین مطابق نمازوں کے اوقات، تہجد، سحری و افطار اور قبلہ نما۔",
                        prefs.language
                    ),
                    R.drawable.img_sahar_sky_mosque
                ),
                Triple(
                    S.t("Flagship Tasbih & Adhkar", "ذکر و تسبیح اور مسنون دعائیں", prefs.language),
                    S.t(
                        "Tactile digital & bead Tasbih with Tasbih-e-Fatima, golden celebration, and 40+ authentic Hisnul Muslim duas.",
                        "تسبیحِ فاطمہ، مسنون اذکار اور خوبصورت تسبیح کاؤنٹر جو ہر سجدے اور ذکر کو یادگار بنائے۔",
                        prefs.language
                    ),
                    R.drawable.img_islamic_lantern_arch
                ),
                Triple(
                    S.t("Qur'an, Hadith & Noor AI", "قرآن، حدیث اور سحر نور اے آئی", prefs.language),
                    S.t(
                        "Uthmani Qur'an with Urdu & English translations, audio reciters, Khatam planner, and grounded Qur'an/Sunnah Q&A.",
                        "قرآنِ مجید مع اردو و انگریزی ترجمہ، تلاوت، ختم پلانر اور مستند اسلامی رہنمائی۔",
                        prefs.language
                    ),
                    R.drawable.img_sahar_sky_mosque
                )
            )
            val pagerState = rememberPagerState(pageCount = { slides.size })
            val scope = rememberCoroutineScope()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SaharNoorLogoMark(modifier = Modifier.size(36.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "SaharNoor",
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = SoftGold
                        )
                    }
                    TextButton(onClick = { showSetup = true }) {
                        Text(S.t("Skip", "آگے بڑھیں", prefs.language), color = Gold)
                    }
                }

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.weight(1f)
                ) { page ->
                    val (title, desc, imgRes) = slides[page]
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp),
                            shape = RoundedCornerShape(28.dp),
                            border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                        ) {
                            Image(
                                painter = painterResource(imgRes),
                                contentDescription = title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(28.dp))
                        Text(
                            text = title,
                            fontFamily = CormorantGaramondFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = SoftGold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodyLarge,
                            color = Ivory.copy(alpha = 0.85f),
                            textAlign = TextAlign.Center,
                            lineHeight = 24.sp
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(bottom = 20.dp)
                ) {
                    repeat(slides.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (active) Gold else Gold.copy(alpha = 0.3f))
                        )
                    }
                }

                Button(
                    onClick = {
                        if (pagerState.currentPage < slides.lastIndex) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        } else {
                            showSetup = true
                        }
                    },
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_next_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (pagerState.currentPage < slides.lastIndex) {
                            S.t("Continue", "جاری رکھیں", prefs.language)
                        } else {
                            S.t("Personalize SaharNoor", "اپنا سیٹ اپ مکمل کریں", prefs.language)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        } else {
            // Setup Wizard
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                    SaharNoorLogoMark(modifier = Modifier.size(56.dp).align(Alignment.CenterHorizontally))
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = S.t("Bismillah, Let's Set Up", "بسم اللہ، آئیے آغاز کریں", prefs.language),
                        fontFamily = CormorantGaramondFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = SoftGold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(18.dp))

                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                S.t("Your Name (for Greeting)", "آپ کا نام", prefs.language),
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold
                            )
                            OutlinedTextField(
                                value = nameInput,
                                onValueChange = { nameInput = it },
                                modifier = Modifier.fillMaxWidth().testTag("onboarding_name_input"),
                                placeholder = { Text(S.t("e.g. Amina or Bilal", "مثلاً آمنہ یا بلال", prefs.language)) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp)
                            )

                            Text(
                                S.t("Language / زبان", "زبان منتخب کریں", prefs.language),
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                FilterChip(
                                    selected = prefs.language == AppLang.EN,
                                    onClick = { onUpdatePrefs { it.copy(language = AppLang.EN) } },
                                    label = { Text("English") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepEmerald,
                                        selectedLabelColor = Ivory
                                    )
                                )
                                FilterChip(
                                    selected = prefs.language == AppLang.UR,
                                    onClick = { onUpdatePrefs { it.copy(language = AppLang.UR) } },
                                    label = { Text("اردو (RTL)") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = DeepEmerald,
                                        selectedLabelColor = Ivory
                                    )
                                )
                            }

                            Text(
                                S.t("Location", "مقام / شہر", prefs.language),
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold
                            )
                            OutlinedButton(
                                onClick = { showCitySheet = true },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("onboarding_city_button"),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.6f))
                            ) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(8.dp))
                                Text(prefs.cityName, color = Ivory)
                            }

                            Text(
                                S.t("Calculation Method & Asr School", "اوقاتِ نماز کا طریقہ", prefs.language),
                                style = MaterialTheme.typography.titleMedium,
                                color = SoftGold
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(
                                    CalcMethod.KARACHI,
                                    CalcMethod.MWL,
                                    CalcMethod.ISNA,
                                    CalcMethod.UMM_AL_QURA
                                ).forEach { method ->
                                    val selected = prefs.calcMethod == method
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) DeepEmerald.copy(alpha = 0.55f) else Color.Transparent)
                                            .clickable { onUpdatePrefs { it.copy(calcMethod = method) } }
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (prefs.language == AppLang.UR) method.ur else method.en,
                                            modifier = Modifier.weight(1f),
                                            color = Ivory,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        if (selected) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AsrSchool.entries.forEach { school ->
                                    FilterChip(
                                        selected = prefs.asrSchool == school,
                                        onClick = { onUpdatePrefs { it.copy(asrSchool = school) } },
                                        label = {
                                            Text(
                                                if (prefs.language == AppLang.UR) school.ur else school.en,
                                                fontSize = 12.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = DeepEmerald,
                                            selectedLabelColor = Ivory
                                        )
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        notifStatusText = S.t("Prayer reminders enabled", "نماز کی یاددہانی فعال ہے", prefs.language)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = null, tint = Gold)
                                Spacer(Modifier.width(8.dp))
                                Text(S.t("Enable Prayer Notifications", "نماز کی اطلاع کی اجازت دیں", prefs.language), color = Ivory)
                            }
                            notifStatusText?.let {
                                Text(it, style = MaterialTheme.typography.bodyMedium, color = EmeraldGlow)
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            onUpdatePrefs {
                                it.copy(
                                    userName = nameInput.trim(),
                                    onboardingDone = true
                                )
                            }
                            onFinish()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("onboarding_finish_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            S.t("Enter SaharNoor", "سحر نور میں داخل ہوں", prefs.language),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (showCitySheet) {
        CityPickerBottomSheet(
            lang = prefs.language,
            results = cityResults,
            busy = locationBusy,
            message = locationMessage,
            onSearch = onSearchCities,
            onSelectCity = onSelectCity,
            onRequestGps = onRequestGps,
            onDismiss = { showCitySheet = false }
        )
    }
}
