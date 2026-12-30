package com.koala.ai

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiRouter(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .callTimeout(45, TimeUnit.SECONDS).build()

    // Add keys in local.properties or a secure backend. Never commit real keys to Git.
    fun ask(prompt: String): String {
        val nvidiaKey = BuildConfigSecrets.nvidiaKey
        val geminiKey = BuildConfigSecrets.geminiKey
        return try {
            if (nvidiaKey.isNotBlank()) askNvidia(prompt, nvidiaKey)
            else if (geminiKey.isNotBlank()) askGemini(prompt, geminiKey)
            else "AI keys are not configured yet. Add credentials through a secure backend before using cloud AI."
        } catch (e: Exception) {
            "AI connection failed: ${e.message ?: "Unknown error"}"
        }
    }

    private fun askNvidia(prompt: String, key: String): String {
        val body = JSONObject().put("model", "nvidia/nemotron-3-ultra-550b-a55b")
            .put("messages", JSONArray().put(JSONObject().put("role", "user").put("content", prompt)))
            .put("temperature", 0.2).put("max_tokens", 700)
        val req = Request.Builder().url("https://integrate.api.nvidia.com/v1/chat/completions")
            .addHeader("Authorization", "Bearer $key")
            .addHeader("Content-Type", "application/json")
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        client.newCall(req).execute().use { r ->
            val json = JSONObject(r.body?.string().orEmpty())
            if (!r.isSuccessful) error(json.optString("detail", "NVIDIA HTTP ${r.code}"))
            return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content")
        }
    }

    private fun askGemini(prompt: String, key: String): String {
        val body = JSONObject().put("contents", JSONArray().put(
            JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
        ))
        val req = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$key")
            .post(body.toString().toRequestBody("application/json".toMediaType())).build()
        client.newCall(req).execute().use { r ->
            val json = JSONObject(r.body?.string().orEmpty())
            if (!r.isSuccessful) error("Gemini HTTP ${r.code}")
            return json.getJSONArray("candidates").getJSONObject(0)
                .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
        }
    }
}
