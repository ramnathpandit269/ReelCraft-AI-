package com.example.data

import com.example.model.CategoryId
import com.example.model.CategoryMeta
import com.example.model.ReelDraft
import com.example.model.ReelDraftState
import com.example.model.ReelStatus
import com.example.model.RenderJobResult
import com.example.model.RenderStage
import com.example.model.TemplateItem
import com.example.model.UserWallet
import kotlinx.coroutines.delay

/**
 * Single backend gateway adapter.
 * Keep all AI keys, R2 secrets, and service_role keys strictly on the backend worker.
 */
object ApiGateway {
    enum class Mode {
        DEMO,
        LIVE,
    }

    val currentMode: Mode = Mode.DEMO

    const val BACKEND_GATEWAY_URL: String = "https://api.reelcraft.example/v1"

    private const val DEMO_LATENCY_MS = 180L

    suspend fun getCategories(): Result<List<CategoryMeta>> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                Result.success(DemoData.categories)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun getTemplates(category: CategoryId? = null): Result<List<TemplateItem>> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                val filtered = if (category == null) {
                    DemoData.templates
                } else {
                    DemoData.templates.filter { it.category == category }
                }
                Result.success(filtered)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun getWallet(): Result<UserWallet> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                Result.success(DemoData.wallet)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun getUserReels(): Result<List<ReelDraft>> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                Result.success(DemoData.reels)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun createDraft(templateId: String): Result<ReelDraft> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                val tpl = DemoData.templates.firstOrNull { it.id == templateId }
                    ?: return Result.failure(NoSuchElementException("Template not found"))
                Result.success(
                    ReelDraft(
                        id = "draft-${System.currentTimeMillis()}",
                        templateId = tpl.id,
                        title = tpl.title,
                        status = ReelStatus.DRAFT,
                        durationSec = tpl.durationSec,
                        priceCredits = tpl.priceCredits,
                        createdAt = "2026-12-30",
                        posterStyle = tpl.posterStyle,
                    ),
                )
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun submitRenderJob(
        draft: ReelDraftState,
        onStageChanged: suspend (RenderStage) -> Unit = {},
    ): Result<RenderJobResult> {
        return when (currentMode) {
            Mode.DEMO -> {
                onStageChanged(RenderStage.PREPARING_SLOTS)
                delay(550L)
                onStageChanged(RenderStage.APPLYING_CAPTIONS)
                delay(550L)
                onStageChanged(RenderStage.READY)
                delay(200L)

                val jobId = "job-${System.currentTimeMillis()}"
                val tpl = draft.selectedTemplate
                val finishedDraft = ReelDraft(
                    id = jobId,
                    templateId = tpl.id,
                    title = tpl.title,
                    status = ReelStatus.READY,
                    durationSec = tpl.durationSec,
                    priceCredits = draft.estimatedCostInr,
                    createdAt = "2026-12-30",
                    posterStyle = tpl.posterStyle,
                    audioSearchKeyword = tpl.audioSearchKeyword,
                    scriptText = draft.scriptText,
                    videoLanguage = draft.videoLanguage,
                    voiceStyle = draft.voiceStyle,
                    captionStyle = draft.captionStyle,
                    aspectRatio = draft.aspectRatio,
                    brandKitEnabled = draft.brandKitEnabled,
                )
                Result.success(
                    RenderJobResult(
                        jobId = jobId,
                        draft = finishedDraft,
                        stage = RenderStage.READY,
                        costInr = draft.estimatedCostInr,
                    ),
                )
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun getTransactions(): Result<List<com.example.model.WalletTransaction>> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                Result.success(DemoData.transactions)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun submitAiReport(reason: String, reelId: String?): Result<Boolean> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(DEMO_LATENCY_MS)
                Result.success(reason.isNotBlank() && reelId != "invalid")
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun deleteAccountData(): Result<Boolean> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(280L)
                Result.success(true)
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }

    suspend fun signInDemo(provider: String): Result<Boolean> {
        return when (currentMode) {
            Mode.DEMO -> {
                delay(650L)
                Result.success(provider.isNotBlank())
            }
            Mode.LIVE -> Result.failure(
                IllegalStateException("LIVE gateway auth not configured yet: $BACKEND_GATEWAY_URL"),
            )
        }
    }
}
