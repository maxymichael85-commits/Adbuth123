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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.BookingEntity
import com.example.ui.CompanioUiState
import com.example.ui.components.LuxuryCard
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun BookingsScreen(
    state: CompanioUiState,
    onBookingAction: (BookingEntity, String) -> Unit,
    onSubmitReview: (BookingEntity, Int, String) -> Unit,
    onOpenSosForBooking: (String) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) } // 0=Upcoming, 1=Pending, 2=History
    var qrBooking by remember { mutableStateOf<BookingEntity?>(null) }
    var reviewBooking by remember { mutableStateOf<BookingEntity?>(null) }

    val filtered = remember(state.bookings, selectedFilter) {
        when (selectedFilter) {
            0 -> state.bookings.filter { it.status in listOf("CONFIRMED", "CHECKED_IN", "RESCHEDULE_REQUESTED") }
            1 -> state.bookings.filter { it.status in listOf("PENDING_APPROVAL", "DISPUTED") }
            else -> state.bookings.filter { it.status in listOf("COMPLETED", "CANCELLED") }
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Midnight)) {
        TabRow(selectedTabIndex = selectedFilter, containerColor = Charcoal, contentColor = ChampagneGold) {
            listOf("Upcoming", "Pending / Dispute", "History").forEachIndexed { idx, label ->
                Tab(selected = selectedFilter == idx, onClick = { selectedFilter = idx }, text = { Text(label) })
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (filtered.isEmpty()) {
                item {
                    LuxuryCard {
                        Text("No bookings in this view", style = MaterialTheme.typography.titleMedium, color = WarmWhite)
                        Text("Explore verified hosts or group salons to schedule your next activity.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                }
            } else {
                items(filtered, key = { it.bookingId }) { booking ->
                    BookingLifecycleCard(
                        booking = booking,
                        isProviderMode = state.user?.activeMode == "PROVIDER",
                        onAction = { act -> onBookingAction(booking, act) },
                        onShowQrPin = { qrBooking = booking },
                        onWriteReview = { reviewBooking = booking },
                        onOpenSos = { onOpenSosForBooking(booking.bookingId) }
                    )
                }
            }
        }
    }

    qrBooking?.let { booking ->
        AlertDialog(
            onDismissRequest = { qrBooking = null },
            containerColor = Charcoal,
            title = { Text("Session Check-In QR & PIN", color = ChampagneGold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(booking.activityTitle, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                    BookingQrPattern(pin = booking.bookingPin)
                    Text("Secure Check-In PIN: ${booking.bookingPin}", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)
                    Text("Both participants verify this PIN at the public meeting venue before starting.", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onBookingAction(booking, "CHECK_IN")
                        qrBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = Midnight)
                ) { Text("Verify & Check In") }
            },
            dismissButton = { TextButton(onClick = { qrBooking = null }) { Text("Close") } }
        )
    }

    reviewBooking?.let { booking ->
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { reviewBooking = null },
            containerColor = Charcoal,
            title = { Text("Two-Way Verified Review", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Rate your completed session with ${booking.providerName}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) ChampagneGold else MutedSilver
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Share constructive feedback") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSubmitReview(booking, rating, comment.ifBlank { "Punctual and engaging session." })
                        reviewBooking = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight)
                ) { Text("Submit Review") }
            },
            dismissButton = { TextButton(onClick = { reviewBooking = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun BookingLifecycleCard(
    booking: BookingEntity,
    isProviderMode: Boolean,
    onAction: (String) -> Unit,
    onShowQrPin: () -> Unit,
    onWriteReview: () -> Unit,
    onOpenSos: () -> Unit
) {
    LuxuryCard(highlightGold = booking.status == "CHECKED_IN" || booking.status == "CONFIRMED") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(booking.status.replace("_", " "), style = MaterialTheme.typography.labelLarge, color = when (booking.status) {
                "COMPLETED", "CHECKED_IN" -> VerifiedEmerald
                "DISPUTED", "CANCELLED" -> CrimsonSos
                else -> ChampagneGold
            })
            Text("Payment: ${booking.paymentStatus.replace("_", " ")}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
        }
        Spacer(Modifier.height(6.dp))
        Text(booking.activityTitle, style = MaterialTheme.typography.titleMedium, color = WarmWhite)
        Text("${booking.providerName} · ${booking.scheduledDateLabel} · ${booking.durationHours}h", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
        Text("Venue: ${booking.meetingVenue}", style = MaterialTheme.typography.bodySmall, color = WarmWhite)
        Spacer(Modifier.height(6.dp))
        Text(
            "Gross ${formatInr(booking.grossAmountInr)} · Fee ${formatInr(booking.platformFeeInr)} · Host Net ${formatInr(booking.providerNetInr)}",
            style = MaterialTheme.typography.labelMedium,
            color = ChampagneGold
        )
        Text(booking.cancellationWindowNote, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
        Spacer(Modifier.height(10.dp))

        when (booking.status) {
            "PENDING_APPROVAL" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isProviderMode) {
                        Button(onClick = { onAction("ACCEPT_REQUEST") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) { Text("Approve") }
                        OutlinedButton(onClick = { onAction("DECLINE_REQUEST") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) { Text("Decline") }
                    } else {
                        OutlinedButton(onClick = { onAction("CUSTOMER_CANCEL_EARLY") }, modifier = Modifier.weight(1f).minimumInteractiveComponentSize()) { Text("Cancel (100% Refund)") }
                    }
                }
            }
            "CONFIRMED" -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onShowQrPin,
                        colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("checkin_qr_button")
                    ) { Text("QR / PIN Check-In") }
                    OutlinedButton(onClick = { onAction("RESCHEDULE") }, modifier = Modifier.minimumInteractiveComponentSize()) { Text("Reschedule") }
                    IconButton(onClick = onOpenSos, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Shield, contentDescription = "SOS", tint = CrimsonSos)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onAction("CUSTOMER_CANCEL_EARLY") }) { Text("Early Cancel (100%)") }
                    TextButton(onClick = { onAction("CUSTOMER_CANCEL_LATE") }) { Text("Late Cancel (50%)") }
                }
            }
            "CHECKED_IN", "RESCHEDULE_REQUESTED" -> {
                Text(
                    "Two-Way Completion: Guest ${if (booking.customerConfirmedCompletion) "✓" else "Pending"} · Host ${if (booking.providerConfirmedCompletion) "✓" else "Pending"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedEmerald
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onAction("CONFIRM_COMPLETION") },
                        colors = ButtonDefaults.buttonColors(containerColor = VerifiedEmerald, contentColor = Midnight),
                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize()
                    ) { Text("Confirm Completed") }
                    OutlinedButton(
                        onClick = { onAction("DISPUTE") },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) { Text("Dispute Hold") }
                    IconButton(onClick = onOpenSos, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Shield, contentDescription = "SOS", tint = CrimsonSos)
                    }
                }
            }
            "COMPLETED" -> {
                Button(
                    onClick = onWriteReview,
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) { Text("Leave 5-Star Verified Review") }
            }
        }
    }
}

@Composable
private fun BookingQrPattern(pin: String) {
    Box(
        modifier = Modifier
            .size(140.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White)
            .padding(12.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cells = 9
            val cellSize = size.width / cells
            val seed = pin.hashCode()
            for (r in 0 until cells) {
                for (c in 0 until cells) {
                    val isCorner = (r < 3 && c < 3) || (r < 3 && c >= cells - 3) || (r >= cells - 3 && c < 3)
                    val filled = isCorner || (((r * 31 + c * 17 + seed) and 1) == 0)
                    if (filled) {
                        drawRect(
                            color = Color(0xFF090D18),
                            topLeft = Offset(c * cellSize, r * cellSize),
                            size = Size(cellSize * 0.9f, cellSize * 0.9f)
                        )
                    }
                }
            }
        }
    }
}
