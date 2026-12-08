package ru.zdorovayaposadka.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.Exercise
import kotlin.math.PI
import kotlin.math.sin

private data class SpineLesson(val id: String, val shortTitle: String, val title: String, val art: Int, val intro: String, val points: List<String>)

private val spineLessons = listOf(
    SpineLesson(
        "regions",
        "Отделы",
        "Позвоночник — подвижная опора",
        R.drawable.spine_cartoon,
        "Это не жёсткая конструкция, а гибкая система позвонков, дисков, суставов, связок и мышц.",
        listOf(
            "Шейный отдел: обычно 7 позвонков; поддерживает голову и участвует в её поворотах и наклонах.",
            "Грудной отдел: 12 позвонков, связанных с рёбрами. Поясничный: обычно 5 позвонков, участвующих в движениях корпуса.",
            "Ниже находятся крестец и копчик. Естественные изгибы нормальны — не нужно весь день сидеть идеально ровно."
        )
    ),
    SpineLesson(
        "disc",
        "Диски",
        "Диск — эластичный амортизатор",
        R.drawable.spine_disc,
        "Межпозвонковые диски помогают распределять нагрузку и обеспечивают плавную подвижность.",
        listOf(
            "Снаружи находится плотное фиброзное кольцо, внутри — более мягкая центральная часть.",
            "Обычные повседневные движения не означают, что диск «стирается». Нагрузку подбирают по самочувствию.",
            "Массаж и упражнения не «вправляют» диск на место — их цель в мягкой подвижности и комфорте."
        )
    ),
    SpineLesson(
        "bulge",
        "Грыжа",
        "Протрузия и грыжа: что важно знать",
        R.drawable.spine_bulge,
        "При изменении формы диска часть его ткани может выпячиваться, но находка на снимке не всегда объясняет боль.",
        listOf(
            "Некоторые изменения дисков встречаются и без симптомов. При раздражении нерва могут возникать отдающая боль, онемение или слабость.",
            "Решение о лечении принимают по жалобам и очному осмотру врача, иногда с дополнительным обследованием.",
            "При новых или усиливающихся симптомах обратитесь к специалисту и не выполняйте упражнения через боль."
        )
    ),
    SpineLesson(
        "muscles",
        "Мышцы",
        "Мышцы поддерживают движение",
        R.drawable.spine_muscles,
        "Мышцы спины и корпуса работают согласованно, помогая менять положение и удерживать баланс.",
        listOf(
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
        "На ощущения в спине влияет множество факторов: поза, длительность сидения, сон и общий уровень стресса.",
        listOf(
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
        "При остеопорозе костная ткань становится более хрупкой, поэтому важен бережный подбор упражнений.",
        listOf(
            "Часто выраженных симптомов нет до травмы. Плотность костей оценивает врач с помощью обследований.",
            "Новая боль в спине даже после небольшого падения или неловкого движения требует внимания специалиста.",
            "При диагностированном остеопорозе или высоком риске переломов комплекс подбирают индивидуально с врачом."
        )
    ),
    SpineLesson(
        "posture",
        "Осанка",
        "Не идеальная поза, а смена положений",
        R.drawable.alina_seated,
        "Удобная опора и регулярные перерывы практичнее попыток весь день сидеть по линейке.",
        listOf(
            "Расположите экран прямо перед собой на комфортном расстоянии, а клавиатуру — достаточно близко к корпусу.",
            "Дайте стопам устойчивую опору. Вставайте и немного проходитесь при каждом удобном случае.",
            "Таймер перерывов — дружелюбное напоминание о движении, а не жёсткая норма."
        )
    ),
    SpineLesson(
        "help",
        "Срочная помощь",
        "Когда нужна срочная консультация",
        R.drawable.spine_cartoon,
        "Не продолжайте упражнения при появлении тревожных симптомов.",
        listOf(
            "Боль в спине в сочетании с нарушением мочеиспускания или контроля кишечника, онемением в области таза либо слабостью в ногах требует немедленной помощи врача.",
            "После серьёзной травмы, падения или при боли в груди также необходима неотложная оценка.",
            "В экстренной ситуации позвоните 112 или 103 (или по местному номеру экстренных служб)."
        )
    )
)

@Composable
fun AtlasHubScreen(
    exercises: List<Exercise>,
    onExercise: (String) -> Unit,
    onProgram: (String) -> Unit,
    onExercises: () -> Unit
) {
    var tabIndex by rememberSaveable { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Атлас и знания", style = MaterialTheme.typography.headlineLarge)
            SegmentedTabs(
                options = listOf("Школа спины", "Анатомия", "Гид"),
                selectedIndex = tabIndex,
                onSelect = { tabIndex = it }
            )
        }
        when (tabIndex) {
            0 -> SpineSchoolScreen(
                onBack = null,
                onExercises = onExercises,
                onDetailed = { tabIndex = 1 },
                showHeader = false
            )
            1 -> AtlasScreen(
                exercises = exercises,
                onExercise = onExercise,
                onProgram = onProgram,
                onGuide = { tabIndex = 2 },
                showHeader = false
            )
            else -> GuideScreen(onBack = null, showHeader = false)
        }
    }
}

@Composable
fun SpineSchoolScreen(
    onBack: (() -> Unit)? = null,
    onExercises: () -> Unit,
    onDetailed: () -> Unit,
    showHeader: Boolean = true
) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val lesson = spineLessons[index]
    val context = LocalContext.current

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 20.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                if (onBack != null) BackHeader("Школа спины", onBack, subtitle = "Простая анатомия и частые вопросы")
                else {
                    Text("Школа спины", style = MaterialTheme.typography.headlineLarge)
                    Text("Простая анатомия и понятные ответы", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
        item(key = lesson.id) {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Image(
                    painterResource(lesson.art),
                    contentDescription = lesson.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    "Тема ${index + 1} из ${spineLessons.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(4.dp))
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
        item { SpineMobilityDemo() }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Что дальше", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Анимация выше показывает условную подвижность сегментов. Для практики перейдите к упражнениям или изучите подробные схемы.",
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
