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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.local.DeenTopicEntity
import com.example.ui.theme.MasjidTheme
import com.example.ui.theme.TextOnDark
import com.example.ui.theme.UrduBodyTextStyle
import com.example.ui.theme.UrduHeadingTextStyle

private val DEEN_CATEGORIES = listOf(
    "WUDU" to "وضو • Wudu",
    "GHUSL" to "غسل • Ghusl",
    "NAMAZ" to "نماز • Namaz",
    "FASTING" to "روزہ • Fasting",
    "ZAKAT" to "زکوٰۃ • Zakat",
    "TAHARAH" to "طہارت • Taharah"
)

@Composable
fun DeenEssentialsScreen(
    topics: List<DeenTopicEntity>,
    selectedCategory: String,
    contentLanguage: String,
    onSelectCategory: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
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
            contentPadding = PaddingValues(
    horizontal = 20.dp,
    vertical = 20.dp
),
verticalArrangement = Arrangement.spacedBy(16.dp)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Deen Essentials",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = sectionColors.onSurfaceCard
                        )
                        Text(
                            text = "بنیادی دینی مسائل اور آسان رہنمائی",
                            style = UrduBodyTextStyle,
                            color = sectionColors.amberAccent
                        )
                    }
                }
            }

            // Compact Language Filter
            item {
                val selectedChipBg = if (sectionColors.isDark) sectionColors.sageButton else sectionColors.darkCardBg
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BOTH" to "اردو + EN", "UR" to "اردو", "EN" to "English").forEach { (code, label) ->
                        FilterChip(
                            selected = contentLanguage == code,
                            onClick = { onSelectLanguage(code) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = sectionColors.surfaceCardBg,
                                labelColor = sectionColors.onSurfaceCard,
                                selectedContainerColor = selectedChipBg,
                                selectedLabelColor = TextOnDark
                            ),
                            modifier = Modifier.testTag("deen_lang_${code.lowercase()}")
                        )
                    }
                }
            }

            // 6 Categories
            item {
                val selectedChipBg = if (sectionColors.isDark) sectionColors.sageButton else sectionColors.darkCardBg
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DEEN_CATEGORIES) { (key, label) ->
                        FilterChip(
                            selected = selectedCategory == key,
                            onClick = { onSelectCategory(key) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = sectionColors.surfaceCardBg,
                                labelColor = sectionColors.onSurfaceCard,
                                selectedContainerColor = selectedChipBg,
                                selectedLabelColor = TextOnDark
                            ),
                            modifier = Modifier.testTag("deen_cat_${key.lowercase()}")
                        )
                    }
                }
            }

            items(topics, key = { it.id }) { topic ->
                DeenTopicCard(
                    topic = topic,
                    contentLanguage = contentLanguage
                )
            }
        }
    }
}

@Composable
private fun DeenTopicCard(
    topic: DeenTopicEntity,
    contentLanguage: String
) {
    val sectionColors = MasjidTheme.sectionColors

    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = sectionColors.surfaceCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        border = BorderStroke(1.dp, sectionColors.surfaceCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("deen_topic_${topic.id}")
    ) {
       Column(
    modifier = Modifier.padding(20.dp),
    verticalArrangement = Arrangement.spacedBy(2.dp)
) {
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
                        text = topic.rulingClassification,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = sectionColors.onHighlightGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = topic.sectionType,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = sectionColors.amberAccent
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Primary Urdu Heading
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = topic.titleUr,
                    style = UrduHeadingTextStyle,
                    color = sectionColors.onSurfaceCard,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (contentLanguage == "BOTH" || contentLanguage == "EN") {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = topic.titleEn,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = sectionColors.onSurfaceCard
                )
            }

            if (contentLanguage == "BOTH" || contentLanguage == "UR") {
                Spacer(modifier = Modifier.height(10.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = topic.summaryUr,
                            style = UrduBodyTextStyle,
                            fontWeight = FontWeight.SemiBold,
                            color = sectionColors.onSurfaceCard
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = topic.detailsUr,
                            style = UrduBodyTextStyle,
                            color = sectionColors.onSurfaceCardMuted
                        )
                    }
                }
            }

            if (contentLanguage == "BOTH" || contentLanguage == "EN") {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = topic.summaryEn,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = sectionColors.onSurfaceCard
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = topic.detailsEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = sectionColors.onSurfaceCardMuted
                )
            }
        }
    }
}
