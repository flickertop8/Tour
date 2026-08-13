package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserProfile
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    onUpdateProfile: (fullName: String, username: String, ffUid: String, nickname: String, phone: String, district: String) -> Unit,
    onNavigateToSettings: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "👤 Gamer Profile",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black
            )

            Button(
                onClick = onNavigateToSettings,
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("open_settings_btn")
            ) {
                Icon(imageVector = Icons.Default.Settings, contentDescription = null, tint = TextPrimary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Profile Identity Card
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(colors = listOf(NeonGreen, CyberBlue))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userProfile?.username?.take(2)?.uppercase() ?: "FF",
                        color = DarkBackground,
                        fontWeight = FontWeight.Black,
                        fontSize = 26.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = userProfile?.freeFireNickname ?: "FF Player",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(imageVector = Icons.Default.Verified, contentDescription = null, tint = NeonGreen, modifier = Modifier.size(18.dp))
                }

                Text(
                    text = "Free Fire UID: ${userProfile?.freeFireUid ?: "Not Set"}",
                    color = GoldYellow,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "${userProfile?.email} • ${userProfile?.district}, Bangladesh",
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = { showEditDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().testTag("edit_profile_btn")
                ) {
                    Icon(imageVector = Icons.Default.Edit, contentDescription = null, tint = DarkBackground, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Edit Profile & FF UID", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Gamer Statistics Grid
        Text("Lifetime Statistics", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatBox(title = "Matches", value = "${userProfile?.totalTournaments ?: 0}", modifier = Modifier.weight(1f))
            StatBox(title = "Wins", value = "${userProfile?.totalWins ?: 0}", modifier = Modifier.weight(1f))
            StatBox(title = "Total Kills", value = "${userProfile?.totalKills ?: 0}", modifier = Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Earned Badges Section
        Text("Gamer Badges & Achievements", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                BadgeRow(icon = "🥇", title = "Pro Champion", desc = "Won 5+ official Free Fire Tournaments")
                BadgeRow(icon = "🎯", title = "Headshot Master", desc = "Recorded over 100+ total tournament kills")
                BadgeRow(icon = "🛡️", title = "Squad Captain", desc = "Registered captain of Viper Gaming BD")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showEditDialog && userProfile != null) {
        EditProfileDialog(
            profile = userProfile,
            onDismiss = { showEditDialog = false },
            onSave = { name, un, uid, nick, phone, dist ->
                onUpdateProfile(name, un, uid, nick, phone, dist)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun StatBox(title: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, color = GoldYellow, fontSize = 20.sp, fontWeight = FontWeight.Black)
            Text(title, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun BadgeRow(icon: String, title: String, desc: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(icon, fontSize = 22.sp)
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Text(desc, color = TextSecondary, fontSize = 11.sp)
        }
    }
}

@Composable
fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (fullName: String, username: String, ffUid: String, nickname: String, phone: String, district: String) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var username by remember { mutableStateOf(profile.username) }
    var ffUid by remember { mutableStateOf(profile.freeFireUid) }
    var nickname by remember { mutableStateOf(profile.freeFireNickname) }
    var phone by remember { mutableStateOf(profile.phoneNumber) }
    var district by remember { mutableStateOf(profile.district) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp)
            ) {
                Text("Edit Profile Details", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = ffUid,
                    onValueChange = { ffUid = it },
                    label = { Text("Free Fire Game UID") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_ff_uid_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Free Fire Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("edit_nickname_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = { onSave(fullName, username, ffUid, nickname, phone, district) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(44.dp).testTag("save_profile_btn")
                ) {
                    Text("SAVE CHANGES", color = DarkBackground, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
