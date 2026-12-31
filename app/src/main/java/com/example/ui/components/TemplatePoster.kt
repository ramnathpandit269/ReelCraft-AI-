package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CategoryId
import com.example.model.PosterStyle
import com.example.ui.theme.PosterCharcoalAccent
import com.example.ui.theme.PosterCharcoalBg
import com.example.ui.theme.PosterCharcoalSurface
import com.example.ui.theme.PosterDeepTealAccent
import com.example.ui.theme.PosterDeepTealBg
import com.example.ui.theme.PosterDeepTealSurface
import com.example.ui.theme.PosterEspressoAccent
import com.example.ui.theme.PosterEspressoBg
import com.example.ui.theme.PosterEspressoSurface
import com.example.ui.theme.PosterForestAccent
import com.example.ui.theme.PosterForestBg
import com.example.ui.theme.PosterForestSurface
import com.example.ui.theme.PosterOchreAccent
import com.example.ui.theme.PosterOchreBg
import com.example.ui.theme.PosterOchreSurface
import com.example.ui.theme.PosterSlateAccent
import com.example.ui.theme.PosterSlateBg
import com.example.ui.theme.PosterSlateSurface
import com.example.ui.theme.PosterTerracottaAccent
import com.example.ui.theme.PosterTerracottaBg
import com.example.ui.theme.PosterTerracottaSurface
import com.example.ui.theme.PosterWarmBrickAccent
import com.example.ui.theme.PosterWarmBrickBg
import com.example.ui.theme.PosterWarmBrickSurface
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioSurface

private data class PosterPalette(
    val bg: Color,
    val surface: Color,
    val accent: Color,
    val ink: Color,
    val line: Color,
)

private fun paletteFor(style: PosterStyle): PosterPalette = when (style) {
    PosterStyle.TERRACOTTA_CUT -> PosterPalette(
        bg = PosterTerracottaBg,
        surface = PosterTerracottaSurface,
        accent = PosterTerracottaAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.28f),
    )
    PosterStyle.SLATE_GRID -> PosterPalette(
        bg = PosterSlateBg,
        surface = PosterSlateSurface,
        accent = PosterSlateAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.22f),
    )
    PosterStyle.CHARCOAL_LEDGER -> PosterPalette(
        bg = PosterCharcoalBg,
        surface = PosterCharcoalSurface,
        accent = PosterCharcoalAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.20f),
    )
    PosterStyle.ESPRESSO_FOCUS -> PosterPalette(
        bg = PosterEspressoBg,
        surface = PosterEspressoSurface,
        accent = PosterEspressoAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.22f),
    )
    PosterStyle.FOREST_CALM -> PosterPalette(
        bg = PosterForestBg,
        surface = PosterForestSurface,
        accent = PosterForestAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.24f),
    )
    PosterStyle.OCHRE_VINYL -> PosterPalette(
        bg = PosterOchreBg,
        surface = PosterOchreSurface,
        accent = PosterOchreAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.26f),
    )
    PosterStyle.DEEP_TEAL -> PosterPalette(
        bg = PosterDeepTealBg,
        surface = PosterDeepTealSurface,
        accent = PosterDeepTealAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.22f),
    )
    PosterStyle.WARM_BRICK -> PosterPalette(
        bg = PosterWarmBrickBg,
        surface = PosterWarmBrickSurface,
        accent = PosterWarmBrickAccent,
        ink = StudioSurface,
        line = StudioSurface.copy(alpha = 0.25f),
    )
}

@Composable
fun TemplatePoster(
    style: PosterStyle,
    modifier: Modifier = Modifier,
    category: CategoryId? = null,
    tag: String? = null,
    compact: Boolean = false,
    activeSlotLabel: String? = null,
) {
    val palette = paletteFor(style)
    val baseMod = if (compact) {
        modifier
            .size(width = 52.dp, height = 74.dp)
            .clip(RoundedCornerShape(8.dp))
    } else {
        modifier
            .aspectRatio(9f / 16f)
            .clip(RoundedCornerShape(10.dp))
    }

    Box(
        modifier = baseMod.background(palette.bg),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun sx(v: Float) = w * (v / 180f)
            fun sy(v: Float) = h * (v / 320f)
            fun rr(r: Float) = CornerRadius(sx(r), sx(r))

            // Outer editorial inset border
            drawRoundRect(
                color = palette.line,
                topLeft = Offset(sx(14f), sy(14f)),
                size = Size(sx(152f), sy(292f)),
                cornerRadius = rr(12f),
                style = Stroke(width = sx(1.6f)),
            )

            when (style) {
                PosterStyle.TERRACOTTA_CUT -> {
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(64f)), Size(sx(124f), sy(92f)), rr(10f))
                    drawRoundRect(palette.accent, Offset(sx(42f), sy(88f)), Size(sx(84f), sy(12f)), rr(6f))
                    drawRoundRect(palette.line, Offset(sx(42f), sy(110f)), Size(sx(58f), sy(9f)), rr(4.5f))
                    drawRoundRect(palette.ink, Offset(sx(28f), sy(172f)), Size(sx(124f), sy(30f)), rr(8f))
                    drawRoundRect(palette.bg, Offset(sx(46f), sy(182f)), Size(sx(66f), sy(10f)), rr(5f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(218f)), Size(sx(56f), sy(50f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(96f), sy(218f)), Size(sx(56f), sy(50f)), rr(8f))
                }
                PosterStyle.SLATE_GRID -> {
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(64f)), Size(sx(58f), sy(68f)), rr(8f))
                    drawRoundRect(palette.accent.copy(alpha = 0.24f), Offset(sx(94f), sy(64f)), Size(sx(58f), sy(68f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(146f)), Size(sx(124f), sy(58f)), rr(10f))
                    drawCircle(palette.accent, radius = sx(12f), center = Offset(sx(52f), sy(175f)))
                    drawRoundRect(palette.ink, Offset(sx(72f), sy(166f)), Size(sx(68f), sy(8f)), rr(4f))
                    drawRoundRect(palette.line, Offset(sx(72f), sy(180f)), Size(sx(44f), sy(6f)), rr(3f))
                    drawRoundRect(palette.line, Offset(sx(28f), sy(222f)), Size(sx(124f), sy(10f)), rr(5f))
                    drawRoundRect(palette.accent.copy(alpha = 0.45f), Offset(sx(28f), sy(242f)), Size(sx(84f), sy(10f)), rr(5f))
                }
                PosterStyle.CHARCOAL_LEDGER -> {
                    drawRoundRect(palette.accent, Offset(sx(28f), sy(64f)), Size(sx(42f), sy(10f)), rr(5f))
                    drawRoundRect(palette.ink, Offset(sx(28f), sy(88f)), Size(sx(124f), sy(16f)), rr(4f))
                    drawRoundRect(palette.line, Offset(sx(28f), sy(114f)), Size(sx(96f), sy(12f)), rr(4f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(148f)), Size(sx(124f), sy(34f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(192f)), Size(sx(124f), sy(34f)), rr(8f))
                    drawRoundRect(palette.accent, Offset(sx(28f), sy(236f)), Size(sx(124f), sy(30f)), rr(8f))
                }
                PosterStyle.ESPRESSO_FOCUS -> {
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(66f)), Size(sx(124f), sy(132f)), rr(12f))
                    val tri = Path().apply {
                        moveTo(sx(78f), sy(108f))
                        lineTo(sx(114f), sy(132f))
                        lineTo(sx(78f), sy(156f))
                        close()
                    }
                    drawPath(tri, color = palette.accent)
                    val heights = listOf(46f, 34f, 52f, 30f, 42f, 26f, 48f)
                    val alphas = listOf(0.85f, 0.6f, 1f, 0.5f, 0.75f, 0.45f, 0.9f)
                    heights.forEachIndexed { idx, bh ->
                        val bx = 28f + idx * 18f
                        drawRoundRect(
                            palette.accent.copy(alpha = alphas[idx]),
                            Offset(sx(bx), sy(264f - bh)),
                            Size(sx(12f), sy(bh)),
                            rr(3f),
                        )
                    }
                }
                PosterStyle.FOREST_CALM -> {
                    drawCircle(palette.surface, radius = sx(42f), center = Offset(sx(90f), sy(118f)))
                    drawCircle(palette.accent.copy(alpha = 0.32f), radius = sx(22f), center = Offset(sx(90f), sy(118f)))
                    drawRoundRect(palette.ink, Offset(sx(32f), sy(182f)), Size(sx(116f), sy(12f)), rr(6f))
                    drawRoundRect(palette.accent.copy(alpha = 0.65f), Offset(sx(46f), sy(204f)), Size(sx(88f), sy(9f)), rr(4.5f))
                    drawRoundRect(palette.surface, Offset(sx(58f), sy(236f)), Size(sx(64f), sy(24f)), rr(12f))
                }
                PosterStyle.OCHRE_VINYL -> {
                    drawCircle(palette.surface, radius = sx(52f), center = Offset(sx(90f), sy(130f)))
                    drawCircle(
                        palette.line,
                        radius = sx(38f),
                        center = Offset(sx(90f), sy(130f)),
                        style = Stroke(width = sx(2f)),
                    )
                    drawCircle(palette.accent, radius = sx(16f), center = Offset(sx(90f), sy(130f)))
                    drawCircle(palette.bg, radius = sx(6f), center = Offset(sx(90f), sy(130f)))
                    drawRoundRect(palette.ink, Offset(sx(34f), sy(208f)), Size(sx(112f), sy(10f)), rr(5f))
                    drawRoundRect(palette.accent.copy(alpha = 0.75f), Offset(sx(50f), sy(228f)), Size(sx(80f), sy(8f)), rr(4f))
                }
                PosterStyle.DEEP_TEAL -> {
                    drawRoundRect(palette.accent.copy(alpha = 0.25f), Offset(sx(28f), sy(64f)), Size(sx(32f), sy(32f)), rr(8f))
                    drawRoundRect(palette.ink, Offset(sx(68f), sy(74f)), Size(sx(84f), sy(10f)), rr(5f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(114f)), Size(sx(124f), sy(44f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(170f)), Size(sx(124f), sy(44f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(226f)), Size(sx(124f), sy(44f)), rr(8f))
                    drawRoundRect(palette.accent, Offset(sx(40f), sy(130f)), Size(sx(68f), sy(10f)), rr(5f))
                    drawRoundRect(palette.accent.copy(alpha = 0.8f), Offset(sx(40f), sy(186f)), Size(sx(88f), sy(10f)), rr(5f))
                    drawRoundRect(palette.accent.copy(alpha = 0.65f), Offset(sx(40f), sy(242f)), Size(sx(56f), sy(10f)), rr(5f))
                }
                PosterStyle.WARM_BRICK -> {
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(64f)), Size(sx(58f), sy(82f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(94f), sy(64f)), Size(sx(58f), sy(82f)), rr(8f))
                    drawRoundRect(palette.surface, Offset(sx(28f), sy(156f)), Size(sx(58f), sy(82f)), rr(8f))
                    drawRoundRect(palette.accent.copy(alpha = 0.25f), Offset(sx(94f), sy(156f)), Size(sx(58f), sy(82f)), rr(8f))
                    drawRoundRect(palette.ink, Offset(sx(28f), sy(252f)), Size(sx(124f), sy(22f)), rr(6f))
                }
            }
        }

        if (!compact && activeSlotLabel != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioInk.copy(alpha = 0.78f))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            ) {
                Text(
                    text = activeSlotLabel,
                    color = StudioSurface,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        if (!compact && category != null) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(StudioInk.copy(alpha = 0.68f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = when (category) {
                            CategoryId.BUSINESS -> Icons.Outlined.WorkOutline
                            CategoryId.CREATOR -> Icons.Outlined.AutoAwesome
                            CategoryId.REELS_VFX -> Icons.Outlined.AutoFixHigh
                            CategoryId.NATURE -> Icons.Outlined.Park
                            CategoryId.GADGET -> Icons.Outlined.Smartphone
                            CategoryId.MUSIC -> Icons.Outlined.MusicNote
                            CategoryId.COACHING -> Icons.Outlined.MenuBook
                        },
                        contentDescription = null,
                        tint = StudioSurface,
                        modifier = Modifier.size(15.dp),
                    )
                }
                if (!tag.isNullOrBlank()) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioInk.copy(alpha = 0.68f))
                            .padding(horizontal = 7.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = tag,
                            color = StudioSurface,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
