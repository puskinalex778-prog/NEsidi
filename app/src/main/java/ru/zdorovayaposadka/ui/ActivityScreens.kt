package ru.zdorovayaposadka.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExerciseScreen(
    exercise: Exercise,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onFavorite: (Boolean) -> Unit,
    onStart: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Назад") }
            Text(exercise.category, Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            IconButton(onClick = { onFavorite(isFavorite) }) {
                Icon(
                    if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    "Избранное",
                    tint = if (isFavorite) Coral else MaterialTheme.colorScheme.primary
                )
            }
        }
        AlinaExerciseDemo(exercise, Modifier.fillMaxWidth())
        Text(exercise.title, style = MaterialTheme.typography.headlineMedium)
        Text(exercise.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Tag("${exercise.duration} сек")
            Tag(exercise.repetitions)
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Как выполнять", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Text(exercise.instructions)
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Info, null, tint = Coral)
            Spacer(Modifier.height(6.dp))
            Text("Важно", style = MaterialTheme.typography.titleMedium)
            Text(exercise.warnings, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        PrimaryButton("Начать упражнение", Modifier.fillMaxWidth(), onClick = onStart)
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun Countdown(
    exercise: Exercise,
    voiceEnabled: Boolean,
    onFinished: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val duration = exercise.duration
    var remaining by remember(duration) { mutableIntStateOf(duration) }
    var running by remember(duration) { mutableStateOf(false) }
    var preparing by remember(duration) { mutableStateOf(false) }
    var deadline by remember(duration) { mutableLongStateOf(0L) }
    var halfwaySpoken by remember(duration) { mutableStateOf(false) }
    var fiveSecSpoken by remember(duration) { mutableStateOf(false) }

    fun startCountdownNow(withStartVoice: Boolean) {
        preparing = false
        deadline = SystemClock.elapsedRealtime() + remaining * 1000L
        running = true
        if (voiceEnabled && withStartVoice) {
            VoiceCoach.play(context, R.raw.voice_start, interrupt = true)
        }
    }

    DisposableEffect(running, preparing) {
        view.keepScreenOn = running || preparing
        onDispose { view.keepScreenOn = false }
    }
    DisposableEffect(Unit) {
        onDispose { VoiceCoach.stop() }
    }

    LaunchedEffect(running, deadline) {
        while (running && remaining > 0) {
            remaining = ((deadline - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
            if (voiceEnabled && running) {
                if (!halfwaySpoken && duration >= 25 && remaining in 10..(duration / 2)) {
                    halfwaySpoken = true
                    VoiceCoach.play(context, R.raw.voice_halfway, interrupt = false)
                }
                if (!fiveSecSpoken && duration >= 20 && remaining == 5) {
                    fiveSecSpoken = true
                    VoiceCoach.play(context, R.raw.voice_almost_done, interrupt = false)
                }
            }
            if (remaining == 0) {
                running = false
                if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_exercise_done, interrupt = true)
                onFinished()
                break
            }
            delay(200)
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ProgressRing(remaining.toFloat() / duration, Modifier.size(206.dp)) {
            AnimatedContent(remaining, label = "seconds") { value ->
                Text("%02d:%02d".format(value / 60, value % 60), style = MaterialTheme.typography.headlineLarge)
            }
        }
        if (preparing) {
            Spacer(Modifier.height(10.dp))
            Text("Алина объясняет движение…", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodyMedium)
        }
        Spacer(Modifier.height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                preparing -> {
                    Button(onClick = { startCountdownNow(withStartVoice = true) }) { Text("Готов") }
                }
                running -> {
                    OutlinedButton(onClick = {
                        remaining = ((deadline - SystemClock.elapsedRealtime() + 999) / 1000).toInt().coerceAtLeast(0)
                        running = false
                        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_pause, interrupt = true)
                    }) { Text("Пауза") }
                }
                else -> {
                    Button(
                        onClick = {
                            val isFreshStart = remaining == duration
                            if (isFreshStart) {
                                halfwaySpoken = false
                                fiveSecSpoken = false
                                if (voiceEnabled) {
                                    preparing = true
                                    VoiceCoach.play(
                                        context,
                                        VoiceCoach.exercisePrompt(exercise.id),
                                        interrupt = true,
                                        onComplete = {
                                            if (preparing) startCountdownNow(withStartVoice = true)
                                        }
                                    )
                                } else {
                                    startCountdownNow(withStartVoice = false)
                                }
                            } else {
                                startCountdownNow(withStartVoice = false)
                                if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_resume, interrupt = true)
                            }
                        },
                        enabled = remaining > 0
                    ) { Text(if (remaining == duration) "Старт" else "Продолжить") }
                }
            }
            OutlinedButton(onClick = {
                running = false
                preparing = false
                remaining = duration
                halfwaySpoken = false
                fiveSecSpoken = false
                VoiceCoach.stop()
            }) { Text("Сначала") }
        }
    }
}

@Composable
fun TimerScreen(
    exercise: Exercise,
    voiceEnabled: Boolean = true,
    onToggleVoice: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    var finished by remember(exercise.id) { mutableStateOf(false) }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f)) {
                BackHeader("Таймер", onBack = { VoiceCoach.stop(); onBack() })
            }
            IconButton(onClick = {
                val next = !voiceEnabled
                if (!next) VoiceCoach.stop()
                onToggleVoice(next)
            }) {
                Icon(
                    if (voiceEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                    contentDescription = if (voiceEnabled) "Выключить голос" else "Включить голос",
                    tint = if (voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Text(exercise.title, style = MaterialTheme.typography.titleLarge)
        AlinaExerciseDemo(exercise, Modifier.fillMaxWidth())
        Spacer(Modifier.height(6.dp))
        Countdown(exercise, voiceEnabled) { finished = true }
        if (voiceEnabled) {
            Text(
                "Голосовые подсказки включены · экран не гаснет во время таймера",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Подсказка", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(exercise.instructions, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        AnimatedVisibility(finished) {
            PrimaryButton("Отметить выполненным", Modifier.fillMaxWidth(), onClick = onComplete)
        }
        TextButton(
            onClick = { VoiceCoach.stop(); onBack() },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) { Text("Отменить") }
    }
}

@Composable
fun ProgramsScreen(programs: List<Program>, onBack: () -> Unit, onOpen: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackHeader("Программы", onBack); Text("Последовательности для комфортного движения", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(programs, key = { it.id }) { program ->
            SurfaceCard(Modifier.fillMaxWidth(), onClick = { onOpen(program.id) }, contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(programArtwork(program.id)),
                        "Иллюстрация программы ${program.title}",
                        Modifier.size(76.dp).clip(RoundedCornerShape(16.dp)).background(Color(0xFFF6F2EA)),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(program.title, style = MaterialTheme.typography.titleMedium)
                        Text(program.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(4.dp))
                        Text("${program.duration} мин", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
                }
            }
        }
    }
}

@Composable
fun ProgramScreen(
    program: Program,
    exercises: List<Exercise>,
    links: List<ProgramExercise>,
    voiceEnabled: Boolean = true,
    onToggleVoice: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onExercise: (String) -> Unit,
    onComplete: (Program, Int) -> Unit
) {
    GuidedProgramScreen(program, exercises, links, voiceEnabled, onToggleVoice, onBack, onComplete)
}
