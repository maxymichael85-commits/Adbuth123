package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.ui.CompanioUiState
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProviderDetailDialog(
    provider: ProviderProfileEntity,
    state: CompanioUiState,
    onDismiss: () -> Unit,
    onToggleFavourite: () -> Unit,
    onToggleFollow: () -> Unit,
    onBlockReport: () -> Unit,
    onStartKyc: () -> Unit,
    onBookSession: (
        category: ActivityCategoryEntity,
        activityTitle: String,
        bookingType: String,
        sessionMode: String,
        scheduledLabel: String,
        durationHours: Int,
        meetingVenue: String,
        venueSource: String,
        useWallet: Boolean,
        paymentMethod: String
    ) -> Unit
) {
    var showBookingCheckout by remember { mutableStateOf(false) }
    val providerReviews = state.reviews.filter { it.targetId == provider.providerId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Charcoal,
        contentColor = WarmWhite
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!showBookingCheckout) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ProviderAvatar(avatarKey = provider.avatarKey, displayName = provider.displayName, size = 76.dp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (provider.showAge) "${provider.displayName}, ${provider.age}" else provider.displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = WarmWhite
                        )
                        Text(provider.headline, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Text("${provider.area}, ${provider.city} · ${provider.distanceKm} km", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VerifiedIdentityBadge(isVerified = provider.isVerified)
                    if (provider.isPremiumProvider) PremiumTierBadge(label = "Premium Host")
                }

                Text(provider.bio, style = MaterialTheme.typography.bodyMedium, color = WarmWhite)

                LuxuryCard {
                    Text("Approved Activities & Languages", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Spacer(Modifier.height(6.dp))
                    Text("Categories: ${provider.categoriesCsv}", style = MaterialTheme.typography.bodySmall, color = WarmWhite)
                    Text("Languages: ${provider.languagesCsv}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text("Schedule: ${provider.weeklyScheduleSummary}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Text("Platform Rate: ${formatInr(provider.hourlyRateInr)} / hour · Durations: ${provider.durationsCsv}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onToggleFollow, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text(if (provider.isFollowed) "Following" else "Follow")
                    }
                    OutlinedButton(onClick = onToggleFavourite, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) {
                        Text(if (provider.isFavourite) "Saved" else "Favourite")
                    }
                    OutlinedButton(onClick = onBlockReport, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Default.Flag, contentDescription = "Report or block", tint = CrimsonSos)
                    }
                }

                if (providerReviews.isNotEmpty()) {
                    Text("Verified Booking Reviews (${providerReviews.size})", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    providerReviews.forEach { rev ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Midnight)
                                .padding(10.dp)
                        ) {
                            Text("${rev.authorName} · ${rev.rating} ★ (Verified)", style = MaterialTheme.typography.labelMedium, color = VerifiedEmerald)
                            Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = WarmWhite)
                        }
                    }
                }

                val isKycVerified = state.user?.isKycVerified == true
                Button(
                    onClick = {
                        if (isKycVerified) showBookingCheckout = true else onStartKyc()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("proceed_to_booking_button")
                ) {
                    Text(
                        text = if (isKycVerified) "Book Session · ${formatInr(provider.hourlyRateInr)}/hr"
                        else "Verify 18+ Identity to Book",
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(12.dp))
            } else {
                BookingCheckoutSection(
                    provider = provider,
                    state = state,
                    onBack = { showBookingCheckout = false },
                    onConfirm = onBookSession
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BookingCheckoutSection(
    provider: ProviderProfileEntity,
    state: CompanioUiState,
    onBack: () -> Unit,
    onConfirm: (
        category: ActivityCategoryEntity,
        activityTitle: String,
        bookingType: String,
        sessionMode: String,
        scheduledLabel: String,
        durationHours: Int,
        meetingVenue: String,
        venueSource: String,
        useWallet: Boolean,
        paymentMethod: String
    ) -> Unit
) {
    val admin = state.adminConfig ?: return
    val categories = state.categories
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var activityTitle by remember { mutableStateOf("${selectedCategory.title} with ${provider.displayName}") }
    var bookingType by remember { mutableStateOf("INSTANT") }
    var sessionMode by remember { mutableStateOf("IN_PERSON") }
    var durationHours by remember { mutableIntStateOf(2) }
    var scheduledSlot by remember { mutableStateOf("Tomorrow · 5:30 PM") }
    val publicVenues = listOf(
        "Blue Tokai Roasters, Bandra West (Public Venue)",
        "Jehangir Art Gallery Cafe (Public Venue)",
        "Third Wave Coffee, Indiranagar (Public Venue)"
    )
    var meetingVenue by remember { mutableStateOf(publicVenues.first()) }
    var venueSource by remember { mutableStateOf("PLATFORM_PUBLIC") }
    var useWallet by remember { mutableStateOf(true) }
    var paymentMethod by remember { mutableStateOf("UPI (GPay / PhonePe)") }

    val gross = provider.hourlyRateInr * durationHours
    val commissionPct = if (provider.isPremiumProvider) admin.premiumCommissionPct else admin.standardCommissionPct
    val commissionAmt = (gross * commissionPct / 100.0).roundToInt()
    val platformFee = (gross * 0.03).roundToInt().coerceAtLeast(40)
    val totalPayable = gross + platformFee
    val walletBalance = state.wallet?.customerAvailableInr ?: 0
    val walletApplied = if (useWallet) minOf(walletBalance, totalPayable) else 0
    val remainingPay = totalPayable - walletApplied

    Text("Configure Booking & Transparent Split", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)

    Text("Activity Category", style = MaterialTheme.typography.labelLarge, color = WarmWhite)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        categories.forEach { cat ->
            FilterChip(
                selected = selectedCategory.categoryId == cat.categoryId,
                onClick = {
                    selectedCategory = cat
                    activityTitle = "${cat.title} with ${provider.displayName}"
                },
                label = { Text(cat.title) }
            )
        }
    }

    OutlinedTextField(
        value = activityTitle,
        onValueChange = { activityTitle = it },
        label = { Text("Session Title") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = bookingType == "INSTANT", onClick = { bookingType = "INSTANT" }, label = { Text("Instant Book") })
        FilterChip(selected = bookingType == "REQUEST_APPROVAL", onClick = { bookingType = "REQUEST_APPROVAL" }, label = { Text("Request Approval") })
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = sessionMode == "IN_PERSON", onClick = { sessionMode = "IN_PERSON" }, label = { Text("In-Person (Public)") })
        FilterChip(selected = sessionMode == "ONLINE", onClick = {
            sessionMode = "ONLINE"
            meetingVenue = "Companio Encrypted Video Lounge"
        }, label = { Text("Online Session") })
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(1, 2, 4).forEach { hrs ->
            FilterChip(selected = durationHours == hrs, onClick = { durationHours = hrs }, label = { Text("${hrs}h") })
        }
    }

    if (sessionMode == "IN_PERSON") {
        Text("Public Meeting Place (Recommended for Safety)", style = MaterialTheme.typography.labelLarge, color = VerifiedEmerald)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            publicVenues.forEach { venue ->
                FilterChip(
                    selected = meetingVenue == venue,
                    onClick = {
                        meetingVenue = venue
                        venueSource = "PLATFORM_PUBLIC"
                    },
                    label = { Text(venue.substringBefore(" (")) }
                )
            }
        }
        OutlinedTextField(
            value = meetingVenue,
            onValueChange = {
                meetingVenue = it
                venueSource = "CUSTOMER_PROPOSED"
            },
            label = { Text("Or Propose Public Venue") },
            modifier = Modifier.fillMaxWidth()
        )
    }

    LuxuryCard {
        Text("Transparent Financial Breakdown (INR)", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
        Spacer(Modifier.height(6.dp))
        PriceRow("Gross Session (${durationHours}h × ${formatInr(provider.hourlyRateInr)})", formatInr(gross))
        PriceRow("Platform Commission (${commissionPct.toInt()}% included in host split)", formatInr(commissionAmt))
        PriceRow("Host Net Earnings", formatInr(gross - commissionAmt))
        PriceRow("Marketplace Safety & Check-in Fee", formatInr(platformFee))
        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = HairlineBorder)
        PriceRow("Total Payable", formatInr(totalPayable), highlight = true)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = useWallet, onCheckedChange = { useWallet = it })
            Text("Use Companio Wallet (${formatInr(walletBalance)} avail · Applies ${formatInr(walletApplied)})", style = MaterialTheme.typography.bodySmall)
        }
        if (remainingPay > 0) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("UPI (GPay / PhonePe)", "Debit/Credit Card", "NetBanking").forEach { method ->
                    FilterChip(selected = paymentMethod == method, onClick = { paymentMethod = method }, label = { Text(method) })
                }
            }
            Text("Sandbox Payment Authorization: ${formatInr(remainingPay)} via $paymentMethod", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
        }
    }

    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(50.dp)) {
            Text("Back")
        }
        Button(
            onClick = {
                onConfirm(
                    selectedCategory, activityTitle, bookingType, sessionMode,
                    scheduledSlot, durationHours, meetingVenue, venueSource,
                    useWallet, paymentMethod
                )
            },
            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
            modifier = Modifier.weight(1f).height(50.dp).testTag("confirm_booking_button")
        ) {
            Text(if (bookingType == "INSTANT") "Confirm & Pay" else "Send Request", fontWeight = FontWeight.Bold)
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun PriceRow(label: String, amount: String, highlight: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = if (highlight) WarmWhite else MutedSilver)
        Text(amount, style = if (highlight) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodySmall, color = if (highlight) ChampagneGold else WarmWhite, fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal)
    }
}
