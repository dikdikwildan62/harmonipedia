package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.audio.PlaybackMode
import com.example.data.MusicTheoryRepository
import com.example.data.QuizRepository
import com.example.model.BankQuizQuestion
import com.example.model.ChordQuality
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.ui.theme.CorrectGreen
import com.example.ui.theme.IncorrectRed
import com.example.viewmodel.QuizMode

enum class QuizDifficulty(val label: String, val qualities: List<ChordQuality>) {
    DASAR(
        label = "Dasar (5 Jenis)",
        qualities = listOf(
            ChordQuality.MAJOR,
            ChordQuality.MINOR,
            ChordQuality.DIMINISHED,
            ChordQuality.AUGMENTED,
            ChordQuality.SUS4
        )
    ),
    LANJUTAN(
        label = "Menengah (8 Jenis)",
        qualities = listOf(
            ChordQuality.MAJOR,
            ChordQuality.MINOR,
            ChordQuality.DIMINISHED,
            ChordQuality.AUGMENTED,
            ChordQuality.SUS2,
            ChordQuality.SUS4,
            ChordQuality.MAJ7,
            ChordQuality.DOM7
        )
    )
}

@Composable
fun QuizScreen(
    quizMode: QuizMode,
    bankCategoryFilter: QuizCategory?,
    filteredBankQuestions: List<BankQuizQuestion>,
    currentBankQuestion: BankQuizQuestion,
    bankAnswers: Map<Int, Int>,
    bankScorePoints: Int,
    bankCorrectCount: Int,
    // Random Ear Training state
    difficulty: QuizDifficulty,
    currentQuestion: QuizQuestion,
    selectedAnswer: ChordQuality?,
    score: Int,
    streak: Int,
    bestScore: Int,
    answeredCount: Int,
    correctCount: Int,
    playbackState: AudioPlaybackState,
    // Callbacks
    onSelectQuizMode: (QuizMode) -> Unit,
    onSelectBankCategory: (QuizCategory?) -> Unit,
    onSelectBankQuestionNumber: (Int) -> Unit,
    onPlayBankQuestionChord: (BankQuizQuestion) -> Unit,
    onPlayBankQuestionArpeggio: (BankQuizQuestion) -> Unit,
    onSubmitBankAnswer: (Int, Int) -> Unit,
    onNextBankQuestion: () -> Unit,
    onPreviousBankQuestion: () -> Unit,
    onResetBankQuiz: () -> Unit,
    onChangeDifficulty: (QuizDifficulty) -> Unit,
    onPlayPromptBlock: () -> Unit,
    onPlayPromptArpeggio: () -> Unit,
    onSubmitAnswer: (ChordQuality) -> Unit,
    onNextQuestion: () -> Unit,
    onResetQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Automatically play chord audio via AudioEngine.playChord() when an audio question (12-15) appears
    LaunchedEffect(quizMode, currentBankQuestion.number) {
        if (quizMode == QuizMode.BANK_15 && currentBankQuestion.hasAudioPrompt) {
            onPlayBankQuestionChord(currentBankQuestion)
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 680.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kuis & Latihan Audio",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Uji pemahaman teori, chord family, & pendengaran akor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    FilledTonalButton(
                        onClick = {
                            if (quizMode == QuizMode.BANK_15) onResetBankQuiz() else onResetQuiz()
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("quiz_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Ulangi skor sesi",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }

            // Quiz Mode Switcher: Bank Soal (15) vs Latihan Acak
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    QuizMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = mode == quizMode,
                            onClick = { onSelectQuizMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = QuizMode.entries.size
                            ),
                            modifier = Modifier.testTag("quiz_mode_${mode.name.lowercase()}")
                        ) {
                            Text(mode.label, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (quizMode == QuizMode.BANK_15) {
                // ==================== 15-QUESTION CURATED QUIZ ====================
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            FilterChip(
                                selected = bankCategoryFilter == null,
                                onClick = { onSelectBankCategory(null) },
                                label = { Text("Semua (${QuizRepository.allQuestions.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("quiz_cat_all")
                            )
                        }
                        items(QuizCategory.entries) { cat ->
                            val selected = bankCategoryFilter == cat
                            val count = QuizRepository.allQuestions.count { it.category == cat }
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBankCategory(if (selected) null else cat) },
                                label = { Text("${cat.badge}: ${cat.label} ($count)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("quiz_cat_${cat.name.lowercase()}")
                            )
                        }
                    }
                }

                // Bank Scoreboard
                item {
                    val totalQuestions = QuizRepository.allQuestions.size
                    val answeredTotal = bankAnswers.size
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatBadge(
                                label = "Terjawab",
                                value = "$answeredTotal/$totalQuestions",
                                accent = MaterialTheme.colorScheme.primary
                            )
                            StatBadge(
                                label = "Benar",
                                value = "$bankCorrectCount",
                                accent = CorrectGreen
                            )
                            StatBadge(
                                label = "Skor",
                                value = "$bankScorePoints",
                                accent = MaterialTheme.colorScheme.tertiary
                            )
                            StatBadge(
                                label = "Rekor",
                                value = "$bestScore",
                                accent = MaterialTheme.colorScheme.secondary,
                                showTrophy = true
                            )
                        }
                    }
                }

                // Question Number Navigator Pills
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(filteredBankQuestions, key = { it.number }) { q ->
                            val isCurrent = q.number == currentBankQuestion.number
                            val userChoice = bankAnswers[q.number]
                            val pillBg = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                userChoice == q.correctIndex -> CorrectGreen.copy(alpha = 0.22f)
                                userChoice != null -> IncorrectRed.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val pillTxt = when {
                                isCurrent -> MaterialTheme.colorScheme.onPrimary
                                userChoice == q.correctIndex -> CorrectGreen
                                userChoice != null -> IncorrectRed
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(pillBg)
                                    .clickable { onSelectBankQuestionNumber(q.number) }
                                    .testTag("bank_q_pill_${q.number}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${q.number}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = pillTxt
                                )
                            }
                        }
                    }
                }

                // Active Question Card
                item {
                    val selectedOptionIdx = bankAnswers[currentBankQuestion.number]
                    val isAnswered = selectedOptionIdx != null
                    val isCorrect = selectedOptionIdx == currentBankQuestion.correctIndex

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = "Soal #${currentBankQuestion.number} • ${currentBankQuestion.category.label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    if (currentBankQuestion.hasAudioPrompt) {
                                        Icon(
                                            imageVector = if (playbackState.mode != PlaybackMode.IDLE) {
                                                Icons.Rounded.GraphicEq
                                            } else {
                                                Icons.Rounded.VolumeUp
                                            },
                                            contentDescription = "Soal Audio",
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = currentBankQuestion.prompt,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                // Audio Controls for Questions 12-15 connected to AudioEngine.playChord()
                                if (currentBankQuestion.hasAudioPrompt) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { onPlayBankQuestionChord(currentBankQuestion) },
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .height(48.dp)
                                                .testTag("bank_play_sound_button"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaterialTheme.colorScheme.secondary,
                                                contentColor = MaterialTheme.colorScheme.onSecondary
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.VolumeUp,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Putar Suara Soal")
                                        }

                                        FilledTonalButton(
                                            onClick = { onPlayBankQuestionArpeggio(currentBankQuestion) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                                .testTag("bank_play_arpeggio_button"),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.QueueMusic,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                if (!currentBankQuestion.audioSequence.isNullOrEmpty()) {
                                                    "Lambat"
                                                } else {
                                                    "Arpeggio"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // A, B, C, D Answer Choices
                        val optionLetters = listOf("A", "B", "C", "D")
                        currentBankQuestion.options.forEachIndexed { idx, optionText ->
                            val isOptionSelected = selectedOptionIdx == idx
                            val isOptionCorrect = currentBankQuestion.correctIndex == idx

                            val bgColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isOptionCorrect -> CorrectGreen.copy(alpha = 0.16f)
                                isOptionSelected -> IncorrectRed.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            }
                            val borderColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                                isOptionCorrect -> CorrectGreen
                                isOptionSelected -> IncorrectRed
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isAnswered) {
                                        onSubmitBankAnswer(currentBankQuestion.number, idx)
                                    }
                                    .testTag("bank_option_${optionLetters[idx]}"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    width = if (isAnswered && (isOptionCorrect || isOptionSelected)) 2.dp else 1.dp,
                                    color = borderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 13.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isAnswered && isOptionCorrect -> CorrectGreen
                                                    isAnswered && isOptionSelected -> IncorrectRed
                                                    else -> MaterialTheme.colorScheme.primaryContainer
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = optionLetters[idx],
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isAnswered && (isOptionCorrect || isOptionSelected)) {
                                                Color.White
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = optionText,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f)
                                    )

                                    if (isAnswered) {
                                        when {
                                            isOptionCorrect -> Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Jawaban benar",
                                                tint = CorrectGreen
                                            )
                                            isOptionSelected -> Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Jawaban salah",
                                                tint = IncorrectRed
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Explanation Card
                        AnimatedVisibility(visible = isAnswered) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = if (isCorrect) CorrectGreen.copy(alpha = 0.13f) else IncorrectRed.copy(alpha = 0.11f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isCorrect) CorrectGreen.copy(alpha = 0.5f) else IncorrectRed.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = if (isCorrect) CorrectGreen else IncorrectRed,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isCorrect) {
                                                "Jawaban Benar! (+10 Poin)"
                                            } else {
                                                "Kurang Tepat — Jawaban: ${optionLetters[currentBankQuestion.correctIndex]}"
                                            },
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isCorrect) CorrectGreen else IncorrectRed
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = currentBankQuestion.explanation,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        // Prev / Next Footer Navigation
                        val curIdx = filteredBankQuestions.indexOfFirst { it.number == currentBankQuestion.number }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPreviousBankQuestion,
                                enabled = curIdx > 0,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("bank_prev_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Sebelumnya")
                            }

                            Button(
                                onClick = onNextBankQuestion,
                                enabled = curIdx < filteredBankQuestions.lastIndex,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("bank_next_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Berikutnya")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Summary Banner if all questions are completed
                        val totalBankCount = QuizRepository.allQuestions.size
                        if (bankAnswers.size == totalBankCount) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Semua $totalBankCount Soal Selesai!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                        Text(
                                            text = "Skor akhir: $bankScorePoints / ${totalBankCount * 10} ($bankCorrectCount dari $totalBankCount benar).",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // ==================== RANDOM EAR TRAINING GENERATOR ====================
                val isAnswered = selectedAnswer != null
                val isCorrect = selectedAnswer == currentQuestion.targetQuality
                val accuracy = if (answeredCount > 0) (correctCount * 100) / answeredCount else 0
                val targetVoicing = MusicTheoryRepository.buildChordVoicing(
                    root = currentQuestion.targetRoot,
                    quality = currentQuestion.targetQuality
                )

                item {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        QuizDifficulty.entries.forEachIndexed { index, diff ->
                            SegmentedButton(
                                selected = diff == difficulty,
                                onClick = { onChangeDifficulty(diff) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = QuizDifficulty.entries.size
                                ),
                                modifier = Modifier.testTag("quiz_diff_${diff.name.lowercase()}")
                            ) {
                                Text(diff.label, style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 10.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatBadge(label = "Skor", value = "$score", accent = MaterialTheme.colorScheme.primary)
                            StatBadge(label = "Streak", value = "${streak}x", accent = MaterialTheme.colorScheme.secondary)
                            StatBadge(label = "Akurasi", value = "$accuracy%", accent = MaterialTheme.colorScheme.tertiary)
                            StatBadge(
                                label = "Rekor",
                                value = "$bestScore",
                                accent = MaterialTheme.colorScheme.secondary,
                                showTrophy = true
                            )
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (playbackState.mode != PlaybackMode.IDLE) {
                                        Icons.Rounded.GraphicEq
                                    } else {
                                        Icons.Rounded.Hearing
                                    },
                                    contentDescription = "Ikon Ear Training",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = if (isAnswered) {
                                    "Akor Soal: ${targetVoicing.symbol}"
                                } else {
                                    "Dengarkan & Tebak Jenis Akornya!"
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isAnswered) {
                                    "Nada penyusun: ${targetVoicing.notes.joinToString(" - ") { it.noteName.displayLabel() }}"
                                } else {
                                    "Nada dasar soal: ${currentQuestion.targetRoot.displayLabel()} • Perhatikan karakternya"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = onPlayPromptBlock,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("quiz_play_block_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Putar Suara Soal")
                                }

                                FilledTonalButton(
                                    onClick = onPlayPromptArpeggio,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("quiz_play_arpeggio_button"),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.QueueMusic,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Arpeggio")
                                }
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Pilih Jawabanmu:",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        currentQuestion.options.forEach { option ->
                            val isOptionSelected = selectedAnswer == option
                            val isOptionTarget = currentQuestion.targetQuality == option

                            val bgColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.surface
                                isOptionTarget -> CorrectGreen.copy(alpha = 0.16f)
                                isOptionSelected -> IncorrectRed.copy(alpha = 0.16f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                            }
                            val borderColor = when {
                                !isAnswered -> MaterialTheme.colorScheme.outlineVariant
                                isOptionTarget -> CorrectGreen
                                isOptionSelected -> IncorrectRed
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable(enabled = !isAnswered) { onSubmitAnswer(option) }
                                    .testTag("quiz_option_${option.id}"),
                                shape = RoundedCornerShape(16.dp),
                                color = bgColor,
                                border = BorderStroke(
                                    if (isAnswered && (isOptionTarget || isOptionSelected)) 2.dp else 1.dp,
                                    borderColor
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "Rumus: ${option.intervalLabels.joinToString(" - ")} • ${option.moodCharacter}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (isAnswered) {
                                        when {
                                            isOptionTarget -> Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Jawaban benar",
                                                tint = CorrectGreen
                                            )
                                            isOptionSelected -> Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Jawaban salah",
                                                tint = IncorrectRed
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    AnimatedVisibility(visible = isAnswered) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isCorrect) CorrectGreen.copy(alpha = 0.14f) else IncorrectRed.copy(alpha = 0.12f),
                            border = BorderStroke(
                                1.dp,
                                if (isCorrect) CorrectGreen.copy(alpha = 0.5f) else IncorrectRed.copy(alpha = 0.5f)
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = if (isCorrect) "Tepat Sekali! (+10 Poin)" else "Hampir Tepat!",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isCorrect) CorrectGreen else IncorrectRed
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${targetVoicing.symbol} adalah akor ${currentQuestion.targetQuality.displayName} dengan karakter '${currentQuestion.targetQuality.moodCharacter}'. ${currentQuestion.targetQuality.description}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = onNextQuestion,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("quiz_next_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text("Soal Berikutnya")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    accent: Color,
    showTrophy: Boolean = false
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (showTrophy) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = accent
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
