package com.example.data.remote

import com.example.data.model.MasjidPlace
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class CitySearchResult(
    val name: String,
    val lat: Double,
    val lon: Double,
    val timeZoneId: String
)

class PlacesApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    val presetCities = listOf(
        CitySearchResult("Karachi, Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CitySearchResult("Lahore, Pakistan", 31.5204, 74.3587, "Asia/Karachi"),
        CitySearchResult("Islamabad, Pakistan", 33.6844, 73.0479, "Asia/Karachi"),
        CitySearchResult("Makkah, Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CitySearchResult("Madinah, Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh"),
        CitySearchResult("Riyadh, Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CitySearchResult("Dubai, UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CitySearchResult("Istanbul, Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CitySearchResult("Cairo, Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CitySearchResult("London, UK", 51.5072, -0.1276, "Europe/London"),
        CitySearchResult("New York, USA", 40.7128, -74.0060, "America/New_York"),
        CitySearchResult("Toronto, Canada", 43.6532, -79.3832, "America/Toronto"),
        CitySearchResult("Kuala Lumpur, Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CitySearchResult("Jakarta, Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CitySearchResult("Delhi, India", 28.6139, 77.2090, "Asia/Kolkata")
    )

    suspend fun searchCities(query: String): List<CitySearchResult> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext presetCities
        val localMatches = presetCities.filter { it.name.contains(trimmed, ignoreCase = true) }

        val url = "https://nominatim.openstreetmap.org/search?format=json&limit=8&q=${URLEncoder.encode(trimmed, "UTF-8")}"
        val remote = runCatching {
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "SaharNoorAndroid/1.0 (Islamic Companion App)")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val arr = JSONArray(resp.body?.string() ?: "[]")
                (0 until arr.length()).map { i ->
                    val o = arr.getJSONObject(i)
                    val lat = o.getString("lat").toDouble()
                    val lon = o.getString("lon").toDouble()
                    val displayName = o.getString("display_name")
                        .split(",")
                        .take(3)
                        .joinToString(", ") { it.trim() }
                    CitySearchResult(
                        name = displayName,
                        lat = lat,
                        lon = lon,
                        timeZoneId = guessTimeZone(lon)
                    )
                }
            }
        }.getOrDefault(emptyList())

        (remote + localMatches).distinctBy { it.name }.ifEmpty { presetCities }
    }

    suspend fun findNearbyMasjids(
        lat: Double,
        lon: Double,
        radiusMeters: Int = 4000,
        includeHalalFood: Boolean = false
    ): Result<List<MasjidPlace>> = withContext(Dispatchers.IO) {
        val halalClause = if (includeHalalFood) {
            """
            node["diet:halal"~"yes|only"](around:$radiusMeters,$lat,$lon);
            way["diet:halal"~"yes|only"](around:$radiusMeters,$lat,$lon);
            """.trimIndent()
        } else ""

        val query = """
            [out:json][timeout:15];
            (
              node["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
              way["amenity"="place_of_worship"]["religion"="muslim"](around:$radiusMeters,$lat,$lon);
              $halalClause
            );
            out center 35;
        """.trimIndent()

        runCatching {
            val body = "data=${URLEncoder.encode(query, "UTF-8")}"
                .toRequestBody("application/x-www-form-urlencoded".toMediaType())
            val req = Request.Builder()
                .url("https://overpass-api.de/api/interpreter")
                .header("User-Agent", "SaharNoorAndroid/1.0")
                .post(body)
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Overpass returned HTTP ${resp.code}")
                val json = JSONObject(resp.body?.string() ?: "{}")
                val elements = json.optJSONArray("elements") ?: JSONArray()
                val places = mutableListOf<MasjidPlace>()
                for (i in 0 until elements.length()) {
                    val el = elements.getJSONObject(i)
                    val elLat = if (el.has("lat")) el.getDouble("lat") else el.optJSONObject("center")?.optDouble("lat") ?: continue
                    val elLon = if (el.has("lon")) el.getDouble("lon") else el.optJSONObject("center")?.optDouble("lon") ?: continue
                    val tags = el.optJSONObject("tags") ?: JSONObject()
                    val isHalal = tags.optString("diet:halal").isNotBlank() && tags.optString("amenity") != "place_of_worship"
                    val defaultName = if (isHalal) "Halal Eatery" else "Masjid"
                    val name = tags.optString("name:en")
                        .ifBlank { tags.optString("name") }
                        .ifBlank { defaultName }
                    val street = listOf(
                        tags.optString("addr:street"),
                        tags.optString("addr:suburb"),
                        tags.optString("addr:city")
                    ).filter { it.isNotBlank() }.joinToString(", ")

                    places.add(
                        MasjidPlace(
                            id = el.getLong("id"),
                            name = name,
                            lat = elLat,
                            lon = elLon,
                            distanceKm = haversineKm(lat, lon, elLat, elLon),
                            address = street,
                            isHalalFood = isHalal
                        )
                    )
                }
                places.sortedBy { it.distanceKm }
            }
        }
    }

    private fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = (lat2 - lat1) * PI / 180.0
        val dLon = (lon2 - lon1) * PI / 180.0
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(lat1 * PI / 180.0) * cos(lat2 * PI / 180.0) * sin(dLon / 2) * sin(dLon / 2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun guessTimeZone(lon: Double): String {
        val offsetHours = Math.round(lon / 15.0).toInt().coerceIn(-12, 14)
        return when {
            offsetHours == 0 -> "UTC"
            offsetHours > 0 -> "Etc/GMT-$offsetHours"
            else -> "Etc/GMT+${-offsetHours}"
        }
    }
}
