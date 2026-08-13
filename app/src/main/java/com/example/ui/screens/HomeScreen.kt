package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Tournament
import com.example.data.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.CyberOrange
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    featuredTournaments: List<Tournament>,
    upcomingTournaments: List<Tournament>,
    selectedCategory: String,
    onCategorySelect: (String) -> Unit,
    onTournamentClick: (Tournament) -> Unit,
    onQuickJoinClick: (Tournament) -> Unit,
    onClaimDailyReward: () -> Unit,
    onNavigateToRewards: () -> Unit,
    onNavigateToTournaments: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // Player Profile Header Summary
        item {
            Spacer(modifier = Modifier.height(12.dp))
            ProfileHeaderSummary(userProfile = userProfile)
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Daily Reward & Referral Promo Banner
        item {
            PromoBanner(
                onClaimDailyReward = onClaimDailyReward,
                onNavigateToRewards = onNavigateToRewards
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Category Quick Filter Bar
        item {
            CategoryFilterBar(
                selectedCategory = selectedCategory,
                onCategorySelect = onCategorySelect
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Featured Tournaments Carousel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔥 Featured Tournaments",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "View All",
                    color = NeonGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onNavigateToTournaments() }
                        .testTag("home_view_all_featured")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(featuredTournaments) { tour ->
                    FeaturedTournamentCard(
                        tournament = tour,
                        onClick = { onTournamentClick(tour) }
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Upcoming Tournaments List Section
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚔️ Upcoming Matches",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "See All",
                    color = NeonGreen,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { onNavigateToTournaments() }
                        .testTag("home_see_all_upcoming")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(upcomingTournaments) { tour ->
            TournamentItemRow(
                tournament = tour,
                onClick = { onTournamentClick(tour) },
                onQuickJoin = { onQuickJoinClick(tour) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun ProfileHeaderSummary(userProfile: UserProfile?) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = GlassBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NeonGreen, CyberBlue)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile?.username?.take(2)?.uppercase() ?: "FF",
                        color = DarkBackground,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = userProfile?.freeFireNickname ?: "FF Player",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified",
                            tint = NeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "UID: ${userProfile?.freeFireUid ?: "Not Set"}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }

            // Level Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, GoldYellow, RoundedCornerShape(12.dp)),
                color = DarkSurfaceVariant
            ) {
                Text(
                    text = "Lvl ${userProfile?.playerLevel ?: 1}",
                    color = GoldYellow,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun PromoBanner(
    onClaimDailyReward: () -> Unit,
    onNavigateToRewards: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(16.dp)),
        color = DarkSurface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            NeonGreen.copy(alpha = 0.15f),
                            CyberBlue.copy(alpha = 0.15f)
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "🎁 Daily Login Bonus!",
                        color = GoldYellow,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Claim ৳50 instant reward daily & invite friends for extra bonus.",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row {
                        Button(
                            onClick = onClaimDailyReward,
                            colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("claim_daily_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = DarkBackground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Claim ৳50", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Button(
                            onClick = onNavigateToRewards,
                            colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("rewards_hub_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.GroupAdd,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Referral Hub", color = NeonGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFilterBar(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    val categories = listOf("ALL", "UPCOMING", "LIVE", "FREE", "PAID", "SOLO", "SQUAD", "CS")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories) { cat ->
            val isSelected = selectedCategory.equals(cat, ignoreCase = true)
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        1.dp,
                        if (isSelected) NeonGreen else GlassBorder,
                        RoundedCornerShape(20.dp)
                    )
                    .clickable { onCategorySelect(cat) }
                    .testTag("cat_filter_$cat"),
                color = if (isSelected) NeonGreen.copy(alpha = 0.2f) else DarkSurface
            ) {
                Text(
                    text = cat,
                    color = if (isSelected) NeonGreen else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun FeaturedTournamentCard(
    tournament: Tournament,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .width(260.dp)
            .clickable { onClick() },
        borderColor = GlassBorder
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusBadge(text = tournament.gameMode, type = "UPCOMING")
                StatusBadge(
                    text = if (tournament.entryFee == 0.0) "FREE" else "৳${tournament.entryFee.toInt()}",
                    type = if (tournament.entryFee == 0.0) "FREE" else "PAID"
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = tournament.name,
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Map: ${tournament.mapName} • ${tournament.matchTime}",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "PRIZE POOL", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        text = "৳${tournament.prizePool.toInt()}",
                        color = GoldYellow,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "SLOTS", color = TextSecondary, fontSize = 10.sp)
                    Text(
                        text = "${tournament.registeredSlots}/${tournament.totalSlots}",
                        color = NeonGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentItemRow(
    tournament: Tournament,
    onClick: () -> Unit,
    onQuickJoin: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        borderColor = GlassBorder
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(text = tournament.status, type = tournament.status)
                    Spacer(modifier = Modifier.width(6.dp))
                    StatusBadge(text = tournament.gameMode, type = "INFO")
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = tournament.name,
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "🕒 ${tournament.matchDate} • Slots: ${tournament.registeredSlots}/${tournament.totalSlots}",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "৳${tournament.prizePool.toInt()}",
                    color = GoldYellow,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = if (tournament.entryFee == 0.0) "FREE ENTRY" else "Entry ৳${tournament.entryFee.toInt()}",
                    color = if (tournament.entryFee == 0.0) NeonGreen else TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onQuickJoin,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("quick_join_${tournament.id}")
                ) {
                    Text("Join", color = DarkBackground, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
