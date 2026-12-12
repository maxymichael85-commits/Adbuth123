package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CorporateQuotationEntity
import com.example.data.local.GroupActivityEntity
import com.example.data.local.ProviderProfileEntity
import com.example.ui.CompanioUiState
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun ExploreScreen(
    state: CompanioUiState,
    onSearchChange: (String) -> Unit,
    onCategoryFilterChange: (String) -> Unit,
    onVerifiedToggle: (Boolean) -> Unit,
    onOnlineToggle: (Boolean) -> Unit,
    onSortChange: (String) -> Unit,
    onOpenProvider: (ProviderProfileEntity) -> Unit,
    onToggleFavourite: (ProviderProfileEntity) -> Unit,
    onToggleCompare: (String) -> Unit,
    onJoinGroup: (GroupActivityEntity) -> Unit,
    onCreateCorporateQuote: (String, String, Int, Int) -> Unit,
    onApproveCorporateQuote: (CorporateQuotationEntity) -> Unit
) {
    var selectedSection by remember { mutableIntStateOf(0) } // 0=Hosts, 1=Nearby Map, 2=Groups, 3=Corporate
    var showCompareSheet by remember { mutableStateOf(false) }

    val filteredProviders = remember(
        state.providers,
        state.searchQuery,
        state.selectedCategoryFilter,
        state.verifiedOnlyFilter,
        state.onlineOnlyFilter,
        state.sortOption
    ) {
        val base = state.providers.filter { p ->
            val q = state.searchQuery.trim().lowercase()
            val matchesQuery = q.isEmpty() ||
                p.displayName.lowercase().contains(q) ||
                p.headline.lowercase().contains(q) ||
                p.city.lowercase().contains(q) ||
                p.interestsCsv.lowercase().contains(q)
            val matchesCat = state.selectedCategoryFilter == "All" ||
                p.categoriesCsv.contains(state.selectedCategoryFilter, ignoreCase = true)
            val matchesVerified = !state.verifiedOnlyFilter || p.isVerified
            val matchesOnline = !state.onlineOnlyFilter || p.availableOnline
            matchesQuery && matchesCat && matchesVerified && matchesOnline
        }
        when (state.sortOption) {
            "Price" -> base.sortedBy { it.hourlyRateInr }
            "Rating" -> base.sortedByDescending { it.rating }
            "Distance" -> base.sortedBy { it.distanceKm }
            else -> base.sortedByDescending { it.searchVisibilityScore }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
    ) {
        // Sub-marketplace Switcher: 1-on-1 Hosts | Nearby Map | Group Activities | Corporate
        TabRow(
            selectedTabIndex = selectedSection,
            containerColor = Charcoal,
            contentColor = ChampagneGold
        ) {
            listOf("Hosts", "Map", "Groups", "Corporate").forEachIndexed { idx, title ->
                Tab(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    text = { Text(title, maxLines = 1) },
                    modifier = Modifier.testTag("explore_subtab_$idx")
                )
            }
        }

        when (selectedSection) {
            0 -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search name, city, chess, heritage...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ChampagneGold) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("explore_search_input")
                        )
                    }

                    // Recent Searches
                    if (state.searchQuery.isBlank() && state.recentSearches.isNotEmpty()) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(state.recentSearches) { term ->
                                    AssistChip(
                                        onClick = { onSearchChange(term) },
                                        label = { Text("Recent: $term", style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }

                    // Category filter row
                    item {
                        val cats = listOf("All") + state.categories.map { it.title }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(cats) { cat ->
                                FilterChip(
                                    selected = state.selectedCategoryFilter == cat,
                                    onClick = { onCategoryFilterChange(cat) },
                                    label = { Text(cat) }
                                )
                            }
                        }
                    }

                    // Quick filter & sort bar
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = state.verifiedOnlyFilter,
                                    onClick = { onVerifiedToggle(!state.verifiedOnlyFilter) },
                                    label = { Text("Verified ID") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = state.onlineOnlyFilter,
                                    onClick = { onOnlineToggle(!state.onlineOnlyFilter) },
                                    label = { Text("Online Available") }
                                )
                            }
                            items(listOf("Relevance", "Price", "Rating", "Distance")) { sort ->
                                FilterChip(
                                    selected = state.sortOption == sort,
                                    onClick = { onSortChange(sort) },
                                    label = { Text("Sort: $sort") }
                                )
                            }
                        }
                    }

                    if (state.compareProviderIds.size >= 2) {
                        item {
                            Button(
                                onClick = { showCompareSheet = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                            ) {
                                Text("Compare ${state.compareProviderIds.size} Selected Hosts")
                            }
                        }
                    }

                    if (filteredProviders.isEmpty()) {
                        item {
                            LuxuryCard {
                                Text("No hosts match those filters.", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                                Text("Try clearing category or online filters to see verified companions.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                            }
                        }
                    } else {
                        items(filteredProviders, key = { it.providerId }) { provider ->
                            ProviderDiscoveryCard(
                                provider = provider,
                                isCompared = provider.providerId in state.compareProviderIds,
                                onOpen = { onOpenProvider(provider) },
                                onToggleFavourite = { onToggleFavourite(provider) },
                                onToggleCompare = { onToggleCompare(provider.providerId) }
                            )
                        }
                    }
                }
            }

            1 -> {
                NearbyVenueMapView(
                    providers = filteredProviders,
                    locationConsented = state.user?.locationConsentGranted == true,
                    onOpenProvider = onOpenProvider
                )
            }

            2 -> {
                GroupActivitiesTab(
                    groups = state.groupActivities,
                    onJoinGroup = onJoinGroup
                )
            }

            else -> {
                CorporateMarketplaceTab(
                    state = state,
                    onCreateQuote = onCreateCorporateQuote,
                    onApproveQuote = onApproveCorporateQuote
                )
            }
        }
    }

    if (showCompareSheet) {
        val compared = state.providers.filter { it.providerId in state.compareProviderIds }
        AlertDialog(
            onDismissRequest = { showCompareSheet = false },
            containerColor = Charcoal,
            title = { Text("Compare Hosts", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    compared.forEach { p ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Midnight)
                                .padding(10.dp)
                        ) {
                            Text(p.displayName, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                            Text("Rate: ${formatInr(p.hourlyRateInr)}/hr · Rating: ${p.rating}★ (${p.reviewCount})", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                            Text("Area: ${p.area}, ${p.city} (${p.distanceKm} km)", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                            Text("Languages: ${p.languagesCsv}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCompareSheet = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ProviderDiscoveryCard(
    provider: ProviderProfileEntity,
    isCompared: Boolean,
    onOpen: () -> Unit,
    onToggleFavourite: () -> Unit,
    onToggleCompare: () -> Unit
) {
    LuxuryCard(highlightGold = provider.isFeatured, onClick = onOpen) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProviderAvatar(avatarKey = provider.avatarKey, displayName = provider.displayName, size = 62.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(provider.displayName, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                    if (provider.availableNow) {
                        Surface(color = VerifiedEmerald.copy(alpha = 0.2f), shape = RoundedCornerShape(8.dp)) {
                            Text("Now", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(provider.headline, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Text("${provider.area}, ${provider.city} · ${provider.distanceKm} km", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
            }
            IconButton(onClick = onToggleFavourite, modifier = Modifier.size(48.dp)) {
                Icon(
                    imageVector = if (provider.isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "Favourite",
                    tint = if (provider.isFavourite) ChampagneGold else MutedSilver
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VerifiedIdentityBadge(isVerified = provider.isVerified)
            if (provider.isPremiumProvider) PremiumTierBadge("Featured Pro")
        }
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${provider.rating} ★ (${provider.reviewCount} reviews)", style = MaterialTheme.typography.labelLarge, color = WarmWhite)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton(
                    onClick = onToggleCompare,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(if (isCompared) "Compared" else "Compare")
                }
                Text("${formatInr(provider.hourlyRateInr)}/hr", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            }
        }
    }
}

@Composable
private fun NearbyVenueMapView(
    providers: List<ProviderProfileEntity>,
    locationConsented: Boolean,
    onOpenProvider: (ProviderProfileEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LuxuryCard(highlightGold = true) {
                Text("Public-Venue Proximity Radar", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                Text(
                    if (locationConsented) "Showing approximate public-hub zones only. Private residences are never published."
                    else "Location permission is off — displaying curated city hubs for Mumbai & Bengaluru.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSilver
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Midnight)
                        .border(1.dp, HairlineBorder, RoundedCornerShape(16.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val gridColor = Color(0xFF1E2740)
                        for (i in 1..4) {
                            drawCircle(color = gridColor, radius = (size.minDimension / 8f) * i, center = Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(2f))
                        }
                        drawCircle(color = VerifiedEmerald, radius = 12f, center = Offset(cx, cy))
                        providers.forEachIndexed { idx, _ ->
                            val px = cx + ((idx - 1) * size.width * 0.22f)
                            val py = cy + (if (idx % 2 == 0) -40f else 48f)
                            drawCircle(color = ChampagneGold.copy(alpha = 0.25f), radius = 34f, center = Offset(px, py))
                            drawCircle(color = ChampagneGold, radius = 14f, center = Offset(px, py))
                        }
                    }
                    Text(
                        text = "You (Approximate Hub) · Gold Pins = Verified Public Venues",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSilver,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp)
                    )
                }
            }
        }
        items(providers, key = { "map_${it.providerId}" }) { p ->
            LuxuryCard(onClick = { onOpenProvider(p) }) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("${p.displayName} · ${p.area}", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                        Text("~${p.distanceKm} km from public center", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                    Text(formatInr(p.hourlyRateInr) + "/hr", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                }
            }
        }
    }
}

@Composable
private fun GroupActivitiesTab(
    groups: List<GroupActivityEntity>,
    onJoinGroup: (GroupActivityEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Public Group Salons & Activities", style = MaterialTheme.typography.headlineSmall, color = WarmWhite)
            Text("Transparent group-size limits, public venues & automatic waiting lists.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
        }
        items(groups, key = { it.groupId }) { group ->
            val isFull = group.bookedSeats >= group.maxSeats
            LuxuryCard(highlightGold = !isFull) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(group.categoryTitle, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text("${group.bookedSeats}/${group.maxSeats} seats", style = MaterialTheme.typography.labelMedium, color = if (isFull) AmberWarning else VerifiedEmerald)
                }
                Spacer(Modifier.height(6.dp))
                Text(group.title, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                Text("Host: ${group.hostName} · ${group.venueName}, ${group.city}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Text(group.dateLabel, style = MaterialTheme.typography.labelMedium, color = WarmWhite)
                Spacer(Modifier.height(6.dp))
                Text(group.rulesSummary, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("${formatInr(group.pricePerSeatInr)} / seat", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    Button(
                        onClick = { onJoinGroup(group) },
                        enabled = !group.isJoined && !group.isWaitlisted,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            when {
                                group.isJoined -> "Seat Confirmed"
                                group.isWaitlisted -> "On Waitlist (#${group.waitlistCount})"
                                isFull -> "Join Waitlist"
                                else -> "Reserve Seat"
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CorporateMarketplaceTab(
    state: CompanioUiState,
    onCreateQuote: (String, String, Int, Int) -> Unit,
    onApproveQuote: (CorporateQuotationEntity) -> Unit
) {
    val corp = state.corporateAccount
    var showNewQuoteDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (corp != null) {
            item {
                LuxuryCard(highlightGold = true) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(corp.companyName, style = MaterialTheme.typography.titleLarge, color = WarmWhite)
                        PremiumTierBadge(label = "${corp.planTier} Plan")
                    }
                    Text("GSTIN Verified (${corp.taxIdMasked}) · ${corp.branchLocation}", style = MaterialTheme.typography.bodySmall, color = VerifiedEmerald)
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Shared Corporate Wallet", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            Text(formatInr(corp.sharedBalanceInr), style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                        }
                        Column {
                            Text("${corp.departmentName} Budget", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            Text("${formatInr(corp.departmentSpentInr)} / ${formatInr(corp.departmentBudgetInr)}", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Manager approval required above ${formatInr(corp.managerApprovalThresholdInr)} · Employee cap ${formatInr(corp.employeeLimitInr)}/session",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = { showNewQuoteDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text("Request Team Quotation & Bidding")
                    }
                }
            }
        }

        item {
            Text("Corporate Quotations & Digital Contracts", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
        }

        items(state.corporateQuotations, key = { it.quoteId }) { quote ->
            LuxuryCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(quote.departmentName, style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                    Text(quote.status.replace("_", " "), style = MaterialTheme.typography.labelMedium, color = VerifiedEmerald)
                }
                Spacer(Modifier.height(4.dp))
                Text(quote.activityBrief, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                Text("${quote.groupSize} Employees · ${quote.providerProposalsCount} Host Proposals · ${quote.scheduledLabel}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Budget: ${formatInr(quote.proposedBudgetInr)}", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    if (quote.status != "CONTRACT_SIGNED") {
                        FilledTonalButton(
                            onClick = { onApproveQuote(quote) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Approve & Sign")
                        }
                    }
                }
            }
        }
    }

    if (showNewQuoteDialog) {
        var brief by remember { mutableStateOf("Executive Strategy Dinner & Cultural Salon") }
        var dept by remember { mutableStateOf("Product & Design") }
        var size by remember { mutableStateOf("12") }
        var budget by remember { mutableStateOf("25000") }
        AlertDialog(
            onDismissRequest = { showNewQuoteDialog = false },
            containerColor = Charcoal,
            title = { Text("New Corporate Quotation", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = brief, onValueChange = { brief = it }, label = { Text("Activity Brief") })
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") })
                    OutlinedTextField(value = size, onValueChange = { size = it.filter(Char::isDigit) }, label = { Text("Group Size") })
                    OutlinedTextField(value = budget, onValueChange = { budget = it.filter(Char::isDigit) }, label = { Text("Budget (INR)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateQuote(brief, dept, size.toIntOrNull() ?: 10, budget.toIntOrNull() ?: 20000)
                        showNewQuoteDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight)
                ) { Text("Submit Request") }
            },
            dismissButton = { TextButton(onClick = { showNewQuoteDialog = false }) { Text("Cancel") } }
        )
    }
}
