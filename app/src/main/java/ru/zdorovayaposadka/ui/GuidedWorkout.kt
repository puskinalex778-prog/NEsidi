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

/** Explain/show first -> countdown -> 15s recovery with Ready button -> next exercise. */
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
    var preparing by rememberSaveable(program.id) { mutableStateOf(false) }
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

    fun beginExerciseCountdown() {
        preparing = false
        running = true
        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_start, interrupt = true)
    }

    fun advanceFromRestNow() {
        val targetIdx = index + 1
        val nextEx = sequence.getOrNull(targetIdx) ?: return
        index = targetIdx
        resting = false
        remainingMs = nextEx.duration * 1000L
        preparing = false
        running = true
        if (voiceEnabled) VoiceCoach.play(context, R.raw.voice_start, interrupt = true)
    }

    DisposableEffect(running, preparing) {
        view.keepScreenOn = running || preparing
        onDispose { view.keepScreenOn = false }
    }
    DisposableEffect(Unit) {
        onDispose { VoiceCoach.stop() }
    }

    LaunchedEffect(visible) { if (!visible) running = false }

    // Preparation phase: let Alina finish showing & explaining before the countdown starts.
    LaunchedEffect(started, preparing, index, visible, voiceEnabled) {
        val ex = sequence.getOrNull(index) ?: return@LaunchedEffect
        if (!started || !preparing || !visible || done) return@LaunchedEffect
        if (voiceEnabled) {
            VoiceCoach.play(
                context,
                VoiceCoach.exercisePrompt(ex.id),
                interrupt = true,
                onComplete = {
                    if (preparing && !done) {
                        beginExerciseCountdown()
                    }
                }
            )
        } else {
            delay(3500L)
            if (preparing && !done) {
                preparing = false
                running = true
            }
        }
    }

    LaunchedEffect(running, visible, index, resting, preparing) {
        if (!running || preparing || !visible || current == null || done) return@LaunchedEffect
        var last = SystemClock.elapsedRealtime()
        while (running && !preparing && visible && !done) {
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
                } else if (!nextAnnounced && next != null && sec <= 9) {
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
        preparing = false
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
                        preparing = false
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
                    "${sequence.size} упражнений · сначала показ движения, затем отсчёт и пауза 15 секунд между шагами.",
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
                    preparing = true
                    running = false
                }
            }
            current != null -> {
                Text(
                    when {
                        preparing -> "Показ движения · шаг ${index + 1} из ${sequence.size}"
                        resting -> "Пауза перед шагом ${index + 2} из ${sequence.size}"
                        else -> "Упражнение ${index + 1} из ${sequence.size}"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge
                )
                val completed = sequence.take(index).sumOf { it.duration + 15 } + if (resting) current.duration else 0
                val total = (exerciseSeconds + (sequence.size - 1).coerceAtLeast(0) * 15).coerceAtLeast(1)
                val phaseLength = if (resting) 15 else current.duration
                val fraction = ((completed + phaseLength - remainingMs / 1000f) / total).coerceIn(0f, 1f)
                LinearProgressIndicator(progress = { fraction }, modifier = Modifier.fillMaxWidth())

                Text(
                    when {
                        preparing -> current.title
                        resting -> "Следом: ${next?.title.orEmpty()}"
                        else -> current.title
                    },
                    style = MaterialTheme.typography.headlineMedium
                )

                val seconds = (remainingMs + 999) / 1000
                if (preparing) {
                    Text(
                        if (voiceEnabled) "Алина объясняет · отсчёт начнётся сразу после" else "Посмотри движение · отсчёт начнётся через пару секунд",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                } else {
                    Text(
                        "%02d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60),
                        style = MaterialTheme.typography.headlineLarge
                    )
                }

                if (!resting) {
                    AlinaExerciseDemo(current, active = running && visible)
                    Text(current.instructions)
                    Text(current.warnings, color = MaterialTheme.colorScheme.error)
                } else if (next != null) {
                    Text("Дыши спокойно. Переход сработает автоматически или нажми «Готов».")
                    AlinaExerciseDemo(next, active = false)
                }

                when {
                    preparing -> {
                        PrimaryButton("Готов — начать отсчёт", Modifier.fillMaxWidth()) {
                            beginExerciseCountdown()
                        }
                    }
                    resting -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            PrimaryButton("Готов", Modifier.weight(1f)) {
                                advanceFromRestNow()
                            }
                            OutlinedButton(
                                onClick = {
                                    running = !running
                                    if (voiceEnabled) {
                                        VoiceCoach.play(context, if (running) R.raw.voice_resume else R.raw.voice_pause, interrupt = true)
                                    }
                                },
                                modifier = Modifier.height(52.dp),
                                shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                            ) {
                                Text(if (running) "Пауза" else "Продолжить")
                            }
                        }
                    }
                    else -> {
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
                    }
                }

                OutlinedButton(
                    onClick = {
                        running = false
                        preparing = false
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
