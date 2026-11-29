package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MasjidPlace
import com.example.data.model.UserPreferences
import com.example.i18n.S
import com.example.ui.components.GlassCard
import com.example.ui.components.SubScreenHeader
import com.example.ui.theme.DawnRose
import com.example.ui.theme.DeepEmerald
import com.example.ui.theme.EmeraldGlow
import com.example.ui.theme.Gold
import com.example.ui.theme.Ivory
import com.example.ui.theme.LocalSaharColors
import com.example.ui.theme.Midnight
import com.example.ui.theme.SoftGold
import com.example.viewmodel.MasjidsUiState
import java.util.Locale
import kotlin.math.cos

@Composable
fun MasjidsScreen(
    prefs: UserPreferences,
    masjidsState: MasjidsUiState,
    onLoadMasjids: (includeHalalFood: Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val sahar = LocalSaharColors.current
    val lang = prefs.language

    var includeHalalFood by remember { mutableStateOf(false) }
    var selectedPlace by remember { mutableStateOf<MasjidPlace?>(null) }
    var radiusScaleKm by remember { mutableFloatStateOf(5f) }

    LaunchedEffect(prefs.latitude, prefs.longitude, includeHalalFood) {
        onLoadMasjids(includeHalalFood)
    }

    fun formatDistance(km: Double): String {
        return if (prefs.useKm) {
            String.format(Locale.US, "%.2f km", km)
        } else {
            String.format(Locale.US, "%.2f mi", km * 0.621371)
        }
    }

    fun openMaps(place: MasjidPlace) {
        val uri = Uri.parse("geo:${place.lat},${place.lon}?q=${Uri.encode("${place.name} (${place.lat},${place.lon})")}")
        val intent = Intent(Intent.ACTION_VIEW, uri)
        context.startActivity(intent)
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
                title = S.t("Nearby Masjids", "قریبی مساجد", lang),
                subtitle = prefs.cityName,
                onBack = onBack,
                trailing = {
                    IconButton(onClick = { onLoadMasjids(includeHalalFood) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Masjids", tint = sahar.goldAccent)
                    }
                }
            )

            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = !includeHalalFood,
                    onClick = { includeHalalFood = false },
                    leadingIcon = { Icon(Icons.Default.Mosque, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(S.t("Masjids Only", "صرف مساجد", lang)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
                FilterChip(
                    selected = includeHalalFood,
                    onClick = { includeHalalFood = true },
                    leadingIcon = { Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(S.t("+ Halal Food", "حلال کھانے", lang)) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = DeepEmerald, selectedLabelColor = Ivory)
                )
            }

            Spacer(Modifier.height(10.dp))

            when (masjidsState) {
                is MasjidsUiState.Idle, is MasjidsUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Gold)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                S.t("Searching OpenStreetMap nearby...", "قریبی مساجد تلاش کی جا رہی ہیں...", lang),
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                        }
                    }
                }

                is MasjidsUiState.Error -> {
                    GlassCard(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                S.t("Could not load nearby locations", "قریبی مقامات لوڈ نہ ہو سکے", lang),
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                masjidsState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = sahar.subtleText
                            )
                            Button(
                                onClick = { onLoadMasjids(includeHalalFood) },
                                colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Midnight)
                            ) {
                                Text(S.retry(lang))
                            }
                        }
                    }
                }

                is MasjidsUiState.Success -> {
                    val places = masjidsState.places
                    val active = selectedPlace ?: places.firstOrNull()

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Interactive Radar / Coordinate Map View
                        item {
                            GlassCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color(0xFF0A172B))
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            val cx = size.width / 2f
                                            val cy = size.height / 2f
                                            val maxR = minOf(size.width, size.height) * 0.44f

                                            // Concentric distance rings
                                            listOf(0.33f, 0.66f, 1.0f).forEach { factor ->
                                                drawCircle(
                                                    color = Gold.copy(alpha = 0.22f),
                                                    radius = maxR * factor,
                                                    center = Offset(cx, cy),
                                                    style = Stroke(width = 1.dp.toPx())
                                                )
                                            }
                                            drawLine(Gold.copy(alpha = 0.14f), Offset(cx, 12f), Offset(cx, size.height - 12f), strokeWidth = 1.dp.toPx())
                                            drawLine(Gold.copy(alpha = 0.14f), Offset(12f, cy), Offset(size.width - 12f, cy), strokeWidth = 1.dp.toPx())

                                            // Place pins mapped relative to user lat/lon
                                            val degPerKmLat = 1.0 / 111.0
                                            val degPerKmLon = 1.0 / (111.0 * cos(Math.toRadians(prefs.latitude)).coerceAtLeast(0.2))

                                            places.take(20).forEach { p ->
                                                val dyKm = (p.lat - prefs.latitude) / degPerKmLat
                                                val dxKm = (p.lon - prefs.longitude) / degPerKmLon
                                                val px = cx + ((dxKm / radiusScaleKm).toFloat() * maxR).coerceIn(-cx + 16f, cx - 16f)
                                                val py = cy - ((dyKm / radiusScaleKm).toFloat() * maxR).coerceIn(-cy + 16f, cy - 16f)
                                                val isSel = active?.id == p.id
                                                val pinColor = if (p.isHalalFood) DawnRose else Gold
                                                drawCircle(
                                                    color = pinColor.copy(alpha = if (isSel) 0.45f else 0.22f),
                                                    radius = if (isSel) 15.dp.toPx() else 10.dp.toPx(),
                                                    center = Offset(px, py)
                                                )
                                                drawCircle(
                                                    color = pinColor,
                                                    radius = if (isSel) 7.dp.toPx() else 5.dp.toPx(),
                                                    center = Offset(px, py)
                                                )
                                            }

                                            // User center beacon
                                            drawCircle(EmeraldGlow.copy(alpha = 0.30f), radius = 14.dp.toPx(), center = Offset(cx, cy))
                                            drawCircle(EmeraldGlow, radius = 6.dp.toPx(), center = Offset(cx, cy))
                                        }

                                        // Zoom controls overlay
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Midnight.copy(alpha = 0.8f),
                                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clickable { radiusScaleKm = (radiusScaleKm - 1.5f).coerceAtLeast(1.5f) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("+", color = SoftGold, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Surface(
                                                shape = CircleShape,
                                                color = Midnight.copy(alpha = 0.8f),
                                                border = BorderStroke(1.dp, Gold.copy(alpha = 0.5f)),
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clickable { radiusScaleKm = (radiusScaleKm + 2f).coerceAtMost(12f) }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text("−", color = SoftGold, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }

                                        Text(
                                            text = "N • ${radiusScaleKm.toInt()} km",
                                            color = SoftGold,
                                            fontSize = 11.sp,
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(10.dp)
                                        )
                                    }

                                    if (active != null) {
                                        Spacer(Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = if (active.isHalalFood) Icons.Default.Restaurant else Icons.Default.Mosque,
                                                contentDescription = null,
                                                tint = if (active.isHalalFood) DawnRose else Gold
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(active.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text("${formatDistance(active.distanceKm)} • ${active.address}", style = MaterialTheme.typography.bodySmall, color = sahar.subtleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            Button(
                                                onClick = { openMaps(active) },
                                                colors = ButtonDefaults.buttonColors(containerColor = DeepEmerald, contentColor = Ivory),
                                                shape = RoundedCornerShape(14.dp),
                                                modifier = Modifier.height(42.dp).testTag("open_selected_masjid_maps")
                                            ) {
                                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text(S.t("Maps", "نقشہ", lang), fontSize = 12.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (places.isEmpty()) {
                            item {
                                GlassCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(
                                        modifier = Modifier.padding(20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            S.t("No mapped masjids found within 5 km in OpenStreetMap.", "قریبی ۵ کلومیٹر میں کوئی مسجد نہیں ملی۔", lang),
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        } else {
                            items(places, key = { it.id }) { place ->
                                val isSel = active?.id == place.id
                                GlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { selectedPlace = place }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            modifier = Modifier.size(42.dp),
                                            shape = CircleShape,
                                            color = if (isSel) Gold else DeepEmerald.copy(alpha = 0.35f)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (place.isHalalFood) Icons.Default.Restaurant else Icons.Default.LocationOn,
                                                    contentDescription = null,
                                                    tint = if (isSel) Midnight else Gold,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(place.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${formatDistance(place.distanceKm)} • ${place.address}",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = sahar.subtleText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { openMaps(place) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Directions, contentDescription = "Directions", tint = sahar.goldAccent)
                                        }
                                    }
                                }
                            }
                        }
                        item { Spacer(Modifier.height(24.dp)) }
                    }
                }
            }
        }
    }
}
