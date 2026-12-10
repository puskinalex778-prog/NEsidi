package ru.zdorovayaposadka.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val space = 16.dp

private fun count(goal: DailyGoal, completions: List<GoalCompletion>) =
    completions.count { it.goalId == goal.id }.coerceAtMost(goal.targetValue)

private fun progress(goals: List<DailyGoal>, completions: List<GoalCompletion>): Float {
    val total = goals.sumOf { it.targetValue }
    return if (total == 0) 0f else goals.sumOf { count(it, completions) }.toFloat() / total
}

@Composable
fun HomeScreen(
    prefs: Preferences,
    goals: List<DailyGoal>,
    completions: List<GoalCompletion>,
    reminders: List<Reminder>,
    onStart: () -> Unit,
    onNavigate: (String) -> Unit,
    onGoal: (DailyGoal, Int) -> Unit,
    onUndoGoal: (DailyGoal) -> Unit,
    requestNotifications: () -> Unit
) {
    val done = goals.sumOf { count(it, completions) }
    val total = goals.sumOf { it.targetValue }
    val fraction = progress(goals, completions)
    val activeReminders = reminders.count { it.enabled }

    LazyColumn(
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(space)
    ) {
        // Branded top bar
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppLogoMark(size = 42.dp)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Здоровая посадка", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Ритм перерывов и движения",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = { onNavigate("reminders") }) {
                    Box {
                        Icon(
                            if (activeReminders > 0 && !prefs.quietMode) Icons.Outlined.NotificationsActive
                            else Icons.Outlined.NotificationsNone,
                            contentDescription = "Напоминания",
                            tint = if (activeReminders > 0 && !prefs.quietMode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = { onNavigate("session") }) {
                    Icon(
                        Icons.Outlined.Widgets,
                        contentDescription = "Виджеты и таймер",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Greeting
        item {
            Text(
                "Хорошего дня${if (prefs.name.isNotBlank()) ", ${prefs.name}" else ""}!",
                style = MaterialTheme.typography.headlineLarge
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Короткие паузы помогают спине и глазам отдыхать от экрана.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Work Session Rhythm (primary daily driver)
        item {
            WorkSessionCard(
                requestNotifications = requestNotifications,
                onSettings = { onNavigate("session") },
                onExercises = { onNavigate("exercises") },
                compact = true,
                voiceEnabled = prefs.voiceEnabled
            )
        }

        // Hero Quick-Start Stretch
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                "5 минут · у стола",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Быстрая разминка", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Лёгкая последовательность для спины, плеч и кистей.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Image(
                        painterResource(R.drawable.hero_stretch),
                        contentDescription = "Мягкое потягивание у стула",
                        modifier = Modifier
                            .width(96.dp)
                            .height(136.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF6F2EA)),
                        contentScale = ContentScale.Fit
                    )
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton("Начать комплекс", Modifier.weight(1f), onClick = onStart)
                    OutlinedButton(
                        onClick = { onNavigate("programs") },
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Все (5)")
                    }
                }
            }
        }

        // Consolidated Today's Progress + Daily Plan
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onNavigate("progress") }
                        .padding(vertical = 4.dp)
                ) {
                    ProgressRing(fraction, Modifier.size(72.dp)) {
                        Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("План на сегодня", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "$done из $total шагов выполнено",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TextButton(onClick = { onNavigate("goals") }) {
                        Text("Настроить")
                    }
                }

                if (goals.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    goals.forEachIndexed { index, goal ->
                        val current = count(goal, completions)
                        val completed = current >= goal.targetValue
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Icon(
                                if (completed) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(goal.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "$current / ${goal.targetValue}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (current > 0) {
                                IconButton(onClick = { onUndoGoal(goal) }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Outlined.RemoveCircleOutline, "Сбросить", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(
                                onClick = { onGoal(goal, current) },
                                enabled = !completed,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.AddCircleOutline,
                                    "Отметить",
                                    tint = if (completed) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        if (index < goals.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        }
                    }
                }
            }
        }

        // Body zones quick access
        item { SectionHeading("Разминка по зонам", "Все") { onNavigate("exercises") } }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyZone("Шея", "neck_tilt", Modifier.weight(1f)) { onNavigate("category/Шея") }
                    BodyZone("Плечи", "shoulder_roll", Modifier.weight(1f)) { onNavigate("category/Плечи") }
                    BodyZone("Поясница", "pelvis_tilt", Modifier.weight(1f)) { onNavigate("category/Поясница") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BodyZone("Спина", "back_extend", Modifier.weight(1f)) { onNavigate("category/Спина") }
                    BodyZone("Кисти", "wrist_circle", Modifier.weight(1f)) { onNavigate("category/Кисти и руки") }
                    BodyZone("Ноги", "ankle_circle", Modifier.weight(1f)) { onNavigate("category/Ноги") }
                }
            }
        }

        // Knowledge & Wellness Tools Hub
        item { SectionHeading("База знаний и практики") }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubTile(
                        title = "Школа спины",
                        subtitle = "8 тем с Алиной",
                        icon = Icons.Outlined.MenuBook,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("spine-school") }
                    HubTile(
                        title = "Наглядный гид",
                        subtitle = "Рабочее место",
                        icon = Icons.Outlined.Desk,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("guide") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HubTile(
                        title = "Самомассаж",
                        subtitle = "Мягкий отдых",
                        icon = Icons.Outlined.Spa,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("massage") }
                    HubTile(
                        title = "Видеотека",
                        subtitle = "Ролики NHS",
                        icon = Icons.Outlined.SmartDisplay,
                        modifier = Modifier.weight(1f)
                    ) { onNavigate("videos") }
                }
            }
        }

        item { SafetyNote() }
    }
}

@Composable
private fun BodyZone(title: String, art: String, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f), shape)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painterResource(exerciseArtwork(art)),
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFFF6F2EA)),
            contentScale = ContentScale.Fit
        )
        Spacer(Modifier.height(6.dp))
        Text(title, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun HubTile(title: String, subtitle: String, icon: ImageVector, modifier: Modifier, onClick: () -> Unit) {
    SurfaceCard(modifier = modifier, onClick = onClick, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun MovementHubScreen(
    exercises: List<Exercise>,
    programs: List<Program>,
    favorites: List<Favorite>,
    onOpenExercise: (String) -> Unit,
    onOpenProgram: (String) -> Unit,
    onFavorite: (String, String, Boolean) -> Unit,
    onNavigate: (String) -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Движение", style = MaterialTheme.typography.headlineLarge)
                    Text("Упражнения и комплексы в комфортном темпе", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { onNavigate("massage") }) {
                    Icon(Icons.Outlined.Spa, contentDescription = "Самомассаж", tint = MaterialTheme.colorScheme.primary)
                }
            }
            SegmentedTabs(
                options = listOf("Упражнения (${exercises.size})", "Программы (${programs.size})"),
                selectedIndex = tabIndex,
                onSelect = { tabIndex = it }
            )
        }
        if (tabIndex == 0) {
            ExercisesScreen(
                exercises = exercises,
                favorites = favorites,
                onOpen = onOpenExercise,
                onFavorite = onFavorite,
                showHeader = false
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(programs, key = { it.id }) { program ->
                    SurfaceCard(Modifier.fillMaxWidth(), onClick = { onOpenProgram(program.id) }, contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painterResource(programArtwork(program.id)),
                                contentDescription = program.title,
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(Color(0xFFF6F2EA)),
                                contentScale = ContentScale.Fit
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(program.title, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(2.dp))
                                Text(program.description, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(6.dp))
                                Text("${program.duration} мин · пошагово", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                            }
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                item {
                    SurfaceCard(Modifier.fillMaxWidth(), onClick = { onNavigate("videos") }, contentPadding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.SmartDisplay, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Видеотека NHS inform", style = MaterialTheme.typography.titleMedium)
                                Text("Внешние видео-демонстрации техники", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                            }
                            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExercisesScreen(
    exercises: List<Exercise>,
    favorites: List<Favorite>,
    onOpen: (String) -> Unit,
    onFavorite: (String, String, Boolean) -> Unit,
    initialFilter: String = "Все",
    showHeader: Boolean = true
) {
    var filter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var query by rememberSaveable { mutableStateOf("") }
    val filters = listOf("Все", "Избранное", "Короткие", "Для офиса", "Для спины", "Разминка", "Шея", "Плечи", "Спина", "Поясница", "Кисти и руки", "Ноги")
    val q = query.trim().lowercase(Locale.getDefault())
    val shown = exercises.filter { ex ->
        val matchesFilter = when (filter) {
            "Все" -> true
            "Короткие" -> ex.duration <= 50
            "Для офиса" -> ex.tags.contains("офис")
            "Для спины" -> ex.tags.contains("спина")
            "Разминка" -> ex.tags.contains("разминка")
            "Избранное" -> favorites.any { it.itemId == ex.id && it.itemType == "exercise" }
            else -> ex.category == filter
        }
        val matchesQuery = q.isEmpty() || ex.title.lowercase(Locale.getDefault()).contains(q) ||
            ex.description.lowercase(Locale.getDefault()).contains(q) ||
            ex.category.lowercase(Locale.getDefault()).contains(q)
        matchesFilter && matchesQuery
    }

    Column(Modifier.fillMaxSize()) {
        if (showHeader) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                Text("Двигайся легко", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text("Упражнения", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text("Выберите комфортное движение для паузы", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Поиск упражнения или зоны") },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = "" }) { Icon(Icons.Outlined.Close, contentDescription = "Очистить") }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { Tag(it, filter == it) { filter = it } }
        }
        Spacer(Modifier.height(12.dp))
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (shown.isEmpty()) {
                item {
                    SurfaceCard(Modifier.fillMaxWidth()) {
                        Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (filter == "Избранное") "Отметьте любимые упражнения сердечком, чтобы быстро находить их здесь."
                            else "Попробуйте выбрать другой фильтр или очистить поиск.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(shown, key = { it.id }) { ex ->
                val isFav = favorites.any { it.itemId == ex.id && it.itemType == "exercise" }
                ExerciseListItem(
                    exercise = ex,
                    isFavorite = isFav,
                    onFavorite = { onFavorite(ex.id, "exercise", isFav) },
                    onClick = { onOpen(ex.id) }
                )
            }
        }
    }
}

@Composable
fun ProgressScreen(
    goals: List<DailyGoal>,
    completions: List<GoalCompletion>,
    history: List<ActivityHistory>,
    exercises: List<Exercise> = emptyList(),
    programs: List<Program> = emptyList(),
    onGoals: () -> Unit
) {
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    val fraction = progress(goals, completions)
    val week = (6 downTo 0).map { days ->
        val day = today.minusDays(days.toLong())
        day to history.count { Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate() == day }
    }
    val month = history.count { Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate().month == today.month }
    val todayExercises = history.count { it.activityType == "exercise" && Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate() == today }
    val todayBreaks = history.count { it.activityType == "goal" && Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate() == today }
    val minutes = history.filter { Instant.ofEpochMilli(it.completedAt).atZone(zone).toLocalDate() == today }.sumOf { it.duration } / 60

    val exerciseTitles = remember(exercises) { exercises.associate { it.id to it.title } }
    val programTitles = remember(programs) { programs.associate { it.id to it.title } }
    val goalTitles = remember(goals) {
        mapOf(
            "break" to "Перерывы от сидения",
            "neck" to "Шея и плечи",
            "walk" to "Короткая прогулка",
            "back" to "Комплекс для спины",
            "evening" to "Вечерняя активность"
        ) + goals.associate { it.type to it.title }
    }

    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("Прогресс", style = MaterialTheme.typography.headlineLarge)
            Text("Регулярность маленьких перерывов", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    ProgressRing(fraction, Modifier.size(104.dp)) {
                        Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.headlineMedium)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("План на сегодня", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "${goals.sumOf { count(it, completions) }} из ${goals.sumOf { it.targetValue }} шагов",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick = onGoals, shape = RoundedCornerShape(12.dp)) {
                            Text("Настроить цели")
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("$todayBreaks", "отметок", Modifier.weight(1f))
                StatCard("$todayExercises", "упражнений", Modifier.weight(1f))
                StatCard("$minutes", "минут", Modifier.weight(1f))
            }
        }
        item { SectionHeading("Последние 7 дней") }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                val max = (week.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
                Row(
                    Modifier.fillMaxWidth().height(144.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    week.forEach { (day, value) ->
                        val isToday = day == today
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            if (value > 0) {
                                Text(
                                    "$value",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(Modifier.height(4.dp))
                            }
                            Box(
                                Modifier
                                    .width(26.dp)
                                    .height((18 + 78 * value / max).dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            value == 0 -> MaterialTheme.colorScheme.surfaceVariant
                                            isToday -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.78f)
                                        }
                                    )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                day.format(DateTimeFormatter.ofPattern("EE", Locale("ru"))),
                                color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("За текущий месяц", style = MaterialTheme.typography.titleMedium)
                        Text("$month записей активности", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item { SectionHeading("История") }
        if (history.isEmpty()) {
            item {
                SurfaceCard(Modifier.fillMaxWidth()) {
                    Text("Начните с первой разминки", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(4.dp))
                    Text("Здесь появятся выполненные упражнения, комплексы и цели.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        items(history.take(25), key = { it.id }) { event ->
            val typeLabel = when (event.activityType) {
                "exercise" -> "Упражнение"
                "program" -> "Комплекс"
                else -> "Цель дня"
            }
            val itemName = when (event.activityType) {
                "exercise" -> exerciseTitles[event.activityId]
                "program" -> programTitles[event.activityId]
                else -> goalTitles[event.activityId]
            } ?: event.activityId
            val timeStr = Instant.ofEpochMilli(event.completedAt).atZone(zone).format(DateTimeFormatter.ofPattern("dd.MM · HH:mm"))

            SurfaceCard(Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            when (event.activityType) {
                                "program" -> Icons.Outlined.AutoAwesomeMotion
                                "exercise" -> Icons.Outlined.FitnessCenter
                                else -> Icons.Outlined.CheckCircle
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(itemName, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("$typeLabel · $timeStr", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier) {
    SurfaceCard(modifier, contentPadding = 14.dp) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
    }
}

@Composable
fun GoalsScreen(
    goals: List<DailyGoal>,
    completions: List<GoalCompletion>,
    onBack: () -> Unit,
    onTarget: (DailyGoal, Int) -> Unit,
    onComplete: (DailyGoal, Int) -> Unit,
    onUndo: (DailyGoal) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { BackHeader("Мои цели", onBack, subtitle = "Настройте дневной план под свой график") }
        items(goals, key = { it.id }) { goal ->
            SurfaceCard(Modifier.fillMaxWidth()) {
                val current = count(goal, completions)
                Text(goal.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { (current.toFloat() / goal.targetValue).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                Text("Выполнено: $current из ${goal.targetValue}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Цель в день", Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                    IconButton(onClick = { onTarget(goal, goal.targetValue - 1) }) { Icon(Icons.Outlined.Remove, "Уменьшить") }
                    Text("${goal.targetValue}", style = MaterialTheme.typography.titleMedium)
                    IconButton(onClick = { onTarget(goal, goal.targetValue + 1) }) { Icon(Icons.Outlined.Add, "Увеличить") }
                }
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onUndo(goal) }, enabled = current > 0, shape = RoundedCornerShape(12.dp)) { Text("Сбросить") }
                    Button(onClick = { onComplete(goal, current) }, enabled = current < goal.targetValue, shape = RoundedCornerShape(12.dp)) { Text("Отметить") }
                }
            }
        }
    }
}
