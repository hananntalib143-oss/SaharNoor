/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors

/**
 * Permissions Center: shows live permission status, explains why each permission
 * is optional, lets users grant them just-in-time or jump to Android App Settings.
 */
@Composable
fun PermissionsCenterScreen(
    prefs: UserPreferences,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = prefs.language
    val sahar = LocalSaharColors.current
    var refreshTick by remember { mutableIntStateOf(0) }

    val singlePermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        refreshTick++
    }

    fun isGranted(perm: String): Boolean =
        ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED

    val locGranted = remember(refreshTick) {
        isGranted(Manifest.permission.ACCESS_COARSE_LOCATION) || isGranted(Manifest.permission.ACCESS_FINE_LOCATION)
    }
    val notifGranted = remember(refreshTick) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) isGranted(Manifest.permission.POST_NOTIFICATIONS)
        else true
    }
    val micGranted = remember(refreshTick) { isGranted(Manifest.permission.RECORD_AUDIO) }
    val camGranted = remember(refreshTick) { isGranted(Manifest.permission.CAMERA) }
    val hasCompassSensor = remember {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        sm?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR) != null ||
            (sm?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD) != null && sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null)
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
                title = S.t("Permissions Center", "اجازتوں کا مرکز", lang),
                subtitle = S.t("Every permission has a manual fallback", "ہر اجازت کا دستی متبادل موجود ہے", lang),
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    PermissionRowCard(
                        icon = Icons.Default.LocationOn,
                        title = S.t("Location (GPS)", "لوکیشن (جی پی ایس)", lang),
                        why = S.t("Auto-detects city for accurate prayer times, Qibla angle, and nearby Masjids.", "نماز کے اوقات، قبلہ سمت اور قریبی مساجد کے لیے۔", lang),
                        fallback = S.t("Manual fallback: Search & select your city anytime.", "متبادل: آپ دستی طور پر اپنا شہر چن سکتے ہیں۔", lang),
                        granted = locGranted,
                        actionLabel = S.t("Allow Location", "اجازت دیں", lang),
                        tag = "perm_location_btn",
                        onRequest = { singlePermLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                        onOpenSettings = { openAppSettings(context) }
                    )
                }

                item {
                    PermissionRowCard(
                        icon = Icons.Default.Notifications,
                        title = S.t("Notifications", "اطلاعات (نوٹیفیکیشن)", lang),
                        why = S.t("Delivers Adhan alerts, pre-prayer reminders, and fasting suhoor/iftar prompts.", "اذان اور نماز سے قبل یاددہانی کے لیے۔", lang),
                        fallback = S.t("Manual fallback: In-app live countdown & Adhan overlay.", "متبادل: ایپ کے اندر لائیو کاؤنٹ ڈاؤن اور اذان۔", lang),
                        granted = notifGranted,
                        actionLabel = S.t("Allow Notifications", "اجازت دیں", lang),
                        tag = "perm_notifications_btn",
                        onRequest = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                singlePermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                        onOpenSettings = { openAppSettings(context) }
                    )
                }

                item {
                    PermissionRowCard(
                        icon = Icons.Default.Mic,
                        title = S.t("Microphone", "مائیکروفون", lang),
                        why = S.t("Optional Voice Tasbih counting, Qur'an recitation check (beta), and Ask SaharNoor voice input.", "آواز سے تسبیح گننے اور تلاوت کی جانچ کے لیے۔", lang),
                        fallback = S.t("Manual fallback: Tap counter & keyboard input.", "متبادل: ہاتھ سے تسبیح اور ٹائپنگ۔", lang),
                        granted = micGranted,
                        actionLabel = S.t("Allow Microphone", "اجازت دیں", lang),
                        tag = "perm_mic_btn",
                        onRequest = { singlePermLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        onOpenSettings = { openAppSettings(context) }
                    )
                }

                item {
                    PermissionRowCard(
                        icon = Icons.Default.CameraAlt,
                        title = S.t("Camera (AR Qibla Beta)", "کیمرہ (اے آر قبلہ)", lang),
                        why = S.t("Optional camera overlay to visualize the Kaaba direction in the real world.", "کیمرے کے اوپر قبلہ کی سمت دیکھنے کے لیے۔", lang),
                        fallback = S.t("Manual fallback: Classic 2D Qibla compass & numeric degree bearing.", "متبادل: عام قبلہ کمپاس اور درست ڈگری زاویہ۔", lang),
                        granted = camGranted,
                        actionLabel = S.t("Allow Camera", "اجازت دیں", lang),
                        tag = "perm_camera_btn",
                        onRequest = { singlePermLauncher.launch(Manifest.permission.CAMERA) },
                        onOpenSettings = { openAppSettings(context) }
                    )
                }

                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Explore, contentDescription = null, tint = Gold, modifier = Modifier.size(28.dp))
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = S.t("Device Compass & Motion Sensors", "کمپاس اور موشن سینسرز", lang),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (hasCompassSensor) {
                                        S.t("Hardware magnetometer detected for live Qibla rotation.", "لائیو قبلہ گھومنے کے لیے سینسر دستیاب ہے۔", lang)
                                    } else {
                                        S.t("No magnetometer detected on this device; numeric bearing & map view are active.", "اس ڈیوائس میں مقناطیسی سینسر نہیں؛ عددی زاویہ فعال ہے۔", lang)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sahar.subtleText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = (if (hasCompassSensor) EmeraldGlow else Gold).copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = if (hasCompassSensor) "Ready" else "Fallback",
                                    color = if (hasCompassSensor) EmeraldGlow else Gold,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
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
private fun PermissionRowCard(
    icon: ImageVector,
    title: String,
    why: String,
    fallback: String,
    granted: Boolean,
    actionLabel: String,
    tag: String,
    onRequest: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val sahar = LocalSaharColors.current
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, tint = sahar.goldAccent, modifier = Modifier.size(24.dp))
                Spacer(Modifier.width(10.dp))
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (granted) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Granted", tint = EmeraldGlow, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Granted", color = EmeraldGlow, style = MaterialTheme.typography.labelMedium)
                    }
                } else {
                    Text("Not granted", color = sahar.subtleText, style = MaterialTheme.typography.labelMedium)
                }
            }
            Text(why, style = MaterialTheme.typography.bodyMedium)
            Text(fallback, style = MaterialTheme.typography.bodySmall, color = sahar.subtleText)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!granted) {
                    Button(
                        onClick = onRequest,
                        modifier = Modifier.weight(1f).height(48.dp).testTag(tag),
                        colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(actionLabel)
                    }
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("App Settings")
                }
            }
        }
    }
}

private fun openAppSettings(context: Context) {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
        data = Uri.fromParts("package", context.packageName, null)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(intent) }
}
