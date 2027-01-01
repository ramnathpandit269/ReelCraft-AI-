package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.i18n.LocalLanguageState
import com.example.model.TemplateItem
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkWave
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

/**
 * PostPanda-style 9:16 real photo/video preview card.
 * Shows ONLY clean price pill, duration pill, and full wrapped title (no truncated ellipses).
 */
@Composable
fun TemplateCard(
    template: TemplateItem,
    onPreview: (TemplateItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    val isFree = template.isFreeStarter || template.priceCredits == 0
    val coverUrl = template.thumbnailUrl ?: template.previewUrl
    val title = template.localizedTitle(langState.lang)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("template_card_${template.id}"),
        shape = RoundedCornerShape(14.dp),
        color = StudioInkWave,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(9f / 16f)
                .clickable { onPreview(template) },
        ) {
            // Subtle dark studio backdrop & centered play indicator when no cover image loaded yet
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioInkWave),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(StudioSurface.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PlayArrow,
                        contentDescription = null,
                        tint = StudioSurface.copy(alpha = 0.85f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            // Real photo/video thumbnail via Coil
            if (!coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            // Legibility gradient only over top/bottom edges
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to StudioInk.copy(alpha = 0.35f),
                            0.22f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.0f to StudioInk.copy(alpha = 0.86f),
                        ),
                    ),
            )

            // Top-left duration pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(StudioInk.copy(alpha = 0.78f))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                Text(
                    text = "${template.durationSec}s",
                    color = StudioSurface,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    softWrap = false,
                )
            }

            // Top-right clean price pill (मुफ़्त / ₹29 / ₹69)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(8.dp),
                color = if (isFree) StudioSuccess else StudioSurface.copy(alpha = 0.96f),
            ) {
                Text(
                    text = if (isFree) langState.t("common.free") else "₹${template.priceCredits}",
                    color = if (isFree) StudioSurface else StudioInk,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }

            // Bottom title — wraps cleanly without ellipsis on 360dp phones
            Text(
                text = title,
                color = StudioSurface,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                maxLines = 3,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 10.dp),
            )
        }
    }
}
