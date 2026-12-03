package com.example.data

import com.example.model.ChordExamplePreset
import com.example.model.ChordInversion
import com.example.model.ChordQuality
import com.example.model.ComparisonRow
import com.example.model.ComparisonTableData
import com.example.model.LessonChapter
import com.example.model.LessonSection
import com.example.model.ModuleLevel
import com.example.model.NoteName

object CurriculumData {

    val chapters: List<LessonChapter> = listOf(
        // ==================== TINGKAT DASAR ====================
        LessonChapter(
            id = "bab_5_dasar_harmoni",
            chapterNumber = 1,
            level = ModuleLevel.DASAR,
            title = "Dasar-Dasar Harmoni dalam Musik",
            subtitle = "Konsonansi vs disonansi, fungsi T–SD–D, kadens, & progresi akor",
            readingMinutes = 7,
            summaryHighlight = "Harmoni adalah perpaduan dua nada atau lebih yang dibunyikan bersamaan untuk mengiringi dan memperindah melodi. Memahami konsonansi, fungsi Tonic–Subdominant–Dominant, serta kadens membantu siswa merangkai progresi akor yang hidup.",
            keyPoints = listOf(
                "Melodi bergerak horizontal (berurutan), Ritme mengatur ketukan/waktu, sedangkan Harmoni bergerak vertikal (serentak).",
                "Konsonansi terdengar stabil & tenang (Mayor/Minor/Kwint), sedangkan Disonansi terdengar tegang (Tritone/Dom7) dan butuh resolusi.",
                "Fungsi Harmoni: Tonic (I, vi, iii = Rumah), Subdominant (IV, ii = Berangkat), Dominant (V, vii° = Ketegangan pulang).",
                "Kadens berfungsi seperti tanda baca kalimat musik: Authentic (titik '.'), Half (koma ','), Plagal ('Amen'), dan Deceptive ('!')."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Tonic – Subdominant – Dominant & Kadens",
                    body = "Lagu terasa mengalir karena berpindah dari kestabilan Tonic menuju jembatan Subdominant, membangun ketegangan di Dominant, lalu kembali pulang ke Tonic.",
                    formulaBadge = "Tonic (I, vi) → Subdominant (IV, ii) → Dominant (V, V7) → Tonic (I)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Ringkasan 4 Kadens Musik",
                headers = listOf("Kadens", "Pola", "Tanda Baca", "Contoh (Key C)"),
                rows = listOf(
                    ComparisonRow("Authentic", "V → I", "Titik (.)", "G → C"),
                    ComparisonRow("Half", "… → V", "Koma (,)", "C → G"),
                    ComparisonRow("Plagal", "IV → I", "Amen", "F → C"),
                    ComparisonRow("Deceptive", "V → vi", "Seru (!)", "G → Am")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Tonic (C)", NoteName.C, ChordQuality.MAJOR, noteHint = "C - E - G"),
                ChordExamplePreset("Subdominant (F)", NoteName.F, ChordQuality.MAJOR, noteHint = "F - A - C"),
                ChordExamplePreset("Dominant (G7)", NoteName.G, ChordQuality.DOM7, noteHint = "G - B - D - F"),
                ChordExamplePreset("Deceptive (Am)", NoteName.A, ChordQuality.MINOR, noteHint = "A - C - E")
            ),
            proTip = "Gunakan Pemutar Progresi Harmoni di bab ini untuk mencoba langsung progresi Pop Klasik, Doo-Wop, Jazz Turnaround, dan Dramatis!"
        ),

        LessonChapter(
            id = "bab_1_pengertian_akor",
            chapterNumber = 2,
            level = ModuleLevel.DASAR,
            title = "Pengertian Akor (Chord/Akord/Kord)",
            subtitle = "Istilah baku KBBI, perbedaan dengan 'Kunci', & anatomi Triad",
            readingMinutes = 4,
            summaryHighlight = "Akor (atau akord/chord/kord) adalah paduan tiga nada atau lebih yang dimainkan secara bersamaan (atau berurutan/arpeggio) untuk menghasilkan suara yang harmonis. Akor dasar (triad) tersusun dari nada dasar (root), terts (nada ke-3), dan kwint (nada ke-5).",
            keyPoints = listOf(
                "Chord: Istilah asli dalam bahasa Inggris.",
                "Akor / Akord: Kata serapan bahasa Indonesia (dari bahasa Belanda 'akkoord'). Menurut KBBI, ejaan baku yang tepat adalah 'akor' (tanpa huruf 'd').",
                "Kord: Pelafalan/penulisan tidak baku dari cara membaca kata 'chord' dalam bahasa Inggris.",
                "Beda dengan 'Kunci' (Key): Masyarakat awam sering menyebut 'kunci gitar', padahal dalam teori musik, kunci (key) merujuk pada nada dasar atau tangga nada sebuah lagu."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Anatomi Akor Dasar (Triad)",
                    body = "Dalam teori musik, akor dasar (triad) tersusun dari tiga nada yang ditumpuk dari tangga nada: Nada Dasar (Root / ke-1), Terts (nada ke-3), dan Kwint (nada ke-5). Pada tangga nada C Mayor (C–D–E–F–G–A–B), mengambil nada 1, 3, dan 5 menghasilkan C – E – G.",
                    formulaBadge = "Triad = Nada Dasar (1) + Terts (3) + Kwint (5)"
                ),
                LessonSection(
                    heading = "Mengukur Jarak Nada: Laras & Setengah Nada",
                    body = "Materi teori musik di Indonesia sering mengukur interval dengan satuan laras (1 laras = 2 setengah nada / 2 semitone). Jarak dari C ke D adalah 1 laras, sedangkan E ke F dan B ke C hanya berjarak ½ laras (1 setengah nada).",
                    formulaBadge = "1 Laras = 2 Setengah Nada (Semitone)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Perbandingan Istilah & Ejaan",
                headers = listOf("Istilah", "Asal Bahasa", "Status", "Makna Teori"),
                rows = listOf(
                    ComparisonRow("Akor", "Serapan Belanda", "Baku (KBBI)", "Paduan 3+ nada harmonis"),
                    ComparisonRow("Akord", "Serapan Belanda", "Populer harian", "Sama dengan akor"),
                    ComparisonRow("Chord / Kord", "Inggris / Serapan", "Asing / Tak baku", "Sama dengan akor"),
                    ComparisonRow("Kunci (Key)", "Terjemahan Key", "Berbeda makna", "Nada dasar / tangga nada")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("C Mayor", NoteName.C, ChordQuality.MAJOR, noteHint = "C - E - G"),
                ChordExamplePreset("F Mayor", NoteName.F, ChordQuality.MAJOR, noteHint = "F - A - C"),
                ChordExamplePreset("G Mayor", NoteName.G, ChordQuality.MAJOR, noteHint = "G - B - D")
            ),
            proTip = "Tekan 'Putar Serentak' untuk mendengar paduan suara penuh, lalu 'Putar Berurutan' untuk mendengar teknik arpeggio!"
        ),

        LessonChapter(
            id = "bab_2_mayor_minor",
            chapterNumber = 3,
            level = ModuleLevel.DASAR,
            title = "Akor Mayor & Akor Minor",
            subtitle = "Perubahan setengah laras pada terts yang mengubah suasana",
            readingMinutes = 4,
            summaryHighlight = "Akor Mayor menjadi fondasi banyak lagu populer dengan karakter ceria, terang, megah, dan optimis (1–3–5). Akor Minor menurunkan nada tengah (terts) setengah laras menjadi 1–b3–5 sehingga bernuansa sedih, sendu, melankolis, dan serius.",
            keyPoints = listOf(
                "Akor Mayor (Simbol: C): Rumus 1 – 3 – 5, jarak nada 2 laras (4 setengah nada) + 1½ laras (3 setengah nada).",
                "Akor Minor (Simbol: Cm): Rumus 1 – b3 – 5, jarak nada 1½ laras + 2 laras.",
                "Perubahan setengah laras pada terts (E turun menjadi Eb) langsung mengubah karakter lagu dari ceria menjadi sendu.",
                "Pada nada dasar C: Mayor = C – E – G, Minor = C – Eb – G."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Akor Mayor: Ceria, Terang, Megah, Optimis",
                    body = "Akor Mayor adalah akor paling umum yang menjadi fondasi lagu populer. Jarak dari nada ke-1 ke ke-3 adalah 2 laras (4 setengah nada), dan dari ke-3 ke ke-5 adalah 1½ laras (3 setengah nada).",
                    formulaBadge = "Mayor = 1 – 3 – 5 (2 + 1½ laras)"
                ),
                LessonSection(
                    heading = "Akor Minor: Sedih, Sendu, Melankolis, Serius",
                    body = "Akor Minor memiliki nada tengah (terts) yang diturunkan setengah laras dibandingkan akor mayor. Perubahan setengah nada inilah yang secara instan mengubah nuansa ceria menjadi sedih dan mendalam.",
                    formulaBadge = "Minor = 1 – b3 – 5 (1½ + 2 laras)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Mayor vs Minor (Nada Dasar C)",
                headers = listOf("Jenis", "Simbol", "Rumus & Laras", "Karakter Suara"),
                rows = listOf(
                    ComparisonRow("Mayor", "C", "1-3-5 (2 + 1½)", "Ceria, terang, megah"),
                    ComparisonRow("Minor", "Cm", "1-b3-5 (1½ + 2)", "Sedih, sendu, serius")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("C Mayor", NoteName.C, ChordQuality.MAJOR, noteHint = "C - E - G"),
                ChordExamplePreset("C Minor", NoteName.C, ChordQuality.MINOR, noteHint = "C - Eb - G"),
                ChordExamplePreset("A Minor", NoteName.A, ChordQuality.MINOR, noteHint = "A - C - E")
            ),
            proTip = "Dengarkan C lalu Cm secara bergantian dan amati satu tuts tengah yang bergeser turun setengah laras (E ke Eb)."
        ),

        LessonChapter(
            id = "bab_3_dim_aug_power",
            chapterNumber = 4,
            level = ModuleLevel.DASAR,
            title = "Diminished, Augmented & Power Chord",
            subtitle = "Akor tegang (passing chord), misterius, & dyad rock/metal",
            readingMinutes = 5,
            summaryHighlight = "Selain Mayor dan Minor, terdapat akor Diminished (Cdim/C°), Augmented (Caug/C+), serta Power Chord (C5). Dim dan Aug bersifat tidak stabil sebagai jembatan ketegangan, sedangkan Power Chord (1–5) bertenaga dan wajib untuk musik rock dengan distorsi.",
            keyPoints = listOf(
                "Diminished (Cdim / C°): 1 – b3 – b5 (1½ + 1½ laras). Dari akor minor yang kwint-nya diturunkan setengah laras. Tegang, cemas, menggantung, seram.",
                "Augmented (Caug / C+): 1 – 3 – #5 (2 + 2 laras). Dari akor mayor yang kwint-nya dinaikkan setengah laras. Misterius, melayang, penuh kejutan.",
                "Power Chord (C5): 1 – 5 (hanya C – G). Secara teknis adalah dyad (2 nada) tanpa unsur mayor/minor.",
                "Power Chord sangat bertenaga dan tebal; karena tanpa nada ke-3, suaranya tidak berbenturan saat memakai distorsi gitar berat."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Diminished & Augmented sebagai Jembatan Harmoni",
                    body = "Akor Diminished terasa sangat tidak stabil sehingga biasa dipakai sebagai jembatan (passing chord) menuju akor lain. Sementara Akor Augmented juga tidak stabil dan sering digunakan untuk membangun ketegangan sebelum masuk ke bagian reff atau akor berikutnya.",
                    formulaBadge = "Cdim = C–Eb–Gb  |  Caug = C–E–G#"
                ),
                LessonSection(
                    heading = "Power Chord (Akor 5) pada Gitar Rock, Punk & Metal",
                    body = "Secara teknis bukan akor penuh (disebut dyad karena hanya berisi nada ke-1 dan ke-5), tetapi selalu diperlakukan sebagai akor. Wajib dalam musik rock, punk, dan metal terutama dengan efek distorsi gitar karena suaranya bersih, tebal, dan tidak keruh.",
                    formulaBadge = "Power Chord (C5) = 1 – 5 (C – G)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Perbandingan Dim, Aug, & Power Chord",
                headers = listOf("Jenis", "Simbol", "Rumus", "Karakter & Fungsi"),
                rows = listOf(
                    ComparisonRow("Diminished", "Cdim / C°", "1-b3-b5 (1½+1½)", "Tegang, passing chord"),
                    ComparisonRow("Augmented", "Caug / C+", "1-3-#5 (2+2)", "Misterius, menuju reff"),
                    ComparisonRow("Power Chord", "C5", "1-5 (Dyad)", "Tebal, rock/punk/metal")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Cdim", NoteName.C, ChordQuality.DIMINISHED, noteHint = "C - Eb - Gb"),
                ChordExamplePreset("Caug", NoteName.C, ChordQuality.AUGMENTED, noteHint = "C - E - G#"),
                ChordExamplePreset("C5 (Power)", NoteName.C, ChordQuality.POWER_CHORD, noteHint = "C - G"),
                ChordExamplePreset("E5 (Power)", NoteName.E, ChordQuality.POWER_CHORD, noteHint = "E - B")
            ),
            proTip = "Coba lihat diagram fretboard gitar untuk C5 dan E5—hanya memakai 2–3 senar bas yang sangat kuat saat digenjreng!"
        ),

        // ==================== TINGKAT MENENGAH ====================
        LessonChapter(
            id = "bab_4_suspended",
            chapterNumber = 5,
            level = ModuleLevel.MENENGAH,
            title = "Akor Suspended (Sus2 & Sus4)",
            subtitle = "Efek menggantung & antisipasi sebelum resolusi",
            readingMinutes = 4,
            summaryHighlight = "Akor Suspended mengganti nada ke-3 dengan nada ke-2 (Sus2: 1–2–5) atau ke-4 (Sus4: 1–4–5). Karakternya netral, terbuka, dan terasa menggantung sehingga membutuhkan penyelesaian kembali ke akor mayor atau minor.",
            keyPoints = listOf(
                "Csus2: Rumus 1 – 2 – 5 (jarak 1 + 2½ laras) -> C – D – G.",
                "Csus4 (atau Csus): Rumus 1 – 4 – 5 (jarak 2½ + 1 laras) -> C – F – G.",
                "Variasi dinamis: Sering dimainkan bergantian dengan akor utama (C – Csus4 – C – Csus2 – C) agar petikan gitar atau piano tidak monoton.",
                "Efek antisipasi: Sangat sering dipakai sebelum masuk ke reff atau akhir lagu (misal Gsus4 lalu turun ke G sebelum masuk ke C)."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Menciptakan Gerakan Melodi di Dalam Akor",
                    body = "Pada pola populer C – Csus4 – C – Csus2 – C, nada dasar C dan G tetap diam sementara jari tengah bergerak dari E -> F -> E -> D -> E. Teknik sederhana ini langsung membuat iringan lagu terdengar lebih hidup.",
                    formulaBadge = "Csus2 = 1-2-5 (1+2½)  |  Csus4 = 1-4-5 (2½+1)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Sus2 vs Mayor vs Sus4 (Root C)",
                headers = listOf("Simbol", "Rumus", "Jarak Laras", "Contoh Nada"),
                rows = listOf(
                    ComparisonRow("Csus2", "1 – 2 – 5", "1 + 2½", "C – D – G"),
                    ComparisonRow("C", "1 – 3 – 5", "2 + 1½", "C – E – G"),
                    ComparisonRow("Csus4 / Csus", "1 – 4 – 5", "2½ + 1", "C – F – G")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Csus2", NoteName.C, ChordQuality.SUS2, noteHint = "C - D - G"),
                ChordExamplePreset("Csus4", NoteName.C, ChordQuality.SUS4, noteHint = "C - F - G"),
                ChordExamplePreset("Gsus4", NoteName.G, ChordQuality.SUS4, noteHint = "G - C - D")
            ),
            proTip = "Bunyikan Gsus4 lalu G Mayor lalu C Mayor untuk merasakan efek antisipasi sebelum masuk reff!"
        ),

        LessonChapter(
            id = "bab_5_added_tone",
            chapterNumber = 6,
            level = ModuleLevel.MENENGAH,
            title = "Akor Add Tone (Add9, Add11, Add2, Add4)",
            subtitle = "Warna modern & emosional pada musik pop, akustik, dan ballad",
            readingMinutes = 5,
            summaryHighlight = "Akor Add Tone mempertahankan sifat ceria (mayor) atau sedih (minor) yang jelas dari triad-nya, lalu menambahkan nada warna (ke-9, ke-11, ke-2, atau ke-4) sehingga terdengar lebih kaya, modern, dan emosional.",
            keyPoints = listOf(
                "Cadd9 (1–3–5–9 = C–E–G–D) dan Cm(add9) (1–b3–5–9 = C–Eb–G–D).",
                "Cadd11 (1–3–5–11 = C–E–G–F): Contoh populer di gitar adalah Gadd11.",
                "Cadd2 (1–2–3–5 = C–D–E–G) dan Cadd4 (1–3–4–5 = C–E–F–G).",
                "Akor seperti Cadd9 dan Gadd11 sangat populer dalam musik pop, akustik, dan ballad Indonesia maupun mancanegara karena perpindahan jarinya di gitar sangat mudah dan menyentuh."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Mengapa Add Tone Terasa Menyentuh?",
                    body = "Berbeda dengan Sus yang menghapus nada ke-3, akor Add tetap menyimpan nada ke-3 sehingga emosi mayor/minor tetap tegas. Tambahan nada ke-9 atau ke-11 memberi kesan berkilau yang menyentuh hati pendengar.",
                    formulaBadge = "Cadd9 = C–E–G–D  |  Cadd11 = C–E–G–F"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Daftar Lengkap Akor Add Tone (Root C)",
                headers = listOf("Simbol", "Rumus", "Nada Penyusun", "Karakter"),
                rows = listOf(
                    ComparisonRow("Cadd9", "1-3-5-9", "C–E–G–D", "Ceria kaya, modern"),
                    ComparisonRow("Cm(add9)", "1-b3-5-9", "C–Eb–G–D", "Sedih kaya, emosional"),
                    ComparisonRow("Cadd11", "1-3-5-11", "C–E–G–F", "Luas, ballad pop"),
                    ComparisonRow("Cadd2 / Add4", "1-2-3-5 / 1-3-4-5", "C–D–E–G / C–E–F–G", "Rapat, berkilau")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Cadd9", NoteName.C, ChordQuality.ADD9, noteHint = "C-E-G-D"),
                ChordExamplePreset("Cm(add9)", NoteName.C, ChordQuality.MADD9, noteHint = "C-Eb-G-D"),
                ChordExamplePreset("Gadd11", NoteName.G, ChordQuality.ADD11, noteHint = "G-B-D-C"),
                ChordExamplePreset("Cadd2", NoteName.C, ChordQuality.ADD2, noteHint = "C-D-E-G")
            ),
            proTip = "Coba lihat posisi jari Cadd9 dan Gadd11 pada diagram gitar—keduanya mudah dimainkan sebagai variasi pop akustik!"
        ),

        LessonChapter(
            id = "bab_6_seventh_chords",
            chapterNumber = 7,
            level = ModuleLevel.MENENGAH,
            title = "Akor 7th (Seventh Chord)",
            subtitle = "Dominant 7th, Major 7th, dan Minor 7th untuk warna berlapis",
            readingMinutes = 5,
            summaryHighlight = "Akor 7th (seventh chord) adalah akor dasar (triad) yang ditambahkan nada ke-7 dari tangga nadanya sehingga berjumlah empat nada. Suaranya terdengar jauh lebih kaya, berlapis, dan menjadi fondasi utama musik jazz, R&B, blues, soul, dan pop modern.",
            keyPoints = listOf(
                "Dominant 7th (C7): 1 – 3 – 5 – b7 (C–E–G–Bb). Tegang, bluesy, energik, dan terasa sangat ingin berpindah (resolusi) ke akor lain.",
                "Major 7th (Cmaj7 / CM7): 1 – 3 – 5 – 7 (C–E–G–B). Lembut, hangat, romantis, melamun, santai (sering dipakai di jazz/lo-fi).",
                "Minor 7th (Cm7): 1 – b3 – 5 – b7 (C–Eb–G–Bb). Sendu tapi halus, groovy, tidak sesedih akor minor biasa, dan nyaman di telinga."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Tiga Warna Utama Akor 7th",
                    body = "Hanya dengan menambahkan nada ke-7 (baik 7 utuh maupun b7), karakter triad langsung berubah drastis. Dominant 7th menciptakan dorongan pulang (misalnya G7 menuju C), Major 7th terasa melamun santai, dan Minor 7th membuat harmoni minor terasa groovy.",
                    formulaBadge = "C7 (b7) | Cmaj7 (7) | Cm7 (b3 + b7)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Perbandingan Akor 7th (Root C)",
                headers = listOf("Jenis", "Simbol", "Rumus", "Karakter Suara"),
                rows = listOf(
                    ComparisonRow("Dominant 7th", "C7", "1–3–5–b7", "Tegang, bluesy, ingin resolusi"),
                    ComparisonRow("Major 7th", "Cmaj7 / CM7", "1–3–5–7", "Lembut, romantis, jazz/lo-fi"),
                    ComparisonRow("Minor 7th", "Cm7", "1–b3–5–b7", "Sendu halus, groovy, nyaman")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("C7 (Dom7)", NoteName.C, ChordQuality.DOM7, noteHint = "C-E-G-Bb"),
                ChordExamplePreset("Cmaj7", NoteName.C, ChordQuality.MAJ7, noteHint = "C-E-G-B"),
                ChordExamplePreset("Cm7", NoteName.C, ChordQuality.MIN7, noteHint = "C-Eb-G-Bb"),
                ChordExamplePreset("G7 -> C", NoteName.G, ChordQuality.DOM7, noteHint = "G-B-D-F")
            ),
            proTip = "Mainkan G7 lalu Cmaj7 secara berurutan untuk mendengar bagaimana dorongan Dominant 7th terpecahkan dengan hangat!"
        ),

        // ==================== TINGKAT LANJUT ====================
        LessonChapter(
            id = "bab_7_inversi_slash",
            chapterNumber = 8,
            level = ModuleLevel.LANJUT,
            title = "Balikan Akor (Inversi) & Slash Chord",
            subtitle = "Mengubah nada bas agar perpindahan jari dekat & alur bas halus",
            readingMinutes = 5,
            summaryHighlight = "Inversi adalah cara memainkan akor dengan mengubah urutan nada paling bawah (bass) menggunakan anggota akor itu sendiri tanpa mengubah identitas akornya. Dalam notasi populer, hal ini ditulis sebagai Slash Chord seperti C/E atau C/G ('C on G').",
            keyPoints = listOf(
                "Root Position (Posisi Dasar): Nada ke-1 di bawah. Contoh pada C Mayor: C – E – G.",
                "1st Inversion (Balikan ke-1): Nada ke-3 di bawah. Contoh: E – G – C (ditulis C/E).",
                "2nd Inversion (Balikan ke-2): Nada ke-5 di bawah. Contoh: G – C – E (ditulis C/G).",
                "Slash Chord (C/G): Garis miring bukan berarti 'atau', melainkan 'akor C dengan nada bass G', dibaca 'C on G' atau 'C slash G'."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Fungsi Inversi & Slash Chord di Lagu Pop/Balada",
                    body = "Membuat perpindahan posisi jari di piano/gitar menjadi jauh lebih dekat dan menciptakan alur bass yang mengalir halus secara bertahap. Contoh paling klasik adalah progresi C – G/B – Am (alur bas turun mulus: C -> B -> A).",
                    formulaBadge = "C (C–E–G) -> G/B (B–D–G) -> Am (A–C–E)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "3 Posisi Balikan Akor C Mayor",
                headers = listOf("Posisi", "Simbol", "Urutan Nada", "Nada Bass"),
                rows = listOf(
                    ComparisonRow("Root Position", "C", "C – E – G", "C (ke-1)"),
                    ComparisonRow("1st Inversion", "C/E", "E – G – C", "E (ke-3)"),
                    ComparisonRow("2nd Inversion", "C/G", "G – C – E", "G (ke-5)")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("C (Root)", NoteName.C, ChordQuality.MAJOR, ChordInversion.ROOT, "Bas C"),
                ChordExamplePreset("C/E (Balikan 1)", NoteName.C, ChordQuality.MAJOR, ChordInversion.FIRST, "Bas E"),
                ChordExamplePreset("C/G (Balikan 2)", NoteName.C, ChordQuality.MAJOR, ChordInversion.SECOND, "Bas G"),
                ChordExamplePreset("G/B", NoteName.G, ChordQuality.MAJOR, ChordInversion.FIRST, "Bas B")
            ),
            proTip = "Perhatikan tuts berwarna kuning (nada paling kiri/bas) pada diagram piano saat berganti dari C ke C/E dan C/G!"
        ),

        LessonChapter(
            id = "bab_8_extended_chords",
            chapterNumber = 9,
            level = ModuleLevel.LANJUT,
            title = "Extended Chords (9th, 11th, 13th)",
            subtitle = "Kelanjutan tumpukan nada ganjil setelah nada ke-7",
            readingMinutes = 4,
            summaryHighlight = "Extended Chords merupakan kelanjutan tumpukan nada ganjil setelah nada ke-7 (yakni nada ke-9, ke-11, dan ke-13). Dalam praktiknya pada gitar atau piano, beberapa nada tengah (seperti nada ke-5) sering dihilangkan agar jari tetap bisa menjangkau tuts atau senar dengan nyaman.",
            keyPoints = listOf(
                "Kelanjutan nada ganjil: 1 – 3 – 5 – 7 – 9 – 11 – 13.",
                "Nada ke-9 setara dengan nada ke-2 di oktaf atas; nada ke-11 = ke-4 di oktaf atas; nada ke-13 = ke-6 di oktaf atas.",
                "Tips praktik piano & gitar: Nada tengah seperti nada ke-5 sering boleh dilepas (omit 5) agar posisi tangan ergonomis.",
                "Banyak digunakan dalam musik jazz, R&B, gospel, neo-soul, dan big band."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Mengapa Nada ke-5 Sering Dihilangkan?",
                    body = "Jari manusia hanya berjumlah 5 per tangan, sedangkan akor ke-13 secara teori memiliki hingga 7 nada. Karena nada ke-5 tidak menentukan sifat mayor/minor maupun warna 7th/9th, musisi menghilangkan nada ke-5 terlebih dahulu agar akor nyaman ditekan di gitar maupun piano.",
                    formulaBadge = "9th (1-3-5-b7-9) | 11th (+11) | 13th (+13)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Contoh Extended Chords (Root C)",
                headers = listOf("Simbol", "Rumus Lengkap", "Nada Inti", "Karakter"),
                rows = listOf(
                    ComparisonRow("Cmaj9", "1-3-5-7-9", "C-E-G-B-D", "Mewah, luas"),
                    ComparisonRow("C9", "1-3-5-b7-9", "C-E-G-Bb-D", "Funky, groovy"),
                    ComparisonRow("Cm9", "1-b3-5-b7-9", "C-Eb-G-Bb-D", "Halus, lo-fi/R&B"),
                    ComparisonRow("C13", "1-3-5-b7-9-13", "C-E-G-Bb-D-A", "Megah, big band")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Cmaj9", NoteName.C, ChordQuality.MAJ9, noteHint = "C-E-G-B-D"),
                ChordExamplePreset("C9", NoteName.C, ChordQuality.DOM9, noteHint = "C-E-G-Bb-D"),
                ChordExamplePreset("Cm9", NoteName.C, ChordQuality.MIN9, noteHint = "C-Eb-G-Bb-D"),
                ChordExamplePreset("C13", NoteName.C, ChordQuality.DOM13, noteHint = "C-E-G-Bb-D-A")
            ),
            proTip = "Gunakan mode Arpeggio pada Cmaj9 dan C13 agar setiap lapisan tumpukan nada ganjilnya terdengar jernih."
        ),

        // ==================== REFERENSI LENGKAP ====================
        LessonChapter(
            id = "bab_9_chord_family_progresi",
            chapterNumber = 10,
            level = ModuleLevel.REFERENSI,
            title = "Chord Family & Progresi Akor",
            subtitle = "Rumus baku I–ii–iii–IV–V–vi–vii°, mengulik lagu, & transposisi",
            readingMinutes = 5,
            summaryHighlight = "Chord family (keluarga akor / akor diatonis) adalah 7 akor alami dari satu tangga nada dengan pola baku Mayor – Minor – Minor – Mayor – Mayor – Minor – Diminished (I – ii – iii – IV – V – vi – vii°). Semua anggotanya pasti terdengar harmonis saat dimainkan bersama.",
            keyPoints = listOf(
                "Rumus Romawi: Besar (I, IV, V) = Mayor | Kecil (ii, iii, vi) = Minor | Derajat (vii°) = Diminished.",
                "1. Mengulik lagu lebih cepat: Jika lagu di kunci C, 90% akornya berputar di sekitar C, Dm, Em, F, G, dan Am.",
                "2. Membuat lagu sendiri: Acak anggota keluarga, misal pola klasik I – V – vi – IV (di C: C – G – Am – F).",
                "3. Transposisi: Jika nada terlalu tinggi/rendah, pindahkan kolom Romawinya (misal I – vi – IV – V dari C–Am–F–G menjadi G–Em–C–D).",
                "Trik Pop: Akor kolom V (Mayor) sangat sering diubah menjadi Dominant 7th (G -> G7) untuk memperkuat dorongan pulang ke I."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Rumus Dasar & Contoh 5 Nada Dasar Populer",
                    body = "Mengikuti rumus I – ii – iii – IV – V – vi – vii°, Anda bisa langsung menyusun keluarga akor nada dasar mana pun dan melakukan transposisi lagu secara instan tanpa bingung.",
                    formulaBadge = "I – ii – iii – IV – V – vi – vii°"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "5 Nada Dasar Populer (I – vii°)",
                headers = listOf("Key", "I – ii – iii", "IV – V", "vi – vii°"),
                rows = listOf(
                    ComparisonRow("C Mayor", "C – Dm – Em", "F – G", "Am – Bdim"),
                    ComparisonRow("G Mayor", "G – Am – Bm", "C – D", "Em – F#dim"),
                    ComparisonRow("D Mayor", "D – Em – F#m", "G – A", "Bm – C#dim"),
                    ComparisonRow("A Mayor", "A – Bm – C#m", "D – E", "F#m – G#dim"),
                    ComparisonRow("F Mayor", "F – Gm – Am", "Bb – C", "Dm – Edim")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("I (C)", NoteName.C, ChordQuality.MAJOR),
                ChordExamplePreset("V (G7)", NoteName.G, ChordQuality.DOM7),
                ChordExamplePreset("vi (Am)", NoteName.A, ChordQuality.MINOR),
                ChordExamplePreset("IV (F)", NoteName.F, ChordQuality.MAJOR)
            ),
            proTip = "Buka tab 'Chord Family' di bawah untuk mencoba langsung progresi I–V–vi–IV di semua 12 nada dasar!"
        ),

        LessonChapter(
            id = "bab_10_mayor_minor_relatif",
            chapterNumber = 11,
            level = ModuleLevel.REFERENSI,
            title = "Mayor dan Minor Relatif",
            subtitle = "Tanda mula sama, bahan nada sama, berbeda pusat gravitasi",
            readingMinutes = 5,
            summaryHighlight = "Mayor dan minor relatif adalah pasangan tangga nada mayor dan minor yang memiliki tanda mula (key signature), kumpulan nada, serta keluarga akor yang persis sama, tetapi memiliki nada dasar (root / 'rumah') yang berbeda—misalnya C Mayor dan A Minor.",
            keyPoints = listOf(
                "C Mayor (C–D–E–F–G–A–B) dan A Minor (A–B–C–D–E–F–G) tidak punya tanda # atau b, dan punya akor keluarga persis sama.",
                "Perbedaan pusat gravitasi: Lagu selesai stabil di C = C Mayor (ceria); selesai stabil di Am = A Minor (sedih).",
                "Mayor -> Minor Relatif: Hitung 6 langkah ke atas (kolom vi) atau 3 setengah nada ke bawah (contoh: G Mayor -> Em).",
                "Minor -> Mayor Relatif: Hitung 3 setengah nada ke atas (contoh: D -> D# -> E -> F, jadi D Minor <-> F Mayor).",
                "Trik menulis lagu: Bagian verse bernuansa sedih memakai Am, lalu saat masuk reff (chorus) berubah megah memakai C."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Cara Cepat Membaca Tabel untuk Nada Dasar Minor",
                    body = "Anda tidak perlu menghafal tabel terpisah untuk nada dasar minor. Cukup lihat kolom vi (Minor) pada tabel Mayor Relatifnya sebagai titik awal! Contoh: untuk A Minor, lihat baris C sehingga urutan keluarganya adalah Am – Bdim – C – Dm – Em – F – G.",
                    formulaBadge = "A Minor = Mulai dari kolom vi di baris C"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Daftar Pasangan Mayor & Minor Relatif Populer",
                headers = listOf("Mayor", "Minor Relatif", "Jarak", "Akor Keluarga Sama"),
                rows = listOf(
                    ComparisonRow("C Mayor", "A Minor", "-3 semi", "C, Dm, Em, F, G, Am, Bdim"),
                    ComparisonRow("G Mayor", "E Minor", "-3 semi", "G, Am, Bm, C, D, Em, F#dim"),
                    ComparisonRow("D Mayor", "B Minor", "-3 semi", "D, Em, F#m, G, A, Bm, C#dim"),
                    ComparisonRow("A Mayor", "F# Minor", "-3 semi", "A, Bm, C#m, D, E, F#m, G#dim"),
                    ComparisonRow("F Mayor", "D Minor", "-3 semi", "F, Gm, Am, Bb, C, Dm, Edim"),
                    ComparisonRow("Bb Mayor", "G Minor", "-3 semi", "Bb, Cm, Dm, Eb, F, Gm, Adim")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("C (Pusat Mayor)", NoteName.C, ChordQuality.MAJOR),
                ChordExamplePreset("Am (Pusat Minor)", NoteName.A, ChordQuality.MINOR),
                ChordExamplePreset("F (Mayor Relatif)", NoteName.F, ChordQuality.MAJOR),
                ChordExamplePreset("Dm (Minor Relatif)", NoteName.D, ChordQuality.MINOR)
            ),
            proTip = "Coba mainkan Am saat verse dan C saat reff—perubahan mood tanpa mengubah tangga nada!"
        ),

        LessonChapter(
            id = "bab_11_tabel_12_nada",
            chapterNumber = 12,
            level = ModuleLevel.REFERENSI,
            title = "Tabel Lengkap 12 Nada Dasar & Enharmonik",
            subtitle = "Penulisan lazim kres (#) vs mol (b) untuk seluruh 12 nada dasar",
            readingMinutes = 5,
            summaryHighlight = "Beberapa nada memiliki bunyi yang sama tetapi nama berbeda (Enharmonik), seperti C# dengan Db atau F# dengan Gb. Dalam referensi teori musik praktis, dipilih penulisan yang paling lazim dan mudah dibaca (misal Db lebih umum daripada C# untuk menghindari tanda kres ganda).",
            keyPoints = listOf(
                "Nada Enharmonik: Bunyi (Hz) identik tetapi ejaan berbeda tergantung konteks tangga nadanya.",
                "Kunci C#/Db ditulis memakai keluarga Db: Db – Ebm – Fm – Gb – Ab – Bbm – Cdim.",
                "Kunci F#/Gb ditulis memakai keluarga F#: F# – G#m – A#m – B – C# – D#m – E#dim.",
                "Semua rumus interval, inversi, dan ekstensi berlaku universal di seluruh 12 nada dasar."
            ),
            sections = listOf(
                LessonSection(
                    heading = "Catatan Praktis Membaca Tabel 12 Nada",
                    body = "Dalam praktik penulisan notasi, tangga nada Db hanya memakai 5 tanda mol (b), jauh lebih mudah dibaca daripada C# mayor yang membutuhkan 7 tanda kres. Di sisi lain, pada tangga nada F#, nada ke-7 ditulis E# (secara fisik sama dengan tuts F) agar ketujuh huruf tangga nada (F-G-A-B-C-D-E) lengkap.",
                    formulaBadge = "C#/Db -> pakai Db  |  F#/Gb -> pakai F# (vii° = E#dim)"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Ringkasan Kunci Kres (#) & Mol (b)",
                headers = listOf("Key", "I – ii – iii", "IV – V", "vi – vii°"),
                rows = listOf(
                    ComparisonRow("C#/Db", "Db – Ebm – Fm", "Gb – Ab", "Bbm – Cdim"),
                    ComparisonRow("Eb", "Eb – Fm – Gm", "Ab – Bb", "Cm – Ddim"),
                    ComparisonRow("F#/Gb", "F# – G#m – A#m", "B – C#", "D#m – E#dim"),
                    ComparisonRow("Ab", "Ab – Bbm – Cm", "Db – Eb", "Fm – Gdim"),
                    ComparisonRow("Bb", "Bb – Cm – Dm", "Eb – F", "Gm – Adim"),
                    ComparisonRow("B", "B – C#m – D#m", "E – F#", "G#m – A#dim")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Db Mayor", NoteName.C_SHARP, ChordQuality.MAJOR),
                ChordExamplePreset("F# Mayor", NoteName.F_SHARP, ChordQuality.MAJOR),
                ChordExamplePreset("Eb Mayor", NoteName.D_SHARP, ChordQuality.MAJOR),
                ChordExamplePreset("Bb Mayor", NoteName.A_SHARP, ChordQuality.MAJOR)
            ),
            proTip = "Gunakan tombol 'Mode # / b' di tab Eksplorasi untuk melihat perubahan ejaan enharmonik secara langsung!"
        ),

        // ==================== BAB EKSTRA (PALING AKHIR) ====================
        LessonChapter(
            id = ExtraPentatonicModule.EXTRA_CHAPTER_ID,
            chapterNumber = 13,
            level = ModuleLevel.REFERENSI,
            title = "Bab Ekstra: Mengenal Akor & Harmoni Pentatonis",
            subtitle = "5 nada pokok, Pentatonis Mayor/Minor, gamelan Nusantara, & 5 tuts hitam",
            readingMinutes = 6,
            summaryHighlight = "Tangga nada Pentatonis hanya menggunakan 5 nada pokok dalam satu oktaf (tanpa nada ke-4 dan ke-7 diatonis), sehingga akor pentatonis berkarakter terbuka, damai, etnik, dan bebas dari disonansi setengah laras.",
            keyPoints = listOf(
                "Pentatonis Mayor (1–2–3–5–6): Contoh C–D–E–G–A membentuk akor C6/9 (C–E–G–A–D), Csus2, dan C6 yang cerah & hangat.",
                "Pentatonis Minor (1–b3–4–5–b7): Contoh A–C–D–E–G membentuk akor Am7(11) yang groovy untuk blues, rock, & R&B.",
                "Nuansa Nusantara: Jiwa laras Slendro & Pelog pada gamelan Jawa, Sunda, dan Bali.",
                "Simulasi 5 Tuts Hitam Piano: F#–G#–A#–C#–D# langsung membentuk harmoni pentatonis tanpa nada sumbang."
            ),
            sections = listOf(
                LessonSection(
                    heading = ExtraPentatonicModule.DEFINITION_TITLE,
                    body = ExtraPentatonicModule.DEFINITION_BODY_1,
                    formulaBadge = "Pentatonis Mayor: 1–2–3–5–6  |  Minor: 1–b3–4–5–b7"
                )
            ),
            comparisonTable = ComparisonTableData(
                title = "Perbandingan Pentatonis Mayor vs Minor",
                headers = listOf("Jenis", "Rumus", "Contoh Nada", "Akor & Karakter"),
                rows = listOf(
                    ComparisonRow("Mayor", "1–2–3–5–6", "C–D–E–G–A", "C6/9 • Cerah, damai"),
                    ComparisonRow("Minor", "1–b3–4–5–b7", "A–C–D–E–G", "Am7(11) • Groovy, ekspresif"),
                    ComparisonRow("5 Tuts Hitam", "F# Pent Mayor", "F#–G#–A#–C#–D#", "F#6/9 • Harmonis langsung")
                )
            ),
            interactivePresets = listOf(
                ChordExamplePreset("Csus2", NoteName.C, ChordQuality.SUS2, noteHint = "C - D - G"),
                ChordExamplePreset("Cadd9", NoteName.C, ChordQuality.ADD9, noteHint = "C - E - G - D"),
                ChordExamplePreset("Am7", NoteName.A, ChordQuality.MIN7, noteHint = "A - C - E - G"),
                ChordExamplePreset("F# Mayor", NoteName.F_SHARP, ChordQuality.MAJOR, noteHint = "F# - A# - C#")
            ),
            proTip = "Coba tombol 'Putar 5 Tuts Hitam' dan amati bagaimana seluruh 5 tuts hitam menyala bersamaan membentuk akor pentatonis yang merdu!"
        )
    )
}
