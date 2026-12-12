package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.CompanioUiState
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SosSafetySheet(
    state: CompanioUiState,
    defaultBookingId: String,
    onTriggerSos: (bookingId: String, location: String, liveShare: Boolean, notes: String) -> Unit,
    onAddContact: (String, String, String) -> Unit,
    onDismiss: () -> Unit
) {
    var locationText by remember { mutableStateOf("${state.user?.city ?: "Mumbai"} Public Hub (Consent-Based)") }
    var liveShare by remember { mutableStateOf(true) }
    var notes by remember { mutableStateOf("") }
    var newContactName by remember { mutableStateOf("") }
    var newContactRelation by remember { mutableStateOf("Family") }
    var newContactPhone by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Charcoal, contentColor = WarmWhite) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.Shield, contentDescription = "SOS", tint = CrimsonSos, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Companio Safety & SOS Shield", style = MaterialTheme.typography.headlineSmall, color = CrimsonSos)
                        Text("Auditable Incident Log & Trusted Contact Alerts", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                }
            }

            item {
                LuxuryCard {
                    Text(
                        "Emergency Notice: Companio records an auditable incident and notifies your trusted contacts & Trust Team. Direct local emergency dispatch (112) is not connected automatically unless integrated and verified in production.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarning
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = locationText,
                        onValueChange = { locationText = it },
                        label = { Text("Approximate Location / Public Venue") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = liveShare, onCheckedChange = { liveShare = it })
                        Text("Share booking & consent-based location with trusted contacts", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Incident Notes (Optional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            onTriggerSos(defaultBookingId, locationText, liveShare, notes)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonSos, contentColor = WarmWhite),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("trigger_sos_confirm_button")
                    ) {
                        Text("Trigger SOS Alert & Audit Log", fontWeight = FontWeight.Bold)
                    }
                }
            }

            item {
                Text("Trusted Emergency Contacts (${state.emergencyContacts.size})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
            }
            items(state.emergencyContacts, key = { it.contactId }) { c ->
                LuxuryCard {
                    Text("${c.name} (${c.relation})", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                    Text("${c.maskedPhone} · Booking Auto-Share: ${if (c.autoShareBookings) "On" else "Off"}", style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                }
            }

            item {
                LuxuryCard {
                    Text("Add Trusted Contact", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = newContactName, onValueChange = { newContactName = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = newContactPhone, onValueChange = { newContactPhone = it }, label = { Text("Phone (+91)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = {
                            onAddContact(newContactName, newContactRelation, newContactPhone)
                            newContactName = ""
                            newContactPhone = ""
                        },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) { Text("Save Trusted Contact") }
                }
            }

            if (state.sosIncidents.isNotEmpty()) {
                item { Text("Auditable Incident Log", style = MaterialTheme.typography.titleMedium, color = WarmWhite) }
                items(state.sosIncidents, key = { it.incidentId }) { inc ->
                    LuxuryCard {
                        Text("${inc.timestampLabel} · ${inc.status}", style = MaterialTheme.typography.labelMedium, color = CrimsonSos)
                        Text(inc.notes, style = MaterialTheme.typography.bodySmall, color = WarmWhite)
                        Text("Location: ${inc.locationSummary}", style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSheet(
    state: CompanioUiState,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Charcoal, contentColor = WarmWhite) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Notifications & Reminders", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)
                TextButton(onClick = onMarkAllRead) { Text("Mark All Read") }
            }
            LazyColumn(
                modifier = Modifier.heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.notifications, key = { it.notificationId }) { n ->
                    LuxuryCard(highlightGold = !n.isRead) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${n.category} · ${n.channel}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                            Text(n.timestampLabel, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                        }
                        Text(n.title, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                        Text(n.body, style = MaterialTheme.typography.bodySmall, color = MutedSilver)
                    }
                }
            }
        }
    }
}
