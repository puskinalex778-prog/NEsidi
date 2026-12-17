package ru.zdorovayaposadka.ui

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper
import ru.zdorovayaposadka.R

/**
 * Plays short pre-generated Russian voice cues sequentially with transient ducking audio focus,
 * so background music in headphones softly lowers during a cue and resumes smoothly afterward.
 */
object VoiceCoach {
    private val lock = Any()
    private val queue = ArrayDeque<Int>()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var player: MediaPlayer? = null
    private var focusRequest: AudioFocusRequest? = null
    private var appContext: Context? = null
    private var onQueueFinished: (() -> Unit)? = null

    private val speechAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    fun play(
        context: Context,
        vararg resIds: Int,
        interrupt: Boolean = true,
        onComplete: (() -> Unit)? = null
    ) {
        val valid = resIds.filter { it != 0 }
        if (valid.isEmpty()) {
            if (onComplete != null) mainHandler.post { onComplete() }
            return
        }
        synchronized(lock) {
            appContext = context.applicationContext
            if (interrupt) {
                queue.clear()
                onQueueFinished = null
                releasePlayerLocked()
            }
            if (onComplete != null) {
                onQueueFinished = onComplete
            }
            valid.forEach { queue.addLast(it) }
            if (player == null) {
                playNextLocked()
            }
        }
    }

    fun stop() {
        synchronized(lock) {
            queue.clear()
            onQueueFinished = null
            releasePlayerLocked()
            abandonFocusLocked()
        }
    }

    private fun playNextLocked() {
        val ctx = appContext ?: return
        val nextId = queue.removeFirstOrNull()
        if (nextId == null) {
            val callback = onQueueFinished
            onQueueFinished = null
            abandonFocusLocked()
            if (callback != null) mainHandler.post { callback() }
            return
        }
        requestFocusLocked(ctx)
        val mp = MediaPlayer()
        try {
            val afd = ctx.resources.openRawResourceFd(nextId)
            if (afd == null) {
                mp.release()
                playNextLocked()
                return
            }
            mp.setAudioAttributes(speechAttributes)
            mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            mp.setOnCompletionListener {
                synchronized(lock) {
                    if (player === it) {
                        releasePlayerLocked()
                        playNextLocked()
                    }
                }
            }
            mp.setOnErrorListener { failed, _, _ ->
                synchronized(lock) {
                    if (player === failed) {
                        releasePlayerLocked()
                        playNextLocked()
                    }
                }
                true
            }
            mp.prepare()
            player = mp
            mp.start()
        } catch (_: Exception) {
            try { mp.release() } catch (_: Exception) {}
            player = null
            playNextLocked()
        }
    }

    private fun releasePlayerLocked() {
        player?.let {
            try {
                if (it.isPlaying) it.stop()
            } catch (_: Exception) {}
            try {
                it.release()
            } catch (_: Exception) {}
        }
        player = null
    }

    private fun requestFocusLocked(context: Context) {
        if (focusRequest != null) return
        val audioManager = context.getSystemService(AudioManager::class.java) ?: return
        val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(speechAttributes)
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { }
            .build()
        if (audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
            focusRequest = req
        }
    }

    private fun abandonFocusLocked() {
        val req = focusRequest ?: return
        val ctx = appContext ?: return
        val audioManager = ctx.getSystemService(AudioManager::class.java)
        try {
            audioManager?.abandonAudioFocusRequest(req)
        } catch (_: Exception) {}
        focusRequest = null
    }

    fun onboardingStep(index: Int): Int = when (index) {
        0 -> R.raw.voice_onb_1
        1 -> R.raw.voice_onb_2
        2 -> R.raw.voice_onb_3
        3 -> R.raw.voice_onb_4
        4 -> R.raw.voice_onb_5
        5 -> R.raw.voice_onb_6
        else -> 0
    }

    fun exercisePrompt(exerciseId: String): Int = when (exerciseId) {
        "neck_turn" -> R.raw.voice_ex_neck_turn
        "neck_tilt" -> R.raw.voice_ex_neck_tilt
        "shoulder_roll" -> R.raw.voice_ex_shoulder_roll
        "chest_open" -> R.raw.voice_ex_chest_open
        "seated_twist" -> R.raw.voice_ex_seated_twist
        "back_extend" -> R.raw.voice_ex_back_extend
        "pelvis_tilt" -> R.raw.voice_ex_pelvis_tilt
        "wrist_circle" -> R.raw.voice_ex_wrist_circle
        "finger_open" -> R.raw.voice_ex_finger_open
        "ankle_circle" -> R.raw.voice_ex_ankle_circle
        "walk" -> R.raw.voice_ex_walk
        "stand_reach" -> R.raw.voice_ex_stand_reach
        else -> 0
    }
}
