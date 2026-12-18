package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.MosqueEntity
import com.example.ui.components.PrayerChip
import com.example.ui.components.SheetDragHandle
import com.example.ui.components.SyncStatusBadge
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.DarkForestBg
import com.example.ui.theme.ForestDark
import com.example.ui.theme.GoldenHighlight
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.TextOnDark
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    selectedMosque: MosqueEntity?,
    todayZikrTotal: Int,
    onNavigateToMosques: () -> Unit,
    onNavigateToMosqueDetail: (String) -> Unit,
    onNavigateToDuas: () -> Unit,
    onNavigateToEssentials: () -> Unit,
    onNavigateToZikr: () -> Unit,
    onNavigateToAssistant: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sectionColors = MasjidTheme.sectionColors
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 4..11 -> "Assalamu Alaikum • Good Morning"
            in 12..16 -> "Assalamu Alaikum • Good Afternoon"
            in 17..20 -> "Assalamu Alaikum • Good Evening"
            else -> "Assalamu Alaikum • Blessed Night"
        }
    }
    val todayLabel = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale.getDefault()).format(Date())
    }

    // Deep Emerald Home canvas provided by parent with Islamic lattice
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 700.dp),
            contentPadding = PaddingValues(
    horizontal = 18.dp,
    vertical = 20.dp
),
verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Hero Banner Card (Deep Forest Green + Golden Yellow Pill)
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    border = BorderStroke(1.dp, GoldenHighlight.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_masjid_hero),
                            contentDescription = "Kahuta Mosque Courtyard",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ForestDark.copy(alpha = 0.72f),
                                            DarkForestBg.copy(alpha = 0.94f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = GoldenHighlight
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Location",
                                            tint = ForestDark,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Kahuta, Pakistan",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = ForestDark
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PureWhite.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "Today's Zikr: $todayZikrTotal",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextOnDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = greeting,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = GoldenHighlight
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "MasjidConnect",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = TextOnDark
                                )
                                Text(
                                    text = todayLabel,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextOnDark.copy(alpha = 0.85f)
                                )
                            }
                        }
                    }
                }
            }

            // Selected Mosque Quick Timings Card — White rounded panel with drag handle
            if (selectedMosque != null) {
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_selected_mosque_card")
                            .clickable { onNavigateToMosqueDetail(selectedMosque.id) }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            SheetDragHandle()
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = sectionColors.highlightGold
                                    ) {
                                        Text(
                                            text = "MY SELECTED MOSQUE",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = sectionColors.onHighlightGold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = selectedMosque.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = sectionColors.onSurfaceCard
                                    )
                                    Text(
                                        text = "${selectedMosque.area} • Updated ${formatTimestamp(selectedMosque.updatedAtMillis)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = sectionColors.onSurfaceCardMuted
                                    )
                                }
                                SyncStatusBadge(isSynced = selectedMosque.isSynced)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrayerChip("Fajr", selectedMosque.fajrTime, Modifier.weight(1f), highlighted = true)
                                PrayerChip("Zuhr", selectedMosque.zuhrTime, Modifier.weight(1f))
                                PrayerChip("Asr", selectedMosque.asrTime, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PrayerChip("Maghrib", selectedMosque.maghribTime, Modifier.weight(1f))
                                PrayerChip("Isha", selectedMosque.ishaTime, Modifier.weight(1f))
                                PrayerChip("Jumuah", selectedMosque.jumuahTime, Modifier.weight(1f))
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onNavigateToMosques) {
                                    Text("All Kahuta Mosques", color = sectionColors.amberAccent, fontWeight = FontWeight.SemiBold)
                                    Icon(
                                        Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = sectionColors.amberAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section Heading
            item {
                Text(
                    text = "Explore MasjidConnect",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = sectionColors.onSurfaceCard
                )
            }

            // 5 Major Sections
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardSectionTile(
                            title = "Mosque Timings",
                            subtitle = "Kahuta Jamaat times",
                            icon = Icons.Default.Mosque,
                            accentColor = sectionColors.sageButton,
                            onClick = onNavigateToMosques,
                            testTag = "home_tile_mosques",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardSectionTile(
                            title = "Daily Duas",
                            subtitle = "12 Masnoon categories",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accentColor = sectionColors.amberAccent,
                            onClick = onNavigateToDuas,
                            testTag = "home_tile_duas",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DashboardSectionTile(
                            title = "Deen Essentials",
                            subtitle = "Wudu, Ghusl, Salah & more",
                            icon = Icons.Default.School,
                            accentColor = sectionColors.amberAccent,
                            onClick = onNavigateToEssentials,
                            testTag = "home_tile_essentials",
                            modifier = Modifier.weight(1f)
                        )
                        DashboardSectionTile(
                            title = "Digital Zikr",
                            subtitle = "Tasbeeh & daily history",
                            icon = Icons.Default.TouchApp,
                            accentColor = sectionColors.sageButton,
                            onClick = onNavigateToZikr,
                            testTag = "home_tile_zikr",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Featured AI Islamic Voice Assistant Card (#0C3B2E + #FFBA00)
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = sectionColors.darkCardBg),
                        border = BorderStroke(1.dp, GoldenHighlight.copy(alpha = 0.55f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_tile_assistant")
                            .clickable(onClick = onNavigateToAssistant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = GoldenHighlight.copy(alpha = 0.20f),
                                border = BorderStroke(1.dp, GoldenHighlight),
                                modifier = Modifier.size(54.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "AI Islamic Assistant",
                                        tint = GoldenHighlight,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "AI Islamic Voice Assistant",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = TextOnDark
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.RadioButtonChecked,
                                        contentDescription = null,
                                        tint = GoldenHighlight,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Ask by voice or text about Kahuta mosque timings, Duas, and Deen essentials.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextOnDark.copy(alpha = 0.88f)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = "Open AI Assistant",
                                tint = GoldenHighlight
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardSectionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val sectionColors = MasjidTheme.sectionColors
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(20.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = sectionColors.chipSurface,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = sectionColors.onSurfaceCard
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = sectionColors.onSurfaceCardMuted
                )
            }
        }
    }
}
