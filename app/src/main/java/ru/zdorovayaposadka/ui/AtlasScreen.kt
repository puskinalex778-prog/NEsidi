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

private data class BodyRegion(val id: String, val title: String, val description: String, val function: String, val related: String, val program: String)

private val bodyRegions = listOf(
    BodyRegion("neck", "Шея", "Шейный отдел соединяет голову с туловищем.", "Движения головы и поддержка её положения", "neck_turn", "neck"),
    BodyRegion("shoulders", "Плечи", "Плечевой пояс помогает двигать руками.", "Подъём и вращение рук", "shoulder_roll", "neck"),
    BodyRegion("upper_back", "Грудной отдел", "Грудной отдел позвоночника расположен в средней части спины и включает 12 позвонков (T1–T12), с которыми связаны рёбра.", "Поддержка корпуса и движения грудной клетки", "seated_twist", "back"),
    BodyRegion("lower_back", "Поясница", "Нижняя часть спины несёт основную нагрузку корпуса.", "Поддержка и мягкие движения туловища", "pelvis_tilt", "back"),
    BodyRegion("hips", "Тазобедренные суставы", "Соединяют таз и бедренные кости.", "Ходьба и смена положения тела", "walk", "joints")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AtlasScreen(
    exercises: List<Exercise>,
    onExercise: (String) -> Unit,
    onProgram: (String) -> Unit,
    onGuide: () -> Unit,
    showHeader: Boolean = true
) {
    var back by rememberSaveable { mutableStateOf(true) }
    var regionId by rememberSaveable { mutableStateOf("upper_back") }
    var thoracicBack by rememberSaveable { mutableStateOf(true) }
    var showSources by rememberSaveable { mutableStateOf(false) }
    val selected = bodyRegions.first { it.id == regionId }
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 12.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                Text("Узнай своё тело", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                Text("Атлас движения", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(4.dp))
                Text("Рассмотрите схемы и выберите интересующую область ниже", color = secondary)
            }
        }
        item {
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
                credit = "Нажмите на схему, чтобы приблизить. Справочные материалы OpenStax доступны ниже.",
                imageHeight = 380
            )
        }
        item {
            SectionHeading("Области тела")
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                bodyRegions.forEach { region -> Tag(region.title, region.id == regionId) { regionId = region.id } }
            }
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth()) {
                Text(selected.title, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(selected.description)
                Spacer(Modifier.height(8.dp))
                Text("Роль: ${selected.function}", color = secondary)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (exercises.any { it.id == selected.related }) {
                        TextButton(onClick = { onExercise(selected.related) }) { Text("Упражнение ›") }
                    }
                    TextButton(onClick = { onProgram(selected.program) }) { Text("Программа ›") }
                }
            }
        }
        item {
            SurfaceCard(Modifier.fillMaxWidth(), onClick = onGuide) {
                Text("Наглядный гид ›", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(4.dp))
                Text("8 иллюстрированных тем о посадке, дыхании и рабочем месте", color = secondary)
            }
        }
        item {
            SectionHeading("Грудная область")
            Spacer(Modifier.height(6.dp))
            Text("Грудной отдел позвоночника находится позади грудной клетки. Рёбра соединяются с ним сзади, грудина расположена спереди.", color = secondary)
            Spacer(Modifier.height(12.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Tag("Спереди", !thoracicBack) { thoracicBack = false }
                Tag("Сзади", thoracicBack) { thoracicBack = true }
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
            item { AnatomyImageCard("OpenStax · мышцы спины", R.drawable.anatomy_back_deep, "Схема OpenStax: поверхностные и глубокие мышцы спины", "OpenStax College · 1117 Muscles of the Back · CC BY 3.0", imageHeight = 350) }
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
