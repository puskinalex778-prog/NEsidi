package ru.zdorovayaposadka.ui

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.SharedPreferences
import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.session.SessionController
import ru.zdorovayaposadka.session.SessionState
import ru.zdorovayaposadka.widget.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Updates only while displayed, with preference changes and resume reconciliation. */
@Composable private fun sessionSnapshot(): Pair<SessionState, Long> {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    var state by remember { mutableStateOf(SessionController.read(context)) }
    var remaining by remember { mutableLongStateOf(SessionController.remaining(context, state)) }
    var foreground by remember { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    DisposableEffect(context, owner) {
        val prefs = context.getSharedPreferences("work_session_v1", android.content.Context.MODE_PRIVATE)
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> state = SessionController.read(context) }
        prefs.registerOnSharedPreferenceChangeListener(listener)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                foreground = true
                SessionController.reconcile(context)
                state = SessionController.read(context)
            } else if (event == Lifecycle.Event.ON_STOP) foreground = false
        }
        owner.lifecycle.addObserver(observer)
        SessionController.reconcile(context)
        state = SessionController.read(context)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(listener); owner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state, foreground) {
        remaining = SessionController.remaining(context, state)
        while (foreground && state.timed) {
            remaining = SessionController.remaining(context, state)
            if (remaining == 0L) { SessionController.reconcile(context); break }
            delay(1000)
        }
    }
    return state to remaining
}

@Composable fun WorkSessionCard(requestNotifications: () -> Unit, onSettings: () -> Unit, onExercises: () -> Unit, compact: Boolean = false, voiceEnabled: Boolean = true) {
    val context = LocalContext.current
    val (state, remaining) = sessionSnapshot()
    var lastPhase by remember { mutableStateOf(state.phase) }
    var testStatus by remember { mutableStateOf("") }
    val notificationsOn = NotificationManagerCompat.from(context).areNotificationsEnabled()
    val muted = SessionController.isMuted(context)
    val signalReady = notificationsOn && !muted
    LaunchedEffect(state.phase, voiceEnabled) {
        if (voiceEnabled && lastPhase != state.phase) {
            when {
                lastPhase == SessionState.WORK && state.phase == SessionState.DUE ->
                    VoiceCoach.play(context, R.raw.voice_break_due, interrupt = true)
                lastPhase == SessionState.REST && state.phase == SessionState.READY ->
                    VoiceCoach.play(context, R.raw.voice_break_done, interrupt = true)
            }
        }
        lastPhase = state.phase
    }
    val title = when (state.phase) {
        SessionState.WORK -> "Рабочий блок идёт"
        SessionState.DUE -> "Пора сделать перерыв"
        SessionState.REST -> "Сейчас — время движения"
        SessionState.READY -> "Как прошла пауза?"
        else -> "Начать рабочий блок"
    }
    SurfaceCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Рабочий ритм · ${state.workMinutes}/${state.breakMinutes} мин", Modifier.weight(1f), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
            if (compact) IconButton(onClick = onSettings) { Icon(Icons.Outlined.Tune, "Настройки ритма") }
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(6.dp))
        if (state.timed) {
            val seconds = (remaining + 999) / 1000
            Text("%02d:%02d".format(Locale.ROOT, seconds / 60, seconds % 60), color = MaterialTheme.colorScheme.primary,
                fontSize = if (compact) 38.sp else 48.sp, fontWeight = FontWeight.Bold)
            Text(if (state.phase == SessionState.WORK) "до перерыва · затем ${state.breakMinutes} мин движения" else "до окончания паузы", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else Text(when (state.phase) {
            SessionState.DUE -> "Встань, пройдись и смени положение. Разминка — по самочувствию."
            SessionState.READY -> "Следующий рабочий отсчёт начнётся только по твоему нажатию."
            else -> "Напомним сделать перерыв через ${state.workMinutes} минут."
        }, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(
                    if (signalReady) Icons.Outlined.NotificationsActive else Icons.Outlined.NotificationsOff,
                    contentDescription = null,
                    tint = if (signalReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        !notificationsOn -> "Уведомления выкл."
                        muted -> "Тихий режим"
                        else -> "Уведомления вкл."
                    },
                    color = if (signalReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(
                onClick = {
                    if (!notificationsOn) requestNotifications()
                    testStatus = SessionController.sendTestSignal(context)
                },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text("Проверить сигнал")
            }
        }
        if (testStatus.isNotBlank()) {
            Text(
                testStatus,
                color = if (signalReady) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(4.dp))
        }
        Spacer(Modifier.height(8.dp))
        val action = when (state.phase) {
            SessionState.WORK, SessionState.DUE -> SessionState.TAKE_BREAK
            SessionState.REST, SessionState.READY -> SessionState.RESUME
            else -> SessionState.START
        }
        PrimaryButton(when (state.phase) {
            SessionState.WORK, SessionState.DUE -> "Начать перерыв"
            SessionState.REST, SessionState.READY -> "Я снова работаю"
            else -> "Начать рабочий блок"
        }, Modifier.fillMaxWidth()) {
            requestNotifications()
            SessionController.act(context, action)
            if (voiceEnabled && (action == SessionState.START || action == SessionState.RESUME)) {
                VoiceCoach.play(context, R.raw.voice_work_start, interrupt = true)
            }
        }
        if (state.phase != SessionState.IDLE) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = onExercises) { Text("К упражнениям") }
                if (state.phase == SessionState.DUE) TextButton(onClick = { SessionController.act(context, SessionState.SNOOZE) }) { Text("Ещё 5 минут") }
                else TextButton(onClick = { SessionController.act(context, SessionState.STOP) }) { Text("Завершить") }
            }
            if (state.phase == SessionState.DUE) TextButton(onClick = { SessionController.act(context, SessionState.STOP) }) { Text("Закончить рабочую сессию") }
        }
        if (!compact) Text("Сессия запускается вручную. После перерыва автоматического старта нет.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable fun WorkSessionScreen(onBack: () -> Unit, onExercises: () -> Unit, requestNotifications: () -> Unit, voiceEnabled: Boolean = true) {
    val context = LocalContext.current
    val (state, _) = sessionSnapshot()
    var message by remember { mutableStateOf("") }
    var clock by remember { mutableStateOf(LocalTime.now()) }
    LaunchedEffect(Unit) { while (true) { clock = LocalTime.now(); delay(15_000) } }
    val manager = context.getSystemService(AppWidgetManager::class.java)
    fun pin(type: Class<*>) {
        message = if (manager.isRequestPinAppWidgetSupported) {
            if (manager.requestPinAppWidget(ComponentName(context, type), null, null)) "Подтверди добавление виджета в окне рабочего стола." else "Добавь виджет через меню рабочего стола: Виджеты → Здоровая посадка."
        } else "Зажми пустое место на рабочем столе → Виджеты → Здоровая посадка."
    }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { BackHeader("Рабочий ритм", onBack); Text("Меньше неподвижности. Больше заботы о себе.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item { WorkSessionCard(requestNotifications, onSettings = {}, onExercises = onExercises, voiceEnabled = voiceEnabled) }
        item { SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Продолжительность", style = MaterialTheme.typography.titleLarge)
            Text("Новые значения применятся к следующему отсчёту.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(12.dp)); Text("Работа: ${state.workMinutes} минут", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(25, 45, 60).forEach { minutes ->
                FilterChip(selected = state.workMinutes == minutes, onClick = { SessionController.configure(context, minutes, state.breakMinutes) }, label = { Text("$minutes мин") })
            } }
            Text("Перерыв: ${state.breakMinutes} мин", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf(2, 3, 5).forEach { minutes ->
                FilterChip(selected = state.breakMinutes == minutes, onClick = { SessionController.configure(context, state.workMinutes, minutes) }, label = { Text("$minutes мин") })
            } }
        } }
        item { SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Уведомления", style = MaterialTheme.typography.titleLarge)
            Text(if (NotificationManagerCompat.from(context).areNotificationsEnabled()) "Разрешены в системе. Проверь также тихий режим в настройках напоминаний." else "Выключены. Отсчёт работает, но без разрешения уведомление не появится.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = {
                context.startActivity(android.content.Intent(android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName))
            }) { Text("Настроить уведомления") }
            Text("Android может задерживать сигнал в энергосберегающем режиме. После принудительной остановки приложения открой его заново.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        } }
        item { SectionHeading("Виджеты рабочего стола") }
        item { SurfaceCard(Modifier.fillMaxWidth()) {
            Text(clock.format(DateTimeFormatter.ofPattern("HH:mm")), fontSize = 44.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text("Часы и рабочий ритм", style = MaterialTheme.typography.titleLarge)
            Text("Текущее время, отсчёт до перерыва, управление сессией и упражнения.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { pin(WorkClockWidget::class.java) }) { Text("Добавить виджет с часами") }
        } }
        item { SurfaceCard(Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.NotificationsActive, null, tint = MaterialTheme.colorScheme.primary)
            Text("Напоминание о перерыве", style = MaterialTheme.typography.titleLarge)
            Text("Крупная кнопка старта, обратный отсчёт, перерыв и отсрочка.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { pin(WorkReminderWidget::class.java) }) { Text("Добавить напоминание") }
        } }
        item { SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Компактный ритм", style = MaterialTheme.typography.titleLarge)
            Text("Небольшой виджет с таймером и основной кнопкой. Нажми на заголовок, чтобы открыть управление.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = { pin(WorkCompactWidget::class.java) }) { Text("Добавить компактный виджет") }
        } }
        if (message.isNotBlank()) item { Text(message, color = MaterialTheme.colorScheme.primary) }
        item { Text("Все виджеты управляют одной сессией. Их можно добавить и через меню «Виджеты» на рабочем столе. Размер зависит от лаунчера.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item { SafetyNote() }
    }
}

@Composable fun SafetyNote() {
    SurfaceCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(Icons.Outlined.HealthAndSafety, null, tint = MaterialTheme.colorScheme.error)
            Column {
                Text("Забота, а не лечение", style = MaterialTheme.typography.titleMedium)
                Text("Приложение не ставит диагнозы и не заменяет врача. При заболеваниях согласуй упражнения со специалистом. При боли или головокружении остановись.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
