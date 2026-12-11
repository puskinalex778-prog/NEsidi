package ru.zdorovayaposadka.ui

import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ru.zdorovayaposadka.HealthyApp
import ru.zdorovayaposadka.data.Exercise
import ru.zdorovayaposadka.data.Preferences

@Composable
internal fun motionIsReduced(): Boolean {
    val context = LocalContext.current
    val prefs by (context.applicationContext as HealthyApp).repository.preferences.collectAsStateWithLifecycle(initialValue = Preferences())
    return prefs.reduceMotion || Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
}

@Composable
internal fun teachingIsVisible(): Boolean {
    val owner = LocalLifecycleOwner.current
    var visible by remember(owner) { mutableStateOf(owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) }
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, _ -> visible = owner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED) }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    return visible
}

/** Continuous loop used by the spine mobility schematic; respects background and reduced-motion settings. */
@Composable
internal fun loopPhase(active: Boolean, periodSeconds: Float = 8f): Float {
    val visible = teachingIsVisible()
    val reduced = motionIsReduced()
    var phase by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(active, visible, reduced, periodSeconds) {
        if (reduced) phase = 0f
        if (active && visible && !reduced) {
            var last = 0L
            while (true) withFrameNanos { now ->
                if (last != 0L) phase = (phase + ((now - last).coerceAtMost(100_000_000L) / 1_000_000_000f) / periodSeconds) % 1f
                last = now
            }
        }
    }
    return phase
}

@Composable
fun AlinaExerciseDemo(exercise: Exercise, modifier: Modifier = Modifier, active: Boolean = true) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(
            painter = painterResource(exerciseArtwork(exercise.id)),
            contentDescription = "Иллюстрация упражнения: ${exercise.title}",
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(8.dp),
            contentScale = ContentScale.Fit
        )
        Text("Схема упражнения", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Text(
            "Двигайтесь плавно и в комфортной амплитуде, без боли. Подробные шаги указаны в инструкции ниже.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
