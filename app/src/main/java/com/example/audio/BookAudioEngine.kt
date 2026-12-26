package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.MediaPlayer
import android.util.Log
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Plays both bundled inspirational background soundtracks interchangeably (`R.raw.bg_soundtrack`
 * and `R.raw.bg_soundtrack_two`) with seamless auto-alternation, volume control, and lifecycle
 * pause/resume, alongside realistic paper-turn, pen-glide, and harp-glissando SFX (plus synth fallback).
 */
class BookAudioEngine(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var musicJob: Job? = null
    private val playerLock = Any()
    private var mediaPlayer: MediaPlayer? = null

    private val soundtrackResIds = listOf(R.raw.bg_soundtrack, R.raw.bg_soundtrack_two)
    private val soundtrackTitles = listOf("Inspirational Motivation", "Inspirational Serenity")

    private val _currentTrackIndex = MutableStateFlow(0)
    val currentTrackIndex: StateFlow<Int> = _currentTrackIndex.asStateFlow()

    @Volatile private var isEnabled: Boolean = true
    @Volatile private var sfxEnabled: Boolean = true
    @Volatile private var volume: Float = 0.55f
    @Volatile private var currentMood: String = "LULLABY"
    @Volatile private var isPausedByLifecycle: Boolean = false
    @Volatile private var isReleased: Boolean = false

    private var musicTrack: AudioTrack? = null

    private val sampleRate = 22050

    // Chord frequencies (Hz) for built-in serene synth fallback
    private val moodProgressions: Map<String, List<DoubleArray>> = mapOf(
        "LULLABY" to listOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63, 440.00), // Fmaj7
            doubleArrayOf(146.83, 174.61, 220.00, 261.63, 349.23), // Dm7
            doubleArrayOf(196.00, 246.94, 293.66, 349.23, 392.00), // G7
            doubleArrayOf(130.81, 196.00, 246.94, 261.63, 329.63)  // Cmaj7
        ),
        "MORNING" to listOf(
            doubleArrayOf(196.00, 246.94, 293.66, 392.00, 493.88), // Gmaj
            doubleArrayOf(164.81, 196.00, 246.94, 329.63, 392.00), // Em
            doubleArrayOf(130.81, 164.81, 196.00, 261.63, 329.63), // Cmaj
            doubleArrayOf(146.83, 185.00, 220.00, 293.66, 369.99)  // Dmaj
        ),
        "WALTZ" to listOf(
            doubleArrayOf(220.00, 261.63, 329.63, 392.00, 523.25), // Am7
            doubleArrayOf(174.61, 220.00, 261.63, 349.23, 440.00), // Fmaj
            doubleArrayOf(130.81, 196.00, 261.63, 329.63, 392.00), // Cmaj
            doubleArrayOf(196.00, 246.94, 293.66, 392.00, 493.88)  // Gmaj
        ),
        "PEACE" to listOf(
            doubleArrayOf(146.83, 220.00, 293.66, 329.63, 440.00), // D5/9
            doubleArrayOf(130.81, 196.00, 261.63, 293.66, 392.00), // C5/9
            doubleArrayOf(116.54, 174.61, 233.08, 293.66, 349.23), // Bbmaj
            doubleArrayOf(110.00, 164.81, 220.00, 293.66, 329.63)  // Asus4
        ),
        "HOPE" to listOf(
            doubleArrayOf(164.81, 207.65, 246.94, 329.63, 415.30), // Emaj
            doubleArrayOf(185.00, 220.00, 277.18, 369.99, 440.00), // F#m
            doubleArrayOf(138.59, 164.81, 207.65, 277.18, 329.63), // C#m
            doubleArrayOf(246.94, 293.66, 369.99, 493.88, 554.37)  // Badd9
        ),
        "SUNSET" to listOf(
            doubleArrayOf(174.61, 220.00, 261.63, 329.63, 392.00), // Fmaj9
            doubleArrayOf(130.81, 196.00, 246.94, 329.63, 392.00), // Cmaj7
            doubleArrayOf(146.83, 174.61, 220.00, 293.66, 329.63), // Dm9
            doubleArrayOf(174.61, 220.00, 261.63, 349.23, 523.25)  // F resolve
        )
    )

    fun trackDisplayName(index: Int = _currentTrackIndex.value): String {
        val safeIdx = ((index % soundtrackResIds.size) + soundtrackResIds.size) % soundtrackResIds.size
        return "Track ${safeIdx + 1} of ${soundtrackResIds.size} • ${soundtrackTitles[safeIdx]}"
    }

    fun configure(enabled: Boolean, sfx: Boolean, vol: Float) {
        isEnabled = enabled
        sfxEnabled = sfx
        val clamped = vol.coerceIn(0f, 1f)
        volume = clamped
        synchronized(playerLock) {
            runCatching { mediaPlayer?.setVolume(clamped, clamped) }
        }
        if (!enabled) {
            stopMusicLoop()
        } else if (!isPausedByLifecycle) {
            startMusic()
        }
    }

    fun setMood(mood: String) {
        currentMood = if (moodProgressions.containsKey(mood)) mood else "LULLABY"
    }

    fun startMusic() {
        if (isReleased || !isEnabled || isPausedByLifecycle) return
        synchronized(playerLock) {
            val existing = mediaPlayer
            if (existing != null) {
                runCatching {
                    existing.setVolume(volume, volume)
                    if (!existing.isPlaying) existing.start()
                }
                return
            }
            if (startSoundtrackPlayerLocked()) return
        }
        startFallbackSynthLoop()
    }

    fun switchTrack() {
        if (isReleased) return
        var needSynthFallback = false
        synchronized(playerLock) {
            mediaPlayer?.let { mp ->
                runCatching {
                    if (mp.isPlaying) mp.stop()
                    mp.release()
                }
            }
            mediaPlayer = null
            _currentTrackIndex.value = (_currentTrackIndex.value + 1) % soundtrackResIds.size
            if (isEnabled && !isPausedByLifecycle) {
                needSynthFallback = !startSoundtrackPlayerLocked()
            }
        }
        if (needSynthFallback) {
            startFallbackSynthLoop()
        }
    }

    private fun startSoundtrackPlayerLocked(): Boolean {
        val idx = ((_currentTrackIndex.value % soundtrackResIds.size) + soundtrackResIds.size) % soundtrackResIds.size
        val resId = soundtrackResIds[idx]
        return try {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val player = MediaPlayer.create(
                context.applicationContext,
                resId,
                attrs,
                AudioManager.AUDIO_SESSION_ID_GENERATE
            ) ?: return false
            player.isLooping = false
            player.setVolume(volume, volume)
            player.setOnCompletionListener { finishedMp ->
                scope.launch {
                    advanceAfterCompletion(finishedMp)
                }
            }
            player.setOnErrorListener { erroredMp, what, extra ->
                Log.w("BookAudioEngine", "MediaPlayer error ($what, $extra), advancing track")
                scope.launch {
                    advanceAfterCompletion(erroredMp, allowSynthFallback = true)
                }
                true
            }
            player.start()
            mediaPlayer = player
            true
        } catch (e: Exception) {
            Log.w("BookAudioEngine", "Failed to start MP3 soundtrack index $idx: ${e.message}")
            false
        }
    }

    private fun advanceAfterCompletion(finishedMp: MediaPlayer, allowSynthFallback: Boolean = false) {
        if (isReleased) return
        var startSynth = false
        synchronized(playerLock) {
            if (mediaPlayer !== finishedMp || isReleased) return
            runCatching { finishedMp.release() }
            mediaPlayer = null
            _currentTrackIndex.value = (_currentTrackIndex.value + 1) % soundtrackResIds.size
            if (isEnabled && !isPausedByLifecycle) {
                if (!startSoundtrackPlayerLocked() && allowSynthFallback) {
                    startSynth = true
                }
            }
        }
        if (startSynth) {
            startFallbackSynthLoop()
        }
    }

    private fun startFallbackSynthLoop() {
        if (musicJob?.isActive == true) return
        musicJob = scope.launch {
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
                musicTrack = track
                track.play()

                var chordIndex = 0
                val chordDurationSec = 3.2
                val samplesPerChord = (sampleRate * chordDurationSec).toInt()
                val chunk = ShortArray(1024)

                while (isActive && isEnabled && !isPausedByLifecycle) {
                    val prog = moodProgressions[currentMood] ?: moodProgressions.getValue("LULLABY")
                    val chord = prog[chordIndex % prog.size]
                    chordIndex++

                    val melodyNotes = doubleArrayOf(chord[4] * 2.0, chord[3] * 2.0, chord[2] * 2.0, chord[4])
                    var offset = 0
                    while (offset < samplesPerChord && isActive && isEnabled && !isPausedByLifecycle) {
                        val len = minOf(chunk.size, samplesPerChord - offset)
                        for (i in 0 until len) {
                            val n = offset + i
                            val t = n.toDouble() / sampleRate
                            val norm = n.toDouble() / samplesPerChord

                            val padEnv = sin(norm * PI).coerceAtLeast(0.0) * 0.24
                            var sample = 0.0
                            for (fIdx in 0..3) {
                                val freq = chord[fIdx]
                                sample += sin(2.0 * PI * freq * t) * (0.28 / (fIdx + 1.0))
                            }
                            sample *= padEnv

                            val noteSlot = (t / 0.8).toInt().coerceIn(0, 3)
                            val localT = t - noteSlot * 0.8
                            val noteFreq = melodyNotes[noteSlot]
                            val pianoEnv = if (localT >= 0.0) {
                                (1.0 - exp(-localT * 45.0)) * exp(-localT * 2.4) * 0.22
                            } else 0.0
                            val piano = (sin(2.0 * PI * noteFreq * localT) +
                                0.25 * sin(4.0 * PI * noteFreq * localT)) * pianoEnv

                            val out = ((sample + piano) * volume * 0.85 * Short.MAX_VALUE)
                                .toInt()
                                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            chunk[i] = out.toShort()
                        }
                        track.write(chunk, 0, len)
                        offset += len
                    }
                }
            } catch (e: Exception) {
                Log.w("BookAudioEngine", "Audio synthesis paused: ${e.message}")
            } finally {
                runCatching {
                    musicTrack?.stop()
                    musicTrack?.release()
                }
                musicTrack = null
            }
        }
    }

    private fun stopMusicLoop(releasePlayer: Boolean = false) {
        synchronized(playerLock) {
            mediaPlayer?.let { mp ->
                runCatching {
                    if (mp.isPlaying) mp.pause()
                    if (releasePlayer) {
                        mp.stop()
                        mp.release()
                    }
                }
                if (releasePlayer) mediaPlayer = null
            }
        }
        musicJob?.cancel()
        musicJob = null
        runCatching {
            musicTrack?.pause()
            musicTrack?.flush()
            musicTrack?.stop()
            musicTrack?.release()
        }
        musicTrack = null
    }

    fun onPause() {
        isPausedByLifecycle = true
        stopMusicLoop(releasePlayer = false)
    }

    fun onResume() {
        isPausedByLifecycle = false
        if (isEnabled) startMusic()
    }

    /** Soft realistic parchment page-turn rustle sound effect. */
    fun playPageTurnSfx() {
        if (!sfxEnabled) return
        scope.launch {
            val durSec = 0.28
            val count = (sampleRate * durSec).toInt()
            val pcm = ShortArray(count)
            var last = 0.0
            for (i in 0 until count) {
                val progress = i.toDouble() / count
                val env = sin(progress * PI) * (1.0 - 0.35 * progress)
                val white = Random.nextDouble(-1.0, 1.0)
                // Gentle low-pass/band-pass paper whisper
                last = last * 0.72 + white * 0.28
                val sample = last * env * (0.28 * (0.4 + volume * 0.6)) * Short.MAX_VALUE
                pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playOneShot(pcm)
        }
    }

    /** Ultra-subtle realistic fountain pen nib glide over cotton paper. */
    fun playPenScratchTick() {
        if (!sfxEnabled) return
        scope.launch {
            val durSec = 0.045
            val count = (sampleRate * durSec).toInt()
            val pcm = ShortArray(count)
            var prev = 0.0
            for (i in 0 until count) {
                val p = i.toDouble() / count
                val env = sin(p * PI)
                val white = Random.nextDouble(-1.0, 1.0)
                // High-pass whisper feels crisp and papery like a fine gold nib
                val crisp = white - prev * 0.55
                prev = white
                val s = crisp * env * (0.042 * (0.35 + volume * 0.65)) * Short.MAX_VALUE
                pcm[i] = s.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playOneShot(pcm)
        }
    }

    /** Crisp cascading multi-leaf paper flutter played as opening flyleaves fan apart. */
    fun playBookOpeningFlutter() {
        if (!sfxEnabled) return
        scope.launch {
            val leaves = listOf(520L to 0.22, 820L to 0.24, 1140L to 0.20)
            var elapsed = 0L
            for ((offsetMs, durSec) in leaves) {
                val wait = (offsetMs - elapsed).coerceAtLeast(0L)
                delay(wait)
                elapsed = offsetMs
                val count = (sampleRate * durSec).toInt()
                val pcm = ShortArray(count)
                var last = 0.0
                for (i in 0 until count) {
                    val p = i.toDouble() / count
                    val env = sin(p * PI) * (1.0 - 0.3 * p)
                    val white = Random.nextDouble(-1.0, 1.0)
                    last = last * 0.68 + white * 0.32
                    val s = last * env * (0.24 * (0.4 + volume * 0.6)) * Short.MAX_VALUE
                    pcm[i] = s.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playOneShot(pcm)
            }
        }
    }

    /** Magical golden harp glissando played when opening the book cover. */
    fun playBookOpenChime() {
        if (!sfxEnabled) return
        scope.launch {
            val notes = doubleArrayOf(523.25, 659.25, 783.99, 987.77, 1046.50, 1318.51)
            val durSec = 1.4
            val count = (sampleRate * durSec).toInt()
            val pcm = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                var acc = 0.0
                for ((idx, freq) in notes.withIndex()) {
                    val start = idx * 0.11
                    if (t >= start) {
                        val lt = t - start
                        val env = (1.0 - exp(-lt * 60.0)) * exp(-lt * 3.0)
                        acc += sin(2.0 * PI * freq * lt) * env * 0.16
                    }
                }
                val s = acc * (0.4 + volume * 0.6) * Short.MAX_VALUE
                pcm[i] = s.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }
            playOneShot(pcm)
        }
    }

    private suspend fun playOneShot(pcm: ShortArray) {
        try {
            val bytes = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bytes.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            delay((pcm.size * 1000L / sampleRate) + 120L)
            track.stop()
            track.release()
        } catch (e: Exception) {
            Log.w("BookAudioEngine", "SFX skipped: ${e.message}")
        }
    }

    fun release() {
        isReleased = true
        stopMusicLoop(releasePlayer = true)
    }
}
