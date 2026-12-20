package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.MosqueEntity
import com.example.ui.components.PrayerChip
import com.example.ui.components.SheetDragHandle
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.components.prayerPairs
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.TextOnDark

@Composable
fun MosquesListScreen(
    mosques: List<MosqueEntity>,
    searchQuery: String,
    selectedHomeMosqueId: String,
    isRefreshing: Boolean,
    syncBannerMessage: String?,
    lastCloudSyncMillis: Long,
    onSearchQueryChange: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onMosqueClick: (String) -> Unit,
    onSetHomeMosque: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionColors = MasjidTheme.sectionColors
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kahuta Mosques",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text(
                            text = "Last Cloud Sync: ${formatTimestamp(lastCloudSyncMillis)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = sectionColors.onSurfaceCardMuted
                        )
                    }
                    IconButton(
                        onClick = onRefreshClick,
                        enabled = !isRefreshing,
                        modifier = Modifier.testTag("mosques_sync_refresh_btn")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = sectionColors.sageButton
                            )
                        } else {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Sync mosque timings",
                                tint = sectionColors.amberAccent
                            )
                        }
                    }
                }
            }

            if (!syncBannerMessage.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = sectionColors.surfaceCardBg,
                        border = BorderStroke(1.dp, sectionColors.sageButton.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = syncBannerMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = sectionColors.onSurfaceCard,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search mosque by name or Kahuta area...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = sectionColors.amberAccent) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = sectionColors.surfaceCardBg,
                        unfocusedContainerColor = sectionColors.surfaceCardBg,
                        focusedBorderColor = sectionColors.sageButton,
                        unfocusedBorderColor = sectionColors.surfaceCardBorder
                    ),
                    modifier = Modifier
    .fillMaxWidth()
    .padding(vertical = 4.dp)
    .testTag("mosques_search_input")
                )
            }

            if (mosques.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = sectionColors.surfaceCardBg,
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Mosque,
                                contentDescription = null,
                                tint = sectionColors.amberAccent,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "No matching mosques found in Kahuta.",
                                style = MaterialTheme.typography.titleMedium,
                                color = sectionColors.onSurfaceCard
                            )
                        }
                    }
                }
            } else {
                items(mosques, key = { it.id }) { mosque ->
                    val isHome = mosque.id == selectedHomeMosqueId
                    Card(
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(
        containerColor = sectionColors.surfaceCardBg
    ),
    elevation = CardDefaults.cardElevation(
        defaultElevation = 4.dp
    ),
                        border = BorderStroke(
                            width = if (isHome) 1.8.dp else 1.dp,
                            color = if (isHome) sectionColors.highlightGold else sectionColors.surfaceCardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("mosque_card_${mosque.id}")
                            .clickable { onMosqueClick(mosque.id) }
                    ) {
                        Column(
    modifier = Modifier.padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(4.dp)
) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
    text = mosque.name,
    style = MaterialTheme.typography.titleLarge,
    fontWeight = FontWeight.Bold,
    color = sectionColors.onSurfaceCard
)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = sectionColors.amberAccent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
    text = "${mosque.area} • ${mosque.address}",
    style = MaterialTheme.typography.bodyMedium,
    color = sectionColors.onSurfaceCardMuted,
    lineHeight = 20.sp
)
                                    }
                                }
                                IconButton(
                                    onClick = { onSetHomeMosque(mosque.id) },
                                    modifier = Modifier.testTag("set_home_mosque_${mosque.id}")
                                ) {
                                    Icon(
                                        imageVector = if (isHome) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = if (isHome) "Selected home mosque" else "Set as home mosque",
                                        tint = if (isHome) sectionColors.highlightGold else sectionColors.onSurfaceCardMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

Text(
    text = "DAILY PRAYER TIMES",
    style = MaterialTheme.typography.labelLarge,
    fontWeight = FontWeight.Bold,
    color = sectionColors.amberAccent
)

Spacer(modifier = Modifier.height(8.dp))

Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    PrayerChip(
        "Fajr",
        mosque.fajrTime,
        Modifier.weight(1f),
        highlighted = true
    )
    PrayerChip("Zuhr", mosque.zuhrTime, Modifier.weight(1f))
    PrayerChip("Asr", mosque.asrTime, Modifier.weight(1f))
}

Spacer(modifier = Modifier.height(8.dp))

Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
) {
    PrayerChip("Maghrib", mosque.maghribTime, Modifier.weight(1f))
    PrayerChip("Isha", mosque.ishaTime, Modifier.weight(1f))
    PrayerChip("Jumuah", mosque.jumuahTime, Modifier.weight(1f))
}
                                PrayerChip("Zuhr", mosque.zuhrTime, Modifier.weight(1f))
                                PrayerChip("Asr", mosque.asrTime, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrayerChip("Maghrib", mosque.maghribTime, Modifier.weight(1f))
                                PrayerChip("Isha", mosque.ishaTime, Modifier.weight(1f))
                                PrayerChip("Jumuah", mosque.jumuahTime, Modifier.weight(1f))
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Updated: ${formatTimestamp(mosque.updatedAtMillis)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = sectionColors.onSurfaceCardMuted
                                )
                                SyncStatusBadge(isSynced = mosque.isSynced)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MosqueDetailScreen(
    mosque: MosqueEntity?,
    isSelectedHomeMosque: Boolean,
    onBack: () -> Unit,
    onSetHomeMosque: (String) -> Unit,
    onRefreshFromCloud: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }
    val sectionColors = MasjidTheme.sectionColors

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        if (mosque == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Mosque details unavailable.", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onBack) { Text("Go Back") }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 700.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("mosque_detail_back_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Mosque Timing Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard,
                            modifier = Modifier.weight(1f)
                        )
                        SyncStatusBadge(isSynced = mosque.isSynced)
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.darkCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = sectionColors.highlightGold
                            ) {
                                Text(
                                    text = "${mosque.area}, ${mosque.city}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = sectionColors.onHighlightGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = mosque.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextOnDark,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mosque.address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextOnDark.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Last Updated: ${formatTimestamp(mosque.updatedAtMillis)} (v${mosque.version})",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextOnDark.copy(alpha = 0.78f)
                            )
                        }
                    }
                }

                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.bottomSheetBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            SheetDragHandle()
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Daily Jamaat Schedule",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = sectionColors.onSurfaceCard
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            val pairs = mosque.prayerPairs()
                            pairs.forEachIndexed { index, (name, time) ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = sectionColors.onSurfaceCard
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = sectionColors.chipSurface
                                    ) {
                                        Text(
                                            text = time,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = sectionColors.amberAccent,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                if (index < pairs.lastIndex) {
                                    HorizontalDivider(color = sectionColors.surfaceCardBorder.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onSetHomeMosque(mosque.id) },
                            enabled = !isSelectedHomeMosque,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = sectionColors.sageButton,
                                contentColor = sectionColors.onSageButton
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mosque_detail_set_home_btn")
                        ) {
                            Text(
                                text = (if (isSelectedHomeMosque) "My Home Mosque" else "Set as My Mosque").uppercase(),
                                letterSpacing = 0.8.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        OutlinedButton(
                            onClick = onRefreshFromCloud,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, sectionColors.amberAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mosque_detail_sync_btn")
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = null,
                                tint = sectionColors.amberAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("SYNC LATEST", color = sectionColors.amberAccent, letterSpacing = 0.8.sp)
                        }
                    }
                }
            }
        }
    }
}
