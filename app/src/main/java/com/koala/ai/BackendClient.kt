package com.koala.ai

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class BackendClient {
    private val http = OkHttpClient.Builder().callTimeout(60, TimeUnit.SECONDS).build()
    fun ask(message: String, provider: String = "nvidia"): String {
        require(BackendConfig.BASE_URL.startsWith("https://")) { "Configure an HTTPS backend URL first." }
        val body = JSONObject().put("message", message).put("provider", provider)
            .toString().toRequestBody("application/json".toMediaType())
        val request = Request.Builder()
            .url(BackendConfig.BASE_URL.trimEnd('/') + "/v1/chat")
            .addHeader("x-koala-client-token", BackendConfig.CLIENT_TOKEN)
            .post(body).build()
        http.newCall(request).execute().use { response ->
            val json = JSONObject(response.body?.string().orEmpty())
            if (!response.isSuccessful) error(json.optString("error", "Backend HTTP ${response.code}"))
            return json.optString("text", "No response text")
        }
    }
}
