package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.model.ReelDraft
import com.example.ui.components.MediaThumbBox
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioError
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSuccessBorder
import com.example.ui.theme.StudioSurface

@Composable
fun MyReelsScreen(
    reels: List<ReelDraft>,
    onOpenExport: (ReelDraft) -> Unit,
    onDeleteReel: (ReelDraft) -> Unit,
    onCreateFirst: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val langState = LocalLanguageState.current
    var pendingDelete by remember { mutableStateOf<ReelDraft?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = langState.t("reels.heading"),
                        color = StudioInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = langState.t("reels.subheading"),
                        color = StudioMuted,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        if (reels.isEmpty()) {
            item(key = "empty") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = langState.t("reels.empty"),
                            color = StudioMuted,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        Button(
                            onClick = onCreateFirst,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioBrand,
                                contentColor = StudioSurface,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("create_first_reel_button"),
                        ) {
                            Text(
                                text = langState.t("reels.create_first"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        } else {
            items(reels, key = { it.id }) { reel ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reel_item_${reel.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            MediaThumbBox(
                                imageUrl = reel.thumbnailUrl ?: reel.videoUrl,
                                contentDescription = reel.localizedTitle(langState.lang),
                                compact = true,
                                modifier = Modifier.size(width = 52.dp, height = 82.dp),
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = reel.localizedTitle(langState.lang),
                                    color = StudioInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${reel.durationSec}s · ${reel.createdAt}",
                                    color = StudioMuted,
                                    fontSize = 12.sp,
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    item {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = StudioSuccessBg,
                                            border = BorderStroke(1.dp, StudioSuccessBorder),
                                        ) {
                                            Text(
                                                text = langState.t("reels.saved_locally"),
                                                color = StudioSuccess,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                            )
                                        }
                                    }
                                    item { ExportMetaPill(label = reel.aspectRatio.ratioLabel, isSuccess = false) }
                                    item { ExportMetaPill(label = reel.videoLanguage.nativeLabel, isSuccess = false) }
                                    item { ExportMetaPill(label = langState.t(reel.captionStyle.labelKey), isSuccess = false) }
                                    if (reel.brandKitEnabled) {
                                        item { ExportMetaPill(label = langState.t("brand.stamped_badge"), isSuccess = true) }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = { onOpenExport(reel) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = StudioCanvas,
                                    contentColor = StudioInk,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("open_export_${reel.id}"),
                            ) {
                                Text(
                                    text = langState.t("reels.open_export"),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            IconButton(
                                onClick = { pendingDelete = reel },
                                modifier = Modifier.testTag("delete_reel_${reel.id}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = langState.t("reels.delete"),
                                    tint = StudioError,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = langState.t("reels.delete_confirm_title"),
                    color = StudioInk,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = langState.t("reels.delete_confirm_body"),
                    color = StudioMuted,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.cancel"), color = StudioInk)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteReel(target)
                        pendingDelete = null
                        Toast.makeText(
                            context,
                            langState.t("reels.deleted_toast"),
                            Toast.LENGTH_SHORT,
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioError,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_reel_button"),
                ) {
                    Text(langState.t("reels.delete"))
                }
            },
        )
    }
}
