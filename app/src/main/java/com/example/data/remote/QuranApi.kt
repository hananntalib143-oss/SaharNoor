package com.example.data.remote

import com.example.data.local.CachedSurahEntity
import com.example.data.local.ContentDao
import com.example.data.model.AyahItem
import com.example.data.staticdata.SurahListData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class QuranApi(
    private val contentDao: ContentDao,
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
) {
    suspend fun getSurahAyahs(
        surahNumber: Int,
        urduEdition: String = "ur.jalandhry"
    ): Result<List<AyahItem>> = withContext(Dispatchers.IO) {
        val cacheKey = "${surahNumber}_$urduEdition"
        val cached = contentDao.getCachedSurah(cacheKey)
        if (cached != null) {
            val parsed = parseAyahsJson(surahNumber, cached.jsonPayload)
            if (parsed.isNotEmpty()) return@withContext Result.success(parsed)
        }

        val url = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,en.sahih,$urduEdition,en.transliteration"
        val remoteResult = runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "SaharNoorAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val body = resp.body?.string() ?: error("Empty response")
                val root = JSONObject(body)
                val editions = root.getJSONArray("data")
                val arabicAyahs = editions.getJSONObject(0).getJSONArray("ayahs")
                val engAyahs = editions.getJSONObject(1).getJSONArray("ayahs")
                val urAyahs = editions.getJSONObject(2).getJSONArray("ayahs")
                val translitAyahs = editions.optJSONObject(3)?.optJSONArray("ayahs")

                val list = mutableListOf<AyahItem>()
                val storageArr = JSONArray()
                for (i in 0 until arabicAyahs.length()) {
                    val arObj = arabicAyahs.getJSONObject(i)
                    val enObj = engAyahs.getJSONObject(i)
                    val urObj = urAyahs.getJSONObject(i)
                    val trObj = translitAyahs?.optJSONObject(i)

                    var arText = arObj.getString("text")
                    val numInSurah = arObj.getInt("numberInSurah")
                    // Strip leading Bismillah from ayah 1 of surahs other than 1 and 9 when API prefixes it
                    if (surahNumber != 1 && surahNumber != 9 && numInSurah == 1) {
                        val bismillahPrefix = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ "
                        val altPrefix = "بِسۡمِ ٱللَّهِ ٱلرَّحۡمَـٰنِ ٱلرَّحِيمِ "
                        if (arText.startsWith(bismillahPrefix)) {
                            arText = arText.removePrefix(bismillahPrefix).trim()
                        } else if (arText.startsWith(altPrefix)) {
                            arText = arText.removePrefix(altPrefix).trim()
                        }
                    }

                    val item = AyahItem(
                        surahNumber = surahNumber,
                        numberInSurah = numInSurah,
                        globalNumber = arObj.getInt("number"),
                        arabicText = arText,
                        englishText = enObj.getString("text"),
                        urduText = urObj.getString("text"),
                        transliteration = trObj?.optString("text") ?: "",
                        hasSajdah = arObj.opt("sajda") != null && arObj.opt("sajda") != false
                    )
                    list.add(item)
                    storageArr.put(
                        JSONObject().apply {
                            put("n", item.numberInSurah)
                            put("g", item.globalNumber)
                            put("ar", item.arabicText)
                            put("en", item.englishText)
                            put("ur", item.urduText)
                            put("tr", item.transliteration)
                            put("s", item.hasSajdah)
                        }
                    )
                }
                contentDao.cacheSurah(CachedSurahEntity(cacheKey, storageArr.toString()))
                list
            }
        }

        if (remoteResult.isSuccess) {
            return@withContext remoteResult
        }

        val fallback = SurahListData.offlineFallbackAyahs[surahNumber]
        if (fallback != null) {
            return@withContext Result.success(fallback)
        }

        Result.failure(remoteResult.exceptionOrNull() ?: Exception("Unable to load Surah offline."))
    }

    suspend fun searchQuranTranslation(query: String): List<AyahItem> = withContext(Dispatchers.IO) {
        if (query.trim().length < 3) return@withContext emptyList()
        val url = "https://api.alquran.cloud/v1/search/${java.net.URLEncoder.encode(query.trim(), "UTF-8")}/all/en.sahih"
        runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "SaharNoorAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching emptyList()
                val body = resp.body?.string() ?: return@runCatching emptyList()
                val matches = JSONObject(body).getJSONObject("data").getJSONArray("matches")
                val results = mutableListOf<AyahItem>()
                for (i in 0 until minOf(matches.length(), 25)) {
                    val m = matches.getJSONObject(i)
                    val surah = m.getJSONObject("surah")
                    results.add(
                        AyahItem(
                            surahNumber = surah.getInt("number"),
                            numberInSurah = m.getInt("numberInSurah"),
                            globalNumber = m.getInt("number"),
                            arabicText = surah.getString("name"),
                            englishText = m.getString("text"),
                            urduText = surah.getString("englishName")
                        )
                    )
                }
                results
            }
        }.getOrDefault(emptyList())
    }

    private fun parseAyahsJson(surahNumber: Int, json: String): List<AyahItem> {
        return runCatching {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                AyahItem(
                    surahNumber = surahNumber,
                    numberInSurah = o.getInt("n"),
                    globalNumber = o.getInt("g"),
                    arabicText = o.getString("ar"),
                    englishText = o.getString("en"),
                    urduText = o.getString("ur"),
                    transliteration = o.optString("tr", ""),
                    hasSajdah = o.optBoolean("s", false)
                )
            }
        }.getOrDefault(emptyList())
    }
}
