package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.UserAccountEntity
import com.example.ui.components.LuxuryCard
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    user: UserAccountEntity,
    onCompleteOnboarding: (
        fullName: String,
        birthYear: Int,
        phone: String,
        email: String,
        language: String,
        interests: List<String>,
        locationConsent: Boolean,
        termsAccepted: Boolean,
        completeNow: Boolean,
        verifyKycNow: Boolean
    ) -> Unit
) {
    var step by remember { mutableIntStateOf(0) }
    var fullName by remember { mutableStateOf(user.fullName) }
    var birthYearInput by remember { mutableStateOf(user.birthYear.toString()) }
    var phone by remember { mutableStateOf("+91 9820412312") }
    var email by remember { mutableStateOf(user.email) }
    var otpCode by remember { mutableStateOf("4829") }
    var otpVerified by remember { mutableStateOf(true) }
    var selectedLanguage by remember { mutableStateOf(user.activeLanguage) }
    var selectedInterests by remember {
        mutableStateOf(
            user.interestsCsv.split(",").filter { it.isNotBlank() }.toSet()
        )
    }
    var locationConsent by remember { mutableStateOf(user.locationConsentGranted) }
    var termsAccepted by remember { mutableStateOf(false) }
    var selectedDocType by remember { mutableStateOf("Aadhaar Masked") }
    var docLastFour by remember { mutableStateOf("4829") }
    var selfieSelected by remember { mutableStateOf(false) }
    var verifyKycNow by remember { mutableStateOf(true) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        locationConsent = granted
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selfieSelected = true
        }
    }

    val parsedYear = birthYearInput.toIntOrNull() ?: 2010
    val calculatedAge = 2026 - parsedYear
    val isAdult = calculatedAge >= 18

    val supportedLanguages = listOf(
        "English", "Hindi", "Telugu", "Tamil",
        "Malayalam", "Kannada", "Marathi", "Bengali", "Gujarati"
    )
    val availableInterests = listOf(
        "Coffee & Conversation", "Art Exhibitions", "Heritage Walks",
        "Chess & Strategy", "Public Concerts", "Co-Working", "Book Clubs", "Padel & Fitness"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Midnight)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Editorial header banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(22.dp))
                .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(22.dp))
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_companio),
                contentDescription = "Companio lounge",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Midnight.copy(alpha = 0.62f))
                    .padding(18.dp),
                contentAlignment = Alignment.BottomStart
            ) {
                Column {
                    Text(
                        text = "COMPANIO · INDIA LAUNCH",
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneGold
                    )
                    Text(
                        text = "Your Time. Your Value.",
                        style = MaterialTheme.typography.displaySmall,
                        color = WarmWhite
                    )
                }
            }
        }

        // Progress indicator
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Step ${step + 1} of 3 · ${
                        when (step) {
                            0 -> "18+ Age Gate & OTP"
                            1 -> "KYC & Safety Consent"
                            else -> "Languages, Modes & Launch"
                        }
                    }",
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold
                )
                Text(
                    text = "${((step + 1) * 33).coerceAtMost(100)}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MutedSilver
                )
            }
            LinearProgressIndicator(
                progress = { (step + 1) / 3f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = ChampagneGold,
                trackColor = Charcoal
            )
        }

        when (step) {
            0 -> {
                LuxuryCard(highlightGold = true) {
                    Text(
                        text = "Mandatory 18+ Adult Verification",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Companio is strictly for adults 18+ seeking lawful, non-sexual social companionship and curated activities.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Spacer(Modifier.height(14.dp))
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Legal Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = birthYearInput,
                        onValueChange = { if (it.length <= 4) birthYearInput = it.filter(Char::isDigit) },
                        label = { Text("Birth Year (e.g. 1995)") },
                        singleLine = true,
                        isError = birthYearInput.length == 4 && !isAdult,
                        supportingText = {
                            if (birthYearInput.length == 4 && !isAdult) {
                                Text("Underage access blocked: You must be 18 or older to register.", color = CrimsonSos)
                            } else if (birthYearInput.length == 4) {
                                Text("Age confirmed: $calculatedAge years (18+ eligible)", color = VerifiedEmerald)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("birth_year_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = { Text("India Mobile (+91)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = otpCode,
                            onValueChange = { otpCode = it.take(6) },
                            label = { Text("OTP Code") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalButton(
                            onClick = { otpVerified = otpCode.length >= 4 },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (otpVerified) "OTP Verified" else "Verify OTP")
                        }
                    }
                }
            }

            1 -> {
                LuxuryCard(highlightGold = true) {
                    Text(
                        text = "Government ID & Liveness KYC",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Required before booking or hosting. Documents remain masked & encrypted — never shown on public profiles.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Spacer(Modifier.height(12.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Aadhaar Masked", "Passport", "Driving License").forEach { doc ->
                            FilterChip(
                                selected = selectedDocType == doc,
                                onClick = { selectedDocType = doc },
                                label = { Text(doc) }
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = docLastFour,
                        onValueChange = { docLastFour = it.filter(Char::isDigit).take(4) },
                        label = { Text("Last 4 Digits of ID (Masked Storage)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Default.Face, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (selfieSelected) "Liveness Photo Attached" else "Attach Selfie (Photo Picker)")
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { verifyKycNow = !verifyKycNow }
                    ) {
                        Checkbox(checked = verifyKycNow, onCheckedChange = { verifyKycNow = it })
                        Text(
                            text = "Complete KYC verification now (local sandbox; production integrates licensed KYC provider)",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmWhite
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = HairlineBorder)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Location Permission (Optional)", style = MaterialTheme.typography.titleSmall, color = WarmWhite)
                            Text(
                                "Used only to show approximate distance & public venues. Exact home address is never shared.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSilver
                            )
                        }
                        FilledTonalButton(
                            onClick = {
                                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text(if (locationConsent) "Granted" else "Allow")
                        }
                    }
                }
            }

            else -> {
                LuxuryCard(highlightGold = true) {
                    Text(
                        text = "Dual-Mode Profile & Localization",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmWhite
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Switch seamlessly between Guest (Customer) and Host (Provider) anytime from the top bar without logging out.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSilver
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Preferred Language", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        supportedLanguages.forEach { lang ->
                            FilterChip(
                                selected = selectedLanguage == lang,
                                onClick = { selectedLanguage = lang },
                                label = { Text(lang) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text("Select Interests", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableInterests.forEach { item ->
                            val selected = item in selectedInterests
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    selectedInterests = if (selected) selectedInterests - item else selectedInterests + item
                                },
                                label = { Text(item) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CharcoalLight.copy(alpha = 0.5f))
                            .clickable { termsAccepted = !termsAccepted }
                            .padding(10.dp)
                            .testTag("accept_terms_checkbox")
                    ) {
                        Checkbox(checked = termsAccepted, onCheckedChange = { termsAccepted = it })
                        Text(
                            text = "I confirm I am 18+ and accept Companio's Terms, Privacy Policy & strict Non-Dating / Non-Sexual Social Conduct Charter.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarmWhite
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step > 0) {
                OutlinedButton(
                    onClick = { step -= 1 },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                ) {
                    Text("Back")
                }
            }
            Button(
                onClick = {
                    if (step < 2) {
                        if (step == 0 && !isAdult) return@Button
                        step += 1
                    } else {
                        onCompleteOnboarding(
                            fullName,
                            parsedYear,
                            phone,
                            email,
                            selectedLanguage,
                            selectedInterests.toList(),
                            locationConsent,
                            termsAccepted,
                            true,
                            verifyKycNow
                        )
                    }
                },
                enabled = when (step) {
                    0 -> isAdult && fullName.isNotBlank() && otpVerified
                    1 -> docLastFour.length == 4
                    else -> termsAccepted
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChampagneGold, contentColor = Midnight),
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    text = if (step < 2) "Continue" else "Enter Companio",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
