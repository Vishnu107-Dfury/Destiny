package com.viznu.destiny.feature.onboarding

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.viznu.destiny.ui.components.DestinyBirdLogo
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinySignatureWordmark
import com.viznu.destiny.ui.theme.DestinyRadii
import com.viznu.destiny.ui.theme.DestinySpacing

private data class IndiaLanguageOption(
    val code: String,
    val nativeLabel: String,
    val englishLabel: String,
    val greetingSample: String
)

private val INDIA_LANGUAGE_OPTIONS = listOf(
    IndiaLanguageOption("English", "English", "English", "Explore Beyond"),
    IndiaLanguageOption("हिन्दी", "हिन्दी", "Hindi", "सुस्वागतम्"),
    IndiaLanguageOption("தமிழ்", "தமிழ்", "Tamil", "வணக்கம்"),
    IndiaLanguageOption("తెలుగు", "తెలుగు", "Telugu", "స్వాగతం"),
    IndiaLanguageOption("ಕನ್ನಡ", "ಕನ್ನಡ", "Kannada", "ಸುಸ್ವಾಗತ"),
    IndiaLanguageOption("മലയാളം", "മലയാളം", "Malayalam", "സ്വാഗതം"),
    IndiaLanguageOption("বাংলা", "বাংলা", "Bengali", "সুস্বাগতম"),
    IndiaLanguageOption("मराठी", "मराठी", "Marathi", "सुस्वागतम्"),
    IndiaLanguageOption("ગુજરાતી", "ગુજરાતી", "Gujarati", "સુસ્વાગતમ્"),
    IndiaLanguageOption("ਪੰਜਾਬੀ", "ਪੰਜਾਬੀ", "Punjabi", "ਜੀ ਆਇਆਂ ਨੂੰ")
)

@Composable
fun LanguageSelectionScreen(
    onLanguageConfirmed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("destiny_prefs", Context.MODE_PRIVATE) }
    var selected by remember {
        mutableStateOf(prefs.getString("selected_india_language", "English") ?: "English")
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = DestinySpacing.lg, vertical = DestinySpacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(DestinySpacing.md))
            DestinyBirdLogo(size = 64.dp)
            Spacer(modifier = Modifier.height(DestinySpacing.sm))
            DestinySignatureWordmark()
            Spacer(modifier = Modifier.height(DestinySpacing.md))

            Text(
                text = "Choose Your Language",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select your preferred Indian language for greetings & quotes.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(DestinySpacing.lg))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = DestinySpacing.md),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(INDIA_LANGUAGE_OPTIONS) { option ->
                    val isSelected = selected == option.code
                    Surface(
                        onClick = { selected = option.code },
                        shape = RoundedCornerShape(DestinyRadii.Card),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = option.nativeLabel,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${option.englishLabel} • ${option.greetingSample}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            DestinyPrimaryButton(
                text = "Continue",
                onClick = {
                    prefs.edit()
                        .putString("selected_india_language", selected)
                        .putBoolean("has_selected_language", true)
                        .apply()
                    onLanguageConfirmed()
                }
            )
            Spacer(modifier = Modifier.height(DestinySpacing.sm))
        }
    }
}
