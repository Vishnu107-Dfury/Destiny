package com.viznu.destiny.feature.permissions

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.R
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.theme.DestinyTheme

/**
 * Opens legal links in Chrome Custom Tabs, falling back to ACTION_VIEW if Custom Tabs are unavailable.
 */
fun openInChromeCustomTab(context: Context, url: String) {
    val uri = Uri.parse(url)
    runCatching {
        val customTabsIntent = CustomTabsIntent.Builder()
            .setShowTitle(true)
            .build()
        customTabsIntent.launchUrl(context, uri)
    }.onFailure {
        runCatching {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        }
    }
}

/**
 * Section 3.3: Privacy and security step (shown once for new accounts, or editable anytime from Settings).
 */
@Composable
fun PrivacySecurityScreen(
    initialSyncTrips: Boolean = true,
    initialShareLocationDuringJourney: Boolean = false,
    initialAnalyticsOptIn: Boolean = false,
    initialTravelTipsOptIn: Boolean = false,
    showBackButton: Boolean = false,
    onBackClick: () -> Unit = {},
    onAcceptAndContinue: (
        syncTrips: Boolean,
        shareLocationDuringJourney: Boolean,
        analyticsOptIn: Boolean,
        travelTipsOptIn: Boolean
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var syncTrips by remember(initialSyncTrips) { mutableStateOf(initialSyncTrips) }
    var shareLocation by remember(initialShareLocationDuringJourney) { mutableStateOf(initialShareLocationDuringJourney) }
    var analytics by remember(initialAnalyticsOptIn) { mutableStateOf(initialAnalyticsOptIn) }
    var travelTips by remember(initialTravelTipsOptIn) { mutableStateOf(initialTravelTipsOptIn) }
    var showRequiredError by remember { mutableStateOf(false) }

    val stateOn = stringResource(R.string.toggle_on_state)
    val stateOff = stringResource(R.string.toggle_off_state)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (showBackButton) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackClick,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = stringResource(R.string.privacy_title),
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Text(
                text = stringResource(R.string.privacy_summary),
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    PrivacyToggleRow(
                        title = stringResource(R.string.privacy_sync_label),
                        description = stringResource(R.string.privacy_sync_desc),
                        checked = syncTrips,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = {
                            syncTrips = it
                            if (it) showRequiredError = false
                        }
                    )
                    PrivacyToggleRow(
                        title = stringResource(R.string.privacy_share_location_label),
                        description = stringResource(R.string.privacy_share_location_desc),
                        checked = shareLocation,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { shareLocation = it }
                    )
                    PrivacyToggleRow(
                        title = stringResource(R.string.privacy_analytics_label),
                        description = stringResource(R.string.privacy_analytics_desc),
                        checked = analytics,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { analytics = it }
                    )
                    PrivacyToggleRow(
                        title = stringResource(R.string.privacy_tips_label),
                        description = stringResource(R.string.privacy_tips_desc),
                        checked = travelTips,
                        stateOn = stateOn,
                        stateOff = stateOff,
                        onCheckedChange = { travelTips = it }
                    )
                }
            }

            if (showRequiredError && !syncTrips) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.privacy_sync_required_error),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TextButton(
                    onClick = { openInChromeCustomTab(context, "https://destiny-mani.onrender.com/privacy") },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.privacy_policy_link))
                }
                TextButton(
                    onClick = { openInChromeCustomTab(context, "https://destiny-mani.onrender.com/terms") },
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(stringResource(R.string.privacy_terms_link))
                }
            }

            Button(
                onClick = {
                    if (!syncTrips) {
                        showRequiredError = true
                    } else {
                        onAcceptAndContinue(syncTrips, shareLocation, analytics, travelTips)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = stringResource(R.string.privacy_accept_continue),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    stateOn: String,
    stateOff: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = title
                stateDescription = if (checked) stateOn else stateOff
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, lineHeight = 22.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Preview(name = "Privacy Light", showBackground = true)
@Composable
private fun PreviewPrivacySecurityLight() {
    DestinyTheme(darkTheme = false) {
        PrivacySecurityScreen(onAcceptAndContinue = { _, _, _, _ -> })
    }
}

@Preview(name = "Privacy Dark", showBackground = true)
@Composable
private fun PreviewPrivacySecurityDark() {
    DestinyTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            PrivacySecurityScreen(onAcceptAndContinue = { _, _, _, _ -> })
        }
    }
}
