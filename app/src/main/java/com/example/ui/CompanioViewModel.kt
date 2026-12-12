package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiConciergeResponse
import com.example.data.ai.AiRepository
import com.example.data.ai.PlaceholderAiRepository
import com.example.data.local.*
import com.example.data.repository.CompanioRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CompanioUiState(
    val isLoading: Boolean = true,
    val user: UserAccountEntity? = null,
    val providers: List<ProviderProfileEntity> = emptyList(),
    val categories: List<ActivityCategoryEntity> = emptyList(),
    val bookings: List<BookingEntity> = emptyList(),
    val messages: List<MessageEntity> = emptyList(),
    val wallet: WalletAccountEntity? = null,
    val transactions: List<WalletTransactionEntity> = emptyList(),
    val reviews: List<ReviewEntity> = emptyList(),
    val emergencyContacts: List<EmergencyContactEntity> = emptyList(),
    val sosIncidents: List<SosIncidentEntity> = emptyList(),
    val groupActivities: List<GroupActivityEntity> = emptyList(),
    val corporateAccount: CorporateAccountEntity? = null,
    val corporateQuotations: List<CorporateQuotationEntity> = emptyList(),
    val loyaltyReferral: LoyaltyReferralEntity? = null,
    val supportTickets: List<SupportTicketEntity> = emptyList(),
    val notifications: List<NotificationItemEntity> = emptyList(),
    val adminConfig: AdminConfigEntity? = null,
    val providerCoupons: List<ProviderCouponEntity> = emptyList(),
    val preferences: AppPreferencesState = AppPreferencesState(),
    val aiRecommendation: AiConciergeResponse? = null,
    val aiAssistantHistory: List<Pair<String, AiConciergeResponse>> = emptyList(),
    val aiLoading: Boolean = false,
    val statusBanner: String? = null,
    val searchQuery: String = "",
    val selectedCategoryFilter: String = "All",
    val verifiedOnlyFilter: Boolean = false,
    val onlineOnlyFilter: Boolean = false,
    val sortOption: String = "Relevance",
    val recentlyViewedProviderIds: List<String> = listOf("prv_meera", "prv_arjun"),
    val recentSearches: List<String> = listOf("Kala Ghoda", "Jazz Evening", "Chess"),
    val compareProviderIds: List<String> = emptyList()
)

class CompanioViewModel(
    private val repository: CompanioRepository,
    private val aiRepository: AiRepository = PlaceholderAiRepository()
) : ViewModel() {

    private val _localState = MutableStateFlow(LocalUiControls())

    private data class LocalUiControls(
        val aiRecommendation: AiConciergeResponse? = null,
        val aiAssistantHistory: List<Pair<String, AiConciergeResponse>> = emptyList(),
        val aiLoading: Boolean = false,
        val statusBanner: String? = null,
        val searchQuery: String = "",
        val selectedCategoryFilter: String = "All",
        val verifiedOnlyFilter: Boolean = false,
        val onlineOnlyFilter: Boolean = false,
        val sortOption: String = "Relevance",
        val recentlyViewedIds: List<String> = listOf("prv_meera", "prv_arjun"),
        val recentSearches: List<String> = listOf("Kala Ghoda", "Jazz Evening", "Chess"),
        val compareIds: List<String> = emptyList()
    )

    private val coreBundleA = combine(
        repository.userAccount,
        repository.providers,
        repository.categories,
        repository.bookings,
        repository.messages
    ) { user, providers, categories, bookings, messages ->
        BundleA(user, providers, categories, bookings, messages)
    }

    private val coreBundleB = combine(
        repository.wallet,
        repository.transactions,
        repository.reviews,
        repository.emergencyContacts,
        repository.sosIncidents
    ) { wallet, txs, reviews, contacts, sos ->
        BundleB(wallet, txs, reviews, contacts, sos)
    }

    private val coreBundleC = combine(
        repository.groupActivities,
        repository.corporateAccount,
        repository.corporateQuotations,
        repository.loyaltyReferral,
        repository.supportTickets
    ) { groups, corp, quotes, loyalty, tickets ->
        BundleC(groups, corp, quotes, loyalty, tickets)
    }

    private val coreBundleD = combine(
        repository.notifications,
        repository.adminConfig,
        repository.providerCoupons,
        repository.appPreferences,
        _localState
    ) { notifications, admin, coupons, prefs, local ->
        BundleD(notifications, admin, coupons, prefs, local)
    }

    val uiState: StateFlow<CompanioUiState> = combine(
        coreBundleA,
        coreBundleB,
        coreBundleC,
        coreBundleD
    ) { a, b, c, d ->
        CompanioUiState(
            isLoading = a.user == null,
            user = a.user,
            providers = a.providers,
            categories = a.categories,
            bookings = a.bookings,
            messages = a.messages,
            wallet = b.wallet,
            transactions = b.txs,
            reviews = b.reviews,
            emergencyContacts = b.contacts,
            sosIncidents = b.sos,
            groupActivities = c.groups,
            corporateAccount = c.corp,
            corporateQuotations = c.quotes,
            loyaltyReferral = c.loyalty,
            supportTickets = c.tickets,
            notifications = d.notifications,
            adminConfig = d.admin,
            providerCoupons = d.coupons,
            preferences = d.prefs,
            aiRecommendation = d.local.aiRecommendation,
            aiAssistantHistory = d.local.aiAssistantHistory,
            aiLoading = d.local.aiLoading,
            statusBanner = d.local.statusBanner,
            searchQuery = d.local.searchQuery,
            selectedCategoryFilter = d.local.selectedCategoryFilter,
            verifiedOnlyFilter = d.local.verifiedOnlyFilter,
            onlineOnlyFilter = d.local.onlineOnlyFilter,
            sortOption = d.local.sortOption,
            recentlyViewedProviderIds = d.local.recentlyViewedIds,
            recentSearches = d.local.recentSearches,
            compareProviderIds = d.local.compareIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CompanioUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            refreshAiRecommendations()
        }
    }

    private data class BundleA(
        val user: UserAccountEntity?,
        val providers: List<ProviderProfileEntity>,
        val categories: List<ActivityCategoryEntity>,
        val bookings: List<BookingEntity>,
        val messages: List<MessageEntity>
    )

    private data class BundleB(
        val wallet: WalletAccountEntity?,
        val txs: List<WalletTransactionEntity>,
        val reviews: List<ReviewEntity>,
        val contacts: List<EmergencyContactEntity>,
        val sos: List<SosIncidentEntity>
    )

    private data class BundleC(
        val groups: List<GroupActivityEntity>,
        val corp: CorporateAccountEntity?,
        val quotes: List<CorporateQuotationEntity>,
        val loyalty: LoyaltyReferralEntity?,
        val tickets: List<SupportTicketEntity>
    )

    private data class BundleD(
        val notifications: List<NotificationItemEntity>,
        val admin: AdminConfigEntity?,
        val coupons: List<ProviderCouponEntity>,
        val prefs: AppPreferencesState,
        val local: LocalUiControls
    )

    fun clearBanner() {
        _localState.update { it.copy(statusBanner = null) }
    }

    fun showBanner(msg: String) {
        _localState.update { it.copy(statusBanner = msg) }
    }

    fun switchAccountMode(mode: String) {
        viewModelScope.launch {
            repository.switchMode(mode)
            refreshAiRecommendations()
        }
    }

    fun saveOnboarding(
        fullName: String,
        birthYear: Int,
        phone: String,
        email: String,
        language: String,
        interests: List<String>,
        locationConsent: Boolean,
        termsAccepted: Boolean,
        completeNow: Boolean,
        verifyKycNow: Boolean
    ) {
        viewModelScope.launch {
            repository.updateOnboardingStep(
                fullName, birthYear, phone, email, language, interests,
                locationConsent, termsAccepted, completeNow, verifyKycNow
            )
            if (completeNow) {
                showBanner(if (verifyKycNow) "Welcome to Companio — Identity Verified" else "Onboarding saved — verify ID anytime before booking")
            }
        }
    }

    fun completeKyc(docType: String, lastFour: String) {
        viewModelScope.launch {
            repository.completeKycVerification(docType, lastFour)
            showBanner("18+ Identity & Liveness Verified")
        }
    }

    fun toggleProviderOnline(online: Boolean) {
        viewModelScope.launch {
            repository.toggleProviderOnline(online)
            showBanner(if (online) "Provider status: Available Now" else "Provider status: Offline")
        }
    }

    fun setSearchQuery(query: String) {
        _localState.update { state ->
            val updatedRecent = if (query.length >= 3 && query !in state.recentSearches) {
                (listOf(query) + state.recentSearches).take(5)
            } else state.recentSearches
            state.copy(searchQuery = query, recentSearches = updatedRecent)
        }
    }

    fun setCategoryFilter(category: String) {
        _localState.update { it.copy(selectedCategoryFilter = category) }
    }

    fun setVerifiedFilter(verifiedOnly: Boolean) {
        _localState.update { it.copy(verifiedOnlyFilter = verifiedOnly) }
    }

    fun setOnlineFilter(onlineOnly: Boolean) {
        _localState.update { it.copy(onlineOnlyFilter = onlineOnly) }
    }

    fun setSortOption(sort: String) {
        _localState.update { it.copy(sortOption = sort) }
    }

    fun recordProviderViewed(providerId: String) {
        _localState.update { state ->
            val list = (listOf(providerId) + state.recentlyViewedIds.filterNot { it == providerId }).take(5)
            state.copy(recentlyViewedIds = list)
        }
    }

    fun toggleCompareProvider(providerId: String) {
        _localState.update { state ->
            val current = state.compareIds
            val next = if (providerId in current) current - providerId else (current + providerId).takeLast(3)
            state.copy(compareIds = next)
        }
    }

    fun toggleFavourite(provider: ProviderProfileEntity) {
        viewModelScope.launch { repository.toggleProviderFavourite(provider) }
    }

    fun toggleFollow(provider: ProviderProfileEntity) {
        viewModelScope.launch { repository.toggleProviderFollow(provider) }
    }

    fun blockProvider(provider: ProviderProfileEntity) {
        viewModelScope.launch {
            repository.blockProvider(provider)
            showBanner("${provider.displayName} blocked & reported for safety review")
        }
    }

    fun createBooking(
        provider: ProviderProfileEntity,
        category: ActivityCategoryEntity,
        activityTitle: String,
        bookingType: String,
        sessionMode: String,
        scheduledLabel: String,
        durationHours: Int,
        meetingVenue: String,
        venueSource: String,
        useWalletBalance: Boolean,
        paymentMethod: String,
        onBooked: (BookingEntity) -> Unit
    ) {
        val state = uiState.value
        val user = state.user ?: return
        val admin = state.adminConfig ?: return
        viewModelScope.launch {
            val result = repository.createBooking(
                user, provider, category, admin, activityTitle, bookingType,
                sessionMode, scheduledLabel, durationHours, meetingVenue,
                venueSource, useWalletBalance, paymentMethod, state.wallet
            )
            result.onSuccess { booking ->
                showBanner("Booking ${booking.bookingPin} created (${booking.status})")
                onBooked(booking)
            }.onFailure { err ->
                showBanner(err.message ?: "Unable to create booking")
            }
        }
    }

    fun performBookingAction(booking: BookingEntity, action: String) {
        val state = uiState.value
        val admin = state.adminConfig ?: return
        viewModelScope.launch {
            repository.updateBookingLifecycle(booking, action, admin, state.user, state.wallet, state.loyaltyReferral)
            showBanner("Booking updated: $action")
        }
    }

    fun submitReview(booking: BookingEntity, rating: Int, comment: String) {
        val user = uiState.value.user ?: return
        viewModelScope.launch {
            repository.submitReview(booking, rating, comment, user.fullName, user.activeMode)
            showBanner("Verified booking review submitted")
        }
    }

    fun sendMessage(threadId: String, bookingId: String, peerName: String, body: String, type: String, isConfirmed: Boolean, isGroup: Boolean) {
        if (body.isBlank()) return
        viewModelScope.launch {
            val safety = aiRepository.screenMessageForSafety(body)
            repository.sendMessage(threadId, bookingId, peerName, body, type, isConfirmed, isGroup, safety.flagged)
            if (safety.flagged) {
                showBanner(safety.reason)
            }
        }
    }

    fun topUpWallet(amount: Int) {
        val wallet = uiState.value.wallet ?: return
        viewModelScope.launch {
            repository.topUpCustomerWallet(amount, wallet)
            showBanner("Added ₹$amount to Companio Wallet")
        }
    }

    fun requestPayout(amount: Int, rail: String) {
        val state = uiState.value
        val wallet = state.wallet ?: return
        val user = state.user ?: return
        val admin = state.adminConfig ?: return
        viewModelScope.launch {
            val res = repository.requestProviderPayout(amount, rail, wallet, user, admin)
            res.onSuccess { showBanner("Payout of ₹$amount initiated via $rail") }
                .onFailure { showBanner(it.message ?: "Payout failed") }
        }
    }

    fun redeemPoints(points: Int) {
        val state = uiState.value
        val loyalty = state.loyaltyReferral ?: return
        val wallet = state.wallet ?: return
        val admin = state.adminConfig ?: return
        viewModelScope.launch {
            repository.redeemLoyaltyPoints(points, loyalty, wallet, admin)
                .onSuccess { credit -> showBanner("Redeemed $points pts for ₹$credit wallet credit") }
                .onFailure { showBanner(it.message ?: "Redemption error") }
        }
    }

    fun updateSubscription(tier: String, cycle: String, trial: Boolean) {
        viewModelScope.launch {
            repository.updateSubscription(tier, cycle, trial)
            showBanner("Subscription updated: $tier ($cycle)")
        }
    }

    fun applyCoupon(code: String) {
        val coupons = uiState.value.providerCoupons
        viewModelScope.launch {
            repository.applyProviderCoupon(code, coupons)
                .onSuccess { showBanner("Coupon ${it.couponCode} applied (no stacking)") }
                .onFailure { showBanner(it.message ?: "Invalid coupon") }
        }
    }

    fun joinGroupActivity(group: GroupActivityEntity) {
        viewModelScope.launch {
            repository.joinOrWaitlistGroup(group)
            showBanner(if (group.bookedSeats < group.maxSeats) "Joined ${group.title}" else "Added to waitlist for ${group.title}")
        }
    }

    fun addEmergencyContact(name: String, relation: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            repository.addEmergencyContact(name, relation, phone)
            showBanner("Trusted emergency contact added")
        }
    }

    fun triggerSos(bookingId: String, location: String, liveShare: Boolean, notes: String) {
        viewModelScope.launch {
            repository.triggerSosIncident(bookingId, location, liveShare, notes)
            showBanner("SOS incident logged & emergency contacts alerted")
        }
    }

    fun createCorporateQuote(brief: String, dept: String, size: Int, budget: Int) {
        viewModelScope.launch {
            repository.createCorporateQuotation(brief, dept, size, budget)
            showBanner("Corporate quotation request submitted")
        }
    }

    fun approveCorporateQuote(quote: CorporateQuotationEntity) {
        viewModelScope.launch {
            repository.approveCorporateQuote(quote)
            showBanner("Corporate agreement digitally signed")
        }
    }

    fun submitTicket(category: String, subject: String, desc: String) {
        val isPremium = uiState.value.user?.subscriptionTier == "PREMIUM"
        viewModelScope.launch {
            repository.submitSupportTicket(category, subject, desc, isPremium)
            showBanner("Support ticket submitted (${if (isPremium) "Priority" else "Standard"})")
        }
    }

    fun updateProfileAndPrivacy(
        bio: String,
        language: String,
        hideAge: Boolean,
        maskLocation: Boolean,
        twoFactorEnabled: Boolean,
        twoFactorMethod: String,
        highContrast: Boolean,
        fontScale: Float
    ) {
        viewModelScope.launch {
            repository.updateProfileSettings(bio, language, hideAge, maskLocation, twoFactorEnabled, twoFactorMethod)
            repository.setHighContrast(highContrast)
            repository.setFontScale(fontScale)
            showBanner("Profile, privacy & accessibility settings saved")
        }
    }

    fun updateNotificationChannels(push: Boolean, sms: Boolean, email: Boolean, whatsapp: Boolean, promoOptOut: Boolean) {
        viewModelScope.launch {
            repository.updateNotificationPrefs(push, sms, email, whatsapp, promoOptOut)
            showBanner("Notification channels updated")
        }
    }

    fun markNotificationsRead() {
        viewModelScope.launch { repository.markNotificationsRead() }
    }

    fun updateAdminRates(standardPct: Double, premiumPct: Double, cancelWindowHrs: Int, lateRefundPct: Int, cashbackPct: Double) {
        val current = uiState.value.adminConfig ?: return
        viewModelScope.launch {
            repository.updateAdminConfig(
                current.copy(
                    standardCommissionPct = standardPct,
                    premiumCommissionPct = premiumPct,
                    freeCancelWindowHours = cancelWindowHrs,
                    lateCancelRefundPct = lateRefundPct,
                    premiumCashbackPct = cashbackPct
                )
            )
            showBanner("Admin rules updated across marketplace")
        }
    }

    fun refreshAiRecommendations() {
        val user = uiState.value.user
        val interests = user?.interestsCsv?.split(",")?.filter { it.isNotBlank() } ?: listOf("Coffee", "Culture")
        val city = user?.city ?: uiState.value.preferences.selectedCity
        val mode = user?.activeMode ?: "CUSTOMER"
        viewModelScope.launch {
            _localState.update { it.copy(aiLoading = true) }
            val result = aiRepository.generateRecommendations(interests, city, mode)
            _localState.update { it.copy(aiRecommendation = result, aiLoading = false) }
        }
    }

    fun askAiAssistant(prompt: String) {
        if (prompt.isBlank()) return
        val user = uiState.value.user
        val mode = user?.activeMode ?: "CUSTOMER"
        val city = user?.city ?: "Mumbai"
        viewModelScope.launch {
            _localState.update { it.copy(aiLoading = true) }
            val reply = aiRepository.askAssistant(prompt, mode, "$city, India (INR)")
            _localState.update {
                it.copy(
                    aiAssistantHistory = it.aiAssistantHistory + (prompt to reply),
                    aiLoading = false
                )
            }
        }
    }
}
