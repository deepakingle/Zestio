package com.zestio.feature.trainee.profile

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.data.repository.AssignedDay
import com.zestio.core.data.repository.ProgramAssignment
import com.zestio.core.data.repository.TrainerProfile
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioCard
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioPrimaryContainer
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary

@Composable
fun TraineeProfileScreen(
    viewModel: TraineeProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Request POST_NOTIFICATIONS permission on Android 13+ so push notifications
    // are visible in the system tray when the trainee subscribes to a trainer.
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { /* granted or denied — in-app notification works either way */ }

        LaunchedEffect(Unit) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ZestioBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        item {
            Text(
                text = "My Profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary
            )
            Text(
                text = "Manage your trainer & program",
                style = MaterialTheme.typography.bodyMedium,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // ── Section A: My Trainer ──────────────────────────────────────
        item {
            SectionHeader(title = "My Trainer", emoji = "🏋️")
            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.subscribedTrainer != null) {
                SubscribedTrainerCard(
                    trainer = uiState.subscribedTrainer!!,
                    onUnsubscribe = { viewModel.unsubscribeFromTrainer() }
                )
            } else {
                EmptyTrainerCard()
            }
        }

        // ── Section B: My Assigned Program ────────────────────────────
        item {
            SectionHeader(title = "My Assigned Program", emoji = "📋")
            Spacer(modifier = Modifier.height(10.dp))

            if (uiState.assignedProgram != null) {
                AssignedProgramCard(program = uiState.assignedProgram!!)
            } else {
                NoProgramCard()
            }
        }

        // ── Section C: Find a Trainer ──────────────────────────────────
        item {
            SectionHeader(title = "Find a Trainer", emoji = "🔍")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Browse and subscribe to a trainer to get a personalised program.",
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        items(uiState.availableTrainers, key = { it.id }) { trainer ->
            val isSubscribed = uiState.subscribedTrainer?.id == trainer.id
            TrainerCard(
                trainer = trainer,
                isSubscribed = isSubscribed,
                onSubscribe = { viewModel.subscribeToTrainer(trainer.id) },
                onUnsubscribe = { viewModel.unsubscribeFromTrainer() }
            )
        }

        item { Spacer(modifier = Modifier.height(8.dp)) }
    }
}

// ─── Section header ──────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String, emoji: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(text = emoji, fontSize = 18.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = ZestioTextPrimary
        )
    }
}

// ─── Subscribed trainer card ──────────────────────────────────────────────────

@Composable
private fun SubscribedTrainerCard(trainer: TrainerProfile, onUnsubscribe: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZestioCard)
            .border(1.dp, ZestioPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Emoji avatar
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(ZestioPrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = trainer.emoji, fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = trainer.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ZestioTextPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // "Subscribed" badge
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(ZestioSuccess.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "Subscribed",
                                style = MaterialTheme.typography.labelSmall,
                                color = ZestioSuccess,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    Text(
                        text = trainer.speciality,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZestioSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${trainer.rating}  •  ${trainer.clientCount} clients",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZestioTextSecondary
                        )
                    }
                }
            }
            Text(
                text = trainer.bio,
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 10.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onUnsubscribe,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ZestioTertiary),
                border = androidx.compose.foundation.BorderStroke(1.dp, ZestioTertiary.copy(alpha = 0.6f))
            ) {
                Icon(
                    imageVector = Icons.Default.PersonRemove,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Unsubscribe", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun EmptyTrainerCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZestioCard)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "🤷", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No trainer yet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ZestioTextPrimary
            )
            Text(
                text = "Scroll down to find and subscribe to a trainer.",
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// ─── Assigned program card ─────────────────────────────────────────────────

@Composable
private fun AssignedProgramCard(program: ProgramAssignment) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZestioCard)
            .border(1.dp, ZestioSecondary.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(ZestioSecondary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = ZestioSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = program.programName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                    if (program.programGoal.isNotBlank()) {
                        Text(
                            text = program.programGoal,
                            style = MaterialTheme.typography.bodySmall,
                            color = ZestioTextSecondary
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(ZestioSecondary.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${program.days.size}d / week",
                        style = MaterialTheme.typography.labelSmall,
                        color = ZestioSecondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (program.days.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Training Schedule",
                    style = MaterialTheme.typography.labelMedium,
                    color = ZestioTextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                program.days.forEach { day ->
                    AssignedDayRow(day = day)
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun AssignedDayRow(day: AssignedDay) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(ZestioSurface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = ZestioSuccess,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = day.dayLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = ZestioTextPrimary,
            modifier = Modifier.width(36.dp)
        )
        Text(
            text = day.focus,
            style = MaterialTheme.typography.bodySmall,
            color = ZestioTextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${day.exerciseCount} ex",
            style = MaterialTheme.typography.labelSmall,
            color = ZestioSecondary
        )
    }
}

@Composable
private fun NoProgramCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZestioCard)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "📭", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "No program assigned yet",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = ZestioTextPrimary
            )
            Text(
                text = "Your trainer will assign a program once you subscribe.",
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

// ─── Available trainer card ────────────────────────────────────────────────

@Composable
private fun TrainerCard(
    trainer: TrainerProfile,
    isSubscribed: Boolean,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ZestioCard)
            .then(
                if (isSubscribed)
                    Modifier.border(1.dp, ZestioPrimary.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                else
                    Modifier
            )
            .padding(16.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ZestioPrimaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = trainer.emoji, fontSize = 22.sp)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trainer.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ZestioTextPrimary
                    )
                    Text(
                        text = trainer.speciality,
                        style = MaterialTheme.typography.bodySmall,
                        color = ZestioSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFFC107),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "${trainer.rating}  •  ${trainer.clientCount} clients",
                            style = MaterialTheme.typography.labelSmall,
                            color = ZestioTextSecondary
                        )
                    }
                }
            }
            Text(
                text = trainer.bio,
                style = MaterialTheme.typography.bodySmall,
                color = ZestioTextSecondary,
                modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
            )
            if (isSubscribed) {
                OutlinedButton(
                    onClick = onUnsubscribe,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ZestioTertiary),
                    border = androidx.compose.foundation.BorderStroke(1.dp, ZestioTertiary.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonRemove,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Unsubscribe", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = onSubscribe,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ZestioPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Subscribe", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
