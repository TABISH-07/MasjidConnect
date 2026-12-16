package com.example.ui.components

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.MosqueEntity
import com.example.data.local.PendingTimingUpdateEntity
import com.example.ui.theme.DarkForestBg
import com.example.ui.theme.ForestDark
import com.example.ui.theme.GoldenHighlight
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.PlayfairDisplayFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SagePrimary
import com.example.ui.theme.StatusConflict
import com.example.ui.theme.StatusPending
import com.example.ui.theme.StatusSynced
import com.example.ui.theme.TextOnDark
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun IslamicLatticeBackground(
    modifier: Modifier = Modifier,
    lineColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    alpha: Float = 0.055f
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val tile = 56.dp.toPx()
        val stroke = Stroke(width = 1.dp.toPx())
        val tint = lineColor.copy(alpha = alpha)
        val cols = (size.width / tile).toInt() + 2
        val rows = (size.height / tile).toInt() + 2

        for (r in 0..rows) {
            for (c in 0..cols) {
                val cx = c * tile
                val cy = r * tile
                val half = tile * 0.5f
                val inset = tile * 0.22f

                // Outer diamond lattice
                drawLine(tint, Offset(cx, cy - half), Offset(cx + half, cy), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx + half, cy), Offset(cx, cy + half), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx, cy + half), Offset(cx - half, cy), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx - half, cy), Offset(cx, cy - half), strokeWidth = stroke.width)

                // Inner octagon / 8-point star motif
                drawLine(tint, Offset(cx - inset, cy - inset), Offset(cx + inset, cy - inset), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx + inset, cy - inset), Offset(cx + inset, cy + inset), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx + inset, cy + inset), Offset(cx - inset, cy + inset), strokeWidth = stroke.width)
                drawLine(tint, Offset(cx - inset, cy + inset), Offset(cx - inset, cy - inset), strokeWidth = stroke.width)
            }
        }
    }
}

@Composable
fun MasjidSplashOverlay(
    visible: Boolean
) {
    var animStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animStarted = true }

    val scale by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0.85f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "splash_scale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (animStarted) 1f else 0f,
        animationSpec = tween(durationMillis = 700),
        label = "splash_alpha"
    )

    AnimatedVisibility(
        visible = visible,
        exit = fadeOut(animationSpec = tween(durationMillis = 400))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(ForestDark, DarkForestBg, SagePrimary)
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            IslamicLatticeBackground(
                lineColor = GoldenHighlight,
                alpha = 0.08f
            )
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .padding(32.dp)
                    .scale(scale)
                    .alpha(alpha)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ForestDark,
                    border = BorderStroke(2.dp, GoldenHighlight.copy(alpha = 0.90f)),
                    shadowElevation = 12.dp,
                    modifier = Modifier.size(132.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_masjid_emblem),
                        contentDescription = "MasjidConnect Emblem",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "MasjidConnect",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 34.sp,
                    color = PureWhite
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "KAHUTA ISLAMIC COMPANION",
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 2.sp,
                    color = GoldenHighlight
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Prayer Timings • Duas • Essentials • Zikr • AI Agent",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PureWhite.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun SyncStatusBadge(
    isSynced: Boolean,
    pendingStatus: String? = null,
    modifier: Modifier = Modifier
) {
    val (label, color, icon) = when (pendingStatus) {
        "CONFLICT" -> Triple("Conflict", StatusConflict, Icons.Default.Warning)
        "PENDING_SYNC", "SYNCING", "FAILED" -> Triple("Pending Sync", StatusPending, Icons.Default.CloudQueue)
        else -> if (isSynced) {
            Triple("Synced", StatusSynced, Icons.Default.CloudDone)
        } else {
            Triple("Offline Cache", StatusPending, Icons.Default.CloudOff)
        }
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = color,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color
            )
        }
    }
}

@Composable
fun SheetDragHandle(
    modifier: Modifier = Modifier
) {
    val sectionColors = MasjidTheme.sectionColors
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = sectionColors.dragHandleColor,
            modifier = Modifier
                .width(38.dp)
                .height(4.dp)
        ) {}
    }
}

@Composable
fun PrayerChip(
    label: String,
    time: String,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val sectionColors = MasjidTheme.sectionColors
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) {
            sectionColors.darkCardBg
        } else {
            sectionColors.chipSurface
        },
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (highlighted) sectionColors.highlightGold else sectionColors.amberAccent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = time,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) TextOnDark else sectionColors.onSurfaceCard
            )
        }
    }
}

@Composable
fun ConfirmTimingUpdateDialog(
    mosqueName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val sectionColors = MasjidTheme.sectionColors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = sectionColors.bottomSheetBg,
        title = {
            Text(
                text = stringResource(R.string.confirm_update_title),
                style = MaterialTheme.typography.titleLarge,
                color = sectionColors.onSurfaceCard
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.confirm_update_message),
                    style = MaterialTheme.typography.bodyLarge,
                    color = sectionColors.onSurfaceCard
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Mosque: $mosqueName",
                    style = MaterialTheme.typography.bodyMedium,
                    color = sectionColors.onSurfaceCardMuted
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("dialog_cancel_timing_update")
            ) {
                Text(stringResource(R.string.btn_cancel), color = sectionColors.amberAccent)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = sectionColors.sageButton,
                    contentColor = sectionColors.onSageButton
                ),
                modifier = Modifier.testTag("dialog_confirm_save_timing_update")
            ) {
                Text(
                    text = stringResource(R.string.btn_confirm_save).uppercase(),
                    letterSpacing = 0.8.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    )
}

@Composable
fun ConflictResolutionDialog(
    pending: PendingTimingUpdateEntity,
    onDismiss: () -> Unit,
    onKeepServer: () -> Unit,
    onUseLocal: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Sync Conflict",
                tint = StatusConflict
            )
        },
        title = {
            Text("Sync Conflict Detected", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Cloud timings for ${pending.mosqueName} changed (v${pending.conflictServerVersion ?: "?"}) while your edit was offline. Choose which version to keep:",
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Your Offline Draft", style = MaterialTheme.typography.labelLarge)
                        Text(
                            "Fajr ${pending.fajrTime} • Zuhr ${pending.zuhrTime} • Asr ${pending.asrTime}\nMaghrib ${pending.maghribTime} • Isha ${pending.ishaTime} • Jumuah ${pending.jumuahTime}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = StatusSynced.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Latest Cloud Timings", style = MaterialTheme.typography.labelLarge, color = StatusSynced)
                        Text(
                            "Fajr ${pending.conflictServerFajr ?: "-"} • Zuhr ${pending.conflictServerZuhr ?: "-"} • Asr ${pending.conflictServerAsr ?: "-"}\nMaghrib ${pending.conflictServerMaghrib ?: "-"} • Isha ${pending.conflictServerIsha ?: "-"} • Jumuah ${pending.conflictServerJumuah ?: "-"}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onKeepServer,
                modifier = Modifier.testTag("conflict_keep_server_btn")
            ) {
                Text("Keep Cloud")
            }
        },
        confirmButton = {
            Button(
                onClick = onUseLocal,
                colors = ButtonDefaults.buttonColors(containerColor = StatusConflict),
                modifier = Modifier.testTag("conflict_use_local_btn")
            ) {
                Text("Publish My Draft")
            }
        }
    )
}

fun formatTimestamp(millis: Long): String {
    if (millis <= 0L) return "Not synced yet"
    val fmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return fmt.format(Date(millis))
}

fun MosqueEntity.prayerPairs(): List<Pair<String, String>> = listOf(
    "Fajr" to fajrTime,
    "Zuhr" to zuhrTime,
    "Asr" to asrTime,
    "Maghrib" to maghribTime,
    "Isha" to ishaTime,
    "Jumuah" to jumuahTime
)

fun triggerZikrHaptic(
    context: Context,
    view: View,
    isCompletion: Boolean = false
) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            context.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

        if (vibrator != null && vibrator.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (isCompletion) {
                    VibrationEffect.createWaveform(longArrayOf(0L, 45L, 60L, 75L), -1)
                } else {
                    VibrationEffect.createOneShot(32L, VibrationEffect.DEFAULT_AMPLITUDE)
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (isCompletion) 90L else 32L)
            }
            return
        }
    } catch (_: Throwable) {
        // Fall through to View-based haptic feedback
    }

    val constant = if (isCompletion) {
        HapticFeedbackConstants.LONG_PRESS
    } else {
        HapticFeedbackConstants.KEYBOARD_TAP
    }
    @Suppress("DEPRECATION")
    view.performHapticFeedback(
        constant,
        HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or
            HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
    )
}
