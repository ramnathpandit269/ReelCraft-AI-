package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioErrorBg
import com.example.ui.theme.StudioErrorShake
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private val ShimmerHighlight = Color(0xFFEFEFEA)

enum class RadialLoaderState {
    LOADING,
    SUCCESS,
    ERROR,
}

/**
 * Reusable pure Compose Canvas loader with 3 animated states:
 * - LOADING: 6 rounded radial capsules orbiting & breathing smoothly (60fps).
 * - SUCCESS: capsules pull inward into a solid #15803D verified circle with bouncing checkmark burst.
 * - ERROR: gentle horizontal shake in #DC2626.
 */
@Composable
fun RadialCapsuleLoader(
    state: RadialLoaderState = RadialLoaderState.LOADING,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    capsuleColor: Color = StudioBrand,
    successColor: Color = StudioSuccess,
    errorColor: Color = StudioErrorShake,
) {
    val transition = rememberInfiniteTransition(label = "radial_capsule_orbit")
    val orbitDeg by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "orbit_deg",
    )
    val breathePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "breathe_phase",
    )

    val collapseProgress = remember { Animatable(0f) }
    val badgeScale = remember { Animatable(0f) }
    val checkProgress = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(state) {
        when (state) {
            RadialLoaderState.LOADING -> {
                launch { collapseProgress.snapTo(0f) }
                launch { badgeScale.snapTo(0f) }
                launch { checkProgress.snapTo(0f) }
                launch { burstProgress.snapTo(0f) }
                launch { shakeOffset.snapTo(0f) }
            }

            RadialLoaderState.SUCCESS -> {
                shakeOffset.snapTo(0f)
                collapseProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                )
                launch {
                    badgeScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    )
                }
                launch {
                    burstProgress.snapTo(0f)
                    burstProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
                    )
                }
                delay(80L)
                checkProgress.snapTo(0f)
                checkProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
                )
            }

            RadialLoaderState.ERROR -> {
                launch { collapseProgress.snapTo(0f) }
                launch { badgeScale.snapTo(0f) }
                launch { checkProgress.snapTo(0f) }
                launch { burstProgress.snapTo(0f) }
                val offsets = listOf(-10f, 10f, -7f, 7f, -4f, 4f, 0f)
                for (dx in offsets) {
                    shakeOffset.animateTo(
                        targetValue = dx,
                        animationSpec = tween(durationMillis = 55, easing = FastOutSlowInEasing),
                    )
                }
            }
        }
    }

    val checkPath = remember { Path() }
    val drawnCheckPath = remember { Path() }
    val pathMeasure = remember { PathMeasure() }

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                translationX = shakeOffset.value.dp.toPx()
            },
    ) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val minDim = minOf(w, h)
        val cProg = collapseProgress.value

        // Draw 6 orbiting radial capsules while loading / error / collapsing
        if (cProg < 0.99f) {
            val activeColor = if (state == RadialLoaderState.ERROR) errorColor else capsuleColor
            val count = 6
            val baseOrbitRadius = minDim * 0.27f * (1f - cProg)
            val capsuleW = minDim * 0.145f * (1f - 0.35f * cProg)
            val baseCapsuleH = minDim * 0.30f * (1f - 0.45f * cProg)
            val rotation = if (state == RadialLoaderState.ERROR) 0f else orbitDeg

            rotate(degrees = rotation, pivot = Offset(cx, cy)) {
                for (i in 0 until count) {
                    val angle = i * (360f / count)
                    val wave = 0.5f + 0.5f * sin(breathePhase * 2f * PI.toFloat() - i * 0.9f)
                    val breathOffset = if (state == RadialLoaderState.ERROR) 0f else (wave - 0.5f) * minDim * 0.08f
                    val capH = baseCapsuleH * if (state == RadialLoaderState.ERROR) 0.92f else (0.76f + 0.32f * wave)
                    val alpha = if (state == RadialLoaderState.ERROR) {
                        0.72f + 0.28f * (i % 2)
                    } else {
                        (0.45f + 0.55f * wave) * (1f - cProg)
                    }

                    rotate(degrees = angle, pivot = Offset(cx, cy)) {
                        drawRoundRect(
                            color = activeColor.copy(alpha = alpha.coerceIn(0f, 1f)),
                            topLeft = Offset(
                                x = cx - capsuleW / 2f,
                                y = cy - baseOrbitRadius - breathOffset - capH / 2f,
                            ),
                            size = Size(capsuleW, capH),
                            cornerRadius = CornerRadius(capsuleW / 2f, capsuleW / 2f),
                        )
                    }
                }
            }
        }

        // Subtle outward success ring burst
        val bProg = burstProgress.value
        if (bProg > 0f && bProg < 1f) {
            drawCircle(
                color = successColor.copy(alpha = (1f - bProg) * 0.45f),
                radius = minDim * (0.34f + 0.16f * bProg),
                center = Offset(cx, cy),
                style = Stroke(width = (minDim * 0.06f * (1f - bProg)).coerceAtLeast(1f)),
            )
        }

        // Solid verified circle + animated drawn checkmark
        val scale = badgeScale.value
        if (scale > 0.01f) {
            val circleRadius = minDim * 0.38f * scale
            drawCircle(
                color = successColor,
                radius = circleRadius,
                center = Offset(cx, cy),
            )

            val cp = checkProgress.value
            if (cp > 0.01f) {
                val r = minDim * 0.38f
                checkPath.reset()
                checkPath.moveTo(cx - r * 0.44f, cy + r * 0.02f)
                checkPath.lineTo(cx - r * 0.12f, cy + r * 0.34f)
                checkPath.lineTo(cx + r * 0.46f, cy - r * 0.30f)

                pathMeasure.setPath(checkPath, forceClosed = false)
                drawnCheckPath.reset()
                pathMeasure.getSegment(0f, pathMeasure.length * cp, drawnCheckPath, startWithMoveTo = true)

                drawPath(
                    path = drawnCheckPath,
                    color = StudioSurface,
                    style = Stroke(
                        width = (minDim * 0.095f).coerceAtLeast(2.dp.toPx()),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round,
                    ),
                )
            }
        }
    }
}

/**
 * Full studio card loader built on RadialCapsuleLoader.
 * Rotates helpful tips every 2.5s and transitions into ERROR shake + Retry button after 5s.
 */
@Composable
fun RadialCapsuleFullState(
    modifier: Modifier = Modifier,
    slowNetworkThresholdMs: Long = 5000L,
    tipRotationMs: Long = 2500L,
    forceSlowState: Boolean = false,
    onRetry: (() -> Unit)? = null,
) {
    val langState = LocalLanguageState.current
    val tips = remember {
        listOf(
            "loader.tip_preparing",
            "loader.tip_matching",
            "loader.tip_almost",
        )
    }
    var tipIndex by remember { mutableIntStateOf(0) }
    var isSlowNetwork by remember(forceSlowState) { mutableStateOf(forceSlowState) }

    LaunchedEffect(tipRotationMs, isSlowNetwork) {
        if (!isSlowNetwork) {
            while (true) {
                delay(tipRotationMs)
                tipIndex = (tipIndex + 1) % tips.size
            }
        }
    }

    LaunchedEffect(slowNetworkThresholdMs, forceSlowState) {
        if (!forceSlowState) {
            isSlowNetwork = false
            delay(slowNetworkThresholdMs)
            isSlowNetwork = true
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .testTag("radial_loader_full"),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, if (isSlowNetwork) StudioErrorShake.copy(alpha = 0.35f) else StudioBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            RadialCapsuleLoader(
                state = if (isSlowNetwork) RadialLoaderState.ERROR else RadialLoaderState.LOADING,
                size = 54.dp,
            )

            if (isSlowNetwork) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioErrorBg,
                    border = BorderStroke(1.dp, StudioErrorShake.copy(alpha = 0.35f)),
                    modifier = Modifier.testTag("slow_network_badge"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WifiOff,
                            contentDescription = null,
                            tint = StudioErrorShake,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = langState.t("loader.slow_retry_msg"),
                            color = StudioInk,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 16.sp,
                        )
                    }
                }

                if (onRetry != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = {
                            isSlowNetwork = false
                            onRetry()
                        },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioInk),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = StudioCanvas,
                            contentColor = StudioInk,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("loader_retry_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = langState.t("loader.retry"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            } else {
                AnimatedContent(
                    targetState = tips[tipIndex],
                    transitionSpec = {
                        fadeIn(tween(260, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(200))
                    },
                    label = "radial_loader_tip",
                ) { tipKey ->
                    Text(
                        text = langState.t(tipKey),
                        color = StudioInk,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                    )
                }
            }
        }
    }
}

/**
 * Reusable shimmer box for card placeholders.
 */
@Composable
fun ShimmerBlock(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(4.dp),
) {
    Box(modifier = modifier.shimmerBlock(shape))
}

/**
 * Lightweight warm-gray shimmer modifier (#E5E5E0 -> #EFEFEA) for skeleton cards.
 */
fun Modifier.shimmerBlock(shape: Shape = RoundedCornerShape(4.dp)): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "studio_shimmer")
    val shift by transition.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer_shift",
    )

    clip(shape).drawBehind {
        val width = size.width.coerceAtLeast(1f)
        val brushWidth = width * 0.7f
        val startX = shift * width - brushWidth / 2f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(StudioBorder, ShimmerHighlight, StudioBorder),
                start = Offset(startX, 0f),
                end = Offset(startX + brushWidth, size.height * 0.35f),
            ),
        )
    }
}
