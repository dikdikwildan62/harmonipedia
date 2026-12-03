package com.example

import com.example.audio.AudioEngine
import com.example.data.CurriculumData
import com.example.data.ExtraPentatonicModule
import com.example.data.HarmonyModuleData
import com.example.data.MusicTheoryRepository
import com.example.data.QuizDatabase
import com.example.data.QuizRepository
import com.example.model.ChordInversion
import com.example.model.ChordQuality
import com.example.model.NoteName
import com.example.model.QuizCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun chordVoicing_cMajorInversions_areAccurate() {
        val rootC = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.MAJOR, ChordInversion.ROOT)
        assertEquals("C", rootC.symbol)
        assertEquals(listOf(NoteName.C, NoteName.E, NoteName.G), rootC.notes.map { it.noteName })

        val inv1 = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.MAJOR, ChordInversion.FIRST)
        assertEquals("C/E", inv1.symbol)
        assertEquals(listOf(NoteName.E, NoteName.G, NoteName.C), inv1.notes.map { it.noteName })

        val inv2 = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.MAJOR, ChordInversion.SECOND)
        assertEquals("C/G", inv2.symbol)
        assertEquals(listOf(NoteName.G, NoteName.C, NoteName.E), inv2.notes.map { it.noteName })
    }

    @Test
    fun chordVoicing_powerChordAndAddChords_matchPdfFormulas() {
        val c5 = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.POWER_CHORD)
        assertEquals("C5", c5.symbol)
        assertEquals(listOf(NoteName.C, NoteName.G), c5.notes.map { it.noteName })

        val cAdd11 = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.ADD11)
        assertEquals("Cadd11", cAdd11.symbol)
        assertEquals(listOf(NoteName.C, NoteName.E, NoteName.G, NoteName.F), cAdd11.notes.map { it.noteName })

        val cAdd2 = MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.ADD2)
        assertEquals(listOf(NoteName.C, NoteName.D, NoteName.E, NoteName.G), cAdd2.notes.map { it.noteName })
    }

    @Test
    fun chordFamily_allTwelveKeys_matchPdfTable() {
        val families = MusicTheoryRepository.getAllChordFamilies()
        assertEquals(12, families.size)

        val cFamily = families.first { it.majorKey == NoteName.C }
        assertEquals("Am", cFamily.relativeMinorSymbol)
        assertEquals(listOf("C", "Dm", "Em", "F", "G", "Am", "Bdim"), cFamily.entries.map { it.symbol })

        val dbFamily = families.first { it.majorKey == NoteName.C_SHARP }
        assertEquals(listOf("Db", "Ebm", "Fm", "Gb", "Ab", "Bbm", "Cdim"), dbFamily.entries.map { it.symbol })

        val fSharpFamily = families.first { it.majorKey == NoteName.F_SHARP }
        assertEquals(listOf("F#", "G#m", "A#m", "B", "C#", "D#m", "E#dim"), fSharpFamily.entries.map { it.symbol })
    }

    @Test
    fun audioEngine_a4Frequency_andNoteParsing_areAccurate() {
        assertEquals(440.0, AudioEngine.midiToFrequency(69), 0.001)
        assertEquals(261.625, AudioEngine.midiToFrequency(60), 0.05)
        assertEquals(
            listOf(60, 63, 66, 70),
            AudioEngine.noteNamesToMidi(listOf("C4", "Eb4", "F#4", "Bb4"))
        )
    }

    @Test
    fun curriculum_coversThirteenChaptersWithHarmoniFirstAndPentatonicExtraLast() {
        assertEquals(13, CurriculumData.chapters.size)
        assertEquals((1..13).toList(), CurriculumData.chapters.map { it.chapterNumber })
        val bab1 = CurriculumData.chapters[0]
        assertEquals("bab_5_dasar_harmoni", bab1.id)
        assertEquals(1, bab1.chapterNumber)
        assertEquals("Dasar-Dasar Harmoni dalam Musik", bab1.title)
        val bab2 = CurriculumData.chapters[1]
        assertEquals("bab_1_pengertian_akor", bab2.id)
        assertEquals(2, bab2.chapterNumber)
        val extra = CurriculumData.chapters.last()
        assertEquals(ExtraPentatonicModule.EXTRA_CHAPTER_ID, extra.id)
        assertEquals(13, extra.chapterNumber)
        assertEquals("Bab Ekstra: Mengenal Akor & Harmoni Pentatonis", extra.title)
        assertTrue(CurriculumData.chapters.all { it.interactivePresets.isNotEmpty() })
    }

    @Test
    fun extraPentatonicModule_presetsAndBlackKeysAreValid() {
        assertEquals(2, ExtraPentatonicModule.pentatonicTypes.size)
        assertEquals(3, ExtraPentatonicModule.interactivePresets.size)
        val blackKeysPreset = ExtraPentatonicModule.interactivePresets.last()
        assertTrue(blackKeysPreset.isBlackKeysMode)
        assertEquals(listOf("F#4", "G#4", "A#4", "C#5", "D#5"), blackKeysPreset.chordNoteNames)
        assertEquals(5, AudioEngine.noteNamesToMidi(blackKeysPreset.chordNoteNames).size)
        assertEquals(5, blackKeysPreset.buildPianoNotes(forScale = false).size)
    }

    @Test
    fun harmonyModuleData_containsAllRequiredSubMaterials() {
        assertEquals(3, HarmonyModuleData.threeMusicPillars.size)
        assertEquals(3, HarmonyModuleData.consonanceExamples.size)
        assertEquals(3, HarmonyModuleData.dissonanceExamples.size)
        assertEquals(3, HarmonyModuleData.harmonyFunctions.size)
        assertEquals(4, HarmonyModuleData.cadences.size)
        assertEquals(4, HarmonyModuleData.popularProgressions.size)
    }

    @Test
    fun quizRepository_hasTwentyThreeQuestionsWithAudioOn12To15And19To20And23() {
        val qs = QuizRepository.allQuestions
        assertEquals(23, qs.size)
        assertEquals((1..23).toList(), qs.map { it.number })
        assertEquals(6, qs.count { it.category == QuizCategory.TEORI_NADA })
        assertEquals(5, qs.count { it.category == QuizCategory.CHORD_FAMILY })
        assertEquals(3, qs.count { it.category == QuizCategory.HARMONI_KADENS })
        assertEquals(6, qs.count { it.category == QuizCategory.EAR_TRAINING_AUDIO })
        assertEquals(3, qs.count { it.category == QuizCategory.PENTATONIC_EXTRA })
        assertTrue(qs.all { it.options.size == 4 && it.correctIndex in 0..3 && it.explanation.isNotBlank() })

        val singleAudioQs = qs.filter { it.number in 12..15 }
        assertTrue(singleAudioQs.all { it.hasAudioPrompt })
        assertEquals(
            listOf(ChordQuality.MAJOR, ChordQuality.DIMINISHED, ChordQuality.SUS4, ChordQuality.MAJ7),
            singleAudioQs.map { it.audioQuality }
        )

        val cadenceAudioQs = qs.filter { it.number in 19..20 }
        assertTrue(cadenceAudioQs.all { it.hasAudioPrompt && it.audioSequence?.size == 2 })
        assertEquals(
            listOf(NoteName.G to ChordQuality.MAJOR, NoteName.C to ChordQuality.MAJOR),
            cadenceAudioQs[0].audioSequence
        )
        assertEquals(
            listOf(NoteName.C to ChordQuality.MAJOR, NoteName.G to ChordQuality.MAJOR),
            cadenceAudioQs[1].audioSequence
        )

        val q23 = qs.first { it.number == 23 }
        assertTrue(q23.hasAudioPrompt)
        assertEquals(listOf("F#4", "G#4", "A#4", "C#5", "D#5"), q23.audioNoteNames)
    }
}
