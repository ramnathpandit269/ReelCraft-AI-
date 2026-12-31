package com.example.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.LayoutDirection
import com.example.model.LanguageCode

private const val PREFS_NAME = "reelcraft_prefs"
private const val KEY_LANG = "selected_language"

@Stable
class LanguageState(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var lang: LanguageCode by mutableStateOf(
        LanguageCode.fromCode(prefs.getString(KEY_LANG, LanguageCode.HI.code)),
    )
        private set

    val isRtl: Boolean
        get() = lang.isRtl

    val layoutDirection: LayoutDirection
        get() = if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    fun setLanguage(next: LanguageCode) {
        lang = next
        prefs.edit().putString(KEY_LANG, next.code).apply()
    }

    fun t(key: String): String = Strings.get(lang, key)
}

val LocalLanguageState = compositionLocalOf<LanguageState> {
    error("LocalLanguageState not provided")
}

@Composable
fun rememberLanguageState(): LanguageState {
    val context = LocalContext.current.applicationContext
    return remember(context) { LanguageState(context) }
}
