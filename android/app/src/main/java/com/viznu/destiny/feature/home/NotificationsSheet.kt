package com.viznu.destiny.feature.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.R
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.ui.theme.DestinyTheme

data class DestinyUpdateFeedItem(
    val title: String,
    val detail: String,
    val badge: String
)

/**
 * Updates & Notifications sheet opened from the notification bell icon on the left of the burger button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsUpdatesSheet(
    activeTrip: Trip?,
    expenses: List<Expense>,
    participants: List<TripParticipant> = emptyList(),
    notificationsEnabled: Boolean,
    onOpenSettingsClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val joinedTravelers = participants
        .filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED && it.role != ParticipantRole.ADMIN && it.userId != activeTrip?.ownerId }
        .sortedByDescending { it.joinedAt }

    val updates = buildList {
        if (activeTrip != null) {
            joinedTravelers.forEach { person ->
                add(
                    DestinyUpdateFeedItem(
                        title = "${person.displayName} joined the journey",
                        detail = "Added to ${activeTrip.name} (${activeTrip.origin} → ${activeTrip.destination})",
                        badge = "JOINED JOURNEY"
                    )
                )
            }
            add(
                DestinyUpdateFeedItem(
                    title = "Active Trip: ${activeTrip.name}",
                    detail = "${activeTrip.origin} → ${activeTrip.destination} (${activeTrip.durationDays} days • ${activeTrip.travelMode.displayName})",
                    badge = "TRIP"
                )
            )
        }
        expenses.take(3).forEach { exp ->
            add(
                DestinyUpdateFeedItem(
                    title = "${exp.title} • ₹${exp.amount.toInt()}",
                    detail = "Paid by ${exp.paidByName} in ${exp.category.displayName}",
                    badge = "EXPENSE"
                )
            )
        }
        if (!notificationsEnabled) {
            add(
                DestinyUpdateFeedItem(
                    title = "Notifications paused",
                    detail = "Turn on notifications in Settings for trip reminders, chat messages, and expense alerts.",
                    badge = "ALERT"
                )
            )
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        NotificationsUpdatesContent(
            updates = updates,
            onOpenSettingsClick = {
                onDismiss()
                onOpenSettingsClick()
            },
            onDismiss = onDismiss
        )
    }
}

@Composable
fun NotificationsUpdatesContent(
    updates: List<DestinyUpdateFeedItem>,
    onOpenSettingsClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = stringResource(R.string.updates_sheet_title),
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        if (updates.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.updates_sheet_empty),
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 23.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            updates.forEach { item ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = item.badge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = item.detail,
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onOpenSettingsClick,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(stringResource(R.string.settings_section_permissions_privacy))
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text(stringResource(R.string.action_cancel))
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(name = "Notifications Sheet Light", showBackground = true)
@Composable
private fun PreviewNotificationsLight() {
    DestinyTheme(darkTheme = false) {
        NotificationsUpdatesContent(
            updates = listOf(
                DestinyUpdateFeedItem("Active Trip: Jaipur Royal Tour", "Delhi -> Jaipur (3 days)", "TRIP"),
                DestinyUpdateFeedItem("Dinner at Chokhi Dhani • ₹1800", "Paid by Vishnu in Food", "EXPENSE")
            ),
            onOpenSettingsClick = {},
            onDismiss = {}
        )
    }
}

@Preview(name = "Notifications Sheet Dark", showBackground = true)
@Composable
private fun PreviewNotificationsDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            NotificationsUpdatesContent(
                updates = emptyList(),
                onOpenSettingsClick = {},
                onDismiss = {}
            )
        }
    }
}
