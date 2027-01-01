package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.data.ApiGateway
import com.example.i18n.LocalLanguageState
import com.example.ui.components.RadialCapsuleLoader
import com.example.ui.components.RadialLoaderState
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioErrorBg
import com.example.ui.theme.StudioErrorShake
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioInkWave
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

private enum class AuthTab {
    SIGN_IN,
    SIGN_UP,
}

private enum class AuthActionState {
    IDLE,
    CONNECTING,
    VERIFIED,
    ERROR,
}

@Composable
fun AuthScreen(
    onAuthVerified: () -> Unit,
    onOpenLanguageSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    DisposableEffect(view) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val prevLightStatus = controller?.isAppearanceLightStatusBars ?: true
        val prevLightNav = controller?.isAppearanceLightNavigationBars ?: true
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = true
        onDispose {
            controller?.isAppearanceLightStatusBars = prevLightStatus
            controller?.isAppearanceLightNavigationBars = prevLightNav
        }
    }

    var activeTab by remember { mutableStateOf(AuthTab.SIGN_IN) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf(false) }
    var authState by remember { mutableStateOf(AuthActionState.IDLE) }
    var lastProvider by remember { mutableStateOf("google") }
    var errorMessage by remember { mutableStateOf("") }

    fun triggerAuth(provider: String) {
        if (authState == AuthActionState.CONNECTING || authState == AuthActionState.VERIFIED) return
        if (provider == "email") {
            val trimmed = email.trim()
            if (!trimmed.contains("@") || !trimmed.contains(".")) {
                emailError = true
                return
            }
        }
        emailError = false
        lastProvider = provider
        authState = AuthActionState.CONNECTING
        errorMessage = ""

        scope.launch {
            if (provider == "guest") {
                authState = AuthActionState.VERIFIED
                delay(450L)
                onAuthVerified()
                return@launch
            }
            if (!ApiGateway.isConfigured) {
                // Allow browsing live public catalog cleanly when Supabase env vars aren't injected yet
                authState = AuthActionState.VERIFIED
                delay(450L)
                onAuthVerified()
                return@launch
            }
            val result = when (provider) {
                "email" -> if (activeTab == AuthTab.SIGN_UP) {
                    ApiGateway.signUpWithEmail(fullName, email, email.trim())
                } else {
                    ApiGateway.signInWithEmail(email, email.trim())
                }
                else -> Result.success(true)
            }
            result
                .onSuccess { ok ->
                    if (ok) {
                        authState = AuthActionState.VERIFIED
                        delay(600L)
                        onAuthVerified()
                    } else {
                        errorMessage = langState.t("loader.slow_retry_msg")
                        authState = AuthActionState.ERROR
                    }
                }
                .onFailure {
                    errorMessage = langState.t("loader.slow_retry_msg")
                    authState = AuthActionState.ERROR
                }
        }
    }

    val waveTransition = rememberInfiniteTransition(label = "auth_waves")
    val wavePhase by waveTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioInk)
            .testTag("auth_screen"),
    ) {
        // Dark Hero with 2 subtle layered curved vector waves
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 216.dp),
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val phase = wavePhase * 2f * PI.toFloat()

                // Wave layer 1 (deeper #1F1F1D)
                val wave1 = Path().apply {
                    moveTo(0f, h)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = w * i / steps
                        val nx = x / w
                        val y = h * 0.56f +
                            sin(nx * 2f * PI.toFloat() + phase) * 10.dp.toPx() +
                            (nx - 0.5f) * 16.dp.toPx()
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wave1, color = StudioInkWave)

                // Wave layer 2 (lighter soft wave crest near bottom overlap)
                val wave2 = Path().apply {
                    moveTo(0f, h)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = w * i / steps
                        val nx = x / w
                        val y = h * 0.72f +
                            sin(nx * 2.4f * PI.toFloat() - phase + 1.2f) * 8.dp.toPx()
                        lineTo(x, y)
                    }
                    lineTo(w, h)
                    close()
                }
                drawPath(wave2, color = StudioSurface.copy(alpha = 0.055f))

                // Subtle vermilion accent hairline curve
                val accentLine = Path().apply {
                    val steps = 40
                    for (i in 0..steps) {
                        val x = w * i / steps
                        val nx = x / w
                        val y = h * 0.56f +
                            sin(nx * 2f * PI.toFloat() + phase) * 10.dp.toPx() +
                            (nx - 0.5f) * 16.dp.toPx()
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    accentLine,
                    color = StudioBrand.copy(alpha = 0.35f),
                    style = Stroke(width = 1.5.dp.toPx()),
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 44.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp),
            ) {
                // Brand row + compact language switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StudioBrand),
                            contentAlignment = Alignment.Center,
                        ) {
                            Canvas(modifier = Modifier.size(20.dp)) {
                                val cw = size.width
                                val ch = size.height
                                drawRoundRect(
                                    color = StudioSurface,
                                    topLeft = Offset(cw * 0.06f, ch * 0.14f),
                                    size = Size(cw * 0.88f, ch * 0.72f),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                                    style = Stroke(width = 1.6.dp.toPx()),
                                )
                                val tri = Path().apply {
                                    moveTo(cw * 0.38f, ch * 0.30f)
                                    lineTo(cw * 0.70f, ch * 0.50f)
                                    lineTo(cw * 0.38f, ch * 0.70f)
                                    close()
                                }
                                drawPath(tri, color = StudioSurface)
                            }
                        }
                        Text(
                            text = langState.t("common.app_title"),
                            color = StudioSurface,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Surface(
                        onClick = onOpenLanguageSheet,
                        shape = RoundedCornerShape(10.dp),
                        color = StudioInkWave,
                        border = BorderStroke(1.dp, StudioSurface.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .widthIn(max = 128.dp)
                            .testTag("auth_language_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Language,
                                contentDescription = langState.t("common.language"),
                                tint = StudioSurface.copy(alpha = 0.8f),
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = langState.lang.nativeLabel,
                                color = StudioSurface,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // Animated Hero Heading
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    AnimatedContent(
                        targetState = activeTab,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically { it / 3 }) togetherWith
                                (fadeOut(tween(160)) + slideOutVertically { -it / 3 })
                        },
                        label = "auth_hero_title",
                    ) { tab ->
                        Text(
                            text = langState.t(
                                if (tab == AuthTab.SIGN_IN) "login.welcome" else "auth.create_account",
                            ),
                            color = StudioSurface,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 32.sp,
                        )
                    }
                    Text(
                        text = langState.t("login.tagline"),
                        color = StudioSurface.copy(alpha = 0.72f),
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                }
            }
        }

        // Overlapping Rounded-Top (28dp) White Bottom Sheet
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .offset(y = (-24).dp),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = StudioSurface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 22.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Sliding Sign In | Sign Up Segmented Pill Toggle
                AuthSegmentedToggle(
                    activeTab = activeTab,
                    enabled = authState == AuthActionState.IDLE || authState == AuthActionState.ERROR,
                    onSelect = {
                        activeTab = it
                        emailError = false
                        if (authState == AuthActionState.ERROR) {
                            authState = AuthActionState.IDLE
                        }
                    },
                )

                // Main Sheet Content: Idle Form OR Inline RadialLoader / VerifiedBurst / Error
                AnimatedContent(
                    targetState = authState,
                    transitionSpec = {
                        fadeIn(tween(240)) togetherWith fadeOut(tween(180))
                    },
                    label = "auth_action_state",
                ) { state ->
                    when (state) {
                        AuthActionState.CONNECTING -> {
                            AuthStatusPanel(
                                loaderState = RadialLoaderState.LOADING,
                                message = langState.t("login.connecting"),
                                isError = false,
                                onRetry = null,
                            )
                        }

                        AuthActionState.VERIFIED -> {
                            AuthStatusPanel(
                                loaderState = RadialLoaderState.SUCCESS,
                                message = langState.t("auth.verified"),
                                isError = false,
                                onRetry = null,
                            )
                        }

                        AuthActionState.ERROR -> {
                            AuthStatusPanel(
                                loaderState = RadialLoaderState.ERROR,
                                message = errorMessage.ifBlank { langState.t("loader.slow_retry_msg") },
                                isError = true,
                                onRetry = { triggerAuth(lastProvider) },
                            )
                        }

                        AuthActionState.IDLE -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                // Primary Continue with Google Button (>= 52dp)
                                Button(
                                    onClick = { triggerAuth("google") },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = StudioBrand,
                                        contentColor = StudioSurface,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp)
                                        .testTag("auth_google_button"),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(CircleShape)
                                            .background(StudioSurface),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "G",
                                            color = StudioInk,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = langState.t("login.continue_google"),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        textAlign = TextAlign.Center,
                                    )
                                }

                                // Optional collapsible Name / Email fields in Sign Up mode
                                AnimatedVisibility(
                                    visible = activeTab == AuthTab.SIGN_UP,
                                    enter = expandVertically(tween(240)) + fadeIn(tween(200)),
                                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150)),
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        OutlinedTextField(
                                            value = fullName,
                                            onValueChange = { fullName = it },
                                            singleLine = true,
                                            label = { Text(langState.t("auth.name_label")) },
                                            placeholder = { Text(langState.t("auth.name_placeholder")) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.PersonOutline,
                                                    contentDescription = null,
                                                    tint = StudioMuted,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = StudioInk,
                                                unfocusedBorderColor = StudioBorder,
                                                focusedContainerColor = StudioCanvas,
                                                unfocusedContainerColor = StudioCanvas,
                                                focusedTextColor = StudioInk,
                                                unfocusedTextColor = StudioInk,
                                                focusedLabelColor = StudioInk,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_name_input"),
                                        )

                                        OutlinedTextField(
                                            value = email,
                                            onValueChange = {
                                                email = it
                                                emailError = false
                                            },
                                            singleLine = true,
                                            isError = emailError,
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                            label = { Text(langState.t("auth.email_label")) },
                                            placeholder = { Text(langState.t("auth.email_placeholder")) },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.MailOutline,
                                                    contentDescription = null,
                                                    tint = if (emailError) StudioErrorShake else StudioMuted,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            },
                                            supportingText = if (emailError) {
                                                {
                                                    Text(
                                                        text = langState.t("auth.invalid_email"),
                                                        color = StudioErrorShake,
                                                        fontSize = 11.sp,
                                                    )
                                                }
                                            } else {
                                                null
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = StudioInk,
                                                unfocusedBorderColor = StudioBorder,
                                                errorBorderColor = StudioErrorShake,
                                                focusedContainerColor = StudioCanvas,
                                                unfocusedContainerColor = StudioCanvas,
                                                focusedTextColor = StudioInk,
                                                unfocusedTextColor = StudioInk,
                                                focusedLabelColor = StudioInk,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("auth_email_input"),
                                        )

                                        OutlinedButton(
                                            onClick = { triggerAuth("email") },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, StudioInk),
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = StudioSurface,
                                                contentColor = StudioInk,
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 50.dp)
                                                .testTag("auth_email_submit_button"),
                                        ) {
                                            Text(
                                                text = langState.t("auth.continue_email"),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = StudioBorder,
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )

                                // Subtle Guest (Demo) Link Button (>= 48dp)
                                TextButton(
                                    onClick = { triggerAuth("guest") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("auth_guest_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.PlayArrow,
                                        contentDescription = null,
                                        tint = StudioInk,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = langState.t("login.continue_guest"),
                                        color = StudioInk,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthSegmentedToggle(
    activeTab: AuthTab,
    enabled: Boolean,
    onSelect: (AuthTab) -> Unit,
) {
    val langState = LocalLanguageState.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = StudioCanvas,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp),
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
        ) {
            val halfWidth = maxWidth / 2f
            val indicatorOffset by animateDpAsState(
                targetValue = if (activeTab == AuthTab.SIGN_IN) 0.dp else halfWidth,
                animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
                label = "auth_tab_pill",
            )

            // Sliding white active pill
            Surface(
                modifier = Modifier
                    .width(halfWidth)
                    .fillMaxHeight()
                    .offset(x = indicatorOffset),
                shape = RoundedCornerShape(10.dp),
                color = StudioSurface,
                shadowElevation = 2.dp,
            ) {}

            Row(modifier = Modifier.fillMaxSize()) {
                AuthTab.entries.forEach { tab ->
                    val selected = tab == activeTab
                    val label = langState.t(
                        if (tab == AuthTab.SIGN_IN) "auth.sign_in" else "auth.sign_up",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(
                                enabled = enabled,
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onSelect(tab) },
                            )
                            .testTag(if (tab == AuthTab.SIGN_IN) "auth_tab_sign_in" else "auth_tab_sign_up"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = label,
                            color = if (selected) StudioInk else StudioMuted,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
private fun AuthStatusPanel(
    loaderState: RadialLoaderState,
    message: String,
    isError: Boolean,
    onRetry: (() -> Unit)?,
) {
    val langState = LocalLanguageState.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isError) StudioErrorBg else StudioCanvas,
        border = BorderStroke(
            1.dp,
            when {
                isError -> StudioErrorShake.copy(alpha = 0.35f)
                loaderState == RadialLoaderState.SUCCESS -> StudioSuccess.copy(alpha = 0.35f)
                else -> StudioBorder
            },
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("auth_status_panel"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            RadialCapsuleLoader(
                state = loaderState,
                size = 58.dp,
            )

            Text(
                text = message,
                color = when {
                    isError -> StudioErrorShake
                    loaderState == RadialLoaderState.SUCCESS -> StudioSuccess
                    else -> StudioInk
                },
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            if (onRetry != null) {
                OutlinedButton(
                    onClick = onRetry,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioInk),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = StudioSurface,
                        contentColor = StudioInk,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("auth_retry_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = langState.t("loader.retry"),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}
