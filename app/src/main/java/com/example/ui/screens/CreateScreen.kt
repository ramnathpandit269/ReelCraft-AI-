package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApiGateway
import com.example.data.MediaThumbHelper
import com.example.i18n.LocalLanguageState
import com.example.model.BrandKit
import com.example.model.CreateMode
import com.example.model.ReelDraft
import com.example.model.ReelDraftState
import com.example.model.RenderStage
import com.example.model.SlotMediaItem
import com.example.model.TemplateItem
import com.example.model.buildSlotsForTemplate
import com.example.ui.components.BrandKitEditorSheet
import com.example.ui.components.MediaThumbBox
import com.example.ui.components.PreRenderCheckSheet
import com.example.ui.components.ProCreateControlsCard
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSuccessBg
import com.example.ui.theme.StudioSuccessBorder
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.launch

@Composable
fun CreateScreen(
    selectedTemplate: TemplateItem?,
    brandKit: BrandKit,
    onSaveBrandKit: (BrandKit) -> Unit,
    onBrowseTemplates: () -> Unit,
    onRenderFinished: (ReelDraft) -> Unit,
    onOpenMyReels: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langState = LocalLanguageState.current

    val activeTemplate = selectedTemplate
    if (activeTemplate == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(StudioCanvas)
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = langState.t("create.no_template_title"),
                        color = StudioInk,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = langState.t("create.no_template_sub"),
                        color = StudioMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                    )
                    Button(
                        onClick = onBrowseTemplates,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("create_browse_live_templates"),
                    ) {
                        Text(
                            text = langState.t("create.browse_live_templates"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
        return
    }

    var draft by remember(activeTemplate.id) {
        mutableStateOf(
            ReelDraftState(
                selectedTemplate = activeTemplate,
                mode = CreateMode.PHOTOS,
                slots = buildSlotsForTemplate(activeTemplate),
                scriptText = "",
                estimatedCostInr = if (activeTemplate.isFreeStarter) 0 else activeTemplate.priceCredits,
                isConfirmed = false,
                brandKitEnabled = brandKit.hasContent,
                offerShopName = brandKit.businessName,
            ),
        )
    }

    var showModeGrid by remember(selectedTemplate?.id) {
        mutableStateOf(selectedTemplate == null)
    }
    var cameraNotice by remember { mutableStateOf<String?>(null) }
    var targetSlotIndex by remember { mutableIntStateOf(0) }
    var showPreRenderSheet by remember { mutableStateOf(false) }
    var showBrandKitSheet by remember { mutableStateOf(false) }
    var isRendering by remember { mutableStateOf(false) }
    var renderStage by remember { mutableStateOf<RenderStage?>(null) }

    fun applyMediaToSlot(slotIdx: Int, uri: Uri, isVideo: Boolean) {
        scope.launch {
            val thumb = MediaThumbHelper.loadThumbnail(context, uri, isVideo)
            draft = draft.copy(
                slots = draft.slots.mapIndexed { idx, slot ->
                    if (idx == slotIdx) {
                        slot.copy(uri = uri, isVideo = isVideo, bitmapThumb = thumb)
                    } else {
                        slot
                    }
                },
            )
        }
    }

    val singlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri).orEmpty()
            val isVideo = mime.startsWith("video/") || draft.mode == CreateMode.VIDEO_CLIPS
            applyMediaToSlot(targetSlotIndex, uri, isVideo)
        }
    }

    val multiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8),
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val updated = draft.slots.toMutableList()
                uris.take(updated.size).forEachIndexed { idx, uri ->
                    val mime = context.contentResolver.getType(uri).orEmpty()
                    val isVideo = mime.startsWith("video/") || draft.mode == CreateMode.VIDEO_CLIPS
                    val thumb = MediaThumbHelper.loadThumbnail(context, uri, isVideo)
                    updated[idx] = updated[idx].copy(
                        uri = uri,
                        isVideo = isVideo,
                        bitmapThumb = thumb,
                    )
                }
                draft = draft.copy(slots = updated)
            }
        }
    }

    val videoCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val capturedUri = result.data?.data
            if (capturedUri != null) {
                cameraNotice = null
                applyMediaToSlot(0, capturedUri, true)
                showModeGrid = false
            }
        }
    }

    fun launchCameraCapture() {
        val intent = Intent(MediaStore.ACTION_VIDEO_CAPTURE)
        if (intent.resolveActivity(context.packageManager) == null) {
            cameraNotice = langState.t("create.camera_fallback")
            showModeGrid = false
            return
        }
        try {
            cameraNotice = null
            videoCaptureLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            cameraNotice = langState.t("create.camera_fallback")
            showModeGrid = false
        } catch (_: SecurityException) {
            cameraNotice = langState.t("create.camera_fallback")
            showModeGrid = false
        }
    }

    fun swapWithNext(slotIdx: Int) {
        if (draft.slots.size < 2) return
        val nextIdx = (slotIdx + 1) % draft.slots.size
        val mutable = draft.slots.toMutableList()
        val a = mutable[slotIdx]
        val b = mutable[nextIdx]
        mutable[slotIdx] = a.copy(
            uri = b.uri,
            isVideo = b.isVideo,
            bitmapThumb = b.bitmapThumb,
            removeBgEnabled = b.removeBgEnabled,
        )
        mutable[nextIdx] = b.copy(
            uri = a.uri,
            isVideo = a.isVideo,
            bitmapThumb = a.bitmapThumb,
            removeBgEnabled = a.removeBgEnabled,
        )
        draft = draft.copy(slots = mutable)
        Toast.makeText(context, langState.t("create.swapped_toast"), Toast.LENGTH_SHORT).show()
    }

    fun toggleRemoveBg(slotIdx: Int) {
        draft = draft.copy(
            slots = draft.slots.mapIndexed { idx, slot ->
                if (idx == slotIdx) slot.copy(removeBgEnabled = !slot.removeBgEnabled) else slot
            },
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header + Selected Template Strip
            item(key = "header") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurface,
                    border = BorderStroke(1.dp, StudioBorder),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = langState.t("create.heading"),
                                    color = StudioInk,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = langState.t("create.subheading"),
                                    color = StudioMuted,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                )
                            }
                            if (!showModeGrid) {
                                OutlinedButton(
                                    onClick = { showModeGrid = true },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, StudioBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("change_mode_button"),
                                ) {
                                    Text(
                                        text = langState.t("create.change_mode"),
                                        color = StudioInk,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = StudioCanvas,
                            border = BorderStroke(1.dp, StudioBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                MediaThumbBox(
                                    imageUrl = activeTemplate.thumbnailUrl ?: activeTemplate.previewUrl,
                                    contentDescription = activeTemplate.localizedTitle(langState.lang),
                                    compact = true,
                                    modifier = Modifier.size(width = 48.dp, height = 74.dp),
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = langState.t("create.selected_label"),
                                        color = StudioSuccess,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Text(
                                        text = activeTemplate.localizedTitle(langState.lang),
                                        color = StudioInk,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        lineHeight = 19.sp,
                                        maxLines = 2,
                                    )
                                    val priceStr = if (draft.estimatedCostInr == 0) {
                                        langState.t("common.free")
                                    } else {
                                        "₹${draft.estimatedCostInr}"
                                    }
                                    Text(
                                        text = "${activeTemplate.slotCount} ${langState.t("home.slots_label")} · ${activeTemplate.durationSec}s · $priceStr",
                                        color = StudioMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                                OutlinedButton(
                                    onClick = onBrowseTemplates,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, StudioBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("change_template_button"),
                                ) {
                                    Text(
                                        text = langState.t("create.cta_browse"),
                                        color = StudioInk,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Camera fallback notice if emulator/device has no camera
            if (cameraNotice != null) {
                item(key = "camera_notice") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("camera_fallback_notice"),
                        shape = RoundedCornerShape(10.dp),
                        color = StudioBrandSoft,
                        border = BorderStroke(1.dp, StudioBrand),
                    ) {
                        Text(
                            text = cameraNotice.orEmpty(),
                            color = StudioInk,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }

            // Step A: 4-Option Mode Grid
            if (showModeGrid) {
                item(key = "mode_title") {
                    Text(
                        text = langState.t("create.choose_mode_title"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }

                item(key = "mode_grid") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ModeOptionCard(
                                mode = CreateMode.PHOTOS,
                                icon = Icons.Outlined.PhotoLibrary,
                                selected = draft.mode == CreateMode.PHOTOS,
                                onClick = {
                                    draft = draft.copy(mode = CreateMode.PHOTOS)
                                    cameraNotice = null
                                    showModeGrid = false
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ModeOptionCard(
                                mode = CreateMode.VIDEO_CLIPS,
                                icon = Icons.Outlined.VideoLibrary,
                                selected = draft.mode == CreateMode.VIDEO_CLIPS,
                                onClick = {
                                    draft = draft.copy(mode = CreateMode.VIDEO_CLIPS)
                                    cameraNotice = null
                                    showModeGrid = false
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ModeOptionCard(
                                mode = CreateMode.RECORD,
                                icon = Icons.Outlined.Videocam,
                                selected = draft.mode == CreateMode.RECORD,
                                onClick = {
                                    draft = draft.copy(mode = CreateMode.RECORD)
                                    launchCameraCapture()
                                },
                                modifier = Modifier.weight(1f),
                            )
                            ModeOptionCard(
                                mode = CreateMode.SCRIPT,
                                icon = Icons.Outlined.EditNote,
                                selected = draft.mode == CreateMode.SCRIPT,
                                onClick = {
                                    draft = draft.copy(mode = CreateMode.SCRIPT)
                                    cameraNotice = null
                                    showModeGrid = false
                                },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            } else {
                // Script Editor + Starter Chips (shown prominently in SCRIPT mode, compact otherwise)
                if (draft.mode == CreateMode.SCRIPT) {
                    item(key = "script_editor") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = StudioSurface,
                            border = BorderStroke(1.dp, StudioBorder),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = langState.t("create.script_title"),
                                    color = StudioInk,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                OutlinedTextField(
                                    value = draft.scriptText,
                                    onValueChange = { draft = draft.copy(scriptText = it) },
                                    minLines = 3,
                                    maxLines = 5,
                                    placeholder = {
                                        Text(
                                            text = langState.t("create.script_placeholder"),
                                            color = StudioMuted,
                                            fontSize = 13.sp,
                                        )
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = StudioCanvas,
                                        unfocusedContainerColor = StudioCanvas,
                                        focusedBorderColor = StudioInk,
                                        unfocusedBorderColor = StudioBorder,
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("create_script_editor"),
                                )
                                Text(
                                    text = langState.t("create.script_chips_label"),
                                    color = StudioMuted,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                                val examples = listOf(
                                    langState.t("create.script_ex_1"),
                                    langState.t("create.script_ex_2"),
                                    langState.t("create.script_ex_3"),
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(examples) { example ->
                                        Surface(
                                            onClick = { draft = draft.copy(scriptText = example) },
                                            shape = RoundedCornerShape(999.dp),
                                            color = StudioCanvas,
                                            border = BorderStroke(1.dp, StudioBorder),
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text(
                                                text = example,
                                                color = StudioInk,
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .padding(horizontal = 14.dp, vertical = 14.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step B: Bulk Picker Header Row
                item(key = "slots_header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${langState.t("create.select_media")} (${draft.slots.count { it.uri != null }}/${draft.slots.size})",
                            color = StudioInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        OutlinedButton(
                            onClick = {
                                val type = if (draft.mode == CreateMode.VIDEO_CLIPS) {
                                    ActivityResultContracts.PickVisualMedia.VideoOnly
                                } else {
                                    ActivityResultContracts.PickVisualMedia.ImageAndVideo
                                }
                                multiPicker.launch(PickVisualMediaRequest(type))
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = StudioSurface,
                                contentColor = StudioInk,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("bulk_pick_media_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddPhotoAlternate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = langState.t("create.bulk_pick"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Collapsible Competitor-Beating Format & Style Controls
                item(key = "pro_controls") {
                    ProCreateControlsCard(
                        draft = draft,
                        brandKit = brandKit,
                        onUpdateDraft = { draft = it },
                        onEditBrandKit = { showBrandKitSheet = true },
                        onScriptGenerated = {
                            Toast.makeText(
                                context,
                                langState.t("create.script_check"),
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                    )
                }

                // Slot Cards with 1-Tap Swap + Remove BG (AI) toggle
                itemsIndexed(draft.slots, key = { idx, _ -> "slot_${activeTemplate.id}_$idx" }) { idx, slot ->
                    SlotCard(
                        slot = slot,
                        template = activeTemplate,
                        onPickMedia = {
                            targetSlotIndex = idx
                            val type = if (draft.mode == CreateMode.VIDEO_CLIPS) {
                                ActivityResultContracts.PickVisualMedia.VideoOnly
                            } else {
                                ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            }
                            singlePicker.launch(PickVisualMediaRequest(type))
                        },
                        onSwapNext = { swapWithNext(idx) },
                        onToggleRemoveBg = { toggleRemoveBg(idx) },
                    )
                }
            }
        }

        // Sticky Bottom Review CTA
        Surface(
            color = StudioSurface,
            border = BorderStroke(1.dp, StudioBorder),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        ) {
            Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                Button(
                    onClick = {
                        renderStage = null
                        showPreRenderSheet = true
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioBrand,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp)
                        .testTag("open_prerender_check_button"),
                ) {
                    Text(
                        text = langState.t("create.review_cta"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }

    if (showPreRenderSheet) {
        PreRenderCheckSheet(
            draft = draft,
            isRendering = isRendering,
            renderStage = renderStage,
            onScriptChange = { draft = draft.copy(scriptText = it) },
            onConsentChange = { draft = draft.copy(isConfirmed = it) },
            onConfirmRender = {
                scope.launch {
                    isRendering = true
                    ApiGateway.submitRenderJob(
                        draft = draft,
                        onStageChanged = { stage -> renderStage = stage },
                    ).onSuccess { result ->
                        onRenderFinished(result.draft)
                    }.onFailure {
                        renderStage = null
                        Toast.makeText(
                            context,
                            langState.t("create.render_unconfigured"),
                            Toast.LENGTH_LONG,
                        ).show()
                    }
                    isRendering = false
                }
            },
            onViewMyReels = {
                showPreRenderSheet = false
                onOpenMyReels()
            },
            onDismiss = {
                if (!isRendering) {
                    showPreRenderSheet = false
                }
            },
        )
    }

    if (showBrandKitSheet) {
        BrandKitEditorSheet(
            initialKit = brandKit,
            onSave = { updated ->
                onSaveBrandKit(updated)
                if (draft.offerShopName.isBlank() && updated.businessName.isNotBlank()) {
                    draft = draft.copy(
                        offerShopName = updated.businessName,
                        brandKitEnabled = true,
                    )
                }
                showBrandKitSheet = false
            },
            onDismiss = { showBrandKitSheet = false },
        )
    }
}

@Composable
private fun ModeOptionCard(
    mode: CreateMode,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val langState = LocalLanguageState.current
    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 104.dp)
            .testTag("create_mode_${mode.id}"),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) StudioBrandSoft else StudioSurface,
        border = BorderStroke(1.dp, if (selected) StudioBrand else StudioBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) StudioBrand else StudioCanvas),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) StudioSurface else StudioInk,
                    modifier = Modifier.size(18.dp),
                )
            }
            Text(
                text = langState.t(mode.labelKey),
                color = StudioInk,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 18.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = langState.t(mode.descKey),
                color = StudioMuted,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SlotCard(
    slot: SlotMediaItem,
    template: TemplateItem,
    onPickMedia: () -> Unit,
    onSwapNext: () -> Unit,
    onToggleRemoveBg: () -> Unit,
) {
    val langState = LocalLanguageState.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("slot_card_${slot.slotIndex}"),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Local thumbnail or geometric fallback
                Box(
                    modifier = Modifier
                        .size(width = 54.dp, height = 78.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(StudioCanvas),
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = slot.bitmapThumb
                    if (bmp != null) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "${langState.t("create.slot_label")} ${slot.label}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        MediaThumbBox(
                            imageUrl = template.thumbnailUrl,
                            contentDescription = "${langState.t("create.slot_label")} ${slot.label}",
                            compact = true,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "${langState.t("create.slot_label")} ${slot.label}",
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StudioCanvas,
                            border = BorderStroke(1.dp, StudioBorder),
                        ) {
                            Text(
                                text = "${slot.startSec}–${slot.endSec}s",
                                color = StudioMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = if (slot.uri != null) {
                            if (slot.isVideo) "Video · ${slot.targetSec}s" else "Photo · ${slot.targetSec}s"
                        } else {
                            langState.t("create.empty_slot")
                        },
                        color = if (slot.uri != null) StudioSuccess else StudioMuted,
                        fontSize = 11.sp,
                        fontWeight = if (slot.uri != null) FontWeight.SemiBold else FontWeight.Normal,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(
                            onClick = onPickMedia,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = StudioCanvas,
                                contentColor = StudioInk,
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("slot_pick_${slot.slotIndex}"),
                        ) {
                            Text(
                                text = langState.t("create.add_replace"),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Surface(
                            onClick = onSwapNext,
                            shape = RoundedCornerShape(10.dp),
                            color = StudioCanvas,
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("slot_swap_${slot.slotIndex}"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.SwapHoriz,
                                    contentDescription = langState.t("create.swap_next"),
                                    tint = StudioInk,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Product Photo Cutout Toggle (Remove BG AI — Demo preview)
            if (!slot.isVideo) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        onClick = onToggleRemoveBg,
                        shape = RoundedCornerShape(8.dp),
                        color = if (slot.removeBgEnabled) StudioBrandSoft else StudioCanvas,
                        border = BorderStroke(
                            1.dp,
                            if (slot.removeBgEnabled) StudioBrand else StudioBorder,
                        ),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("slot_remove_bg_${slot.slotIndex}"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoFixHigh,
                                contentDescription = null,
                                tint = if (slot.removeBgEnabled) StudioBrand else StudioMuted,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = langState.t("create.remove_bg"),
                                color = if (slot.removeBgEnabled) StudioBrand else StudioInk,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                            )
                        }
                    }
                    if (slot.removeBgEnabled) {
                        Text(
                            text = langState.t("create.remove_bg_demo"),
                            color = StudioMuted,
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
