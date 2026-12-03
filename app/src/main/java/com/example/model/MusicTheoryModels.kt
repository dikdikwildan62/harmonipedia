package com.example.model

enum class NoteName(
    val semitone: Int,
    val sharpName: String,
    val flatName: String,
    val solfege: String
) {
    C(0, "C", "C", "Do"),
    C_SHARP(1, "C#", "Db", "Di/Ra"),
    D(2, "D", "D", "Re"),
    D_SHARP(3, "D#", "Eb", "Ri/Me"),
    E(4, "E", "E", "Mi"),
    F(5, "F", "F", "Fa"),
    F_SHARP(6, "F#", "Gb", "Fi/Se"),
    G(7, "G", "G", "Sol"),
    G_SHARP(8, "G#", "Ab", "Si/Le"),
    A(9, "A", "A", "La"),
    A_SHARP(10, "A#", "Bb", "Li/Te"),
    B(11, "B", "B", "Si");

    fun displayLabel(preferFlat: Boolean = false): String =
        if (preferFlat) flatName else sharpName

    fun dualLabel(): String =
        if (sharpName == flatName) sharpName else "$sharpName/$flatName"

    companion object {
        fun fromSemitone(semitone: Int): NoteName {
            val normalized = ((semitone % 12) + 12) % 12
            return entries.first { it.semitone == normalized }
        }
    }
}

enum class ChordCategory(val label: String) {
    TRIAD("Triad & Power"),
    SUS_ADD("Sus & Add Tone"),
    SEVENTH("Akor 7th"),
    EXTENDED("Extended")
}

enum class ChordQuality(
    val id: String,
    val suffix: String,
    val displayName: String,
    val category: ChordCategory,
    val semitones: List<Int>,
    val intervalLabels: List<String>,
    val moodCharacter: String,
    val description: String,
    val usageTip: String
) {
    MAJOR(
        id = "major",
        suffix = "",
        displayName = "Mayor (Major)",
        category = ChordCategory.TRIAD,
        semitones = listOf(0, 4, 7),
        intervalLabels = listOf("1", "3", "5"),
        moodCharacter = "Ceria, Terang, Megah, Optimis",
        description = "Rumus 1 – 3 – 5 (jarak 2 + 1½ laras / 4 + 3 setengah nada). Fondasi utama banyak lagu populer.",
        usageTip = "Akor paling umum dan paling stabil untuk lagu ceria, optimis, dan megah."
    ),
    MINOR(
        id = "minor",
        suffix = "m",
        displayName = "Minor (Minor)",
        category = ChordCategory.TRIAD,
        semitones = listOf(0, 3, 7),
        intervalLabels = listOf("1", "b3", "5"),
        moodCharacter = "Sedih, Sendu, Melankolis, Serius",
        description = "Rumus 1 – b3 – 5 (jarak 1½ + 2 laras). Nada tengah (terts) diturunkan setengah laras dari akor mayor.",
        usageTip = "Perubahan setengah nada inilah yang mengubah nuansa ceria menjadi sedih dan reflektif."
    ),
    DIMINISHED(
        id = "dim",
        suffix = "dim",
        displayName = "Diminished (°)",
        category = ChordCategory.TRIAD,
        semitones = listOf(0, 3, 6),
        intervalLabels = listOf("1", "b3", "b5"),
        moodCharacter = "Tegang, Cemas, Menggantung, Seram",
        description = "Rumus 1 – b3 – b5 (jarak 1½ + 1½ laras). Dibentuk dari akor minor yang nada kelimanya (kwint) diturunkan lagi setengah laras.",
        usageTip = "Suaranya sangat tidak stabil sehingga biasa dipakai sebagai jembatan (passing chord) menuju akor lain."
    ),
    AUGMENTED(
        id = "aug",
        suffix = "aug",
        displayName = "Augmented (+)",
        category = ChordCategory.TRIAD,
        semitones = listOf(0, 4, 8),
        intervalLabels = listOf("1", "3", "#5"),
        moodCharacter = "Misterius, Melayang, Penuh Kejutan",
        description = "Rumus 1 – 3 – #5 (jarak 2 + 2 laras). Dibentuk dari akor mayor yang nada kelimanya dinaikkan setengah laras.",
        usageTip = "Bersifat tidak stabil dan sering digunakan untuk membangun ketegangan sebelum masuk ke bagian reff atau akor berikutnya."
    ),
    POWER_CHORD(
        id = "5",
        suffix = "5",
        displayName = "Power Chord (Akor 5)",
        category = ChordCategory.TRIAD,
        semitones = listOf(0, 7),
        intervalLabels = listOf("1", "5"),
        moodCharacter = "Bertenaga, Tebal, Netral",
        description = "Rumus 1 – 5 (dyad hanya berisi nada ke-1 dan ke-5 tanpa unsur mayor/minor). Selalu diperlakukan sebagai akor.",
        usageTip = "Wajib dalam musik rock, punk, dan metal karena tidak punya nada ke-3 sehingga tidak berbenturan saat memakai distorsi gitar berat."
    ),
    SUS2(
        id = "sus2",
        suffix = "sus2",
        displayName = "Suspended 2nd",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 2, 7),
        intervalLabels = listOf("1", "2", "5"),
        moodCharacter = "Netral, Terbuka, Menggantung",
        description = "Rumus 1 – 2 – 5 (jarak 1 + 2½ laras). Mengganti nada ke-3 dengan nada ke-2 sehingga butuh penyelesaian kembali ke mayor/minor.",
        usageTip = "Sering dimainkan bergantian dengan akor utamanya (misal C – Csus4 – C – Csus2 – C) agar petikan gitar atau piano lebih dinamis."
    ),
    SUS4(
        id = "sus4",
        suffix = "sus4",
        displayName = "Suspended 4th (Sus)",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 5, 7),
        intervalLabels = listOf("1", "4", "5"),
        moodCharacter = "Menggantung, Antisipasi",
        description = "Rumus 1 – 4 – 5 (jarak 2½ + 1 laras). Mengganti nada ke-3 dengan nada ke-4 yang kuat membutuhkan penyelesaian kembali ke akor mayor atau minor.",
        usageTip = "Memberi efek antisipasi sebelum masuk ke reff atau akhir lagu (misal dari Gsus4 turun ke G sebelum masuk ke C)."
    ),
    ADD2(
        id = "add2",
        suffix = "add2",
        displayName = "Major Add 2",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 2, 4, 7),
        intervalLabels = listOf("1", "2", "3", "5"),
        moodCharacter = "Ceria, Kaya, Modern",
        description = "Rumus 1 – 2 – 3 – 5. Menambahkan nada ke-2 langsung ke dalam triad mayor untuk warna yang rapat dan berkilau.",
        usageTip = "Memberikan nuansa hangat dan emosional pada iringan piano maupun petikan pop."
    ),
    ADD4(
        id = "add4",
        suffix = "add4",
        displayName = "Major Add 4",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 4, 5, 7),
        intervalLabels = listOf("1", "3", "4", "5"),
        moodCharacter = "Segar, Modern, Menyentuh",
        description = "Rumus 1 – 3 – 4 – 5. Menambahkan nada ke-4 ke dalam triad mayor tanpa membuang nada ke-3.",
        usageTip = "Populer dalam progresi pop modern dan akustik untuk nuansa manis dan kaya."
    ),
    ADD9(
        id = "add9",
        suffix = "add9",
        displayName = "Add 9 (Major)",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 4, 7, 14),
        intervalLabels = listOf("1", "3", "5", "9"),
        moodCharacter = "Ceria Kaya, Modern, Emosional",
        description = "Rumus 1 – 3 – 5 – 9. Sifat mayornya tetap jelas, tetapi suaranya terdengar lebih kaya, modern, dan emosional.",
        usageTip = "Sangat populer dalam musik pop, akustik, dan ballad Indonesia maupun mancanegara karena perpindahan jarinya di gitar sangat mudah."
    ),
    MADD9(
        id = "madd9",
        suffix = "m(add9)",
        displayName = "Minor Add 9",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 3, 7, 14),
        intervalLabels = listOf("1", "b3", "5", "9"),
        moodCharacter = "Sendu Kaya, Modern, Emosional",
        description = "Rumus 1 – b3 – 5 – 9. Sifat minornya jelas namun terdengar lebih kaya, dalam, dan menyentuh.",
        usageTip = "Sangat efektif untuk intro ballad atau musik latar yang puitis."
    ),
    ADD11(
        id = "add11",
        suffix = "add11",
        displayName = "Add 11 (Major)",
        category = ChordCategory.SUS_ADD,
        semitones = listOf(0, 4, 7, 17),
        intervalLabels = listOf("1", "3", "5", "11"),
        moodCharacter = "Luas, Modern, Menyentuh",
        description = "Rumus 1 – 3 – 5 – 11. Menambahkan nada ke-11 di oktaf atas ke dalam triad mayor.",
        usageTip = "Akor seperti Gadd11 dan Cadd11 populer pada lagu pop, akustik, dan ballad karena menghasilkan nuansa menyentuh."
    ),
    DOM7(
        id = "7",
        suffix = "7",
        displayName = "Dominant 7th",
        category = ChordCategory.SEVENTH,
        semitones = listOf(0, 4, 7, 10),
        intervalLabels = listOf("1", "3", "5", "b7"),
        moodCharacter = "Tegang, Bluesy, Energik",
        description = "Rumus 1 – 3 – 5 – b7. Terasa sangat ingin berpindah (resolusi) ke akor lain.",
        usageTip = "Akor pada kolom V sering diubah menjadi Dominant 7th (misalnya G menjadi G7 pada kunci C) untuk memperkuat dorongan pulang ke akor I."
    ),
    MAJ7(
        id = "maj7",
        suffix = "maj7",
        displayName = "Major 7th (M7)",
        category = ChordCategory.SEVENTH,
        semitones = listOf(0, 4, 7, 11),
        intervalLabels = listOf("1", "3", "5", "7"),
        moodCharacter = "Lembut, Hangat, Romantis, Melamun",
        description = "Rumus 1 – 3 – 5 – 7. Menambahkan nada ke-7 mayor untuk suara yang santai, hangat, dan berlapis.",
        usageTip = "Sering dipakai di musik jazz, lo-fi, R&B, dan pop modern."
    ),
    MIN7(
        id = "m7",
        suffix = "m7",
        displayName = "Minor 7th",
        category = ChordCategory.SEVENTH,
        semitones = listOf(0, 3, 7, 10),
        intervalLabels = listOf("1", "b3", "5", "b7"),
        moodCharacter = "Sendu Halus, Groovy, Nyaman",
        description = "Rumus 1 – b3 – 5 – b7. Sendu tapi halus, groovy, tidak sesedih akor minor biasa, dan nyaman di telinga.",
        usageTip = "Fondasi utama musik R&B, soul, jazz, dan pop modern."
    ),
    MIN7B5(
        id = "m7b5",
        suffix = "m7b5",
        displayName = "Half-Diminished (ø7)",
        category = ChordCategory.SEVENTH,
        semitones = listOf(0, 3, 6, 10),
        intervalLabels = listOf("1", "b3", "b5", "b7"),
        moodCharacter = "Dramatis, Jazzy Minor",
        description = "Rumus 1 – b3 – b5 – b7. Triad diminished ditambah b7, berfungsi sebagai akor jembatan minor.",
        usageTip = "Dipakai pada progresi iiø7 – V7 – i dalam lagu bernuansa jazz/minor."
    ),
    DIM7(
        id = "dim7",
        suffix = "dim7",
        displayName = "Diminished 7th (°7)",
        category = ChordCategory.SEVENTH,
        semitones = listOf(0, 3, 6, 9),
        intervalLabels = listOf("1", "b3", "b5", "bb7"),
        moodCharacter = "Sangat Tegang, Teatrikal",
        description = "Rumus 1 – b3 – b5 – bb7. Susunan jarak 1½ laras berulang secara simetris.",
        usageTip = "Efek dramatis dan transisi kromatik naik."
    ),
    MAJ9(
        id = "maj9",
        suffix = "maj9",
        displayName = "Major 9th",
        category = ChordCategory.EXTENDED,
        semitones = listOf(0, 4, 7, 11, 14),
        intervalLabels = listOf("1", "3", "5", "7", "9"),
        moodCharacter = "Mewah, Luas, Halus",
        description = "Kelanjutan tumpukan nada ganjil setelah nada ke-7 (1 – 3 – 5 – 7 – 9).",
        usageTip = "Dalam praktik gitar/piano, nada ke-5 sering dihilangkan agar jari tetap nyaman menjangkau tuts atau senar."
    ),
    DOM9(
        id = "9",
        suffix = "9",
        displayName = "Dominant 9th",
        category = ChordCategory.EXTENDED,
        semitones = listOf(0, 4, 7, 10, 14),
        intervalLabels = listOf("1", "3", "5", "b7", "9"),
        moodCharacter = "Funky, Groovy, Kaya",
        description = "Akor Dominant 7th yang dilanjutkan dengan tumpukan nada ganjil ke-9.",
        usageTip = "Ciri khas utama musik funk, blues modern, dan gospel."
    ),
    MIN9(
        id = "m9",
        suffix = "m9",
        displayName = "Minor 9th",
        category = ChordCategory.EXTENDED,
        semitones = listOf(0, 3, 7, 10, 14),
        intervalLabels = listOf("1", "b3", "5", "b7", "9"),
        moodCharacter = "Lo-Fi, Halus, Elegan",
        description = "Akor Minor 7th yang diperluas dengan nada ke-9 (1 – b3 – 5 – b7 – 9).",
        usageTip = "Banyak dipakai pada R&B, jazz fusion, dan lo-fi; nada ke-5 sering dihilangkan."
    ),
    DOM11(
        id = "11",
        suffix = "11",
        displayName = "Dominant 11th",
        category = ChordCategory.EXTENDED,
        semitones = listOf(0, 7, 10, 14, 17),
        intervalLabels = listOf("1", "5", "b7", "9", "11"),
        moodCharacter = "Mengalir, Modern, Atmosferik",
        description = "Extended chord hingga nada ke-11; nada tengah seperti ke-3 atau ke-5 sering dilepas agar nyaman dimainkan.",
        usageTip = "Memberi kesan mengambang yang kaya pada musik gospel dan jazz modern."
    ),
    DOM13(
        id = "13",
        suffix = "13",
        displayName = "Dominant 13th",
        category = ChordCategory.EXTENDED,
        semitones = listOf(0, 4, 7, 10, 14, 21),
        intervalLabels = listOf("1", "3", "5", "b7", "9", "13"),
        moodCharacter = "Megah, Penuh, Big Band",
        description = "Tumpukan nada ganjil hingga nada ke-13. Di gitar/piano nada tengah (seperti ke-5) sering dihilangkan agar jari tetap nyaman.",
        usageTip = "Memberi warna orkestra dan big band yang megah sebelum resolusi."
    )
}

enum class ChordInversion(val label: String, val shortLabel: String) {
    ROOT("Posisi Dasar (Root Position)", "Root"),
    FIRST("Balikan ke-1 (1st Inversion)", "Balikan 1"),
    SECOND("Balikan ke-2 (2nd Inversion)", "Balikan 2")
}

data class ActiveChordNote(
    val midiNote: Int,
    val noteName: NoteName,
    val intervalLabel: String,
    val isRoot: Boolean,
    val isBass: Boolean,
    val isExtension: Boolean
)

data class GuitarStringFret(
    val stringIndex: Int,
    val stringName: String,
    val fret: Int,
    val finger: Int,
    val intervalLabel: String
)

data class ChordVoicing(
    val root: NoteName,
    val quality: ChordQuality,
    val inversion: ChordInversion,
    val symbol: String,
    val notes: List<ActiveChordNote>,
    val guitarFrets: List<GuitarStringFret>,
    val startFret: Int = 1
)

enum class ModuleLevel(val title: String, val subtitle: String, val badge: String) {
    DASAR("Tingkat Dasar", "Pengertian & Triad Dasar", "Bagian A"),
    MENENGAH("Tingkat Menengah", "Sus, Add, 7th & Power Chord", "Bagian A"),
    LANJUT("Tingkat Lanjut", "Inversi, Slash & Extended", "Bagian E–G"),
    REFERENSI("Referensi Lengkap", "Chord Family 12 Nada & Relatif", "Bagian B–D")
}

data class ComparisonRow(
    val col1: String,
    val col2: String,
    val col3: String,
    val col4: String
)

data class ComparisonTableData(
    val title: String,
    val headers: List<String>,
    val rows: List<ComparisonRow>
)

data class ChordExamplePreset(
    val label: String,
    val root: NoteName,
    val quality: ChordQuality,
    val inversion: ChordInversion = ChordInversion.ROOT,
    val noteHint: String = ""
)

data class LessonSection(
    val heading: String,
    val body: String,
    val formulaBadge: String? = null
)

data class LessonChapter(
    val id: String,
    val chapterNumber: Int,
    val level: ModuleLevel,
    val title: String,
    val subtitle: String,
    val readingMinutes: Int,
    val summaryHighlight: String,
    val keyPoints: List<String>,
    val sections: List<LessonSection>,
    val comparisonTable: ComparisonTableData? = null,
    val interactivePresets: List<ChordExamplePreset>,
    val proTip: String
)

data class ChordFamilyEntry(
    val degreeRoman: String,
    val root: NoteName,
    val quality: ChordQuality,
    val symbol: String,
    val functionName: String,
    val functionDesc: String
)

data class ChordFamily(
    val keyDisplayName: String,
    val majorKey: NoteName,
    val preferFlat: Boolean,
    val relativeMinorRoot: NoteName,
    val relativeMinorSymbol: String,
    val scaleNotes: List<String>,
    val entries: List<ChordFamilyEntry>
)

data class QuizQuestion(
    val id: Int,
    val targetRoot: NoteName,
    val targetQuality: ChordQuality,
    val options: List<ChordQuality>,
    val hintText: String
)

enum class QuizCategory(val label: String, val badge: String) {
    TEORI_NADA("Teori & Susunan Nada", "Kategori 1"),
    CHORD_FAMILY("Chord Family & Relatif", "Kategori 2"),
    HARMONI_KADENS("Harmoni & Kadens", "Bab 1"),
    EAR_TRAINING_AUDIO("Latihan Pendengaran (Audio)", "Kategori 3"),
    PENTATONIC_EXTRA("Akor Pentatonis", "Bab Ekstra")
}

data class BankQuizQuestion(
    val number: Int,
    val category: QuizCategory,
    val prompt: String,
    val options: List<String>, // 4 options: A, B, C, D
    val correctIndex: Int,     // 0=A, 1=B, 2=C, 3=D
    val explanation: String,
    val audioRoot: NoteName? = null,
    val audioQuality: ChordQuality? = null,
    val audioNotesHint: String? = null,
    val audioSequence: List<Pair<NoteName, ChordQuality>>? = null,
    val audioNoteNames: List<String>? = null
) {
    val hasAudioPrompt: Boolean
        get() = (audioRoot != null && audioQuality != null) ||
            !audioSequence.isNullOrEmpty() ||
            !audioNoteNames.isNullOrEmpty()
}

