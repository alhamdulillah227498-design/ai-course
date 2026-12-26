package com.example.data.supabase

import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class SupabaseClient(private val context: Context) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun getBaseUrl(): String = SupabaseConfig.getSupabaseUrl(context)
    private fun getApiKey(): String = SupabaseConfig.getAnonKey(context)

    private fun buildRequest(
        endpoint: String,
        method: String = "GET",
        body: String? = null,
        extraHeaders: Map<String, String> = emptyMap()
    ): Request {
        val baseUrl = getBaseUrl()
        val apiKey = getApiKey()
        val url = if (endpoint.startsWith("http")) endpoint else "$baseUrl$endpoint"

        val reqBuilder = Request.Builder()
            .url(url)
            .addHeader("apikey", apiKey)
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Accept", "application/json")

        extraHeaders.forEach { (k, v) -> reqBuilder.addHeader(k, v) }

        val requestBody = body?.toRequestBody(jsonMediaType)
        when (method.uppercase()) {
            "GET" -> reqBuilder.get()
            "POST" -> reqBuilder.post(requestBody ?: "".toRequestBody(jsonMediaType))
            "PATCH" -> reqBuilder.patch(requestBody ?: "".toRequestBody(jsonMediaType))
            "PUT" -> reqBuilder.put(requestBody ?: "".toRequestBody(jsonMediaType))
            "DELETE" -> reqBuilder.delete(requestBody)
        }

        return reqBuilder.build()
    }

    suspend fun get(endpoint: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest(endpoint, "GET")
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                if (resp.isSuccessful) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Supabase GET error ${resp.code}: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun upsert(table: String, jsonPayload: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val endpoint = "/rest/v1/$table"
            val headers = mapOf(
                "Prefer" to "resolution=merge-duplicates,return=representation"
            )
            val req = buildRequest(endpoint, "POST", jsonPayload, headers)
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                if (resp.isSuccessful) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Supabase UPSERT error ${resp.code}: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun post(endpoint: String, jsonPayload: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val req = buildRequest(endpoint, "POST", jsonPayload)
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                if (resp.isSuccessful) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Supabase POST error ${resp.code}: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun patch(table: String, queryParam: String, jsonPayload: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val endpoint = "/rest/v1/$table?$queryParam"
            val headers = mapOf("Prefer" to "return=representation")
            val req = buildRequest(endpoint, "PATCH", jsonPayload, headers)
            httpClient.newCall(req).execute().use { resp ->
                val body = resp.body?.string() ?: ""
                if (resp.isSuccessful) {
                    Result.success(body)
                } else {
                    Result.failure(Exception("Supabase PATCH error ${resp.code}: $body"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun delete(table: String, queryParam: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val endpoint = "/rest/v1/$table?$queryParam"
            val req = buildRequest(endpoint, "DELETE")
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful) {
                    Result.success(true)
                } else {
                    Result.failure(Exception("Supabase DELETE error ${resp.code}"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // KV Document synchronization
    suspend fun saveKv(key: String, jsonString: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = JSONObject().apply {
                put("key", key)
                put("value", try {
                    if (jsonString.trim().startsWith("[")) JSONArray(jsonString) else JSONObject(jsonString)
                } catch (_: Exception) {
                    jsonString
                })
            }
            val res = upsert("app_sync_data", payload.toString())
            if (res.isSuccess) Result.success(Unit) else Result.failure(res.exceptionOrNull() ?: Exception("KV save failed"))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getKv(key: String): String? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "/rest/v1/app_sync_data?key=eq.$key&select=value"
            val res = get(endpoint)
            if (res.isSuccess) {
                val array = JSONArray(res.getOrNull() ?: "[]")
                if (array.length() > 0) {
                    val obj = array.getJSONObject(0)
                    return@withContext obj.opt("value")?.toString()
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun testConnection(): Pair<Boolean, String> = withContext(Dispatchers.IO) {
        try {
            val baseUrl = getBaseUrl()
            if (baseUrl.isEmpty() || !baseUrl.contains("supabase.co")) {
                return@withContext false to "Invalid Supabase Project URL"
            }
            // Check health or auth settings endpoint
            val endpoint = "/auth/v1/settings"
            val req = buildRequest(endpoint, "GET")
            httpClient.newCall(req).execute().use { resp ->
                if (resp.isSuccessful || resp.code == 200 || resp.code == 401 || resp.code == 400) {
                    return@withContext true to "Connected to Supabase ($baseUrl)"
                } else {
                    return@withContext false to "HTTP ${resp.code} from Supabase"
                }
            }
        } catch (e: Exception) {
            return@withContext false to (e.localizedMessage ?: "Connection failed")
        }
    }
}
