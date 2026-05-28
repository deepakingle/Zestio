package com.zestio.feature.trainee.workout

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import android.widget.VideoView
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.zestio.core.ui.components.ZestioCard
import com.zestio.core.ui.components.ZestioLoadingScreen
import com.zestio.core.ui.components.ZestioPrimaryButton
import com.zestio.core.ui.components.ZestioProgressRing
import com.zestio.core.ui.components.ZestioTopBar
import com.zestio.core.ui.theme.ZestioBackground
import com.zestio.core.ui.theme.ZestioBorder
import com.zestio.core.ui.theme.ZestioPrimary
import com.zestio.core.ui.theme.ZestioPrimaryContainer
import com.zestio.core.ui.theme.ZestioSecondary
import com.zestio.core.ui.theme.ZestioSuccess
import com.zestio.core.ui.theme.ZestioSurface
import com.zestio.core.ui.theme.ZestioWarning
import com.zestio.core.ui.theme.ZestioTextHint
import com.zestio.core.ui.theme.ZestioTertiary
import com.zestio.core.ui.theme.ZestioTextPrimary
import com.zestio.core.ui.theme.ZestioTextSecondary
import com.zestio.core.ui.theme.ZestioTheme
import com.zestio.feature.trainee.domain.Exercise
import com.zestio.feature.trainee.domain.ExerciseSet

@Composable
fun WorkoutPlayerScreen(
    onBack: () -> Unit = {},
    viewModel: WorkoutViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    if (uiState.isLoading) {
        ZestioLoadingScreen()
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = ZestioBackground,
            topBar = {
                Column {
                    ZestioTopBar(
                        title = uiState.workout?.name ?: "Workout",
                        onBackClick = onBack
                    )
                    LinearProgressIndicator(
                        progress = { uiState.progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp),
                        color = ZestioPrimary,
                        trackColor = ZestioPrimary.copy(alpha = 0.2f)
                    )
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ZestioBackground)
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Exercise header
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.currentExercise?.let { exercise ->
                        ExerciseHeader(
                            exercise = exercise,
                            index = uiState.currentExerciseIndex,
                            total = uiState.exercises.size
                        )
                    }
                }

                // Sets table
                item {
                    uiState.currentExercise?.let { exercise ->
                        SetsTable(
                            exercise = exercise,
                            exerciseIndex = uiState.currentExerciseIndex,
                            onCompleteSet = { setIndex ->
                                viewModel.completeSet(uiState.currentExerciseIndex, setIndex)
                            }
                        )
                    }
                }

                // Complete Set button
                item {
                    uiState.currentExercise?.let { exercise ->
                        val nextIncompleteSet =
                            exercise.sets.indexOfFirst { !it.isCompleted }
                        ZestioPrimaryButton(
                            text = if (nextIncompleteSet >= 0) "Complete Set ${nextIncompleteSet + 1}" else "All Sets Done ✓",
                            onClick = {
                                if (nextIncompleteSet >= 0) {
                                    viewModel.completeSet(
                                        uiState.currentExerciseIndex,
                                        nextIncompleteSet
                                    )
                                }
                            },
                            enabled = nextIncompleteSet >= 0,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Navigation controls
                item {
                    ExerciseNavigation(
                        currentIndex = uiState.currentExerciseIndex,
                        total = uiState.exercises.size,
                        onPrevious = { viewModel.previousExercise() },
                        onNext = { viewModel.nextExercise() }
                    )
                }

                // Form cues
                item {
                    uiState.currentExercise?.let { exercise ->
                        if (exercise.formCues.isNotEmpty()) {
                            FormCuesCard(cues = exercise.formCues)
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Rest Timer Overlay
        AnimatedVisibility(
            visible = uiState.isResting,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            RestTimerOverlay(
                secondsRemaining = uiState.restSecondsRemaining,
                totalSeconds = uiState.currentExercise?.restSeconds ?: 90,
                onSkip = { viewModel.skipRest() }
            )
        }
    }
}

@Composable
private fun ExerciseHeader(exercise: Exercise, index: Int, total: Int) {
    val illustrationColor = muscleGroupColor(exercise.muscleGroup)
    Column(modifier = Modifier.fillMaxWidth()) {
        // Exercise illustration panel — color coded per muscle group
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(illustrationColor.copy(alpha = 0.13f)),
            contentAlignment = Alignment.Center
        ) {
            when {
                exercise.videoResId != null -> {
                    ExerciseVideoPlayer(
                        videoResId = exercise.videoResId,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                }
                exercise.imageResId != null -> {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = exercise.imageResId),
                        contentDescription = exercise.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .padding(horizontal = 16.dp)
                    )
                }
                else -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(text = exercise.imageEmoji, fontSize = 72.sp)
                        if (exercise.movementHint.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = exercise.movementHint,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = illustrationColor,
                                    fontWeight = FontWeight.Medium
                                ),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }
            // Counter badge top-right
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = illustrationColor.copy(alpha = 0.20f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = "${index + 1}/$total",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = illustrationColor,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = illustrationColor.copy(alpha = 0.15f)
            ) {
                Text(
                    text = exercise.muscleGroup,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = illustrationColor,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = exercise.name,
            style = MaterialTheme.typography.headlineSmall.copy(
                fontWeight = FontWeight.Bold,
                color = ZestioTextPrimary,
                fontSize = 26.sp
            )
        )
        Text(
            text = "Rest: ${exercise.restSeconds}s between sets",
            style = MaterialTheme.typography.labelMedium.copy(color = ZestioTextSecondary),
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun ExerciseVideoPlayer(videoResId: Int, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                val uri = Uri.parse("android.resource://${ctx.packageName}/$videoResId")
                setVideoURI(uri)
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                    mp.start()
                }
            }
        },
        modifier = modifier
    )
}

private fun muscleGroupColor(muscleGroup: String): androidx.compose.ui.graphics.Color {
    return when {
        muscleGroup.contains("Chest", ignoreCase = true) -> ZestioPrimary
        muscleGroup.contains("Shoulder", ignoreCase = true) ||
            muscleGroup.contains("Delt", ignoreCase = true) -> ZestioSecondary
        muscleGroup.contains("Back", ignoreCase = true) ||
            muscleGroup.contains("Lat", ignoreCase = true) -> ZestioSuccess
        muscleGroup.contains("Leg", ignoreCase = true) ||
            muscleGroup.contains("Quad", ignoreCase = true) ||
            muscleGroup.contains("Hamstring", ignoreCase = true) -> ZestioWarning
        muscleGroup.contains("Arm", ignoreCase = true) ||
            muscleGroup.contains("Bicep", ignoreCase = true) ||
            muscleGroup.contains("Tricep", ignoreCase = true) -> ZestioTertiary
        else -> ZestioPrimary
    }
}

@Composable
private fun SetsTable(
    exercise: Exercise,
    exerciseIndex: Int,
    onCompleteSet: (Int) -> Unit
) {
    ZestioCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Set",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
                    modifier = Modifier.weight(0.8f)
                )
                Text(
                    text = "Target",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
                    modifier = Modifier.weight(2f)
                )
                Text(
                    text = "Done",
                    style = MaterialTheme.typography.labelSmall.copy(color = ZestioTextHint),
                    modifier = Modifier.weight(1.5f)
                )
                Spacer(modifier = Modifier.width(36.dp))
            }
            HorizontalDivider(color = ZestioBorder, modifier = Modifier.padding(vertical = 8.dp))
            exercise.sets.forEachIndexed { setIndex, set ->
                SetRow(
                    set = set,
                    onComplete = { onCompleteSet(setIndex) }
                )
                if (setIndex < exercise.sets.size - 1) {
                    HorizontalDivider(
                        color = ZestioBorder.copy(alpha = 0.5f),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun SetRow(set: ExerciseSet, onComplete: () -> Unit) {
    val isCompleted = set.isCompleted
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${set.setNumber}",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) ZestioTextHint else ZestioTextPrimary
            ),
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = "${set.targetReps} × ${set.targetWeight.toInt()}kg",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if (isCompleted) ZestioTextHint else ZestioTextPrimary,
                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
            ),
            modifier = Modifier.weight(2f)
        )
        if (isCompleted) {
            Text(
                text = "${set.completedReps} × ${set.completedWeight?.toInt()}kg",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ZestioSuccess
                ),
                modifier = Modifier.weight(1.5f)
            )
        } else {
            Text(
                text = "—",
                style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextHint),
                modifier = Modifier.weight(1.5f)
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    if (isCompleted) ZestioSuccess.copy(alpha = 0.15f)
                    else ZestioPrimaryContainer
                )
                .clickable(enabled = !isCompleted, onClick = onComplete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Complete",
                tint = if (isCompleted) ZestioSuccess else ZestioTextHint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ExerciseNavigation(
    currentIndex: Int,
    total: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (currentIndex > 0) ZestioPrimaryContainer else ZestioSurface,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable(enabled = currentIndex > 0, onClick = onPrevious)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.ChevronLeft,
                    contentDescription = "Previous",
                    tint = if (currentIndex > 0) ZestioPrimary else ZestioTextHint,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Previous",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (currentIndex > 0) ZestioPrimary else ZestioTextHint,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (currentIndex < total - 1) ZestioPrimaryContainer else ZestioSurface,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .clickable(enabled = currentIndex < total - 1, onClick = onNext)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Next",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = if (currentIndex < total - 1) ZestioPrimary else ZestioTextHint,
                        fontWeight = FontWeight.SemiBold
                    )
                )
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = "Next",
                    tint = if (currentIndex < total - 1) ZestioPrimary else ZestioTextHint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FormCuesCard(cues: List<String>) {
    var expanded by remember { mutableStateOf(false) }

    ZestioCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = { expanded = !expanded }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lightbulb,
                        contentDescription = null,
                        tint = ZestioSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Form Cues",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = ZestioTextPrimary
                        )
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    tint = ZestioTextHint,
                    modifier = Modifier.size(20.dp)
                )
            }
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 12.dp)) {
                    cues.forEachIndexed { index, cue ->
                        Row(
                            modifier = Modifier.padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${index + 1}.",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ZestioPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            Text(
                                text = cue,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = ZestioTextSecondary
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestTimerOverlay(
    secondsRemaining: Int,
    totalSeconds: Int,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Text(
                text = "Rest",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = ZestioTextPrimary
                )
            )
            val progress = if (totalSeconds > 0) secondsRemaining.toFloat() / totalSeconds else 0f
            ZestioProgressRing(
                progress = progress,
                size = 180.dp,
                strokeWidth = 14.dp,
                color = ZestioSecondary,
                backgroundColor = ZestioSurface,
                value = "$secondsRemaining",
                label = "seconds"
            )
            Text(
                text = "Take a breather. Your muscles are recovering.",
                style = MaterialTheme.typography.bodyMedium.copy(color = ZestioTextSecondary),
                modifier = Modifier.padding(horizontal = 40.dp)
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ZestioSurface,
                modifier = Modifier
                    .width(160.dp)
                    .height(48.dp)
                    .clickable(onClick = onSkip)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Skip Rest →",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = ZestioSecondary,
                            fontWeight = FontWeight.SemiBold
                        )
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0A0A0F)
@Composable
private fun WorkoutPlayerScreenPreview() {
    ZestioTheme {
        WorkoutPlayerScreen()
    }
}
