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
    val posterStyle: PosterStyle,
    val posterTag: String,
) {
    fun localizedTitle(lang: LanguageCode): String =
        title[lang] ?: title[LanguageCode.EN].orEmpty()

    fun localizedSubtitle(lang: LanguageCode): String =
        subtitle[lang] ?: subtitle[LanguageCode.EN].orEmpty()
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
    val posterStyle: PosterStyle,
    val audioSearchKeyword: String = "upbeat desi commercial clap beat",
    val scriptText: String = "",
    val videoLanguage: VideoLanguage = VideoLanguage.HINGLISH,
    val voiceStyle: VoiceStyle = VoiceStyle.FEMALE,
    val captionStyle: CaptionStyle = CaptionStyle.BOLD_POP,
    val aspectRatio: AspectRatioOption = AspectRatioOption.REELS_9_16,
    val brandKitEnabled: Boolean = false,
) {
    fun localizedTitle(lang: LanguageCode): String =
        title[lang] ?: title[LanguageCode.EN].orEmpty()
}

data class UserWallet(
    val balanceCredits: Int,
    val currencyCode: String,
    val freeExportsLeft: Int,
    val totalCreated: Int,
)

data class WalletTransaction(
    val id: String,
    val label: Map<LanguageCode, String>,
    val amountInr: Int,
    val isCredit: Boolean,
    val date: String,
) {
    fun localizedLabel(lang: LanguageCode): String =
        label[lang] ?: label[LanguageCode.EN].orEmpty()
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
