package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.ui.theme.StudioSurface

@Composable
fun TemplateCard(
    template: TemplateItem,
    onPreview: (TemplateItem) -> Unit,
    onUse: (TemplateItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    val isFree = template.isFreeStarter || template.priceCredits == 0

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onPreview(template) },
            ) {
                TemplatePoster(
                    style = template.posterStyle,
                    category = template.category,
                    tag = template.posterTag,
                    modifier = Modifier.fillMaxWidth(),
                )

                // Top-left duration pill
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioInk.copy(alpha = 0.78f))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "${template.durationSec}s",
                        color = StudioSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }

                // Top-right transparent price or FREE pill
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = if (isFree) StudioSuccess else StudioSurface.copy(alpha = 0.96f),
                    border = if (isFree) null else BorderStroke(1.dp, StudioBorder),
                ) {
                    Text(
                        text = if (isFree) langState.t("common.free") else "₹${template.priceCredits}",
                        color = if (isFree) StudioSurface else StudioInk,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onPreview(template) }
                    .padding(horizontal = 2.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = template.localizedTitle(langState.lang),
                    color = StudioInk,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${template.slotCount} ${langState.t("home.slots_label")} · ${template.bpm} ${langState.t("common.bpm")}",
                    color = StudioMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = { onUse(template) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioBrand,
                        contentColor = StudioSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("use_template_${template.id}"),
                ) {
                    Text(
                        text = langState.t("home.use_btn"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Surface(
                    onClick = { onPreview(template) },
                    shape = RoundedCornerShape(10.dp),
                    color = StudioCanvas,
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("preview_template_${template.id}"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = langState.t("home.preview_btn"),
                            tint = StudioInk,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}
