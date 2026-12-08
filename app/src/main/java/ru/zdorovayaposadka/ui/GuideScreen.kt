package ru.zdorovayaposadka.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ru.zdorovayaposadka.R

private data class GuideTopic(val id: String, val art: Int, val title: String, val intro: String, val points: List<String>)

private val guideTopics = listOf(
    GuideTopic("desk", R.drawable.guide_desk, "Рабочее место без напряжения", "Настройте стол под себя, а не пытайтесь весь день удерживать одну «идеальную» позу.", listOf("Поставьте экран прямо перед собой; верхняя граница обычно находится примерно на уровне глаз.", "Расположите клавиатуру и мышь достаточно близко, чтобы плечи оставались расслабленными.", "Используйте опору спинки и меняйте положение в течение дня.")),
    GuideTopic("break", R.drawable.guide_break, "Меняйте положение в течение дня", "Даже удобную позу полезно регулярно сменять.", listOf("В подходящий момент встаньте, пройдитесь или переключитесь на другую задачу.", "Если встать нельзя, мягко пошевелите стопами, расслабьте кисти и измените опору корпуса.", "Выберите комфортный ритм напоминаний без перегрузки.")),
    GuideTopic("neck", R.drawable.guide_neck, "Шея: движение без усилия", "Шея поддерживает голову и позволяет мягко поворачивать и наклонять её.", listOf("Смотрите на экран без необходимости постоянно задирать или опускать голову.", "Поворачивайте голову плавно и в комфортной амплитуде; не тяните её руками.", "При боли, головокружении или онемении прекратите упражнение.")),
    GuideTopic("spine", R.drawable.spine_cartoon, "Отделы позвоночника", "Позвоночник — подвижная опора, состоящая из нескольких отделов.", listOf("Шейный отдел: обычно 7 позвонков, поддержка и движения головы.", "Грудной отдел: 12 позвонков (T1–T12), связанных с рёбрами.", "Поясничный отдел: обычно 5 позвонков; ниже расположены крестец и копчик.")),
    GuideTopic("disc", R.drawable.spine_disc, "Межпозвонковые диски", "Межпозвонковые диски помогают распределять нагрузку и участвуют в подвижности.", listOf("Диск включает наружное фиброзное кольцо и более мягкую центральную часть.", "Схема показывает строение в упрощённом виде и не является диагностической моделью.", "При сохраняющихся симптомах проконсультируйтесь со специалистом.")),
    GuideTopic("breathing", R.drawable.guide_breathing, "Спокойное дыхание во время паузы", "Несколько спокойных дыхательных циклов помогают снять лишнее напряжение.", listOf("Сядьте удобно и опустите плечи. Можно легко положить ладони на боковые поверхности нижних рёбер.", "Дышите в привычном ритме, без форсированных глубоких вдохов и задержек дыхания.", "При головокружении или дискомфорте остановитесь.")),
    GuideTopic("wrists", R.drawable.guide_wrists, "Кисти и клавиатура", "Подберите положение рук, при котором не нужно сильно сгибать запястья или тянуться к мыши.", listOf("Держите клавиатуру рядом, расслабьте плечи и избегайте давления краем стола на запястья.", "Во время паузы уберите руки с клавиатуры, расслабьте пальцы и плавно раскройте ладони.", "При стойком онемении или слабости обратитесь к врачу.")),
    GuideTopic("feet", R.drawable.guide_feet, "Опора для стоп", "Устойчивая опора помогает подобрать комфортную посадку.", listOf("Поставьте стопы на пол или используйте устойчивую подставку.", "Не прижимайте край сиденья к подколенной области; подберите глубину посадки по ощущениям.", "Периодически меняйте положение ног и вставайте."))
)

@Composable
fun GuideScreen(onBack: (() -> Unit)? = null, showHeader: Boolean = true) {
    val context = LocalContext.current
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = if (showHeader) 20.dp else 4.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeader) {
            item {
                if (onBack != null) BackHeader("Наглядный гид", onBack, subtitle = "8 тем о теле, перерывах и посадке")
                else {
                    Text("Наглядный гид", style = MaterialTheme.typography.headlineLarge)
                    Text("Понятно о движении и комфорте за столом", color = secondary)
                }
            }
        }
        items(guideTopics, key = { it.id }) { topic ->
            SurfaceCard(Modifier.fillMaxWidth()) {
                Image(
                    painterResource(topic.art),
                    contentDescription = "Иллюстрация: ${topic.title}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF6F2EA)),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(14.dp))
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
