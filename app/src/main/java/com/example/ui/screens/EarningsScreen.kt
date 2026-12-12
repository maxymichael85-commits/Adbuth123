package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CompanioUiState
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PremiumTierBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun EarningsScreen(
    state: CompanioUiState,
    onTopUpWallet: (Int) -> Unit,
    onRequestPayout: (Int, String) -> Unit,
    onRedeemPoints: (Int) -> Unit,
    onUpdateSubscription: (String, String, Boolean) -> Unit,
    onApplyProviderCoupon: (String) -> Unit
) {
    val user = state.user ?: return
    val wallet = state.wallet
    val admin = state.adminConfig
    val loyalty = state.loyaltyReferral
    var subTab by remember(user.activeMode) {
        mutableIntStateOf(if (user.activeMode == "PROVIDER") 0 else 1)
    } // 0=Host Earnings, 1=Wallet, 2=Loyalty & Referrals, 3=Plans & Coupons

    Column(modifier = Modifier.fillMaxSize().background(Midnight)) {
        TabRow(selectedTabIndex = subTab, containerColor = Charcoal, contentColor = ChampagneGold) {
            listOf("Earnings", "Wallet", "Rewards", "Plans").forEachIndexed { idx, label ->
                Tab(selected = subTab == idx, onClick = { subTab = idx }, text = { Text(label) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (subTab) {
                0 -> {
                    if (wallet != null && admin != null) {
                        val isPremium = user.subscriptionTier == "PREMIUM"
                        val minWithdraw = if (isPremium) admin.minWithdrawalPremiumInr else admin.minWithdrawalFreeInr
                        val fee = if (isPremium) admin.payoutFeePremiumInr else admin.payoutFeeFreeInr
                        val commissionRate = if (isPremium) admin.premiumCommissionPct else admin.standardCommissionPct

                        item {
                            LuxuryCard(highlightGold = true) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Provider Earnings (INR)", style = MaterialTheme.typography.titleLarge, color = WarmWhite)
                                    Text("${commissionRate.toInt()}% Fee", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                                }
                                Spacer(Modifier.height(10.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatBlock("Available", formatInr(wallet.providerAvailableEarningsInr))
                                    StatBlock("Pending", formatInr(wallet.providerPendingEarningsInr))
                                    StatBlock("Lifetime", formatInr(wallet.providerTotalEarningsInr))
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    "Destination: ${wallet.payoutRail} (${wallet.payoutDestinationMasked}) · Auto-Payout: ${if (wallet.dailyAutoPayoutEnabled) "Daily ON" else "Manual"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                                Text(
                                    "Min withdrawal: ${formatInr(minWithdraw)} · Third-party payout fee: ${formatInr(fee)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneGold
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onRequestPayout(minWithdraw, "UPI") },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("withdraw_upi_button")
                                    ) { Text("Withdraw ${formatInr(minWithdraw)} UPI") }
                                    OutlinedButton(
                                        onClick = { onRequestPayout(minWithdraw, "BANK_IMPS") },
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) { Text("Bank IMPS") }
                                }
                            }
                        }

                        // Earnings Analytics Chart
                        item {
                            LuxuryCard {
                                Text("Weekly Net Earnings & Conversion Trend", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                                Spacer(Modifier.height(10.dp))
                                val bars = listOf(3200f, 5400f, 4100f, 7800f, 6500f, 9200f, 8400f)
                                val maxVal = bars.max()
                                Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                                    val slotW = size.width / bars.size
                                    bars.forEachIndexed { idx, value ->
                                        val h = (value / maxVal) * (size.height - 16f)
                                        drawRoundRect(
                                            color = if (idx == bars.lastIndex) ChampagneGold else ChampagneGold.copy(alpha = 0.45f),
                                            topLeft = Offset(idx * slotW + slotW * 0.2f, size.height - h),
                                            size = Size(slotW * 0.6f, h),
                                            cornerRadius = CornerRadius(8f, 8f)
                                        )
                                    }
                                }
                                Text("Mon – Sun · Peak demand Fri–Sun · Repeat booking rate 64%", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                        }
                    }
                }

                1 -> {
                    if (wallet != null) {
                        item {
                            LuxuryCard(highlightGold = true) {
                                Text("Companio INR Wallet", style = MaterialTheme.typography.titleLarge, color = WarmWhite)
                                Text("Separate currency ledger (India Launch: INR). Wallet-to-wallet & cross-currency transfers disabled for compliance.", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    StatBlock("Available", formatInr(wallet.customerAvailableInr))
                                    StatBlock("Promo", formatInr(wallet.promoCreditsInr))
                                    StatBlock("Cashback", formatInr(wallet.cashbackCreditsInr))
                                    StatBlock("Refunds", formatInr(wallet.refundCreditsInr))
                                }
                                if (user.subscriptionTier == "PREMIUM") {
                                    Text("Premium 5% Cashback active · ${wallet.cashbackExpiryLabel}", style = MaterialTheme.typography.labelSmall, color = VerifiedEmerald)
                                } else {
                                    Text("Cashback is exclusive to Premium members (expires 30d after credit).", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                }
                                Spacer(Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onTopUpWallet(1000) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) { Text("+ ₹1,000 UPI") }
                                    OutlinedButton(
                                        onClick = { onTopUpWallet(2500) },
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                    ) { Text("+ ₹2,500 UPI") }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    if (loyalty != null && admin != null) {
                        item {
                            LuxuryCard(highlightGold = true) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column {
                                        Text("Loyalty Tier: ${loyalty.rewardLevel}", style = MaterialTheme.typography.titleLarge, color = ChampagneGold)
                                        Text("Points never expire · No public leaderboard", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                                    }
                                    Text("${loyalty.loyaltyPoints} pts", style = MaterialTheme.typography.headlineSmall, color = WarmWhite)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Conversion rate: ${admin.pointsPerInrConversion} points = ₹1 Wallet Credit", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = { onRedeemPoints(500) },
                                    enabled = loyalty.loyaltyPoints >= 500,
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) { Text("Redeem 500 pts → ₹${500 / admin.pointsPerInrConversion} Wallet Credit") }
                            }
                        }
                        item {
                            LuxuryCard {
                                Text("Referral Program (Guest & Host)", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                                Spacer(Modifier.height(6.dp))
                                Text("Customer Code: ${loyalty.customerReferralCode}", style = MaterialTheme.typography.labelLarge, color = ChampagneGold)
                                Text("Provider Code: ${loyalty.providerReferralCode}", style = MaterialTheme.typography.labelLarge, color = VerifiedEmerald)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    "Successful: ${loyalty.successfulReferrals} · Pending 1st Booking: ${loyalty.pendingReferrals} · Earned: ${formatInr(loyalty.referralCreditsEarnedInr)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MutedSilver
                                )
                                Text("Rewards release only after invited user completes 1st verified booking.", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                            }
                        }
                    }
                }

                else -> {
                    item {
                        var selectedCycle by remember { mutableStateOf(user.subscriptionCycle) }
                        LuxuryCard(highlightGold = true) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Membership & Host Plans", style = MaterialTheme.typography.titleLarge, color = WarmWhite)
                                PremiumTierBadge(label = user.subscriptionTier)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Premium unlocks Ad-Free Home, 5% Cashback for Guests, and 10% lower Commission + ₹0 UPI payout fees + Priority Visibility for Hosts. Includes 7-day free trial.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("MONTHLY", "QUARTERLY", "YEARLY").forEach { cycle ->
                                    FilterChip(selected = selectedCycle == cycle, onClick = { selectedCycle = cycle }, label = { Text(cycle) })
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onUpdateSubscription("PREMIUM", selectedCycle, true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                                ) { Text(if (user.subscriptionTier == "PREMIUM") "Active ($selectedCycle)" else "Start 7-Day Trial") }
                                if (user.subscriptionTier == "PREMIUM") {
                                    OutlinedButton(
                                        onClick = { onUpdateSubscription("FREE", selectedCycle, false) },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) { Text("Cancel to Free") }
                                }
                            }
                        }
                    }

                    item {
                        var couponInput by remember { mutableStateOf("") }
                        LuxuryCard {
                            Text("Provider-Only Coupons (No Stacking)", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                            Text("Applicable strictly to provider upgrades & commission discounts. Customer coupons are disabled.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it },
                                    placeholder = { Text("Try PRO50OFF") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                FilledTonalButton(
                                    onClick = { onApplyProviderCoupon(couponInput) },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) { Text("Apply") }
                            }
                            Spacer(Modifier.height(8.dp))
                            state.providerCoupons.forEach { coupon ->
                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("${coupon.couponCode} · ${coupon.title}", style = MaterialTheme.typography.labelLarge, color = WarmWhite)
                                        Text("${coupon.discountLabel} (${coupon.expiryLabel})", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                                    }
                                    Text(if (coupon.isApplied) "Applied" else "Eligible", style = MaterialTheme.typography.labelMedium, color = if (coupon.isApplied) VerifiedEmerald else ChampagneGold)
                                }
                            }
                        }
                    }
                }
            }

            // Shared Transaction Ledger
            item {
                Text("Recent Financial Ledger & Receipts", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
            }
            items(state.transactions, key = { it.txId }) { tx ->
                LuxuryCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tx.title, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                            Text("${tx.timestampLabel} · ${tx.status}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                        }
                        Text(
                            text = "${if (tx.isCredit) "+" else "-"}${formatInr(tx.netInr)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = if (tx.isCredit) VerifiedEmerald else ChampagneGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBlock(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
        Text(value, style = MaterialTheme.typography.titleMedium, color = ChampagneGold, fontWeight = FontWeight.Bold)
    }
}
