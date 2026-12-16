package com.example.ui.screens

import android.content.Intent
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.DuaEntity
import com.example.ui.theme.ArabicDisplayTextStyle
import com.example.ui.theme.DarkForestElevated
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.UrduBodyTextStyle

private val DUA_CATEGORIES = listOf(
    "All",
    "Masjid Entry Dua",
    "Masjid Exit Dua",
    "Wudu Dua",
    "Eating and Drinking Duas",
    "Sleeping Dua",
    "Waking Up Dua",
    "Washroom Entry and Exit Duas",
    "Travelling Dua",
    "Dua for Increase in Knowledge",
    "- Dua After Eating",
    "Morning Adhkar",
    "Evening Adhkar",
    "Daily Protection Duas",
    "Other commonly used daily Duas"
)

@Composable
fun DailyDuasScreen(
    duas: List<DuaEntity>,
    searchQuery: String,
    selectedCategory: String,
    showFavoritesOnly: Boolean,
    onSearchQueryChange: (String) -> Unit,
    onCategorySelected: (String) -> Unit,
    onToggleFavoritesOnly: () -> Unit,
    onToggleFavorite: (DuaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
                            text = "Daily Masnoon Duas",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text(
                            text = "Authentic supplications • Offline ready",
                            style = MaterialTheme.typography.bodySmall,
                            color = sectionColors.onSurfaceCardMuted
                        )
                    }
                    FilterChip(
                        selected = showFavoritesOnly,
                        onClick = onToggleFavoritesOnly,
                        label = { Text("Saved") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = "Filter saved Duas",
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = sectionColors.surfaceCardBg,
                            labelColor = sectionColors.onSurfaceCard,
                            selectedContainerColor = sectionColors.highlightGold,
                            selectedLabelColor = sectionColors.onHighlightGold,
                            selectedLeadingIconColor = sectionColors.onHighlightGold
                        ),
                        modifier = Modifier.testTag("duas_favorites_filter")
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search Duas by title or meaning...") },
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
                        .testTag("duas_search_input")
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(DUA_CATEGORIES) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = sectionColors.surfaceCardBg,
                                labelColor = sectionColors.onSurfaceCard,
                                selectedContainerColor = if (sectionColors.isDark) sectionColors.sageButton else sectionColors.darkCardBg,
                                selectedLabelColor = TextOnDark
                            )
                        )
                    }
                }
            }

            if (duas.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = sectionColors.surfaceCardBg,
                        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No Duas match your filter.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = sectionColors.onSurfaceCard,
                            modifier = Modifier.padding(24.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(duas, key = { it.id }) { dua ->
                    DuaCard(
                        dua = dua,
                        onToggleFavorite = { onToggleFavorite(dua) },
                        onShare = {
                            val shareBody = buildString {
                                appendLine(dua.titleEn)
                                appendLine(dua.arabicText)
                                appendLine()
                                appendLine(dua.translationEn)
                                appendLine(dua.translationUr)
                                append("— Shared via MasjidConnect")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, dua.titleEn)
                                putExtra(Intent.EXTRA_TEXT, shareBody)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Dua"))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun DuaCard(
    dua: DuaEntity,
    onToggleFavorite: () -> Unit,
    onShare: () -> Unit
) {
    val sectionColors = MasjidTheme.sectionColors
    val arabicPanelColor = if (sectionColors.isDark) DarkForestElevated else sectionColors.darkCardBg

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dua_card_${dua.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = sectionColors.highlightGold
                ) {
                    Text(
                        text = dua.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = sectionColors.onHighlightGold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Row {
                    IconButton(onClick = onShare, modifier = Modifier.testTag("dua_share_${dua.id}")) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Dua",
                            tint = sectionColors.amberAccent
                        )
                    }
                    IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("dua_fav_${dua.id}")) {
                        Icon(
                            imageVector = if (dua.isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (dua.isFavorite) "Remove bookmark" else "Bookmark Dua",
                            tint = if (dua.isFavorite) sectionColors.highlightGold else sectionColors.onSurfaceCardMuted
                        )
                    }
                }
            }

            Text(
                text = dua.titleEn,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = sectionColors.onSurfaceCard
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.titleUr,
                    style = UrduBodyTextStyle,
                    fontWeight = FontWeight.SemiBold,
                    color = sectionColors.amberAccent,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = arabicPanelColor,
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = dua.arabicText,
                        style = ArabicDisplayTextStyle,
                        textAlign = TextAlign.Right,
                        color = TextOnDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = dua.translationEn,
                style = MaterialTheme.typography.bodyMedium,
                color = sectionColors.onSurfaceCard
            )
            Spacer(modifier = Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = dua.translationUr,
                    style = UrduBodyTextStyle,
                    color = sectionColors.onSurfaceCardMuted,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
