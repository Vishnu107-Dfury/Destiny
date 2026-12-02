package com.viznu.destiny.feature.wallet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyTopAppBar
import java.time.format.DateTimeFormatter

/**
 * Screen 16: Expense Detail & Audit Screen
 */
@Composable
fun ExpenseDetailScreen(
    expense: Expense,
    memberNames: Map<String, String>, // userId -> displayName
    onDeleteExpense: (String) -> Unit,
    onBackClick: () -> Unit,
    permissionsViewModel: PermissionsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permUiState by permissionsViewModel.uiState.collectAsState()
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var receiptUri by remember(expense.id) {
        mutableStateOf(DestinyMediaAttachments.getSinglePhoto(context, "expense_${expense.id}"))
    }
    val receiptPhotoController = rememberDestinyPhotoController(storageFolder = "receipts") { savedUri ->
        DestinyMediaAttachments.setSinglePhoto(context, "expense_${expense.id}", savedUri)
        receiptUri = savedUri
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Expense Details",
                onBackClick = onBackClick,
                actions = {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Expense",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Hero Amount Card
            DestinyCard(
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = expense.category.displayName.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${expense.currency} ${expense.amount.toInt()}",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = expense.title,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Metadata Card
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DetailRow("Paid By", expense.paidByName)
                    DetailRow("Date", expense.date.format(DateTimeFormatter.ofPattern("MMMM dd, yyyy • hh:mm a")))
                    DetailRow("Split Mode", expense.splitMode.displayName)
                    DetailRow("Participants", "${expense.participantIds.size} Members")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Split Breakdown
            Text(
                text = "Split Breakdown",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    expense.participantIds.forEach { memberId ->
                        val name = memberNames[memberId] ?: "Member ${memberId.take(4)}"
                        val share = expense.shares[memberId] ?: (expense.amount / expense.participantIds.size)
                        val isPayer = memberId == expense.paidById

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                if (isPayer) {
                                    Text(
                                        text = "Paid the full bill",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            Text(
                                text = "Owes ${expense.currency} ${share.toInt()}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = if (isPayer) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.error
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Receipt Photo",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    if (!receiptUri.isNullOrBlank()) {
                        AsyncImage(
                            model = receiptUri,
                            contentDescription = "Receipt photo for ${expense.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                    DestinyMediaActionRow(
                        cameraPhotosEnabled = permUiState.preferences.cameraPhotosEnabled,
                        photoAccessRevokedInPhone = receiptPhotoController.isPhotoAccessRevoked(),
                        onTakePhotoClick = { receiptPhotoController.requestTakePhoto() },
                        onChoosePhotoClick = { receiptPhotoController.requestChooseGallery() },
                        onEnableInAppSettings = { permissionsViewModel.setCameraPhotosEnabled(true) },
                        onOpenPhoneSettings = { PermissionManager.openAppDetailsSettings(context) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Expense?") },
            text = { Text("This will remove the expense from the trip ledger and update all member balances.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteExpense(expense.id)
                        showDeleteConfirm = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}
