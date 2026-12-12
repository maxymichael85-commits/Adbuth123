package com.example.data.repository

import android.content.Context
import com.example.data.local.*
import kotlinx.coroutines.flow.Flow
import kotlin.math.roundToInt
import kotlin.random.Random

class CompanioRepository(
    private val dao: CompanioDao,
    private val prefs: SessionPreferences
) {
    constructor(context: Context) : this(
        CompanioDatabase.getInstance(context).companioDao(),
        SessionPreferences(context.applicationContext)
    )

    val userAccount: Flow<UserAccountEntity?> = dao.observeUserAccount()
    val providers: Flow<List<ProviderProfileEntity>> = dao.observeProviders()
    val categories: Flow<List<ActivityCategoryEntity>> = dao.observeCategories()
    val bookings: Flow<List<BookingEntity>> = dao.observeBookings()
    val messages: Flow<List<MessageEntity>> = dao.observeMessages()
    val wallet: Flow<WalletAccountEntity?> = dao.observeWalletAccount()
    val transactions: Flow<List<WalletTransactionEntity>> = dao.observeTransactions()
    val reviews: Flow<List<ReviewEntity>> = dao.observeReviews()
    val emergencyContacts: Flow<List<EmergencyContactEntity>> = dao.observeEmergencyContacts()
    val sosIncidents: Flow<List<SosIncidentEntity>> = dao.observeSosIncidents()
    val groupActivities: Flow<List<GroupActivityEntity>> = dao.observeGroupActivities()
    val corporateAccount: Flow<CorporateAccountEntity?> = dao.observeCorporateAccount()
    val corporateQuotations: Flow<List<CorporateQuotationEntity>> = dao.observeCorporateQuotations()
    val loyaltyReferral: Flow<LoyaltyReferralEntity?> = dao.observeLoyaltyReferral()
    val supportTickets: Flow<List<SupportTicketEntity>> = dao.observeSupportTickets()
    val notifications: Flow<List<NotificationItemEntity>> = dao.observeNotifications()
    val adminConfig: Flow<AdminConfigEntity?> = dao.observeAdminConfig()
    val providerCoupons: Flow<List<ProviderCouponEntity>> = dao.observeProviderCoupons()
    val appPreferences: Flow<AppPreferencesState> = prefs.preferences

    suspend fun ensureSeeded() {
        CompanioSeeder.seedIfEmpty(dao)
    }

    suspend fun switchMode(newMode: String) {
        val current = dao.getUserAccountOnce() ?: return
        dao.upsertUserAccount(current.copy(activeMode = newMode))
    }

    suspend fun updateOnboardingStep(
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
        val current = dao.getUserAccountOnce() ?: return
        val adultOk = (2026 - birthYear) >= 18
        dao.upsertUserAccount(
            current.copy(
                fullName = fullName.ifBlank { current.fullName },
                birthYear = birthYear,
                isAdultConfirmed = adultOk,
                phoneNumber = phone.ifBlank { current.phoneNumber },
                email = email.ifBlank { current.email },
                activeLanguage = language,
                interestsCsv = interests.joinToString(","),
                locationConsentGranted = locationConsent,
                termsAccepted = termsAccepted,
                isKycVerified = if (verifyKycNow && adultOk) true else current.isKycVerified,
                kycStatus = if (verifyKycNow && adultOk) "VERIFIED" else current.kycStatus,
                onboardingCompleted = completeNow && adultOk && termsAccepted
            )
        )
        if (verifyKycNow && adultOk) {
            dao.upsertVerification(
                IdentityVerificationEntity(
                    verificationId = "kyc_001",
                    userId = current.userId,
                    documentType = "AADHAAR_MASKED",
                    documentLastFour = "4829",
                    selfieLivenessScore = 98,
                    status = "VERIFIED",
                    verifiedAtLabel = "Verified (Local KYC Sandbox)",
                    retentionNote = "Encrypted & masked per India DPDP data minimization policy"
                )
            )
        }
    }

    suspend fun completeKycVerification(docType: String, lastFour: String) {
        val current = dao.getUserAccountOnce() ?: return
        if (!current.isAdultConfirmed) return
        dao.upsertUserAccount(current.copy(isKycVerified = true, kycStatus = "VERIFIED"))
        dao.upsertVerification(
            IdentityVerificationEntity(
                verificationId = "kyc_001",
                userId = current.userId,
                documentType = docType,
                documentLastFour = lastFour.takeLast(4).padStart(4, '0'),
                selfieLivenessScore = 98,
                status = "VERIFIED",
                verifiedAtLabel = "Verified Today · Liveness 98%",
                retentionNote = "Encrypted & masked; auto-purged upon account deletion"
            )
        )
        dao.insertNotification(
            NotificationItemEntity(
                notificationId = "ntf_${System.currentTimeMillis()}",
                title = "Identity Verification Approved",
                body = "Your verified badge is now active across customer and provider modes.",
                channel = "IN_APP",
                category = "SAFETY",
                isRead = false,
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleProviderOnline(online: Boolean) {
        val current = dao.getUserAccountOnce() ?: return
        dao.upsertUserAccount(current.copy(providerOnline = online))
    }

    suspend fun updateProfileSettings(
        bio: String,
        language: String,
        hideAge: Boolean,
        maskLocation: Boolean,
        twoFactorEnabled: Boolean,
        twoFactorMethod: String
    ) {
        val current = dao.getUserAccountOnce() ?: return
        dao.upsertUserAccount(
            current.copy(
                bio = bio,
                activeLanguage = language,
                privacyHideAge = hideAge,
                privacyMaskLocation = maskLocation,
                twoFactorEnabled = twoFactorEnabled,
                twoFactorMethod = twoFactorMethod
            )
        )
    }

    suspend fun toggleProviderFavourite(provider: ProviderProfileEntity) {
        dao.updateProvider(provider.copy(isFavourite = !provider.isFavourite))
    }

    suspend fun toggleProviderFollow(provider: ProviderProfileEntity) {
        dao.updateProvider(provider.copy(isFollowed = !provider.isFollowed))
    }

    suspend fun blockProvider(provider: ProviderProfileEntity) {
        dao.updateProvider(provider.copy(isBlocked = true))
    }

    suspend fun createBooking(
        user: UserAccountEntity,
        provider: ProviderProfileEntity,
        category: ActivityCategoryEntity,
        adminConfig: AdminConfigEntity,
        activityTitle: String,
        bookingType: String,
        sessionMode: String,
        scheduledLabel: String,
        durationHours: Int,
        meetingVenue: String,
        venueSource: String,
        useWalletBalance: Boolean,
        paymentMethod: String,
        wallet: WalletAccountEntity?
    ): Result<BookingEntity> {
        if (!user.isAdultConfirmed || !user.isKycVerified) {
            return Result.failure(IllegalStateException("Complete 18+ age & identity verification before booking."))
        }
        val gross = provider.hourlyRateInr * durationHours
        val commissionPct = if (provider.isPremiumProvider) adminConfig.premiumCommissionPct else adminConfig.standardCommissionPct
        val commissionAmt = (gross * commissionPct / 100.0).roundToInt()
        val platformFee = (gross * 0.03).roundToInt().coerceAtLeast(40)
        val providerNet = gross - commissionAmt
        val totalPayable = gross + platformFee

        val availableWallet = wallet?.customerAvailableInr ?: 0
        val walletUsed = if (useWalletBalance) minOf(availableWallet, totalPayable) else 0
        val pin = Random.nextInt(100000, 999999).toString()
        val isInstant = bookingType == "INSTANT"
        val status = if (isInstant) "CONFIRMED" else "PENDING_APPROVAL"

        val booking = BookingEntity(
            bookingId = "bkg_${System.currentTimeMillis()}",
            customerId = user.userId,
            providerId = provider.providerId,
            providerName = provider.displayName,
            activityTitle = activityTitle.ifBlank { "${category.title} with ${provider.displayName}" },
            categoryTitle = category.title,
            bookingType = bookingType,
            sessionMode = sessionMode,
            groupType = "INDIVIDUAL",
            scheduledDateLabel = scheduledLabel,
            durationHours = durationHours,
            meetingVenue = meetingVenue,
            venueSource = venueSource,
            grossAmountInr = gross,
            platformFeeInr = platformFee,
            commissionRatePct = commissionPct,
            commissionAmountInr = commissionAmt,
            providerNetInr = providerNet,
            walletUsedInr = walletUsed,
            paymentMethod = if (walletUsed > 0 && walletUsed < totalPayable) "Wallet + $paymentMethod" else if (walletUsed == totalPayable) "Companio Wallet" else paymentMethod,
            paymentStatus = "AUTHORIZED",
            status = status,
            bookingPin = pin,
            customerConfirmedCompletion = false,
            providerConfirmedCompletion = false,
            participantCount = 1,
            cancellationWindowNote = "Free cancellation >${adminConfig.freeCancelWindowHours}h prior; ${adminConfig.lateCancelRefundPct}% refund later",
            createdAt = System.currentTimeMillis()
        )
        dao.upsertBooking(booking)

        if (wallet != null && walletUsed > 0) {
            dao.upsertWalletAccount(wallet.copy(customerAvailableInr = (wallet.customerAvailableInr - walletUsed).coerceAtLeast(0)))
        }
        dao.insertTransaction(
            WalletTransactionEntity(
                txId = "tx_${System.currentTimeMillis()}",
                currencyCode = "INR",
                title = "Booking ${if (isInstant) "Confirmed" else "Auth"} · ${provider.displayName}",
                category = "BOOKING_PAYMENT",
                grossInr = gross,
                feeInr = platformFee,
                netInr = totalPayable,
                isCredit = false,
                status = "PENDING",
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationItemEntity(
                notificationId = "ntf_${System.currentTimeMillis()}",
                title = if (isInstant) "Booking Confirmed" else "Request Sent",
                body = "${booking.activityTitle} (${booking.scheduledDateLabel}). Reminder scheduled 1h prior.",
                channel = "IN_APP",
                category = "BOOKING",
                isRead = false,
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
        return Result.success(booking)
    }

    suspend fun updateBookingLifecycle(
        booking: BookingEntity,
        action: String,
        adminConfig: AdminConfigEntity,
        user: UserAccountEntity?,
        wallet: WalletAccountEntity?,
        loyalty: LoyaltyReferralEntity?
    ) {
        when (action) {
            "ACCEPT_REQUEST" -> {
                dao.upsertBooking(booking.copy(status = "CONFIRMED"))
            }
            "DECLINE_REQUEST", "PROVIDER_CANCEL" -> {
                val refundTotal = booking.grossAmountInr + booking.platformFeeInr
                dao.upsertBooking(booking.copy(status = "CANCELLED", paymentStatus = "REFUNDED"))
                if (wallet != null) {
                    dao.upsertWalletAccount(wallet.copy(refundCreditsInr = wallet.refundCreditsInr + refundTotal))
                }
                dao.insertTransaction(
                    WalletTransactionEntity(
                        txId = "tx_ref_${System.currentTimeMillis()}",
                        currencyCode = "INR",
                        title = "100% Provider Cancellation Refund · ${booking.providerName}",
                        category = "REFUND_CREDIT",
                        grossInr = refundTotal,
                        feeInr = 0,
                        netInr = refundTotal,
                        isCredit = true,
                        status = "SETTLED",
                        timestampLabel = "Just now",
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            "CUSTOMER_CANCEL_EARLY" -> {
                val refundTotal = booking.grossAmountInr + booking.platformFeeInr
                dao.upsertBooking(booking.copy(status = "CANCELLED", paymentStatus = "REFUNDED"))
                if (wallet != null) {
                    dao.upsertWalletAccount(wallet.copy(refundCreditsInr = wallet.refundCreditsInr + refundTotal))
                }
            }
            "CUSTOMER_CANCEL_LATE" -> {
                val refundAmt = (booking.grossAmountInr * adminConfig.lateCancelRefundPct / 100.0).roundToInt()
                dao.upsertBooking(booking.copy(status = "CANCELLED", paymentStatus = "PARTIAL_REFUND"))
                if (wallet != null) {
                    dao.upsertWalletAccount(wallet.copy(refundCreditsInr = wallet.refundCreditsInr + refundAmt))
                }
            }
            "CHECK_IN" -> {
                dao.upsertBooking(booking.copy(status = "CHECKED_IN"))
            }
            "CONFIRM_COMPLETION" -> {
                val isProvider = user?.activeMode == "PROVIDER"
                val custDone = if (!isProvider) true else booking.customerConfirmedCompletion
                val provDone = if (isProvider) true else booking.providerConfirmedCompletion
                val bothDone = custDone && provDone
                val updated = booking.copy(
                    customerConfirmedCompletion = custDone,
                    providerConfirmedCompletion = provDone,
                    status = if (bothDone) "COMPLETED" else booking.status,
                    paymentStatus = if (bothDone) "SETTLED" else booking.paymentStatus
                )
                dao.upsertBooking(updated)
                if (bothDone) {
                    if (wallet != null) {
                        val cashback = if (user?.subscriptionTier == "PREMIUM") {
                            (booking.grossAmountInr * adminConfig.premiumCashbackPct / 100.0).roundToInt()
                        } else 0
                        dao.upsertWalletAccount(
                            wallet.copy(
                                providerTotalEarningsInr = wallet.providerTotalEarningsInr + booking.providerNetInr,
                                providerAvailableEarningsInr = wallet.providerAvailableEarningsInr + booking.providerNetInr,
                                cashbackCreditsInr = wallet.cashbackCreditsInr + cashback
                            )
                        )
                    }
                    if (loyalty != null) {
                        val newPoints = loyalty.loyaltyPoints + 150
                        val newTier = when {
                            newPoints >= 5000 -> "PLATINUM"
                            newPoints >= 1500 -> "GOLD"
                            newPoints >= 500 -> "SILVER"
                            else -> "BRONZE"
                        }
                        dao.upsertLoyaltyReferral(loyalty.copy(loyaltyPoints = newPoints, rewardLevel = newTier))
                    }
                }
            }
            "DISPUTE" -> {
                dao.upsertBooking(booking.copy(status = "DISPUTED", paymentStatus = "HELD_DISPUTE"))
                dao.insertSupportTicket(
                    SupportTicketEntity(
                        ticketId = "tkt_${System.currentTimeMillis()}",
                        category = "Booking Dispute",
                        subject = "Settlement Hold · ${booking.activityTitle}",
                        description = "Participants disagreed on completion. Funds held for human Trust & Safety review.",
                        priorityLabel = "High",
                        status = "OPEN",
                        createdAtLabel = "Just now",
                        createdAt = System.currentTimeMillis()
                    )
                )
            }
            "RESCHEDULE" -> {
                dao.upsertBooking(booking.copy(status = "RESCHEDULE_REQUESTED"))
            }
        }
    }

    suspend fun sendMessage(
        threadId: String,
        bookingId: String,
        peerName: String,
        body: String,
        messageType: String,
        isConfirmed: Boolean,
        isGroup: Boolean,
        flaggedModeration: Boolean
    ) {
        dao.insertMessage(
            MessageEntity(
                messageId = "msg_${System.currentTimeMillis()}",
                threadId = threadId,
                bookingId = bookingId,
                peerName = peerName,
                isFromCurrentUser = true,
                body = body,
                messageType = messageType,
                isBookingConfirmed = isConfirmed,
                isGroupChat = isGroup,
                isFlaggedModeration = flaggedModeration,
                sentAtLabel = "Now",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun submitReview(booking: BookingEntity, rating: Int, comment: String, authorName: String, authorRole: String) {
        dao.insertReview(
            ReviewEntity(
                reviewId = "rev_${System.currentTimeMillis()}",
                bookingId = booking.bookingId,
                targetId = booking.providerId,
                targetName = booking.providerName,
                authorName = authorName,
                authorRole = authorRole,
                rating = rating.coerceIn(1, 5),
                comment = comment,
                verifiedBooking = true,
                isReported = false,
                createdAtLabel = "Just now"
            )
        )
    }

    suspend fun topUpCustomerWallet(amountInr: Int, wallet: WalletAccountEntity) {
        dao.upsertWalletAccount(wallet.copy(customerAvailableInr = wallet.customerAvailableInr + amountInr))
        dao.insertTransaction(
            WalletTransactionEntity(
                txId = "tx_top_${System.currentTimeMillis()}",
                currencyCode = "INR",
                title = "UPI Wallet Top-Up",
                category = "WALLET_TOPUP",
                grossInr = amountInr,
                feeInr = 0,
                netInr = amountInr,
                isCredit = true,
                status = "SETTLED",
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun requestProviderPayout(
        amountInr: Int,
        rail: String,
        wallet: WalletAccountEntity,
        user: UserAccountEntity,
        adminConfig: AdminConfigEntity
    ): Result<Unit> {
        val isPremium = user.subscriptionTier == "PREMIUM"
        val minLimit = if (isPremium) adminConfig.minWithdrawalPremiumInr else adminConfig.minWithdrawalFreeInr
        val fee = if (isPremium) adminConfig.payoutFeePremiumInr else adminConfig.payoutFeeFreeInr
        if (amountInr < minLimit) {
            return Result.failure(IllegalArgumentException("Minimum payout for ${user.subscriptionTier} plan is ₹$minLimit."))
        }
        if (amountInr > wallet.providerAvailableEarningsInr) {
            return Result.failure(IllegalArgumentException("Insufficient available provider earnings."))
        }
        dao.upsertWalletAccount(
            wallet.copy(
                providerAvailableEarningsInr = wallet.providerAvailableEarningsInr - amountInr,
                payoutRail = rail
            )
        )
        dao.insertTransaction(
            WalletTransactionEntity(
                txId = "tx_pay_${System.currentTimeMillis()}",
                currencyCode = "INR",
                title = "Payout via $rail (${wallet.payoutDestinationMasked})",
                category = "PAYOUT_WITHDRAWAL",
                grossInr = amountInr,
                feeInr = fee,
                netInr = (amountInr - fee).coerceAtLeast(0),
                isCredit = false,
                status = "SETTLED",
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
        return Result.success(Unit)
    }

    suspend fun redeemLoyaltyPoints(pointsToRedeem: Int, loyalty: LoyaltyReferralEntity, wallet: WalletAccountEntity, adminConfig: AdminConfigEntity): Result<Int> {
        if (pointsToRedeem < 200 || pointsToRedeem > loyalty.loyaltyPoints) {
            return Result.failure(IllegalArgumentException("Redeem between 200 and ${loyalty.loyaltyPoints} points."))
        }
        val creditInr = pointsToRedeem / adminConfig.pointsPerInrConversion
        dao.upsertLoyaltyReferral(loyalty.copy(loyaltyPoints = loyalty.loyaltyPoints - pointsToRedeem))
        dao.upsertWalletAccount(wallet.copy(customerAvailableInr = wallet.customerAvailableInr + creditInr))
        dao.insertTransaction(
            WalletTransactionEntity(
                txId = "tx_loy_${System.currentTimeMillis()}",
                currencyCode = "INR",
                title = "Loyalty Points Redeemed ($pointsToRedeem pts)",
                category = "LOYALTY_REDEMPTION",
                grossInr = creditInr,
                feeInr = 0,
                netInr = creditInr,
                isCredit = true,
                status = "SETTLED",
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
        return Result.success(creditInr)
    }

    suspend fun updateSubscription(tier: String, cycle: String, startTrial: Boolean) {
        val current = dao.getUserAccountOnce() ?: return
        dao.upsertUserAccount(
            current.copy(
                subscriptionTier = tier,
                subscriptionCycle = cycle,
                trialActive = startTrial
            )
        )
    }

    suspend fun applyProviderCoupon(couponCode: String, currentCoupons: List<ProviderCouponEntity>): Result<ProviderCouponEntity> {
        val match = currentCoupons.firstOrNull { it.couponCode.equals(couponCode.trim(), ignoreCase = true) }
            ?: return Result.failure(IllegalArgumentException("Coupon code not found or ineligible."))
        // One coupon per transaction, no stacking
        val updated = currentCoupons.map { it.copy(isApplied = it.couponCode == match.couponCode) }
        dao.upsertProviderCoupons(updated)
        return Result.success(match.copy(isApplied = true))
    }

    suspend fun joinOrWaitlistGroup(group: GroupActivityEntity) {
        if (group.isJoined || group.isWaitlisted) return
        val hasSpace = group.bookedSeats < group.maxSeats
        val updated = if (hasSpace) {
            group.copy(bookedSeats = group.bookedSeats + 1, isJoined = true)
        } else {
            group.copy(waitlistCount = group.waitlistCount + 1, isWaitlisted = true)
        }
        dao.upsertGroupActivity(updated)
    }

    suspend fun addEmergencyContact(name: String, relation: String, phone: String) {
        val masked = if (phone.length >= 4) "+91 ••••• ${phone.takeLast(4)}" else "+91 ••••• 0000"
        dao.upsertEmergencyContact(
            EmergencyContactEntity(
                contactId = "ec_${System.currentTimeMillis()}",
                name = name,
                relation = relation,
                maskedPhone = masked,
                autoShareBookings = true
            )
        )
    }

    suspend fun triggerSosIncident(bookingId: String, locationSummary: String, liveShareConsented: Boolean, notes: String) {
        dao.insertSosIncident(
            SosIncidentEntity(
                incidentId = "sos_${System.currentTimeMillis()}",
                bookingId = bookingId.ifBlank { "GENERAL_ACTIVE" },
                locationSummary = locationSummary,
                liveShareConsented = liveShareConsented,
                emergencyContactsNotified = true,
                supportTeamNotified = true,
                status = "OPEN_INVESTIGATING",
                notes = notes.ifBlank { "SOS triggered via in-app Safety Shield" },
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
        dao.insertNotification(
            NotificationItemEntity(
                notificationId = "ntf_sos_${System.currentTimeMillis()}",
                title = "SOS Incident Logged & Contacts Alerted",
                body = "Audit log created. Emergency support queue notified. Note: local 112 integration requires carrier dialer confirmation.",
                channel = "SMS",
                category = "SAFETY",
                isRead = false,
                timestampLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun createCorporateQuotation(brief: String, department: String, groupSize: Int, budgetInr: Int) {
        dao.insertCorporateQuotation(
            CorporateQuotationEntity(
                quoteId = "qt_${System.currentTimeMillis()}",
                activityBrief = brief,
                departmentName = department,
                groupSize = groupSize,
                proposedBudgetInr = budgetInr,
                providerProposalsCount = 1,
                status = "MANAGER_APPROVAL",
                scheduledLabel = "Pending Schedule"
            )
        )
    }

    suspend fun approveCorporateQuote(quote: CorporateQuotationEntity) {
        dao.insertCorporateQuotation(quote.copy(status = "CONTRACT_SIGNED"))
    }

    suspend fun submitSupportTicket(category: String, subject: String, description: String, isPremium: Boolean) {
        dao.insertSupportTicket(
            SupportTicketEntity(
                ticketId = "tkt_${System.currentTimeMillis()}",
                category = category,
                subject = subject,
                description = description,
                priorityLabel = if (isPremium) "Priority" else "Standard",
                status = "OPEN",
                createdAtLabel = "Just now",
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun updateAdminConfig(updated: AdminConfigEntity) {
        dao.upsertAdminConfig(updated)
    }

    suspend fun markNotificationsRead() = dao.markAllNotificationsRead()
    suspend fun setHighContrast(enabled: Boolean) = prefs.setHighContrast(enabled)
    suspend fun setFontScale(scale: Float) = prefs.setFontScale(scale)
    suspend fun setSelectedCity(city: String) = prefs.setSelectedCity(city)
    suspend fun updateNotificationPrefs(push: Boolean, sms: Boolean, email: Boolean, whatsapp: Boolean, promoOptOut: Boolean) =
        prefs.updateNotificationPrefs(push, sms, email, whatsapp, promoOptOut)
}
