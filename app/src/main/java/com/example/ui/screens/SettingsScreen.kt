package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.ui.components.triggerZikrHaptic
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.TextOnDark

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    onSetDarkMode: (String) -> Unit,
    onSetLanguage: (String) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val sectionColors = MasjidTheme.sectionColors
    val selectedChipBg = if (sectionColors.isDark) sectionColors.sageButton else sectionColors.darkCardBg

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Settings & Preferences",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = sectionColors.onSurfaceCard
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "Appearance",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("SYSTEM" to "System", "LIGHT" to "Light", "DARK" to "Dark").forEach { (key, label) ->
                                FilterChip(
                                    selected = preferences.darkMode == key,
                                    onClick = { onSetDarkMode(key) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = sectionColors.chipSurface,
                                        labelColor = sectionColors.onSurfaceCard,
                                        selectedContainerColor = selectedChipBg,
                                        selectedLabelColor = TextOnDark
                                    ),
                                    modifier = Modifier.testTag("settings_theme_${key.lowercase()}")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Content Language",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("BOTH" to "EN + Urdu", "EN" to "English", "UR" to "Urdu").forEach { (key, label) ->
                                FilterChip(
                                    selected = preferences.contentLanguage == key,
                                    onClick = { onSetLanguage(key) },
                                    label = { Text(label) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = sectionColors.chipSurface,
                                        labelColor = sectionColors.onSurfaceCard,
                                        selectedContainerColor = selectedChipBg,
                                        selectedLabelColor = TextOnDark
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Digital Zikr Haptics",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = sectionColors.onSurfaceCard
                                )
                                Text(
                                    "Vibrate gently on each Tasbeeh tap",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sectionColors.onSurfaceCardMuted
                                )
                            }
                            Switch(
                                checked = preferences.hapticsEnabled,
                                onCheckedChange = { enabled ->
                                    onSetHaptics(enabled)
                                    if (enabled) {
                                        triggerZikrHaptic(context = context, view = view, isCompletion = false)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextOnDark,
                                    checkedTrackColor = sectionColors.sageButton
                                ),
                                modifier = Modifier.testTag("settings_haptics_switch")
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "About MasjidConnect",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text("Target City: Kahuta, Pakistan", style = MaterialTheme.typography.bodyMedium, color = sectionColors.amberAccent)
                        Text("Developer: Musaib Ahmed (242201022)", style = MaterialTheme.typography.bodySmall, color = sectionColors.onSurfaceCardMuted)
                        Text("Class: CS-5A • Mobile App Development", style = MaterialTheme.typography.bodySmall, color = sectionColors.onSurfaceCardMuted)
                        Text("Instructor: Sir Uzair", style = MaterialTheme.typography.bodySmall, color = sectionColors.onSurfaceCardMuted)
                    }
                }
            }
        }
    }
}
