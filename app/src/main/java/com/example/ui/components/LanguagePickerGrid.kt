package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.i18n.LocalLanguageState
import com.example.model.LanguageCode
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSurface

/**
 * Reusable searchable 2-column grid displaying all 12 Indian app languages.
 * Used in both LanguageSetupScreen and the global Language Picker sheet.
 */
@Composable
fun LanguagePickerGrid(
    selected: LanguageCode,
    onSelect: (LanguageCode) -> Unit,
    modifier: Modifier = Modifier,
    tagPrefix: String = "lang_grid",
) {
    val langState = LocalLanguageState.current
    var query by remember { mutableStateOf("") }

    val filtered = remember(query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) {
            LanguageCode.entries
        } else {
            LanguageCode.entries.filter {
                it.nativeLabel.lowercase().contains(q) ||
                    it.englishLabel.lowercase().contains(q) ||
                    it.code.contains(q)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            placeholder = {
                Text(
                    text = langState.t("lang.search_placeholder"),
                    color = StudioMuted,
                    fontSize = 13.sp,
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    tint = StudioMuted,
                    modifier = Modifier.size(18.dp),
                )
            },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { query = "" },
                        modifier = Modifier.testTag("${tagPrefix}_clear_search"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = langState.t("common.close"),
                            tint = StudioMuted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            },
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = StudioSurface,
                unfocusedContainerColor = StudioSurface,
                focusedBorderColor = StudioInk,
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = StudioInk,
                unfocusedTextColor = StudioInk,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("${tagPrefix}_search"),
        )

        if (filtered.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = langState.t("lang.no_results"),
                    color = StudioMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(16.dp),
                )
            }
        } else {
            val rows = remember(filtered) { filtered.chunked(2) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { option ->
                            LanguageGridCard(
                                option = option,
                                selected = option == selected,
                                onClick = { onSelect(option) },
                                tag = "${tagPrefix}_${option.code}",
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Box(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageGridCard(
    option: LanguageCode,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) StudioBrand else StudioBorder,
        animationSpec = tween(180),
        label = "lang_grid_border_${option.code}",
    )
    val bgColor by animateColorAsState(
        targetValue = if (selected) StudioBrandSoft else StudioSurface,
        animationSpec = tween(180),
        label = "lang_grid_bg_${option.code}",
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(if (selected) 1.6.dp else 1.dp, borderColor),
        modifier = modifier
            .heightIn(min = 60.dp)
            .testTag(tag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (option.isRtl) {
                        LayoutDirection.Rtl
                    } else {
                        LayoutDirection.Ltr
                    },
                ) {
                    Text(
                        text = option.nativeLabel,
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = if (option.isRtl) "${option.englishLabel} · RTL" else option.englishLabel,
                    color = StudioMuted,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (selected) StudioBrand else StudioCanvas),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = null,
                        tint = StudioSurface,
                        modifier = Modifier.size(13.dp),
                    )
                }
            }
        }
    }
}
