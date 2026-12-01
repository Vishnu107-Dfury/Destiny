package com.viznu.destiny.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.viznu.destiny.data.ai.FinzoChatMessage
import com.viznu.destiny.data.ai.FinzoChatMode
import com.viznu.destiny.data.ai.FinzoChatService
import com.viznu.destiny.data.ai.FinzoUpdateAction
import com.viznu.destiny.domain.model.Trip
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import kotlinx.coroutines.launch

@Composable
fun FinzoChatbotDialog(
    activeTrip: Trip?,
    wallet: Wallet?,
    activeDestination: String? = null,
    interests: List<String> = emptyList(),
    expenses: List<com.viznu.destiny.domain.model.Expense> = emptyList(),
    onSelectDestination: (String) -> Unit = {},
    onApplyUpdate: suspend (FinzoUpdateAction) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(FinzoChatMode.CHAT) }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var pendingDestination by remember { mutableStateOf<String?>(null) }
    var pendingUpdateAction by remember { mutableStateOf<com.viznu.destiny.data.ai.FinzoUpdateAction?>(null) }

    val destLabel = activeDestination?.takeIf { it.isNotBlank() } ?: activeTrip?.destination

    val greetingMessage = FinzoChatMessage(
        isUser = false,
        text = if (!destLabel.isNullOrBlank()) {
            "Hey! I'm FINZO, your flamingo travel guide tuned to $destLabel. Ask me for history, food, shopping, or say a new destination like \"I want to visit Munnar for 5 days\"!"
        } else {
            "Hey! I'm FINZO, your flamingo travel guide powered by Gemini AI. Tell me where in India you want to go (e.g. \"I want to visit Jaipur\") or switch to \"Update Details\"!"
        }
    )

    val messages = remember {
        val saved = FinzoChatService.loadHistory(context)
        mutableStateListOf<FinzoChatMessage>().apply {
            if (saved.isNotEmpty()) addAll(saved) else add(greetingMessage)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.84f),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            FinzoMascot(size = 34.dp, mood = FinzoMood.EXCITED)
                        }
                        Column {
                            Text(
                                text = "FINZO AI",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Chat, Doubts & Live Updates",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row {
                        IconButton(onClick = {
                            FinzoChatService.clearHistory(context)
                            messages.clear()
                            messages.add(greetingMessage)
                        }) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = "Clear chat history",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Close",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Mode Switcher: Ask & Chat vs Update Details
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    FinzoChatMode.entries.forEach { entry ->
                        val selected = entry == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f) else Color.Transparent
                                )
                                .border(
                                    1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else Color.Transparent,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { mode = entry }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Messages List
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(messages) { msg ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (msg.isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                    .border(
                                        1.dp,
                                        if (msg.isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 18.sp),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                // Destination confirmation pill when AI detects a travel destination
                if (pendingDestination != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .clickable {
                                val target = pendingDestination!!
                                pendingDestination = null
                                onSelectDestination(target)
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Activate personalization for $pendingDestination →",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                if (pendingUpdateAction != null) {
                    val action = pendingUpdateAction!!
                    val summary = when (action) {
                        is com.viznu.destiny.data.ai.FinzoUpdateAction.AddExpense ->
                            "Confirm expense: ${action.title} (₹${action.amount.toInt()})?"
                        is com.viznu.destiny.data.ai.FinzoUpdateAction.UpdateTrip ->
                            "Confirm trip update?"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF065F46).copy(alpha = 0.25f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(summary, style = MaterialTheme.typography.labelMedium, color = Color(0xFFECFDF5), modifier = Modifier.weight(1f))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Confirm",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.clickable {
                                    scope.launch { onApplyUpdate(action) }
                                    pendingUpdateAction = null
                                    messages.add(FinzoChatMessage(isUser = false, text = "Confirmed and saved!"))
                                }
                            )
                            Text(
                                text = "Cancel",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.clickable {
                                    pendingUpdateAction = null
                                    messages.add(FinzoChatMessage(isUser = false, text = "Cancelled—no changes were saved."))
                                }
                            )
                        }
                    }
                }

                // Quick "Surprise Me" Hidden Gem & Food Pill in Chat Mode
                if (mode == FinzoChatMode.CHAT) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceContainerLow)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = {
                                if (!isSending) {
                                    val targetPlace = destLabel?.takeIf { it.isNotBlank() } ?: "India"
                                    val prompt = "Surprise me with a unique hidden place or local food in $targetPlace"
                                    messages.add(FinzoChatMessage(isUser = true, text = prompt))
                                    FinzoChatService.saveHistory(context, messages.toList())
                                    scope.launch {
                                        isSending = true
                                        val reply = FinzoChatService.sendMessage(
                                            context = context,
                                            mode = mode,
                                            history = messages.toList(),
                                            userInput = prompt,
                                            activeTrip = activeTrip,
                                            wallet = wallet,
                                            activeDestination = activeDestination,
                                            interests = interests,
                                            expenses = expenses
                                        )
                                        if (reply.suggestedDestination != null) {
                                            pendingDestination = reply.suggestedDestination
                                        }
                                        messages.add(FinzoChatMessage(isUser = false, text = reply.message))
                                        FinzoChatService.saveHistory(context, messages.toList())
                                        isSending = false
                                    }
                                }
                            },
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "✨ Surprise Me: Hidden Place / Food${if (!destLabel.isNullOrBlank()) " in $destLabel" else ""}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Input Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (mode == FinzoChatMode.UPDATE) {
                                    "e.g., Update budget to 30000"
                                } else {
                                    "Ask FINZO anything..."
                                },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedTextColor = MaterialTheme.colorScheme.onBackground,
                            unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
                            focusedContainerColor = MaterialTheme.colorScheme.background,
                            unfocusedContainerColor = MaterialTheme.colorScheme.background
                        )
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    IconButton(
                        enabled = !isSending && inputText.isNotBlank(),
                        onClick = {
                            val prompt = inputText.trim()
                            inputText = ""
                            messages.add(FinzoChatMessage(isUser = true, text = prompt))
                            FinzoChatService.saveHistory(context, messages.toList())
                            scope.launch {
                                isSending = true
                                val reply = FinzoChatService.sendMessage(
                                    context = context,
                                    mode = mode,
                                    history = messages.toList(),
                                    userInput = prompt,
                                    activeTrip = activeTrip,
                                    wallet = wallet,
                                    activeDestination = activeDestination,
                                    interests = interests,
                                    expenses = expenses
                                )
                                if (reply.suggestedDestination != null) {
                                    pendingDestination = reply.suggestedDestination
                                }
                                if (reply.action != null) {
                                    pendingUpdateAction = reply.action
                                }
                                messages.add(FinzoChatMessage(isUser = false, text = reply.message))
                                FinzoChatService.saveHistory(context, messages.toList())
                                isSending = false
                            }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color(0xFF0A0012),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
