package com.example.data

import com.example.model.BankQuizQuestion
import com.example.model.ChordQuality
import com.example.model.NoteName
import com.example.model.QuizCategory

object QuizDatabase {

    val questions: List<BankQuizQuestion> = listOf(
        // ==================== KATEGORI 1: TEORI & SUSUNAN NADA ====================
        BankQuizQuestion(
            number = 1,
            category = QuizCategory.TEORI_NADA,
            prompt = "Apa perbedaan utama antara akor C Mayor dan C Minor?",
            options = listOf(
                "Nada dasarnya (C) diturunkan setengah laras",
                "Nada ke-3 (E) diturunkan setengah laras menjadi E♭",
                "Nada ke-5 (G) dinaikkan setengah laras menjadi G♯",
                "Ditambahkan nada ke-7 di bagian akhir"
            ),
            correctIndex = 1,
            explanation = "Perubahan nada tengah (terts) dari E ke E♭ mengubah nuansa akor dari ceria menjadi sedih."
        ),
        BankQuizQuestion(
            number = 2,
            category = QuizCategory.TEORI_NADA,
            prompt = "Pada akor suspended (seperti Csus4), nada manakah yang dihilangkan dari akor dasar?",
            options = listOf(
                "Nada ke-1 (Root)",
                "Nada ke-3 (Terts)",
                "Nada ke-5 (Kwint)",
                "Nada ke-7"
            ),
            correctIndex = 1,
            explanation = "Akor sus mengganti nada ke-3 dengan nada ke-2 (sus2) atau ke-4 (sus4), sehingga suaranya terasa netral dan menggantung."
        ),
        BankQuizQuestion(
            number = 3,
            category = QuizCategory.TEORI_NADA,
            prompt = "Manakah susunan nada yang tepat untuk akor Cadd9?",
            options = listOf(
                "C – D – G",
                "C – E – G – B♭ – D",
                "C – E – G – D",
                "C – E♭ – G – D"
            ),
            correctIndex = 2,
            explanation = "Akor add9 mempertahankan akor dasar C mayor (C–E–G) dan menambahkan nada ke-9 (D) tanpa menyertakan nada ke-7."
        ),
        BankQuizQuestion(
            number = 4,
            category = QuizCategory.TEORI_NADA,
            prompt = "Jenis akor 7th manakah yang memiliki karakter suara tegang, bluesy, dan sangat mendorong untuk berpindah ke akor lain?",
            options = listOf(
                "Major 7th (Cmaj7)",
                "Minor 7th (Cm7)",
                "Dominant 7th (C7)",
                "Diminished 7th (Cdim7)"
            ),
            correctIndex = 2,
            explanation = "Akor Dominant 7th memiliki interval 1 – 3 – 5 – ♭7 yang menciptakan ketegangan alami menuju akor tujuan."
        ),
        BankQuizQuestion(
            number = 5,
            category = QuizCategory.TEORI_NADA,
            prompt = "Apa arti dari simbol garis miring pada slash chord C/G?",
            options = listOf(
                "Boleh memilih antara memainkan akor C atau akor G",
                "Akor C mayor yang dimainkan dengan nada G sebagai bass (nada terendah)",
                "Perpindahan cepat dari akor C ke akor G",
                "Akor C mayor ditambah nada G♯"
            ),
            correctIndex = 1,
            explanation = "Slash chord merupakan bentuk balikan (inversion) atau variasi nada bass untuk membuat perpindahan antar-akor lebih mulus."
        ),
        BankQuizQuestion(
            number = 6,
            category = QuizCategory.TEORI_NADA,
            prompt = "Akor manakah yang hanya terdiri dari nada ke-1 dan ke-5 sehingga sering dipakai pada gitar berdistorsi di musik rock?",
            options = listOf(
                "Augmented Chord",
                "Power Chord (Akor 5)",
                "Quartal Chord",
                "Altered Chord"
            ),
            correctIndex = 1,
            explanation = "Tanpa nada ke-3, Power Chord (misal: C5) menghasilkan suara yang tebal, bersih, dan bertenaga saat terkena distorsi."
        ),

        // ==================== KATEGORI 2: CHORD FAMILY & TANGGA NADA RELATIF ====================
        BankQuizQuestion(
            number = 7,
            category = QuizCategory.CHORD_FAMILY,
            prompt = "Dalam rumus chord family tangga nada mayor (I – ii – iii – IV – V – vi – vii°), akor pada urutan ke-2 (ii) dan ke-6 (vi) berjenis...",
            options = listOf(
                "Mayor",
                "Minor",
                "Diminished",
                "Augmented"
            ),
            correctIndex = 1,
            explanation = "Pola baku keluarga akor mayor adalah Mayor – Minor – Minor – Mayor – Mayor – Minor – Diminished."
        ),
        BankQuizQuestion(
            number = 8,
            category = QuizCategory.CHORD_FAMILY,
            prompt = "Jika sebuah lagu dimainkan pada nada dasar G Mayor, manakah daftar akor yang termasuk ke dalam chord family-nya?",
            options = listOf(
                "G – Am – Bm – C – D – Em – F♯dim",
                "G – A – Bm – C – D – Em – Fdim",
                "G – Am – B – C – Dm – Em – F♯dim",
                "G – Gm – Am – C – D – Em – F♯dim"
            ),
            correctIndex = 0,
            explanation = "Tangga nada G Mayor memiliki 1 tanda kres (F♯), sehingga akor ketujuhnya adalah F♯dim dan akor ketiganya Bm."
        ),
        BankQuizQuestion(
            number = 9,
            category = QuizCategory.CHORD_FAMILY,
            prompt = "Pasangan minor relatif dari tangga nada F Mayor adalah...",
            options = listOf(
                "A Minor",
                "E Minor",
                "D Minor",
                "G Minor"
            ),
            correctIndex = 2,
            explanation = "Nada ke-6 dari tangga nada F Mayor (F – G – A – B♭ – C – D) adalah D, sehingga minor relatifnya adalah D Minor."
        ),
        BankQuizQuestion(
            number = 10,
            category = QuizCategory.CHORD_FAMILY,
            prompt = "Mengapa tangga nada C Mayor dan A Minor disebut sebagai pasangan relatif?",
            options = listOf(
                "Karena nada dasarnya sama-sama dimulai dari huruf C",
                "Karena keduanya memiliki susunan 7 nada dan keluarga akor yang persis sama",
                "Karena keduanya selalu dimainkan dengan tempo yang sama",
                "Karena A Minor adalah versi balikan dari C Mayor"
            ),
            correctIndex = 1,
            explanation = "Keduanya tidak memiliki tanda kres maupun mol (sama-sama menggunakan nada C–D–E–F–G–A–B), hanya pusat nadanya saja yang berbeda."
        ),
        BankQuizQuestion(
            number = 11,
            category = QuizCategory.CHORD_FAMILY,
            prompt = "Teknik menyisipkan akor Fm (F minor) ke dalam progresi lagu bernada dasar C Mayor (C – F – Fm – C) disebut sebagai...",
            options = listOf(
                "Power Chord",
                "Chord Inversion",
                "Borrowed Chord (Akor Pinjaman)",
                "Arpeggio"
            ),
            correctIndex = 2,
            explanation = "Akor Fm \"dipinjam\" dari tangga nada paralelnya (C Minor) untuk memberikan kejutan emosional yang menyentuh."
        ),

        // ==================== KATEGORI 3: LATIHAN PENDENGARAN (EAR TRAINING AUDIO) ====================
        BankQuizQuestion(
            number = 12,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan bunyi akor berikut! Nuansa apa yang paling tepat menggambarkan akor ini?",
            options = listOf(
                "Sedih dan melankolis",
                "Tegang dan menyeramkan",
                "Ceria, terang, dan stabil (Mayor)",
                "Menggantung dan belum selesai"
            ),
            correctIndex = 2,
            explanation = "Audio memutar akor C Mayor (C – E – G) dengan rumus 1 – 3 – 5 yang berkarakter ceria, terang, dan stabil.",
            audioRoot = NoteName.C,
            audioQuality = ChordQuality.MAJOR,
            audioNotesHint = "C – E – G"
        ),
        BankQuizQuestion(
            number = 13,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan bunyi akor yang terdengar tegang dan cemas ini. Jenis akor apakah ini?",
            options = listOf(
                "Mayor",
                "Minor",
                "Diminished",
                "Suspended 2"
            ),
            correctIndex = 2,
            explanation = "Audio memutar akor C Diminished (C – E♭ – G♭) dengan rumus 1 – ♭3 – ♭5 yang memiliki interval tritone penuh ketegangan.",
            audioRoot = NoteName.C,
            audioQuality = ChordQuality.DIMINISHED,
            audioNotesHint = "C – E♭ – G♭"
        ),
        BankQuizQuestion(
            number = 14,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan bunyi akor berikut yang terasa terbuka dan \"menggantung\" (seperti meminta penyelesaian ke akor C). Akor apakah ini?",
            options = listOf(
                "C Augmented",
                "C Suspended 4 (Csus4)",
                "C Minor 7",
                "C Diminished"
            ),
            correctIndex = 1,
            explanation = "Audio memutar akor Csus4 (C – F – G) dengan rumus 1 – 4 – 5; nada F (ke-4) memberi rasa menggantung sebelum turun ke E (C Mayor).",
            audioRoot = NoteName.C,
            audioQuality = ChordQuality.SUS4,
            audioNotesHint = "C – F – G"
        ),
        BankQuizQuestion(
            number = 15,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan bunyi 4 nada yang terdengar lembut, hangat, dan romantis (sering dipakai di musik jazz/lo-fi) ini. Akor apakah ini?",
            options = listOf(
                "Dominant 7th (C7)",
                "Major 7th (Cmaj7)",
                "Power Chord (C5)",
                "Diminished (Cdim)"
            ),
            correctIndex = 1,
            explanation = "Audio memutar akor Cmaj7 (C – E – G – B) dengan rumus 1 – 3 – 5 – 7 yang menghasilkan warna hangat, lembut, dan jazzy.",
            audioRoot = NoteName.C,
            audioQuality = ChordQuality.MAJ7,
            audioNotesHint = "C – E – G – B"
        ),

        // ==================== BAB 5: HARMONI, FUNGSI & KADENS (SOAL 16-20) ====================
        BankQuizQuestion(
            number = 16,
            category = QuizCategory.HARMONI_KADENS,
            prompt = "Dalam fungsi harmoni diatonis, kelompok akor manakah yang berperan sebagai \"Rumah\" (stabil dan tidak menuntut perpindahan)?",
            options = listOf(
                "Dominant (V, V7, vii°)",
                "Subdominant (IV, ii)",
                "Tonic (I, vi, iii)",
                "Diminished Passing"
            ),
            correctIndex = 2,
            explanation = "Fungsi Tonic (seperti C atau Am pada kunci C) memberikan rasa stabil, tenang, dan menjadi titik awal maupun tempat pulang."
        ),
        BankQuizQuestion(
            number = 17,
            category = QuizCategory.HARMONI_KADENS,
            prompt = "Kadens manakah yang diibaratkan sebagai tanda koma (,) karena kalimat musik berhenti di akor V dan terasa menggantung?",
            options = listOf(
                "Authentic Cadence (V → I)",
                "Half Cadence (… → V)",
                "Plagal Cadence (IV → I)",
                "Deceptive Cadence (V → vi)"
            ),
            correctIndex = 1,
            explanation = "Half Cadence berhenti pada akor Dominant (misal C → G), sehingga memberi efek bertanya atau jeda koma sebelum kalimat berlanjut."
        ),
        BankQuizQuestion(
            number = 18,
            category = QuizCategory.HARMONI_KADENS,
            prompt = "Perpindahan akor F → C (IV → I) pada nada dasar C Mayor dikenal sebagai \"Amen Cadence\" dengan nama...",
            options = listOf(
                "Plagal Cadence",
                "Deceptive Cadence",
                "Half Cadence",
                "Authentic Cadence"
            ),
            correctIndex = 0,
            explanation = "Plagal Cadence (IV → I) menghasilkan penyelesaian yang lembut, hangat, dan damai sehingga sering dipakai pada akhir lagu rohani (\"A-men\")."
        ),
        BankQuizQuestion(
            number = 19,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan rangkaian 2 akor berikut (V → I)! Kadens apakah yang baru saja diputar?",
            options = listOf(
                "Half Cadence (koma, menggantung)",
                "Deceptive Cadence (kejutan ke minor)",
                "Authentic Cadence (titik, selesai tegas)",
                "Dissonant Tritone"
            ),
            correctIndex = 2,
            explanation = "Audio memutar G → C (V → I), yaitu Authentic Cadence yang terdengar mantap dan tegas seperti tanda titik (.) di akhir kalimat.",
            audioSequence = listOf(
                NoteName.G to ChordQuality.MAJOR,
                NoteName.C to ChordQuality.MAJOR
            ),
            audioNotesHint = "G → C (V → I)"
        ),
        BankQuizQuestion(
            number = 20,
            category = QuizCategory.EAR_TRAINING_AUDIO,
            prompt = "Dengarkan rangkaian 2 akor berikut! Terasa berhenti menggantung seperti tanda koma (,). Kadens apakah ini?",
            options = listOf(
                "Authentic Cadence (G → C)",
                "Half Cadence (C → G)",
                "Plagal Cadence (F → C)",
                "Deceptive Cadence (G → Am)"
            ),
            correctIndex = 1,
            explanation = "Audio memutar C → G (I → V), yaitu Half Cadence yang berhenti di akor Dominant (G) sehingga terasa menggantung dan belum selesai.",
            audioSequence = listOf(
                NoteName.C to ChordQuality.MAJOR,
                NoteName.G to ChordQuality.MAJOR
            ),
            audioNotesHint = "C → G (I → V)"
        ),

        // ==================== BAB EKSTRA: AKOR PENTATONIS (SOAL 21-23) ====================
        BankQuizQuestion(
            number = 21,
            category = QuizCategory.PENTATONIC_EXTRA,
            prompt = "Berapakah jumlah nada pokok dalam tangga nada/akor Pentatonis, dan nada diatonis ke berapakah yang dihilangkan?",
            options = listOf(
                "5 nada, menghilangkan nada ke-2 dan ke-6",
                "5 nada, menghilangkan nada ke-4 dan ke-7",
                "6 nada, menghilangkan nada ke-7",
                "4 nada, menghilangkan nada ke-3 dan ke-5"
            ),
            correctIndex = 1,
            explanation = "Pentatonis (penta = lima, tone = nada) memakai 5 nada dengan membuang nada ke-4 dan ke-7 diatonis agar terhindar dari ketegangan disonansi setengah laras."
        ),
        BankQuizQuestion(
            number = 22,
            category = QuizCategory.PENTATONIC_EXTRA,
            prompt = "Manakah susunan nada yang tepat untuk akor C Pentatonis Mayor (C6/9) dan bagaimana nuansa suaranya?",
            options = listOf(
                "C – E♭ – G – B♭ (tegang dan gelap)",
                "C – D – E – G – A (cerah, hangat, damai, dan mengambang indah)",
                "C – F – G – B (menggantung dan gelisah)",
                "C – E – G♯ – B (misterius dan tajam)"
            ),
            correctIndex = 1,
            explanation = "C Pentatonis Mayor (rumus 1 – 2 – 3 – 5 – 6) tersusun dari C – D – E – G – A (C6/9) yang menghasilkan suara cerah, terbuka, hangat, dan damai."
        ),
        BankQuizQuestion(
            number = 23,
            category = QuizCategory.PENTATONIC_EXTRA,
            prompt = "Dengarkan bunyi 5 tuts hitam piano yang membentuk akor F♯ Pentatonis ini! Karakter suara apa yang paling tepat menggambarkannya?",
            options = listOf(
                "Tegang dan menyeramkan karena benturan setengah laras",
                "Terbuka, damai, harmonis, dan bernuansa etnik/pentatonis",
                "Berat dan kasar seperti power chord berdistorsi",
                "Sangat sedih dan gelap seperti diminished 7th"
            ),
            correctIndex = 1,
            explanation = "Menekan 5 tuts hitam piano (F♯ – G♯ – A♯ – C♯ – D♯) otomatis membentuk akor pentatonis mayor yang terbuka, damai, dan bernuansa etnik tanpa nada sumbang.",
            audioNoteNames = listOf("F#4", "G#4", "A#4", "C#5", "D#5"),
            audioNotesHint = "F♯ – G♯ – A♯ – C♯ – D♯ (5 Tuts Hitam)"
        )
    )
}
