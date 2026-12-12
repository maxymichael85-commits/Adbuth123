package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.MessageEntity
import com.example.ui.CompanioUiState
import com.example.ui.components.AiPlaceholderNotice
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*

@Composable
fun MessagesScreen(
    state: CompanioUiState,
    onSendMessage: (
        threadId: String,
        bookingId: String,
        peerName: String,
        body: String,
        type: String,
        isConfirmed: Boolean,
        isGroup: Boolean
    ) -> Unit,
    onOpenAiAssistant: () -> Unit,
    onReportSpam: (String) -> Unit
) {
    val threads = remember(state.messages) {
        state.messages.groupBy { it.threadId }
    }
    var activeThreadId by remember { mutableStateOf(threads.keys.firstOrNull() ?: "thr_meera") }
    val activeMessages = threads[activeThreadId].orEmpty()
    val threadHeader = activeMessages.firstOrNull()
    val isConfirmed = threadHeader?.isBookingConfirmed ?: false
    var draft by remember { mutableStateOf("") }
    var activeCallMode by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && threadHeader != null) {
            onSendMessage(
                threadHeader.threadId,
                threadHeader.bookingId,
                threadHeader.peerName,
                "[Moderated Photo Attached · Safe-Screened]",
                "IMAGE",
                threadHeader.isBookingConfirmed,
                threadHeader.isGroupChat
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Midnight)) {
        // Thread selector strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Charcoal)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            threads.forEach { (tid, list) ->
                val first = list.first()
                FilterChip(
                    selected = activeThreadId == tid,
                    onClick = { activeThreadId = tid },
                    label = { Text(first.peerName.substringBefore(" "), maxLines = 1) }
                )
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenAiAssistant, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Concierge", tint = ChampagneGold)
            }
        }

        if (threadHeader != null) {
            // Privacy & Call Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MidnightElevated)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(threadHeader.peerName, style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                    Text(
                        if (isConfirmed) "Booking Confirmed · Encrypted In-App Chat & Masked Numbers"
                        else "Pre-Confirmation · Limited chat (no off-platform contact sharing)",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isConfirmed) VerifiedEmerald else AmberWarning
                    )
                }
                Row {
                    IconButton(
                        onClick = { if (isConfirmed) activeCallMode = "In-App Masked Voice Call" },
                        enabled = isConfirmed,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Voice Call", tint = if (isConfirmed) ChampagneGold else MutedSilver)
                    }
                    IconButton(
                        onClick = { if (isConfirmed) activeCallMode = "In-App Video Call" },
                        enabled = isConfirmed,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "Video Call", tint = if (isConfirmed) ChampagneGold else MutedSilver)
                    }
                    IconButton(
                        onClick = { onReportSpam(threadHeader.peerName) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(Icons.Default.Flag, contentDescription = "Report Abuse", tint = CrimsonSos)
                    }
                }
            }
        }

        if (activeCallMode != null) {
            Surface(color = VerifiedEmerald.copy(alpha = 0.18f), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$activeCallMode Active (Phone numbers hidden)", style = MaterialTheme.typography.labelMedium, color = VerifiedEmerald)
                    TextButton(onClick = { activeCallMode = null }) { Text("End", color = CrimsonSos) }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(activeMessages, key = { it.messageId }) { msg ->
                MessageBubble(msg)
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Charcoal)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = {
                    if (isConfirmed) {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                },
                enabled = isConfirmed,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Image, contentDescription = "Moderated Photo", tint = if (isConfirmed) ChampagneGold else MutedSilver)
            }
            IconButton(
                onClick = {
                    if (threadHeader != null && isConfirmed) {
                        onSendMessage(
                            threadHeader.threadId,
                            threadHeader.bookingId,
                            threadHeader.peerName,
                            "[Voice Note · 0:12s]",
                            "VOICE_NOTE",
                            true,
                            threadHeader.isGroupChat
                        )
                    }
                },
                enabled = isConfirmed,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Note", tint = if (isConfirmed) ChampagneGold else MutedSilver)
            }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text(if (isConfirmed) "Message securely..." else "Pre-booking question...") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("message_input")
            )
            IconButton(
                onClick = {
                    if (threadHeader != null && draft.isNotBlank()) {
                        onSendMessage(
                            threadHeader.threadId,
                            threadHeader.bookingId,
                            threadHeader.peerName,
                            draft,
                            "TEXT",
                            threadHeader.isBookingConfirmed,
                            threadHeader.isGroupChat
                        )
                        draft = ""
                    }
                },
                modifier = Modifier.size(48.dp).testTag("send_message_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = ChampagneGold)
            }
        }
    }
}

@Composable
private fun MessageBubble(msg: MessageEntity) {
    val align = if (msg.isFromCurrentUser) Alignment.End else Alignment.Start
    val bg = when {
        msg.isFlaggedModeration -> CrimsonSos.copy(alpha = 0.22f)
        msg.messageType == "SYSTEM_SAFETY" -> CharcoalLight
        msg.isFromCurrentUser -> ChampagneGold.copy(alpha = 0.2f)
        else -> Charcoal
    }
    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(bg)
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(msg.body, style = MaterialTheme.typography.bodyMedium, color = WarmWhite)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(msg.sentAtLabel, style = MaterialTheme.typography.labelSmall, color = MutedSilver)
                    if (msg.isFlaggedModeration) {
                        Text("Flagged for T&S Review", style = MaterialTheme.typography.labelSmall, color = CrimsonSos)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiConciergeDialog(
    state: CompanioUiState,
    onAsk: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Charcoal, contentColor = WarmWhite) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Companio AI Concierge", style = MaterialTheme.typography.headlineSmall, color = ChampagneGold)
            AiPlaceholderNotice(
                noticeText = "Sample AI Concierge: live Gemini responses require enabling Firebase AI Logic."
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Explain commission", "Cancellation policy", "Safety & KYC").forEach { quick ->
                    AssistChip(onClick = { onAsk(quick) }, label = { Text(quick) })
                }
            }

            if (state.aiAssistantHistory.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 240.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.aiAssistantHistory) { (q, a) ->
                        LuxuryCard {
                            Text("You: $q", style = MaterialTheme.typography.labelMedium, color = ChampagneGold)
                            Spacer(Modifier.height(4.dp))
                            Text(a.content, style = MaterialTheme.typography.bodySmall, color = WarmWhite)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    placeholder = { Text("Ask about hosts, bookings, payouts...") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        onAsk(prompt)
                        prompt = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) { Text("Ask") }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
