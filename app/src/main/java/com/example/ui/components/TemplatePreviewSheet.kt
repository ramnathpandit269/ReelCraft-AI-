package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.i18n.LocalLanguageState
import com.example.model.TemplateItem
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkWave
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

/**
 * Full-screen 9:16 vertical template preview sheet with auto-playing Media3 video
 * and bold bottom remix CTA ("इस स्टाइल को रीमिक्स करें").
 */
@OptIn(UnstableApi::class)
@Composable
fun TemplatePreviewSheet(
    template: TemplateItem,
    onDismiss: () -> Unit,
    onUseTemplate: (TemplateItem) -> Unit,
) {
    val context = LocalContext.current
    val langState = LocalLanguageState.current
    val isFree = template.isFreeStarter || template.priceCredits == 0
    val videoUrl = template.previewUrl?.takeIf { it.isNotBlank() }
    val thumbUrl = template.thumbnailUrl?.takeIf { it.isNotBlank() }
    var isPlaying by remember(template.id) { mutableStateOf(true) }
    var isMuted by remember(template.id) { mutableStateOf(false) }

    val exoPlayer = remember(template.id, videoUrl) {
        if (videoUrl != null) {
            ExoPlayer.Builder(context).build().apply {
                setMediaItem(MediaItem.fromUri(Uri.parse(videoUrl)))
                repeatMode = Player.REPEAT_MODE_ONE
                playWhenReady = true
                volume = 1f
                prepare()
            }
        } else {
            null
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer?.release()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides langState.layoutDirection) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioInk)
                    .testTag("template_fullscreen_preview"),
            ) {
                // Full-bleed 9:16 video / image stage
                if (exoPlayer != null) {
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                player = exoPlayer
                            }
                        },
                        update = { view ->
                            view.player = exoPlayer
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable {
                                isPlaying = !isPlaying
                                exoPlayer.playWhenReady = isPlaying
                            },
                    )
                } else if (thumbUrl != null) {
                    AsyncImage(
                        model = thumbUrl,
                        contentDescription = template.localizedTitle(langState.lang),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(StudioInkWave)
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MovieCreation,
                            contentDescription = null,
                            tint = StudioSurface.copy(alpha = 0.55f),
                            modifier = Modifier.size(56.dp),
                        )
                        Text(
                            text = langState.t("preview.no_video_preview"),
                            color = StudioSurface.copy(alpha = 0.72f),
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                // Subtle top and bottom legibility scrims
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to StudioInk.copy(alpha = 0.65f),
                                0.18f to Color.Transparent,
                                0.60f to Color.Transparent,
                                1.0f to StudioInk.copy(alpha = 0.92f),
                            ),
                        ),
                )

                // Top overlay controls (Price + Duration + Mute + Close)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isFree) StudioSuccess else StudioSurface,
                    ) {
                        Text(
                            text = if (isFree) langState.t("common.free") else "₹${template.priceCredits}",
                            color = if (isFree) StudioSurface else StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StudioInk.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, StudioSurface.copy(alpha = 0.2f)),
                    ) {
                        Text(
                            text = "${template.durationSec}s",
                            color = StudioSurface,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    if (exoPlayer != null) {
                        IconButton(
                            onClick = {
                                isMuted = !isMuted
                                exoPlayer.volume = if (isMuted) 0f else 1f
                            },
                            modifier = Modifier.testTag("preview_mute_toggle"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(StudioInk.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isMuted) {
                                        Icons.AutoMirrored.Outlined.VolumeOff
                                    } else {
                                        Icons.AutoMirrored.Outlined.VolumeUp
                                    },
                                    contentDescription = if (isMuted) {
                                        langState.t("preview.muted_label")
                                    } else {
                                        langState.t("preview.unmuted_label")
                                    },
                                    tint = StudioSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                isPlaying = !isPlaying
                                exoPlayer.playWhenReady = isPlaying
                            },
                            modifier = Modifier.testTag("preview_play_toggle"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(StudioInk.copy(alpha = 0.65f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = if (isPlaying) {
                                        langState.t("preview.pause_label")
                                    } else {
                                        langState.t("preview.play_label")
                                    },
                                    tint = StudioSurface,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("preview_close_icon"),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(StudioInk.copy(alpha = 0.65f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = langState.t("common.close"),
                                tint = StudioSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Bottom metadata + bold Remix CTA
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = template.localizedTitle(langState.lang),
                            color = StudioSurface,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 26.sp,
                        )
                        val subtitle = template.localizedSubtitle(langState.lang)
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                color = StudioSurface.copy(alpha = 0.82f),
                                fontSize = 13.sp,
                                lineHeight = 19.sp,
                            )
                        }
                    }

                    if (template.audioSearchKeyword.isNotBlank()) {
                        Surface(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(
                                    ClipData.newPlainText("audio_keyword", template.audioSearchKeyword),
                                )
                                Toast.makeText(
                                    context,
                                    langState.t("home.copied_toast"),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = StudioSurface.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, StudioSurface.copy(alpha = 0.24f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("copy_audio_keyword_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                                    Text(
                                        text = template.audioSearchKeyword,
                                        color = StudioSurface,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Outlined.ContentCopy,
                                    contentDescription = langState.t("preview.copy_keyword"),
                                    tint = StudioSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { onUseTemplate(template) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("preview_use_template_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AutoAwesome,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = langState.t("preview.use_template"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
    }
}
