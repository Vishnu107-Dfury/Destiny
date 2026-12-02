package com.viznu.destiny.feature.trips

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import com.viznu.destiny.R
import com.viznu.destiny.domain.model.GroupInvitation
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.QrCodeGenerator

/**
 * Part 4: Group Invitation (QR + Link + WhatsApp/Email/Copy) & Admin Control
 */
@Composable
fun InviteMembersScreen(
    tripName: String,
    inviteCode: String,
    invitation: GroupInvitation? = null,
    participants: List<TripParticipant> = emptyList(),
    isAdmin: Boolean = true,
    onRotateInvitation: () -> Unit = {},
    onRevokeInvitation: () -> Unit = {},
    onToggleJoinEnabled: (Boolean) -> Unit = {},
    onApproveParticipant: (String) -> Unit = {},
    onRejectParticipant: (String) -> Unit = {},
    onRemoveParticipant: (String) -> Unit = {},
    onBlockParticipant: (String) -> Unit = {},
    onAddPerson: (String, Double) -> Unit = { _, _ -> },
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var showAddPersonDialog by remember { mutableStateOf(false) }
    var newPersonName by remember { mutableStateOf("") }
    var newPersonBudget by remember { mutableStateOf("") }
    var addPersonError by remember { mutableStateOf<String?>(null) }
    val activeCode = invitation?.inviteCode?.ifBlank { inviteCode } ?: inviteCode
    val inviteLink = invitation?.inviteLink?.ifBlank { "https://destiny.app/join/$activeCode" }
        ?: "https://destiny.app/join/$activeCode"
    val isRevoked = invitation?.isRevoked ?: false
    val joinEnabled = invitation?.joinEnabled ?: true

    val shareText = "Join my group trip '$tripName' on DESTINY! Enter how much you can afford & your trip suggestion using Code: $activeCode • Link: $inviteLink"
    val qrBitmap = remember(inviteLink, isRevoked) {
        if (!isRevoked) QrCodeGenerator.generateQrBitmap(inviteLink, 512) else null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Group Invite & Admin",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Invite Friends to $tripName",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Participants join directly via link or QR code—no manual count needed.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // QR Code Card
            DestinyCard {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = "Trip Invitation QR Code",
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Invitation Revoked", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("INVITATION CODE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = activeCode.ifBlank { "Generating..." },
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.primary
                            )
                            IconButton(onClick = { clipboardManager.setText(AnnotatedString(inviteLink)) }) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy Link", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(inviteLink, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Share buttons (Share sheet, WhatsApp, Email)
            DestinyPrimaryButton(
                text = "Share Invitation Link",
                leadingIcon = Icons.Default.Share,
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching { context.startActivity(Intent.createChooser(intent, "Share Trip Invite")) }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        val waIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/?text=${Uri.encode(shareText)}"))
                        runCatching { context.startActivity(waIntent) }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("WhatsApp")
                }
                OutlinedButton(
                    onClick = {
                        val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:")
                            putExtra(Intent.EXTRA_SUBJECT, "Join my DESTINY trip: $tripName")
                            putExtra(Intent.EXTRA_TEXT, shareText)
                        }
                        runCatching { context.startActivity(emailIntent) }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Email")
                }
            }

            // Admin Controls
            if (isAdmin) {
                Spacer(modifier = Modifier.height(18.dp))
                DestinyCard {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Group Admin Controls", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Allow New Participants", style = MaterialTheme.typography.bodyMedium)
                                Text("Turn off when your group is complete.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Switch(checked = joinEnabled && !isRevoked, onCheckedChange = onToggleJoinEnabled)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onRotateInvitation,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("New Link")
                            }
                            Button(
                                onClick = onRevokeInvitation,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF991B1B))
                            ) {
                                Text("Revoke Link", color = Color.White)
                            }
                        }
                    }
                }
            }

            // Group Member List
            Spacer(modifier = Modifier.height(18.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Participants (${participants.size})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                )
                if (isAdmin) {
                    OutlinedButton(
                        onClick = { showAddPersonDialog = true },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.invite_add_person))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            participants.forEach { p ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFF2E1065)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(p.displayName.take(1).uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            }
                            Column {
                                Text(
                                    text = p.displayName + if (p.role == ParticipantRole.ADMIN) " (Admin)" else "",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = if (p.isBlocked) "Blocked" else p.joinStatus.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        p.isBlocked -> MaterialTheme.colorScheme.error
                                        p.joinStatus == JoinStatus.APPROVED -> MaterialTheme.colorScheme.primary
                                        p.joinStatus == JoinStatus.PENDING -> Color(0xFFFBBF24)
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                                if (p.personalInvestment > 0.0) {
                                    Text(
                                        text = "Invested: ₹${p.personalInvestment.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF6DD58C)
                                    )
                                }
                                if (p.suggestion.isNotBlank()) {
                                    Text(
                                        text = "Suggestion: ${p.suggestion}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        if (isAdmin && p.role != ParticipantRole.ADMIN) {
                            Row {
                                if (p.joinStatus == JoinStatus.PENDING) {
                                    IconButton(onClick = { onApproveParticipant(p.userId) }) {
                                        Icon(Icons.Default.Check, contentDescription = "Approve", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = { onRejectParticipant(p.userId) }) {
                                        Icon(Icons.Default.Close, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                                IconButton(onClick = { onRemoveParticipant(p.userId) }) {
                                    Icon(Icons.Default.PersonRemove, contentDescription = "Remove", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (!p.isBlocked) {
                                    IconButton(onClick = { onBlockParticipant(p.userId) }) {
                                        Icon(Icons.Default.Block, contentDescription = "Block", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }

    if (showAddPersonDialog) {
        AlertDialog(
            onDismissRequest = {
                showAddPersonDialog = false
                addPersonError = null
            },
            title = { Text(stringResource(R.string.invite_add_person_title), fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newPersonName,
                        onValueChange = { newPersonName = it; addPersonError = null },
                        label = { Text("Person's Name") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPersonBudget,
                        onValueChange = { raw ->
                            if (raw.all { it.isDigit() || it == '.' }) newPersonBudget = raw
                        },
                        label = { Text("Contribution ₹ (Optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (addPersonError != null) {
                        Text(addPersonError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val cleanName = newPersonName.trim()
                        if (cleanName.length < 2) {
                            addPersonError = "Please enter at least 2 characters."
                            return@TextButton
                        }
                        val amt = newPersonBudget.trim().toDoubleOrNull() ?: 0.0
                        onAddPerson(cleanName, amt)
                        newPersonName = ""
                        newPersonBudget = ""
                        addPersonError = null
                        showAddPersonDialog = false
                    }
                ) {
                    Text(stringResource(R.string.invite_add_person), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showAddPersonDialog = false
                        addPersonError = null
                    }
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
