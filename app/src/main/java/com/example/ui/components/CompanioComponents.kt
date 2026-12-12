package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Int): String {
    val formatter = NumberFormat.getIntegerInstance(Locale("en", "IN"))
    return "₹${formatter.format(amount)}"
}

@Composable
fun CompanioTopBar(
    activeMode: String,
    unreadNotifications: Int,
    onSwitchMode: (String) -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenSos: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "COMPANIO",
                    style = MaterialTheme.typography.titleMedium,
                    color = ChampagneGold,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Your Time. Your Value.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ModeSwitchPill(
                    activeMode = activeMode,
                    onSwitchMode = onSwitchMode
                )

                IconButton(
                    onClick = onOpenNotifications,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadNotifications > 0) {
                                Badge(containerColor = ChampagneGold, contentColor = Midnight) {
                                    Text(unreadNotifications.toString())
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                IconButton(
                    onClick = onOpenSos,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CrimsonSos.copy(alpha = 0.16f))
                        .border(1.dp, CrimsonSos.copy(alpha = 0.6f), CircleShape)
                        .testTag("sos_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Shield,
                        contentDescription = "Emergency SOS Center",
                        tint = CrimsonSos
                    )
                }
            }
        }
    }
}

@Composable
fun ModeSwitchPill(
    activeMode: String,
    onSwitchMode: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
            .padding(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val isCustomer = activeMode == "CUSTOMER"
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(if (isCustomer) ChampagneGold else Color.Transparent)
                .clickable { onSwitchMode("CUSTOMER") }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("mode_customer_tab")
        ) {
            Text(
                text = "Guest",
                style = MaterialTheme.typography.labelMedium,
                color = if (isCustomer) Midnight else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(if (!isCustomer) ChampagneGold else Color.Transparent)
                .clickable { onSwitchMode("PROVIDER") }
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("mode_provider_tab")
        ) {
            Text(
                text = "Host",
                style = MaterialTheme.typography.labelMedium,
                color = if (!isCustomer) Midnight else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun LuxuryCard(
    modifier: Modifier = Modifier,
    highlightGold: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val borderColor = if (highlightGold) ChampagneGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline
    val shape = RoundedCornerShape(20.dp)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.surface
                        )
                    )
                )
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun VerifiedIdentityBadge(
    isVerified: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (isVerified) VerifiedEmerald.copy(alpha = 0.16f) else AmberWarning.copy(alpha = 0.16f)
    val fg = if (isVerified) VerifiedEmerald else AmberWarning
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.dp, fg.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.VerifiedUser,
            contentDescription = if (isVerified) "ID Verified" else "Verification Pending",
            tint = fg,
            modifier = Modifier.size(14.dp)
        )
        Text(
            text = if (isVerified) "ID Verified 18+" else "Verify ID",
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun PremiumTierBadge(
    label: String = "Premium Host",
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ChampagneGold.copy(alpha = 0.18f))
            .border(1.dp, ChampagneGold, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Star,
            contentDescription = label,
            tint = ChampagneGold,
            modifier = Modifier.size(13.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ChampagneGold,
            fontWeight = FontWeight.SemiBold
        )
    }
}

fun providerPortraitResId(avatarKey: String): Int? = when (avatarKey) {
    "arjun" -> R.drawable.img_avatar_arjun
    "meera" -> R.drawable.img_avatar_meera
    "kabir" -> R.drawable.img_avatar_kabir
    else -> null
}

@Composable
fun ProviderAvatar(
    avatarKey: String,
    displayName: String,
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    val resId = providerPortraitResId(avatarKey)
    if (resId != null) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = "$displayName portrait",
            contentScale = ContentScale.Crop,
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .clip(CircleShape)
                .background(CharcoalLight)
                .border(1.5.dp, ChampagneGold.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = displayName.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = ChampagneGold
            )
        }
    }
}

@Composable
fun AiPlaceholderNotice(
    noticeText: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ChampagneGold.copy(alpha = 0.1f))
            .border(1.dp, ChampagneGold.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.AutoAwesome,
            contentDescription = "AI Notice",
            tint = ChampagneGold,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = noticeText,
            style = MaterialTheme.typography.bodySmall,
            color = ChampagneGoldBright,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ChampagneGold
                )
            }
        }
    }
}
