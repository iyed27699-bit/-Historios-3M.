package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.AtlasAndReferenceData
import com.example.model.ComparisonTableData
import com.example.model.HistoriosCharacter
import com.example.model.LessonSummaryBlock
import com.example.model.TimelineEvent
import com.example.ui.theme.InkBrown
import com.example.ui.theme.InkMuted
import com.example.ui.theme.ParchmentBg
import com.example.ui.theme.ParchmentBorder
import com.example.ui.theme.ParchmentCard
import com.example.ui.theme.ParchmentSurface
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.TorchGold
import com.example.ui.theme.TorchGoldLight

private enum class SummarySubTab(val label: String) {
    CARDS("ملخصات ملونة"),
    TIMELINE("الخط الزمني"),
    COMPARISONS("جداول المقارنة")
}

@Composable
fun SummariesScreen(
    onSpeak: (HistoriosCharacter, String) -> Unit,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(SummarySubTab.CARDS) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ParchmentBg)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RoyalNavy)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummarySubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) TorchGold else Color.White.copy(alpha = 0.12f),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            onPlayClick()
                            activeTab = tab
                        }
                        .testTag("summaries_subtab_${tab.name.lowercase()}")
                ) {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) InkBrown else Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                    )
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            when (activeTab) {
                SummarySubTab.CARDS -> {
                    items(AtlasAndReferenceData.lessonSummaries, key = { it.lessonId }) { block ->
                        ColoredSummaryCard(
                            block = block,
                            onListen = {
                                val char = if (block.lessonId == 1) HistoriosCharacter.SARA else HistoriosCharacter.JUGURTHA
                                onSpeak(char, block.speechText)
                            }
                        )
                    }
                }

                SummarySubTab.TIMELINE -> {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = RoyalNavy,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "الخط الزمني للدولة العثمانية",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TorchGoldLight
                                    )
                                    Text(
                                        text = "من التأسيس 1299م إلى مؤتمر برلين 1878م",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f)
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        val fullTimeline = AtlasAndReferenceData.timelineEvents.joinToString(". ") {
                                            "سنة ${it.year}: ${it.title}، ${it.detail}"
                                        }
                                        onSpeak(HistoriosCharacter.JUGURTHA, fullTimeline)
                                    },
                                    modifier = Modifier.clip(CircleShape).background(TorchGold)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع للخط الزمني", tint = InkBrown)
                                }
                            }
                        }
                    }

                    items(AtlasAndReferenceData.timelineEvents) { event ->
                        TimelineMilestoneRow(
                            event = event,
                            onListen = { onSpeak(HistoriosCharacter.SARA, "سنة ${event.year}: ${event.title}. ${event.detail}") }
                        )
                    }
                }

                SummarySubTab.COMPARISONS -> {
                    items(AtlasAndReferenceData.comparisonTables, key = { it.id }) { table ->
                        ComparisonTableCard(
                            table = table,
                            onListen = { onSpeak(HistoriosCharacter.JUGURTHA, table.speechSummary) }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(74.dp)) }
        }
    }
}

@Composable
private fun ColoredSummaryCard(
    block: LessonSummaryBlock,
    onListen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ParchmentSurface,
        shadowElevation = 4.dp,
        border = BorderStroke(2.dp, block.color),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Colored header banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(block.color)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onListen,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.24f))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "استمع للملخص",
                        tint = Color.White
                    )
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                block.keyPoints.forEach { point ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 7.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(block.color)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = point,
                            style = MaterialTheme.typography.bodyLarge,
                            color = InkBrown,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineMilestoneRow(
    event: TimelineEvent,
    onListen: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Year medallion
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = event.color,
            modifier = Modifier.width(78.dp)
        ) {
            Text(
                text = event.year,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = ParchmentSurface,
            border = BorderStroke(1.dp, event.color.copy(alpha = 0.5f)),
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onListen)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = event.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RoyalNavy
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = event.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkMuted
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                    contentDescription = "استمع",
                    tint = event.color,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ComparisonTableCard(
    table: ComparisonTableData,
    onListen: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = ParchmentSurface,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, RoyalNavy.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Table Title Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RoyalNavy)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = table.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = TorchGoldLight,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onListen,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TorchGold)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "استمع لجدول المقارنة", tint = InkBrown)
                }
            }

            // Column Headers
            Row(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(table.leftColor)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = table.leftHeader,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(table.rightColor)
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = table.rightHeader,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Rows
            table.rows.forEachIndexed { idx, row ->
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ParchmentCard)
                            .padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = "◆ ${row.criterion}",
                            style = MaterialTheme.typography.labelMedium,
                            color = RoyalNavy
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp)) {
                        Text(
                            text = row.leftValue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBrown,
                            modifier = Modifier.weight(1f).padding(end = 6.dp)
                        )
                        Text(
                            text = row.rightValue,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkBrown,
                            modifier = Modifier.weight(1f).padding(start = 6.dp)
                        )
                    }
                    if (idx < table.rows.lastIndex) {
                        HorizontalDivider(color = ParchmentBorder)
                    }
                }
            }
        }
    }
}
