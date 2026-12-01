package com.viznu.destiny.feature.trips

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.viznu.destiny.data.auth.AuthService
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.ui.components.DestinyTopAppBar
import kotlinx.coroutines.launch

/**
 * Join the DESTINY Trip via Invitation Code / Link, capturing personal trip budget & suggestion.
 */
@Composable
fun JoinTripScreen(
    initialCode: String = "",
    onJoinSubmit: suspend (code: String, displayName: String, personalInvestment: Double, suggestion: String) -> Result<Unit>,
    onJoinedSuccess: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val defaultName = AuthService.currentUser?.displayName?.takeIf { it.isNotBlank() } ?: ""

    var inviteCode by remember { mutableStateOf(initialCode) }
    var displayName by remember { mutableStateOf(defaultName) }
    var affordAmountText by remember { mutableStateOf("") }
    var suggestionText by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var isJoining by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Join Group Trip",
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Join the DESTINY Trip",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Enter the invitation code, your name, how much you can afford for this trip, and any trip suggestion.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = inviteCode,
                onValueChange = { inviteCode = it.uppercase(); errorText = null },
                label = { Text("Invitation Code (e.g. DST-AB12CD)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it; errorText = null },
                label = { Text("Your Display Name") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = affordAmountText,
                onValueChange = { raw ->
                    if (raw.all { it.isDigit() || it == '.' }) {
                        affordAmountText = raw
                        errorText = null
                    }
                },
                label = { Text("How much can you afford for the trip? (₹)") },
                placeholder = { Text("e.g. 5000") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = suggestionText,
                onValueChange = { suggestionText = it; errorText = null },
                label = { Text("Your Suggestion for the Trip") },
                placeholder = { Text("Food spots, places to visit, stay or timing ideas...") },
                minLines = 2,
                maxLines = 4,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            )

            if (errorText != null) {
                Text(errorText!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    if (isJoining) return@Button
                    val nameCheck = InputValidator.validatePersonName(displayName)
                    if (inviteCode.trim().length < 4) {
                        errorText = "Please enter a valid invitation code."
                        return@Button
                    }
                    if (!nameCheck.isValid) {
                        errorText = nameCheck.errorMessage
                        return@Button
                    }
                    val parsedAfford = affordAmountText.trim().toDoubleOrNull()
                    if (parsedAfford == null || parsedAfford <= 0.0) {
                        errorText = "Please enter how much you can afford for this trip (greater than ₹0)."
                        return@Button
                    }
                    scope.launch {
                        isJoining = true
                        val res = onJoinSubmit(
                            inviteCode.trim(),
                            displayName.trim(),
                            parsedAfford,
                            suggestionText.trim()
                        )
                        isJoining = false
                        if (res.isSuccess) {
                            onJoinedSuccess()
                        } else {
                            errorText = res.exceptionOrNull()?.message ?: "Unable to join trip."
                        }
                    }
                },
                enabled = !isJoining,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(if (isJoining) "Joining Trip..." else "Confirm & Join Trip", fontWeight = FontWeight.Bold)
            }
        }
    }
}
