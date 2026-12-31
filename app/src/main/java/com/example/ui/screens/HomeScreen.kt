package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApiGateway
import com.example.i18n.LocalLanguageState
import com.example.model.CategoryId
import com.example.model.CategoryMeta
import com.example.model.LanguageCode
import com.example.model.TemplateItem
import com.example.ui.components.CategoryStrip
import com.example.ui.components.RadialCapsuleFullState
import com.example.ui.components.ReferralBanner
import com.example.ui.components.TemplateCard
import com.example.ui.components.TemplatePreviewSheet
import com.example.ui.components.shimmerBlock
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSurface

@Composable
fun HomeScreen(
    onUseTemplate: (TemplateItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    var categories by remember { mutableStateOf<List<CategoryMeta>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf<CategoryId?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var templates by remember { mutableStateOf<List<TemplateItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    var retryTick by remember { mutableIntStateOf(0) }
    var previewTemplate by remember { mutableStateOf<TemplateItem?>(null) }

    LaunchedEffect(Unit) {
        ApiGateway.getCategories().onSuccess { categories = it }
    }

    LaunchedEffect(selectedCategory, retryTick) {
        isLoading = true
        loadError = false
        ApiGateway.getTemplates(selectedCategory)
            .onSuccess { templates = it }
            .onFailure {
                templates = emptyList()
                loadError = true
            }
        isLoading = false
    }

    val filteredTemplates = remember(templates, searchQuery, langState.lang) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            templates
        } else {
            templates.filter { tpl ->
                tpl.localizedTitle(langState.lang).lowercase().contains(q) ||
                    tpl.localizedTitle(LanguageCode.EN).lowercase().contains(q) ||
                    tpl.localizedSubtitle(langState.lang).lowercase().contains(q) ||
                    tpl.category.wireId.contains(q)
            }
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
        contentPadding = PaddingValues(top = 12.dp, bottom = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Heading
        item(span = { GridItemSpan(maxLineSpan) }, key = "header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = langState.t("home.heading"),
                    color = StudioInk,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 26.sp,
                )
                Text(
                    text = langState.t("home.subheading"),
                    color = StudioMuted,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                )
            }
        }

        // Compact Search Bar
        item(span = { GridItemSpan(maxLineSpan) }, key = "search") {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                singleLine = true,
                placeholder = {
                    Text(
                        text = langState.t("home.search_placeholder"),
                        color = StudioMuted,
                        fontSize = 13.sp,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = StudioMuted,
                        modifier = Modifier.size(20.dp),
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.testTag("clear_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = langState.t("home.clear_search"),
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
                    .padding(horizontal = 12.dp)
                    .heightIn(min = 52.dp)
                    .testTag("home_search_input"),
            )
        }

        // Referral Banner
        item(span = { GridItemSpan(maxLineSpan) }, key = "referral") {
            ReferralBanner(modifier = Modifier.padding(horizontal = 12.dp))
        }

        // Category Filter Strip
        item(span = { GridItemSpan(maxLineSpan) }, key = "categories") {
            CategoryStrip(
                categories = categories,
                selected = selectedCategory,
                onSelect = { selectedCategory = it },
            )
        }

        // Grid Content: Skeleton / Error / Empty / Cards
        if (isLoading) {
            items(4, key = { "skeleton_$it" }) { idx ->
                val isStart = idx % 2 == 0
                SkeletonTemplateCard(
                    modifier = Modifier.padding(
                        start = if (isStart) 12.dp else 0.dp,
                        end = if (isStart) 0.dp else 12.dp,
                    ),
                )
            }
        } else if (loadError) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "error_loader") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    RadialCapsuleFullState(
                        forceSlowState = true,
                        onRetry = { retryTick++ },
                    )
                }
            }
        } else if (filteredTemplates.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "empty") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = langState.t("home.empty_title"),
                            color = StudioInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                        )
                        Button(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = null
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StudioInk,
                                contentColor = StudioSurface,
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("reset_filter_button"),
                        ) {
                            Text(
                                text = langState.t("home.empty_reset"),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                }
            }
        } else {
            items(
                count = filteredTemplates.size,
                key = { filteredTemplates[it].id },
            ) { idx ->
                val tpl = filteredTemplates[idx]
                val isStart = idx % 2 == 0
                TemplateCard(
                    template = tpl,
                    onPreview = { previewTemplate = it },
                    onUse = onUseTemplate,
                    modifier = Modifier.padding(
                        start = if (isStart) 12.dp else 0.dp,
                        end = if (isStart) 0.dp else 12.dp,
                    ),
                )
            }
        }
    }

    val activePreview = previewTemplate
    if (activePreview != null) {
        TemplatePreviewSheet(
            template = activePreview,
            onDismiss = { previewTemplate = null },
            onUseTemplate = { chosen ->
                previewTemplate = null
                onUseTemplate(chosen)
            },
        )
    }
}

@Composable
private fun SkeletonTemplateCard(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(9f / 16f)
                    .shimmerBlock(RoundedCornerShape(10.dp)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(14.dp)
                    .shimmerBlock(RoundedCornerShape(4.dp)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.55f)
                    .height(11.dp)
                    .shimmerBlock(RoundedCornerShape(4.dp)),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .shimmerBlock(RoundedCornerShape(10.dp)),
            )
        }
    }
}
