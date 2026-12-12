package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserAccountEntity::class,
        IdentityVerificationEntity::class,
        ProviderProfileEntity::class,
        ActivityCategoryEntity::class,
        BookingEntity::class,
        MessageEntity::class,
        WalletAccountEntity::class,
        WalletTransactionEntity::class,
        ReviewEntity::class,
        EmergencyContactEntity::class,
        SosIncidentEntity::class,
        GroupActivityEntity::class,
        CorporateAccountEntity::class,
        CorporateQuotationEntity::class,
        LoyaltyReferralEntity::class,
        SupportTicketEntity::class,
        NotificationItemEntity::class,
        AdminConfigEntity::class,
        ProviderCouponEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CompanioDatabase : RoomDatabase() {
    abstract fun companioDao(): CompanioDao

    companion object {
        @Volatile
        private var INSTANCE: CompanioDatabase? = null

        fun getInstance(context: Context): CompanioDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CompanioDatabase::class.java,
                    "companio_marketplace.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
