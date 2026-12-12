package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.BookingEntity
import com.example.data.local.ProviderProfileEntity
import com.example.ui.CompanioUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    state: CompanioUiState,
    onOpenProvider: (ProviderProfileEntity) -> Unit,
    onToggleFavourite: (ProviderProfileEntity) -> Unit,
    onNavigateExplore: () -> Unit,
    onNavigateBookings: () -> Unit,
    onNavigateEarnings: () -> Unit,
    onOpenAiAssistant: () -> Unit,
    onOpenSos: () -> Unit,
    onToggleProviderOnline: (Boolean) -> Unit,
    onBookingAction: (BookingEntity, String) -> Unit,
    onStartKyc: () -> Unit
) {
    val user = state.user ?: return
    val isProviderMode = user.activeMode == "PROVIDER"
    var activeCategory by remember { mutableStateOf("All Elite") }

    val showcaseProviders = remember(state.providers, activeCategory) {
        if (activeCategory == "All Elite") {
            state.providers.sortedByDescending { it.isFeatured }
        } else {
            state.providers.filter { it.categoriesCsv.contains(activeCategory, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBlack, Midnight, ObsidianBlack)
                )
            ),
        contentPadding = PaddingValues(bottom = 24.dp, start = 16.dp, end = 16.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (!user.isKycVerified) {
            item {
                LuxuryCard(highlightGold = true) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = "KYC Required",
                            tint = ChampagneGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Verify 18+ Identity to Book", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                            Text(
                                "Browse elite companions freely. Masked ID + selfie check unlocks instant booking.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                        Button(
                            onClick = onStartKyc,
                            colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("verify_kyc_banner_button")
                        ) {
                            Text("Verify", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Luxury Dark Gold & Obsidian Editorial Hero
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(212.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.2.dp, LuxuryGoldBrush, RoundedCornerShape(24.dp))
                    .clickable(onClick = onNavigateExplore)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_companio),
                    contentDescription = "Companio Elite Lounge",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBlack.copy(alpha = 0.25f),
                                    ObsidianBlack.copy(alpha = 0.72f),
                                    ObsidianBlack.copy(alpha = 0.96f)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.align(Alignment.TopStart).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ObsidianBlack.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                text = "THE ELITE COLLECTION · ${user.city.uppercase()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGoldBright,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                        VerifiedIdentityBadge(isVerified = user.isKycVerified)
                    }

                    Column(
                        modifier = Modifier.align(Alignment.BottomStart),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isProviderMode) "Host Atelier · ${user.fullName.substringBefore(" ")}"
                            else "Curated Companionship, Elevated.",
                            style = MaterialTheme.typography.displaySmall,
                            color = WarmWhite
                        )
                        Text(
                            text = if (isProviderMode) "Manage availability, booking requests & net INR settlements."
                            else "Verified 18+ social hosts for fine dining, culture, galleries & strategy.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedSilver
                        )
                    }
                }
            }
        }

        if (isProviderMode) {
            item {
                ProviderModeSummaryCard(
                    state = state,
                    onToggleProviderOnline = onToggleProviderOnline,
                    onNavigateEarnings = onNavigateEarnings,
                    onNavigateBookings = onNavigateBookings
                )
            }
            val pending = state.bookings.filter { it.status == "PENDING_APPROVAL" }
            if (pending.isNotEmpty()) {
                item {
                    SectionHeader(title = "Pending Requests", actionLabel = "All Bookings", onActionClick = onNavigateBookings)
                }
                items(pending, key = { it.bookingId }) { booking ->
                    LuxuryCard(highlightGold = true) {
                        Text(booking.activityTitle, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                        Text("${booking.scheduledDateLabel} · ${booking.durationHours}h · ${booking.meetingVenue}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        Spacer(Modifier.height(6.dp))
                        Text("Net Earnings: ${formatInr(booking.providerNetInr)}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onBookingAction(booking, "ACCEPT_REQUEST") },
                                colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = ObsidianBlack),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) { Text("Accept") }
                            OutlinedButton(
                                onClick = { onBookingAction(booking, "DECLINE_REQUEST") },
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                            ) { Text("Decline") }
                        }
                    }
                }
            }
        } else {
            // Search Trigger & Quick Actions Bar
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Charcoal,
                    border = BorderStroke(1.dp, ChampagneGold.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onNavigateExplore)
                        .testTag("home_search_bar")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Search marketplace", tint = ChampagneGold)
                        Text(
                            text = "Search elite hosts, cities, chess, art walks...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MutedSilver,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(Icons.Default.Tune, contentDescription = "Filters", tint = ChampagneGold)
                    }
                }
            }

            // Category Filter Ribbon
            item {
                val categories = listOf("All Elite") + state.categories.map { it.title }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        val selected = activeCategory == cat
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (selected) ChampagneGold else ObsidianBlack,
                            border = BorderStroke(1.dp, if (selected) ChampagneGoldBright else HairlineBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .clickable { activeCategory = cat }
                                .testTag("home_cat_$cat")
                        ) {
                            Text(
                                text = cat,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) ObsidianBlack else WarmWhite,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // FEATURED ELITE COMPANIONS SHOWCASE
            item {
                SectionHeader(
                    title = "Featured Elite Companions",
                    actionLabel = "Explore All",
                    onActionClick = onNavigateExplore
                )
            }

            item {
                if (showcaseProviders.isEmpty()) {
                    LuxuryCard {
                        Text("No elite hosts in this category yet.", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                        Text("Select 'All Elite' to browse our full verified roster.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.animateContentSize()
                    ) {
                        items(showcaseProviders, key = { it.providerId }) { provider ->
                            EliteCompanionShowcaseCard(
                                provider = provider,
                                onClick = { onOpenProvider(provider) },
                                onToggleFavourite = { onToggleFavourite(provider) }
                            )
                        }
                    }
                }
            }

            // Quick Actions Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        title = "Group Salons",
                        subtitle = "${state.groupActivities.size} Curated",
                        icon = Icons.Default.Groups,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateExplore
                    )
                    QuickActionTile(
                        title = "Bookings",
                        subtitle = "${state.bookings.count { it.status != "CANCELLED" }} Active",
                        icon = Icons.Default.EventAvailable,
                        modifier = Modifier.weight(1f),
                        onClick = onNavigateBookings
                    )
                    QuickActionTile(
                        title = "SOS Shield",
                        subtitle = "24/7 Safety",
                        icon = Icons.Default.Shield,
                        accentError = true,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenSos
                    )
                }
            }

            // Curated Roster Spotlight List
            item {
                SectionHeader(title = "Verified Roster Spotlight", actionLabel = "Compare", onActionClick = onNavigateExplore)
            }

            items(showcaseProviders, key = { "spotlight_${it.providerId}" }) { provider ->
                EliteSpotlightRowCard(
                    provider = provider,
                    onClick = { onOpenProvider(provider) }
                )
            }
        }

        // AI Concierge Recommendations Card
        item {
            LuxuryCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = ChampagneGold)
                        Text("AI Concierge Brief", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    }
                    TextButton(
                        onClick = onOpenAiAssistant,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("open_ai_concierge_button")
                    ) {
                        Text("Ask Concierge", color = ChampagneGoldBright)
                    }
                }
                val aiRec = state.aiRecommendation
                if (aiRec != null) {
                    Text(aiRec.content, style = MaterialTheme.typography.bodySmall, color = WarmWhite)
                    Spacer(Modifier.height(10.dp))
                    AiPlaceholderNotice(noticeText = aiRec.firebaseNotice)
                } else {
                    Text("Preparing personalized brief...", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            }
        }

        // Sponsored Ad (Strictly Free Users on Home Screen only, clearly distinguished)
        if (user.subscriptionTier == "FREE") {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Charcoal,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(color = ObsidianBlack, shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = "SPONSORED · AD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSilver,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = "Go Ad-Free with Premium",
                                style = MaterialTheme.typography.labelSmall,
                                color = ChampagneGold,
                                modifier = Modifier.clickable(onClick = onNavigateEarnings)
                            )
                        }
                        Text("Blue Tokai Reserve Lounges — Verified Meeting Partner", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                        Text("Complimentary quiet seating for Companio PIN check-ins across Mumbai & Bengaluru.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                }
            }
        }
    }
}

@Composable
private fun EliteCompanionShowcaseCard(
    provider: ProviderProfileEntity,
    onClick: () -> Unit,
    onToggleFavourite: () -> Unit
) {
    val portraitRes = providerPortraitResId(provider.avatarKey)
    Box(
        modifier = Modifier
            .width(268.dp)
            .height(344.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(ObsidianBlack)
            .border(1.2.dp, if (provider.isFeatured) LuxuryGoldBrush else Brush.linearGradient(listOf(HairlineBorder, ChampagneGoldMuted)), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick)
            .testTag("featured_provider_${provider.providerId}")
    ) {
        if (portraitRes != null) {
            Image(
                painter = painterResource(id = portraitRes),
                contentDescription = "${provider.displayName} editorial portrait",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            ObsidianBlack.copy(alpha = 0.25f),
                            Color.Transparent,
                            ObsidianBlack.copy(alpha = 0.72f),
                            ObsidianBlack.copy(alpha = 0.97f)
                        )
                    )
                )
        )

        // Top badges & heart
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (provider.isPremiumProvider) {
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, ChampagneGold),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Elite", tint = ChampagneGold, modifier = Modifier.size(12.dp))
                            Text("ELITE HOST", style = MaterialTheme.typography.labelSmall, color = ChampagneGoldBright, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                if (provider.availableNow) {
                    Surface(
                        color = ObsidianBlack.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, VerifiedEmerald.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "● Available Now",
                            style = MaterialTheme.typography.labelSmall,
                            color = VerifiedEmerald,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = onToggleFavourite,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(ObsidianBlack.copy(alpha = 0.65f))
            ) {
                Icon(
                    imageVector = if (provider.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Save companion",
                    tint = if (provider.isFavourite) ChampagneGold else WarmWhite
                )
            }
        }

        // Bottom Editorial Details
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VerifiedIdentityBadge(isVerified = provider.isVerified)
            Text(
                text = if (provider.showAge) "${provider.displayName}, ${provider.age}" else provider.displayName,
                style = MaterialTheme.typography.headlineSmall,
                color = WarmWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = provider.headline,
                style = MaterialTheme.typography.bodySmall,
                color = MutedSilver,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("${provider.rating} ★ (${provider.reviewCount})", style = MaterialTheme.typography.labelLarge, color = WarmWhite)
                    Text("${provider.area}, ${provider.city} · ${provider.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ChampagneGold
                ) {
                    Text(
                        text = "${formatInr(provider.hourlyRateInr)}/hr",
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianBlack,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun EliteSpotlightRowCard(
    provider: ProviderProfileEntity,
    onClick: () -> Unit
) {
    LuxuryCard(highlightGold = provider.isFeatured, onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderAvatar(avatarKey = provider.avatarKey, displayName = provider.displayName, size = 58.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                    if (provider.isPremiumProvider) {
                        Icon(Icons.Default.WorkspacePremium, contentDescription = "Elite", tint = ChampagneGold, modifier = Modifier.size(16.dp))
                    }
                }
                Text(provider.headline, style = MaterialTheme.typography.bodySmall, color = MutedSilver, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Speaks: ${provider.languagesCsv} · ${provider.rating} ★", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${formatInr(provider.hourlyRateInr)}/hr", style = MaterialTheme.typography.titleSmall, color = ChampagneGold, fontWeight = FontWeight.Bold)
                Text("Reserve →", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
            }
        }
    }
}

@Composable
private fun ProviderModeSummaryCard(
    state: CompanioUiState,
    onToggleProviderOnline: (Boolean) -> Unit,
    onNavigateEarnings: () -> Unit,
    onNavigateBookings: () -> Unit
) {
    val user = state.user ?: return
    val wallet = state.wallet
    val pendingCount = state.bookings.count { it.status == "PENDING_APPROVAL" }
    LuxuryCard(highlightGold = true) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Host Availability", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                Text(
                    if (user.providerOnline) "Available Now · Visible in ${user.city}" else "Offline · Hidden from instant requests",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (user.providerOnline) VerifiedEmerald else MutedSilver
                )
            }
            Switch(
                checked = user.providerOnline,
                onCheckedChange = onToggleProviderOnline,
                modifier = Modifier.testTag("provider_online_switch")
            )
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = HairlineBorder)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MetricColumn("Available Net", formatInr(wallet?.providerAvailableEarningsInr ?: 0))
            MetricColumn("Pending", formatInr(wallet?.providerPendingEarningsInr ?: 0))
            MetricColumn("Lifetime", formatInr(wallet?.providerTotalEarningsInr ?: 0))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onNavigateEarnings,
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = ObsidianBlack),
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) { Text("Payouts & Analytics", fontWeight = FontWeight.Bold) }
            OutlinedButton(
                onClick = onNavigateBookings,
                modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
            ) { Text("$pendingCount Pending") }
        }
    }
}

@Composable
private fun MetricColumn(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
        Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    accentError: Boolean = false,
    onClick: () -> Unit
) {
    val tint = if (accentError) CrimsonSos else ChampagneGold
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        color = Charcoal,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MutedSilver, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
