package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanioDao {

    @Query("SELECT * FROM user_accounts LIMIT 1")
    fun observeUserAccount(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts LIMIT 1")
    suspend fun getUserAccountOnce(): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserAccount(account: UserAccountEntity)

    @Query("SELECT * FROM identity_verifications WHERE userId = :userId LIMIT 1")
    fun observeVerification(userId: String): Flow<IdentityVerificationEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVerification(verification: IdentityVerificationEntity)

    @Query("SELECT * FROM provider_profiles WHERE isBlocked = 0 ORDER BY isFeatured DESC, rating DESC")
    fun observeProviders(): Flow<List<ProviderProfileEntity>>

    @Query("SELECT * FROM provider_profiles WHERE providerId = :providerId LIMIT 1")
    suspend fun getProviderById(providerId: String): ProviderProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProviders(providers: List<ProviderProfileEntity>)

    @Update
    suspend fun updateProvider(provider: ProviderProfileEntity)

    @Query("SELECT * FROM activity_categories ORDER BY baseHourlyInr ASC")
    fun observeCategories(): Flow<List<ActivityCategoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<ActivityCategoryEntity>)

    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Query("SELECT * FROM bookings WHERE bookingId = :bookingId LIMIT 1")
    suspend fun getBookingById(bookingId: String): BookingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBooking(booking: BookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookings(bookings: List<BookingEntity>)

    @Query("SELECT * FROM messages ORDER BY createdAt ASC")
    fun observeMessages(): Flow<List<MessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<MessageEntity>)

    @Query("SELECT * FROM wallet_accounts WHERE currencyCode = 'INR' LIMIT 1")
    fun observeWalletAccount(): Flow<WalletAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWalletAccount(wallet: WalletAccountEntity)

    @Query("SELECT * FROM wallet_transactions ORDER BY createdAt DESC")
    fun observeTransactions(): Flow<List<WalletTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(tx: WalletTransactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransactions(txs: List<WalletTransactionEntity>)

    @Query("SELECT * FROM reviews ORDER BY reviewId DESC")
    fun observeReviews(): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReviews(reviews: List<ReviewEntity>)

    @Query("SELECT * FROM emergency_contacts")
    fun observeEmergencyContacts(): Flow<List<EmergencyContactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmergencyContact(contact: EmergencyContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEmergencyContacts(contacts: List<EmergencyContactEntity>)

    @Query("DELETE FROM emergency_contacts WHERE contactId = :contactId")
    suspend fun deleteEmergencyContact(contactId: String)

    @Query("SELECT * FROM sos_incidents ORDER BY createdAt DESC")
    fun observeSosIncidents(): Flow<List<SosIncidentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSosIncident(incident: SosIncidentEntity)

    @Query("SELECT * FROM group_activities ORDER BY bookedSeats DESC")
    fun observeGroupActivities(): Flow<List<GroupActivityEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroupActivity(group: GroupActivityEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGroupActivities(groups: List<GroupActivityEntity>)

    @Query("SELECT * FROM corporate_accounts LIMIT 1")
    fun observeCorporateAccount(): Flow<CorporateAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCorporateAccount(corp: CorporateAccountEntity)

    @Query("SELECT * FROM corporate_quotations ORDER BY quoteId DESC")
    fun observeCorporateQuotations(): Flow<List<CorporateQuotationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCorporateQuotation(quote: CorporateQuotationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCorporateQuotations(quotes: List<CorporateQuotationEntity>)

    @Query("SELECT * FROM loyalty_referral LIMIT 1")
    fun observeLoyaltyReferral(): Flow<LoyaltyReferralEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLoyaltyReferral(loyalty: LoyaltyReferralEntity)

    @Query("SELECT * FROM support_tickets ORDER BY createdAt DESC")
    fun observeSupportTickets(): Flow<List<SupportTicketEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTicket(ticket: SupportTicketEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupportTickets(tickets: List<SupportTicketEntity>)

    @Query("SELECT * FROM notifications ORDER BY createdAt DESC")
    fun observeNotifications(): Flow<List<NotificationItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationItemEntity>)

    @Query("UPDATE notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("SELECT * FROM admin_configs WHERE countryCode = 'IN' LIMIT 1")
    fun observeAdminConfig(): Flow<AdminConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdminConfig(config: AdminConfigEntity)

    @Query("SELECT * FROM provider_coupons")
    fun observeProviderCoupons(): Flow<List<ProviderCouponEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProviderCoupons(coupons: List<ProviderCouponEntity>)
}
