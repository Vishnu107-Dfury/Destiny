package com.viznu.destiny.feature.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.domain.usecase.CalculateSplitUseCase
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.permissions.DestinyMediaActionRow
import com.viznu.destiny.permissions.DestinyMediaAttachments
import com.viznu.destiny.permissions.PermissionManager
import com.viznu.destiny.permissions.PermissionsViewModel
import com.viznu.destiny.permissions.rememberDestinyPhotoController
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import java.time.LocalDateTime

/**
 * Screen 14: Step-based Add Expense Wizard
 * Follows Rule 7.4:
 * Supports 4 split modes: Equal, Percentage, Exact, Custom Shares.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddExpenseScreen(
    tripId: String,
    members: Map<String, String>, // userId -> displayName
    currentUserId: String = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user",
    onBackClick: () -> Unit,
    onExpenseSaved: (Expense) -> Unit,
    permissionsViewModel: PermissionsViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val permUiState by permissionsViewModel.uiState.collectAsState()
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var paidById by remember { mutableStateOf(currentUserId) }
    var selectedSplitMode by remember { mutableStateOf(SplitMode.EQUAL) }
    var selectedParticipants by remember { mutableStateOf(members.keys.toSet()) }
    var receiptPhotoUri by remember { mutableStateOf<String?>(null) }
    val receiptPhotoController = rememberDestinyPhotoController(storageFolder = "receipts") { savedUri ->
        receiptPhotoUri = savedUri
    }

    var validationError by remember { mutableStateOf<String?>(null) }

    val calculateSplitUseCase = remember { CalculateSplitUseCase() }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val splitResult = remember(amount, paidById, selectedSplitMode, selectedParticipants) {
        if (amount > 0 && selectedParticipants.isNotEmpty()) {
            calculateSplitUseCase(
                totalAmount = amount,
                payerId = paidById,
                splitMode = selectedSplitMode,
                participantIds = selectedParticipants.toList()
            )
        } else null
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = androidx.compose.ui.graphics.Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Add Expense",
                onBackClick = onBackClick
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
            Spacer(modifier = Modifier.height(12.dp))

            // Block 1: Amount & Title
            DestinyCard {
                Column {
                    Text(
                        text = "Amount (INR ₹)",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = InputValidator.sanitizeDecimalInput(it)
                            validationError = null
                        },
                        placeholder = { Text("0.00", fontSize = 28.sp, fontWeight = FontWeight.Bold) },
                        prefix = { Text("₹ ", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            validationError = null
                        },
                        label = { Text("Expense Title (e.g. Group Dinner, Fuel)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 2: Category Chips
            DestinyCard {
                Column {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ExpenseCategory.entries.forEach { category ->
                            val isSelected = category == selectedCategory
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable { selectedCategory = category }
                            ) {
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 3: Paid By Selector
            DestinyCard {
                Column {
                    Text(
                        text = "Paid By",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        members.forEach { (userId, name) ->
                            val isSelected = userId == paidById
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { paidById = userId }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(8.dp)
                                ) {
                                    Text(
                                        text = name.split(" ").firstOrNull() ?: name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 4: Split Mode & Participant Selection
            DestinyCard {
                Column {
                    Text(
                        text = "Split Between",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    TabRow(
                        selectedTabIndex = selectedSplitMode.ordinal,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        SplitMode.entries.forEach { mode ->
                            Tab(
                                selected = mode == selectedSplitMode,
                                onClick = { selectedSplitMode = mode },
                                text = {
                                    Text(
                                        text = mode.displayName,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (mode == selectedSplitMode) FontWeight.Bold else FontWeight.Normal,
                                            fontSize = 11.sp
                                        )
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    members.forEach { (userId, name) ->
                        val isChecked = selectedParticipants.contains(userId)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedParticipants = if (isChecked) {
                                        if (selectedParticipants.size > 1) selectedParticipants - userId else selectedParticipants
                                    } else {
                                        selectedParticipants + userId
                                    }
                                }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        selectedParticipants = if (checked) {
                                            selectedParticipants + userId
                                        } else {
                                            if (selectedParticipants.size > 1) selectedParticipants - userId else selectedParticipants
                                        }
                                    }
                                )
                                Text(
                                    text = name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }

                            if (splitResult != null && isChecked) {
                                val share = splitResult.shares[userId] ?: 0.0
                                Text(
                                    text = "₹ ${share.toInt()}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Receipt Photo (Optional)",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (!receiptPhotoUri.isNullOrBlank()) {
                        AsyncImage(
                            model = receiptPhotoUri,
                            contentDescription = "Receipt preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .clip(RoundedCornerShape(10.dp))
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

            Spacer(modifier = Modifier.height(16.dp))

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Save Action
            DestinyPrimaryButton(
                text = "Save Expense",
                enabled = title.isNotBlank() && amount > 0 && selectedParticipants.isNotEmpty(),
                onClick = {
                    val amtCheck = InputValidator.validateAmount(amountText)
                    val titleCheck = InputValidator.validateTitleOrDescription(title, "Expense title")
                    if (!amtCheck.isValid) {
                        validationError = amtCheck.errorMessage
                        return@DestinyPrimaryButton
                    }
                    if (!titleCheck.isValid) {
                        validationError = titleCheck.errorMessage
                        return@DestinyPrimaryButton
                    }
                    val finalExpense = Expense(
                        id = "exp_${System.currentTimeMillis()}",
                        tripId = tripId,
                        title = title.trim(),
                        amount = amount,
                        category = selectedCategory,
                        paidById = paidById,
                        paidByName = members[paidById] ?: "Traveler",
                        date = LocalDateTime.now(),
                        splitMode = selectedSplitMode,
                        participantIds = selectedParticipants.toList(),
                        shares = splitResult?.shares ?: emptyMap()
                    )
                    if (!receiptPhotoUri.isNullOrBlank()) {
                        DestinyMediaAttachments.setSinglePhoto(context, "expense_${finalExpense.id}", receiptPhotoUri)
                    }
                    onExpenseSaved(finalExpense)
                }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
