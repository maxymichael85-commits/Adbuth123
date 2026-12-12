package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AdminConfigEntity
import com.example.ui.CompanioUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    state: CompanioUiState,
    onOpenKycDialog: () -> Unit,
    onOpenSosDialog: () -> Unit,
    onSaveProfilePrivacy: (
        bio: String,
        language: String,
        hideAge: Boolean,
        maskLocation: Boolean,
        twoFaEnabled: Boolean,
        twoFaMethod: String,
        highContrast: Boolean,
        fontScale: Float
    ) -> Unit,
    onUpdateNotificationPrefs: (Boolean, Boolean, Boolean, Boolean, Boolean) -> Unit,
    onSubmitTicket: (String, String, String) -> Unit,
    onUpdateAdminConfig: (Double, Double, Int, Int, Double) -> Unit
) {
    val user = state.user ?: return
    val prefs = state.preferences

    var bio by remember(user.bio) { mutableStateOf(user.bio) }
    var selectedLanguage by remember(user.activeLanguage) { mutableStateOf(user.activeLanguage) }
    var hideAge by remember(user.privacyHideAge) { mutableStateOf(user.privacyHideAge) }
    var maskLocation by remember(user.privacyMaskLocation) { mutableStateOf(user.privacyMaskLocation) }
    var twoFa by remember(user.twoFactorEnabled) { mutableStateOf(user.twoFactorEnabled) }
    var twoFaMethod by remember(user.twoFactorMethod) { mutableStateOf(user.twoFactorMethod) }
    var highContrast by remember(prefs.highContrast) { mutableStateOf(prefs.highContrast) }
    var fontScale by remember(prefs.fontScaleMultiplier) { mutableFloatStateOf(prefs.fontScaleMultiplier) }

    var showSupportDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }

    val languages = listOf(
        "English", "Hindi", "Telugu", "Tamil",
        "Malayalam", "Kannada", "Marathi", "Bengali", "Gujarati"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Midnight),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            LuxuryCard(highlightGold = true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    ProviderAvatar(avatarKey = "arjun", displayName = user.fullName, size = 72.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(user.fullName, style = MaterialTheme.typography.headlineSmall, color = WarmWhite)
                        Text("${user.city}, India (${user.activeCurrency}) · ${user.activeMode} Mode", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            VerifiedIdentityBadge(isVerified = user.isKycVerified)
                            if (user.subscriptionTier == "PREMIUM") {
                                PremiumTierBadge(label = "Premium")
                            }
                        }
                    }
                }
                if (!user.isKycVerified) {
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = onOpenKycDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) { Text("Complete Government ID & Liveness KYC") }
                }
            }
        }

        // Safety & Emergency Shield
        item {
            LuxuryCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Safety, Emergency Contacts & SOS", style = MaterialTheme.typography.titleMedium, color = CrimsonSos)
                        Text("${state.emergencyContacts.size} Trusted Contacts · ${state.sosIncidents.size} Audited Incidents", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Button(
                        onClick = onOpenSosDialog,
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonSos, contentColor = WarmWhite),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) { Text("Open SOS") }
                }
            }
        }

        // Bio, Privacy & 2FA Security
        item {
            LuxuryCard {
                Text("Profile, Privacy & Security", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Social / Professional Bio") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text("Language (Dynamic Localization)", style = MaterialTheme.typography.labelLarge, color = WarmWhite)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    languages.forEach { lang ->
                        FilterChip(selected = selectedLanguage == lang, onClick = { selectedLanguage = lang }, label = { Text(lang) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                SwitchRow("Hide age on public profile", hideAge) { hideAge = it }
                SwitchRow("Mask exact location (Public hubs only)", maskLocation) { maskLocation = it }
                SwitchRow("Two-Factor Auth ($twoFaMethod)", twoFa) { twoFa = it }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = twoFaMethod == "SMS_OTP", onClick = { twoFaMethod = "SMS_OTP" }, label = { Text("SMS OTP") })
                    FilterChip(selected = twoFaMethod == "AUTHENTICATOR", onClick = { twoFaMethod = "AUTHENTICATOR" }, label = { Text("Authenticator App") })
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = HairlineBorder)
                Text("Accessibility", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                SwitchRow("High-Contrast Dark Luxury Mode", highContrast) { highContrast = it }
                Text("Text Size Scale: ${String.format("%.1fx", fontScale)}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Slider(value = fontScale, onValueChange = { fontScale = it }, valueRange = 0.9f..1.3f)
                Button(
                    onClick = {
                        onSaveProfilePrivacy(bio, selectedLanguage, hideAge, maskLocation, twoFa, twoFaMethod, highContrast, fontScale)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) { Text("Save Profile & Security Settings", fontWeight = FontWeight.Bold) }
            }
        }

        // Notification Channels
        item {
            LuxuryCard {
                Text("Notification Preferences", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Text("Booking reminders send 1 hour prior by default.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                SwitchRow("Push & In-App Alerts", prefs.notifyPush) {
                    onUpdateNotificationPrefs(it, prefs.notifySms, prefs.notifyEmail, prefs.notifyWhatsapp, prefs.promoOptOut)
                }
                SwitchRow("SMS Alerts", prefs.notifySms) {
                    onUpdateNotificationPrefs(prefs.notifyPush, it, prefs.notifyEmail, prefs.notifyWhatsapp, prefs.promoOptOut)
                }
                SwitchRow("WhatsApp Updates (Consented)", prefs.notifyWhatsapp) {
                    onUpdateNotificationPrefs(prefs.notifyPush, prefs.notifySms, prefs.notifyEmail, it, prefs.promoOptOut)
                }
                SwitchRow("Opt Out of Promotional Messages", prefs.promoOptOut) {
                    onUpdateNotificationPrefs(prefs.notifyPush, prefs.notifySms, prefs.notifyEmail, prefs.notifyWhatsapp, it)
                }
            }
        }

        // Support & Admin Oversight
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { showSupportDialog = true },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                ) { Text("Help & Tickets (${state.supportTickets.size})") }
                OutlinedButton(
                    onClick = { showAdminDialog = true },
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("admin_console_button")
                ) { Text("Admin Console") }
            }
        }

        // Active Support Tickets preview
        if (state.supportTickets.isNotEmpty()) {
            items(state.supportTickets, key = { it.ticketId }) { ticket ->
                LuxuryCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${ticket.category} · ${ticket.priorityLabel}", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                        Text(ticket.status, style = MaterialTheme.typography.labelMedium, color = VerifiedEmerald)
                    }
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                    Text(ticket.description, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            }
        }
    }

    if (showSupportDialog) {
        var subject by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Booking Assistance") }
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            containerColor = Charcoal,
            title = { Text("24/7 Support & Escalation", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Booking Assistance", "Refund Support", "Safety / Abuse").forEach { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isNotBlank()) {
                            onSubmitTicket(cat, subject, desc.ifBlank { "Submitted via mobile support center." })
                            showSupportDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight)
                ) { Text("Submit Ticket") }
            },
            dismissButton = { TextButton(onClick = { showSupportDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAdminDialog && state.adminConfig != null) {
        AdminConfigDialog(
            config = state.adminConfig,
            userCount = 1,
            providerCount = state.providers.size,
            bookingCount = state.bookings.size,
            onSave = { std, prem, win, lat, cb ->
                onUpdateAdminConfig(std, prem, win, lat, cb)
                showAdminDialog = false
            },
            onDismiss = { showAdminDialog = false }
        )
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = WarmWhite, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun AdminConfigDialog(
    config: AdminConfigEntity,
    userCount: Int,
    providerCount: Int,
    bookingCount: Int,
    onSave: (Double, Double, Int, Int, Double) -> Unit,
    onDismiss: () -> Unit
) {
    var stdComm by remember { mutableStateOf(config.standardCommissionPct.toString()) }
    var premComm by remember { mutableStateOf(config.premiumCommissionPct.toString()) }
    var cancelWin by remember { mutableStateOf(config.freeCancelWindowHours.toString()) }
    var lateRef by remember { mutableStateOf(config.lateCancelRefundPct.toString()) }
    var cashback by remember { mutableStateOf(config.premiumCashbackPct.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Charcoal,
        title = { Text("Admin RBAC & Marketplace Rules (IN)", color = ChampagneGold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Active Accounts: $userCount · Verified Hosts: $providerCount · Bookings: $bookingCount · Fraud Flags: ${config.activeFraudFlagsCount}",
                    style = MaterialTheme.typography.bodySmall,
                    color = VerifiedEmerald
                )
                OutlinedTextField(value = stdComm, onValueChange = { stdComm = it }, label = { Text("Standard Commission %") })
                OutlinedTextField(value = premComm, onValueChange = { premComm = it }, label = { Text("Premium Commission %") })
                OutlinedTextField(value = cancelWin, onValueChange = { cancelWin = it }, label = { Text("Free Cancel Window (Hours)") })
                OutlinedTextField(value = lateRef, onValueChange = { lateRef = it }, label = { Text("Late Cancel Refund %") })
                OutlinedTextField(value = cashback, onValueChange = { cashback = it }, label = { Text("Premium Cashback %") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        stdComm.toDoubleOrNull() ?: config.standardCommissionPct,
                        premComm.toDoubleOrNull() ?: config.premiumCommissionPct,
                        cancelWin.toIntOrNull() ?: config.freeCancelWindowHours,
                        lateRef.toIntOrNull() ?: config.lateCancelRefundPct,
                        cashback.toDoubleOrNull() ?: config.premiumCashbackPct
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight)
            ) { Text("Apply Rules") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}
