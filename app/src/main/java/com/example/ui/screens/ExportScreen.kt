package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaStoreSaver
import com.example.i18n.LocalLanguageState
import com.example.model.ExportAudioMode
import com.example.model.ReelDraft
import com.example.ui.components.MediaThumbBox
import kotlinx.coroutines.launch
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSuccessBorder
import com.example.ui.theme.StudioSurface

@Composable
fun ExportScreen(
    reel: ReelDraft,
    sgiLabelEnabled: Boolean,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langState = LocalLanguageState.current
    var audioMode by remember(reel.id) { mutableStateOf(ExportAudioMode.FREE_BEAT) }
    var isSavingToPhone by remember(reel.id) { mutableStateOf(false) }
    var savedLocally by remember(reel.id) { mutableStateOf(!reel.localUri.isNullOrBlank()) }

    fun saveToPhoneGallery(silentIfMissing: Boolean = false) {
        val url = reel.videoUrl?.takeIf { it.isNotBlank() }
        if (url == null) {
            if (!silentIfMissing) {
                Toast.makeText(
                    context,
                    langState.t("export.save_unavailable"),
                    Toast.LENGTH_SHORT,
                ).show()
            }
            return
        }
        if (isSavingToPhone) return
        scope.launch {
            isSavingToPhone = true
            MediaStoreSaver.saveVideoUrlToGallery(
                context = context,
                videoUrl = url,
                fileNamePrefix = "reelcraft_${reel.id}",
            ).onSuccess {
                savedLocally = true
                Toast.makeText(
                    context,
                    langState.t("export.saved_toast"),
                    Toast.LENGTH_LONG,
                ).show()
            }.onFailure {
                if (!silentIfMissing) {
                    Toast.makeText(
                        context,
                        langState.t("export.save_unavailable"),
                        Toast.LENGTH_SHORT,
                    ).show()
                }
            }
            isSavingToPhone = false
        }
    }

    LaunchedEffect(reel.id, reel.videoUrl) {
        if (!reel.videoUrl.isNullOrBlank() && !savedLocally) {
            saveToPhoneGallery(silentIfMissing = true)
        }
    }

    val captionText = remember(reel.id, langState.lang) {
        val base = reel.scriptText.trim().ifEmpty { reel.localizedTitle(langState.lang) }
        "$base\n\n#ReelCraft #FacelessReels #ShortsIndia #SmallBusinessIndia"
    }

    fun copyToClipboard(label: String, text: String, toastMessage: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
    }

    fun shareToPlatform(platformTag: String) {
        if (platformTag == "IG" && audioMode == ExportAudioMode.SFX_VOICE_ONLY) {
            copyToClipboard(
                label = "audio_keyword",
                text = reel.audioSearchKeyword,
                toastMessage = langState.t("export.auto_copied_ig"),
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, reel.localizedTitle(langState.lang))
            putExtra(Intent.EXTRA_TEXT, captionText)
        }
        context.startActivity(
            Intent.createChooser(intent, "${langState.t("export.share_to")} $platformTag"),
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Ready Banner
        item(key = "header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSuccessBg,
                border = BorderStroke(1.dp, StudioSuccessBorder),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = StudioSuccess,
                        modifier = Modifier.size(24.dp),
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = langState.t("export.title"),
                            color = StudioSuccess,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = langState.t("export.subtitle"),
                            color = StudioInk,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        }

        // 9:16 Preview Card with optional SGI AI Generated badge
        item(key = "preview") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(modifier = Modifier.width(164.dp)) {
                        MediaThumbBox(
                            imageUrl = reel.thumbnailUrl ?: reel.videoUrl,
                            contentDescription = reel.localizedTitle(langState.lang),
                            cornerRadiusDp = 12,
                            modifier = Modifier
                                .fillMaxWidth()
                                .size(width = 164.dp, height = 290.dp),
                        )
                        if (sgiLabelEnabled) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(StudioInk.copy(alpha = 0.78f))
                                    .padding(horizontal = 7.dp, vertical = 3.dp)
                                    .testTag("export_sgi_badge"),
                            ) {
                                Text(
                                    text = langState.t("export.sgi_badge"),
                                    color = StudioSurface,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }

                    Text(
                        text = reel.localizedTitle(langState.lang),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        item { ExportMetaPill(label = reel.aspectRatio.ratioLabel, isSuccess = false) }
                        item { ExportMetaPill(label = reel.videoLanguage.nativeLabel, isSuccess = false) }
                        item { ExportMetaPill(label = langState.t(reel.voiceStyle.labelKey), isSuccess = false) }
                        item { ExportMetaPill(label = langState.t(reel.captionStyle.labelKey), isSuccess = false) }
                        if (reel.brandKitEnabled) {
                            item { ExportMetaPill(label = langState.t("brand.stamped_badge"), isSuccess = true) }
                        }
                    }
                }
            }
        }

        // Dual Audio Mode Selector
        item(key = "audio_modes") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = langState.t("export.audio_mode_title"),
                        color = StudioInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    AudioModeCard(
                        title = langState.t("export.mode_free_beat"),
                        description = langState.t("export.mode_free_beat_desc"),
                        icon = Icons.Outlined.MusicNote,
                        selected = audioMode == ExportAudioMode.FREE_BEAT,
                        testTag = "export_mode_free_beat",
                        onClick = { audioMode = ExportAudioMode.FREE_BEAT },
                    )

                    AudioModeCard(
                        title = langState.t("export.mode_sfx_only"),
                        description = langState.t("export.mode_sfx_only_desc"),
                        icon = Icons.Outlined.RecordVoiceOver,
                        selected = audioMode == ExportAudioMode.SFX_VOICE_ONLY,
                        testTag = "export_mode_sfx_only",
                        onClick = { audioMode = ExportAudioMode.SFX_VOICE_ONLY },
                    )
                }
            }
        }

        // Audio Deep-Link Metadata Box
        item(key = "audio_keyword") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = langState.t("preview.audio_label"),
                        color = StudioInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = StudioCanvas,
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                Text(
                                    text = reel.audioSearchKeyword,
                                    color = StudioInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    copyToClipboard(
                                        label = "audio_keyword",
                                        text = reel.audioSearchKeyword,
                                        toastMessage = langState.t("home.copied_toast"),
                                    )
                                },
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("export_copy_keyword_button"),
                            ) {
                                Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = langState.t("preview.copy_keyword"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    if (audioMode == ExportAudioMode.SFX_VOICE_ONLY) {
                        Text(
                            text = langState.t("export.auto_copied_ig"),
                            color = StudioSuccess,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // AI Caption & Hashtags Box
        item(key = "caption") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = langState.t("export.caption_title"),
                        color = StudioInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = StudioCanvas,
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Text(
                            text = captionText,
                            color = StudioInk,
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            copyToClipboard(
                                label = "reel_caption",
                                text = captionText,
                                toastMessage = langState.t("home.copied_toast"),
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("export_copy_caption_button"),
                    ) {
                        Icon(Icons.Outlined.ContentCopy, null, modifier = Modifier.size(16.dp), tint = StudioInk)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = langState.t("export.copy_caption"),
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Save to Gallery + 4-Button Share Row + Done
        item(key = "actions") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = StudioSuccessBg,
                        border = BorderStroke(1.dp, StudioSuccessBorder),
                    ) {
                        Text(
                            text = langState.t("export.retention_notice"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.padding(10.dp),
                        )
                    }

                    Button(
                        onClick = { saveToPhoneGallery(silentIfMissing = false) },
                        enabled = !isSavingToPhone,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("export_save_gallery_button"),
                    ) {
                        Icon(Icons.Outlined.Download, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = langState.t(
                                if (isSavingToPhone) "export.saving_gallery" else "export.save_gallery",
                            ),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Text(
                        text = langState.t("export.share_to"),
                        color = StudioMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("IG", "WA", "YT", "FB").forEach { tag ->
                            OutlinedButton(
                                onClick = { shareToPlatform(tag) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = StudioCanvas,
                                    contentColor = StudioInk,
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("share_btn_$tag"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = tag,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onDone,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioInk),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("export_done_button"),
                    ) {
                        Text(
                            text = langState.t("export.done"),
                            color = StudioInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AudioModeCard(
    title: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) StudioBrandSoft else StudioCanvas,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) StudioBrand else StudioBorder),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) StudioBrand else StudioSurface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) StudioSurface else StudioInk,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = StudioInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 18.sp,
                )
                Text(
                    text = description,
                    color = StudioMuted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp,
                )
            }
        }
    }
}

@Composable
internal fun ExportMetaPill(
    label: String,
    isSuccess: Boolean,
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isSuccess) StudioSuccessBg else StudioCanvas,
        border = BorderStroke(1.dp, if (isSuccess) StudioSuccessBorder else StudioBorder),
    ) {
        Text(
            text = label,
            color = if (isSuccess) StudioSuccess else StudioInk,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}
