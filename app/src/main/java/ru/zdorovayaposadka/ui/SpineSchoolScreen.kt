package ru.zdorovayaposadka.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.Exercise
import java.util.Locale
import kotlin.math.PI
import kotlin.math.sin

internal data class SpineLesson(
    val id: String,
    val shortTitle: String,
    val title: String,
    val art: Int,
    val extraArts: List<Pair<String, Int>> = emptyList(),
    val intro: String,
    val points: List<String>
)

internal data class SpineMyth(
    val id: String,
    val myth: String,
    val reality: String
)

internal val spineMyths = listOf(
    SpineMyth(
        "crack",
        "Хруст в спине — это позвонки встают на место",
        "На самом деле это безобидное схлопывание микропузырьков газа в суставной жидкости (кавитация). Позвонки никуда не смещались."
    ),
    SpineMyth(
        "straight",
        "Нужно весь день сидеть с идеально прямой спиной",
        "Идеальной неподвижной позы не существует. Лучшая поза — следующая: мягко меняйте положение каждые 30–45 минут."
    ),
    SpineMyth(
        "bedrest",
        "Если болит поясница, нужно только лежать и не двигаться",
        "Длительный постельный режим (более 1–2 дней) часто затягивает восстановление. Спокойная ходьба и посильное движение без боли обычно помогают лучше."
    ),
    SpineMyth(
        "protrusion_ban",
        "Протрузия на МРТ — приговор и запрет на движение",
        "Возрастные изменения и протрузии встречаются у многих людей без боли. Они не запрещают обычную бережную активность."
    )
)

internal val spineLessons = listOf(
    SpineLesson(
        "regions",
        "Отделы",
        "Позвоночник — подвижная опора",
        R.drawable.spine_cartoon,
        intro = "Это не жёсткая конструкция, а гибкая система позвонков, дисков, суставов, связок и мышц.",
        points = listOf(
            "Шейный отдел: обычно 7 позвонков; поддерживает голову и участвует в её поворотах и наклонах.",
            "Грудной отдел: 12 позвонков, связанных с рёбрами. Поясничный: обычно 5 позвонков, участвующих в движениях корпуса.",
            "Ниже находятся крестец и копчик. Естественные изгибы нормальны — не нужно весь день сидеть по линейке."
        )
    ),
    SpineLesson(
        "disc",
        "Диски",
        "Диск — эластичный амортизатор",
        R.drawable.spine_disc,
        intro = "Межпозвонковые диски помогают распределять нагрузку и обеспечивают плавную подвижность.",
        points = listOf(
            "Снаружи находится плотное фиброзное кольцо, внутри — более мягкая центральная часть.",
            "Обычные повседневные движения не означают, что диск «стирается». Нагрузку подбирают по самочувствию.",
            "Массаж и упражнения не «вправляют» диск на место — их цель в мягкой подвижности и комфорте."
        )
    ),
    SpineLesson(
        "osteochondrosis",
        "Остеохондроз",
        "Что на самом деле означает остеохондроз?",
        R.drawable.poster_osteochondrosis,
        extraArts = listOf(
            "Остеохондроз позвоночника · вид со спины" to R.drawable.spine_osteochondrosis_back,
            "Остеохондроз шейного отдела (C1–C7)" to R.drawable.spine_osteochondrosis_neck
        ),
        intro = "В быту и описаниях снимков так часто называют естественные возрастные изменения дисков и суставов.",
        points = listOf(
            "С возрастом диск постепенно теряет часть влаги и становится немного ниже, а по краям позвонков могут появляться небольшие выступы (остеофиты).",
            "Такая запись встречается у большинства взрослых и сама по себе не означает запрет на движение.",
            "Регулярные мягкие перерывы и ходьба помогают поддерживать комфорт; при острой боли, онемении или слабости нужен осмотр врача."
        )
    ),
    SpineLesson(
        "bulge",
        "Грыжа",
        "Протрузия и грыжа: что важно знать",
        R.drawable.spine_bulge,
        intro = "При изменении формы диска часть его ткани может выпячиваться, но находка на снимке не всегда объясняет боль.",
        points = listOf(
            "Некоторые изменения дисков встречаются без симптомов. При раздражении нерва могут возникать отдающая боль, онемение или слабость.",
            "Решение о лечении принимают по жалобам и очному осмотру врача, иногда с дополнительным обследованием.",
            "При новых или усиливающихся симптомах обратитесь к специалисту и не выполняйте упражнения через боль."
        )
    ),
    SpineLesson(
        "lumbar_fingers",
        "Поясница и пальцы",
        "Почему болит поясница и немеют пальцы?",
        R.drawable.poster_lumbar_fingers,
        extraArts = listOf(
            "Упражнения от онемения пальцев" to R.drawable.poster_finger_exercises
        ),
        intro = "Разбор двух частых жалоб при сидячей работе: дискомфорт при вставании и покалывание в кончиках пальцев.",
        points = listOf(
            "При резком выпрямлении со стула нагрузка ложится на фасеточные суставы и диски поясницы — вставайте плавно с опорой на ноги.",
            "Онемение пальцев может быть связано как с раздражением корешка в шее, так и со сдавлением срединного нерва в запястье (карпальный канал).",
            "Если онемение держится часами или появляется слабость в кисти, нужен очный осмотр врача."
        )
    ),
    SpineLesson(
        "nerves_stress",
        "Нервы, ноги, стресс",
        "Нервы, кровообращение и стресс",
        R.drawable.poster_nerves_stress,
        intro = "На самочувствие спины и шеи влияют не только позвонки, но и длительная неподвижность, сон и уровень стресса.",
        points = listOf(
            "Краткое «отсидел ногу» проходит за 1–2 минуты после смены позы; стойкое онемение или стреляющая боль требуют осмотра врача.",
            "При сидении часами выключается «мышечная помпа» голеней — короткая прогулка и круги стопами возвращают лёгкость ногам.",
            "Стресс и недосып часто вызывают незаметный спазм плеч и трапециевидных мышц — помогают дыхание, паузы и полноценный сон."
        )
    ),
    SpineLesson(
        "pressure",
        "Давление",
        "Почему повышается давление при сидячей работе?",
        R.drawable.poster_pressure,
        intro = "Пять физиологических причин, связывающих долгую неподвижность за экраном с сосудистым напряжением.",
        points = listOf(
            "Застой крови в ногах, спазм мышц шеи и поверхностное дыхание при сутулости увеличивают нагрузку на сосуды.",
            "Стресс, избыток кофеина и нехватка обычной воды дополнительно усиливают реакцию организма.",
            "Мягкие паузы каждые 45 минут, спокойное дыхание и стакан воды помогают снижать фоновое напряжение (не заменяя терапию врача)."
        )
    ),
    SpineLesson(
        "muscles",
        "Мышцы",
        "Мышцы поддерживают движение",
        R.drawable.spine_muscles,
        intro = "Мышцы спины и корпуса работают согласованно, помогая менять положение и удерживать баланс.",
        points = listOf(
            "Усталость и напряжение после долгого сидения не означают, что позвоночник повреждён.",
            "Полезно чередовать удобные позы и лёгкую активность, не напрягая спину и живот постоянно.",
            "Интенсивность увеличивайте постепенно; при хронических состояниях нагрузку лучше согласовать со специалистом."
        )
    ),
    SpineLesson(
        "pain",
        "Боль",
        "Боль не всегда равна повреждению",
        R.drawable.spine_muscles,
        intro = "На ощущения в спине влияет множество факторов: поза, длительность сидения, сон и общий уровень стресса.",
        points = listOf(
            "Небольшая скованность часто уменьшается после смены положения и спокойной разминки.",
            "Если движение усиливает симптомы, остановитесь. При сохраняющейся боли или ночных симптомах обратитесь к врачу.",
            "Сильная нарастающая боль, лихорадка или выраженное недомогание требуют срочной медицинской оценки."
        )
    ),
    SpineLesson(
        "bone",
        "Кости",
        "Остеопороз — прочность костей",
        R.drawable.spine_bone,
        intro = "При остеопорозе костная ткань становится более хрупкой, поэтому важен бережный подбор упражнений.",
        points = listOf(
            "Часто выраженных симптомов нет до травмы. Плотность костей оценивает врач с помощью обследований.",
            "Новая боль в спине даже после небольшого падения или неловкого движения требует внимания специалиста.",
            "При диагностированном остеопорозе или высоком риске переломов комплекс подбирают индивидуально с врачом."
        )
    ),
    SpineLesson(
        "help",
        "Срочная помощь",
        "Когда нужен врач и памятка перед визитом",
        R.drawable.poster_urgent,
        intro = "Не продолжайте упражнения при появлении «красных флагов» — сохраните спокойствие и обратитесь за помощью.",
        points = listOf(
            "Срочно к врачу: онемение в области таза, нарушение контроля мочеиспускания или стула, нарастающая слабость в ноге/руке, высокая температура или боль после серьёзной травмы.",
            "Перед приёмом вспомните: когда началась боль, что её усиливает/облегчает, куда отдаёт и какие лекарства помогали; возьмите старые снимки.",
            "В экстренной ситуации позвоните 112 или 103 (или по местному номеру экстренных служб)."
        )
    )
)

private data class KnowledgeHit(
    val id: String,
    val badge: String,
    val title: String,
    val snippet: String,
    val targetTab: Int,
    val targetItemId: String
)

@Composable
fun AtlasHubScreen(
    exercises: List<Exercise>,
    onExercise: (String) -> Unit,
    onProgram: (String) -> Unit,
    onExercises: () -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var targetLessonId by rememberSaveable { mutableStateOf<String?>(null) }
    var targetRegionId by rememberSaveable { mutableStateOf<String?>(null) }
    var targetGuideId by rememberSaveable { mutableStateOf<String?>(null) }

    val q = searchQuery.trim().lowercase(Locale.getDefault())
    val searchResults = remember(q) {
        if (q.isEmpty()) emptyList()
        else buildList {
            spineLessons.forEach { lesson ->
                val hay = "${lesson.shortTitle} ${lesson.title} ${lesson.intro} ${lesson.points.joinToString(" ")}".lowercase(Locale.getDefault())
                if (hay.contains(q)) {
                    add(KnowledgeHit("lesson_${lesson.id}", "Школа спины", lesson.title, lesson.intro, 0, lesson.id))
                }
            }
            spineMyths.forEach { myth ->
                val hay = "${myth.myth} ${myth.reality}".lowercase(Locale.getDefault())
                if (hay.contains(q)) {
                    add(KnowledgeHit("myth_${myth.id}", "Миф и факт", myth.myth, myth.reality, 0, "myths"))
                }
            }
            atlasBodyRegions.forEach { r ->
                val hay = "${r.title} ${r.description} ${r.function} ${r.normalFeel} ${r.seeDoctor}".lowercase(Locale.getDefault())
                if (hay.contains(q)) {
                    add(KnowledgeHit("region_${r.id}", "Анатомия", r.title, r.description, 1, r.id))
                }
            }
            guideTopics.forEach { t ->
                val hay = "${t.title} ${t.intro} ${t.points.joinToString(" ")}".lowercase(Locale.getDefault())
                if (hay.contains(q)) {
                    add(KnowledgeHit("guide_${t.id}", "Гид", t.title, t.intro, 2, t.id))
                }
            }
            glossaryTerms.forEach { g ->
                val hay = "${g.term} ${g.meaning}".lowercase(Locale.getDefault())
                if (hay.contains(q)) {
                    add(KnowledgeHit("glossary_${g.id}", "Словарь", g.term, g.meaning, 2, g.id))
                }
            }
        }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Атлас и знания", style = MaterialTheme.typography.headlineLarge)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Поиск: остеохондроз, запястье, 20-20-20…") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Очистить")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (q.isEmpty()) {
                SegmentedTabs(
                    options = listOf("Школа спины", "Анатомия", "Гид"),
                    selectedIndex = tabIndex,
                    onSelect = { tabIndex = it }
                )
            }
        }

        if (q.isNotEmpty()) {
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (searchResults.isEmpty()) {
                    item {
                        SurfaceCard(Modifier.fillMaxWidth()) {
                            Text("Ничего не найдено", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Попробуйте другое слово — например: «грыжа», «остеофиты», «давление», «монитор» или «онемение».",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(searchResults, key = { it.id }) { hit ->
                        SurfaceCard(Modifier.fillMaxWidth(), onClick = {
                            searchQuery = ""
                            tabIndex = hit.targetTab
                            when (hit.targetTab) {
                                0 -> targetLessonId = hit.targetItemId
                                1 -> targetRegionId = hit.targetItemId
                                else -> targetGuideId = hit.targetItemId
                            }
                        }, contentPadding = 14.dp) {
                            Text(hit.badge, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.height(2.dp))
                            Text(hit.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Text(hit.snippet, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        } else {
            when (tabIndex) {
                0 -> SpineSchoolScreen(
                    onBack = null,
                    onExercises = onExercises,
                    onDetailed = { tabIndex = 1 },
                    showHeader = false,
                    initialLessonId = targetLessonId
                )
                1 -> AtlasScreen(
                    exercises = exercises,
                    onExercise = onExercise,
                    onProgram = onProgram,
                    onGuide = { tabIndex = 2 },
                    showHeader = false,
                    initialRegionId = targetRegionId
                )
                else -> GuideScreen(
                    onBack = null,
                    showHeader = false,
                    highlightId = targetGuideId
                )
            }
        }
    }
}

@Composable
fun SpineSchoolScreen(
    onBack: (() -> Unit)? = null,
    onExercises: () -> Unit,
    onDetailed: () -> Unit,
    showHeader: Boolean = true,
    initialLessonId: String? = null
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var showMyths by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialLessonId) {
        if (initialLessonId == "myths") {
            showMyths = true
        } else if (initialLessonId != null) {
            val found = spineLessons.indexOfFirst { it.id == initialLessonId }
            if (found >= 0) index = found
        }
    }

    val lesson = spineLessons[index]
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 20.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                if (onBack != null) BackHeader("Школа спины", onBack, subtitle = "Как устроена спина и частые вопросы")
                else {
                    Text("Школа спины", style = MaterialTheme.typography.headlineLarge)
                    Text("Простая анатомия, мифы и понятные ответы", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                spineLessons.forEachIndexed { i, topic ->
                    Tag(topic.shortTitle, index == i) { index = i }
                }
            }
        }
        item(key = "poster_${lesson.id}") {
            AnatomyImageCard(
                title = "Тема ${index + 1} из ${spineLessons.size} · ${lesson.shortTitle}",
                resource = lesson.art,
                description = lesson.title,
                credit = "Нажмите на схему или плакат, чтобы увеличить.",
                imageHeight = 360
            )
        }
        item(key = "card_${lesson.id}") {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text(lesson.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(lesson.intro)
                lesson.points.forEach { point ->
                    Spacer(Modifier.height(10.dp))
                    Text("• $point", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(14.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = { if (index > 0) index-- }, enabled = index > 0) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Назад")
                    }
                    TextButton(onClick = { if (index < spineLessons.lastIndex) index++ }, enabled = index < spineLessons.lastIndex) {
                        Text("Далее")
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Extra diagrams attached to this topic (e.g. osteochondrosis neck/back, finger exercises)
        lesson.extraArts.forEachIndexed { extraIdx, (caption, resId) ->
            item(key = "extra_${lesson.id}_$extraIdx") {
                AnatomyImageCard(
                    title = caption,
                    resource = resId,
                    description = caption,
                    credit = "Нажмите на иллюстрацию, чтобы приблизить детали.",
                    imageHeight = 340
                )
            }
        }

        // Myths & Reality Poster + Structured Cards
        item {
            SectionHeading("Мифы и реальность")
            Spacer(Modifier.height(8.dp))
            AnatomyImageCard(
                title = "Плакат · Разбор 4 частых мифов",
                resource = R.drawable.poster_myths,
                description = "Мифы и реальность о хрусте, прямой спине, постельном режиме и протрузии",
                credit = "Нажмите, чтобы приблизить плакат, или откройте текстовую версию ниже.",
                imageHeight = 360
            )
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Мифы в тексте (${spineMyths.size})", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    TextButton(onClick = { showMyths = !showMyths }) {
                        Text(if (showMyths) "Свернуть" else "Читать")
                    }
                }
                if (showMyths) {
                    spineMyths.forEachIndexed { idx, item ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Spacer(Modifier.height(10.dp))
                        Text("Миф: «${item.myth}»", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(4.dp))
                        Text("На самом деле: ${item.reality}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        if (idx < spineMyths.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        item { SpineMobilityDemo() }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Что дальше", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Анимация выше показывает условную подвижность сегментов. Для практики перейдите к упражнениям или изучите слои мышц в Анатомии.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onExercises, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Text("Упражнения")
                    }
                    OutlinedButton(onClick = onDetailed, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f)) {
                        Text("Анатомия")
                    }
                }
            }
        }
        item { SafetyNote() }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Первоисточники NHS", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                listOf(
                    "NHS · боль в спине" to "https://www.nhs.uk/conditions/back-pain/",
                    "NHS · грыжа диска" to "https://www.nhs.uk/conditions/slipped-disc/",
                    "NHS · остеопороз" to "https://www.nhs.uk/conditions/osteoporosis/"
                ).forEach { (name, url) ->
                    TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }) {
                        Text(name)
                    }
                }
                Text(
                    "Адаптированные справочные материалы. Ссылки открываются в браузере.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SpineMobilityDemo() {
    val phase = loopPhase(true, 9f)
    SurfaceCard(Modifier.fillMaxWidth()) {
        Text("Подвижность сегментов", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(4.dp))
        Text("Плавные небольшие движения многих позвонков складываются в общую гибкость.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
        ) {
            val unit = size.height / 7f
            val bend = sin(phase * 2f * PI.toFloat())
            for (i in 0..4) {
                val y = unit * (i + 1)
                val x = size.width / 2 + bend * (i - 2) * (i - 2) * 2f
                rotate(bend * (i - 2) * 2f, Offset(x, y)) {
                    drawRoundRect(
                        Color(0xFFD6EEE7),
                        Offset(x - unit * .8f, y + unit * .28f),
                        Size(unit * 1.6f, unit * .18f),
                        CornerRadius(unit * .1f)
                    )
                    drawRoundRect(
                        Color(0xFFF5DDB7),
                        Offset(x - unit * .9f, y - unit * .24f),
                        Size(unit * 1.8f, unit * .48f),
                        CornerRadius(unit * .12f)
                    )
                }
            }
        }
    }
}
