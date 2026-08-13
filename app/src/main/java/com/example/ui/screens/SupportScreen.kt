package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.SupportTicket
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SupportScreen(
    tickets: List<SupportTicket>,
    onSubmitTicket: (subject: String, category: String, description: String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    var showTicketDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBackClick != null) {
                    IconButton(onClick = onBackClick) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                    text = "🎧 Support & Help Desk",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Button(
                onClick = { showTicketDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("open_create_ticket_btn")
            ) {
                Icon(imageVector = Icons.Default.AddComment, contentDescription = null, tint = DarkBackground)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Open Ticket", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // FAQ Section
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.HelpOutline, contentDescription = null, tint = GoldYellow)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Frequently Asked Questions", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("• How do I get Room ID & Password?", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Go to 'My Matches' tab. Room credentials automatically unlock 15 minutes before match time.", color = TextSecondary, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Text("• When will prize money be added?", color = NeonGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Prizes are verified and credited to your wallet balance within 30 minutes of match finish.", color = TextSecondary, fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("My Support Tickets", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(10.dp))

        if (tickets.isEmpty()) {
            Text("No support tickets created yet.", color = TextSecondary, fontSize = 13.sp)
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(tickets) { ticket ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${ticket.id} • ${ticket.category}", color = TextSecondary, fontSize = 11.sp)
                                StatusBadge(text = ticket.status, type = if (ticket.status == "RESOLVED") "FREE" else "PAID")
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            Text(ticket.subject, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(ticket.description, color = TextSecondary, fontSize = 12.sp)

                            if (!ticket.adminReply.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp)),
                                    color = DarkSurfaceVariant
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text("ADMIN RESPONSE:", color = NeonGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        Text(ticket.adminReply, color = TextPrimary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTicketDialog) {
        CreateTicketDialog(
            onDismiss = { showTicketDialog = false },
            onSubmit = { subj, cat, desc ->
                onSubmitTicket(subj, cat, desc)
                showTicketDialog = false
            }
        )
    }
}

@Composable
fun CreateTicketDialog(
    onDismiss: () -> Unit,
    onSubmit: (subject: String, category: String, description: String) -> Unit
) {
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Tournament") }
    var description by remember { mutableStateOf("") }

    val categories = listOf("Tournament", "Payment", "Prize", "Account", "Technical")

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
                Text("Open Support Ticket", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(14.dp))

                Text("Category", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.take(3).forEach { cat ->
                        val isSel = category == cat
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, if (isSel) NeonGreen else GlassBorder, RoundedCornerShape(8.dp))
                                .padding(vertical = 6.dp),
                            color = if (isSel) NeonGreen.copy(alpha = 0.2f) else DarkBackground
                        ) {
                            Text(cat, color = if (isSel) NeonGreen else TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("ticket_subject_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe your issue...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("ticket_desc_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = { onSubmit(subject, category, description) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_ticket_btn")
                ) {
                    Text("SUBMIT TICKET", color = DarkBackground, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
