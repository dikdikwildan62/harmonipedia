package com.example.data

import com.example.audio.AudioEngine
import com.example.model.ActiveChordNote
import com.example.model.ChordQuality
import com.example.model.GuitarStringFret
import com.example.model.NoteName

data class PentatonicTypeSpec(
    val id: String,
    val title: String,
    val formula: String,
    val exampleScaleNotes: String,
    val chordSymbol: String,
    val chordNotesText: String,
    val relatedChordsText: String,
    val characterDescription: String
)

data class PentatonicInteractivePreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val scaleNoteNames: List<String>,
    val chordNoteNames: List<String>,
    val intervalLabels: List<String>,
    val isBlackKeysMode: Boolean = false,
    val guitarFrets: List<GuitarStringFret>,
    val guitarStartFret: Int = 1
) {
    fun buildPianoNotes(forScale: Boolean = false): List<ActiveChordNote> {
        val rawNames = if (forScale) scaleNoteNames else chordNoteNames
        val midis = AudioEngine.noteNamesToMidi(rawNames)
        // Keep distinct pitch classes in 2-octave view, preserving order
        return midis.mapIndexed { idx, midi ->
            val label = intervalLabels.getOrElse(idx) {
                rawNames.getOrNull(idx)?.replace(Regex("\\d"), "") ?: ""
            }
            ActiveChordNote(
                midiNote = midi,
                noteName = NoteName.fromSemitone(midi),
                intervalLabel = label,
                isRoot = idx == 0,
                isBass = idx == 0,
                isExtension = idx >= 3
            )
        }
    }
}

object ExtraPentatonicModule {

    const val EXTRA_CHAPTER_ID = "bab_ekstra_pentatonis"

    const val DEFINITION_TITLE = "A. Apa itu Tangga Nada & Akor Pentatonis?"
    const val DEFINITION_BODY_1 =
        "Kata \"Pentatonis\" berasal dari bahasa Yunani: penta (lima) dan tone (nada). Sistem musik ini hanya memakai 5 nada pokok dalam satu oktaf dengan menghilangkan nada ke-4 dan ke-7 dari tangga nada mayor diatonis, sehingga terhindar dari ketegangan tajam (disonansi setengah laras)."
    const val DEFINITION_BODY_2 =
        "Akor Pentatonis adalah akor yang disusun dari perpaduan nada-nada tangga nada pentatonis tersebut. Hasilnya terdengar sangat terbuka, luas, damai, etnik, dan nyaman di telinga."

    const val NUSANTARA_TITLE = "C. Nuansa Pentatonis Nusantara (Budaya Lokal)"
    const val NUSANTARA_BODY =
        "Tangga nada pentatonis merupakan jiwa dari musik tradisional Indonesia—khususnya laras Slendro dan Pelog pada gamelan Jawa, Sunda, dan Bali, serta musik daerah lainnya. Ketika unsur pentatonis ini dipadukan dengan harmoni modern (seperti C6/9 atau Am7(11)), tercipta warna World Music / Etnik Kontemporer yang kaya dan memukau."

    val pentatonicTypes: List<PentatonicTypeSpec> = listOf(
        PentatonicTypeSpec(
            id = "pent_major",
            title = "1. Pentatonis Mayor",
            formula = "1 – 2 – 3 – 5 – 6",
            exampleScaleNotes = "C – D – E – G – A",
            chordSymbol = "Akor C6/9 (Cpent)",
            chordNotesText = "C – E – G – A – D",
            relatedChordsText = "Keluarga langsung: Csus2 (C–D–G) & C6 (C–E–G–A)",
            characterDescription = "Cerah, hangat, damai, dan terasa \"mengambang\" indah (sering dipakai di jazz, pop modern, dan lagu pastoral)."
        ),
        PentatonicTypeSpec(
            id = "pent_minor",
            title = "2. Pentatonis Minor",
            formula = "1 – ♭3 – 4 – 5 – ♭7",
            exampleScaleNotes = "A – C – D – E – G",
            chordSymbol = "Akor Am7(11) / Ampent",
            chordNotesText = "A – C – D – E – G",
            relatedChordsText = "Dasar improvisasi & harmoni minor ekspresif",
            characterDescription = "Groovy, ekspresif, dan menjadi fondasi utama musik blues, rock, R&B, dan neo-soul."
        )
    )

    val interactivePresets: List<PentatonicInteractivePreset> = listOf(
        PentatonicInteractivePreset(
            id = "c_pent_major",
            title = "C Pentatonis Mayor (C6/9)",
            subtitle = "Tangga nada C4–D4–E4–G4–A4–C5 vs akor penuh C–E–G–A–D",
            badge = "C6/9",
            scaleNoteNames = listOf("C4", "D4", "E4", "G4", "A4", "C5"),
            chordNoteNames = listOf("C4", "E4", "G4", "A4", "D5"),
            intervalLabels = listOf("1", "3", "5", "6", "9"),
            isBlackKeysMode = false,
            guitarFrets = listOf(
                GuitarStringFret(0, "E", -1, 0, ""),
                GuitarStringFret(1, "A", 3, 2, "1"),
                GuitarStringFret(2, "D", 2, 1, "3"),
                GuitarStringFret(3, "G", 2, 1, "6"),
                GuitarStringFret(4, "B", 3, 3, "9"),
                GuitarStringFret(5, "e", 3, 4, "5")
            ),
            guitarStartFret = 1
        ),
        PentatonicInteractivePreset(
            id = "a_pent_minor",
            title = "A Pentatonis Minor (Am7(11))",
            subtitle = "Tangga nada A3–C4–D4–E4–G4–A4 vs akor penuh A–C–D–E–G",
            badge = "Am7(11)",
            scaleNoteNames = listOf("A3", "C4", "D4", "E4", "G4", "A4"),
            chordNoteNames = listOf("A3", "C4", "D4", "E4", "G4"),
            intervalLabels = listOf("1", "b3", "11", "5", "b7"),
            isBlackKeysMode = false,
            guitarFrets = listOf(
                GuitarStringFret(0, "E", -1, 0, ""),
                GuitarStringFret(1, "A", 0, 0, "1"),
                GuitarStringFret(2, "D", 0, 0, "11"),
                GuitarStringFret(3, "G", 0, 0, "b7"),
                GuitarStringFret(4, "B", 1, 1, "b3"),
                GuitarStringFret(5, "e", 0, 0, "5")
            ),
            guitarStartFret = 1
        ),
        PentatonicInteractivePreset(
            id = "fsharp_black_keys",
            title = "5 Tuts Hitam Piano (F♯ Pentatonis)",
            subtitle = "Tekan serentak F♯ – G♯ – A♯ – C♯ – D♯ menghasilkan harmoni tanpa fals!",
            badge = "5 Tuts Hitam",
            scaleNoteNames = listOf("F#4", "G#4", "A#4", "C#5", "D#5"),
            chordNoteNames = listOf("F#4", "G#4", "A#4", "C#5", "D#5"),
            intervalLabels = listOf("1", "2", "3", "5", "6"),
            isBlackKeysMode = true,
            guitarFrets = listOf(
                GuitarStringFret(0, "E", 2, 2, "1"),
                GuitarStringFret(1, "A", 1, 1, "3"),
                GuitarStringFret(2, "D", 1, 1, "6"),
                GuitarStringFret(3, "G", 1, 1, "2"),
                GuitarStringFret(4, "B", 2, 3, "5"),
                GuitarStringFret(5, "e", 2, 4, "1")
            ),
            guitarStartFret = 1
        )
    )

    val quickReferenceChords: List<Triple<String, List<String>, Pair<NoteName, ChordQuality>>> = listOf(
        Triple("Csus2 (C–D–G)", listOf("C4", "D4", "G4"), NoteName.C to ChordQuality.SUS2),
        Triple("C6/9 (C–E–G–A–D)", listOf("C4", "E4", "G4", "A4", "D5"), NoteName.C to ChordQuality.ADD9),
        Triple("Am7(11) (A–C–D–E–G)", listOf("A3", "C4", "D4", "E4", "G4"), NoteName.A to ChordQuality.MIN7)
    )
}
