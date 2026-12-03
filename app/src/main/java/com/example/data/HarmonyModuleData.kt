package com.example.data

import com.example.model.ChordQuality
import com.example.model.NoteName

data class MusicPillarItem(
    val id: String,
    val title: String,
    val directionLabel: String,
    val description: String,
    val exampleLabel: String
)

data class ConsonanceDissonanceExample(
    val id: String,
    val label: String,
    val noteNames: List<String>,
    val description: String,
    val isConsonant: Boolean
)

data class HarmonyChordChip(
    val symbol: String,
    val root: NoteName,
    val quality: ChordQuality,
    val noteNames: List<String>
)

data class HarmonyFunctionGroup(
    val id: String,
    val title: String,
    val romanDegrees: String,
    val metaphor: String,
    val description: String,
    val chords: List<HarmonyChordChip>
)

data class CadenceChordStep(
    val symbol: String,
    val roman: String,
    val root: NoteName,
    val quality: ChordQuality,
    val noteNames: List<String>
)

data class CadenceExample(
    val id: String,
    val name: String,
    val indonesianSubtitle: String,
    val formula: String,
    val punctuationSymbol: String,
    val punctuationMetaphor: String,
    val feelingDescription: String,
    val steps: List<CadenceChordStep>
)

data class ProgressionStep(
    val symbol: String,
    val roman: String,
    val root: NoteName,
    val quality: ChordQuality,
    val noteNames: List<String>
)

data class PopularProgressionPreset(
    val id: String,
    val name: String,
    val romanFormula: String,
    val moodTag: String,
    val description: String,
    val defaultBpm: Int,
    val steps: List<ProgressionStep>
)

object HarmonyModuleData {

    const val HARMONY_DEFINITION =
        "Harmoni adalah perpaduan dua nada atau lebih yang dibunyikan secara bersamaan dan selaras untuk mengiringi, memperindah, serta memberi warna emosional pada melodi utama."

    val threeMusicPillars: List<MusicPillarItem> = listOf(
        MusicPillarItem(
            id = "melodi",
            title = "Melodi",
            directionLabel = "Horizontal (Berurutan)",
            description = "Rangkaian nada yang dinyanyikan atau dimainkan satu per satu dari kiri ke kanan membentuk kalimat lagu.",
            exampleLabel = "Contoh: Nada C → E → G dimainkan bergantian"
        ),
        MusicPillarItem(
            id = "ritme",
            title = "Ritme",
            directionLabel = "Pola Waktu & Ketukan",
            description = "Detak jantung musik yang mengatur panjang-pendek nada, tempo, dan ketukan berulang.",
            exampleLabel = "Contoh: Ketukan 4/4 (1 – 2 – 3 – 4)"
        ),
        MusicPillarItem(
            id = "harmoni",
            title = "Harmoni",
            directionLabel = "Vertikal (Serentak)",
            description = "Paduan beberapa nada yang berbunyi bersamaan sebagai akor untuk menopang dan memperkaya melodi.",
            exampleLabel = "Contoh: C + E + G ditekan serempak"
        )
    )

    val consonanceExamples: List<ConsonanceDissonanceExample> = listOf(
        ConsonanceDissonanceExample(
            id = "cons_fifth",
            label = "Interval Kwint (C – G)",
            noteNames = listOf("C4", "G4"),
            description = "Terasa terbuka, kokoh, dan sangat stabil tanpa benturan.",
            isConsonant = true
        ),
        ConsonanceDissonanceExample(
            id = "cons_major",
            label = "Akor C Mayor (C – E – G)",
            noteNames = listOf("C4", "E4", "G4"),
            description = "Paduan triad konsonan yang terdengar tenang, cerah, dan selesai.",
            isConsonant = true
        ),
        ConsonanceDissonanceExample(
            id = "cons_octave",
            label = "Interval Oktaf (C4 – C5)",
            noteNames = listOf("C4", "C5"),
            description = "Dua nada senama yang menyatu sempurna dan nyaman di telinga.",
            isConsonant = true
        )
    )

    val dissonanceExamples: List<ConsonanceDissonanceExample> = listOf(
        DissonanceDissonanceExampleHelper.minorSecond(),
        DissonanceDissonanceExampleHelper.tritone(),
        DissonanceDissonanceExampleHelper.dom7()
    )

    val harmonyFunctions: List<HarmonyFunctionGroup> = listOf(
        HarmonyFunctionGroup(
            id = "tonic",
            title = "Tonic (T)",
            romanDegrees = "I • vi • iii",
            metaphor = "\"Rumah\" — Stabil & Tenang",
            description = "Titik awal dan tempat pulang yang terasa aman, selesai, dan tidak menuntut perpindahan.",
            chords = listOf(
                HarmonyChordChip("C (I)", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4")),
                HarmonyChordChip("Am (vi)", NoteName.A, ChordQuality.MINOR, listOf("A4", "C5", "E5")),
                HarmonyChordChip("Em (iii)", NoteName.E, ChordQuality.MINOR, listOf("E4", "G4", "B4"))
            )
        ),
        HarmonyFunctionGroup(
            id = "subdominant",
            title = "Subdominant (SD)",
            romanDegrees = "IV • ii",
            metaphor = "\"Berangkat / Jembatan\"",
            description = "Membawa lagu bergerak menjauh dari rumah, membuka ruang baru, dan menjembatani ke Dominant.",
            chords = listOf(
                HarmonyChordChip("F (IV)", NoteName.F, ChordQuality.MAJOR, listOf("F4", "A4", "C5")),
                HarmonyChordChip("Dm (ii)", NoteName.D, ChordQuality.MINOR, listOf("D4", "F4", "A4"))
            )
        ),
        HarmonyFunctionGroup(
            id = "dominant",
            title = "Dominant (D)",
            romanDegrees = "V • V7 • vii°",
            metaphor = "\"Ketegangan / Ingin Pulang\"",
            description = "Menciptakan dorongan gravitasi terkuat untuk kembali pulang ke akor Tonic (I).",
            chords = listOf(
                HarmonyChordChip("G (V)", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5")),
                HarmonyChordChip("G7 (V7)", NoteName.G, ChordQuality.DOM7, listOf("G4", "B4", "D5", "F5")),
                HarmonyChordChip("Bdim (vii°)", NoteName.B, ChordQuality.DIMINISHED, listOf("B4", "D5", "F5"))
            )
        )
    )

    val cadences: List<CadenceExample> = listOf(
        CadenceExample(
            id = "authentic",
            name = "Authentic Cadence",
            indonesianSubtitle = "Kadens Sempurna (V → I)",
            formula = "G → C",
            punctuationSymbol = ".",
            punctuationMetaphor = "Tanda Titik (.) — Tegas & Selesai",
            feelingDescription = "Menutup kalimat musik dengan mantap dan penuh kepastian karena Dominant (V) pulang ke Tonic (I).",
            steps = listOf(
                CadenceChordStep("G", "V", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5")),
                CadenceChordStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4"))
            )
        ),
        CadenceExample(
            id = "half",
            name = "Half Cadence",
            indonesianSubtitle = "Kadens Setengah (… → V)",
            formula = "C → G",
            punctuationSymbol = ",",
            punctuationMetaphor = "Tanda Koma (,) — Menggantung / Bertanya",
            feelingDescription = "Berhenti sementara di akor V sehingga pendengar merasa kalimat lagu belum selesai dan menunggu lanjutannya.",
            steps = listOf(
                CadenceChordStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4")),
                CadenceChordStep("G", "V", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5"))
            )
        ),
        CadenceExample(
            id = "plagal",
            name = "Plagal Cadence",
            indonesianSubtitle = "Kadens Plagal (IV → I)",
            formula = "F → C",
            punctuationSymbol = "Amen",
            punctuationMetaphor = "\"Amen Cadence\" — Lembut & Damai",
            feelingDescription = "Sering terdengar di akhir lagu rohani atau ballad dengan penyelesaian yang hangat, lembut, dan khidmat.",
            steps = listOf(
                CadenceChordStep("F", "IV", NoteName.F, ChordQuality.MAJOR, listOf("F4", "A4", "C5")),
                CadenceChordStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4"))
            )
        ),
        CadenceExample(
            id = "deceptive",
            name = "Deceptive Cadence",
            indonesianSubtitle = "Kadens Tipuan (V → vi)",
            formula = "G → Am",
            punctuationSymbol = "!",
            punctuationMetaphor = "Tanda Seru (!) — Kejutan Emosional",
            feelingDescription = "Telinga mengharapkan pulang ke C (I), tetapi justru dibelokkan ke Am (vi) sehingga terasa dramatis.",
            steps = listOf(
                CadenceChordStep("G", "V", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5")),
                CadenceChordStep("Am", "vi", NoteName.A, ChordQuality.MINOR, listOf("A4", "C5", "E5"))
            )
        )
    )

    val popularProgressions: List<PopularProgressionPreset> = listOf(
        PopularProgressionPreset(
            id = "pop_klasik",
            name = "Pop Klasik",
            romanFormula = "I – V – vi – IV",
            moodTag = "Ceria & Antemik",
            description = "Pola 4 akor paling populer sepanjang masa yang dipakai ribuan lagu pop modern.",
            defaultBpm = 90,
            steps = listOf(
                ProgressionStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4")),
                ProgressionStep("G", "V", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5")),
                ProgressionStep("Am", "vi", NoteName.A, ChordQuality.MINOR, listOf("A4", "C5", "E5")),
                ProgressionStep("F", "IV", NoteName.F, ChordQuality.MAJOR, listOf("F4", "A4", "C5"))
            )
        ),
        PopularProgressionPreset(
            id = "doowop_50s",
            name = "Doo-Wop / 50s",
            romanFormula = "I – vi – IV – V",
            moodTag = "Nostalgia & Manis",
            description = "Progresi klasik era 1950-an hingga pop romantis yang mengalir lembut menuju ketegangan V.",
            defaultBpm = 84,
            steps = listOf(
                ProgressionStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4")),
                ProgressionStep("Am", "vi", NoteName.A, ChordQuality.MINOR, listOf("A4", "C5", "E5")),
                ProgressionStep("F", "IV", NoteName.F, ChordQuality.MAJOR, listOf("F4", "A4", "C5")),
                ProgressionStep("G", "V", NoteName.G, ChordQuality.MAJOR, listOf("G4", "B4", "D5"))
            )
        ),
        PopularProgressionPreset(
            id = "jazz_turnaround",
            name = "Jazz Turnaround",
            romanFormula = "ii7 – V7 – Imaj7",
            moodTag = "Hangat & Jazzy",
            description = "Tulang punggung harmoni jazz, lo-fi, dan R&B dengan gerak akar berurutan naik kwint/turun kwart.",
            defaultBpm = 80,
            steps = listOf(
                ProgressionStep("Dm7", "ii7", NoteName.D, ChordQuality.MIN7, listOf("D4", "F4", "A4", "C5")),
                ProgressionStep("G7", "V7", NoteName.G, ChordQuality.DOM7, listOf("G4", "B4", "D5", "F5")),
                ProgressionStep("Cmaj7", "Imaj7", NoteName.C, ChordQuality.MAJ7, listOf("C4", "E4", "G4", "B4"))
            )
        ),
        PopularProgressionPreset(
            id = "dramatis_sentimental",
            name = "Dramatis / Sentimental",
            romanFormula = "I – IV – iv – I",
            moodTag = "Menyentuh & Sinematik",
            description = "Menyisipkan akor pinjaman (borrowed chord) F minor (iv) dari tangga nada C minor sebelum pulang ke C.",
            defaultBpm = 76,
            steps = listOf(
                ProgressionStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4")),
                ProgressionStep("F", "IV", NoteName.F, ChordQuality.MAJOR, listOf("F4", "A4", "C5")),
                ProgressionStep("Fm", "iv", NoteName.F, ChordQuality.MINOR, listOf("F4", "Ab4", "C5")),
                ProgressionStep("C", "I", NoteName.C, ChordQuality.MAJOR, listOf("C4", "E4", "G4"))
            )
        )
    )
}

private object DissonanceDissonanceExampleHelper {
    fun minorSecond() = ConsonanceDissonanceExample(
        id = "dis_min2",
        label = "Interval Minor 2nd (C – D♭)",
        noteNames = listOf("C4", "Db4"),
        description = "Dua nada berjarak setengah laras yang berbenturan tajam dan terasa tegang.",
        isConsonant = false
    )

    fun tritone() = ConsonanceDissonanceExample(
        id = "dis_tritone",
        label = "Interval Tritone (B – F)",
        noteNames = listOf("B3", "F4"),
        description = "Jarak 3 laras penuh yang sangat gelisah dan mendorong resolusi ke C – E.",
        isConsonant = false
    )

    fun dom7() = ConsonanceDissonanceExample(
        id = "dis_g7",
        label = "Akor Dominant 7th (G7)",
        noteNames = listOf("G4", "B4", "D5", "F5"),
        description = "Mengandung tritone B–F di dalamnya sehingga kuat ingin pulang ke akor C.",
        isConsonant = false
    )
}
