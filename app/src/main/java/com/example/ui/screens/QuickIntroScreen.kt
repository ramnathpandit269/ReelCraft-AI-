package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkWave
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface

@Composable
fun QuickIntroScreen(
    onBack: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    val transition = rememberInfiniteTransition(label = "intro_collage_drift")
    val horizontalDrift by transition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "collage_x",
    )
    val verticalPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "collage_pulse",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas)
            .statusBarsPadding()
            .testTag("quick_intro_screen"),
    ) {
        OnboardingProgressHeader(
            step = 2,
            stepLabelKey = "onboard.step_2_of_3",
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Horizontal auto-drifting collage of 3 faceless vertical reel poster cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        translationX = horizontalDrift.dp.toPx()
                    }
                    .padding(vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FacelessPosterCard(
                    bgColor = StudioInkWave,
                    accentColor = StudioBrand,
                    tagText = langState.t("onboard.intro_tag_1"),
                    variant = 0,
                    pulse = verticalPulse,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(9f / 16f)
                        .graphicsLayer {
                            rotationZ = -4f
                            translationY = (10f - verticalPulse * 6f).dp.toPx()
                        },
                )

                FacelessPosterCard(
                    bgColor = StudioInk,
                    accentColor = StudioBrand,
                    tagText = langState.t("onboard.intro_tag_2"),
                    variant = 1,
                    pulse = verticalPulse,
                    modifier = Modifier
                        .weight(1.14f)
                        .aspectRatio(9f / 16f)
                        .graphicsLayer {
                            translationY = (-8f + verticalPulse * 6f).dp.toPx()
                        },
                )

                FacelessPosterCard(
                    bgColor = Color(0xFF1F3B2E),
                    accentColor = StudioSuccess,
                    tagText = langState.t("onboard.intro_tag_3"),
                    variant = 2,
                    pulse = verticalPulse,
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(9f / 16f)
                        .graphicsLayer {
                            rotationZ = 4f
                            translationY = (12f - verticalPulse * 6f).dp.toPx()
                        },
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            Text(
                text = langState.t("onboard.intro_headline"),
                color = StudioInk,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 29.sp,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = langState.t("onboard.intro_sub"),
                color = StudioMuted,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp),
            )
        }

        // Sticky Bottom Back & Next Buttons (>= 48dp)
        Surface(
            color = StudioSurface,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.navigationBarsPadding()) {
                HorizontalDivider(color = StudioBorder)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = StudioCanvas,
                            contentColor = StudioInk,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 50.dp)
                            .testTag("onboard_intro_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = langState.t("onboard.back"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        onClick = onNext,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        modifier = Modifier
                            .weight(1.4f)
                            .heightIn(min = 50.dp)
                            .testTag("onboard_intro_next_button"),
                    ) {
                        Text(
                            text = langState.t("onboard.next"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FacelessPosterCard(
    bgColor: Color,
    accentColor: Color,
    tagText: String,
    variant: Int,
    pulse: Float,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, StudioSurface),
        shadowElevation = if (variant == 1) 6.dp else 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
            ) {
                val w = size.width
                val h = size.height
                val soft = StudioSurface.copy(alpha = 0.14f)
                val mid = StudioSurface.copy(alpha = 0.28f)

                when (variant) {
                    0 -> {
                        // Geometric product grid blocks
                        drawRoundRect(
                            color = soft,
                            topLeft = Offset(0f, h * 0.20f),
                            size = Size(w * 0.46f, h * 0.28f),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        drawRoundRect(
                            color = mid,
                            topLeft = Offset(w * 0.54f, h * 0.20f),
                            size = Size(w * 0.46f, h * 0.28f),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                        drawRoundRect(
                            color = accentColor.copy(alpha = 0.85f),
                            topLeft = Offset(0f, h * 0.54f),
                            size = Size(w, h * 0.14f),
                            cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        )
                    }

                    1 -> {
                        // Center beat-cut equalizer bars
                        val count = 5
                        val totalW = w * 0.78f
                        val gap = w * 0.06f
                        val barW = (totalW - gap * (count - 1)) / count
                        val startX = (w - totalW) / 2f
                        val baseH = listOf(0.42f, 0.78f, 1.0f, 0.68f, 0.48f)
                        for (i in 0 until count) {
                            val mod = if (i % 2 == 0) 0.75f + 0.25f * pulse else 1.0f - 0.25f * pulse
                            val bh = h * 0.28f * baseH[i] * mod
                            drawRoundRect(
                                color = if (i == 2) accentColor else StudioSurface.copy(alpha = 0.88f),
                                topLeft = Offset(startX + i * (barW + gap), h * 0.42f - bh / 2f),
                                size = Size(barW, bh),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                            )
                        }
                    }

                    else -> {
                        // Verified export ring composition
                        drawCircle(
                            color = accentColor.copy(alpha = 0.22f),
                            radius = w * 0.28f,
                            center = Offset(w * 0.5f, h * 0.39f),
                        )
                        drawCircle(
                            color = accentColor,
                            radius = w * (0.14f + 0.03f * pulse),
                            center = Offset(w * 0.5f, h * 0.39f),
                        )
                        drawRoundRect(
                            color = soft,
                            topLeft = Offset(w * 0.12f, h * 0.60f),
                            size = Size(w * 0.76f, h * 0.08f),
                            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        )
                    }
                }

                // Bottom caption & beat timeline bar
                drawRoundRect(
                    color = mid,
                    topLeft = Offset(0f, h * 0.78f),
                    size = Size(w * 0.72f, 5.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                )
                drawRoundRect(
                    color = soft,
                    topLeft = Offset(0f, h * 0.90f),
                    size = Size(w, 4.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
                drawRoundRect(
                    color = accentColor,
                    topLeft = Offset(0f, h * 0.90f),
                    size = Size(w * (0.30f + 0.50f * pulse), 4.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
            }

            // Clean top pill label
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = StudioSurface.copy(alpha = 0.16f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
            ) {
                Text(
                    text = tagText,
                    color = StudioSurface,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                )
            }
        }
    }
}
