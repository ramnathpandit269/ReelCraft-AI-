package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.i18n.LocalLanguageState
import com.example.ui.components.RadialCapsuleLoader
import com.example.ui.components.RadialLoaderState
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    val view = LocalView.current

    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars ?: true
        val prevLightNav = controller?.isAppearanceLightNavigationBars ?: true
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLightStatus
            controller?.isAppearanceLightNavigationBars = prevLightNav
        }
    }

    // Solid #E14D2A launch frame -> crisp geometric film-play mark spring overshoot -> exit
    val markScale = remember { Animatable(0.35f) }
    val markAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textShiftY = remember { Animatable(16f) }

    LaunchedEffect(Unit) {
        delay(220L)
        launch {
            markAlpha.animateTo(1f, tween(durationMillis = 180))
        }
        launch {
            markScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = 0.52f, // Crisp overshoot bounce
                    stiffness = Spring.StiffnessMediumLow,
                ),
            )
        }
        delay(260L)
        launch {
            textAlpha.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
        launch {
            textShiftY.animateTo(0f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
        }
        delay(820L)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioBrand)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 32.dp),
        ) {
            // Geometric film-play mark with spring overshoot
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .graphicsLayer {
                        scaleX = markScale.value
                        scaleY = markScale.value
                        alpha = markAlpha.value
                    }
                    .clip(RoundedCornerShape(24.dp))
                    .background(StudioInk),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(modifier = Modifier.size(52.dp)) {
                    val w = size.width
                    val h = size.height

                    drawRoundRect(
                        color = StudioSurface,
                        topLeft = Offset(w * 0.08f, h * 0.14f),
                        size = Size(w * 0.84f, h * 0.72f),
                        cornerRadius = CornerRadius(7.dp.toPx(), 7.dp.toPx()),
                        style = Stroke(width = 2.6.dp.toPx()),
                    )

                    // Left sprocket bar accent
                    drawRoundRect(
                        color = StudioBrand,
                        topLeft = Offset(w * 0.24f, h * 0.31f),
                        size = Size(w * 0.10f, h * 0.38f),
                        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx()),
                    )

                    // Sharp geometric play aperture
                    val playPath = Path().apply {
                        moveTo(w * 0.44f, h * 0.30f)
                        lineTo(w * 0.74f, h * 0.50f)
                        lineTo(w * 0.44f, h * 0.70f)
                        close()
                    }
                    drawPath(playPath, color = StudioSurface)
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .graphicsLayer { translationY = textShiftY.value.dp.toPx() },
            ) {
                Text(
                    text = "ReelCraft",
                    color = StudioSurface,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.6).sp,
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioInk)
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = "AI",
                        color = StudioSurface,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = langState.t("splash.tagline"),
                color = StudioSurface.copy(alpha = 0.9f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .graphicsLayer { translationY = textShiftY.value.dp.toPx() },
            )
        }

        // Subtle white radial capsule ring at bottom
        RadialCapsuleLoader(
            state = RadialLoaderState.LOADING,
            size = 28.dp,
            capsuleColor = StudioSurface,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
                .alpha(textAlpha.value),
        )
    }
}
