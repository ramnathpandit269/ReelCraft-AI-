package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.model.ReelDraftState
import com.example.model.RenderStage
import com.example.model.isScriptSuspicious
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreRenderCheckSheet(
    draft: ReelDraftState,
    isRendering: Boolean,
    renderStage: RenderStage?,
    onScriptChange: (String) -> Unit,
    onConsentChange: (Boolean) -> Unit,
    onConfirmRender: () -> Unit,
    onViewMyReels: () -> Unit,
    onDismiss: () -> Unit,
) {
    val langState = LocalLanguageState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scriptInvalid = isScriptSuspicious(draft.scriptText)
    val canConfirm = !scriptInvalid && draft.isConfirmed && !isRendering && renderStage != RenderStage.READY

    ModalBottomSheet(
        onDismissRequest = { if (!isRendering) onDismiss() },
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
                            text = langState.t("create.review_title"),
                            color = StudioInk,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                        )
                        Text(
                            text = draft.selectedTemplate.localizedTitle(langState.lang),
                            color = StudioMuted,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isRendering,
                        modifier = Modifier.testTag("prerender_close_icon"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = langState.t("common.close"),
                            tint = StudioMuted,
                        )
                    }
                }

                HorizontalDivider(color = StudioBorder)

                // Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Render Progress / Ready Feedback Card
                    if (renderStage != null) {
                        val isReady = renderStage == RenderStage.READY
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isReady) StudioSuccessBg else StudioCanvas,
                            border = BorderStroke(1.dp, if (isReady) StudioSuccessBorder else StudioBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                if (isReady) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = null,
                                        tint = StudioSuccess,
                                        modifier = Modifier.size(24.dp),
                                    )
                                } else {
                                    RadialCapsuleLoader(
                                        state = RadialLoaderState.LOADING,
                                        size = 24.dp,
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = langState.t(renderStage.labelKey),
                                        color = if (isReady) StudioSuccess else StudioInk,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    if (isReady) {
                                        Text(
                                            text = langState.t("create.render_done_note"),
                                            color = StudioMuted,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Filmstrip Preview
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.filmstrip_label"),
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp),
                        ) {
                            itemsIndexed(draft.slots, key = { idx, _ -> "strip_$idx" }) { idx, slot ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 56.dp, height = 84.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(StudioCanvas),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        val bmp = slot.bitmapThumb
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "${langState.t("create.slot_label")} ${idx + 1}",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        } else {
                                            MediaThumbBox(
                                                imageUrl = draft.selectedTemplate.thumbnailUrl,
                                                contentDescription = "${langState.t("create.slot_label")} ${idx + 1}",
                                                compact = true,
                                                modifier = Modifier.fillMaxSize(),
                                            )
                                        }
                                        if (slot.isVideo) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(4.dp)
                                                    .size(18.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(StudioInk.copy(alpha = 0.78f)),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Videocam,
                                                    contentDescription = null,
                                                    tint = StudioSurface,
                                                    modifier = Modifier.size(12.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "#${idx + 1} · ${slot.targetSec}s",
                                        color = StudioMuted,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                        }
                    }

                    // Script Check Field + Guard Warning
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.script_check"),
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                        OutlinedTextField(
                            value = draft.scriptText,
                            onValueChange = onScriptChange,
                            enabled = !isRendering && renderStage != RenderStage.READY,
                            minLines = 3,
                            maxLines = 5,
                            placeholder = {
                                Text(
                                    text = langState.t("create.script_placeholder"),
                                    color = StudioMuted,
                                    fontSize = 13.sp,
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = StudioSurface,
                                unfocusedContainerColor = StudioSurface,
                                focusedBorderColor = if (scriptInvalid) StudioBrand else StudioInk,
                                unfocusedBorderColor = if (scriptInvalid) StudioBrand else StudioBorder,
                                focusedTextColor = StudioInk,
                                unfocusedTextColor = StudioInk,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prerender_script_input"),
                        )

                        if (scriptInvalid) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("script_warning_banner"),
                                shape = RoundedCornerShape(10.dp),
                                color = StudioBrandSoft,
                                border = BorderStroke(1.dp, StudioBrand),
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WarningAmber,
                                        contentDescription = null,
                                        tint = StudioBrand,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = langState.t("create.script_warning"),
                                        color = StudioInk,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        lineHeight = 17.sp,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        }
                    }

                    // Transparent Cost Summary
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = StudioCanvas,
                        border = BorderStroke(1.dp, StudioBorder),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = langState.t("create.template_price_label"),
                                    color = StudioMuted,
                                    fontSize = 13.sp,
                                )
                                val priceStr = if (draft.estimatedCostInr == 0) {
                                    langState.t("common.free")
                                } else {
                                    "₹${draft.estimatedCostInr}"
                                }
                                Text(
                                    text = priceStr,
                                    color = if (draft.estimatedCostInr == 0) StudioSuccess else StudioInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = langState.t("create.prerender_check_cost"),
                                    color = StudioSuccess,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = langState.t("create.no_charge_note"),
                                    color = StudioMuted,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }

                    // Consent Checkbox Row
                    Surface(
                        onClick = {
                            if (!isRendering && renderStage != RenderStage.READY) {
                                onConsentChange(!draft.isConfirmed)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = StudioSurface,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("prerender_consent_row"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = draft.isConfirmed,
                                onCheckedChange = { checked ->
                                    if (!isRendering && renderStage != RenderStage.READY) {
                                        onConsentChange(checked)
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = StudioSuccess,
                                    uncheckedColor = StudioMuted,
                                ),
                                modifier = Modifier.testTag("prerender_consent_checkbox"),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = langState.t("create.consent_label"),
                                color = StudioInk,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // Sticky Footer CTA
                HorizontalDivider(color = StudioBorder)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    if (renderStage == RenderStage.READY) {
                        Button(
                            onClick = onViewMyReels,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioSuccess,
                                contentColor = StudioSurface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("open_my_reels_button"),
                        ) {
                            Text(
                                text = langState.t("create.open_my_reels"),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    } else {
                        Button(
                            onClick = onConfirmRender,
                            enabled = canConfirm,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioBrand,
                                contentColor = StudioSurface,
                                disabledContainerColor = StudioBorder,
                                disabledContentColor = StudioMuted,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("confirm_render_button"),
                        ) {
                            val label = if (isRendering && renderStage != null) {
                                langState.t(renderStage.labelKey)
                            } else {
                                langState.t("create.confirm_render")
                            }
                            Text(
                                text = label,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        }
    }
}
