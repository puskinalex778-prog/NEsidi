package ru.zdorovayaposadka.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import ru.zdorovayaposadka.R

private data class WelcomeStep(
    val badge: String,
    val title: String,
    val text: String,
    val tip: String,
    val art: Int
)

private val welcomeSteps = listOf(
    WelcomeStep(
        badge = "Знакомство",
        title = "Привет! Я Алина",
        text = "Помогу выстроить удобный рабочий ритм, не забывать о коротких перерывах и мягко разминаться в течение дня.",
        tip = "Все материалы носят профилактический и ознакомительный характер и не заменяют консультацию врача.",
        art = R.drawable.alina_hello
    ),
    WelcomeStep(
        badge = "Рабочий ритм",
        title = "Таймер и мягкие паузы",
        text = "Нажимайте «Я сажусь работать» на главном экране. Приложение напомнит сделать перерыв, а вы сами решите, когда продолжить.",
        tip = "Длительность работы и отдыха легко настроить под ваш график — например, 45 и 3 минуты.",
        art = R.drawable.alina_seated
    ),
    WelcomeStep(
        badge = "Движение",
        title = "Короткие упражнения и комплексы",
        text = "Выбирайте нужную зону тела или готовую программу на 4–6 минут. В упражнениях есть понятные шаги и наглядный показ темпа.",
        tip = "Двигайтесь в комфортной амплитуде. При боли или головокружении сразу остановитесь.",
        art = R.drawable.alina_neck_tilt
    ),
    WelcomeStep(
        badge = "Атлас и гид",
        title = "Понятно о спине и рабочем месте",
        text = "Изучайте устройство отделов позвоночника, роль мышц и простые советы по настройке экрана, стула и посадки.",
        tip = "Все схемы и описания доступны офлайн в разделе «Атлас».",
        art = R.drawable.spine_cartoon
    ),
    WelcomeStep(
        badge = "Прогресс и виджеты",
        title = "Замечайте регулярность",
        text = "Отслеживайте выполненные разминки, дневные цели и добавляйте удобные виджеты прямо на рабочий стол телефона.",
        tip = "Небольшие регулярные паузы гораздо полезнее редких длинных тренировок.",
        art = R.drawable.alina_standing
    ),
    WelcomeStep(
        badge = "Безопасность",
        title = "Забота в комфортном темпе",
        text = "Приложение создано для отдыха и профилактики малоподвижности, не является медицинским изделием и не ставит диагнозы.",
        tip = "При хронических заболеваниях или травмах позвоночника предварительно согласуйте нагрузку со специалистом.",
        art = R.drawable.alina_hands
    )
)

/** First-run gate appears before the normal graph; completion is persisted in DataStore. */
@Composable
fun AlinaOnboardingScreen(
    voiceEnabled: Boolean = true,
    onToggleVoice: (Boolean) -> Unit = {},
    onFinish: () -> Unit
) {
    val context = LocalContext.current
    val pagerState = rememberPagerState(pageCount = { welcomeSteps.size })
    val scope = rememberCoroutineScope()
    var accepted by rememberSaveable { mutableStateOf(false) }
    val isLast = pagerState.currentPage == welcomeSteps.lastIndex

    LaunchedEffect(pagerState.currentPage, voiceEnabled) {
        if (voiceEnabled) {
            VoiceCoach.play(context, VoiceCoach.onboardingStep(pagerState.currentPage), interrupt = true)
        } else {
            VoiceCoach.stop()
        }
    }
    DisposableEffect(Unit) {
        onDispose { VoiceCoach.stop() }
    }

    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Top bar with logo, step counter, voice toggle, and quick skip to confirmation
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppLogoMark(size = 34.dp)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Здоровая посадка", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Шаг ${pagerState.currentPage + 1} из ${welcomeSteps.size}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onToggleVoice(!voiceEnabled) }) {
                    Icon(
                        if (voiceEnabled) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff,
                        contentDescription = if (voiceEnabled) "Выключить озвучку" else "Включить озвучку",
                        tint = if (voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!isLast) {
                    TextButton(onClick = {
                        scope.launch { pagerState.animateScrollToPage(welcomeSteps.lastIndex) }
                    }) {
                        Text("Пропустить")
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            LinearProgressIndicator(
                progress = { (pagerState.currentPage + 1f) / welcomeSteps.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // Swipeable & arrow-controlled step pages
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { pageIndex ->
                val page = welcomeSteps[pageIndex]
                val scroll = rememberScrollState()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 210.dp, max = 270.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color.White)
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                RoundedCornerShape(24.dp)
                            )
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(page.art),
                            contentDescription = page.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 14.dp, vertical = 5.dp)
                    ) {
                        Text(
                            page.badge,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Text(
                        page.title,
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        page.text,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )

                    SurfaceCard(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = 14.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                page.tip,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (pageIndex == welcomeSteps.lastIndex) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .clickable { accepted = !accepted }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = accepted,
                                onCheckedChange = { accepted = it }
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Ознакомился с рекомендациями и ограничениями",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Step-by-step arrow navigation bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    onClick = {
                        if (pagerState.currentPage > 0) {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                        }
                    },
                    enabled = pagerState.currentPage > 0,
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Предыдущий шаг"
                    )
                }

                // Step dot indicators
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(welcomeSteps.size) { index ->
                        val active = index == pagerState.currentPage
                        val width by animateDpAsState(if (active) 22.dp else 8.dp, label = "dotW")
                        val color by animateColorAsState(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outlineVariant,
                            label = "dotC"
                        )
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(width)
                                .clip(CircleShape)
                                .background(color)
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                        )
                    }
                }

                if (!isLast) {
                    FilledIconButton(
                        onClick = {
                            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                        },
                        modifier = Modifier.size(52.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = "Следующий шаг"
                        )
                    }
                } else {
                    Button(
                        onClick = onFinish,
                        enabled = accepted,
                        modifier = Modifier.height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Icon(Icons.Outlined.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Начать", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
