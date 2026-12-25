package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ZikrHistoryEntity
import com.example.data.local.ZikrItemEntity
import com.example.ui.components.formatTimestamp
import com.example.ui.components.triggerZikrHaptic
import com.example.ui.theme.ArabicLargeTextStyle
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.StatusSynced
import com.example.ui.theme.TextOnDark
import kotlinx.coroutines.flow.SharedFlow

@Composable
fun DigitalZikrScreen(
    zikrItems: List<ZikrItemEntity>,
    selectedZikr: ZikrItemEntity?,
    history: List<ZikrHistoryEntity>,
    todayTotal: Int,
    hapticsEnabled: Boolean,
    targetReachedEvents: SharedFlow<String>,
    onSelectZikr: (String) -> Unit,
    onIncrement: () -> Unit,
    onReset: () -> Unit,
    onUpdateTarget: (Int) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onAddCustomZikr: (String, String, String, String, Int) -> Unit,
    onDeleteCustomZikr: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val currentHapticsEnabled by rememberUpdatedState(hapticsEnabled)
    val sectionColors = MasjidTheme.sectionColors
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCustomTargetDialog by remember { mutableStateOf(false) }
    var showAddCustomZikrDialog by remember { mutableStateOf(false) }
    var showHistoryDialog by remember { mutableStateOf(false) }
    var completionBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        targetReachedEvents.collect { msg ->
            completionBanner = msg
            if (currentHapticsEnabled) {
                triggerZikrHaptic(context = context, view = view, isCompletion = true)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
           contentPadding = PaddingValues(
    horizontal = 20.dp,
    vertical = 20.dp
),
verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Digital Tasbeeh",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text(
                            text = "Today's Total: $todayTotal • Lifetime (${selectedZikr?.titleEn ?: ""}): ${selectedZikr?.totalCompletedCount ?: 0}",
                            style = MaterialTheme.typography.bodySmall,
                            color = sectionColors.onSurfaceCardMuted
                        )
                    }
                    IconButton(
                        onClick = { showHistoryDialog = true },
                        modifier = Modifier.testTag("zikr_history_btn")
                    ) {
                        Icon(
                            Icons.Default.History,
                            contentDescription = "Zikr history",
                            tint = sectionColors.amberAccent
                        )
                    }
                }
            }

            if (completionBanner != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = sectionColors.highlightGold.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, sectionColors.highlightGold),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = completionBanner!!,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = sectionColors.onSurfaceCard,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { completionBanner = null }) {
                                Text("OK", color = sectionColors.amberAccent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Zikr Selector Chips + Add Custom
            item {
                val selectedChipBg = if (sectionColors.isDark) sectionColors.sageButton else sectionColors.darkCardBg
                val chipColors = FilterChipDefaults.filterChipColors(
                    containerColor = sectionColors.surfaceCardBg,
                    labelColor = sectionColors.onSurfaceCard,
                    selectedContainerColor = selectedChipBg,
                    selectedLabelColor = TextOnDark,
                    iconColor = sectionColors.amberAccent
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(zikrItems, key = { it.id }) { item ->
                        FilterChip(
                            selected = item.id == selectedZikr?.id,
                            onClick = {
                                completionBanner = null
                                onSelectZikr(item.id)
                            },
                            label = { Text(item.titleEn) },
                            colors = chipColors,
                            modifier = Modifier.testTag("zikr_chip_${item.id}")
                        )
                    }
                    item {
                        FilterChip(
                            selected = false,
                            onClick = { showAddCustomZikrDialog = true },
                            label = { Text("Custom") },
                            leadingIcon = { Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            colors = chipColors,
                            modifier = Modifier.testTag("zikr_add_custom_btn")
                        )
                    }
                }
            }

            if (selectedZikr != null) {
                // Arabic & Meaning Display (#0C3B2E + #FFBA00)
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.darkCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, sectionColors.highlightGold.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = selectedZikr.titleEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionColors.highlightGold
                                )
                                if (selectedZikr.isCustom) {
                                    IconButton(onClick = { onDeleteCustomZikr(selectedZikr.id) }) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete custom Zikr",
                                            tint = TextOnDark
                                        )
                                    }
                                }
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Text(
                                    text = selectedZikr.arabicText,
                                    style = ArabicLargeTextStyle,
                                    textAlign = TextAlign.Center,
                                    color = TextOnDark,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp)
                                )
                            }
                            if (selectedZikr.meaningEn.isNotBlank()) {
                                Text(
                                    text = selectedZikr.meaningEn,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextOnDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (selectedZikr.meaningUr.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = selectedZikr.meaningUr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = sectionColors.onDarkCardMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // Target Presets (33, 100, Custom)
                item {
                    val targetChipColors = FilterChipDefaults.filterChipColors(
                        containerColor = sectionColors.surfaceCardBg,
                        labelColor = sectionColors.onSurfaceCard,
                        selectedContainerColor = sectionColors.sageButton,
                        selectedLabelColor = sectionColors.onSageButton
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Target:",
                            style = MaterialTheme.typography.labelLarge,
                            color = sectionColors.onSurfaceCard
                        )
                        FilterChip(
                            selected = selectedZikr.targetCount == 33,
                            onClick = { onUpdateTarget(33) },
                            label = { Text("33") },
                            colors = targetChipColors,
                            modifier = Modifier.testTag("zikr_target_33")
                        )
                        FilterChip(
                            selected = selectedZikr.targetCount == 100,
                            onClick = { onUpdateTarget(100) },
                            label = { Text("100") },
                            colors = targetChipColors,
                            modifier = Modifier.testTag("zikr_target_100")
                        )
                        FilterChip(
                            selected = selectedZikr.targetCount != 33 && selectedZikr.targetCount != 100,
                            onClick = { showCustomTargetDialog = true },
                            label = {
                                Text(
                                    if (selectedZikr.targetCount != 33 && selectedZikr.targetCount != 100)
                                        "Custom (${selectedZikr.targetCount})"
                                    else "Custom"
                                )
                            },
                            colors = targetChipColors,
                            modifier = Modifier.testTag("zikr_target_custom")
                        )
                    }
                }

                // Large Interactive Tasbeeh Counter Tap Area (#FFFFFF + #6D9773 Ring + #FFBA00 Border)
                item {
                    val progress = (selectedZikr.currentCount.toFloat() / selectedZikr.targetCount.coerceAtLeast(1))
                        .coerceIn(0f, 1f)
                    val animatedProgress by animateFloatAsState(
                        targetValue = progress,
                        animationSpec = tween(220),
                        label = "zikr_progress"
                    )
                    val ringColor = sectionColors.sageButton
                    val trackColor = sectionColors.surfaceCardBorder
                    val interactionSource = remember { MutableInteractionSource() }

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = sectionColors.surfaceCardBg,
                            border = BorderStroke(2.5.dp, sectionColors.highlightGold),
                            shadowElevation = 8.dp,
                            modifier = Modifier
                                .size(250.dp)
                                .clip(CircleShape)
                                .testTag("zikr_tap_counter")
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = ripple(bounded = true)
                                ) {
                                    if (currentHapticsEnabled) {
                                        triggerZikrHaptic(context = context, view = view, isCompletion = false)
                                    }
                                    onIncrement()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                                    drawArc(
                                        color = trackColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                    drawArc(
                                        color = ringColor,
                                        startAngle = -90f,
                                        sweepAngle = 360f * animatedProgress,
                                        useCenter = false,
                                        style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "${selectedZikr.currentCount}",
                                        fontSize = 54.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionColors.onSurfaceCard
                                    )
                                    Text(
                                        text = "/ ${selectedZikr.targetCount}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sectionColors.onSurfaceCardMuted
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "TAP TO COUNT",
                                        style = MaterialTheme.typography.labelSmall,
                                        letterSpacing = 1.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionColors.amberAccent
                                    )
                                }
                            }
                        }
                    }
                }

                // Controls: Reset + Haptics
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, sectionColors.amberAccent),
                            modifier = Modifier.testTag("zikr_reset_btn")
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                tint = sectionColors.amberAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("RESET", color = sectionColors.amberAccent, letterSpacing = 0.8.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Vibration,
                                contentDescription = null,
                                tint = sectionColors.amberAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Haptics",
                                style = MaterialTheme.typography.bodyMedium,
                                color = sectionColors.onSurfaceCard
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = hapticsEnabled,
                                onCheckedChange = { enabled ->
                                    onToggleHaptics(enabled)
                                    if (enabled) {
                                        triggerZikrHaptic(context = context, view = view, isCompletion = false)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = TextOnDark,
                                    checkedTrackColor = sectionColors.sageButton
                                ),
                                modifier = Modifier.testTag("zikr_haptics_switch")
                            )
                        }
                    }
                }
            }
        }
    }

    if (showResetConfirm && selectedZikr != null) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Counter?") },
            text = { Text("Reset current count for ${selectedZikr.titleEn} back to 0? Your lifetime and daily history totals remain saved.") },
            dismissButton = { TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") } },
            confirmButton = {
                Button(onClick = {
                    showResetConfirm = false
                    completionBanner = null
                    onReset()
                }) { Text("Reset") }
            }
        )
    }

    if (showCustomTargetDialog && selectedZikr != null) {
        var targetInput by remember { mutableStateOf(selectedZikr.targetCount.toString()) }
        AlertDialog(
            onDismissRequest = { showCustomTargetDialog = false },
            title = { Text("Set Custom Target") },
            text = {
                OutlinedTextField(
                    value = targetInput,
                    onValueChange = { targetInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Target count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            dismissButton = { TextButton(onClick = { showCustomTargetDialog = false }) { Text("Cancel") } },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = targetInput.toIntOrNull() ?: 33
                        onUpdateTarget(parsed.coerceIn(1, 10000))
                        showCustomTargetDialog = false
                    }
                ) { Text("Apply") }
            }
        )
    }

    if (showAddCustomZikrDialog) {
        var title by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var meaningEn by remember { mutableStateOf("") }
        var meaningUr by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = { showAddCustomZikrDialog = false },
            title = { Text("Add Custom Zikr") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title (e.g., Ya Hayyu Ya Qayyum)") }, singleLine = true)
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text("Arabic Text (optional)") }, singleLine = true)
                    OutlinedTextField(value = meaningEn, onValueChange = { meaningEn = it }, label = { Text("English Meaning") }, singleLine = true)
                    OutlinedTextField(value = meaningUr, onValueChange = { meaningUr = it }, label = { Text("Urdu Meaning (optional)") }, singleLine = true)
                    OutlinedTextField(
                        value = target,
                        onValueChange = { target = it.filter { c -> c.isDigit() } },
                        label = { Text("Target Count") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            dismissButton = { TextButton(onClick = { showAddCustomZikrDialog = false }) { Text("Cancel") } },
            confirmButton = {
                Button(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onAddCustomZikr(title, arabic, meaningEn, meaningUr, target.toIntOrNull() ?: 33)
                        showAddCustomZikrDialog = false
                    }
                ) { Text("Create") }
            }
        )
    }

    if (showHistoryDialog) {
        AlertDialog(
            onDismissRequest = { showHistoryDialog = false },
            title = { Text("Daily Zikr History") },
            text = {
                if (history.isEmpty()) {
                    Text("No Zikr counts recorded yet. Tap the counter to start!")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(history.take(30), key = { it.id }) { entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.zikrTitle, style = MaterialTheme.typography.titleSmall)
                                    Text(formatTimestamp(entry.timestampMillis), style = MaterialTheme.typography.labelSmall)
                                }
                                Text(
                                    text = if (entry.completedTarget > 0) "Target ${entry.completedTarget}!" else "+${entry.countAdded}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (entry.completedTarget > 0) StatusSynced else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showHistoryDialog = false }) { Text("Close") } }
        )
    }
}
