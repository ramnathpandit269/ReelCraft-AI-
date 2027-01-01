package com.example.model

enum class LanguageCode(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val isRtl: Boolean = false,
) {
    HI("hi", "हिन्दी", "Hindi", false),
    EN("en", "English", "English", false),
    UR("ur", "اردو", "Urdu", true),
    BN("bn", "বাংলা", "Bengali", false),
    TE("te", "తెలుగు", "Telugu", false),
    MR("mr", "मराठी", "Marathi", false),
    TA("ta", "தமிழ்", "Tamil", false),
    GU("gu", "ગુજરાતી", "Gujarati", false),
    KN("kn", "ಕನ್ನಡ", "Kannada", false),
    ML("ml", "മലയാളം", "Malayalam", false),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi", false),
    OR("or", "ଓଡ଼ିଆ", "Odia", false);

    companion object {
        fun fromCode(raw: String?): LanguageCode =
            entries.firstOrNull { it.code == raw } ?: HI
    }
}

enum class AppTab {
    HOME,
    CREATE,
    REELS,
    ACCOUNT,
}

enum class CategoryId(val wireId: String, val labelKey: String) {
    BUSINESS("business", "home.cat_business"),
    CREATOR("creator", "home.cat_creator"),
    REELS_VFX("reels-vfx", "home.cat_reels_vfx"),
    NATURE("nature", "home.cat_nature"),
    GADGET("gadget", "home.cat_gadget"),
    MUSIC("music", "home.cat_music"),
    COACHING("coaching", "home.cat_coaching"),
}

enum class PosterStyle {
    TERRACOTTA_CUT,
    SLATE_GRID,
    CHARCOAL_LEDGER,
    ESPRESSO_FOCUS,
    FOREST_CALM,
    OCHRE_VINYL,
    DEEP_TEAL,
    WARM_BRICK,
}

data class CategoryMeta(
    val id: CategoryId,
    val labelKey: String,
)

data class TemplateItem(
    val id: String,
    val title: Map<LanguageCode, String>,
    val subtitle: Map<LanguageCode, String>,
    val category: CategoryId,
    val durationSec: Int,
    val slotCount: Int,
    val bpm: Int,
    val audioSearchKeyword: String,
    val priceCredits: Int,
    val isFreeStarter: Boolean = false,
    val isWatermarkFree: Boolean = true,
    val posterStyle: PosterStyle = PosterStyle.TERRACOTTA_CUT,
    val posterTag: String = "",
    val previewUrl: String? = null,
    val thumbnailUrl: String? = null,
) {
    fun localizedTitle(lang: LanguageCode): String =
        title[lang]?.takeIf { it.isNotBlank() }
            ?: title[LanguageCode.HI]?.takeIf { it.isNotBlank() }
            ?: title[LanguageCode.EN]?.takeIf { it.isNotBlank() }
            ?: title.values.firstOrNull { it.isNotBlank() }.orEmpty()

    fun localizedSubtitle(lang: LanguageCode): String =
        subtitle[lang]?.takeIf { it.isNotBlank() }
            ?: subtitle[LanguageCode.HI]?.takeIf { it.isNotBlank() }
            ?: subtitle[LanguageCode.EN]?.takeIf { it.isNotBlank() }
            ?: subtitle.values.firstOrNull { it.isNotBlank() }.orEmpty()
}

enum class ReelStatus {
    DRAFT,
    RENDERING,
    READY,
}

data class ReelDraft(
    val id: String,
    val templateId: String,
    val title: Map<LanguageCode, String>,
    val status: ReelStatus,
    val durationSec: Int,
    val priceCredits: Int,
    val createdAt: String,
    val posterStyle: PosterStyle = PosterStyle.TERRACOTTA_CUT,
    val audioSearchKeyword: String = "",
    val scriptText: String = "",
    val videoLanguage: VideoLanguage = VideoLanguage.HINGLISH,
    val voiceStyle: VoiceStyle = VoiceStyle.FEMALE,
    val captionStyle: CaptionStyle = CaptionStyle.BOLD_POP,
    val aspectRatio: AspectRatioOption = AspectRatioOption.REELS_9_16,
    val brandKitEnabled: Boolean = false,
    val videoUrl: String? = null,
    val thumbnailUrl: String? = null,
    val localUri: String? = null,
) {
    fun localizedTitle(lang: LanguageCode): String =
        title[lang]?.takeIf { it.isNotBlank() }
            ?: title[LanguageCode.HI]?.takeIf { it.isNotBlank() }
            ?: title[LanguageCode.EN]?.takeIf { it.isNotBlank() }
            ?: title.values.firstOrNull { it.isNotBlank() }.orEmpty()
}

data class UserProfile(
    val id: String,
    val displayName: String,
    val email: String,
    val avatarUrl: String? = null,
)

data class UserWallet(
    val balanceInr: Int = 0,
    val currencyCode: String = "INR",
    val freeExportsLeft: Int = 0,
    val totalCreated: Int = 0,
)

data class WalletTransaction(
    val id: String,
    val label: Map<LanguageCode, String>,
    val amountInr: Int,
    val isCredit: Boolean,
    val date: String,
) {
    fun localizedLabel(lang: LanguageCode): String =
        label[lang]?.takeIf { it.isNotBlank() }
            ?: label[LanguageCode.HI]?.takeIf { it.isNotBlank() }
            ?: label[LanguageCode.EN]?.takeIf { it.isNotBlank() }
            ?: label.values.firstOrNull { it.isNotBlank() }.orEmpty()
}

enum class ExportAudioMode {
    FREE_BEAT,
    SFX_VOICE_ONLY,
}

enum class ReportReason(val labelKey: String) {
    WRONG_OUTPUT("account.report_reason_wrong"),
    COPYRIGHT("account.report_reason_copyright"),
    HARMFUL("account.report_reason_harmful"),
}
