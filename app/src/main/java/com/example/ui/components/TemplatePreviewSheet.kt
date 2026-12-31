package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.model.TemplateItem
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSuccessBorder
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatePreviewSheet(
    template: TemplateItem,
    onDismiss: () -> Unit,
    onUseTemplate: (TemplateItem) -> Unit,
) {
    val context = LocalContext.current
    val langState = LocalLanguageState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isPlaying by remember(template.id) { mutableStateOf(true) }
    var activeSlot by remember(template.id) { mutableIntStateOf(0) }
    val isFree = template.isFreeStarter || template.priceCredits == 0

    LaunchedEffect(template.id, isPlaying) {
        if (!isPlaying) return@LaunchedEffect
        val beatMs = ((60f / template.bpm) * 1000f * 2f).toLong().coerceAtLeast(450L)
        while (true) {
            delay(beatMs)
            activeSlot = (activeSlot + 1) % template.slotCount
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides langState.layoutDirection) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = template.localizedTitle(langState.lang),
                            color = StudioInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = template.localizedSubtitle(langState.lang),
                            color = StudioMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("preview_close_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = langState.t("common.close"),
                            tint = StudioMuted,
                        )
                    }
                }

                HorizontalDivider(color = StudioBorder, thickness = 1.dp)

                // Scrollable Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Animated 9:16 storyboard preview
                    Box(modifier = Modifier.width(178.dp)) {
                        TemplatePoster(
                            style = template.posterStyle,
                            category = template.category,
                            tag = template.posterTag,
                            activeSlotLabel = "${langState.t("preview.slot_label")} ${activeSlot + 1}/${template.slotCount}",
                            modifier = Modifier.fillMaxWidth(),
                        )

                        // Progress bars
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            repeat(template.slotCount) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(
                                            if (idx <= activeSlot) StudioSurface else StudioSurface.copy(alpha = 0.35f),
                                        ),
                                )
                            }
                        }

                        // Play / Pause control (>= 48dp touch target)
                        IconButton(
                            onClick = { isPlaying = !isPlaying },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .testTag("preview_play_toggle"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(StudioInk.copy(alpha = 0.82f)),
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
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    // Meta pills
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isFree) StudioSuccessBg else StudioCanvas,
                            border = BorderStroke(1.dp, if (isFree) StudioSuccessBorder else StudioBorder),
                        ) {
                            Text(
                                text = if (isFree) langState.t("common.free") else "₹${template.priceCredits}",
                                color = if (isFree) StudioSuccess else StudioInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            )
                        }
                        MetaPill(
                            icon = { Icon(Icons.Outlined.Layers, null, tint = StudioMuted, modifier = Modifier.size(14.dp)) },
                            text = "${template.slotCount} ${langState.t("home.slots_label")}",
                        )
                        MetaPill(
                            icon = { Icon(Icons.Outlined.Schedule, null, tint = StudioMuted, modifier = Modifier.size(14.dp)) },
                            text = "${template.durationSec}s",
                        )
                        MetaPill(
                            icon = { Icon(Icons.Outlined.MusicNote, null, tint = StudioMuted, modifier = Modifier.size(14.dp)) },
                            text = "${template.bpm}",
                        )
                    }

                    // Audio Deep-Link Metadata card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = StudioCanvas,
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VolumeUp,
                                    contentDescription = null,
                                    tint = StudioBrand,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = langState.t("preview.audio_label"),
                                    color = StudioInk,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                            Text(
                                text = langState.t("preview.audio_hint"),
                                color = StudioMuted,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                color = StudioSurface,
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
                                            text = template.audioSearchKeyword,
                                            color = StudioInk,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(
                                                ClipData.newPlainText(
                                                    "audio_keyword",
                                                    template.audioSearchKeyword,
                                                ),
                                            )
                                            Toast.makeText(
                                                context,
                                                langState.t("home.copied_toast"),
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, StudioBorder),
                                        colors = ButtonDefaults.outlinedButtonColors(
                                            containerColor = StudioCanvas,
                                            contentColor = StudioInk,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("copy_audio_keyword_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = langState.t("preview.copy_keyword"),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }
                            }

                            Text(
                                text = langState.t("preview.dual_export_note"),
                                color = StudioMuted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StudioSuccessBg,
                                    border = BorderStroke(1.dp, StudioSuccessBorder),
                                ) {
                                    Text(
                                        text = langState.t("preview.free_beat_ready"),
                                        color = StudioSuccess,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = StudioSurface,
                                    border = BorderStroke(1.dp, StudioBorder),
                                ) {
                                    Text(
                                        text = langState.t("preview.sfx_voice_only"),
                                        color = StudioMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Sticky Bottom Action Bar
                HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = StudioCanvas,
                            contentColor = StudioInk,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("preview_close_button"),
                    ) {
                        Text(
                            text = langState.t("common.close"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                    Button(
                        onClick = { onUseTemplate(template) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("preview_use_template_button"),
                    ) {
                        Text(
                            text = langState.t("preview.use_template"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaPill(
    icon: @Composable () -> Unit,
    text: String,
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = StudioCanvas,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            icon()
            Text(
                text = text,
                color = StudioInk,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
            )
        }
    }
}
