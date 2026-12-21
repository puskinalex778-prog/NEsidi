package ru.zdorovayaposadka.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R
import ru.zdorovayaposadka.data.Exercise

internal data class BodyRegion(
    val id: String,
    val title: String,
    val description: String,
    val function: String,
    val normalFeel: String,
    val seeDoctor: String,
    val related: String,
    val program: String,
    val art: Int? = null
)

internal val atlasBodyRegions = listOf(
    BodyRegion(
        id = "neck",
        title = "Шея",
        description = "Шейный отдел (C1–C7) соединяет голову с туловищем и отвечает за плавные повороты и наклоны.",
        function = "Движения головы, поддержка её положения и проведение нервных путей к рукам.",
        normalFeel = "Лёгкая усталость к концу рабочего дня, проходящая после смены позы и мягкой разминки.",
        seeDoctor = "Онемение или слабость в руке/пальцах, головокружение, резкая боль после травмы.",
        related = "neck_turn",
        program = "neck",
        art = R.drawable.spine_osteochondrosis_neck
    ),
    BodyRegion(
        id = "scapula",
        title = "Лопатки и верх спины",
        description = "Межлопаточная зона (трапециевидная и ромбовидные мышцы) стабилизирует плечевой пояс при работе руками.",
        function = "Удержание лопаток, поддержка осанки и разгрузка шеи.",
        normalFeel = "Ощущение скованности между лопатками после долгого сидения за монитором.",
        seeDoctor = "Боль в грудной клетке с одышкой, резкая жгучая боль, не зависящая от движения.",
        related = "chest_open",
        program = "neck",
        art = R.drawable.atlas_scapula
    ),
    BodyRegion(
        id = "shoulders",
        title = "Плечи",
        description = "Плечевой пояс обеспечивает широкий диапазон движений рук при печати, письме и в быту.",
        function = "Подъём, отведение и вращение рук.",
        normalFeel = "Умеренное напряжение надплечий при стрессе или высоком столе.",
        seeDoctor = "Невозможность поднять руку, острая боль по ночам, выраженный отёк сустава.",
        related = "shoulder_roll",
        program = "neck"
    ),
    BodyRegion(
        id = "upper_back",
        title = "Грудной отдел",
        description = "Средняя часть спины включает 12 позвонков (T1–T12), соединённых с рёбрами в прочный каркас.",
        function = "Поддержка корпуса, защита органов грудной клетки и участие в дыхании.",
        normalFeel = "Желание потянуться и раскрыть грудную клетку после долгой работы сидя.",
        seeDoctor = "Опоясывающая боль, затруднённое дыхание, боль после падения или при остеопорозе.",
        related = "seated_twist",
        program = "back",
        art = R.drawable.thoracic_back
    ),
    BodyRegion(
        id = "lower_back",
        title = "Поясница",
        description = "Поясничный отдел (L1–L5) принимает основную нагрузку корпуса при сидении, стоянии и вставании.",
        function = "Опора туловища, наклоны и плавная амортизация нагрузки.",
        normalFeel = "Кратковременная скованность при вставании со стула, уменьшающаяся при спокойной ходьбе.",
        seeDoctor = "Боль, отдающая в ногу, онемение стопы или области таза, слабость в ногах, температура.",
        related = "pelvis_tilt",
        program = "back",
        art = R.drawable.spine_osteochondrosis_back
    ),
    BodyRegion(
        id = "wrists",
        title = "Кисти и запястья",
        description = "Мышцы-сгибатели предплечья, сухожилия и карпальный канал обеспечивают точные движения пальцев.",
        function = "Работа с клавиатурой, мышью, хват и мелкая моторика.",
        normalFeel = "Лёгкая усталость предплечий после долгого набора текста.",
        seeDoctor = "Постоянное онемение пальцев, ночные покалывания, выпадение предметов из рук.",
        related = "wrist_circle",
        program = "joints",
        art = R.drawable.atlas_wrists
    ),
    BodyRegion(
        id = "hips",
        title = "Тазобедренные суставы",
        description = "Крупные суставы, соединяющие таз и бедренные кости; при долгом сидении их передняя часть укорачивается.",
        function = "Ходьба, вставание со стула и распределение веса.",
        normalFeel = "Ощущение «затёкших» ног после часа без перерыва.",
        seeDoctor = "Хромота, резкая боль в паху при шаге, боль после падения.",
        related = "walk",
        program = "joints"
    ),
    BodyRegion(
        id = "ankles",
        title = "Стопы и голеностоп",
        description = "Икроножные мышцы, ахиллово сухожилие и голеностоп работают как «мышечная помпа» для кровообращения.",
        function = "Опора при стоянии и возврат венозной крови от ног вверх.",
        normalFeel = "Лёгкая тяжесть в голенях к вечеру, проходящая после прогулки и вращений стопами.",
        seeDoctor = "Односторонний плотный отёк, покраснение и жар в голени, резкая боль при опоре.",
        related = "ankle_circle",
        program = "joints",
        art = R.drawable.atlas_ankles
    )
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtlasScreen(
    exercises: List<Exercise>,
    onExercise: (String) -> Unit,
    onProgram: (String) -> Unit,
    onGuide: () -> Unit,
    showHeader: Boolean = true,
    initialRegionId: String? = null
) {
    var back by rememberSaveable { mutableStateOf(true) }
    var deepLayer by rememberSaveable { mutableStateOf(false) }
    var regionId by rememberSaveable { mutableStateOf(initialRegionId ?: "scapula") }
    var thoracicBack by rememberSaveable { mutableStateOf(true) }
    var showSources by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(initialRegionId) {
        if (initialRegionId != null && atlasBodyRegions.any { it.id == initialRegionId }) {
            regionId = initialRegionId
        }
    }

    val selected = atlasBodyRegions.firstOrNull { it.id == regionId } ?: atlasBodyRegions.first()
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 12.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                Text("Где что находится", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text("Анатомия движения", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text("Выберите область тела или переключите слои мышц — любую схему можно приблизить", color = secondary)
            }
        }

        // Interactive labeled back muscle layers (Superficial <-> Deep)
        item {
            SectionHeading("Слои мышц спины с подписями")
            Spacer(Modifier.height(8.dp))
            SegmentedTabs(
                options = listOf("Поверхностные мышцы", "Глубокие мышцы"),
                selectedIndex = if (deepLayer) 1 else 0,
                onSelect = { deepLayer = it == 1 }
            )
        }
        item {
            AnatomyImageCard(
                title = if (deepLayer) "Глубокие мышцы спины" else "Поверхностные мышцы спины",
                resource = if (deepLayer) R.drawable.anatomy_back_deep else R.drawable.anatomy_back_superficial,
                description = if (deepLayer) "Схема глубоких мышц спины с русскими подписями" else "Схема поверхностных мышц спины с русскими подписями",
                credit = "Нажмите на схему, чтобы увеличить и прочитать все подписи.",
                imageHeight = 380
            )
        }

        // Body Regions Selector (8 regions including scapula, wrists, ankles)
        item {
            SectionHeading("Области тела (${atlasBodyRegions.size})")
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                atlasBodyRegions.forEach { region ->
                    Tag(region.title, region.id == regionId) { regionId = region.id }
                }
            }
        }
        item(key = selected.id) {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text(selected.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(selected.description)
                Spacer(Modifier.height(8.dp))
                Text("Роль: ${selected.function}", color = secondary)
                Spacer(Modifier.height(12.dp))
                Text("Обычные ощущения", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(2.dp))
                Text(selected.normalFeel, color = secondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Text("Когда обратиться к врачу", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(2.dp))
                Text(selected.seeDoctor, color = secondary, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (exercises.any { it.id == selected.related }) {
                        TextButton(onClick = { onExercise(selected.related) }) { Text("Упражнение ›") }
                    }
                    TextButton(onClick = { onProgram(selected.program) }) { Text("Программа ›") }
                }
            }
        }
        if (selected.art != null) {
            item(key = "art_${selected.id}") {
                AnatomyImageCard(
                    title = "Схема: ${selected.title}",
                    resource = selected.art,
                    description = "Крупная анатомическая схема области «${selected.title}»",
                    credit = "Нажмите на иллюстрацию, чтобы приблизить детали.",
                    imageHeight = 360
                )
            }
        }

        // Full body overview (Back / Front)
        item {
            SectionHeading("Общий обзор мышц")
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("Вид сзади", back) { back = true }
                Tag("Вид спереди", !back) { back = false }
            }
        }
        item {
            AnatomyImageCard(
                title = if (back) "Мышцы · вид сзади" else "Мышцы · вид спереди",
                resource = if (back) R.drawable.atlas_back else R.drawable.atlas_front,
                description = if (back) "Обзорная схема мышц со спины" else "Обзорная схема мышц спереди",
                credit = "Нажмите на схему, чтобы приблизить.",
                imageHeight = 380
            )
        }

        // Thoracic region
        item {
            SectionHeading("Грудная клетка")
            Spacer(Modifier.height(6.dp))
            Text("Грудной отдел позвоночника находится позади грудной клетки. Рёбра соединяются с ним сзади, грудина расположена спереди.", color = secondary)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("Сзади", thoracicBack) { thoracicBack = true }
                Tag("Спереди", !thoracicBack) { thoracicBack = false }
            }
        }
        item {
            AnatomyImageCard(
                title = if (thoracicBack) "Грудная клетка · сзади" else "Грудная клетка · спереди",
                resource = if (thoracicBack) R.drawable.thoracic_back else R.drawable.thoracic_front,
                description = "Схема грудной клетки; зелёным выделена область грудного отдела позвоночника",
                credit = "Условный ориентир расположения грудного отдела (не для диагностики).",
                imageHeight = 330
            )
        }

        // OpenStax reference diagrams
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text("Справочные схемы OpenStax", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text("Оригинальные анатомические иллюстрации по открытым лицензиям CC BY.", color = secondary)
                TextButton(onClick = { showSources = !showSources }) {
                    Text(if (showSources) "Скрыть справочные схемы" else "Показать справочные схемы")
                }
            }
        }
        if (showSources) {
            item { AnatomyImageCard("OpenStax · мышцы спереди", R.drawable.anatomy_front, "Схема OpenStax: мышцы спереди", "OpenStax · Wikimedia Commons · CC BY 4.0") }
            item { AnatomyImageCard("OpenStax · мышцы сзади", R.drawable.anatomy_back, "Схема OpenStax: мышцы сзади", "OpenStax · Wikimedia Commons · CC BY 4.0") }
        }

        item {
            SurfaceCard(Modifier.fillMaxWidth(), onClick = onGuide) {
                Text("Перейти в Наглядный гид ›", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(4.dp))
                Text("Чек-лист рабочего места, повседневные привычки и словарь терминов", color = secondary)
            }
        }
        item {
            Text(
                "Атлас носит ознакомительный характер и не предназначен для самодиагностики.",
                color = secondary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}
