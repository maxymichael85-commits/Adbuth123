package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val phoneNumber: String,
    val email: String,
    val birthYear: Int,
    val isAdultConfirmed: Boolean,
    val activeMode: String, // CUSTOMER or PROVIDER
    val activeLanguage: String,
    val activeCountry: String, // IN
    val activeCurrency: String, // INR
    val isPhoneVerified: Boolean,
    val isEmailVerified: Boolean,
    val isKycVerified: Boolean,
    val kycStatus: String, // VERIFIED, PENDING_REVIEW, NOT_SUBMITTED
    val subscriptionTier: String, // FREE, PREMIUM
    val subscriptionCycle: String, // MONTHLY, QUARTERLY, YEARLY
    val trialActive: Boolean,
    val twoFactorEnabled: Boolean,
    val twoFactorMethod: String, // SMS_OTP, AUTHENTICATOR
    val privacyHideAge: Boolean,
    val privacyMaskLocation: Boolean,
    val providerOnline: Boolean,
    val interestsCsv: String,
    val languagesCsv: String,
    val city: String,
    val bio: String,
    val termsAccepted: Boolean,
    val locationConsentGranted: Boolean,
    val onboardingCompleted: Boolean,
    val createdAt: Long
)

@Entity(
    tableName = "identity_verifications",
    foreignKeys = [
        ForeignKey(
            entity = UserAccountEntity::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class IdentityVerificationEntity(
    @PrimaryKey val verificationId: String,
    val userId: String,
    val documentType: String, // AADHAAR_MASKED, PASSPORT, DRIVING_LICENSE
    val documentLastFour: String,
    val selfieLivenessScore: Int,
    val status: String, // VERIFIED, PENDING_REVIEW, REVERIFICATION_REQUIRED
    val verifiedAtLabel: String,
    val retentionNote: String
)

@Entity(tableName = "provider_profiles")
data class ProviderProfileEntity(
    @PrimaryKey val providerId: String,
    val displayName: String,
    val age: Int,
    val showAge: Boolean,
    val headline: String,
    val bio: String,
    val city: String,
    val area: String,
    val distanceKm: Double,
    val hourlyRateInr: Int,
    val rating: Double,
    val reviewCount: Int,
    val languagesCsv: String,
    val categoriesCsv: String,
    val interestsCsv: String,
    val durationsCsv: String, // "1h,2h,4h"
    val availableOnline: Boolean,
    val availableInPerson: Boolean,
    val availableNow: Boolean,
    val isVerified: Boolean,
    val isFeatured: Boolean,
    val isPremiumProvider: Boolean,
    val avatarKey: String,
    val weeklyScheduleSummary: String,
    val profileViews: Int,
    val searchVisibilityScore: Int,
    val isFavourite: Boolean,
    val isFollowed: Boolean,
    val isBlocked: Boolean
)

@Entity(tableName = "activity_categories")
data class ActivityCategoryEntity(
    @PrimaryKey val categoryId: String,
    val title: String,
    val subtitle: String,
    val baseHourlyInr: Int,
    val standardCommissionPct: Double,
    val premiumCommissionPct: Double,
    val safetyNote: String
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val bookingId: String,
    val customerId: String,
    val providerId: String,
    val providerName: String,
    val activityTitle: String,
    val categoryTitle: String,
    val bookingType: String, // INSTANT, REQUEST_APPROVAL
    val sessionMode: String, // IN_PERSON, ONLINE
    val groupType: String, // INDIVIDUAL, PRIVATE_GROUP, PUBLIC_GROUP, CORPORATE
    val scheduledDateLabel: String,
    val durationHours: Int,
    val meetingVenue: String,
    val venueSource: String, // PLATFORM_PUBLIC, MUTUAL, CUSTOMER_PROPOSED, PROVIDER_PROPOSED
    val grossAmountInr: Int,
    val platformFeeInr: Int,
    val commissionRatePct: Double,
    val commissionAmountInr: Int,
    val providerNetInr: Int,
    val walletUsedInr: Int,
    val paymentMethod: String,
    val paymentStatus: String, // AUTHORIZED, SETTLED, HELD_DISPUTE, REFUNDED, PARTIAL_REFUND
    val status: String, // PENDING_APPROVAL, CONFIRMED, CHECKED_IN, COMPLETED, DISPUTED, CANCELLED, RESCHEDULE_REQUESTED
    val bookingPin: String,
    val customerConfirmedCompletion: Boolean,
    val providerConfirmedCompletion: Boolean,
    val participantCount: Int,
    val cancellationWindowNote: String,
    val createdAt: Long
)

@Entity(tableName = "messages", indices = [Index("threadId")])
data class MessageEntity(
    @PrimaryKey val messageId: String,
    val threadId: String,
    val bookingId: String,
    val peerName: String,
    val isFromCurrentUser: Boolean,
    val body: String,
    val messageType: String, // TEXT, VOICE_NOTE, IMAGE, SYSTEM_SAFETY
    val isBookingConfirmed: Boolean,
    val isGroupChat: Boolean,
    val isFlaggedModeration: Boolean,
    val sentAtLabel: String,
    val createdAt: Long
)

@Entity(tableName = "wallet_accounts")
data class WalletAccountEntity(
    @PrimaryKey val currencyCode: String, // INR
    val customerAvailableInr: Int,
    val promoCreditsInr: Int,
    val cashbackCreditsInr: Int,
    val cashbackExpiryLabel: String,
    val refundCreditsInr: Int,
    val providerTotalEarningsInr: Int,
    val providerAvailableEarningsInr: Int,
    val providerPendingEarningsInr: Int,
    val dailyAutoPayoutEnabled: Boolean,
    val payoutRail: String, // UPI, BANK_IMPS
    val payoutDestinationMasked: String
)

@Entity(tableName = "wallet_transactions")
data class WalletTransactionEntity(
    @PrimaryKey val txId: String,
    val currencyCode: String,
    val title: String,
    val category: String,
    val grossInr: Int,
    val feeInr: Int,
    val netInr: Int,
    val isCredit: Boolean,
    val status: String, // SETTLED, PENDING, HELD
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey val reviewId: String,
    val bookingId: String,
    val targetId: String,
    val targetName: String,
    val authorName: String,
    val authorRole: String, // CUSTOMER, PROVIDER
    val rating: Int,
    val comment: String,
    val verifiedBooking: Boolean,
    val isReported: Boolean,
    val createdAtLabel: String
)

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey val contactId: String,
    val name: String,
    val relation: String,
    val maskedPhone: String,
    val autoShareBookings: Boolean
)

@Entity(tableName = "sos_incidents")
data class SosIncidentEntity(
    @PrimaryKey val incidentId: String,
    val bookingId: String,
    val locationSummary: String,
    val liveShareConsented: Boolean,
    val emergencyContactsNotified: Boolean,
    val supportTeamNotified: Boolean,
    val status: String, // OPEN_INVESTIGATING, RESOLVED
    val notes: String,
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "group_activities")
data class GroupActivityEntity(
    @PrimaryKey val groupId: String,
    val title: String,
    val hostName: String,
    val city: String,
    val venueName: String,
    val dateLabel: String,
    val categoryTitle: String,
    val pricePerSeatInr: Int,
    val maxSeats: Int,
    val bookedSeats: Int,
    val waitlistCount: Int,
    val isJoined: Boolean,
    val isWaitlisted: Boolean,
    val rulesSummary: String
)

@Entity(tableName = "corporate_accounts")
data class CorporateAccountEntity(
    @PrimaryKey val corpId: String,
    val companyName: String,
    val planTier: String, // BASIC, BUSINESS, ENTERPRISE
    val businessVerified: Boolean,
    val taxIdMasked: String,
    val sharedBalanceInr: Int,
    val departmentName: String,
    val branchLocation: String,
    val departmentBudgetInr: Int,
    val departmentSpentInr: Int,
    val managerApprovalThresholdInr: Int,
    val employeeLimitInr: Int
)

@Entity(tableName = "corporate_quotations")
data class CorporateQuotationEntity(
    @PrimaryKey val quoteId: String,
    val activityBrief: String,
    val departmentName: String,
    val groupSize: Int,
    val proposedBudgetInr: Int,
    val providerProposalsCount: Int,
    val status: String, // BIDDING, MANAGER_APPROVAL, CONTRACT_SIGNED
    val scheduledLabel: String
)

@Entity(tableName = "loyalty_referral")
data class LoyaltyReferralEntity(
    @PrimaryKey val userId: String,
    val loyaltyPoints: Int,
    val rewardLevel: String, // BRONZE, SILVER, GOLD, PLATINUM
    val customerReferralCode: String,
    val providerReferralCode: String,
    val successfulReferrals: Int,
    val pendingReferrals: Int,
    val referralCreditsEarnedInr: Int
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val ticketId: String,
    val category: String,
    val subject: String,
    val description: String,
    val priorityLabel: String,
    val status: String, // OPEN, IN_REVIEW, RESOLVED
    val createdAtLabel: String,
    val createdAt: Long
)

@Entity(tableName = "notifications")
data class NotificationItemEntity(
    @PrimaryKey val notificationId: String,
    val title: String,
    val body: String,
    val channel: String, // IN_APP, SMS, EMAIL, WHATSAPP
    val category: String, // BOOKING, MESSAGE, PAYMENT, SAFETY, PROMO
    val isRead: Boolean,
    val timestampLabel: String,
    val createdAt: Long
)

@Entity(tableName = "admin_configs")
data class AdminConfigEntity(
    @PrimaryKey val countryCode: String, // IN
    val standardCommissionPct: Double,
    val premiumCommissionPct: Double,
    val freeCancelWindowHours: Int,
    val lateCancelRefundPct: Int,
    val premiumCashbackPct: Double,
    val minWithdrawalFreeInr: Int,
    val minWithdrawalPremiumInr: Int,
    val payoutFeeFreeInr: Int,
    val payoutFeePremiumInr: Int,
    val pointsPerInrConversion: Int,
    val activeFraudFlagsCount: Int,
    val activeSessionsCount: Int
)

@Entity(tableName = "provider_coupons")
data class ProviderCouponEntity(
    @PrimaryKey val couponCode: String,
    val title: String,
    val discountLabel: String,
    val eligibility: String,
    val expiryLabel: String,
    val isApplied: Boolean
)
