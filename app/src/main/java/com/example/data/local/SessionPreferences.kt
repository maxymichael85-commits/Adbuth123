package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "companio_prefs")

data class AppPreferencesState(
    val highContrast: Boolean = false,
    val fontScaleMultiplier: Float = 1.0f,
    val notifyPush: Boolean = true,
    val notifySms: Boolean = true,
    val notifyEmail: Boolean = true,
    val notifyWhatsapp: Boolean = false,
    val promoOptOut: Boolean = false,
    val selectedCity: String = "Mumbai"
)

class SessionPreferences(private val context: Context) {
    private object Keys {
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val NOTIFY_PUSH = booleanPreferencesKey("notify_push")
        val NOTIFY_SMS = booleanPreferencesKey("notify_sms")
        val NOTIFY_EMAIL = booleanPreferencesKey("notify_email")
        val NOTIFY_WHATSAPP = booleanPreferencesKey("notify_whatsapp")
        val PROMO_OPT_OUT = booleanPreferencesKey("promo_opt_out")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
    }

    val preferences: Flow<AppPreferencesState> = context.dataStore.data.map { prefs ->
        AppPreferencesState(
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            fontScaleMultiplier = prefs[Keys.FONT_SCALE] ?: 1.0f,
            notifyPush = prefs[Keys.NOTIFY_PUSH] ?: true,
            notifySms = prefs[Keys.NOTIFY_SMS] ?: true,
            notifyEmail = prefs[Keys.NOTIFY_EMAIL] ?: true,
            notifyWhatsapp = prefs[Keys.NOTIFY_WHATSAPP] ?: false,
            promoOptOut = prefs[Keys.PROMO_OPT_OUT] ?: false,
            selectedCity = prefs[Keys.SELECTED_CITY] ?: "Mumbai"
        )
    }

    suspend fun setHighContrast(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HIGH_CONTRAST] = enabled }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { it[Keys.FONT_SCALE] = scale }
    }

    suspend fun updateNotificationPrefs(
        push: Boolean,
        sms: Boolean,
        email: Boolean,
        whatsapp: Boolean,
        promoOptOut: Boolean
    ) {
        context.dataStore.edit {
            it[Keys.NOTIFY_PUSH] = push
            it[Keys.NOTIFY_SMS] = sms
            it[Keys.NOTIFY_EMAIL] = email
            it[Keys.NOTIFY_WHATSAPP] = whatsapp
            it[Keys.PROMO_OPT_OUT] = promoOptOut
        }
    }

    suspend fun setSelectedCity(city: String) {
        context.dataStore.edit { it[Keys.SELECTED_CITY] = city }
    }
}
