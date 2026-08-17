package com.example.data.ai

import com.example.BuildConfig
import com.example.data.model.SocialPlatform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiContentService {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    suspend fun generateCaption(
        topic: String,
        tone: String = "Engaging",
        platform: SocialPlatform = SocialPlatform.INSTAGRAM
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val prompt = "You are a professional social media manager and creator assistant. Write an exceptional, high-converting social media caption for $platform about: '$topic'. Tone: $tone. Keep it platform-optimized. Include relevant emojis, spacing, call to action, and 3-5 high-engagement hashtags at the end."

        if (apiKey.isNotBlank() && !apiKey.startsWith("MY_GEMINI")) {
            val result = callGemini(apiKey, prompt)
            if (result != null) return@withContext result
        }

        // Offline Heuristic AI Generator (Smart SaaS Engine fallback)
        generateOfflineCaption(topic, tone, platform)
    }

    suspend fun improveCaption(
        currentCaption: String,
        instruction: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val prompt = "Rewrite and enhance the following social media post based on this instruction: '$instruction'. Keep formatting clean and engaging.\n\nOriginal Post:\n$currentCaption"

        if (apiKey.isNotBlank() && !apiKey.startsWith("MY_GEMINI")) {
            val result = callGemini(apiKey, prompt)
            if (result != null) return@withContext result
        }

        "✨ Enhanced: " + currentCaption.trim() + "\n\n💡 Pro tip: Double tap if this helped your workflow! #creatorgrowth #multipost"
    }

    suspend fun shortenForX(caption: String): String = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val prompt = "Condense this social media post into a punchy, viral X (Twitter) post strictly under 260 characters with strong hook:\n\n$caption"

        if (apiKey.isNotBlank() && !apiKey.startsWith("MY_GEMINI")) {
            val result = callGemini(apiKey, prompt)
            if (result != null && result.length <= 280) return@withContext result
        }

        val cleaned = caption.replace("\n", " ").trim()
        if (cleaned.length <= 250) cleaned else cleaned.take(245) + "... 🧵👇"
    }

    suspend fun generateHashtags(topicOrCaption: String): List<String> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val prompt = "Generate 10 trending, high-engagement hashtag keywords for this topic (output only comma-separated words without # symbol): $topicOrCaption"

        if (apiKey.isNotBlank() && !apiKey.startsWith("MY_GEMINI")) {
            val result = callGemini(apiKey, prompt)
            if (result != null) {
                val tags = result.split(",", "\n", " ")
                    .map { it.trim().replace("#", "").lowercase() }
                    .filter { it.length in 2..30 }
                if (tags.isNotEmpty()) return@withContext tags.take(12)
            }
        }

        // Fallback curated tags
        listOf("contentcreator", "creatorlife", "socialmediamarketing", "digitalgrowth", "solopreneur", "buildinpublic", "viral", "creativemindset")
    }

    suspend fun generatePostIdeas(niche: String): List<String> = withContext(Dispatchers.IO) {
        val apiKey = try { BuildConfig.GEMINI_API_KEY } catch (e: Exception) { "" }
        val prompt = "Provide 5 viral content ideas with catchy hooks for a creator in the '$niche' space. Return strictly a JSON array of 5 strings."

        if (apiKey.isNotBlank() && !apiKey.startsWith("MY_GEMINI")) {
            val result = callGemini(apiKey, prompt)
            if (result != null) {
                try {
                    val cleanJson = result.substringAfter("[").substringBeforeLast("]")
                    val array = JSONArray("[$cleanJson]")
                    val list = mutableListOf<String>()
                    for (i in 0 until array.length()) {
                        list.add(array.getString(i))
                    }
                    if (list.isNotEmpty()) return@withContext list
                } catch (e: Exception) {
                    // fallback to line split
                    val lines = result.lines().map { it.replace(Regex("^\\d+[.)]\\s*"), "").trim() }.filter { it.isNotEmpty() }
                    if (lines.isNotEmpty()) return@withContext lines.take(5)
                }
            }
        }

        listOf(
            "The 3 biggest mistakes beginners make in $niche (and how to fix them in 5 minutes)",
            "My exact 5-step framework to master $niche without burning out",
            "Unpopular opinion: Why traditional advice about $niche is failing creators in 2026",
            "Behind the scenes: The tools and setup I use daily for high-output $niche work",
            "5 underrated resources that 10x'd my knowledge in $niche"
        )
    }

    private fun callGemini(apiKey: String, prompt: String): String? {
        return try {
            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val partObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        }
                        put("parts", partsArray)
                    }
                    put(partObj)
                }
                put("contents", contentsArray)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)
            val request = Request.Builder()
                .url("$BASE_URL?key=$apiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val responseStr = response.body?.string() ?: return null
                val json = JSONObject(responseStr)
                val candidates = json.optJSONArray("candidates") ?: return null
                if (candidates.length() == 0) return null
                val first = candidates.getJSONObject(0)
                val content = first.optJSONObject("content") ?: return null
                val parts = content.optJSONArray("parts") ?: return null
                if (parts.length() == 0) return null
                parts.getJSONObject(0).optString("text")
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun generateOfflineCaption(topic: String, tone: String, platform: SocialPlatform): String {
        return when (platform) {
            SocialPlatform.INSTAGRAM ->
                "🚀 $topic\n\nMost people overlook this simple strategy, but implementing it changes everything.\n\nHere are 3 key takeaways:\n1️⃣ Focus on clarity over complexity\n2️⃣ Build repeatable creative systems\n3️⃣ Test, iterate, and double down on what works\n\n👉 Save this post for your next planning session!\n\n#contentcreator #creatorgrowth #multipost #digitalstrategy #buildinpublic"
            SocialPlatform.X_TWITTER ->
                "$topic 🧵👇\n\nHere is the exact framework to execute this without wasting 20 hours a week. A quick breakdown:"
            SocialPlatform.LINKEDIN ->
                "Why $topic matters more in 2026 than ever before.\n\nOver the past year of building and distributing content, one lesson stood out:\n\nLeverage comes from systems, not endless manual hustle.\n\nWhat is your team's approach to this? Let's discuss in the comments."
            SocialPlatform.YOUTUBE ->
                "In this video we break down everything you need to know about $topic.\n\n📌 Timestamps:\n0:00 - Introduction & Hook\n1:45 - The Core Framework\n5:20 - Step-by-Step Implementation\n8:40 - Summary & Action Plan\n\nSubscribe for weekly creator breakdowns! 🔥"
            SocialPlatform.TIKTOK ->
                "Wait until the end... 🤯 Everything you need to know about $topic! Drop a comment with your thoughts 👇 #fyp #viral #learnontiktok #tech"
            SocialPlatform.PINTEREST ->
                "Top tips and inspiration for $topic. Click through to read the comprehensive creator guide and download free templates."
            SocialPlatform.FACEBOOK ->
                "Excited to share our latest breakdown on $topic! Check it out and let us know what you think in the comments below."
        }
    }
}
