package com.example.model

import android.content.Context
import android.content.SharedPreferences

/**
 * Saved Brand Kit stored locally in SharedPreferences so shopkeepers/coaches
 * can auto-stamp their name, phone, city/address, and optional logo across reels.
 */
data class BrandKit(
    val businessName: String = "",
    val phoneWhatsApp: String = "",
    val cityOrAddress: String = "",
    val logoUri: String? = null,
) {
    val hasContent: Boolean
        get() = businessName.isNotBlank() || phoneWhatsApp.isNotBlank() || cityOrAddress.isNotBlank() || !logoUri.isNullOrBlank()
}

class BrandKitStore(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): BrandKit = BrandKit(
        businessName = prefs.getString(KEY_BUSINESS, "").orEmpty(),
        phoneWhatsApp = prefs.getString(KEY_PHONE, "").orEmpty(),
        cityOrAddress = prefs.getString(KEY_CITY, "").orEmpty(),
        logoUri = prefs.getString(KEY_LOGO, null)?.takeIf { it.isNotBlank() },
    )

    fun save(kit: BrandKit) {
        prefs.edit()
            .putString(KEY_BUSINESS, kit.businessName.trim())
            .putString(KEY_PHONE, kit.phoneWhatsApp.trim())
            .putString(KEY_CITY, kit.cityOrAddress.trim())
            .putString(KEY_LOGO, kit.logoUri.orEmpty())
            .apply()
    }

    fun clear() {
        prefs.edit()
            .remove(KEY_BUSINESS)
            .remove(KEY_PHONE)
            .remove(KEY_CITY)
            .remove(KEY_LOGO)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "reelcraft_prefs"
        const val KEY_BUSINESS = "brand_business_name"
        const val KEY_PHONE = "brand_phone"
        const val KEY_CITY = "brand_city"
        const val KEY_LOGO = "brand_logo_uri"
    }
}
