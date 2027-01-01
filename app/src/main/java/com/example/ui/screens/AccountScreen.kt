package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApiGateway
import com.example.i18n.LocalLanguageState
import com.example.model.BrandKit
import com.example.model.ReportReason
import com.example.model.UserWallet
import com.example.model.WalletTransaction
import com.example.ui.components.BrandKitEditorSheet
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioError
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(
    wallet: UserWallet?,
    transactions: List<WalletTransaction>,
    brandKit: BrandKit,
    onSaveBrandKit: (BrandKit) -> Unit,
    sgiLabelEnabled: Boolean,
    onSgiToggle: (Boolean) -> Unit,
    googleDriveBackupEnabled: Boolean,
    onGoogleDriveBackupToggle: (Boolean) -> Unit,
    onOpenLanguageSheet: () -> Unit,
    onAccountDeleted: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val langState = LocalLanguageState.current

    var showReportDialog by remember { mutableStateOf(false) }
    var selectedReason by remember { mutableStateOf(ReportReason.WRONG_OUTPUT) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showBrandKitSheet by remember { mutableStateOf(false) }
    var deleteStep by remember { mutableIntStateOf(0) } // 0 = closed, 1 = warn, 2 = final

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(StudioCanvas),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Heading
        item(key = "header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = langState.t("account.heading"),
                        color = StudioInk,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = langState.t("account.subheading"),
                        color = StudioMuted,
                        fontSize = 13.sp,
                    )
                }
            }
        }

        // Wallet & Credit Packs
        item(key = "wallet") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = langState.t("account.wallet_section"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = langState.t("account.wallet_title"),
                            color = StudioMuted,
                            fontSize = 14.sp,
                        )
                        Text(
                            text = "₹${wallet?.balanceInr ?: 0}",
                            color = StudioInk,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    HorizontalDivider(color = StudioBorder)

                    Text(
                        text = langState.t("account.credit_packs"),
                        color = StudioInk,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        listOf("₹49 / 3", "₹99 / 5", "₹199 / 12").forEach { pack ->
                            OutlinedButton(
                                onClick = {
                                    Toast.makeText(
                                        context,
                                        langState.t("account.pack_demo_toast"),
                                        Toast.LENGTH_SHORT,
                                    ).show()
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = StudioCanvas,
                                    contentColor = StudioInk,
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp),
                            ) {
                                Text(
                                    text = pack,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    Text(
                        text = langState.t("account.pack_note"),
                        color = StudioMuted,
                        fontSize = 11.sp,
                    )
                }
            }
        }

        // Transaction History
        item(key = "transactions") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = langState.t("account.transactions_title"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (transactions.isEmpty()) {
                        Text(
                            text = langState.t("account.transactions_empty"),
                            color = StudioMuted,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 6.dp),
                        )
                    } else {
                        transactions.forEachIndexed { idx, tx ->
                            if (idx > 0) HorizontalDivider(color = StudioBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tx.localizedLabel(langState.lang),
                                        color = StudioInk,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    Text(
                                        text = tx.date,
                                        color = StudioMuted,
                                        fontSize = 11.sp,
                                    )
                                }
                                Text(
                                    text = "${if (tx.isCredit) "+" else "-"}₹${tx.amountInr}",
                                    color = if (tx.isCredit) StudioSuccess else StudioInk,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
        }

        // My Brand Kit Card
        item(key = "brand_kit") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_brand_kit_card"),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = langState.t("brand.card_title"),
                                color = StudioInk,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = langState.t("brand.card_subtitle"),
                                color = StudioMuted,
                                fontSize = 12.sp,
                            )
                        }
                        OutlinedButton(
                            onClick = { showBrandKitSheet = true },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("account_edit_brand_button"),
                        ) {
                            Text(
                                text = langState.t("brand.edit_btn"),
                                color = StudioInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }

                    HorizontalDivider(color = StudioBorder)

                    if (brandKit.hasContent) {
                        val summary = listOf(
                            brandKit.businessName,
                            brandKit.phoneWhatsApp,
                            brandKit.cityOrAddress,
                        ).filter { it.isNotBlank() }.joinToString(" · ")
                        Text(
                            text = summary,
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    } else {
                        Text(
                            text = langState.t("brand.not_set"),
                            color = StudioMuted,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        // Preferences & Language
        item(key = "preferences") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = langState.t("account.preferences_title"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "${langState.t("account.language_row")}: ${langState.lang.nativeLabel}",
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                        )
                        OutlinedButton(
                            onClick = onOpenLanguageSheet,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("account_change_language_button"),
                        ) {
                            Text(
                                text = langState.t("account.change_lang"),
                                color = StudioInk,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = langState.t("account.gateway_row"),
                            color = StudioMuted,
                            fontSize = 13.sp,
                        )
                        Text(
                            text = langState.t(
                                if (ApiGateway.isConfigured) {
                                    "account.gateway_live"
                                } else {
                                    "account.gateway_unconnected"
                                },
                            ),
                            color = if (ApiGateway.isConfigured) StudioSuccess else StudioMuted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }

        // Backup Section (Google Drive backup toggle)
        item(key = "backup") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("account_backup_card"),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = langState.t("account.backup_title"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = langState.t("account.drive_backup_label"),
                                color = StudioInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = langState.t("account.drive_backup_desc"),
                                color = StudioMuted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                            )
                        }
                        Switch(
                            checked = googleDriveBackupEnabled,
                            onCheckedChange = { enabled ->
                                onGoogleDriveBackupToggle(enabled)
                                Toast.makeText(
                                    context,
                                    langState.t(
                                        if (enabled) {
                                            "account.drive_backup_on_toast"
                                        } else {
                                            "account.drive_backup_off_toast"
                                        },
                                    ),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = StudioSuccess,
                                checkedThumbColor = StudioSurface,
                            ),
                            modifier = Modifier.testTag("google_drive_backup_switch"),
                        )
                    }
                }
            }
        }

        // Compliance & Safety Section (DPDP Act 2023 & IT Rules 2026)
        item(key = "compliance") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = StudioSurface,
                border = BorderStroke(1.dp, StudioBorder),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = langState.t("account.compliance_title"),
                        color = StudioInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = langState.t("account.sgi_label"),
                                color = StudioInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = langState.t("account.sgi_desc"),
                                color = StudioMuted,
                                fontSize = 11.sp,
                                lineHeight = 16.sp,
                            )
                        }
                        Switch(
                            checked = sgiLabelEnabled,
                            onCheckedChange = onSgiToggle,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = StudioSuccess,
                                checkedThumbColor = StudioSurface,
                            ),
                            modifier = Modifier.testTag("sgi_label_switch"),
                        )
                    }

                    Text(
                        text = langState.t("account.auto_delete_notice"),
                        color = StudioMuted,
                        fontSize = 11.sp,
                    )

                    OutlinedButton(
                        onClick = { showReportDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("report_ai_content_button"),
                    ) {
                        Text(
                            text = langState.t("account.report_ai"),
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    OutlinedButton(
                        onClick = { showPrivacyDialog = true },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("privacy_terms_button"),
                    ) {
                        Text(
                            text = langState.t("account.privacy_terms"),
                            color = StudioInk,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    OutlinedButton(
                        onClick = { deleteStep = 1 },
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, StudioError),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = StudioError),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("delete_account_button"),
                    ) {
                        Text(
                            text = langState.t("account.delete_account"),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }

    // Report AI Content Dialog
    if (showReportDialog) {
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = langState.t("account.report_title"),
                    color = StudioInk,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ReportReason.entries.forEach { reason ->
                        val selected = reason == selectedReason
                        Surface(
                            onClick = { selectedReason = reason },
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) StudioBrandSoft else StudioCanvas,
                            border = BorderStroke(1.dp, if (selected) StudioBrand else StudioBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp),
                        ) {
                            Text(
                                text = langState.t(reason.labelKey),
                                color = StudioInk,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                            )
                        }
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showReportDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.cancel"), color = StudioInk)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            ApiGateway.submitAiReport(selectedReason.name, null)
                            showReportDialog = false
                            Toast.makeText(
                                context,
                                langState.t("account.report_success_toast"),
                                Toast.LENGTH_SHORT,
                            ).show()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioBrand,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.report_submit"))
                }
            },
        )
    }

    // Privacy & Terms Dialog
    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = langState.t("account.privacy_terms"),
                    color = StudioInk,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = langState.t("account.privacy_summary"),
                    color = StudioMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                )
            },
            confirmButton = {
                Button(
                    onClick = { showPrivacyDialog = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioInk,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("common.close"))
                }
            },
        )
    }

    // 2-Step Account Delete Dialog
    if (deleteStep == 1) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = langState.t("account.delete_step1_title"),
                    color = StudioInk,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = langState.t("account.delete_step1_body"),
                    color = StudioMuted,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteStep = 0 },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.cancel"), color = StudioInk)
                }
            },
            confirmButton = {
                Button(
                    onClick = { deleteStep = 2 },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioError,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.continue_btn"))
                }
            },
        )
    } else if (deleteStep == 2) {
        AlertDialog(
            onDismissRequest = { deleteStep = 0 },
            containerColor = StudioSurface,
            title = {
                Text(
                    text = langState.t("account.delete_step2_title"),
                    color = StudioError,
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = langState.t("account.delete_step2_body"),
                    color = StudioMuted,
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { deleteStep = 0 },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(langState.t("account.cancel"), color = StudioInk)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            ApiGateway.deleteAccountData().onSuccess {
                                deleteStep = 0
                                onAccountDeleted()
                                Toast.makeText(
                                    context,
                                    langState.t("account.deleted_toast"),
                                    Toast.LENGTH_SHORT,
                                ).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StudioError,
                        contentColor = StudioSurface,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_account_delete_button"),
                ) {
                    Text(langState.t("account.confirm_delete"))
                }
            },
        )
    }

    if (showBrandKitSheet) {
        BrandKitEditorSheet(
            initialKit = brandKit,
            onSave = { updated ->
                onSaveBrandKit(updated)
                showBrandKitSheet = false
            },
            onDismiss = { showBrandKitSheet = false },
        )
    }
}
