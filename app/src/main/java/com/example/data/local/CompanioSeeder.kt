package com.example.data.local

object CompanioSeeder {

    suspend fun seedIfEmpty(dao: CompanioDao) {
        if (dao.getUserAccountOnce() != null) return

        val now = System.currentTimeMillis()
        val uid = "usr_aarav_in"

        dao.upsertUserAccount(
            UserAccountEntity(
                userId = uid,
                fullName = "Aarav Deshmukh",
                phoneNumber = "+91 98204 •••• 12",
                email = "aarav.d@companio.in",
                birthYear = 1995,
                isAdultConfirmed = true,
                activeMode = "CUSTOMER",
                activeLanguage = "English",
                activeCountry = "IN",
                activeCurrency = "INR",
                isPhoneVerified = true,
                isEmailVerified = true,
                isKycVerified = false, // Requires completing final ID/selfie step or verifying in onboarding
                kycStatus = "PENDING_REVIEW",
                subscriptionTier = "FREE",
                subscriptionCycle = "MONTHLY",
                trialActive = false,
                twoFactorEnabled = true,
                twoFactorMethod = "SMS_OTP",
                privacyHideAge = false,
                privacyMaskLocation = true,
                providerOnline = true,
                interestsCsv = "Coffee & Conversation,Art Exhibitions,Chess & Strategy,Co-Working",
                languagesCsv = "English,Hindi,Marathi",
                city = "Mumbai",
                bio = "Product strategist & architecture enthusiast. Open to curated gallery walks, specialty coffee conversations, and focused co-working sprints.",
                termsAccepted = true,
                locationConsentGranted = false,
                onboardingCompleted = true,
                createdAt = now - 86_400_000L * 14
            )
        )

        dao.upsertVerification(
            IdentityVerificationEntity(
                verificationId = "kyc_001",
                userId = uid,
                documentType = "AADHAAR_MASKED",
                documentLastFour = "4829",
                selfieLivenessScore = 96,
                status = "PENDING_REVIEW",
                verifiedAtLabel = "Awaiting 1-tap Liveness Confirmation",
                retentionNote = "Encrypted & masked per India DPDP data minimization policy"
            )
        )

        dao.upsertAdminConfig(
            AdminConfigEntity(
                countryCode = "IN",
                standardCommissionPct = 18.0,
                premiumCommissionPct = 10.0,
                freeCancelWindowHours = 12,
                lateCancelRefundPct = 50,
                premiumCashbackPct = 5.0,
                minWithdrawalFreeInr = 1000,
                minWithdrawalPremiumInr = 500,
                payoutFeeFreeInr = 25,
                payoutFeePremiumInr = 0,
                pointsPerInrConversion = 10,
                activeFraudFlagsCount = 2,
                activeSessionsCount = 2
            )
        )

        dao.upsertCategories(
            listOf(
                ActivityCategoryEntity(
                    categoryId = "cat_conversation",
                    title = "Conversation & Coffee",
                    subtitle = "Meaningful dialogue at curated public cafes",
                    baseHourlyInr = 1200,
                    standardCommissionPct = 18.0,
                    premiumCommissionPct = 10.0,
                    safetyNote = "Recommended at verified public cafes & lounges"
                ),
                ActivityCategoryEntity(
                    categoryId = "cat_explore",
                    title = "City Walks & Culture",
                    subtitle = "Museums, heritage trails, galleries & local food",
                    baseHourlyInr = 1500,
                    standardCommissionPct = 18.0,
                    premiumCommissionPct = 10.0,
                    safetyNote = "Public cultural venues & daylight itineraries"
                ),
                ActivityCategoryEntity(
                    categoryId = "cat_games",
                    title = "Games & Hobbies",
                    subtitle = "Chess, board games, padel, photography & music",
                    baseHourlyInr = 1350,
                    standardCommissionPct = 18.0,
                    premiumCommissionPct = 10.0,
                    safetyNote = "Board-game cafes & public sports clubs"
                ),
                ActivityCategoryEntity(
                    categoryId = "cat_events",
                    title = "Public Events & Galas",
                    subtitle = "Concerts, theatre, book launches & art openings",
                    baseHourlyInr = 2000,
                    standardCommissionPct = 18.0,
                    premiumCommissionPct = 10.0,
                    safetyNote = "Ticketed public venues with check-in PIN"
                ),
                ActivityCategoryEntity(
                    categoryId = "cat_cowork",
                    title = "Study & Co-Working",
                    subtitle = "Focused accountability sprints & deep work",
                    baseHourlyInr = 950,
                    standardCommissionPct = 15.0,
                    premiumCommissionPct = 8.0,
                    safetyNote = "Online video or public co-working lounges"
                )
            )
        )

        dao.upsertProviders(
            listOf(
                ProviderProfileEntity(
                    providerId = "prv_arjun",
                    displayName = "Arjun Malhotra",
                    age = 31,
                    showAge = true,
                    headline = "Architectural Historian & Specialty Coffee Connoisseur",
                    bio = "Former Kala Ghoda heritage curator offering engaging city walks, museum deep-dives, and articulate evening conversation over pour-over coffee.",
                    city = "Mumbai",
                    area = "Bandra West & Fort",
                    distanceKm = 2.4,
                    hourlyRateInr = 1800,
                    rating = 4.94,
                    reviewCount = 86,
                    languagesCsv = "English,Hindi,Marathi",
                    categoriesCsv = "City Walks & Culture,Conversation & Coffee,Public Events & Galas",
                    interestsCsv = "Art Deco Architecture,Jazz,Specialty Coffee,Cinema",
                    durationsCsv = "1h,2h,4h",
                    availableOnline = true,
                    availableInPerson = true,
                    availableNow = true,
                    isVerified = true,
                    isFeatured = true,
                    isPremiumProvider = true,
                    avatarKey = "arjun",
                    weeklyScheduleSummary = "Mon–Sat · 10:00 AM – 8:30 PM",
                    profileViews = 1420,
                    searchVisibilityScore = 96,
                    isFavourite = true,
                    isFollowed = true,
                    isBlocked = false
                ),
                ProviderProfileEntity(
                    providerId = "prv_meera",
                    displayName = "Meera Nair",
                    age = 28,
                    showAge = true,
                    headline = "Classical Cellist, Book Club Host & Event Companion",
                    bio = "Warm, thoughtful conversationalist for symphony evenings, gallery previews, board-game lounges, and structured creative co-working sessions.",
                    city = "Mumbai",
                    area = "BKC & Lower Parel",
                    distanceKm = 4.1,
                    hourlyRateInr = 2100,
                    rating = 4.97,
                    reviewCount = 114,
                    languagesCsv = "English,Hindi,Malayalam,Tamil",
                    categoriesCsv = "Public Events & Galas,Conversation & Coffee,Study & Co-Working",
                    interestsCsv = "Chamber Music,Literature,Theatre,Tea Tasting",
                    durationsCsv = "1h,2h,3h",
                    availableOnline = true,
                    availableInPerson = true,
                    availableNow = true,
                    isVerified = true,
                    isFeatured = true,
                    isPremiumProvider = true,
                    avatarKey = "meera",
                    weeklyScheduleSummary = "Tue–Sun · 11:00 AM – 9:00 PM",
                    profileViews = 1890,
                    searchVisibilityScore = 98,
                    isFavourite = true,
                    isFollowed = false,
                    isBlocked = false
                ),
                ProviderProfileEntity(
                    providerId = "prv_kabir",
                    displayName = "Kabir Sengupta",
                    age = 36,
                    showAge = false,
                    headline = "FIDE Chess Coach, Startup Mentor & Padel Partner",
                    bio = "Enjoy competitive strategy games, crisp analytical dialogue, and high-focus accountability co-working across South Mumbai and Bengaluru.",
                    city = "Bengaluru",
                    area = "Indiranagar",
                    distanceKm = 6.8,
                    hourlyRateInr = 1500,
                    rating = 4.89,
                    reviewCount = 63,
                    languagesCsv = "English,Hindi,Bengali,Kannada",
                    categoriesCsv = "Games & Hobbies,Study & Co-Working,Conversation & Coffee",
                    interestsCsv = "Chess,Padel,Economics,Filter Coffee",
                    durationsCsv = "1h,2h,4h",
                    availableOnline = true,
                    availableInPerson = true,
                    availableNow = false,
                    isVerified = true,
                    isFeatured = false,
                    isPremiumProvider = false,
                    avatarKey = "kabir",
                    weeklyScheduleSummary = "Wed–Sun · 2:00 PM – 10:00 PM",
                    profileViews = 760,
                    searchVisibilityScore = 81,
                    isFavourite = false,
                    isFollowed = false,
                    isBlocked = false
                )
            )
        )

        dao.upsertBookings(
            listOf(
                BookingEntity(
                    bookingId = "bkg_101",
                    customerId = uid,
                    providerId = "prv_meera",
                    providerName = "Meera Nair",
                    activityTitle = "NCPA Jazz Evening & Pre-Show Espresso",
                    categoryTitle = "Public Events & Galas",
                    bookingType = "INSTANT",
                    sessionMode = "IN_PERSON",
                    groupType = "INDIVIDUAL",
                    scheduledDateLabel = "Today · 6:30 PM",
                    durationHours = 2,
                    meetingVenue = "Blue Tokai Roasters, Nariman Point (Public Venue)",
                    venueSource = "PLATFORM_PUBLIC",
                    grossAmountInr = 4200,
                    platformFeeInr = 120,
                    commissionRatePct = 10.0,
                    commissionAmountInr = 420,
                    providerNetInr = 3780,
                    walletUsedInr = 500,
                    paymentMethod = "UPI + Wallet",
                    paymentStatus = "AUTHORIZED",
                    status = "CONFIRMED",
                    bookingPin = "849201",
                    customerConfirmedCompletion = false,
                    providerConfirmedCompletion = false,
                    participantCount = 1,
                    cancellationWindowNote = "Free cancellation up to 12h before start; 50% refund afterwards",
                    createdAt = now - 3_600_000L * 5
                ),
                BookingEntity(
                    bookingId = "bkg_102",
                    customerId = uid,
                    providerId = "prv_arjun",
                    providerName = "Arjun Malhotra",
                    activityTitle = "Kala Ghoda Art Deco Heritage Walk",
                    categoryTitle = "City Walks & Culture",
                    bookingType = "REQUEST_APPROVAL",
                    sessionMode = "IN_PERSON",
                    groupType = "INDIVIDUAL",
                    scheduledDateLabel = "Sun · 10:00 AM",
                    durationHours = 2,
                    meetingVenue = "Jehangir Art Gallery Steps (Public Venue)",
                    venueSource = "MUTUAL",
                    grossAmountInr = 3600,
                    platformFeeInr = 90,
                    commissionRatePct = 10.0,
                    commissionAmountInr = 360,
                    providerNetInr = 3240,
                    walletUsedInr = 0,
                    paymentMethod = "UPI (GPay / PhonePe)",
                    paymentStatus = "AUTHORIZED",
                    status = "PENDING_APPROVAL",
                    bookingPin = "517390",
                    customerConfirmedCompletion = false,
                    providerConfirmedCompletion = false,
                    participantCount = 1,
                    cancellationWindowNote = "Full refund if provider declines or cancels",
                    createdAt = now - 3_600_000L * 2
                ),
                BookingEntity(
                    bookingId = "bkg_100",
                    customerId = uid,
                    providerId = "prv_kabir",
                    providerName = "Kabir Sengupta",
                    activityTitle = "Rapid Chess & Strategy Session",
                    categoryTitle = "Games & Hobbies",
                    bookingType = "INSTANT",
                    sessionMode = "ONLINE",
                    groupType = "INDIVIDUAL",
                    scheduledDateLabel = "Last Tue · 7:00 PM",
                    durationHours = 1,
                    meetingVenue = "Companio Encrypted Video Lounge",
                    venueSource = "PLATFORM_PUBLIC",
                    grossAmountInr = 1500,
                    platformFeeInr = 50,
                    commissionRatePct = 18.0,
                    commissionAmountInr = 270,
                    providerNetInr = 1230,
                    walletUsedInr = 0,
                    paymentMethod = "HDFC Visa ••4410",
                    paymentStatus = "SETTLED",
                    status = "COMPLETED",
                    bookingPin = "302914",
                    customerConfirmedCompletion = true,
                    providerConfirmedCompletion = true,
                    participantCount = 1,
                    cancellationWindowNote = "Completed & settled",
                    createdAt = now - 86_400_000L * 4
                )
            )
        )

        dao.insertMessages(
            listOf(
                MessageEntity(
                    messageId = "msg_1",
                    threadId = "thr_meera",
                    bookingId = "bkg_101",
                    peerName = "Meera Nair",
                    isFromCurrentUser = false,
                    body = "Looking forward to our NCPA jazz evening! I have suggested Blue Tokai Nariman Point for our 6:30 PM check-in.",
                    messageType = "TEXT",
                    isBookingConfirmed = true,
                    isGroupChat = false,
                    isFlaggedModeration = false,
                    sentAtLabel = "10:14 AM",
                    createdAt = now - 7_200_000L
                ),
                MessageEntity(
                    messageId = "msg_2",
                    threadId = "thr_meera",
                    bookingId = "bkg_101",
                    peerName = "Meera Nair",
                    isFromCurrentUser = true,
                    body = "Perfect. Our booking PIN is ready and I will arrive 10 minutes early.",
                    messageType = "TEXT",
                    isBookingConfirmed = true,
                    isGroupChat = false,
                    isFlaggedModeration = false,
                    sentAtLabel = "10:18 AM",
                    createdAt = now - 6_900_000L
                ),
                MessageEntity(
                    messageId = "msg_3",
                    threadId = "thr_arjun",
                    bookingId = "bkg_102",
                    peerName = "Arjun Malhotra",
                    isFromCurrentUser = false,
                    body = "Pre-confirmation note: Please keep all venue proposals within public landmarks. Phone numbers remain masked.",
                    messageType = "SYSTEM_SAFETY",
                    isBookingConfirmed = false,
                    isGroupChat = false,
                    isFlaggedModeration = false,
                    sentAtLabel = "Yesterday",
                    createdAt = now - 36_000_000L
                ),
                MessageEntity(
                    messageId = "msg_4",
                    threadId = "thr_grp_salon",
                    bookingId = "grp_1",
                    peerName = "Mumbai Sunset Vinyl & Espresso Salon",
                    isFromCurrentUser = false,
                    body = "Host Arjun: Welcome everyone! 7 of 10 seats confirmed at Soho House Public Courtyard Cafe.",
                    messageType = "TEXT",
                    isBookingConfirmed = true,
                    isGroupChat = true,
                    isFlaggedModeration = false,
                    sentAtLabel = "9:05 AM",
                    createdAt = now - 9_000_000L
                )
            )
        )

        dao.upsertWalletAccount(
            WalletAccountEntity(
                currencyCode = "INR",
                customerAvailableInr = 4500,
                promoCreditsInr = 500,
                cashbackCreditsInr = 210,
                cashbackExpiryLabel = "Expires in 24 days",
                refundCreditsInr = 0,
                providerTotalEarningsInr = 42850,
                providerAvailableEarningsInr = 8400,
                providerPendingEarningsInr = 3240,
                dailyAutoPayoutEnabled = true,
                payoutRail = "UPI",
                payoutDestinationMasked = "aarav.d@okhdfcbank"
            )
        )

        dao.insertTransactions(
            listOf(
                WalletTransactionEntity(
                    txId = "tx_501",
                    currencyCode = "INR",
                    title = "Booking Payment · Meera Nair",
                    category = "BOOKING_PAYMENT",
                    grossInr = 4200,
                    feeInr = 120,
                    netInr = 4320,
                    isCredit = false,
                    status = "PENDING",
                    timestampLabel = "Today · 10:02 AM",
                    createdAt = now - 10_000_000L
                ),
                WalletTransactionEntity(
                    txId = "tx_502",
                    currencyCode = "INR",
                    title = "Provider Net Settlement · Heritage Walk",
                    category = "PROVIDER_EARNING",
                    grossInr = 3600,
                    feeInr = 360,
                    netInr = 3240,
                    isCredit = true,
                    status = "SETTLED",
                    timestampLabel = "2 days ago",
                    createdAt = now - 172_800_000L
                ),
                WalletTransactionEntity(
                    txId = "tx_503",
                    currencyCode = "INR",
                    title = "UPI Auto-Payout to ••hdfcbank",
                    category = "PAYOUT_WITHDRAWAL",
                    grossInr = 12000,
                    feeInr = 0,
                    netInr = 12000,
                    isCredit = false,
                    status = "SETTLED",
                    timestampLabel = "5 days ago",
                    createdAt = now - 432_000_000L
                )
            )
        )

        dao.insertReviews(
            listOf(
                ReviewEntity(
                    reviewId = "rev_1",
                    bookingId = "bkg_100",
                    targetId = "prv_kabir",
                    targetName = "Kabir Sengupta",
                    authorName = "Aarav Deshmukh",
                    authorRole = "CUSTOMER",
                    rating = 5,
                    comment = "Sharp endgame breakdowns and warm conversation. Very punctual on check-in.",
                    verifiedBooking = true,
                    isReported = false,
                    createdAtLabel = "4 days ago"
                ),
                ReviewEntity(
                    reviewId = "rev_2",
                    bookingId = "bkg_prev",
                    targetId = "prv_meera",
                    targetName = "Meera Nair",
                    authorName = "Rohan Kulkarni",
                    authorRole = "CUSTOMER",
                    rating = 5,
                    comment = "Made the chamber recital evening effortless and deeply engaging.",
                    verifiedBooking = true,
                    isReported = false,
                    createdAtLabel = "1 week ago"
                )
            )
        )

        dao.upsertEmergencyContacts(
            listOf(
                EmergencyContactEntity(
                    contactId = "ec_1",
                    name = "Priya Deshmukh",
                    relation = "Sister",
                    maskedPhone = "+91 98192 •••• 08",
                    autoShareBookings = true
                ),
                EmergencyContactEntity(
                    contactId = "ec_2",
                    name = "Siddharth Rao",
                    relation = "Trusted Friend",
                    maskedPhone = "+91 99201 •••• 77",
                    autoShareBookings = false
                )
            )
        )

        dao.upsertGroupActivities(
            listOf(
                GroupActivityEntity(
                    groupId = "grp_1",
                    title = "Mumbai Sunset Vinyl & Espresso Salon",
                    hostName = "Arjun Malhotra",
                    city = "Mumbai",
                    venueName = "Subko Cacao Mill, Mary Lodge",
                    dateLabel = "Sat · 5:00 PM",
                    categoryTitle = "Conversation & Coffee",
                    pricePerSeatInr = 950,
                    maxSeats = 10,
                    bookedSeats = 7,
                    waitlistCount = 1,
                    isJoined = false,
                    isWaitlisted = false,
                    rulesSummary = "Strict non-dating social salon. Free cancellation up to 12h prior. Checked-in via Companio PIN."
                ),
                GroupActivityEntity(
                    groupId = "grp_2",
                    title = "Indiranagar Strategic Board Games Night",
                    hostName = "Kabir Sengupta",
                    city = "Bengaluru",
                    venueName = "Dialogues Cafe, Koramangala",
                    dateLabel = "Sun · 4:00 PM",
                    categoryTitle = "Games & Hobbies",
                    pricePerSeatInr = 750,
                    maxSeats = 8,
                    bookedSeats = 8,
                    waitlistCount = 2,
                    isJoined = false,
                    isWaitlisted = false,
                    rulesSummary = "Seat full — join waitlist for automatic opening alerts."
                ),
                GroupActivityEntity(
                    groupId = "grp_3",
                    title = "Jehangir Contemporary Art Gallery Walk",
                    hostName = "Meera Nair",
                    city = "Mumbai",
                    venueName = "Kala Ghoda Precinct",
                    dateLabel = "Wed · 11:00 AM",
                    categoryTitle = "City Walks & Culture",
                    pricePerSeatInr = 1200,
                    maxSeats = 6,
                    bookedSeats = 4,
                    waitlistCount = 0,
                    isJoined = false,
                    isWaitlisted = false,
                    rulesSummary = "Public walking tour. Verified adults 18+ only."
                )
            )
        )

        dao.upsertCorporateAccount(
            CorporateAccountEntity(
                corpId = "corp_meridian",
                companyName = "Meridian FinTech India Pvt Ltd",
                planTier = "BUSINESS",
                businessVerified = true,
                taxIdMasked = "27AABCM••••1Z5",
                sharedBalanceInr = 185000,
                departmentName = "Product & Design",
                branchLocation = "Mumbai BKC Tower B",
                departmentBudgetInr = 90000,
                departmentSpentInr = 34500,
                managerApprovalThresholdInr = 15000,
                employeeLimitInr = 6000
            )
        )

        dao.insertCorporateQuotations(
            listOf(
                CorporateQuotationEntity(
                    quoteId = "qt_01",
                    activityBrief = "Team Heritage & Espresso Strategy Offsite",
                    departmentName = "Product & Design",
                    groupSize = 14,
                    proposedBudgetInr = 28000,
                    providerProposalsCount = 3,
                    status = "MANAGER_APPROVAL",
                    scheduledLabel = "Next Thu · 3:00 PM"
                ),
                CorporateQuotationEntity(
                    quoteId = "qt_02",
                    activityBrief = "New Hire Welcome Board Games Evening",
                    departmentName = "Engineering",
                    groupSize = 20,
                    proposedBudgetInr = 22000,
                    providerProposalsCount = 4,
                    status = "CONTRACT_SIGNED",
                    scheduledLabel = "18 Dec · 6:00 PM"
                )
            )
        )

        dao.upsertLoyaltyReferral(
            LoyaltyReferralEntity(
                userId = uid,
                loyaltyPoints = 1450,
                rewardLevel = "GOLD",
                customerReferralCode = "CMP-AARAV-IN",
                providerReferralCode = "PRV-AARAV-PRO",
                successfulReferrals = 3,
                pendingReferrals = 1,
                referralCreditsEarnedInr = 1500
            )
        )

        dao.insertSupportTickets(
            listOf(
                SupportTicketEntity(
                    ticketId = "tkt_801",
                    category = "Verification",
                    subject = "Aadhaar eKYC mask verification guidance",
                    description = "Submitted masked last-4 Aadhaar digits; awaiting final liveness selfie confirmation.",
                    priorityLabel = "Standard",
                    status = "IN_REVIEW",
                    createdAtLabel = "Yesterday",
                    createdAt = now - 86_400_000L
                )
            )
        )

        dao.insertNotifications(
            listOf(
                NotificationItemEntity(
                    notificationId = "ntf_1",
                    title = "Session Reminder · 1h Prior Rule",
                    body = "Meera Nair session at Blue Tokai Nariman Point starts Today at 6:30 PM. PIN: 849201.",
                    channel = "IN_APP",
                    category = "BOOKING",
                    isRead = false,
                    timestampLabel = "15m ago",
                    createdAt = now - 900_000L
                ),
                NotificationItemEntity(
                    notificationId = "ntf_2",
                    title = "Safety Protocol Active",
                    body = "Trusted contact Priya Deshmukh receives booking summaries automatically upon confirmation.",
                    channel = "SMS",
                    category = "SAFETY",
                    isRead = false,
                    timestampLabel = "2h ago",
                    createdAt = now - 7_200_000L
                )
            )
        )

        dao.upsertProviderCoupons(
            listOf(
                ProviderCouponEntity(
                    couponCode = "PRO50OFF",
                    title = "Provider Premium Upgrade",
                    discountLabel = "50% off first month Premium",
                    eligibility = "Providers only · No stacking",
                    expiryLabel = "Valid 30 days",
                    isApplied = false
                ),
                ProviderCouponEntity(
                    couponCode = "ONBOARD0FEE",
                    title = "Commission Reduction",
                    discountLabel = "5% lower commission on first 5 bookings",
                    eligibility = "Verified providers only",
                    expiryLabel = "Valid 45 days",
                    isApplied = false
                )
            )
        )
    }
}
