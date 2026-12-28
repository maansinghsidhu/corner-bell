package com.northfield.cornerbell.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.SoundPool
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CombatSoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val mainHandler = Handler(Looper.getMainLooper())

    private var soundPool: SoundPool? = null
    private var bellSoundId: Int = 0
    private var clapperSoundId: Int = 0
    private var tempoSoundId: Int = 0
    private var soundsReady: Boolean = false

    private var tts: TextToSpeech? = null
    private var ttsReady: Boolean = false

    private var duckingEnabled: Boolean = true
    private val focusRequest: AudioFocusRequest? = runCatching {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAcceptsDelayedFocusGain(false)
            .setOnAudioFocusChangeListener { }
            .build()
    }.getOrNull()

    private val releaseFocusRunnable = Runnable {
        abandonAudioFocus()
    }

    suspend fun initialize() = withContext(Dispatchers.IO) {
        if (soundsReady) return@withContext
        runCatching {
            val dir = File(appContext.cacheDir, "combat_audio").apply { mkdirs() }
            val bellFile = File(dir, "bell_brass.wav").also { writeWavIfMissing(it, synthesizeBrassBell()) }
            val clapFile = File(dir, "clapper_10s.wav").also { writeWavIfMissing(it, synthesizeClapper()) }
            val tickFile = File(dir, "tempo_tick.wav").also { writeWavIfMissing(it, synthesizeTempoTick()) }

            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()

            bellSoundId = pool.load(bellFile.absolutePath, 1)
            clapperSoundId = pool.load(clapFile.absolutePath, 1)
            tempoSoundId = pool.load(tickFile.absolutePath, 1)
            soundPool = pool
            soundsReady = true
        }

        withContext(Dispatchers.Main) {
            runCatching {
                tts = TextToSpeech(appContext) { status ->
                    if (status == TextToSpeech.SUCCESS) {
                        tts?.language = Locale.US
                        tts?.setSpeechRate(1.18f)
                        tts?.setOnUtteranceProgressListener(
                            object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) = Unit
                                override fun onDone(utteranceId: String?) {
                                    abandonAudioFocus()
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    abandonAudioFocus()
                                }
                            },
                        )
                        ttsReady = true
                    }
                }
            }
        }
    }

    fun setDuckingEnabled(enabled: Boolean) {
        duckingEnabled = enabled
        if (!enabled) {
            abandonAudioFocus()
        }
    }

    fun playRoundBell() {
        duckTemporarily(950L)
        runCatching {
            if (bellSoundId != 0) {
                soundPool?.play(bellSoundId, 1.0f, 1.0f, 2, 0, 1.0f)
            }
        }
    }

    fun playClapperWarning() {
        duckTemporarily(650L)
        runCatching {
            if (clapperSoundId != 0) {
                soundPool?.play(clapperSoundId, 0.95f, 0.95f, 2, 0, 1.0f)
            }
        }
    }

    fun playTempoTick() {
        runCatching {
            if (tempoSoundId != 0) {
                soundPool?.play(tempoSoundId, 0.55f, 0.55f, 1, 0, 1.0f)
            }
        }
    }

    fun speakCombo(phrase: String) {
        if (phrase.isBlank() || !ttsReady) return
        duckTemporarily(1800L)
        runCatching {
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "combo_${System.currentTimeMillis()}")
        }
    }

    fun stopSpeech() {
        runCatching { tts?.stop() }
        abandonAudioFocus()
    }

    fun release() {
        mainHandler.removeCallbacks(releaseFocusRunnable)
        abandonAudioFocus()
        runCatching { soundPool?.release() }
        runCatching { tts?.shutdown() }
        soundPool = null
        tts = null
        soundsReady = false
        ttsReady = false
    }

    private fun duckTemporarily(holdMillis: Long) {
        if (!duckingEnabled) return
        mainHandler.removeCallbacks(releaseFocusRunnable)
        focusRequest?.let { req ->
            runCatching { audioManager?.requestAudioFocus(req) }
        }
        mainHandler.postDelayed(releaseFocusRunnable, holdMillis)
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { req ->
            runCatching { audioManager?.abandonAudioFocusRequest(req) }
        }
    }

    private fun writeWavIfMissing(file: File, wavBytes: ByteArray) {
        if (file.exists() && file.length() > 44L) return
        FileOutputStream(file).use { it.write(wavBytes) }
    }

    private fun synthesizeBrassBell(): ByteArray {
        val sampleRate = 22050
        val durationSec = 0.85
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-4.2 * t)
            val signal = 0.45 * sin(2 * PI * 880.0 * t) +
                0.28 * sin(2 * PI * 1318.5 * t) +
                0.18 * sin(2 * PI * 1760.0 * t) +
                0.09 * sin(2 * PI * 2637.0 * t)
            samples[i] = (signal * env * Short.MAX_VALUE * 0.88).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return encodePcm16MonoWav(samples, sampleRate)
    }

    private fun synthesizeClapper(): ByteArray {
        val sampleRate = 22050
        val durationSec = 0.45
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        val hits = listOf(0.0, 0.14, 0.28)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var acc = 0.0
            for (hit in hits) {
                if (t >= hit) {
                    val dt = t - hit
                    val env = exp(-48.0 * dt)
                    acc += env * (0.65 * sin(2 * PI * 1420.0 * dt) + 0.35 * sin(2 * PI * 2180.0 * dt))
                }
            }
            samples[i] = (acc * Short.MAX_VALUE * 0.85).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return encodePcm16MonoWav(samples, sampleRate)
    }

    private fun synthesizeTempoTick(): ByteArray {
        val sampleRate = 22050
        val durationSec = 0.06
        val count = (sampleRate * durationSec).toInt()
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val env = exp(-65.0 * t)
            val signal = 0.65 * sin(2 * PI * 1568.0 * t) + 0.35 * sin(2 * PI * 2350.0 * t)
            samples[i] = (signal * env * Short.MAX_VALUE * 0.8).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return encodePcm16MonoWav(samples, sampleRate)
    }

    private fun encodePcm16MonoWav(samples: ShortArray, sampleRate: Int): ByteArray {
        val dataSize = samples.size * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN)
        header.put("RIFF".toByteArray(Charsets.US_ASCII))
        header.putInt(36 + dataSize)
        header.put("WAVE".toByteArray(Charsets.US_ASCII))
        header.put("fmt ".toByteArray(Charsets.US_ASCII))
        header.putInt(16)
        header.putShort(1)
        header.putShort(1)
        header.putInt(sampleRate)
        header.putInt(sampleRate * 2)
        header.putShort(2)
        header.putShort(16)
        header.put("data".toByteArray(Charsets.US_ASCII))
        header.putInt(dataSize)

        val out = ByteArrayOutputStream(44 + dataSize)
        out.write(header.array())
        val pcmBuf = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        for (s in samples) {
            pcmBuf.putShort(s)
        }
        out.write(pcmBuf.array())
        return out.toByteArray()
    }
}
