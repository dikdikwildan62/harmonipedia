package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

enum class PlaybackMode {
    IDLE,
    BLOCK_CHORD,
    ARPEGGIO,
    SINGLE_NOTE,
    PROGRESSION
}

data class AudioPlaybackState(
    val mode: PlaybackMode = PlaybackMode.IDLE,
    val activeMidiNotes: Set<Int> = emptySet(),
    val highlightedNoteMidi: Int? = null,
    val activeChordIndex: Int? = null
)

/**
 * Real-time offline harmonic synthesizer using Android AudioTrack.
 * Produces warm piano-like tones by summing fundamental + harmonic overtones
 * with a natural percussive attack and exponential decay envelope.
 */
class AudioEngine {
    companion object {
        private const val SAMPLE_RATE = 44100
        private const val TWO_PI = 2.0 * PI

        fun midiToFrequency(midiNote: Int): Double {
            return 440.0 * 2.0.pow((midiNote - 69) / 12.0)
        }

        /**
         * Converts note names such as "C4", "Eb4", "F#4", "Bb3", or octave-less "C" into MIDI numbers.
         * Standard MIDI mapping: C4 = 60, A4 = 69.
         */
        fun noteNamesToMidi(noteNames: List<String>, defaultOctave: Int = 4): List<Int> {
            return noteNames.mapNotNull { raw ->
                val trimmed = raw.trim()
                    .replace('♯', '#')
                    .replace('♭', 'b')
                if (trimmed.isEmpty()) return@mapNotNull null

                val match = Regex("^([A-Ga-g])([#b]?)(-?\\d+)?$").matchEntire(trimmed)
                    ?: return@mapNotNull null

                val letter = match.groupValues[1].uppercase()
                val accidental = match.groupValues[2]
                val octave = match.groupValues[3].toIntOrNull() ?: defaultOctave

                val baseSemitone = when (letter) {
                    "C" -> 0
                    "D" -> 2
                    "E" -> 4
                    "F" -> 5
                    "G" -> 7
                    "A" -> 9
                    "B" -> 11
                    else -> return@mapNotNull null
                }
                val offset = when (accidental) {
                    "#" -> 1
                    "b" -> -1
                    else -> 0
                }
                ((octave + 1) * 12) + baseSemitone + offset
            }
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var currentJob: Job? = null
    private var currentTrack: AudioTrack? = null
    private val trackLock = Any()

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    fun playChord(midiNotes: List<Int>, durationSeconds: Double = 1.65) {
        playBlockChord(midiNotes, durationSeconds)
    }

    fun playBlockChord(midiNotes: List<Int>, durationSeconds: Double = 1.65) {
        if (midiNotes.isEmpty()) return
        stop()
        currentJob = scope.launch {
            _playbackState.value = AudioPlaybackState(
                mode = PlaybackMode.BLOCK_CHORD,
                activeMidiNotes = midiNotes.toSet(),
                highlightedNoteMidi = null,
                activeChordIndex = null
            )
            val pcm = synthesizeChordPcm(
                midiNotes = midiNotes,
                staggerSeconds = 0.015, // slight natural human roll
                totalDurationSeconds = durationSeconds
            )
            playPcmBuffer(pcm, durationSeconds)
            if (isActive) {
                _playbackState.value = AudioPlaybackState()
            }
        }
    }

    fun playArpeggio(
        midiNotes: List<Int>,
        stepDelaySeconds: Double = 0.24,
        tailSeconds: Double = 1.1
    ) {
        if (midiNotes.isEmpty()) return
        stop()
        val sorted = midiNotes.sorted()
        val totalDuration = (sorted.size - 1) * stepDelaySeconds + tailSeconds
        currentJob = scope.launch {
            val activeSet = mutableSetOf<Int>()
            val pcm = synthesizeChordPcm(
                midiNotes = sorted,
                staggerSeconds = stepDelaySeconds,
                totalDurationSeconds = totalDuration
            )

            // Launch highlight tracker in parallel with AudioTrack playback
            val trackerJob = launch {
                sorted.forEachIndexed { index, midi ->
                    if (!isActive) return@launch
                    activeSet.add(midi)
                    _playbackState.value = AudioPlaybackState(
                        mode = PlaybackMode.ARPEGGIO,
                        activeMidiNotes = activeSet.toSet(),
                        highlightedNoteMidi = midi,
                        activeChordIndex = null
                    )
                    if (index < sorted.lastIndex) {
                        delay((stepDelaySeconds * 1000).toLong())
                    }
                }
            }

            playPcmBuffer(pcm, totalDuration)
            trackerJob.cancel()
            if (isActive) {
                _playbackState.value = AudioPlaybackState()
            }
        }
    }

    fun playChordNoteNames(
        noteNames: List<String>,
        durationSeconds: Double = 1.8
    ) {
        val midi = noteNamesToMidi(noteNames)
        if (midi.isEmpty()) return
        playBlockChord(midi, durationSeconds = durationSeconds)
    }

    /**
     * Plays a scale or arpeggio from note names in exact given order (without sorting),
     * ideal for ascending pentatonic scale demonstrations while highlighting all played notes.
     */
    fun playScaleNoteNames(
        noteNames: List<String>,
        stepDelaySeconds: Double = 0.26,
        tailSeconds: Double = 1.15
    ) {
        val orderedMidi = noteNamesToMidi(noteNames)
        if (orderedMidi.isEmpty()) return
        stop()
        val totalDuration = (orderedMidi.size - 1) * stepDelaySeconds + tailSeconds
        currentJob = scope.launch {
            val activeSet = mutableSetOf<Int>()
            val pcm = synthesizeChordPcm(
                midiNotes = orderedMidi,
                staggerSeconds = stepDelaySeconds,
                totalDurationSeconds = totalDuration
            )

            val trackerJob = launch {
                orderedMidi.forEachIndexed { index, midi ->
                    if (!isActive) return@launch
                    activeSet.add(midi)
                    _playbackState.value = AudioPlaybackState(
                        mode = PlaybackMode.ARPEGGIO,
                        activeMidiNotes = activeSet.toSet(),
                        highlightedNoteMidi = midi,
                        activeChordIndex = null
                    )
                    if (index < orderedMidi.lastIndex) {
                        delay((stepDelaySeconds * 1000).toLong())
                    }
                }
            }

            playPcmBuffer(pcm, totalDuration)
            trackerJob.cancel()
            if (isActive) {
                _playbackState.value = AudioPlaybackState()
            }
        }
    }

    fun playSingleNote(midiNote: Int, durationSeconds: Double = 0.85) {
        stop()
        currentJob = scope.launch {
            _playbackState.value = AudioPlaybackState(
                mode = PlaybackMode.SINGLE_NOTE,
                activeMidiNotes = setOf(midiNote),
                highlightedNoteMidi = midiNote,
                activeChordIndex = null
            )
            val pcm = synthesizeChordPcm(
                midiNotes = listOf(midiNote),
                staggerSeconds = 0.0,
                totalDurationSeconds = durationSeconds
            )
            playPcmBuffer(pcm, durationSeconds)
            if (isActive) {
                _playbackState.value = AudioPlaybackState()
            }
        }
    }

    /**
     * Plays a chord progression specified as note-name lists (e.g. listOf(listOf("C4","E4","G4"), ...)).
     * Each chord lasts 2 beats at the given BPM, optionally looping, and reports active chord index.
     */
    fun playProgression(
        chords: List<List<String>>,
        bpm: Int = 85,
        loop: Boolean = false,
        onChordActive: (Int?) -> Unit = {}
    ) {
        val midiChords = chords.map { noteNamesToMidi(it) }.filter { it.isNotEmpty() }
        playProgressionMidi(
            chordMidiLists = midiChords,
            bpm = bpm,
            loop = loop,
            onChordActive = onChordActive
        )
    }

    /**
     * Plays a sequence of MIDI chords in tempo (2 beats per chord) with optional looping.
     */
    fun playProgressionMidi(
        chordMidiLists: List<List<Int>>,
        bpm: Int = 85,
        loop: Boolean = false,
        onChordActive: (Int?) -> Unit = {}
    ) {
        if (chordMidiLists.isEmpty()) return
        stop()
        val safeBpm = bpm.coerceIn(40, 200)
        val chordDurationSeconds = (120.0 / safeBpm).coerceIn(0.5, 2.4)

        currentJob = scope.launch {
            try {
                do {
                    chordMidiLists.forEachIndexed { index, midiNotes ->
                        if (!isActive) return@launch
                        onChordActive(index)
                        _playbackState.value = AudioPlaybackState(
                            mode = PlaybackMode.PROGRESSION,
                            activeMidiNotes = midiNotes.toSet(),
                            highlightedNoteMidi = null,
                            activeChordIndex = index
                        )
                        val pcm = synthesizeChordPcm(
                            midiNotes = midiNotes,
                            staggerSeconds = 0.015,
                            totalDurationSeconds = chordDurationSeconds
                        )
                        playPcmBuffer(pcm, chordDurationSeconds, extraTailMs = 0L)
                    }
                } while (loop && isActive)
            } finally {
                onChordActive(null)
                if (isActive) {
                    _playbackState.value = AudioPlaybackState()
                }
            }
        }
    }

    fun stop() {
        currentJob?.cancel()
        currentJob = null
        releaseCurrentTrack()
        _playbackState.value = AudioPlaybackState()
    }

    fun release() {
        stop()
        scope.cancel()
    }

    private fun synthesizeChordPcm(
        midiNotes: List<Int>,
        staggerSeconds: Double,
        totalDurationSeconds: Double
    ): ShortArray {
        val totalSamples = (totalDurationSeconds * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val mix = DoubleArray(totalSamples)
        val noteCount = midiNotes.size.coerceAtLeast(1)

        // Gain normalization keeps polyphonic chords clean without digital clipping
        val perNoteGain = 0.72 / kotlin.math.sqrt(noteCount.toDouble())

        midiNotes.forEachIndexed { index, midi ->
            val startSample = (index * staggerSeconds * SAMPLE_RATE).toInt()
            if (startSample >= totalSamples) return@forEachIndexed

            val freq = midiToFrequency(midi)
            val attackSamples = (0.012 * SAMPLE_RATE).toInt().coerceAtLeast(1)
            val releaseStartSample = (totalSamples - (0.14 * SAMPLE_RATE).toInt()).coerceAtLeast(startSample)

            // Warm piano harmonic profile: fundamental + 2nd + 3rd + 4th overtones
            val phaseInc1 = TWO_PI * freq / SAMPLE_RATE
            val phaseInc2 = TWO_PI * (freq * 2.0) / SAMPLE_RATE
            val phaseInc3 = TWO_PI * (freq * 3.0) / SAMPLE_RATE
            val phaseInc4 = TWO_PI * (freq * 4.0) / SAMPLE_RATE

            for (i in startSample until totalSamples) {
                val localSample = i - startSample
                val t = localSample.toDouble() / SAMPLE_RATE

                val attackEnv = if (localSample < attackSamples) {
                    localSample.toDouble() / attackSamples
                } else {
                    1.0
                }

                // Natural acoustic decay (higher notes decay slightly faster)
                val pitchDecayFactor = 2.0 + ((midi - 60).coerceIn(-12, 24) * 0.025)
                val sustainEnv = exp(-pitchDecayFactor * t)

                val releaseEnv = if (i >= releaseStartSample) {
                    val remaining = (totalSamples - i).toDouble() / (totalSamples - releaseStartSample).coerceAtLeast(1)
                    remaining.coerceIn(0.0, 1.0)
                } else {
                    1.0
                }

                val envelope = attackEnv * sustainEnv * releaseEnv

                val fundamental = sin(phaseInc1 * localSample)
                val harmonic2 = 0.42 * exp(-3.0 * t) * sin(phaseInc2 * localSample)
                val harmonic3 = 0.18 * exp(-4.5 * t) * sin(phaseInc3 * localSample)
                val harmonic4 = 0.07 * exp(-6.0 * t) * sin(phaseInc4 * localSample)

                val sampleVal = (fundamental + harmonic2 + harmonic3 + harmonic4) * 0.62 * envelope * perNoteGain
                mix[i] += sampleVal
            }
        }

        val output = ShortArray(totalSamples)
        for (i in 0 until totalSamples) {
            // Soft limiter (tanh-like saturation clamp) to guarantee zero harsh clipping
            val clamped = min(0.98, kotlin.math.max(-0.98, mix[i]))
            output[i] = (clamped * Short.MAX_VALUE).toInt().toShort()
        }
        return output
    }

    private suspend fun playPcmBuffer(
        pcm: ShortArray,
        durationSeconds: Double,
        extraTailMs: Long = 40L
    ) {
        val byteCount = pcm.size * 2
        val audioTrack = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteCount)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        } catch (_: Exception) {
            return
        }

        synchronized(trackLock) {
            releaseCurrentTrackLocked()
            currentTrack = audioTrack
        }

        try {
            audioTrack.write(pcm, 0, pcm.size)
            audioTrack.play()
            delay((durationSeconds * 1000).toLong() + extraTailMs)
        } catch (_: Exception) {
            // Ignore cancellation or device audio state errors cleanly
        } finally {
            synchronized(trackLock) {
                if (currentTrack === audioTrack) {
                    releaseCurrentTrackLocked()
                } else {
                    try {
                        audioTrack.release()
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    private fun releaseCurrentTrack() {
        synchronized(trackLock) {
            releaseCurrentTrackLocked()
        }
    }

    private fun releaseCurrentTrackLocked() {
        currentTrack?.let { track ->
            try {
                if (track.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    track.pause()
                    track.flush()
                }
                track.release()
            } catch (_: Exception) {
            }
        }
        currentTrack = null
    }
}
