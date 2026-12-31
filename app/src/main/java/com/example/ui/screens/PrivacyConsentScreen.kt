package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSuccessBorder
import com.example.ui.theme.StudioSurface

@Composable
fun PrivacyConsentScreen(
    onBack: () -> Unit,
    onGetStarted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    var consentChecked by remember { mutableStateOf(false) }

    val ctaContainer by animateColorAsState(
        targetValue = if (consentChecked) StudioBrand else StudioBorder,
        animationSpec = tween(220),
        label = "privacy_cta_bg",
    )
    val ctaContent by animateColorAsState(
        targetValue = if (consentChecked) StudioSurface else StudioMuted,
        animationSpec = tween(220),
        label = "privacy_cta_fg",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas)
            .statusBarsPadding()
            .testTag("privacy_consent_screen"),
    ) {
        OnboardingProgressHeader(
            step = 3,
            stepLabelKey = "onboard.step_3_of_3",
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                Text(
                    text = langState.t("onboard.privacy_title"),
                    color = StudioInk,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp,
                )
                Text(
                    text = langState.t("onboard.privacy_subtitle"),
                    color = StudioMuted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                )
            }

            PrivacyPointCard(
                icon = Icons.Outlined.PhoneAndroid,
                title = langState.t("onboard.privacy_pt1_title"),
                description = langState.t("onboard.privacy_pt1_desc"),
            )
            PrivacyPointCard(
                icon = Icons.Outlined.CloudOff,
                title = langState.t("onboard.privacy_pt2_title"),
                description = langState.t("onboard.privacy_pt2_desc"),
            )
            PrivacyPointCard(
                icon = Icons.Outlined.AutoAwesome,
                title = langState.t("onboard.privacy_pt3_title"),
                description = langState.t("onboard.privacy_pt3_desc"),
            )
            PrivacyPointCard(
                icon = Icons.Outlined.DeleteOutline,
                title = langState.t("onboard.privacy_pt4_title"),
                description = langState.t("onboard.privacy_pt4_desc"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Mandatory Privacy Policy & Terms Checkbox Row (>= 48dp touch target)
            Surface(
                onClick = { consentChecked = !consentChecked },
                shape = RoundedCornerShape(12.dp),
                color = if (consentChecked) StudioSuccessBg else StudioSurface,
                border = BorderStroke(
                    width = if (consentChecked) 1.5.dp else 1.dp,
                    color = if (consentChecked) StudioSuccessBorder else StudioBorder,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("privacy_consent_checkbox_row"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = consentChecked,
                        onCheckedChange = { consentChecked = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = StudioSuccess,
                            uncheckedColor = StudioMuted,
                            checkmarkColor = StudioSurface,
                        ),
                        modifier = Modifier.testTag("privacy_consent_checkbox"),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = langState.t("onboard.privacy_agree_checkbox"),
                        color = StudioInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        lineHeight = 18.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Sticky Bottom Back & Get Started Buttons (>= 50dp)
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
                            .weight(0.9f)
                            .heightIn(min = 52.dp)
                            .testTag("onboard_privacy_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = langState.t("onboard.back"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Button(
                        onClick = onGetStarted,
                        enabled = consentChecked,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ctaContainer,
                            contentColor = ctaContent,
                            disabledContainerColor = ctaContainer,
                            disabledContentColor = ctaContent,
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .heightIn(min = 52.dp)
                            .testTag("onboard_get_started_button"),
                    ) {
                        Text(
                            text = langState.t("onboard.get_started"),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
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
private fun PrivacyPointCard(
    icon: ImageVector,
    title: String,
    description: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioSuccessBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = StudioSuccess,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    color = StudioInk,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 19.sp,
                )
                Text(
                    text = description,
                    color = StudioMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }
    }
}
