package app.lotayadinga.coupon

import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.net.URI
import java.util.concurrent.TimeUnit

class LotayaGiftSdk(config: LotayaGiftSdkConfig) {
    private val appKey = config.appKey.trim()
    private val packageName = config.packageName?.trim()?.takeIf { it.isNotEmpty() }
    private val baseUrl = normalizeBaseUrl(config.baseUrl)

    private val client = OkHttpClient.Builder()
        .connectTimeout(config.timeoutMs, TimeUnit.MILLISECONDS)
        .readTimeout(config.timeoutMs, TimeUnit.MILLISECONDS)
        .writeTimeout(config.timeoutMs, TimeUnit.MILLISECONDS)
        .build()

    init {
        require(appKey.isNotEmpty()) { "LotayaGiftSdk: appKey is required" }
        require(config.timeoutMs > 0) { "LotayaGiftSdk: timeoutMs must be positive" }
    }

    fun generateCode(
        params: GenerateGiftCodeParams = GenerateGiftCodeParams(),
        callback: (GenerateGiftCodeResponse) -> Unit,
    ) {
        val json = JSONObject().apply {
            put("source_user_id", params.sourceUserId)
            put("source_device_id", params.sourceDeviceId)
            put("source_email", params.sourceEmail)
        }

        val body = json.toString()
            .toRequestBody("application/json; charset=utf-8".toMediaType())

        val builder = Request.Builder()
            .url("$baseUrl/sdk/v1/gift-code/generate")
            .post(body)
            .addHeader("Accept", "application/json")
            .addHeader("Content-Type", "application/json")
            .addHeader("X-App-Key", appKey)

        if (packageName != null) {
            builder.addHeader("X-Package-Name", packageName)
        }

        client.newCall(builder.build()).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                callback(GenerateGiftCodeResponse.Error(e.message ?: "Network error"))
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    val responseBody = it.body?.string().orEmpty()
                    callback(parseResponse(responseBody, it.code))
                }
            }
        })
    }

    private fun parseResponse(responseBody: String, statusCode: Int): GenerateGiftCodeResponse {
        val json = runCatching { JSONObject(responseBody) }.getOrNull()
            ?: return GenerateGiftCodeResponse.Error("Invalid server response")

        return when (json.optBoolean("status", false)) {
            true -> GenerateGiftCodeResponse.Success(
                existing = json.optBoolean("existing"),
                code = json.optString("code"),
                rewardPoints = json.optInt("reward_points"),
                expiresAt = json.optString("expires_at").takeIf { it.isNotEmpty() && it != "null" },
                sourceApp = SourceApp(
                    id = json.optJSONObject("source_app")?.optInt("id") ?: 0,
                    name = json.optJSONObject("source_app")?.optString("name").orEmpty(),
                ),
                redeemMessage = json.optString("redeem_message"),
            )
            false -> GenerateGiftCodeResponse.Error(
                message = json.optString("message").ifBlank { "HTTP $statusCode" },
            )
        }
    }

    private fun normalizeBaseUrl(value: String): String {
        val normalized = value.trim().trimEnd('/')
        val uri = runCatching { URI(normalized) }.getOrNull()
            ?: throw IllegalArgumentException("LotayaGiftSdk: baseUrl must be a valid URL")

        val isLocalhost = uri.host in setOf("localhost", "127.0.0.1", "::1")
        require(uri.scheme == "https" || (uri.scheme == "http" && isLocalhost)) {
            "LotayaGiftSdk: baseUrl must use HTTPS, except for localhost testing"
        }

        return normalized
    }
}
