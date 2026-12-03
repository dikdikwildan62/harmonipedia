package com.example.data

import com.example.model.ActiveChordNote
import com.example.model.ChordFamily
import com.example.model.ChordFamilyEntry
import com.example.model.ChordInversion
import com.example.model.ChordQuality
import com.example.model.ChordVoicing
import com.example.model.GuitarStringFret
import com.example.model.NoteName

object MusicTheoryRepository {

    // Standard Guitar Tuning MIDI: E2=40, A2=45, D3=50, G3=55, B3=59, E4=64
    private val guitarOpenMidi = listOf(40, 45, 50, 55, 59, 64)
    private val guitarStringNames = listOf("E", "A", "D", "G", "B", "e")

    // Keys that conventionally use flat notation in the PDF's 12-key table
    private val flatPreferredRoots = setOf(
        NoteName.F, NoteName.A_SHARP, NoteName.D_SHARP,
        NoteName.G_SHARP, NoteName.C_SHARP
    )

    fun preferFlatForKey(root: NoteName): Boolean = root in flatPreferredRoots

    fun buildChordVoicing(
        root: NoteName,
        quality: ChordQuality,
        inversion: ChordInversion = ChordInversion.ROOT,
        preferFlat: Boolean = preferFlatForKey(root)
    ): ChordVoicing {
        val baseMidi = 60 + root.semitone
        val rawOffsets = quality.semitones
        val rawLabels = quality.intervalLabels

        val invertedIndices = when (inversion) {
            ChordInversion.ROOT -> rawOffsets.indices.toList()
            ChordInversion.FIRST -> {
                if (rawOffsets.size >= 2) {
                    (1 until rawOffsets.size).toList() + listOf(0)
                } else {
                    rawOffsets.indices.toList()
                }
            }
            ChordInversion.SECOND -> {
                if (rawOffsets.size >= 3) {
                    (2 until rawOffsets.size).toList() + listOf(0, 1)
                } else {
                    rawOffsets.indices.toList()
                }
            }
        }

        val activeNotes = mutableListOf<ActiveChordNote>()
        var lastMidi = -1
        invertedIndices.forEachIndexed { posIndex, origIndex ->
            val semitoneOffset = rawOffsets[origIndex]
            var midi = baseMidi + semitoneOffset
            if (posIndex == 0 && inversion != ChordInversion.ROOT) {
                while (midi >= 72) midi -= 12
            }
            while (midi <= lastMidi) {
                midi += 12
            }
            if (posIndex == 0 && midi > 71) {
                midi -= 12
            }
            lastMidi = midi

            val noteName = NoteName.fromSemitone(midi)
            val interval = rawLabels[origIndex]
            activeNotes.add(
                ActiveChordNote(
                    midiNote = midi,
                    noteName = noteName,
                    intervalLabel = interval,
                    isRoot = origIndex == 0,
                    isBass = posIndex == 0,
                    isExtension = semitoneOffset >= 10
                )
            )
        }

        val maxMidi = activeNotes.maxOfOrNull { it.midiNote } ?: 72
        val normalizedNotes = if (maxMidi > 83 && (activeNotes.minOf { it.midiNote } - 12) >= 60) {
            activeNotes.map { it.copy(midiNote = it.midiNote - 12) }
        } else {
            activeNotes
        }

        val rootLabel = root.displayLabel(preferFlat)
        val bassNote = normalizedNotes.first().noteName.displayLabel(preferFlat)
        val baseSymbol = "$rootLabel${quality.suffix}"
        val fullSymbol = if (inversion != ChordInversion.ROOT && bassNote != rootLabel) {
            "$baseSymbol/$bassNote"
        } else {
            baseSymbol
        }

        val (guitarFrets, startFret) = buildGuitarVoicing(
            root = root,
            quality = quality,
            inversion = inversion,
            bassNoteSemitone = normalizedNotes.first().noteName.semitone
        )

        return ChordVoicing(
            root = root,
            quality = quality,
            inversion = inversion,
            symbol = fullSymbol,
            notes = normalizedNotes,
            guitarFrets = guitarFrets,
            startFret = startFret
        )
    }

    private fun buildGuitarVoicing(
        root: NoteName,
        quality: ChordQuality,
        inversion: ChordInversion,
        bassNoteSemitone: Int
    ): Pair<List<GuitarStringFret>, Int> {
        val chordTonesMap = quality.semitones.mapIndexed { idx, semi ->
            ((root.semitone + semi) % 12) to quality.intervalLabels[idx]
        }.toMap()

        val curatedFrets: List<Pair<Int, Int>>? = if (inversion == ChordInversion.ROOT) {
            getCuratedOpenFrets(root, quality)
        } else {
            getCuratedSlashFrets(root, quality, inversion)
        }

        if (curatedFrets != null) {
            val minNonZero = curatedFrets.map { it.first }.filter { it > 0 }.minOrNull() ?: 1
            val maxFret = curatedFrets.maxOf { it.first }
            val startFret = if (maxFret <= 4) 1 else minNonZero
            val mapped = curatedFrets.mapIndexed { sIdx, (fret, finger) ->
                val label = if (fret >= 0) {
                    val semi = (guitarOpenMidi[sIdx] + fret) % 12
                    chordTonesMap[semi] ?: "1"
                } else {
                    ""
                }
                GuitarStringFret(
                    stringIndex = sIdx,
                    stringName = guitarStringNames[sIdx],
                    fret = fret,
                    finger = finger,
                    intervalLabel = label
                )
            }
            return mapped to startFret
        }

        val requiredPitchClasses = chordTonesMap.keys
        var bestVoicing: List<Int>? = null
        var bestScore = Int.MIN_VALUE

        for (windowStart in 1..9) {
            val windowEnd = windowStart + 3
            val candidate = IntArray(6) { -1 }

            var bassStringIdx = -1
            for (s in 0..2) {
                val openSemi = guitarOpenMidi[s] % 12
                val targetDiff = ((bassNoteSemitone - openSemi) + 12) % 12
                val fret = when {
                    targetDiff == 0 -> 0
                    targetDiff in windowStart..windowEnd -> targetDiff
                    else -> -1
                }
                if (fret >= 0) {
                    candidate[s] = fret
                    bassStringIdx = s
                    break
                }
            }
            if (bassStringIdx == -1) continue

            // For power chords, keep strictly to 3 strings (root, fifth, octave)
            val maxTrebleString = if (quality == ChordQuality.POWER_CHORD) (bassStringIdx + 2).coerceAtMost(5) else 5

            for (s in (bassStringIdx + 1)..maxTrebleString) {
                val openSemi = guitarOpenMidi[s] % 12
                val possibleFrets = mutableListOf<Int>()
                if (openSemi in requiredPitchClasses && windowStart <= 3) {
                    possibleFrets.add(0)
                }
                for (f in windowStart..windowEnd) {
                    if (((openSemi + f) % 12) in requiredPitchClasses) {
                        possibleFrets.add(f)
                    }
                }
                if (possibleFrets.isNotEmpty()) {
                    val coveredSoFar = candidate.indices
                        .filter { candidate[it] >= 0 }
                        .map { (guitarOpenMidi[it] + candidate[it]) % 12 }
                        .toSet()
                    candidate[s] = possibleFrets.firstOrNull { ((openSemi + it) % 12) !in coveredSoFar }
                        ?: possibleFrets.first()
                }
            }

            val soundedClasses = candidate.indices
                .filter { candidate[it] >= 0 }
                .map { (guitarOpenMidi[it] + candidate[it]) % 12 }
                .toSet()
            val coverage = requiredPitchClasses.count { it in soundedClasses }
            val activeStrings = candidate.count { it >= 0 }
            val hasThirdOrColor = quality.semitones.drop(1).all {
                ((root.semitone + it) % 12) in soundedClasses
            }
            val score = (coverage * 100) +
                (if (hasThirdOrColor) 40 else 0) +
                (activeStrings * 10) -
                (windowStart * 3)

            if (score > bestScore) {
                bestScore = score
                bestVoicing = candidate.toList()
            }
        }

        val finalFrets = bestVoicing ?: listOf(-1, -1, 0, 0, 0, 0)
        val nonZeroFrets = finalFrets.filter { it > 0 }
        val minPositive = nonZeroFrets.minOrNull() ?: 1
        val maxFret = finalFrets.maxOrNull() ?: 1
        val startFret = if (maxFret <= 4) 1 else minPositive

        val distinctPositive = nonZeroFrets.distinct().sorted()
        val mapped = finalFrets.mapIndexed { sIdx, fret ->
            val label = if (fret >= 0) {
                val semi = (guitarOpenMidi[sIdx] + fret) % 12
                chordTonesMap[semi] ?: ""
            } else {
                ""
            }
            val finger = if (fret > 0) {
                (distinctPositive.indexOf(fret) + 1).coerceIn(1, 4)
            } else {
                0
            }
            GuitarStringFret(
                stringIndex = sIdx,
                stringName = guitarStringNames[sIdx],
                fret = fret,
                finger = finger,
                intervalLabel = label
            )
        }
        return mapped to startFret
    }

    private fun getCuratedOpenFrets(root: NoteName, quality: ChordQuality): List<Pair<Int, Int>>? {
        return when (root to quality) {
            NoteName.C to ChordQuality.MAJOR -> listOf(-1 to 0, 3 to 3, 2 to 2, 0 to 0, 1 to 1, 0 to 0)
            NoteName.C to ChordQuality.MAJ7 -> listOf(-1 to 0, 3 to 3, 2 to 2, 0 to 0, 0 to 0, 0 to 0)
            NoteName.C to ChordQuality.DOM7 -> listOf(-1 to 0, 3 to 3, 2 to 2, 3 to 4, 1 to 1, 0 to 0)
            NoteName.C to ChordQuality.ADD9 -> listOf(-1 to 0, 3 to 2, 2 to 1, 0 to 0, 3 to 3, 0 to 0)
            NoteName.C to ChordQuality.ADD11 -> listOf(-1 to 0, 3 to 3, 2 to 2, 0 to 0, 1 to 1, 1 to 1)
            NoteName.C to ChordQuality.ADD2 -> listOf(-1 to 0, 3 to 2, 2 to 1, 0 to 0, 3 to 3, 0 to 0)
            NoteName.C to ChordQuality.ADD4 -> listOf(-1 to 0, 3 to 3, 2 to 2, 0 to 0, 1 to 1, 1 to 1)
            NoteName.C to ChordQuality.SUS4 -> listOf(-1 to 0, 3 to 3, 3 to 4, 0 to 0, 1 to 1, -1 to 0)
            NoteName.C to ChordQuality.SUS2 -> listOf(-1 to 0, 3 to 2, 0 to 0, 0 to 0, 1 to 1, 3 to 3)
            NoteName.C to ChordQuality.POWER_CHORD -> listOf(-1 to 0, 3 to 1, 5 to 3, 5 to 4, -1 to 0, -1 to 0)
            NoteName.C to ChordQuality.DIMINISHED -> listOf(-1 to 0, 3 to 2, 4 to 3, 2 to 1, 4 to 4, -1 to 0)
            NoteName.C to ChordQuality.AUGMENTED -> listOf(-1 to 0, 3 to 3, 2 to 2, 1 to 1, 1 to 1, -1 to 0)

            NoteName.D to ChordQuality.MAJOR -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 1, 3 to 3, 2 to 2)
            NoteName.D to ChordQuality.MINOR -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 2, 3 to 3, 1 to 1)
            NoteName.D to ChordQuality.DOM7 -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 2, 1 to 1, 2 to 3)
            NoteName.D to ChordQuality.MAJ7 -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 1, 2 to 2, 2 to 3)
            NoteName.D to ChordQuality.MIN7 -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 2, 1 to 1, 1 to 1)
            NoteName.D to ChordQuality.SUS2 -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 1, 3 to 3, 0 to 0)
            NoteName.D to ChordQuality.SUS4 -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 1, 3 to 3, 3 to 4)
            NoteName.D to ChordQuality.POWER_CHORD -> listOf(-1 to 0, -1 to 0, 0 to 0, 2 to 1, 3 to 2, -1 to 0)

            NoteName.E to ChordQuality.MAJOR -> listOf(0 to 0, 2 to 2, 2 to 3, 1 to 1, 0 to 0, 0 to 0)
            NoteName.E to ChordQuality.MINOR -> listOf(0 to 0, 2 to 2, 2 to 3, 0 to 0, 0 to 0, 0 to 0)
            NoteName.E to ChordQuality.DOM7 -> listOf(0 to 0, 2 to 2, 0 to 0, 1 to 1, 0 to 0, 0 to 0)
            NoteName.E to ChordQuality.MIN7 -> listOf(0 to 0, 2 to 2, 0 to 0, 0 to 0, 0 to 0, 0 to 0)
            NoteName.E to ChordQuality.POWER_CHORD -> listOf(0 to 0, 2 to 1, 2 to 2, -1 to 0, -1 to 0, -1 to 0)

            NoteName.F to ChordQuality.MAJOR -> listOf(1 to 1, 3 to 3, 3 to 4, 2 to 2, 1 to 1, 1 to 1)
            NoteName.F to ChordQuality.MAJ7 -> listOf(-1 to 0, -1 to 0, 3 to 3, 2 to 2, 1 to 1, 0 to 0)
            NoteName.F to ChordQuality.POWER_CHORD -> listOf(1 to 1, 3 to 3, 3 to 4, -1 to 0, -1 to 0, -1 to 0)

            NoteName.G to ChordQuality.MAJOR -> listOf(3 to 2, 2 to 1, 0 to 0, 0 to 0, 0 to 0, 3 to 3)
            NoteName.G to ChordQuality.DOM7 -> listOf(3 to 3, 2 to 2, 0 to 0, 0 to 0, 0 to 0, 1 to 1)
            NoteName.G to ChordQuality.MAJ7 -> listOf(3 to 2, 2 to 1, 0 to 0, 0 to 0, 0 to 0, 2 to 3)
            NoteName.G to ChordQuality.ADD11 -> listOf(3 to 2, 2 to 1, 0 to 0, 0 to 0, 1 to 1, 3 to 3)
            NoteName.G to ChordQuality.POWER_CHORD -> listOf(3 to 1, 5 to 3, 5 to 4, -1 to 0, -1 to 0, -1 to 0)

            NoteName.A to ChordQuality.MAJOR -> listOf(-1 to 0, 0 to 0, 2 to 1, 2 to 2, 2 to 3, 0 to 0)
            NoteName.A to ChordQuality.MINOR -> listOf(-1 to 0, 0 to 0, 2 to 2, 2 to 3, 1 to 1, 0 to 0)
            NoteName.A to ChordQuality.DOM7 -> listOf(-1 to 0, 0 to 0, 2 to 2, 0 to 0, 2 to 3, 0 to 0)
            NoteName.A to ChordQuality.MIN7 -> listOf(-1 to 0, 0 to 0, 2 to 2, 0 to 0, 1 to 1, 0 to 0)
            NoteName.A to ChordQuality.MAJ7 -> listOf(-1 to 0, 0 to 0, 2 to 2, 1 to 1, 2 to 3, 0 to 0)
            NoteName.A to ChordQuality.SUS2 -> listOf(-1 to 0, 0 to 0, 2 to 1, 2 to 2, 0 to 0, 0 to 0)
            NoteName.A to ChordQuality.SUS4 -> listOf(-1 to 0, 0 to 0, 2 to 1, 2 to 2, 3 to 4, 0 to 0)
            NoteName.A to ChordQuality.POWER_CHORD -> listOf(-1 to 0, 0 to 0, 2 to 1, 2 to 2, -1 to 0, -1 to 0)

            NoteName.B to ChordQuality.DOM7 -> listOf(-1 to 0, 2 to 2, 1 to 1, 2 to 3, 0 to 0, 2 to 4)
            NoteName.B to ChordQuality.POWER_CHORD -> listOf(-1 to 0, 2 to 1, 4 to 3, 4 to 4, -1 to 0, -1 to 0)
            else -> null
        }
    }

    private fun getCuratedSlashFrets(
        root: NoteName,
        quality: ChordQuality,
        inversion: ChordInversion
    ): List<Pair<Int, Int>>? {
        return when (Triple(root, quality, inversion)) {
            Triple(NoteName.C, ChordQuality.MAJOR, ChordInversion.FIRST) ->
                listOf(0 to 0, 3 to 3, 2 to 2, 0 to 0, 1 to 1, 0 to 0) // C/E
            Triple(NoteName.C, ChordQuality.MAJOR, ChordInversion.SECOND) ->
                listOf(3 to 3, 3 to 4, 2 to 2, 0 to 0, 1 to 1, 0 to 0) // C/G
            Triple(NoteName.G, ChordQuality.MAJOR, ChordInversion.FIRST) ->
                listOf(-1 to 0, 2 to 1, 0 to 0, 0 to 0, 0 to 0, 3 to 3) // G/B
            Triple(NoteName.D, ChordQuality.MAJOR, ChordInversion.FIRST) ->
                listOf(2 to 1, -1 to 0, 0 to 0, 2 to 2, 3 to 4, 2 to 3) // D/F#
            else -> null
        }
    }

    /**
     * Builds the 7-chord diatonic Chord Family matching the exact notation and enharmonic
     * conventions of the AKOR curriculum PDF (pages 4-5).
     */
    fun getChordFamily(majorRoot: NoteName): ChordFamily {
        val preferFlat = preferFlatForKey(majorRoot)
        val scaleIntervals = listOf(0, 2, 4, 5, 7, 9, 11)
        val degrees = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")
        val qualities = listOf(
            ChordQuality.MAJOR,
            ChordQuality.MINOR,
            ChordQuality.MINOR,
            ChordQuality.MAJOR,
            ChordQuality.MAJOR,
            ChordQuality.MINOR,
            ChordQuality.DIMINISHED
        )
        val functions = listOf(
            "Tonik (Pusat / Rumah)" to "Akor utama/paling stabil sebagai pusat gravitasi lagu.",
            "Supertonik" to "Jembatan lembut menuju akor V (Dominan).",
            "Median" to "Warna emosional halus, sering menggantikan I atau vi.",
            "Subdominan" to "Akor Mayor utama pembuka perjalanan harmoni.",
            "Dominan" to "Akor Mayor utama yang sering diubah ke 7th (V7) untuk dorongan pulang ke I.",
            "Submedian (Minor Relatif)" to "Titik awal untuk nada dasar Minor Relatifnya.",
            "Leading Tone" to "Akor Diminished penuh ketegangan menuju I."
        )

        // Exact PDF note/chord root labels (handles F# major's E#dim cleanly)
        val noteNamesForKey: List<String> = if (majorRoot == NoteName.F_SHARP) {
            listOf("F#", "G#", "A#", "B", "C#", "D#", "E#")
        } else {
            scaleIntervals.map { semi ->
                NoteName.fromSemitone(majorRoot.semitone + semi).displayLabel(preferFlat)
            }
        }

        val keyDisplayName = when (majorRoot) {
            NoteName.C_SHARP -> "C# / Db"
            NoteName.F_SHARP -> "F# / Gb"
            else -> majorRoot.displayLabel(preferFlat)
        }

        val entries = scaleIntervals.mapIndexed { index, semi ->
            val chordRoot = NoteName.fromSemitone(majorRoot.semitone + semi)
            val quality = qualities[index]
            val symbol = "${noteNamesForKey[index]}${quality.suffix}"
            ChordFamilyEntry(
                degreeRoman = degrees[index],
                root = chordRoot,
                quality = quality,
                symbol = symbol,
                functionName = functions[index].first,
                functionDesc = functions[index].second
            )
        }

        val relMinorRoot = NoteName.fromSemitone(majorRoot.semitone + 9)
        val relMinorSymbol = "${noteNamesForKey[5]}m"

        return ChordFamily(
            keyDisplayName = keyDisplayName,
            majorKey = majorRoot,
            preferFlat = preferFlat,
            relativeMinorRoot = relMinorRoot,
            relativeMinorSymbol = relMinorSymbol,
            scaleNotes = noteNamesForKey,
            entries = entries
        )
    }

    fun getAllChordFamilies(): List<ChordFamily> =
        NoteName.entries.map { getChordFamily(it) }
}
