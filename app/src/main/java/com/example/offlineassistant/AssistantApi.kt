package com.example.offlineassistant

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.IOException

data class AssistantResponse(
    val reply: String,
    val model: String? = null,
    val latencyMs: Long? = null
)

class AssistantApi(private val baseUrl: String) {
    private val client = OkHttpClient()
    private val jsonType = "application/json; charset=utf-8".toMediaType()

    fun sendMessage(prompt: String, callback: (Result<AssistantResponse>) -> Unit) {
        val payload = JSONObject()
            .put("message", prompt)
            .put("stream", false)
            .toString()

        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + "/v1/chat")
            .post(payload.toRequestBody(jsonType))
            .build()

        client.newCall(request).enqueue(object : okhttp3.Callback {
            override fun onFailure(call: okhttp3.Call, e: IOException) {
                callback(Result.failure(e))
            }

            override fun onResponse(call: okhttp3.Call, response: okhttp3.Response) {
                response.use {
                    if (!it.isSuccessful) {
                        callback(Result.failure(IOException("HTTP ${it.code}")))
                        return
                    }

                    val body = it.body?.string().orEmpty()
                    val json = JSONObject(body)
                    val reply = json.optString("reply", body)
                    callback(
                        Result.success(
                            AssistantResponse(
                                reply = reply,
                                model = json.optString("model").takeIf { value -> value.isNotBlank() },
                                latencyMs = json.optLong("latency_ms").takeIf { value -> value > 0 }
                            )
                        )
                    )
                }
            }
        })
    }
}
