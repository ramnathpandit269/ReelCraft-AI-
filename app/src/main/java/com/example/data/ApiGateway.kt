package com.example.data

import com.example.BuildConfig
import com.example.model.CategoryId
import com.example.model.CategoryMeta
import com.example.model.LanguageCode
import com.example.model.PosterStyle
import com.example.model.ReelDraft
import com.example.model.ReelDraftState
import com.example.model.ReelStatus
import com.example.model.RenderJobResult
import com.example.model.RenderStage
import com.example.model.TemplateItem
import com.example.model.UserProfile
import com.example.model.UserWallet
import com.example.model.WalletTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Live Supabase REST & Auth gateway adapter.
 * Uses ONLY the public Supabase Project URL and public Anon Key via BuildConfig.
 * Never store service_role keys, AI keys, or R2 secrets in the client app.
 */
object ApiGateway {
    val supabaseUrl: String
        get() = BuildConfig.SUPABASE_URL.trim().trimEnd('/')

    val supabaseAnonKey: String
        get() = BuildConfig.SUPABASE_ANON_KEY.trim()

    val isConfigured: Boolean
        get() = (supabaseUrl.startsWith("https://") || supabaseUrl.startsWith("http://")) &&
            supabaseAnonKey.isNotBlank()

    @Volatile
    private var accessToken: String? = null

    @Volatile
    var currentUserId: String? = null
        private set

    val isAuthenticated: Boolean
        get() = !accessToken.isNullOrBlank() && !currentUserId.isNullOrBlank()

    fun clearSession() {
        accessToken = null
        currentUserId = null
    }

    fun getCategories(): Result<List<CategoryMeta>> {
        return Result.success(
            CategoryId.entries.map { CategoryMeta(it, it.labelKey) },
        )
    }

    suspend fun getTemplates(category: CategoryId? = null): Result<List<TemplateItem>> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.success(emptyList())
            val catFilter = if (category != null) {
                "&category=eq.${URLEncoder.encode(category.wireId, "UTF-8")}"
            } else {
                ""
            }
            val primary = httpRequest(
                method = "GET",
                path = "/rest/v1/templates?select=*&is_active=eq.true$catFilter&order=created_at.desc",
            )
            val response = if (primary.code == 400) {
                httpRequest(
                    method = "GET",
                    path = "/rest/v1/templates?select=*$catFilter&order=created_at.desc",
                )
            } else {
                primary
            }
            if (response.code !in 200..299) {
                return@withContext Result.failure(
                    IllegalStateException("Templates request failed (HTTP ${response.code})"),
                )
            }
            runCatching {
                val arr = JSONArray(response.body.ifBlank { "[]" })
                buildList {
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        parseTemplate(obj)?.let { add(it) }
                    }
                }
            }
        }

    suspend fun getUserProfile(): Result<UserProfile?> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (!isConfigured || uid.isNullOrBlank()) return@withContext Result.success(null)
        val encoded = URLEncoder.encode(uid, "UTF-8")
        val response = httpRequest(
            method = "GET",
            path = "/rest/v1/user_profiles?select=*&id=eq.$encoded&limit=1",
        )
        if (response.code !in 200..299) {
            return@withContext Result.success(null)
        }
        runCatching {
            val arr = JSONArray(response.body.ifBlank { "[]" })
            val obj = arr.optJSONObject(0) ?: return@runCatching null
            UserProfile(
                id = obj.optString("id", uid),
                displayName = obj.optString("display_name")
                    .ifBlank { obj.optString("full_name") },
                email = obj.optString("email"),
                avatarUrl = obj.optString("avatar_url").takeIf { it.isNotBlank() && it != "null" },
            )
        }
    }

    suspend fun getWallet(): Result<UserWallet> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (!isConfigured || uid.isNullOrBlank()) {
            return@withContext Result.success(UserWallet(balanceInr = 0))
        }
        val encoded = URLEncoder.encode(uid, "UTF-8")
        val response = httpRequest(
            method = "GET",
            path = "/rest/v1/wallets?select=*&user_id=eq.$encoded&limit=1",
        )
        if (response.code !in 200..299) {
            return@withContext Result.success(UserWallet(balanceInr = 0))
        }
        runCatching {
            val arr = JSONArray(response.body.ifBlank { "[]" })
            val obj = arr.optJSONObject(0) ?: return@runCatching UserWallet(balanceInr = 0)
            val balance = when {
                obj.has("balance_inr") && !obj.isNull("balance_inr") -> obj.optInt("balance_inr", 0)
                obj.has("balance") && !obj.isNull("balance") -> obj.optInt("balance", 0)
                else -> 0
            }
            UserWallet(
                balanceInr = balance.coerceAtLeast(0),
                currencyCode = obj.optString("currency", "INR").ifBlank { "INR" },
                freeExportsLeft = obj.optInt("free_exports_left", 0).coerceAtLeast(0),
                totalCreated = obj.optInt("total_created", 0).coerceAtLeast(0),
            )
        }.recover { UserWallet(balanceInr = 0) }
    }

    suspend fun getUserReels(): Result<List<ReelDraft>> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (!isConfigured || uid.isNullOrBlank()) return@withContext Result.success(emptyList())
        val encoded = URLEncoder.encode(uid, "UTF-8")
        val response = httpRequest(
            method = "GET",
            path = "/rest/v1/reels?select=*&user_id=eq.$encoded&order=created_at.desc",
        )
        if (response.code !in 200..299) {
            return@withContext Result.success(emptyList())
        }
        runCatching {
            val arr = JSONArray(response.body.ifBlank { "[]" })
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parseReel(obj)?.let { add(it) }
                }
            }
        }.recover { emptyList() }
    }

    suspend fun getTransactions(): Result<List<WalletTransaction>> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (!isConfigured || uid.isNullOrBlank()) return@withContext Result.success(emptyList())
        val encoded = URLEncoder.encode(uid, "UTF-8")
        val response = httpRequest(
            method = "GET",
            path = "/rest/v1/wallet_transactions?select=*&user_id=eq.$encoded&order=created_at.desc",
        )
        if (response.code !in 200..299) {
            return@withContext Result.success(emptyList())
        }
        runCatching {
            val arr = JSONArray(response.body.ifBlank { "[]" })
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    parseTransaction(obj)?.let { add(it) }
                }
            }
        }.recover { emptyList() }
    }

    suspend fun submitRenderJob(
        draft: ReelDraftState,
        onStageChanged: suspend (RenderStage) -> Unit = {},
    ): Result<RenderJobResult> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (!isConfigured || uid.isNullOrBlank()) {
            return@withContext Result.failure(
                IllegalStateException("SUPABASE_NOT_CONFIGURED"),
            )
        }
        val tpl = draft.selectedTemplate
        onStageChanged(RenderStage.PREPARING_SLOTS)
        val payload = JSONObject().apply {
            put("user_id", uid)
            put("template_id", tpl.id)
            put("title", tpl.localizedTitle(LanguageCode.HI).ifBlank { tpl.localizedTitle(LanguageCode.EN) })
            put("status", "rendering")
            put("duration_sec", tpl.durationSec)
            put("price_inr", draft.estimatedCostInr)
            put("script_text", draft.scriptText)
            put("video_language", draft.videoLanguage.code)
            put("voice_style", draft.voiceStyle.id)
            put("caption_style", draft.captionStyle.id)
            put("aspect_ratio", draft.aspectRatio.id)
            put("brand_kit_enabled", draft.brandKitEnabled)
            put("audio_search_keyword", tpl.audioSearchKeyword)
        }
        val response = httpRequest(
            method = "POST",
            path = "/rest/v1/reels",
            body = payload.toString(),
            preferReturnRepresentation = true,
        )
        if (response.code !in 200..299) {
            return@withContext Result.failure(
                IllegalStateException("Render submission failed (HTTP ${response.code})"),
            )
        }
        onStageChanged(RenderStage.APPLYING_CAPTIONS)
        val arr = runCatching { JSONArray(response.body) }.getOrNull()
        val created = arr?.optJSONObject(0)?.let { parseReel(it) }
            ?: return@withContext Result.failure(IllegalStateException("Empty render response"))
        onStageChanged(RenderStage.READY)
        Result.success(
            RenderJobResult(
                jobId = created.id,
                draft = created,
                stage = RenderStage.READY,
                costInr = created.priceCredits,
            ),
        )
    }

    suspend fun deleteReel(reelId: String): Result<Boolean> = withContext(Dispatchers.IO) {
        if (!isConfigured || !isAuthenticated) return@withContext Result.success(true)
        val encoded = URLEncoder.encode(reelId, "UTF-8")
        val response = httpRequest(
            method = "DELETE",
            path = "/rest/v1/reels?id=eq.$encoded",
        )
        Result.success(response.code in 200..299)
    }

    suspend fun submitAiReport(reason: String, reelId: String?): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
            if (reason.isBlank()) return@withContext Result.failure(IllegalArgumentException("Empty reason"))
            val payload = JSONObject().apply {
                put("reason", reason)
                if (!reelId.isNullOrBlank()) put("reel_id", reelId)
                if (!currentUserId.isNullOrBlank()) put("user_id", currentUserId)
            }
            val response = httpRequest(
                method = "POST",
                path = "/rest/v1/content_reports",
                body = payload.toString(),
            )
            if (response.code in 200..299) {
                Result.success(true)
            } else {
                Result.failure(IllegalStateException("Report failed (HTTP ${response.code})"))
            }
        }

    suspend fun deleteAccountData(): Result<Boolean> = withContext(Dispatchers.IO) {
        val uid = currentUserId
        if (isConfigured && !uid.isNullOrBlank()) {
            val encoded = URLEncoder.encode(uid, "UTF-8")
            httpRequest(method = "DELETE", path = "/rest/v1/reels?user_id=eq.$encoded")
            httpRequest(method = "DELETE", path = "/rest/v1/user_profiles?id=eq.$encoded")
        }
        clearSession()
        Result.success(true)
    }

    suspend fun signInWithEmail(email: String, password: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
            }
            val response = httpRequest(
                method = "POST",
                path = "/auth/v1/token?grant_type=password",
                body = payload.toString(),
                authOverride = supabaseAnonKey,
            )
            parseAuthSession(response)
        }

    suspend fun signUpWithEmail(fullName: String, email: String, password: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
            val payload = JSONObject().apply {
                put("email", email.trim())
                put("password", password)
                if (fullName.isNotBlank()) {
                    put("data", JSONObject().apply { put("full_name", fullName.trim()) })
                }
            }
            val response = httpRequest(
                method = "POST",
                path = "/auth/v1/signup",
                body = payload.toString(),
                authOverride = supabaseAnonKey,
            )
            parseAuthSession(response)
        }

    suspend fun signInWithGoogleIdToken(idToken: String): Result<Boolean> =
        withContext(Dispatchers.IO) {
            if (!isConfigured) return@withContext Result.failure(IllegalStateException("SUPABASE_NOT_CONFIGURED"))
            val payload = JSONObject().apply {
                put("provider", "google")
                put("id_token", idToken)
            }
            val response = httpRequest(
                method = "POST",
                path = "/auth/v1/token?grant_type=id_token",
                body = payload.toString(),
                authOverride = supabaseAnonKey,
            )
            parseAuthSession(response)
        }

    private fun parseAuthSession(response: HttpResponse): Result<Boolean> {
        if (response.code !in 200..299) {
            return Result.failure(IllegalStateException("Auth failed (HTTP ${response.code})"))
        }
        return runCatching {
            val obj = JSONObject(response.body)
            val token = obj.optString("access_token")
            val userObj = obj.optJSONObject("user")
            val uid = userObj?.optString("id").orEmpty()
            if (token.isBlank() || uid.isBlank()) {
                return@runCatching false
            }
            accessToken = token
            currentUserId = uid
            true
        }
    }

    private fun parseTemplate(obj: JSONObject): TemplateItem? {
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val titleDefault = obj.optString("title").ifBlank { obj.optString("name") }
        val titleHi = obj.optString("title_hi").ifBlank { titleDefault }
        val subtitleDefault = obj.optString("subtitle").ifBlank { obj.optString("description") }
        val subtitleHi = obj.optString("subtitle_hi").ifBlank { subtitleDefault }
        val rawCategory = obj.optString("category").lowercase()
        val category = CategoryId.entries.firstOrNull {
            it.wireId == rawCategory || it.name.lowercase() == rawCategory
        } ?: CategoryId.BUSINESS
        val price = when {
            obj.has("price_inr") && !obj.isNull("price_inr") -> obj.optInt("price_inr", 0)
            obj.has("price_credits") && !obj.isNull("price_credits") -> obj.optInt("price_credits", 0)
            obj.has("price") && !obj.isNull("price") -> obj.optInt("price", 0)
            else -> 0
        }.coerceAtLeast(0)
        val isFree = obj.optBoolean("is_free", price == 0) || obj.optBoolean("is_free_starter", false)
        val previewUrl = obj.optString("preview_url")
            .takeIf { it.isNotBlank() && it != "null" && (it.startsWith("https://") || it.startsWith("http://")) }
        val thumbnailUrl = obj.optString("thumbnail_url")
            .takeIf { it.isNotBlank() && it != "null" && (it.startsWith("https://") || it.startsWith("http://")) }
        val titleMap = buildMap {
            if (titleHi.isNotBlank()) put(LanguageCode.HI, titleHi)
            if (titleDefault.isNotBlank()) put(LanguageCode.EN, titleDefault)
        }
        val subtitleMap = buildMap {
            if (subtitleHi.isNotBlank()) put(LanguageCode.HI, subtitleHi)
            if (subtitleDefault.isNotBlank()) put(LanguageCode.EN, subtitleDefault)
        }
        return TemplateItem(
            id = id,
            title = titleMap,
            subtitle = subtitleMap,
            category = category,
            durationSec = obj.optInt("duration_sec", 15).coerceAtLeast(5),
            slotCount = obj.optInt("slot_count", 4).coerceAtLeast(1),
            bpm = obj.optInt("bpm", 120).coerceAtLeast(60),
            audioSearchKeyword = obj.optString("audio_search_keyword"),
            priceCredits = price,
            isFreeStarter = isFree,
            isWatermarkFree = obj.optBoolean("is_watermark_free", true),
            posterStyle = PosterStyle.entries[kotlin.math.abs(id.hashCode()) % PosterStyle.entries.size],
            posterTag = obj.optString("tag"),
            previewUrl = previewUrl,
            thumbnailUrl = thumbnailUrl,
        )
    }

    private fun parseReel(obj: JSONObject): ReelDraft? {
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val rawTitle = obj.optString("title").ifBlank { obj.optString("template_title") }
        val status = when (obj.optString("status").lowercase()) {
            "ready", "completed", "done" -> ReelStatus.READY
            "rendering", "processing", "queued" -> ReelStatus.RENDERING
            else -> ReelStatus.DRAFT
        }
        val createdRaw = obj.optString("created_at")
        val createdDate = if (createdRaw.length >= 10) createdRaw.substring(0, 10) else createdRaw
        val videoUrl = obj.optString("video_url")
            .ifBlank { obj.optString("output_url") }
            .takeIf { it.isNotBlank() && it != "null" && (it.startsWith("https://") || it.startsWith("http://")) }
        val thumbnailUrl = obj.optString("thumbnail_url")
            .takeIf { it.isNotBlank() && it != "null" && (it.startsWith("https://") || it.startsWith("http://")) }
        return ReelDraft(
            id = id,
            templateId = obj.optString("template_id"),
            title = mapOf(LanguageCode.HI to rawTitle, LanguageCode.EN to rawTitle),
            status = status,
            durationSec = obj.optInt("duration_sec", 15).coerceAtLeast(1),
            priceCredits = when {
                obj.has("price_inr") && !obj.isNull("price_inr") -> obj.optInt("price_inr", 0)
                else -> obj.optInt("price_credits", 0)
            }.coerceAtLeast(0),
            createdAt = createdDate,
            audioSearchKeyword = obj.optString("audio_search_keyword"),
            scriptText = obj.optString("script_text"),
            videoUrl = videoUrl,
            thumbnailUrl = thumbnailUrl,
        )
    }

    private fun parseTransaction(obj: JSONObject): WalletTransaction? {
        val id = obj.optString("id").takeIf { it.isNotBlank() } ?: return null
        val label = obj.optString("label")
            .ifBlank { obj.optString("description") }
            .ifBlank { obj.optString("reason") }
        val amount = obj.optInt("amount_inr", obj.optInt("amount", 0))
        val txType = obj.optString("type").lowercase()
        val isCredit = obj.optBoolean("is_credit", txType == "credit" || txType == "topup" || amount >= 0)
        val createdRaw = obj.optString("created_at")
        val dateStr = if (createdRaw.length >= 10) createdRaw.substring(0, 10) else createdRaw
        return WalletTransaction(
            id = id,
            label = mapOf(LanguageCode.HI to label, LanguageCode.EN to label),
            amountInr = kotlin.math.abs(amount),
            isCredit = isCredit,
            date = dateStr,
        )
    }

    private data class HttpResponse(val code: Int, val body: String)

    private fun httpRequest(
        method: String,
        path: String,
        body: String? = null,
        authOverride: String? = null,
        preferReturnRepresentation: Boolean = false,
    ): HttpResponse {
        val conn = (URL("$supabaseUrl$path").openConnection() as HttpURLConnection)
        return try {
            conn.requestMethod = method
            conn.connectTimeout = 8000
            conn.readTimeout = 10000
            conn.setRequestProperty("apikey", supabaseAnonKey)
            val bearer = authOverride ?: accessToken ?: supabaseAnonKey
            conn.setRequestProperty("Authorization", "Bearer $bearer")
            conn.setRequestProperty("Accept", "application/json")
            if (preferReturnRepresentation) {
                conn.setRequestProperty("Prefer", "return=representation")
            }
            if (body != null) {
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.let { BufferedReader(InputStreamReader(it)).use(BufferedReader::readText) }.orEmpty()
            HttpResponse(code, text)
        } catch (_: Exception) {
            HttpResponse(0, "")
        } finally {
            conn.disconnect()
        }
    }
}
