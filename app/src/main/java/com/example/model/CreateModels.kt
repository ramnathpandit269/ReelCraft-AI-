package com.example.model

import android.graphics.Bitmap
import android.net.Uri
import kotlin.math.roundToInt

enum class CreateMode(val id: String, val labelKey: String, val descKey: String) {
    PHOTOS("photos", "create.mode_photos", "create.mode_photos_desc"),
    VIDEO_CLIPS("video_clips", "create.mode_clips", "create.mode_clips_desc"),
    RECORD("record", "create.mode_record", "create.mode_record_desc"),
    SCRIPT("script", "create.mode_script", "create.mode_script_desc"),
}

/**
 * Separate Video Output Language (independent from App UI Language).
 * Includes all 12 Indian app languages plus Hinglish (Roman Hindi) and Bhojpuri.
 */
enum class VideoLanguage(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
) {
    HINGLISH("hinglish", "Hinglish", "Roman Hindi"),
    HI("hi", "हिन्दी", "Hindi"),
    BHOJPURI("bhojpuri", "भोजपुरी", "Bhojpuri"),
    EN("en", "English", "English"),
    UR("ur", "اردو", "Urdu"),
    BN("bn", "বাংলা", "Bengali"),
    TE("te", "తెలుగు", "Telugu"),
    MR("mr", "मराठी", "Marathi"),
    TA("ta", "தமிழ்", "Tamil"),
    GU("gu", "ગુજરાતી", "Gujarati"),
    KN("kn", "ಕನ್ನಡ", "Kannada"),
    ML("ml", "മലയാളം", "Malayalam"),
    PA("pa", "ਪੰਜਾਬੀ", "Punjabi"),
    OR("or", "ଓଡ଼ିଆ", "Odia"),
}

enum class AspectRatioOption(val id: String, val ratioLabel: String, val labelKey: String) {
    REELS_9_16("9_16", "9:16", "create.aspect_9_16"),
    POST_4_5("4_5", "4:5", "create.aspect_4_5"),
    STATUS_1_1("1_1", "1:1", "create.aspect_1_1"),
}

enum class VoiceStyle(val id: String, val labelKey: String) {
    MALE("male", "create.voice_male"),
    FEMALE("female", "create.voice_female"),
    ENERGETIC("energetic", "create.voice_energetic"),
    CALM("calm", "create.voice_calm"),
}

enum class CaptionStyle(val id: String, val labelKey: String) {
    BOLD_POP("bold_pop", "create.caption_bold_pop"),
    CLEAN_WHITE("clean_white", "create.caption_clean_white"),
    HIGHLIGHT_BOX("highlight_box", "create.caption_highlight_box"),
}

enum class CallToActionOption(val id: String, val labelKey: String) {
    CALL_NOW("call", "create.cta_call_now"),
    VISIT_TODAY("visit", "create.cta_visit_today"),
    DM_WHATSAPP("dm", "create.cta_dm_whatsapp"),
}

data class SlotMediaItem(
    val slotIndex: Int,
    val label: String,
    val startSec: Int,
    val endSec: Int,
    val targetSec: Int,
    val uri: Uri? = null,
    val isVideo: Boolean = false,
    val bitmapThumb: Bitmap? = null,
    val removeBgEnabled: Boolean = false,
)

enum class RenderStage(val labelKey: String) {
    PREPARING_SLOTS("create.render_preparing"),
    APPLYING_CAPTIONS("create.render_captions"),
    READY("create.render_ready"),
}

data class RenderJobResult(
    val jobId: String,
    val draft: ReelDraft,
    val stage: RenderStage,
    val costInr: Int,
)

data class ReelDraftState(
    val selectedTemplate: TemplateItem,
    val mode: CreateMode = CreateMode.PHOTOS,
    val slots: List<SlotMediaItem> = buildSlotsForTemplate(selectedTemplate),
    val scriptText: String = "",
    val estimatedCostInr: Int = if (selectedTemplate.isFreeStarter) 0 else selectedTemplate.priceCredits,
    val isConfirmed: Boolean = false,
    val videoLanguage: VideoLanguage = VideoLanguage.HINGLISH,
    val voiceStyle: VoiceStyle = VoiceStyle.FEMALE,
    val captionStyle: CaptionStyle = CaptionStyle.BOLD_POP,
    val aspectRatio: AspectRatioOption = AspectRatioOption.REELS_9_16,
    val brandKitEnabled: Boolean = true,
    val offerShopName: String = "",
    val offerPriceText: String = "",
    val offerCta: CallToActionOption = CallToActionOption.CALL_NOW,
)

fun generateOfferScript(
    shopName: String,
    offerPrice: String,
    cta: CallToActionOption,
    videoLang: VideoLanguage,
    ctaLocalized: String,
): String {
    val cleanShop = shopName.trim().ifEmpty { "Our Store" }
    val cleanOffer = offerPrice.trim().ifEmpty { "Special Offer" }
    return when (videoLang) {
        VideoLanguage.HINGLISH -> {
            val action = when (cta) {
                CallToActionOption.CALL_NOW -> "Abhi call karein"
                CallToActionOption.VISIT_TODAY -> "Aaj hi visit karein"
                CallToActionOption.DM_WHATSAPP -> "DM ya WhatsApp karein"
            }
            "$cleanShop mein mil raha hai $cleanOffer! Limited time offer — $action!"
        }
        VideoLanguage.HI -> {
            val action = when (cta) {
                CallToActionOption.CALL_NOW -> "अभी कॉल करें"
                CallToActionOption.VISIT_TODAY -> "आज ही पधारें"
                CallToActionOption.DM_WHATSAPP -> "DM या WhatsApp करें"
            }
            "$cleanShop में शानदार ऑफ़र: $cleanOffer! देर न करें, $action।"
        }
        VideoLanguage.BHOJPURI -> {
            val action = when (cta) {
                CallToActionOption.CALL_NOW -> "अबहीं कॉल करीं"
                CallToActionOption.VISIT_TODAY -> "आजे दुकान पर आईं"
                CallToActionOption.DM_WHATSAPP -> "WhatsApp करीं"
            }
            "$cleanShop में धमाका ऑफ़र: $cleanOffer! मौका छूट न जाए, $action।"
        }
        VideoLanguage.UR -> {
            val action = when (cta) {
                CallToActionOption.CALL_NOW -> "ابھی کال کریں"
                CallToActionOption.VISIT_TODAY -> "آج ہی تشریف لائیں"
                CallToActionOption.DM_WHATSAPP -> "WhatsApp یا DM کریں"
            }
            "$cleanShop میں شاندار پیشکش: $cleanOffer! دیر نہ کریں، $action۔"
        }
        else -> "$cleanShop — $cleanOffer! Limited time deal. $ctaLocalized!"
    }
}

fun buildSlotsForTemplate(template: TemplateItem): List<SlotMediaItem> {
    val count = template.slotCount.coerceAtLeast(1)
    val total = template.durationSec.coerceAtLeast(count)
    val step = total.toFloat() / count.toFloat()
    return List(count) { idx ->
        val start = (idx * step).roundToInt()
        val end = if (idx == count - 1) total else ((idx + 1) * step).roundToInt().coerceAtLeast(start + 1)
        SlotMediaItem(
            slotIndex = idx,
            label = "${idx + 1}",
            startSec = start,
            endSec = end,
            targetSec = (end - start).coerceAtLeast(1),
        )
    }
}

fun isScriptSuspicious(raw: String): Boolean {
    val text = raw.trim()
    if (text.length < 8) return true

    // Flag repeated identical characters like "aaaaaa" or "kkkkkk"
    var streak = 1
    for (i in 1 until text.length) {
        if (text[i] == text[i - 1] && !text[i].isWhitespace()) {
            streak++
            if (streak >= 5) return true
        } else {
            streak = 1
        }
    }

    // Flag long Latin-only gibberish with no vowels and no spaces (e.g. "bcdfghjklmnp")
    val isPureAsciiLetters = text.all { it in 'a'..'z' || it in 'A'..'Z' }
    if (isPureAsciiLetters && text.length >= 8) {
        val hasVowel = text.any { it.lowercaseChar() in "aeiouy" }
        if (!hasVowel) return true
    }

    return false
}
