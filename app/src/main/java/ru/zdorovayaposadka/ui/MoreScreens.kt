package ru.zdorovayaposadka.ui

import android.app.TimePickerDialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.Preferences
import ru.zdorovayaposadka.data.Reminder

@Composable
fun ProfileScreen(
    prefs: Preferences,
    reminders: List<Reminder> = emptyList(),
    onNavigate: (String) -> Unit,
    setName: (String) -> Unit,
    setTheme: (String) -> Unit,
    setReduceMotion: (Boolean) -> Unit,
    setVoiceEnabled: (Boolean) -> Unit = {}
) {
    var showNameDialog by remember { mutableStateOf(false) }
    val activeReminders = reminders.count { it.enabled }
    val reminderSummary = when {
        prefs.quietMode -> "Тихий режим включён"
        activeReminders > 0 -> "Активно: $activeReminders"
        else -> "Не настроены"
    }
    val themeOptions = listOf("system" to "Система", "light" to "Светлая", "dark" to "Тёмная")
    val currentThemeIndex = themeOptions.indexOfFirst { it.first == prefs.theme }.coerceAtLeast(0)

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Text("Профиль", style = MaterialTheme.typography.headlineLarge)
            Text("Персональные настройки и материалы", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // User Profile Header Card
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val initial = prefs.name.trim().firstOrNull()?.uppercaseChar()?.toString()
                    Box(
                        Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (initial != null) {
                            Text(
                                initial,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.Outlined.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            prefs.name.ifBlank { "Ваш профиль" },
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            if (prefs.name.isBlank()) "Добавьте имя для приветствия" else "Локальный профиль на устройстве",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    FilledTonalIconButton(onClick = { showNameDialog = true }) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Изменить имя")
                    }
                }
            }
        }

        // Rhythm & Reminders
        item { SectionHeading("Ритм и настройки") }
        item {
            SurfaceCard(Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                GroupedRow(
                    title = "Рабочий ритм и виджеты",
                    subtitle = "Таймер перерывов и виджеты рабочего стола",
                    icon = Icons.Outlined.Schedule,
                    onClick = { onNavigate("session") }
                )
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow(
                    title = "Напоминания",
                    subtitle = reminderSummary,
                    icon = Icons.Outlined.Notifications,
                    onClick = { onNavigate("reminders") }
                )
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow(
                    title = "Мои цели",
                    subtitle = "Дневной план шагов и разминок",
                    icon = Icons.Outlined.Flag,
                    onClick = { onNavigate("goals") }
                )
            }
        }

        // Appearance & Accessibility
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Тема оформления", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                SegmentedTabs(
                    options = themeOptions.map { it.second },
                    selectedIndex = currentThemeIndex,
                    onSelect = { setTheme(themeOptions[it].first) }
                )
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Голосовой помощник Алины", style = MaterialTheme.typography.titleMedium)
                        Text("Озвучка знакомства, упражнений и команд в наушниках", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = prefs.voiceEnabled, onCheckedChange = setVoiceEnabled)
                }
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Меньше анимаций", style = MaterialTheme.typography.titleMedium)
                        Text("Спокойный интерфейс без лишнего движения", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = prefs.reduceMotion, onCheckedChange = setReduceMotion)
                }
            }
        }

        // Knowledge & Practice
        item { SectionHeading("Обучение и материалы") }
        item {
            SurfaceCard(Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                GroupedRow("Знакомство с приложением", "Повторить краткий обзор", Icons.Outlined.School) { onNavigate("onboarding") }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow("Школа спины", "Позвоночник простыми словами", Icons.Outlined.MenuBook) { onNavigate("spine-school") }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow("Наглядный гид", "Рабочее место и комфорт", Icons.Outlined.Desk) { onNavigate("guide") }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow("Программы разминки", "Готовые комплексы на 4–6 мин", Icons.Outlined.AutoAwesomeMotion) { onNavigate("programs") }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow("Самомассаж", "Лёгкие приёмы для отдыха", Icons.Outlined.Spa) { onNavigate("massage") }
                HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                GroupedRow("Видеотека", "Обучающие ролики NHS inform", Icons.Outlined.SmartDisplay) { onNavigate("videos") }
            }
        }

        // App Info
        item {
            SurfaceCard(Modifier.fillMaxWidth(), contentPadding = 8.dp) {
                GroupedRow("О приложении и приватность", "Версия 1.4.0 · источники и дисклеймер", Icons.Outlined.Info) { onNavigate("privacy") }
            }
        }
    }

    if (showNameDialog) {
        var draft by remember(prefs.name) { mutableStateOf(prefs.name) }
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text("Как к вам обращаться?") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text("Имя") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    setName(draft)
                    showNameDialog = false
                }) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun GroupedRow(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) {
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private data class Massage(val part: String, val title: String, val time: String, val art: Int, val steps: String, val safety: String)

private val massages = listOf(
    Massage("Шея", "Лёгкое поглаживание боковой поверхности", "2 минуты", R.drawable.massage_neck, "Сядьте удобно. Подушечками пальцев мягко поглаживайте мышцы сбоку шеи сверху вниз. Не давите на переднюю поверхность шеи и позвоночник. Повторите с другой стороны.", "Не выполняйте при травме, воспалении, необычной боли или головокружении."),
    Massage("Плечи", "Мягкое разминание надплечий", "2–3 минуты", R.drawable.massage_shoulders, "Ладонью мягко погладьте область между шеей и плечом. Можно сделать несколько лёгких круговых движений без сильного давления.", "Избегайте области повреждений кожи и болезненных участков."),
    Massage("Спина", "Поглаживание верхней части спины", "2 минуты", R.drawable.massage_lower_back, "Положите ладонь на доступную часть верхней спины и мягко проведите по мышцам. Не нажимайте на позвонки.", "При выраженной боли или онемении обратитесь к врачу."),
    Massage("Поясница", "Тёплые ладони на пояснице", "1–2 минуты", R.drawable.massage_lower_back, "Положите ладони по бокам от позвоночника на поясницу. Мягко поглаживайте область без интенсивного давления.", "Не используйте при острой боли, травме, воспалении или высокой температуре."),
    Massage("Кисти", "Мягкое поглаживание ладоней", "2 минуты", R.drawable.massage_hands, "Погладьте одну ладонь большим пальцем другой руки, затем мягко разотрите пальцы от основания к кончикам. Повторите с другой рукой.", "Не выполняйте при свежей травме, отёке или воспалении.")
)

@Composable
fun MassageScreen(onBack: () -> Unit) {
    var chosen by remember { mutableStateOf<Massage?>(null) }
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BackHeader("Самомассаж", onBack, subtitle = "Нежные приёмы для короткой паузы")
            Spacer(Modifier.height(6.dp))
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Без сильного давления", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Прекратите при боли или дискомфорте. Избегайте давления на позвоночник и переднюю поверхность шеи.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        items(massages) { item ->
            SurfaceCard(Modifier.fillMaxWidth(), onClick = { chosen = if (chosen == item) null else item }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(item.art),
                        contentDescription = item.title,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.part, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(item.time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(if (chosen == item) Icons.Outlined.ExpandLess else Icons.Outlined.ExpandMore, null)
                }
                if (chosen == item) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    Spacer(Modifier.height(12.dp))
                    Image(
                        painter = painterResource(item.art),
                        contentDescription = item.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(12.dp))
                    Text("Как выполнять", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(item.steps)
                    Spacer(Modifier.height(8.dp))
                    Text("Когда не делать", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(4.dp))
                    Text(item.safety, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

private data class Video(val title: String, val category: String, val description: String, val id: String)

private val videos = listOf(
    Video("Плавный поворот головы", "Шея", "NHS inform · демонстрация мягкого движения", "eme0i13WgTk"),
    Video("Наклон головы вперёд", "Шея", "NHS inform · краткая демонстрация", "U8MQ_NHhd38"),
    Video("Движение плеча", "Плечи", "NHS inform · демонстрация движения", "MtBLFOQnazg")
)

@Composable
fun VideosScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            BackHeader("Видеотека", onBack)
            Text(
                "Ролики NHS inform открываются в YouTube или браузере. Для просмотра нужен интернет.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(videos) { video ->
            SurfaceCard(Modifier.fillMaxWidth(), onClick = {
                val uri = Uri.parse("https://www.youtube.com/watch?v=${video.id}")
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri).setPackage("com.google.android.youtube"))
                } catch (_: ActivityNotFoundException) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                }
            }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF6F2EA))
                    ) {
                        Image(
                            painterResource(exerciseArtwork(if (video.category == "Плечи") "shoulder_roll" else "neck_turn")),
                            contentDescription = "Раздел: ${video.category}",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        Icon(
                            Icons.Outlined.PlayCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(video.category, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                        Text(video.title, style = MaterialTheme.typography.titleMedium)
                        Text(video.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Outlined.OpenInNew, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun RemindersScreen(
    reminders: List<Reminder>,
    quietMode: Boolean,
    onBack: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: (Reminder) -> Unit,
    onQuiet: (Boolean) -> Unit,
    requestPermission: () -> Unit
) {
    val context = LocalContext.current
    var editing by remember { mutableStateOf<Reminder?>(null) }
    var adding by remember { mutableStateOf(false) }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackHeader("Напоминания", onBack, subtitle = "Настройте удобные часы для перерывов") }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Тихий режим", style = MaterialTheme.typography.titleMedium)
                        Text("Временно отключить все уведомления", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(quietMode, onQuiet)
                }
            }
        }
        items(reminders, key = { it.id }) { item ->
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Alarm, null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).clickable { editing = item }) {
                        Text(item.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "%02d:%02d · %s".format(
                                item.hour,
                                item.minute,
                                if (item.repeatDays == "1,2,3,4,5,6,7") "Каждый день" else "Выбранные дни"
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(item.enabled, { enabled ->
                        onSave(item.copy(enabled = enabled))
                        if (enabled) requestPermission()
                    })
                }
                Row {
                    TextButton(onClick = { editing = item }) { Text("Изменить") }
                    TextButton(onClick = { onDelete(item) }) { Text("Удалить", color = MaterialTheme.colorScheme.error) }
                }
            }
        }
        item { PrimaryButton("Добавить напоминание", Modifier.fillMaxWidth()) { adding = true } }
        item {
            Text(
                "Уведомления могут приходить с небольшой задержкой при включённом режиме энергосбережения Android.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }

    if (editing != null || adding) {
        val original = editing ?: Reminder(title = "Пора подвигаться", type = "break", hour = 11, minute = 0, repeatDays = "1,2,3,4,5,6,7", enabled = true)
        var title by remember(original.id, adding) { mutableStateOf(original.title) }
        var hour by remember(original.id, adding) { mutableIntStateOf(original.hour) }
        var minute by remember(original.id, adding) { mutableIntStateOf(original.minute) }
        var days by remember(original.id, adding) { mutableStateOf(original.repeatDays.split(",").mapNotNull { it.toIntOrNull() }.toSet()) }

        AlertDialog(
            onDismissRequest = { editing = null; adding = false },
            title = { Text(if (adding) "Новое напоминание" else "Изменить напоминание") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Название") }, singleLine = true)
                    OutlinedButton(onClick = { TimePickerDialog(context, { _, h, m -> hour = h; minute = m }, hour, minute, true).show() }) {
                        Text("Время  %02d:%02d".format(hour, minute))
                    }
                    Text("Повторять по дням", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс").forEachIndexed { i, label ->
                            val active = i + 1 in days
                            Box(
                                Modifier
                                    .size(35.dp)
                                    .background(
                                        if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { days = if (active) days - (i + 1) else days + (i + 1) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    label,
                                    color = if (active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSave(original.copy(title = title.trim(), hour = hour, minute = minute, repeatDays = days.sorted().joinToString(","), enabled = true))
                        requestPermission()
                        editing = null
                        adding = false
                    },
                    enabled = title.isNotBlank() && days.isNotEmpty()
                ) { Text("Сохранить") }
            },
            dismissButton = {
                TextButton(onClick = { editing = null; adding = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
fun LegalScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        BackHeader("О приложении", onBack)
        SurfaceCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogoMark(size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Здоровая посадка", style = MaterialTheme.typography.titleLarge)
                    Text("Версия 1.4.0 · помощник для перерывов и движения", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Профилактический характер", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
            Spacer(Modifier.height(4.dp))
            Text("Материалы носят информационный и профилактический характер. Приложение не является медицинским изделием, не ставит диагноз и не заменяет врача. При боли, головокружении или ухудшении состояния прекратите занятие. При заболеваниях, травмах и остеопорозе согласуйте нагрузку со специалистом.")
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Приватность", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Имя, цели, история активности и настройки хранятся только на устройстве. Регистрация и передача данных на сервер отсутствуют. Внешние ссылки открываются только по вашему нажатию.")
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Иллюстрации и справочные схемы", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Иллюстрации упражнений и обзорные схемы созданы в наглядном учебном стиле и не являются диагностическим атласом.")
            Spacer(Modifier.height(8.dp))
            Text(
                "Справочные анатомические схемы: OpenStax / OpenStax College. Мышцы спереди и сзади — CC BY 4.0; мышцы спины — CC BY 3.0. Полные сведения указаны в ATTRIBUTION.md проекта.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://creativecommons.org/licenses/by/4.0/"))) }) { Text("Лицензия CC BY 4.0") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://creativecommons.org/licenses/by/3.0/"))) }) { Text("Лицензия CC BY 3.0") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:Muscles;_anterior_view;_unlabeled.png"))) }) { Text("OpenStax: мышцы спереди") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:Muscles;_posterior_view;_unlabeled.png"))) }) { Text("OpenStax: мышцы сзади") }
            TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:1117_Muscles_of_the_Back.png"))) }) { Text("OpenStax: мышцы спины") }
        }
        SurfaceCard(Modifier.fillMaxWidth()) {
            Text("Разрешения", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text("Уведомления используются только для выбранных вами напоминаний. Доступ к интернету для основных функций не нужен.")
        }
    }
}
