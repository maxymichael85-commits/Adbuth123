package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.ProviderProfileEntity
import com.example.data.repository.CompanioRepository
import com.example.ui.CompanioViewModel
import com.example.ui.components.CompanioTopBar
import com.example.ui.screens.*
import com.example.ui.theme.*

enum class CompanioTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("Home", Icons.Filled.Home, Icons.Outlined.Home),
    EXPLORE("Explore", Icons.Filled.Explore, Icons.Outlined.Explore),
    BOOKINGS("Bookings", Icons.Filled.EventNote, Icons.Outlined.EventNote),
    MESSAGES("Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline),
    EARNINGS("Earnings", Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet),
    PROFILE("Profile", Icons.Filled.Person, Icons.Outlined.PersonOutline)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CompanioViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        CompanioViewModel(CompanioRepository(app))
                    }
                }
            )
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            CompanioTheme(
                highContrast = state.preferences.highContrast,
                fontScaleMultiplier = state.preferences.fontScaleMultiplier
            ) {
                CompanioAppRoot(
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun CompanioAppRoot(viewModel: CompanioViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBanner) {
        val msg = state.statusBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearBanner()
        }
    }

    if (state.isLoading || state.user == null) {
        Box(
            modifier = Modifier.fillMaxSize().background(Midnight),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ChampagneGold)
        }
        return
    }

    val user = state.user!!
    if (!user.onboardingCompleted) {
        OnboardingScreen(
            user = user,
            onCompleteOnboarding = { name, year, phone, email, lang, interests, loc, terms, complete, kyc ->
                viewModel.saveOnboarding(name, year, phone, email, lang, interests, loc, terms, complete, kyc)
            }
        )
        return
    }

    var currentTab by remember { mutableStateOf(CompanioTab.HOME) }
    var selectedProvider by remember { mutableStateOf<ProviderProfileEntity?>(null) }
    var showAiSheet by remember { mutableStateOf(false) }
    var showSosSheet by remember { mutableStateOf(false) }
    var sosBookingId by remember { mutableStateOf("") }
    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showKycModal by remember { mutableStateOf(false) }

    val unreadCount = state.notifications.count { !it.isRead }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Midnight)) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = Midnight,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CompanioTopBar(
                    activeMode = user.activeMode,
                    unreadNotifications = unreadCount,
                    onSwitchMode = { viewModel.switchAccountMode(it) },
                    onOpenNotifications = { showNotificationsSheet = true },
                    onOpenSos = {
                        sosBookingId = ""
                        showSosSheet = true
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = Charcoal,
                        contentColor = ChampagneGold,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        CompanioTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Midnight,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = Charcoal) {
                        CompanioTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = Midnight,
                                    selectedTextColor = ChampagneGold,
                                    indicatorColor = ChampagneGold,
                                    unselectedIconColor = MutedSilver,
                                    unselectedTextColor = MutedSilver
                                )
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    when (currentTab) {
                        CompanioTab.HOME -> HomeScreen(
                            state = state,
                            onOpenProvider = {
                                viewModel.recordProviderViewed(it.providerId)
                                selectedProvider = it
                            },
                            onToggleFavourite = viewModel::toggleFavourite,
                            onNavigateExplore = { currentTab = CompanioTab.EXPLORE },
                            onNavigateBookings = { currentTab = CompanioTab.BOOKINGS },
                            onNavigateEarnings = { currentTab = CompanioTab.EARNINGS },
                            onOpenAiAssistant = { showAiSheet = true },
                            onOpenSos = {
                                sosBookingId = ""
                                showSosSheet = true
                            },
                            onToggleProviderOnline = { viewModel.toggleProviderOnline(it) },
                            onBookingAction = { b, act -> viewModel.performBookingAction(b, act) },
                            onStartKyc = { showKycModal = true }
                        )

                        CompanioTab.EXPLORE -> ExploreScreen(
                            state = state,
                            onSearchChange = viewModel::setSearchQuery,
                            onCategoryFilterChange = viewModel::setCategoryFilter,
                            onVerifiedToggle = viewModel::setVerifiedFilter,
                            onOnlineToggle = viewModel::setOnlineFilter,
                            onSortChange = viewModel::setSortOption,
                            onOpenProvider = {
                                viewModel.recordProviderViewed(it.providerId)
                                selectedProvider = it
                            },
                            onToggleFavourite = viewModel::toggleFavourite,
                            onToggleCompare = viewModel::toggleCompareProvider,
                            onJoinGroup = viewModel::joinGroupActivity,
                            onCreateCorporateQuote = viewModel::createCorporateQuote,
                            onApproveCorporateQuote = viewModel::approveCorporateQuote
                        )

                        CompanioTab.BOOKINGS -> BookingsScreen(
                            state = state,
                            onBookingAction = viewModel::performBookingAction,
                            onSubmitReview = viewModel::submitReview,
                            onOpenSosForBooking = { bId ->
                                sosBookingId = bId
                                showSosSheet = true
                            }
                        )

                        CompanioTab.MESSAGES -> MessagesScreen(
                            state = state,
                            onSendMessage = viewModel::sendMessage,
                            onOpenAiAssistant = { showAiSheet = true },
                            onReportSpam = { peer ->
                                viewModel.showBanner("Abuse report logged for $peer. Trust & Safety will review.")
                            }
                        )

                        CompanioTab.EARNINGS -> EarningsScreen(
                            state = state,
                            onTopUpWallet = viewModel::topUpWallet,
                            onRequestPayout = viewModel::requestPayout,
                            onRedeemPoints = viewModel::redeemPoints,
                            onUpdateSubscription = viewModel::updateSubscription,
                            onApplyProviderCoupon = viewModel::applyCoupon
                        )

                        CompanioTab.PROFILE -> ProfileScreen(
                            state = state,
                            onOpenKycDialog = { showKycModal = true },
                            onOpenSosDialog = {
                                sosBookingId = ""
                                showSosSheet = true
                            },
                            onSaveProfilePrivacy = viewModel::updateProfileAndPrivacy,
                            onUpdateNotificationPrefs = viewModel::updateNotificationChannels,
                            onSubmitTicket = viewModel::submitTicket,
                            onUpdateAdminConfig = viewModel::updateAdminRates
                        )
                    }
                }
            }
        }
    }

    selectedProvider?.let { provider ->
        ProviderDetailDialog(
            provider = provider,
            state = state,
            onDismiss = { selectedProvider = null },
            onToggleFavourite = { viewModel.toggleFavourite(provider) },
            onToggleFollow = { viewModel.toggleFollow(provider) },
            onBlockReport = {
                viewModel.blockProvider(provider)
                selectedProvider = null
            },
            onStartKyc = { showKycModal = true },
            onBookSession = { category, title, type, mode, slot, hours, venue, source, wallet, method ->
                viewModel.createBooking(
                    provider, category, title, type, mode, slot, hours, venue, source, wallet, method
                ) {
                    selectedProvider = null
                    currentTab = CompanioTab.BOOKINGS
                }
            }
        )
    }

    if (showAiSheet) {
        AiConciergeDialog(
            state = state,
            onAsk = viewModel::askAiAssistant,
            onDismiss = { showAiSheet = false }
        )
    }

    if (showSosSheet) {
        SosSafetySheet(
            state = state,
            defaultBookingId = sosBookingId,
            onTriggerSos = viewModel::triggerSos,
            onAddContact = viewModel::addEmergencyContact,
            onDismiss = { showSosSheet = false }
        )
    }

    if (showNotificationsSheet) {
        NotificationsSheet(
            state = state,
            onMarkAllRead = viewModel::markNotificationsRead,
            onDismiss = { showNotificationsSheet = false }
        )
    }

    if (showKycModal) {
        var docType by remember { mutableStateOf("AADHAAR_MASKED") }
        var lastFour by remember { mutableStateOf("4829") }
        AlertDialog(
            onDismissRequest = { showKycModal = false },
            containerColor = Charcoal,
            title = { Text("18+ Identity Verification", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Complete masked ID + liveness confirmation to unlock booking & hosting.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("AADHAAR_MASKED", "PASSPORT").forEach { dt ->
                            FilterChip(selected = docType == dt, onClick = { docType = dt }, label = { Text(dt.substringBefore("_")) })
                        }
                    }
                    OutlinedTextField(value = lastFour, onValueChange = { lastFour = it.filter(Char::isDigit).take(4) }, label = { Text("Last 4 Digits") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.completeKyc(docType, lastFour)
                        showKycModal = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight)
                ) { Text("Verify Identity") }
            },
            dismissButton = { TextButton(onClick = { showKycModal = false }) { Text("Later") } }
        )
    }
}
