package com.example.data.remote

import com.example.data.model.HadithItem
import com.example.data.staticdata.HadithData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class HadithApi(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()
) {
    private val cache = mutableMapOf<String, List<HadithItem>>()

    suspend fun fetchCollection(collectionKey: String): List<HadithItem> = withContext(Dispatchers.IO) {
        if (collectionKey == "starter") return@withContext HadithData.starterSet
        cache[collectionKey]?.let { return@withContext it }

        val engSlug = when (collectionKey) {
            "bukhari" -> "eng-bukhari"
            "muslim" -> "eng-muslim"
            "nawawi" -> "eng-nawawi"
            "tirmidhi" -> "eng-tirmidhi"
            else -> return@withContext HadithData.starterSet
        }
        val title = when (collectionKey) {
            "bukhari" -> "Sahih al-Bukhari"
            "muslim" -> "Sahih Muslim"
            "nawawi" -> "40 Hadith Nawawi"
            "tirmidhi" -> "Jami` at-Tirmidhi"
            else -> "Hadith"
        }

        val url = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$engSlug/sections/1.min.json"
        val fetched = runCatching {
            val req = Request.Builder().url(url).header("User-Agent", "SaharNoorAndroid/1.0").build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@runCatching null
                val body = resp.body?.string() ?: return@runCatching null
                val arr = JSONObject(body).optJSONArray("hadiths") ?: return@runCatching null
                val list = mutableListOf<HadithItem>()
                for (i in 0 until minOf(arr.length(), 40)) {
                    val obj = arr.getJSONObject(i)
                    val num = obj.optInt("hadithnumber", i + 1)
                    val text = obj.optString("text", "").trim()
                    if (text.isNotBlank()) {
                        val grade = obj.optJSONArray("grades")?.optJSONObject(0)?.optString("grade") ?: "Authentic"
                        list.add(
                            HadithItem(
                                id = "${collectionKey}_$num",
                                collection = title,
                                bookNumber = "Hadith $num",
                                narratorEn = "Chain in $title",
                                narratorUr = title,
                                grading = grade.ifBlank { "Recorded" },
                                arabic = "",
                                english = text,
                                urdu = ""
                            )
                        )
                    }
                }
                list
            }
        }.getOrNull()

        if (!fetched.isNullOrEmpty()) {
            cache[collectionKey] = fetched
            fetched
        } else {
            HadithData.starterSet.filter {
                when (collectionKey) {
                    "bukhari" -> it.collection.contains("Bukhari")
                    "muslim" -> it.collection.contains("Muslim")
                    "nawawi" -> it.collection.contains("Nawawi")
                    "tirmidhi" -> it.collection.contains("Tirmidhi")
                    else -> true
                }
            }.ifEmpty { HadithData.starterSet }
        }
    }
}
