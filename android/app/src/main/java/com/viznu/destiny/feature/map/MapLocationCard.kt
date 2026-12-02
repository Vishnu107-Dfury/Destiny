package com.viznu.destiny.feature.map

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.R
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens

/**
 * Section 5.6: Contextual Map location card handling all 4 states cleanly:
 * 1) Permission granted, GPS on, Map updates on -> subtle live active indicator
 * 2) Permission not granted -> Allow location ("Only while using the app") or Open app settings
 * 3) Permission granted, GPS off -> Turn on location (opens ACTION_LOCATION_SOURCE_SETTINGS)
 * 4) Map updates off in Settings -> Note with button to turn them back on
 */
@Composable
fun MapLocationCard(
    hasLocationPermission: Boolean,
    isGpsEnabled: Boolean,
    mapUpdatesEnabled: Boolean,
    isPermanentlyDenied: Boolean,
    onAllowLocationClick: () -> Unit,
    onOpenAppSettingsClick: () -> Unit,
    onTurnOnGpsClick: () -> Unit,
    onTurnOnMapUpdatesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when {
        hasLocationPermission && isGpsEnabled && mapUpdatesEnabled -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, DestinyThemeTokens.extendedColors.settledGreen.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = DestinyThemeTokens.extendedColors.settledGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.map_card_live_active),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        !hasLocationPermission -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.map_card_perm_needed_title),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Button(
                        onClick = if (isPermanentlyDenied) onOpenAppSettingsClick else onAllowLocationClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = stringResource(
                                if (isPermanentlyDenied) R.string.location_open_app_settings else R.string.map_card_allow_location
                            ),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        !isGpsEnabled -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, DestinyThemeTokens.extendedColors.ratingAmber.copy(alpha = 0.55f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOff,
                            contentDescription = null,
                            tint = DestinyThemeTokens.extendedColors.ratingAmber,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = stringResource(R.string.location_gps_off_title),
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Button(
                        onClick = onTurnOnGpsClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.location_gps_turn_on), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        else -> {
            Surface(
                modifier = modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.map_card_updates_off_title),
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Button(
                        onClick = onTurnOnMapUpdatesClick,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(stringResource(R.string.action_turn_on), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

@Preview(name = "Map Card Permission Needed Light", showBackground = true)
@Composable
private fun PreviewMapCardPermLight() {
    DestinyTheme(darkTheme = false) {
        MapLocationCard(
            hasLocationPermission = false,
            isGpsEnabled = true,
            mapUpdatesEnabled = true,
            isPermanentlyDenied = false,
            onAllowLocationClick = {},
            onOpenAppSettingsClick = {},
            onTurnOnGpsClick = {},
            onTurnOnMapUpdatesClick = {}
        )
    }
}

@Preview(name = "Map Card Updates Off Dark", showBackground = true)
@Composable
private fun PreviewMapCardUpdatesOffDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            MapLocationCard(
                hasLocationPermission = true,
                isGpsEnabled = true,
                mapUpdatesEnabled = false,
                isPermanentlyDenied = false,
                onAllowLocationClick = {},
                onOpenAppSettingsClick = {},
                onTurnOnGpsClick = {},
                onTurnOnMapUpdatesClick = {}
            )
        }
    }
}
