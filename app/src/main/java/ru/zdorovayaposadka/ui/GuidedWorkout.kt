package ru.zdorovayaposadka.ui

import android.os.SystemClock
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.*
import java.util.Locale

/** Exercise -> short recovery -> next exercise; only whole-workout controls. */
@Composable
fun GuidedProgramScreen(
    program: Program,
    exercises: List<Exercise>,
    links: List<ProgramExercise>,
    voiceEnabled: Boolean = true,
    onToggleVoice: (Boolean) -> Unit = {},
    onBack: () -> Unit,
    onComplete: (Program, Int) -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val sequence = remember(program.id, exercises, links) {
        links.filter { it.programId == program.id }
            .sortedBy { it.position }
            .mapNotNull { link -> exercises.find { it.id == link.exerciseId } }
    }
    var started by rememberSaveable(program.id) { mutableStateOf(false) }
    var index by rememberSaveable(program.id) { mutableIntStateOf(0) }
    var resting by rememberSaveable(program.id) { mutableStateOf(false) }
    var remainingMs by rememberSaveable(program.id) { mutableLongStateOf(0L) }
    var running by rememberSaveable(program.id) { mutableStateOf(false) }
    var done by rememberSaveable(program.id) { mutableStateOf(false) }
    var saved by rememberSaveable(program.id) { mutableStateOf(false) }
    var exitConfirm by remember { mutableStateOf(false) }

    var halfwaySpoken by remember(program.id, index, resting) { mutableStateOf(false) }
    var fiveSecSpoken by remember(program.id, index, resting) { mutableStateOf(false) }
    var nextAnnounced by remember(program.id, index, resting) { mutableStateOf(false) }

    val visible = teachingIsVisible()
    val current = sequence.getOrNull(index)
    val next = sequence.getOrNull(index + 1)
    val exerciseSeconds = sequence.sumOf { it.duration }

    DisposableEffect(running) {
        view.keepScreenOn = running
        onDispose { view.keepScreenOn = false }
    }
    DisposableEffect(Unit) {
        onDispose { VoiceCoach.stop() }
    }

    LaunchedEffect(visible) { if (!visible) running = false }
    LaunchedEffect(running, visible, index, resting) {
        if (!running || !visible || current == null || done) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        while (running && visible && !done) {
            delay(100)
            val now = SystemClock.elapsedRealtime()
            remainingMs = (remainingMs - (now - last)).coerceAtLeast(0L)
            last = now
            val sec = ((remainingMs + 999) / 1000).toInt()
            if (voiceEnabled && remainingMs > 0L) {
                if (!resting) {
                    if (!halfwaySpoken && current.duration >= 25 && sec in 10..(current.duration / 2)) {
                        halfwaySpoken = true
                        VoiceCoach.play(context, R.raw.voice_halfway, interrupt = false)
                    }
                    if (!fiveSecSpoken && current.duration >= 20 && sec == 5) {
                        fiveSecSpoken = true
                        VoiceCoach.play(context, R.raw.voice_almost_done, interrupt = false)
                    }
                } else if (!nextAnnounced && next != null && sec <= 8) {
                    nextAnnounced = true
                    VoiceCoach.play(context, VoiceCoach.exercisePrompt(next.id), interrupt = false)
                }
            }
            if (remainingMs == 0L) {
                when {
                    resting -> {
                        index++
                        resting = false
                        remainingMs = sequence[index].duration * 1000L
                        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_start, interrupt = true)
                    }
                    next != null -> {
                        resting = true
                        remainingMs = 15_000L
                        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_rest, interrupt = true)
                    }
                    else -> {
                        done = true
                        running = false
                        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_program_done, interrupt = true)
                    }
                }
                break
            }
        }
    }
    LaunchedEffect(done) { if (done && !saved) { saved = true; onComplete(program, exerciseSeconds) } }

    if (exitConfirm) {
        AlertDialog(
            onDismissRequest = { exitConfirm = false },
            title = { Text("Завершить тренировку?") },
            text = { Text("Незавершённый комплекс не будет отмечен выполненным. При боли или ухудшении самочувствия остановись.") },
            confirmButton = { TextButton(onClick = { VoiceCoach.stop(); onBack() }) { Text("Завершить") } },
            dismissButton = { TextButton(onClick = { exitConfirm = false }) { Text("Остаться") } }
        )
    }

    androidx.activity.compose.BackHandler(enabled = started && !done) {
        running = false
        VoiceCoach.stop()
        exitConfirm = true
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(Modifier.weight(1f)) {
                BackHeader(program.title, onBack = {
                    if (started && !done) {
                        running = false
                        VoiceCoach.stop()
                        exitConfirm = true
                    } else {
                        VoiceCoach.stop()
                        onBack()
                    }
                })
            }
            IconButton(onClick = {
                val nextVoice = !voiceEnabled
                if (!nextVoice) VoiceCoach.stop()
                onToggleVoice(nextVoice)
            }) {
                Icon(
                    if (voiceEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                    contentDescription = if (voiceEnabled) "Выключить голос" else "Включить голос",
                    tint = if (voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        when {
            done -> {
                SurfaceCard(Modifier.fillMaxWidth()) {
                    Text("Комплекс завершён", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(6.dp))
                    Text("Отличная работа! Результат сохранён в истории активности.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                PrimaryButton("К программам", Modifier.fillMaxWidth()) {
                    VoiceCoach.stop()
                    onBack()
                }
            }
            !started -> {
                Text(program.description, style = MaterialTheme.typography.bodyLarge)
                Text(
                    "${sequence.size} упражнений · по 15 секунд отдыха между ними. Упражнения и голосовые подсказки сменяются автоматически.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                SurfaceCard(Modifier.fillMaxWidth()) {
                    Text(program.advice)
                    Spacer(Modifier.height(8.dp))
                    Text(program.warnings, color = MaterialTheme.colorScheme.error)
                }
                SurfaceCard(Modifier.fillMaxWidth()) {
                    Text("Состав комплекса", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    sequence.forEachIndexed { n, ex ->
                        Text(
                            "${n + 1}. ${ex.title} · ${ex.duration} сек",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
                SafetyNote()
                PrimaryButton("Начать тренировку", Modifier.fillMaxWidth(), enabled = sequence.isNotEmpty()) {
                    val first = sequence.first()
                    index = 0
                    resting = false
                    remainingMs = first.duration * 1000L
                    started = true
                    running = true
                    if (voiceEnabled) {
                        VoiceCoach.play(context, VoiceCoach.exercisePrompt(first.id), R.raw.voice_start, interrupt = true)
                    }
                }
            }
            current != null -> {
                Text(
                    if (resting) "Короткая пауза" else "Упражнение ${index + 1} из ${sequence.size}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
                val completed = sequence.take(index).sumOf { it.duration + 15 } + if (resting) current.duration else 0
                val total = (exerciseSeconds + (sequence.size - 1).coerceAtLeast(0) * 15).coerceAtLeast(1)
                val phaseLength = if (resting) 15 else current.duration
                val fraction = ((completed + phaseLength - remainingMs / 1000f) / total).coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())
                Text(if (resting) "Отдохни и смени положение" else current.title, style = MaterialTheme.typography.headlineMedium)
                val seconds = (remainingMs + 999) / 1000
                Text("%02d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60), style = MaterialTheme.typography.headlineLarge)
                if (!resting) {
                    AlinaExerciseDemo(current, active = running && visible)
                } else {
                    Text("Дыши спокойно. Не нужно торопиться. Следом: ${next?.title.orEmpty()}")
                }
                if (!resting) {
                    Text(current.instructions)
                    Text(current.warnings, color = MaterialTheme.colorScheme.error)
                }
                if (!running) {
                    Text(
                        "Тренировка на паузе. После выхода в фон продолжение только вручную.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (voiceEnabled) {
                    Text(
                        "Голосовые подсказки включены · экран не гаснет, телефон можно отложить",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                PrimaryButton(if (running) "Пауза тренировки" else "Продолжить тренировку", Modifier.fillMaxWidth()) {
                    running = !running
                    if (voiceEnabled) {
                        VoiceCoach.play(context, if (running) R.raw.voice_resume else R.raw.voice_pause, interrupt = true)
                    }
                }
                OutlinedButton(
                    onClick = {
                        running = false
                        VoiceCoach.stop()
                        exitConfirm = true
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Остановить тренировку") }
                if (next != null && !resting) {
                    Text("Далее: ${next.title}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
