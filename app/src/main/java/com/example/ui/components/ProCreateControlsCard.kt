package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ExpandLess
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.model.AspectRatioOption
import com.example.model.BrandKit
import com.example.model.CallToActionOption
import com.example.model.CaptionStyle
import com.example.model.ReelDraftState
import com.example.model.VideoLanguage
import com.example.model.VoiceStyle
import com.example.model.generateOfferScript
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

@Composable
fun ProCreateControlsCard(
    draft: ReelDraftState,
    brandKit: BrandKit,
    onUpdateDraft: (ReelDraftState) -> Unit,
    onEditBrandKit: () -> Unit,
    onScriptGenerated: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    var expanded by remember { mutableStateOf(true) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pro_controls_card"),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Collapsible Header
            Surface(
                onClick = { expanded = !expanded },
                color = StudioSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("pro_controls_toggle"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StudioBrandSoft),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Tune,
                            contentDescription = null,
                            tint = StudioBrand,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = langState.t("create.pro_controls_title"),
                            color = StudioInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${draft.aspectRatio.ratioLabel} · ${draft.videoLanguage.nativeLabel} · ${langState.t(draft.voiceStyle.labelKey)}",
                            color = StudioMuted,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore,
                        contentDescription = null,
                        tint = StudioMuted,
                    )
                }
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    HorizontalDivider(color = StudioBorder)

                    // 1. Aspect Ratio Strip
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.aspect_title"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AspectRatioOption.entries.forEach { option ->
                                val selected = draft.aspectRatio == option
                                Surface(
                                    onClick = { onUpdateDraft(draft.copy(aspectRatio = option)) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) StudioBrandSoft else StudioCanvas,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) StudioBrand else StudioBorder,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("aspect_ratio_${option.id}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = langState.t(option.labelKey),
                                            color = if (selected) StudioBrand else StudioInk,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 2. Separate Video Output Language (12 langs + Hinglish + Bhojpuri)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = langState.t("create.video_lang_title"),
                                color = StudioInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Text(
                            text = langState.t("create.video_lang_note"),
                            color = StudioMuted,
                            fontSize = 11.sp,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(VideoLanguage.entries, key = { it.code }) { vLang ->
                                val selected = draft.videoLanguage == vLang
                                Surface(
                                    onClick = { onUpdateDraft(draft.copy(videoLanguage = vLang)) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) StudioInk else StudioCanvas,
                                    border = BorderStroke(1.dp, if (selected) StudioInk else StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 42.dp)
                                        .testTag("video_lang_${vLang.code}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = vLang.nativeLabel,
                                            color = if (selected) StudioSurface else StudioInk,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Voice Style Chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.voice_style_title"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            VoiceStyle.entries.forEach { style ->
                                val selected = draft.voiceStyle == style
                                Surface(
                                    onClick = { onUpdateDraft(draft.copy(voiceStyle = style)) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) StudioBrandSoft else StudioCanvas,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) StudioBrand else StudioBorder,
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 44.dp)
                                        .testTag("voice_style_${style.id}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = langState.t(style.labelKey),
                                            color = if (selected) StudioBrand else StudioInk,
                                            fontSize = 11.sp,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Caption Style Visual Mini-Preview Chips
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.caption_style_title"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CaptionStyle.entries.forEach { style ->
                                val selected = draft.captionStyle == style
                                CaptionStylePreviewChip(
                                    style = style,
                                    selected = selected,
                                    label = langState.t(style.labelKey),
                                    onClick = { onUpdateDraft(draft.copy(captionStyle = style)) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = StudioBorder)

                    // 5. Guided Offer Fields (auto-fills shop name from Brand Kit)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = langState.t("create.offer_section_title"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedTextField(
                            value = draft.offerShopName,
                            onValueChange = { onUpdateDraft(draft.copy(offerShopName = it)) },
                            singleLine = true,
                            label = { Text(langState.t("create.offer_shop_label"), fontSize = 12.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = StudioCanvas,
                                unfocusedContainerColor = StudioCanvas,
                                focusedBorderColor = StudioInk,
                                unfocusedBorderColor = StudioBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("offer_shop_input"),
                        )
                        OutlinedTextField(
                            value = draft.offerPriceText,
                            onValueChange = { onUpdateDraft(draft.copy(offerPriceText = it)) },
                            singleLine = true,
                            label = { Text(langState.t("create.offer_price_label"), fontSize = 12.sp) },
                            placeholder = { Text(langState.t("create.offer_price_hint"), fontSize = 12.sp) },
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = StudioCanvas,
                                unfocusedContainerColor = StudioCanvas,
                                focusedBorderColor = StudioInk,
                                unfocusedBorderColor = StudioBorder,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("offer_price_input"),
                        )
                        Text(
                            text = langState.t("create.offer_cta_label"),
                            color = StudioMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CallToActionOption.entries, key = { it.id }) { cta ->
                                val selected = draft.offerCta == cta
                                Surface(
                                    onClick = { onUpdateDraft(draft.copy(offerCta = cta)) },
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) StudioBrandSoft else StudioCanvas,
                                    border = BorderStroke(1.dp, if (selected) StudioBrand else StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("offer_cta_${cta.id}"),
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            text = langState.t(cta.labelKey),
                                            color = if (selected) StudioBrand else StudioInk,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = {
                                val generated = generateOfferScript(
                                    shopName = draft.offerShopName.ifBlank { brandKit.businessName },
                                    offerPrice = draft.offerPriceText,
                                    cta = draft.offerCta,
                                    videoLang = draft.videoLanguage,
                                    ctaLocalized = langState.t(draft.offerCta.labelKey),
                                )
                                onUpdateDraft(draft.copy(scriptText = generated))
                                onScriptGenerated(generated)
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioInk,
                                contentColor = StudioSurface,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("generate_offer_script_button"),
                        ) {
                            Icon(Icons.Outlined.AutoFixHigh, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = langState.t("create.apply_offer_script"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    HorizontalDivider(color = StudioBorder)

                    // 6. Stamp My Brand Kit Toggle + Quick Edit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Storefront,
                            contentDescription = null,
                            tint = if (draft.brandKitEnabled) StudioSuccess else StudioMuted,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = langState.t("create.brand_stamp_toggle"),
                                color = StudioInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = brandKit.businessName.ifBlank { langState.t("brand.not_set") },
                                color = StudioMuted,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        OutlinedButton(
                            onClick = onEditBrandKit,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("create_edit_brand_button"),
                        ) {
                            Text(
                                text = langState.t("brand.edit_btn"),
                                color = StudioInk,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Switch(
                            checked = draft.brandKitEnabled,
                            onCheckedChange = { onUpdateDraft(draft.copy(brandKitEnabled = it)) },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = StudioSuccess,
                                checkedThumbColor = StudioSurface,
                            ),
                            modifier = Modifier.testTag("create_brand_stamp_switch"),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CaptionStylePreviewChip(
    style: CaptionStyle,
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) StudioBrandSoft else StudioCanvas,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) StudioBrand else StudioBorder,
        ),
        modifier = modifier
            .heightIn(min = 64.dp)
            .testTag("caption_style_${style.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            // Mini visual preview of the actual caption look
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        when (style) {
                            CaptionStyle.BOLD_POP -> StudioInk
                            CaptionStyle.CLEAN_WHITE -> StudioSurface
                            CaptionStyle.HIGHLIGHT_BOX -> StudioInk
                        },
                    )
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                when (style) {
                    CaptionStyle.BOLD_POP -> {
                        Text(
                            text = "SALE!",
                            color = StudioBrand,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                        )
                    }

                    CaptionStyle.CLEAN_WHITE -> {
                        Text(
                            text = "Aa",
                            color = StudioInk,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    CaptionStyle.HIGHLIGHT_BOX -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .background(StudioBrand)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "NEW",
                                color = StudioSurface,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Text(
                text = label,
                color = if (selected) StudioBrand else StudioInk,
                fontSize = 10.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
