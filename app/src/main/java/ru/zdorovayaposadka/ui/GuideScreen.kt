package ru.zdorovayaposadka.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R

internal data class GuideTopic(
    val id: String,
    val art: Int,
    val title: String,
    val intro: String,
    val points: List<String>
)

internal data class GlossaryTerm(
    val id: String,
    val term: String,
    val meaning: String
)

private val workspaceChecklistItems = listOf(
    "monitor" to "Верхний край экрана примерно на уровне глаз",
    "feet" to "Стопы устойчиво стоят на полу или подставке",
    "shoulders" to "Плечи опущены и расслаблены, локти близко к корпусу",
    "keyboard" to "Клавиатура и мышь рядом — не приходится тянуться",
    "wrists" to "Край стола не пережимает запястья",
    "light" to "На экране нет резких бликов, глаза не щурятся"
)

internal val guideTopics = listOf(
    GuideTopic(
        "desk",
        R.drawable.guide_desk,
        "Рабочее место без напряжения",
        "Настройте стол под себя, а не пытайтесь весь день удерживать одну «идеальную» позу.",
        listOf(
            "Поставьте экран прямо перед собой; верхняя граница обычно находится примерно на уровне глаз.",
            "Расположите клавиатуру и мышь достаточно близко, чтобы плечи оставались расслабленными.",
            "Используйте опору спинки и меняйте положение в течение дня."
        )
    ),
    GuideTopic(
        "eyes_20_20_20",
        R.drawable.poster_daily_habits,
        "Глаза и правило 20-20-20",
        "Длительная фокусировка на близком экране утомляет глаза и незаметно заставляет тянуть голову вперёд.",
        listOf(
            "Каждые 20 минут переводите взгляд на объект вдали (около 6 метров) минимум на 20 секунд.",
            "Чаще моргайте и проверяйте, чтобы шрифт на экране читался без наклона к монитору.",
            "Уберите лишние блики от окна или лампы."
        )
    ),
    GuideTopic(
        "phone_neck",
        R.drawable.guide_neck,
        "Телефон в руках («шея смартфона»)",
        "Чем ниже опущен подбородок к груди, тем выше нагрузка на мышцы задней поверхности шеи.",
        listOf(
            "Поднимайте смартфон ближе к уровню глаз, опирая локоть о стол или другую руку.",
            "Если нужно долго читать с телефона — делайте паузы и мягко возвращайте голову в нейтральное положение.",
            "Не тяните шею руками и останавливайтесь при головокружении."
        )
    ),
    GuideTopic(
        "laptop",
        R.drawable.guide_desk,
        "Работа с ноутбуком",
        "У ноутбука экран и клавиатура жёстко связаны, поэтому шея часто наклоняется вниз.",
        listOf(
            "Дома и в офисе используйте простую подставку под ноутбук и внешние клавиатуру с мышью.",
            "В поездке или кафе чаще меняйте позу и сокращайте интервал рабочего таймера (например, до 25 минут).",
            "Не работайте подолгу с ноутбуком на коленях с согнутой спиной."
        )
    ),
    GuideTopic(
        "stand_lift",
        R.drawable.guide_break,
        "Как вставать со стула и поднимать вещи",
        "Плавный перенос веса и участие ног разгружают поясницу в обычных бытовых движениях.",
        listOf(
            "Вставая со стула, поставьте стопы устойчиво, слегка наклоните корпус вперёд с ровной спиной и поднимитесь за счёт ног.",
            "Поднимая коробку или сумку, присядьте сгибая колени и держите груз ближе к телу.",
            "Избегайте резких скручиваний с весом в руках."
        )
    ),
    GuideTopic(
        "break",
        R.drawable.guide_break,
        "Меняйте положение в течение дня",
        "Даже удобную позу полезно регулярно сменять — лучшая поза всегда следующая.",
        listOf(
            "В подходящий момент встаньте, пройдитесь или переключитесь на задачу стоя.",
            "Если встать нельзя, мягко пошевелите стопами, расслабьте кисти и измените опору корпуса.",
            "Таймер перерывов помогает не пропускать паузы в потоке работы."
        )
    ),
    GuideTopic(
        "breathing",
        R.drawable.guide_breathing,
        "Спокойное дыхание во время паузы",
        "Несколько спокойных дыхательных циклов помогают опустить плечи и снизить напряжение.",
        listOf(
            "Сядьте удобно и расслабьте плечи; можно легко положить ладони на нижние рёбра.",
            "Дышите в привычном темпе с мягким удлинённым выдохом, без форсированных вдохов.",
            "При головокружении или дискомфорте прекратите практику."
        )
    ),
    GuideTopic(
        "wrists",
        R.drawable.guide_wrists,
        "Кисти и клавиатура",
        "Подберите положение рук, при котором запястья остаются почти прямыми.",
        listOf(
            "Держите клавиатуру рядом, расслабьте плечи и избегайте давления краем стола на запястья.",
            "В паузу уберите руки с клавиатуры, встряхните кисти и сделайте круги или раскрытие пальцев.",
            "При стойком онемении или слабости обратитесь к врачу."
        )
    ),
    GuideTopic(
        "feet",
        R.drawable.guide_feet,
        "Опора для стоп",
        "Устойчивая опора помогает разгрузить поясницу и улучшить кровообращение в ногах.",
        listOf(
            "Поставьте стопы полностью на пол или используйте устойчивую подставку.",
            "Не прижимайте край сиденья к подколенной области; подберите глубину посадки по ощущениям.",
            "Периодически делайте круги стопами и вставайте на короткую прогулку."
        )
    )
)

internal val glossaryTerms = listOf(
    GlossaryTerm("lordosis", "Лордоз", "Естественный плавный изгиб позвоночника вперёд в шейном и поясничном отделах. Помогает пружинить нагрузку при ходьбе."),
    GlossaryTerm("kyphosis", "Кифоз", "Естественный мягкий изгиб позвоночника назад в грудном отделе. Становится проблемой только при выраженном усилении или боли."),
    GlossaryTerm("protrusion", "Протрузия", "Небольшое равномерное выпячивание межпозвонкового диска без разрыва его наружного кольца. Часто встречается на МРТ без каких-либо жалоб."),
    GlossaryTerm("hernia", "Грыжа диска", "Выход части внутренней ткани диска за пределы его контура. Симптомы возникают не всегда, а главным образом при раздражении соседнего нервного корешка."),
    GlossaryTerm("osteophytes", "Остеофиты", "Небольшие костные разрастания по краям позвонков — естественная реакция организма на нагрузку и возраст, помогающая стабилизировать сегмент."),
    GlossaryTerm("facet", "Фасеточный сустав", "Небольшой сустав между соседними позвонками сзади. Направляет движения спины и может реагировать на резкий прогиб назад."),
    GlossaryTerm("spasm", "Мышечный спазм", "Защитное перенапряжение мышц в ответ на усталость, стресс или раздражение. Часто смягчается после отдыха, тепла (при отсутствии воспаления) и лёгкого движения."),
    GlossaryTerm("ergonomics", "Эргономика", "Подстройка стола, стула, экрана и режима пауз под конкретного человека, чтобы тело меньше уставало в течение дня.")
)

@Composable
fun GuideScreen(
    onBack: (() -> Unit)? = null,
    showHeader: Boolean = true,
    highlightId: String? = null
) {
    val context = LocalContext.current
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val prefs = remember(context) { context.getSharedPreferences("workspace_checklist_v1", Context.MODE_PRIVATE) }
    var checkedSet by remember {
        mutableStateOf(
            workspaceChecklistItems.map { it.first }.filter { prefs.getBoolean(it, false) }.toSet()
        )
    }
    var showGlossary by rememberSaveable(highlightId) {
        mutableStateOf(highlightId != null && glossaryTerms.any { it.id == highlightId })
    }

    val orderedTopics = remember(highlightId) {
        if (highlightId != null && guideTopics.any { it.id == highlightId }) {
            listOf(guideTopics.first { it.id == highlightId }) + guideTopics.filter { it.id != highlightId }
        } else {
            guideTopics
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 20.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                if (onBack != null) BackHeader("Наглядный гид", onBack, subtitle = "Эргономика, чек-лист и словарь")
                else {
                    Text("Наглядный гид", style = MaterialTheme.typography.headlineLarge)
                    Text("Практика для рабочего места и быта", color = secondary)
                }
            }
        }

        // Interactive Workspace Checklist
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Проверь своё рабочее место", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Отмечено ${checkedSet.size} из ${workspaceChecklistItems.size}",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (checkedSet.isNotEmpty()) {
                        TextButton(onClick = {
                            val editor = prefs.edit()
                            workspaceChecklistItems.forEach { editor.putBoolean(it.first, false) }
                            editor.apply()
                            checkedSet = emptySet()
                        }) { Text("Сбросить") }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { checkedSet.size.toFloat() / workspaceChecklistItems.size },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                workspaceChecklistItems.forEach { (key, label) ->
                    val isChecked = key in checkedSet
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val next = !isChecked
                                prefs.edit().putBoolean(key, next).apply()
                                checkedSet = if (next) checkedSet + key else checkedSet - key
                            }
                            .padding(vertical = 4.dp)
                    ) {
                        Checkbox(
                            checked = isChecked,
                            onCheckedChange = { next ->
                                prefs.edit().putBoolean(key, next).apply()
                                checkedSet = if (next) checkedSet + key else checkedSet - key
                            }
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // Daily comfort habits poster (zoomable)
        item {
            AnatomyImageCard(
                title = "Памятка · Правила комфорта на каждый день",
                resource = R.drawable.poster_daily_habits,
                description = "Плакат: правило 20-20-20, телефон в руках, работа с ноутбуком, как вставать и поднимать вещи",
                credit = "Нажмите на плакат, чтобы увеличить и рассмотреть все советы.",
                imageHeight = 380
            )
        }

        // Practical Topics
        items(orderedTopics, key = { it.id }) { topic ->
            SurfaceCard(Modifier.fillMaxWidth()) {
                if (topic.art != R.drawable.poster_daily_habits) {
                    Image(
                        painterResource(topic.art),
                        contentDescription = "Иллюстрация: ${topic.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFFF6F2EA)),
                        contentScale = ContentScale.Fit
                    )
                    Spacer(Modifier.height(14.dp))
                }
                Text(topic.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(6.dp))
                Text(topic.intro)
                topic.points.forEachIndexed { index, point ->
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("${index + 1}.", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
                        Text(point, modifier = Modifier.weight(1f), color = secondary)
                    }
                }
            }
        }

        // Simple Glossary of Terms
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Словарь простых терминов", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${glossaryTerms.size} частых слов из описаний снимков и статей",
                            color = secondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    TextButton(onClick = { showGlossary = !showGlossary }) {
                        Text(if (showGlossary) "Свернуть" else "Открыть")
                    }
                }
                if (showGlossary) {
                    Spacer(Modifier.height(8.dp))
                    glossaryTerms.forEachIndexed { idx, item ->
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Spacer(Modifier.height(10.dp))
                        Text(item.term, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(2.dp))
                        Text(item.meaning, color = secondary, style = MaterialTheme.typography.bodyMedium)
                        if (idx < glossaryTerms.lastIndex) Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }

        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Когда остановиться", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(6.dp))
                Text("Прекратите занятие при боли, головокружении, онемении или ухудшении самочувствия. При травмах, заболеваниях позвоночника или остеопорозе согласуйте нагрузку с врачом.")
            }
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Рекомендуемые материалы", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text("Ориентиры рабочего места: WorkSafe New Zealand и HSE Ireland. Справочная анатомия: OpenStax.", color = secondary)
                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.worksafe.govt.nz/topic-and-industry/working-from-home/setting-up-a-healthy-workstation-when-working-from-home"))) }) { Text("WorkSafe: рабочее место") }
                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://healthservice.hse.ie/staff/procedures-guidelines/working-from-home/setting-up-your-workspace"))) }) { Text("HSE: настройка рабочего места") }
                TextButton(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://openstax.org/books/anatomy-and-physiology/pages/7-4-the-thoracic-cage"))) }) { Text("OpenStax: грудная клетка") }
            }
        }
    }
}
