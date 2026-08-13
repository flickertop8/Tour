package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LeaderboardEntry
import com.example.ui.components.GlassCard
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.flow.Flow

@Composable
fun LeaderboardScreen(
    timeframe: String,
    leaderboardType: String,
    onFilterChange: (timeframe: String, type: String) -> Unit,
    getLeaderboardFlow: (timeframe: String, type: String) -> Flow<List<LeaderboardEntry>>,
    onBackClick: (() -> Unit)? = null
) {
    val entriesState = getLeaderboardFlow(timeframe, leaderboardType).collectAsState(initial = emptyList())
    val entries = entriesState.value

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = "🏆 Global Leaderboard",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Timeframe Selector
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("WEEKLY", "MONTHLY", "ALL_TIME").forEach { tf ->
                val isSel = timeframe == tf
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, if (isSel) NeonGreen else GlassBorder, RoundedCornerShape(10.dp))
                        .padding(vertical = 6.dp),
                    color = if (isSel) NeonGreen.copy(alpha = 0.2f) else DarkSurface
                ) {
                    Text(
                        text = tf.replace("_", " "),
                        color = if (isSel) NeonGreen else TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().testTag("lb_tf_$tf")
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Type Toggle (PLAYER vs TEAM)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onFilterChange(timeframe, "PLAYER") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (leaderboardType == "PLAYER") NeonGreen else DarkSurface
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("lb_type_player")
            ) {
                Text("Players", color = if (leaderboardType == "PLAYER") DarkBackground else TextSecondary, fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = { onFilterChange(timeframe, "TEAM") },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (leaderboardType == "TEAM") NeonGreen else DarkSurface
                ),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.weight(1f).testTag("lb_type_team")
            ) {
                Text("Teams / Squads", color = if (leaderboardType == "TEAM") DarkBackground else TextSecondary, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (entries.isEmpty()) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                Text("No leaderboard data recorded yet.", color = TextSecondary)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(entries) { entry ->
                    LeaderboardItemCard(entry = entry)
                }
            }
        }
    }
}

@Composable
fun LeaderboardItemCard(entry: LeaderboardEntry) {
    val rankColor = when (entry.rank) {
        1 -> GoldYellow
        2 -> TextPrimary
        3 -> CyberBlue
        else -> TextSecondary
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = if (entry.rank == 1) GoldYellow.copy(alpha = 0.5f) else GlassBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(rankColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "#${entry.rank}",
                        color = rankColor,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(text = entry.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = entry.tag, color = TextSecondary, fontSize = 11.sp)
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text("৳${entry.earnings.toInt()}", color = GoldYellow, fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("${entry.kills} Kills • ${entry.wins} Wins", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
