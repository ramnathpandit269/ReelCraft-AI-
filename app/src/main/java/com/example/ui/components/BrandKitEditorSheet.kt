package com.example.ui.components

import android.graphics.Bitmap
import android.net.Uri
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MediaThumbHelper
import com.example.i18n.LocalLanguageState
import com.example.model.BrandKit
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrandKitEditorSheet(
    initialKit: BrandKit,
    onSave: (BrandKit) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val langState = LocalLanguageState.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var businessName by remember(initialKit) { mutableStateOf(initialKit.businessName) }
    var phone by remember(initialKit) { mutableStateOf(initialKit.phoneWhatsApp) }
    var city by remember(initialKit) { mutableStateOf(initialKit.cityOrAddress) }
    var logoUri by remember(initialKit) { mutableStateOf(initialKit.logoUri) }
    var logoBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(logoUri) {
        val raw = logoUri
        logoBitmap = if (!raw.isNullOrBlank()) {
            try {
                MediaThumbHelper.loadThumbnail(context, Uri.parse(raw), isVideo = false)
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
    }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            logoUri = uri.toString()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides langState.layoutDirection) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = langState.t("brand.card_title"),
                            color = StudioInk,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = langState.t("brand.card_subtitle"),
                            color = StudioMuted,
                            fontSize = 12.sp,
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("brand_sheet_close"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = langState.t("common.close"),
                            tint = StudioMuted,
                        )
                    }
                }

                HorizontalDivider(color = StudioBorder)

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    OutlinedTextField(
                        value = businessName,
                        onValueChange = { businessName = it },
                        singleLine = true,
                        label = { Text(langState.t("brand.business_name")) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioCanvas,
                            unfocusedContainerColor = StudioCanvas,
                            focusedBorderColor = StudioInk,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = StudioInk,
                            unfocusedTextColor = StudioInk,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_business_input"),
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        label = { Text(langState.t("brand.phone_whatsapp")) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioCanvas,
                            unfocusedContainerColor = StudioCanvas,
                            focusedBorderColor = StudioInk,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = StudioInk,
                            unfocusedTextColor = StudioInk,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_phone_input"),
                    )

                    OutlinedTextField(
                        value = city,
                        onValueChange = { city = it },
                        singleLine = true,
                        label = { Text(langState.t("brand.city_address")) },
                        shape = RoundedCornerShape(10.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = StudioCanvas,
                            unfocusedContainerColor = StudioCanvas,
                            focusedBorderColor = StudioInk,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = StudioInk,
                            unfocusedTextColor = StudioInk,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_city_input"),
                    )

                    // Optional Logo Picker Row
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = StudioCanvas,
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(StudioSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                val bmp = logoBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = langState.t("brand.logo_label"),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Outlined.Storefront,
                                        contentDescription = null,
                                        tint = StudioMuted,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = langState.t("brand.logo_label"),
                                    color = StudioInk,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            logoPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, StudioBorder),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("brand_pick_logo_button"),
                                    ) {
                                        Icon(Icons.Outlined.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = langState.t("brand.pick_logo"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = StudioInk,
                                        )
                                    }
                                    if (!logoUri.isNullOrBlank()) {
                                        TextButton(
                                            onClick = { logoUri = null },
                                            modifier = Modifier.heightIn(min = 48.dp),
                                        ) {
                                            Text(
                                                text = langState.t("brand.remove_logo"),
                                                fontSize = 11.sp,
                                                color = StudioBrand,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = StudioBorder)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Button(
                        onClick = {
                            val updated = BrandKit(
                                businessName = businessName.trim(),
                                phoneWhatsApp = phone.trim(),
                                cityOrAddress = city.trim(),
                                logoUri = logoUri,
                            )
                            onSave(updated)
                            Toast.makeText(
                                context,
                                langState.t("brand.saved_toast"),
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = StudioBrand,
                            contentColor = StudioSurface,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("brand_save_button"),
                    ) {
                        Text(
                            text = langState.t("brand.save_btn"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }
}
