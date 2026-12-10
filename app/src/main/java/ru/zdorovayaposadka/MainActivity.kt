package ru.zdorovayaposadka

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.zdorovayaposadka.ui.*

class MainActivity : ComponentActivity() {
    private var pendingRoute by mutableStateOf<String?>(null)
    private val viewModel: HealthyViewModel by viewModels()
    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.syncReminders() }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        pendingRoute = intent?.getStringExtra("route")
        setContent {
            val prefs by viewModel.preferences.collectAsStateWithLifecycle()
            val dark = prefs.theme == "dark" || (prefs.theme == "system" && androidx.compose.foundation.isSystemInDarkTheme())
            HealthyTheme(dark) {
                AppContent(
                    vm = viewModel,
                    pendingRoute = pendingRoute,
                    onRouteHandled = { pendingRoute = null },
                    requestNotifications = {
                        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingRoute = intent.getStringExtra("route")
    }

    override fun onResume() {
        super.onResume()
        ru.zdorovayaposadka.session.SessionController.reconcile(this)
    }
}

@Composable
private fun AppContent(
    vm: HealthyViewModel,
    pendingRoute: String?,
    onRouteHandled: () -> Unit,
    requestNotifications: () -> Unit
) {
    val nav = rememberNavController()
    val route = nav.currentBackStackEntryAsState().value?.destination?.route.orEmpty()
    val prefs by vm.preferences.collectAsStateWithLifecycle()
    val exercises by vm.exercises.collectAsStateWithLifecycle()
    val programs by vm.programs.collectAsStateWithLifecycle()
    val links by vm.programExercises.collectAsStateWithLifecycle()
    val goals by vm.goals.collectAsStateWithLifecycle()
    val completions by vm.completions.collectAsStateWithLifecycle()
    val history by vm.history.collectAsStateWithLifecycle()
    val reminders by vm.reminders.collectAsStateWithLifecycle()
    val favorites by vm.favorites.collectAsStateWithLifecycle()

    val tabs = listOf("home", "exercises", "atlas", "progress", "profile")
    val names = listOf("Главная", "Движение", "Атлас", "Прогресс", "Профиль")
    val selectedIcons = listOf(
        Icons.Filled.Home,
        Icons.Filled.FitnessCenter,
        Icons.Filled.MenuBook,
        Icons.Filled.Insights,
        Icons.Filled.Person
    )
    val unselectedIcons = listOf(
        Icons.Outlined.Home,
        Icons.Outlined.FitnessCenter,
        Icons.Outlined.MenuBook,
        Icons.Outlined.Insights,
        Icons.Outlined.PersonOutline
    )

    fun navigateSmart(target: String) {
        if (target in tabs) {
            if (route != target) {
                nav.navigate(target) {
                    popUpTo("home") { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        } else {
            nav.navigate(target) { launchSingleTop = true }
        }
    }

    if (!prefs.loaded) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    if (!prefs.onboardingComplete) {
        AlinaOnboardingScreen(
            voiceEnabled = prefs.voiceEnabled,
            onToggleVoice = vm::setVoiceEnabled,
            onFinish = { vm.completeOnboarding() }
        )
        return
    }
    LaunchedEffect(pendingRoute) {
        if (pendingRoute in setOf("session", "exercises")) nav.navigate(pendingRoute!!) { launchSingleTop = true }
        if (pendingRoute != null) onRouteHandled()
    }
    LaunchedEffect(reminders, prefs.quietMode) { vm.syncReminders() }

    if (!prefs.noticeAccepted) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Перед началом") },
            text = { Text("Приложение предназначено исключительно для информационных и профилактических целей. Оно не является медицинским изделием, не ставит диагнозы и не заменяет консультацию врача. При боли или ухудшении самочувствия остановитесь.") },
            confirmButton = { TextButton(onClick = vm::acceptNotice) { Text("Понятно") } }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (route in tabs) {
                Column {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val selected = route == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateSmart(tab) },
                                icon = {
                                    Icon(
                                        if (selected) selectedIcons[index] else unselectedIcons[index],
                                        contentDescription = names[index]
                                    )
                                },
                                label = {
                                    Text(
                                        names[index],
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding)) {
            composable("home") {
                HomeScreen(
                    prefs = prefs,
                    goals = goals,
                    completions = completions,
                    reminders = reminders,
                    onStart = { navigateSmart("program/desk") },
                    onNavigate = { navigateSmart(it) },
                    onGoal = vm::completeGoal,
                    onUndoGoal = vm::undoGoal,
                    requestNotifications = requestNotifications
                )
            }
            composable("session") {
                WorkSessionScreen(
                    onBack = { nav.popBackStack() },
                    onExercises = { navigateSmart("exercises") },
                    requestNotifications = requestNotifications,
                    voiceEnabled = prefs.voiceEnabled
                )
            }
            composable("category/{name}", arguments = listOf(navArgument("name") { type = NavType.StringType })) { entry ->
                val catName = entry.arguments?.getString("name").orEmpty()
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        BackHeader(catName, onBack = { nav.popBackStack() })
                    }
                    ExercisesScreen(
                        exercises = exercises,
                        favorites = favorites,
                        onOpen = { navigateSmart("exercise/$it") },
                        onFavorite = vm::toggleFavorite,
                        initialFilter = catName.ifBlank { "Все" },
                        showHeader = false
                    )
                }
            }
            composable("exercises") {
                MovementHubScreen(
                    exercises = exercises,
                    programs = programs,
                    favorites = favorites,
                    onOpenExercise = { navigateSmart("exercise/$it") },
                    onOpenProgram = { navigateSmart("program/$it") },
                    onFavorite = vm::toggleFavorite,
                    onNavigate = { navigateSmart(it) }
                )
            }
            composable("atlas") {
                AtlasHubScreen(
                    exercises = exercises,
                    onExercise = { navigateSmart("exercise/$it") },
                    onProgram = { navigateSmart("program/$it") },
                    onExercises = { navigateSmart("exercises") }
                )
            }
            composable("spine-school") {
                SpineSchoolScreen(
                    onBack = { nav.popBackStack() },
                    onExercises = { navigateSmart("exercises") },
                    onDetailed = { navigateSmart("atlas-details") }
                )
            }
            composable("atlas-details") {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                        BackHeader("Анатомия спины", onBack = { nav.popBackStack() })
                    }
                    AtlasScreen(
                        exercises = exercises,
                        onExercise = { navigateSmart("exercise/$it") },
                        onProgram = { navigateSmart("program/$it") },
                        onGuide = { navigateSmart("guide") }
                    )
                }
            }
            composable("onboarding") {
                AlinaOnboardingScreen(
                    voiceEnabled = prefs.voiceEnabled,
                    onToggleVoice = vm::setVoiceEnabled,
                    onFinish = { nav.popBackStack() }
                )
            }
            composable("progress") {
                ProgressScreen(
                    goals = goals,
                    completions = completions,
                    history = history,
                    exercises = exercises,
                    programs = programs,
                    onGoals = { navigateSmart("goals") }
                )
            }
            composable("profile") {
                ProfileScreen(
                    prefs = prefs,
                    reminders = reminders,
                    onNavigate = { navigateSmart(it) },
                    setName = vm::setName,
                    setTheme = vm::setTheme,
                    setReduceMotion = vm::setReduceMotion,
                    setVoiceEnabled = vm::setVoiceEnabled
                )
            }
            composable("goals") {
                GoalsScreen(
                    goals = goals,
                    completions = completions,
                    onBack = { nav.popBackStack() },
                    onTarget = vm::setGoalTarget,
                    onComplete = vm::completeGoal,
                    onUndo = vm::undoGoal
                )
            }
            composable("programs") {
                ProgramsScreen(
                    programs = programs,
                    onBack = { nav.popBackStack() },
                    onOpen = { navigateSmart("program/$it") }
                )
            }
            composable("program/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val program = programs.find { it.id == entry.arguments?.getString("id") }
                if (program != null) {
                    ProgramScreen(
                        program = program,
                        exercises = exercises,
                        links = links,
                        voiceEnabled = prefs.voiceEnabled,
                        onToggleVoice = vm::setVoiceEnabled,
                        onBack = { nav.popBackStack() },
                        onExercise = { navigateSmart("exercise/$it") },
                        onComplete = vm::completeProgram
                    )
                }
            }
            composable("exercise/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val exercise = exercises.find { it.id == entry.arguments?.getString("id") }
                if (exercise != null) {
                    ExerciseScreen(
                        exercise = exercise,
                        isFavorite = favorites.any { it.itemId == exercise.id && it.itemType == "exercise" },
                        onBack = { nav.popBackStack() },
                        onFavorite = { vm.toggleFavorite(exercise.id, "exercise", it) },
                        onStart = { navigateSmart("timer/${exercise.id}") }
                    )
                }
            }
            composable("timer/{id}", arguments = listOf(navArgument("id") { type = NavType.StringType })) { entry ->
                val exercise = exercises.find { it.id == entry.arguments?.getString("id") }
                if (exercise != null) {
                    TimerScreen(
                        exercise = exercise,
                        voiceEnabled = prefs.voiceEnabled,
                        onToggleVoice = vm::setVoiceEnabled,
                        onBack = { nav.popBackStack() },
                        onComplete = {
                            vm.completeExercise(exercise)
                            if (!nav.popBackStack("exercises", false)) {
                                navigateSmart("exercises")
                            }
                        }
                    )
                }
            }
            composable("massage") { MassageScreen(onBack = { nav.popBackStack() }) }
            composable("videos") { VideosScreen(onBack = { nav.popBackStack() }) }
            composable("reminders") {
                RemindersScreen(
                    reminders = reminders,
                    quietMode = prefs.quietMode,
                    onBack = { nav.popBackStack() },
                    onSave = vm::saveReminder,
                    onDelete = vm::deleteReminder,
                    onQuiet = vm::setQuietMode,
                    requestPermission = requestNotifications
                )
            }
            composable("guide") { GuideScreen(onBack = { nav.popBackStack() }) }
            composable("privacy") { LegalScreen(onBack = { nav.popBackStack() }) }
        }
    }
}
