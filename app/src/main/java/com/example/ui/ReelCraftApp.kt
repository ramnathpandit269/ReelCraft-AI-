package com.example.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ApiGateway
import com.example.i18n.LocalLanguageState
import com.example.i18n.rememberLanguageState
import com.example.model.AppTab
import com.example.model.BrandKit
import com.example.model.BrandKitStore
import com.example.model.LanguageCode
import com.example.model.ReelDraft
import com.example.model.TemplateItem
import com.example.model.UserWallet
import com.example.model.WalletTransaction
import com.example.ui.components.LanguagePickerGrid
import com.example.ui.screens.AccountScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSetupScreen
import com.example.ui.screens.MyReelsScreen
import com.example.ui.screens.PrivacyConsentScreen
import com.example.ui.screens.QuickIntroScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.ReelCraftTheme
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioBrand
import com.example.ui.theme.StudioBrandSoft
import com.example.ui.theme.StudioCanvas
import com.example.ui.theme.StudioInk
import com.example.ui.theme.StudioMuted
import com.example.ui.theme.StudioSuccess
import com.example.ui.theme.StudioSurface
import kotlinx.coroutines.launch

private const val APP_PREFS = "reelcraft_prefs"
private const val KEY_SGI_LABEL = "sgi_label_enabled"
private const val KEY_DRIVE_BACKUP = "google_drive_backup_enabled"
private const val KEY_SIGNED_IN = "is_signed_in_demo"
private const val KEY_ONBOARDING_COMPLETE = "has_completed_onboarding"

private enum class EntryGate {
    SPLASH,
    AUTH,
    LANGUAGE_SETUP,
    QUICK_INTRO,
    PRIVACY_CONSENT,
    SHELL,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReelCraftApp() {
    val context = LocalContext.current
    val prefs = remember(context) {
        context.getSharedPreferences(APP_PREFS, Context.MODE_PRIVATE)
    }
    val langState = rememberLanguageState()
    val brandKitStore = remember(context) { BrandKitStore(context) }
    var brandKit by remember { mutableStateOf(brandKitStore.load()) }
    var showSplash by remember { mutableStateOf(true) }
    var isSignedInDemo by remember {
        mutableStateOf(prefs.getBoolean(KEY_SIGNED_IN, false))
    }
    var hasCompletedOnboarding by remember {
        mutableStateOf(prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false))
    }
    var onboardingStep by remember { mutableStateOf(EntryGate.LANGUAGE_SETUP) }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedTemplate by remember { mutableStateOf<TemplateItem?>(null) }
    var activeExportReel by remember { mutableStateOf<ReelDraft?>(null) }
    var lastRenderedReel by remember { mutableStateOf<ReelDraft?>(null) }
    var wallet by remember { mutableStateOf<UserWallet?>(null) }
    var reels by remember { mutableStateOf<List<ReelDraft>>(emptyList()) }
    var transactions by remember { mutableStateOf<List<WalletTransaction>>(emptyList()) }
    var sgiLabelEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_SGI_LABEL, true))
    }
    var googleDriveBackupEnabled by remember {
        mutableStateOf(prefs.getBoolean(KEY_DRIVE_BACKUP, false))
    }
    var showLanguageSheet by remember { mutableStateOf(false) }

    val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

    LaunchedEffect(isSignedInDemo, hasCompletedOnboarding) {
        if (isSignedInDemo && hasCompletedOnboarding) {
            ApiGateway.getWallet().onSuccess { wallet = it }
            ApiGateway.getUserReels().onSuccess { reels = it }
            ApiGateway.getTransactions().onSuccess { transactions = it }
        }
    }

    val gate = when {
        showSplash -> EntryGate.SPLASH
        !isSignedInDemo -> EntryGate.AUTH
        !hasCompletedOnboarding -> onboardingStep
        else -> EntryGate.SHELL
    }

    BackHandler(
        enabled = gate == EntryGate.QUICK_INTRO ||
            gate == EntryGate.PRIVACY_CONSENT ||
            (gate == EntryGate.SHELL && (activeExportReel != null || activeTab != AppTab.HOME)),
    ) {
        when (gate) {
            EntryGate.QUICK_INTRO -> onboardingStep = EntryGate.LANGUAGE_SETUP
            EntryGate.PRIVACY_CONSENT -> onboardingStep = EntryGate.QUICK_INTRO
            EntryGate.SHELL -> {
                if (activeExportReel != null) {
                    activeExportReel = null
                    activeTab = AppTab.REELS
                } else {
                    activeTab = AppTab.HOME
                }
            }
            else -> Unit
        }
    }

    ReelCraftTheme(useIndicFont = langState.lang != LanguageCode.EN) {
        CompositionLocalProvider(
            LocalLanguageState provides langState,
            LocalLayoutDirection provides langState.layoutDirection,
        ) {
            AnimatedContent(
                targetState = gate,
                transitionSpec = {
                    val forward = targetState.ordinal >= initialState.ordinal
                    val dir = if (langState.lang.isRtl) -1 else 1
                    val slideIn = if (forward) {
                        slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { (it / 5) * dir }
                    } else {
                        slideInHorizontally(tween(300, easing = FastOutSlowInEasing)) { -(it / 5) * dir }
                    }
                    val slideOut = if (forward) {
                        slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { -(it / 6) * dir }
                    } else {
                        slideOutHorizontally(tween(240, easing = FastOutSlowInEasing)) { (it / 6) * dir }
                    }
                    if (initialState == EntryGate.SPLASH || targetState == EntryGate.SPLASH) {
                        fadeIn(tween(320)) togetherWith fadeOut(tween(260))
                    } else {
                        (slideIn + fadeIn(tween(280))) togetherWith (slideOut + fadeOut(tween(200)))
                    }
                },
                label = "entry_gate_transition",
            ) { currentGate ->
                when (currentGate) {
                    EntryGate.SPLASH -> {
                        SplashScreen(
                            onFinished = { showSplash = false },
                        )
                    }

                    EntryGate.AUTH -> {
                        AuthScreen(
                            onAuthVerified = {
                                prefs.edit().putBoolean(KEY_SIGNED_IN, true).apply()
                                isSignedInDemo = true
                                onboardingStep = EntryGate.LANGUAGE_SETUP
                            },
                            onOpenLanguageSheet = { showLanguageSheet = true },
                        )
                    }

                    EntryGate.LANGUAGE_SETUP -> {
                        LanguageSetupScreen(
                            onNext = { onboardingStep = EntryGate.QUICK_INTRO },
                        )
                    }

                    EntryGate.QUICK_INTRO -> {
                        QuickIntroScreen(
                            onBack = { onboardingStep = EntryGate.LANGUAGE_SETUP },
                            onNext = { onboardingStep = EntryGate.PRIVACY_CONSENT },
                        )
                    }

                    EntryGate.PRIVACY_CONSENT -> {
                        PrivacyConsentScreen(
                            onBack = { onboardingStep = EntryGate.QUICK_INTRO },
                            onGetStarted = {
                                prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, true).apply()
                                hasCompletedOnboarding = true
                                activeTab = AppTab.HOME
                            },
                        )
                    }

                    EntryGate.SHELL -> {
                        Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioCanvas),
                containerColor = StudioCanvas,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    Surface(
                        color = StudioSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.statusBarsPadding()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 60.dp)
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(StudioBrand),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "R",
                                            color = StudioSurface,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = langState.t("common.app_title"),
                                        color = StudioInk,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }

                                Surface(
                                    onClick = {
                                        activeExportReel = null
                                        activeTab = AppTab.ACCOUNT
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = StudioCanvas,
                                    border = BorderStroke(1.dp, StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("header_wallet_pill"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.AccountBalanceWallet,
                                            contentDescription = null,
                                            tint = StudioSuccess,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "₹${wallet?.balanceInr ?: 0}",
                                            color = StudioInk,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                        )
                                    }
                                }

                                Surface(
                                    onClick = { showLanguageSheet = true },
                                    shape = RoundedCornerShape(10.dp),
                                    color = StudioSurface,
                                    border = BorderStroke(1.dp, StudioBorder),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .widthIn(max = 112.dp)
                                        .testTag("header_language_button"),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Language,
                                            contentDescription = langState.t("common.language"),
                                            tint = StudioMuted,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = langState.lang.nativeLabel,
                                            color = StudioInk,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                        }
                    }
                },
                bottomBar = {
                    Surface(
                        color = StudioSurface,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.navigationBarsPadding()) {
                            HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                            NavigationBar(
                                containerColor = StudioSurface,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                                modifier = Modifier.heightIn(min = 64.dp),
                            ) {
                                NavigationBarItem(
                                    selected = activeExportReel == null && activeTab == AppTab.HOME,
                                    onClick = {
                                        activeExportReel = null
                                        activeTab = AppTab.HOME
                                    },
                                    icon = { Icon(Icons.Outlined.Home, null, modifier = Modifier.size(22.dp)) },
                                    label = {
                                        Text(
                                            text = langState.t("nav.home"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = StudioBrand,
                                        selectedTextColor = StudioInk,
                                        unselectedIconColor = StudioMuted,
                                        unselectedTextColor = StudioMuted,
                                        indicatorColor = StudioCanvas,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 56.dp)
                                        .testTag("nav_home"),
                                )

                                NavigationBarItem(
                                    selected = activeExportReel == null && activeTab == AppTab.CREATE,
                                    onClick = {
                                        activeExportReel = null
                                        activeTab = AppTab.CREATE
                                    },
                                    icon = {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(StudioBrand),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Add,
                                                contentDescription = null,
                                                tint = StudioSurface,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        }
                                    },
                                    label = {
                                        Text(
                                            text = langState.t("nav.create"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = StudioBrand,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent),
                                    modifier = Modifier
                                        .heightIn(min = 56.dp)
                                        .testTag("nav_create"),
                                )

                                NavigationBarItem(
                                    selected = activeExportReel != null || activeTab == AppTab.REELS,
                                    onClick = {
                                        activeExportReel = null
                                        activeTab = AppTab.REELS
                                    },
                                    icon = { Icon(Icons.Outlined.VideoLibrary, null, modifier = Modifier.size(22.dp)) },
                                    label = {
                                        Text(
                                            text = langState.t("nav.reels"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = StudioBrand,
                                        selectedTextColor = StudioInk,
                                        unselectedIconColor = StudioMuted,
                                        unselectedTextColor = StudioMuted,
                                        indicatorColor = StudioCanvas,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 56.dp)
                                        .testTag("nav_reels"),
                                )

                                NavigationBarItem(
                                    selected = activeExportReel == null && activeTab == AppTab.ACCOUNT,
                                    onClick = {
                                        activeExportReel = null
                                        activeTab = AppTab.ACCOUNT
                                    },
                                    icon = { Icon(Icons.Outlined.PersonOutline, null, modifier = Modifier.size(22.dp)) },
                                    label = {
                                        Text(
                                            text = langState.t("nav.account"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = StudioBrand,
                                        selectedTextColor = StudioInk,
                                        unselectedIconColor = StudioMuted,
                                        unselectedTextColor = StudioMuted,
                                        indicatorColor = StudioCanvas,
                                    ),
                                    modifier = Modifier
                                        .heightIn(min = 56.dp)
                                        .testTag("nav_account"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    val exportTarget = activeExportReel
                    if (exportTarget != null) {
                        ExportScreen(
                            reel = exportTarget,
                            sgiLabelEnabled = sgiLabelEnabled,
                            onDone = {
                                activeExportReel = null
                                activeTab = AppTab.REELS
                            },
                        )
                    } else {
                        when (activeTab) {
                            AppTab.HOME -> HomeScreen(
                                onUseTemplate = { tpl ->
                                    selectedTemplate = tpl
                                    activeTab = AppTab.CREATE
                                },
                            )
                            AppTab.CREATE -> CreateScreen(
                                selectedTemplate = selectedTemplate,
                                brandKit = brandKit,
                                onSaveBrandKit = { updated ->
                                    brandKit = updated
                                    brandKitStore.save(updated)
                                },
                                onBrowseTemplates = { activeTab = AppTab.HOME },
                                onRenderFinished = { finishedDraft ->
                                    reels = listOf(finishedDraft) + reels
                                    lastRenderedReel = finishedDraft
                                    wallet = wallet?.let { current ->
                                        current.copy(
                                            balanceInr = (current.balanceInr - finishedDraft.priceCredits)
                                                .coerceAtLeast(0),
                                            totalCreated = current.totalCreated + 1,
                                        )
                                    }
                                    if (finishedDraft.priceCredits > 0) {
                                        transactions = listOf(
                                            WalletTransaction(
                                                id = "tx-${System.currentTimeMillis()}",
                                                label = finishedDraft.title,
                                                amountInr = finishedDraft.priceCredits,
                                                isCredit = false,
                                                date = finishedDraft.createdAt,
                                            ),
                                        ) + transactions
                                    }
                                },
                                onOpenMyReels = {
                                    val target = lastRenderedReel ?: reels.firstOrNull()
                                    if (target != null) {
                                        activeExportReel = target
                                    } else {
                                        activeTab = AppTab.REELS
                                    }
                                },
                            )
                            AppTab.REELS -> MyReelsScreen(
                                reels = reels,
                                onOpenExport = { reel -> activeExportReel = reel },
                                onDeleteReel = { target ->
                                    reels = reels.filterNot { it.id == target.id }
                                    coroutineScope.launch { ApiGateway.deleteReel(target.id) }
                                },
                                onCreateFirst = { activeTab = AppTab.HOME },
                            )
                            AppTab.ACCOUNT -> AccountScreen(
                                wallet = wallet,
                                transactions = transactions,
                                brandKit = brandKit,
                                onSaveBrandKit = { updated ->
                                    brandKit = updated
                                    brandKitStore.save(updated)
                                },
                                sgiLabelEnabled = sgiLabelEnabled,
                                onSgiToggle = { enabled ->
                                    sgiLabelEnabled = enabled
                                    prefs.edit().putBoolean(KEY_SGI_LABEL, enabled).apply()
                                },
                                googleDriveBackupEnabled = googleDriveBackupEnabled,
                                onGoogleDriveBackupToggle = { enabled ->
                                    googleDriveBackupEnabled = enabled
                                    prefs.edit().putBoolean(KEY_DRIVE_BACKUP, enabled).apply()
                                },
                                onOpenLanguageSheet = { showLanguageSheet = true },
                                onAccountDeleted = {
                                    reels = emptyList()
                                    transactions = emptyList()
                                    selectedTemplate = null
                                    activeExportReel = null
                                    lastRenderedReel = null
                                    brandKit = BrandKit()
                                    brandKitStore.clear()
                                    wallet = UserWallet(
                                        balanceInr = 0,
                                        currencyCode = "INR",
                                        freeExportsLeft = 0,
                                        totalCreated = 0,
                                    )
                                    activeTab = AppTab.HOME
                                    prefs.edit()
                                        .putBoolean(KEY_SIGNED_IN, false)
                                        .putBoolean(KEY_ONBOARDING_COMPLETE, false)
                                        .apply()
                                    isSignedInDemo = false
                                    hasCompletedOnboarding = false
                                    onboardingStep = EntryGate.LANGUAGE_SETUP
                                },
                            )
                        }
                    }
                }
            }
                    }
                }
            }

            if (showLanguageSheet) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showLanguageSheet = false },
                    sheetState = sheetState,
                    containerColor = StudioSurface,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides langState.layoutDirection) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = langState.t("common.language"),
                                    color = StudioInk,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                                IconButton(
                                    onClick = { showLanguageSheet = false },
                                    modifier = Modifier.testTag("lang_sheet_close"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = langState.t("common.close"),
                                        tint = StudioMuted,
                                    )
                                }
                            }
                            HorizontalDivider(color = StudioBorder)
                            Spacer(modifier = Modifier.size(2.dp))

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp)
                                    .verticalScroll(rememberScrollState()),
                            ) {
                                LanguagePickerGrid(
                                    selected = langState.lang,
                                    onSelect = { option ->
                                        langState.setLanguage(option)
                                        showLanguageSheet = false
                                    },
                                    tagPrefix = "lang_option",
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
