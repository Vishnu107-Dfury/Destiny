package com.viznu.destiny.feature.trips

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.domain.model.BudgetTierEstimate
import com.viznu.destiny.domain.model.ThreeTierBudgetResult
import com.viznu.destiny.domain.model.ValidatedPlace
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.TierBudgetCard
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinySpacing
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import kotlinx.coroutines.delay

@Composable
fun StepProgressHeader(
    currentStep: Int,
    totalSteps: Int,
    stepTitle: String
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Step $currentStep of $totalSteps",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stepTitle,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        LinearProgressIndicator(
            progress = { (currentStep.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
        )
    }
}

@Composable
fun ValidatedPlaceInputField(
    label: String,
    query: String,
    onQueryChange: (String) -> Unit,
    selectedPlace: ValidatedPlace?,
    onPlaceSelected: (ValidatedPlace) -> Unit,
    errorMessage: String? = null
) {
    var suggestions by remember { mutableStateOf<List<ValidatedPlace>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(query) {
        val trimmed = query.trim()
        if (trimmed.length >= 2 &&
            selectedPlace?.shortName != trimmed &&
            selectedPlace?.destinationLabel() != trimmed &&
            selectedPlace?.displayName != trimmed
        ) {
            delay(350)
            isSearching = true
            suggestions = PlaceGeocodingService.searchPlaces(trimmed)
            isSearching = false
        } else {
            suggestions = emptyList()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text(label) },
            singleLine = true,
            isError = errorMessage != null,
            trailingIcon = {
                when {
                    isSearching -> CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    selectedPlace != null -> Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = "Verified location",
                        tint = DestinyThemeTokens.extendedColors.settledGreen
                    )
                    else -> Icon(
                        Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(DestinyRadii.Small)
        )

        if (selectedPlace != null) {
            Text(
                text = "Verified: ${selectedPlace.shortName}${if (selectedPlace.state.isNotBlank()) ", ${selectedPlace.state}" else ""}${if (selectedPlace.country.isNotBlank()) " (${selectedPlace.country})" else ""}",
                style = MaterialTheme.typography.labelSmall,
                color = DestinyThemeTokens.extendedColors.settledGreen
            )
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        if (suggestions.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(DestinyRadii.Card),
                color = MaterialTheme.colorScheme.surfaceContainer,
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    suggestions.forEach { place ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    PlaceGeocodingService.cachePlace(place)
                                    onPlaceSelected(place)
                                    suggestions = emptyList()
                                }
                                .padding(horizontal = DestinySpacing.md, vertical = DestinySpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)
                        ) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Column {
                                Text(place.shortName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.onSurface)
                                Text(place.displayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ThreeTierBudgetSection(
    budgetResult: ThreeTierBudgetResult,
    selectedTierName: String,
    onSelectTier: (BudgetTierEstimate) -> Unit,
    customAccom: String,
    onCustomAccomChange: (String) -> Unit,
    customFood: String,
    onCustomFoodChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
        Text(
            text = "Estimated Trip Budget (Per Person First)",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Per-person estimate shown first (~${budgetResult.distanceKm.toInt()} km). Group budget updates automatically as members join via your invite link and invest their share.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TierBudgetCard(
            tier = budgetResult.minimum,
            subtitle = "Essential & economical",
            isRecommended = false,
            isSelected = selectedTierName == budgetResult.minimum.tierName,
            onClick = { onSelectTier(budgetResult.minimum) }
        )
        TierBudgetCard(
            tier = budgetResult.recommended,
            subtitle = "Balanced comfort & experiences",
            isRecommended = true,
            isSelected = selectedTierName == budgetResult.recommended.tierName,
            onClick = { onSelectTier(budgetResult.recommended) }
        )
        TierBudgetCard(
            tier = budgetResult.premium,
            subtitle = "Upgraded stays & extra activities",
            isRecommended = false,
            isSelected = selectedTierName == budgetResult.premium.tierName,
            onClick = { onSelectTier(budgetResult.premium) }
        )

        DestinyCard(backgroundColor = MaterialTheme.colorScheme.surfaceContainer) {
            Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.xs)) {
                Text("FINZO Budget Insight", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(budgetResult.aiExplanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
            OutlinedTextField(
                value = customAccom,
                onValueChange = { onCustomAccomChange(InputValidator.sanitizeDecimalInput(it)) },
                label = { Text("Stay / night (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(DestinyRadii.Small)
            )
            OutlinedTextField(
                value = customFood,
                onValueChange = { onCustomFoodChange(InputValidator.sanitizeDecimalInput(it)) },
                label = { Text("Food / day (₹)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(DestinyRadii.Small)
            )
        }
    }
}

@Composable
fun ReturnJourneyPromptSection(
    wantsReturn: Boolean,
    onWantsReturnChange: (Boolean) -> Unit,
    returnTime: String,
    onReturnTimeChange: (String) -> Unit
) {
    DestinyCard {
        Column(verticalArrangement = Arrangement.spacedBy(DestinySpacing.md)) {
            Text(
                text = "Would you like to plan your return journey too?",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(DestinySpacing.sm)) {
                FilterChip(
                    selected = wantsReturn,
                    onClick = { onWantsReturnChange(true) },
                    label = { Text("Yes, plan return") },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = !wantsReturn,
                    onClick = { onWantsReturnChange(false) },
                    label = { Text("Not now") },
                    modifier = Modifier.weight(1f)
                )
            }
            if (wantsReturn) {
                OutlinedTextField(
                    value = returnTime,
                    onValueChange = onReturnTimeChange,
                    label = { Text("Preferred Return Time (e.g. 05:00 PM)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(DestinyRadii.Small)
                )
            }
        }
    }
}
