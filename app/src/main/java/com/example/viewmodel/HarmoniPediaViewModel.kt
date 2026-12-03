package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.audio.AudioPlaybackState
import com.example.data.CurriculumData
import com.example.data.MusicTheoryRepository
import com.example.data.PreferencesRepository
import com.example.data.QuizRepository
import com.example.data.UserProgressPrefs
import com.example.model.BankQuizQuestion
import com.example.model.ChordInversion
import com.example.model.ChordQuality
import com.example.model.ChordVoicing
import com.example.model.LessonChapter
import com.example.model.NoteName
import com.example.model.QuizCategory
import com.example.model.QuizQuestion
import com.example.ui.screens.QuizDifficulty
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BottomNavTab(val label: String) {
    BERANDA("Beranda"),
    EKSPLORASI("Eksplorasi"),
    CHORD_FAMILY("Chord Family"),
    KUIS("Kuis")
}

enum class QuizMode(val label: String) {
    BANK_15("Bank Soal (23)"),
    EAR_TRAINING_ACAK("Latihan Acak")
}

data class HarmoniPediaUiState(
    val showSplash: Boolean = true,
    val activeTab: BottomNavTab = BottomNavTab.BERANDA,
    val selectedChapter: LessonChapter? = null,
    // Explorer state
    val explorerRoot: NoteName = NoteName.C,
    val explorerQuality: ChordQuality = ChordQuality.MAJOR,
    val explorerInversion: ChordInversion = ChordInversion.ROOT,
    val explorerPreferFlat: Boolean = false,
    // Chord family state
    val familyRoot: NoteName = NoteName.C,
    // Quiz mode & 15-question bank state
    val quizMode: QuizMode = QuizMode.BANK_15,
    val bankCategoryFilter: QuizCategory? = null,
    val currentBankNumber: Int = 1,
    val bankAnswers: Map<Int, Int> = emptyMap(),
    // Random Ear Training state
    val quizDifficulty: QuizDifficulty = QuizDifficulty.DASAR,
    val currentQuestion: QuizQuestion = generateQuizQuestion(1, QuizDifficulty.DASAR),
    val selectedQuizAnswer: ChordQuality? = null,
    val quizScore: Int = 0,
    val quizStreak: Int = 0,
    val quizAnsweredCount: Int = 0,
    val quizCorrectCount: Int = 0
) {
    val explorerVoicing: ChordVoicing
        get() = MusicTheoryRepository.buildChordVoicing(
            root = explorerRoot,
            quality = explorerQuality,
            inversion = explorerInversion,
            preferFlat = explorerPreferFlat
        )

    val filteredBankQuestions: List<BankQuizQuestion>
        get() = QuizRepository.getQuestions(bankCategoryFilter)

    val currentBankQuestion: BankQuizQuestion
        get() = filteredBankQuestions.firstOrNull { it.number == currentBankNumber }
            ?: filteredBankQuestions.first()

    val bankScorePoints: Int
        get() = bankAnswers.entries.count { (qNum, selectedIdx) ->
            val q = QuizRepository.getQuestionByNumber(qNum)
            q != null && selectedIdx == q.correctIndex
        } * 10

    val bankCorrectCount: Int
        get() = bankAnswers.entries.count { (qNum, selectedIdx) ->
            val q = QuizRepository.getQuestionByNumber(qNum)
            q != null && selectedIdx == q.correctIndex
        }
}

private fun generateQuizQuestion(id: Int, difficulty: QuizDifficulty): QuizQuestion {
    val pool = difficulty.qualities
    val targetQuality = pool.random()
    val targetRoot = NoteName.entries.random()
    val options = if (difficulty == QuizDifficulty.DASAR) {
        pool
    } else {
        val distractors = pool.filter { it != targetQuality }.shuffled().take(3)
        (distractors + targetQuality).shuffled()
    }
    return QuizQuestion(
        id = id,
        targetRoot = targetRoot,
        targetQuality = targetQuality,
        options = options,
        hintText = targetQuality.moodCharacter
    )
}

class HarmoniPediaViewModel(application: Application) : AndroidViewModel(application) {

    private val audioEngine = AudioEngine()
    private val prefsRepo = PreferencesRepository(application.applicationContext)
    private var progressionJob: Job? = null

    val chapters: List<LessonChapter> = CurriculumData.chapters
    val allBankQuestions: List<BankQuizQuestion> = QuizRepository.allQuestions

    val playbackState: StateFlow<AudioPlaybackState> = audioEngine.playbackState

    val userPrefs: StateFlow<UserProgressPrefs> = prefsRepo.userProgress
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = UserProgressPrefs()
        )

    private val _uiState = MutableStateFlow(HarmoniPediaUiState())
    val uiState: StateFlow<HarmoniPediaUiState> = _uiState.asStateFlow()

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: BottomNavTab) {
        progressionJob?.cancel()
        audioEngine.stop()
        _uiState.update { it.copy(activeTab = tab, selectedChapter = null) }
    }

    fun openChapter(chapter: LessonChapter) {
        progressionJob?.cancel()
        audioEngine.stop()
        _uiState.update { it.copy(selectedChapter = chapter) }
    }

    fun closeChapter() {
        progressionJob?.cancel()
        audioEngine.stop()
        _uiState.update { it.copy(selectedChapter = null) }
    }

    fun openNextChapter(currentChapter: LessonChapter) {
        val currentIdx = chapters.indexOfFirst { it.id == currentChapter.id }
        if (currentIdx in 0 until chapters.lastIndex) {
            openChapter(chapters[currentIdx + 1])
        }
    }

    fun toggleChapterCompleted(chapterId: String) {
        viewModelScope.launch {
            prefsRepo.toggleChapterCompleted(chapterId)
        }
    }

    fun toggleDarkMode(currentlyDark: Boolean) {
        viewModelScope.launch {
            prefsRepo.setDarkMode(!currentlyDark)
        }
    }

    // Explorer controls
    fun selectExplorerRoot(root: NoteName) {
        val autoFlat = MusicTheoryRepository.preferFlatForKey(root)
        _uiState.update { it.copy(explorerRoot = root, explorerPreferFlat = autoFlat) }
        playExplorerBlock()
    }

    fun selectExplorerQuality(quality: ChordQuality) {
        _uiState.update { it.copy(explorerQuality = quality) }
        playExplorerBlock()
    }

    fun selectExplorerInversion(inversion: ChordInversion) {
        _uiState.update { it.copy(explorerInversion = inversion) }
        playExplorerBlock()
    }

    fun toggleExplorerFlat() {
        _uiState.update { it.copy(explorerPreferFlat = !it.explorerPreferFlat) }
    }

    fun playExplorerBlock() {
        progressionJob?.cancel()
        playBlockChord(_uiState.value.explorerVoicing)
    }

    fun playExplorerArpeggio() {
        progressionJob?.cancel()
        playArpeggio(_uiState.value.explorerVoicing)
    }

    fun playBlockChord(voicing: ChordVoicing) {
        progressionJob?.cancel()
        audioEngine.playChord(voicing.notes.map { it.midiNote })
    }

    fun playArpeggio(voicing: ChordVoicing) {
        progressionJob?.cancel()
        audioEngine.playArpeggio(voicing.notes.map { it.midiNote })
    }

    fun playSingleNote(midiNote: Int) {
        progressionJob?.cancel()
        audioEngine.playSingleNote(midiNote)
    }

    // Chord Family controls
    fun selectFamilyRoot(root: NoteName) {
        _uiState.update { it.copy(familyRoot = root) }
    }

    fun playProgression(voicings: List<ChordVoicing>) {
        progressionJob?.cancel()
        progressionJob = viewModelScope.launch {
            voicings.forEach { voicing ->
                audioEngine.playChord(voicing.notes.map { it.midiNote }, durationSeconds = 0.95)
                delay(900L)
            }
        }
    }

    fun playHarmonyNotes(noteNames: List<String>, durationSeconds: Double = 1.6) {
        val midiNotes = AudioEngine.noteNamesToMidi(noteNames)
        if (midiNotes.isEmpty()) return
        progressionJob?.cancel()
        audioEngine.playChord(midiNotes, durationSeconds = durationSeconds)
    }

    fun playHarmonyProgression(
        chords: List<List<String>>,
        bpm: Int = 85,
        loop: Boolean = false
    ) {
        progressionJob?.cancel()
        audioEngine.playProgression(chords = chords, bpm = bpm, loop = loop)
    }

    fun playPentatonicChord(noteNames: List<String>) {
        progressionJob?.cancel()
        audioEngine.playChordNoteNames(noteNames, durationSeconds = 1.85)
    }

    fun playPentatonicScale(noteNames: List<String>) {
        progressionJob?.cancel()
        audioEngine.playScaleNoteNames(noteNames, stepDelaySeconds = 0.25, tailSeconds = 1.15)
    }

    fun stopAudio() {
        progressionJob?.cancel()
        audioEngine.stop()
    }

    // ==================== 23-QUESTION QUIZ BANK CONTROLS ====================
    fun selectQuizMode(mode: QuizMode) {
        audioEngine.stop()
        _uiState.update { it.copy(quizMode = mode) }
    }

    fun selectBankCategory(category: QuizCategory?) {
        audioEngine.stop()
        val firstInCat = QuizRepository.getQuestions(category).first().number
        _uiState.update {
            it.copy(
                bankCategoryFilter = category,
                currentBankNumber = firstInCat
            )
        }
    }

    fun selectBankQuestionNumber(number: Int) {
        audioEngine.stop()
        _uiState.update { it.copy(currentBankNumber = number) }
    }

    fun playBankQuestionChord(question: BankQuizQuestion = _uiState.value.currentBankQuestion) {
        progressionJob?.cancel()
        val noteNames = question.audioNoteNames
        if (!noteNames.isNullOrEmpty()) {
            audioEngine.playChordNoteNames(noteNames, durationSeconds = 1.9)
            return
        }

        val sequence = question.audioSequence
        if (!sequence.isNullOrEmpty()) {
            val midiChords = sequence.map { (r, q) ->
                MusicTheoryRepository.buildChordVoicing(r, q).notes.map { it.midiNote }
            }
            audioEngine.playProgressionMidi(midiChords, bpm = 78, loop = false)
            return
        }

        val root = question.audioRoot ?: return
        val quality = question.audioQuality ?: return
        val voicing = MusicTheoryRepository.buildChordVoicing(root, quality)
        audioEngine.playChord(voicing.notes.map { it.midiNote })
    }

    fun playBankQuestionArpeggio(question: BankQuizQuestion = _uiState.value.currentBankQuestion) {
        progressionJob?.cancel()
        val noteNames = question.audioNoteNames
        if (!noteNames.isNullOrEmpty()) {
            audioEngine.playScaleNoteNames(noteNames, stepDelaySeconds = 0.26, tailSeconds = 1.2)
            return
        }

        val sequence = question.audioSequence
        if (!sequence.isNullOrEmpty()) {
            val midiChords = sequence.map { (r, q) ->
                MusicTheoryRepository.buildChordVoicing(r, q).notes.map { it.midiNote }
            }
            audioEngine.playProgressionMidi(midiChords, bpm = 58, loop = false)
            return
        }

        val root = question.audioRoot ?: return
        val quality = question.audioQuality ?: return
        val voicing = MusicTheoryRepository.buildChordVoicing(root, quality)
        audioEngine.playArpeggio(voicing.notes.map { it.midiNote })
    }

    fun submitBankAnswer(questionNumber: Int, optionIndex: Int) {
        val state = _uiState.value
        if (questionNumber in state.bankAnswers) return

        val question = QuizRepository.getQuestionByNumber(questionNumber) ?: return
        val isCorrect = optionIndex == question.correctIndex
        val updatedAnswers = state.bankAnswers + (questionNumber to optionIndex)
        val totalBankPoints = updatedAnswers.entries.count { (num, idx) ->
            val q = QuizRepository.getQuestionByNumber(num)
            q != null && idx == q.correctIndex
        } * 10

        _uiState.update { it.copy(bankAnswers = updatedAnswers) }

        viewModelScope.launch {
            prefsRepo.recordQuizResult(
                score = totalBankPoints,
                answeredIncrement = 1,
                correctIncrement = if (isCorrect) 1 else 0
            )
        }
    }

    fun nextBankQuestion() {
        val state = _uiState.value
        val list = state.filteredBankQuestions
        val curIdx = list.indexOfFirst { it.number == state.currentBankNumber }
        if (curIdx in 0 until list.lastIndex) {
            selectBankQuestionNumber(list[curIdx + 1].number)
        }
    }

    fun previousBankQuestion() {
        val state = _uiState.value
        val list = state.filteredBankQuestions
        val curIdx = list.indexOfFirst { it.number == state.currentBankNumber }
        if (curIdx > 0) {
            selectBankQuestionNumber(list[curIdx - 1].number)
        }
    }

    fun resetBankQuiz() {
        audioEngine.stop()
        val firstNum = _uiState.value.filteredBankQuestions.firstOrNull()?.number ?: 1
        _uiState.update {
            it.copy(
                bankAnswers = emptyMap(),
                currentBankNumber = firstNum
            )
        }
    }

    // ==================== RANDOM EAR TRAINING CONTROLS ====================
    fun changeQuizDifficulty(difficulty: QuizDifficulty) {
        audioEngine.stop()
        _uiState.update {
            it.copy(
                quizDifficulty = difficulty,
                currentQuestion = generateQuizQuestion(it.currentQuestion.id + 1, difficulty),
                selectedQuizAnswer = null
            )
        }
    }

    fun playQuizPromptBlock() {
        val q = _uiState.value.currentQuestion
        val voicing = MusicTheoryRepository.buildChordVoicing(q.targetRoot, q.targetQuality)
        playBlockChord(voicing)
    }

    fun playQuizPromptArpeggio() {
        val q = _uiState.value.currentQuestion
        val voicing = MusicTheoryRepository.buildChordVoicing(q.targetRoot, q.targetQuality)
        playArpeggio(voicing)
    }

    fun submitQuizAnswer(answer: ChordQuality) {
        val state = _uiState.value
        if (state.selectedQuizAnswer != null) return

        val isCorrect = answer == state.currentQuestion.targetQuality
        val nextStreak = if (isCorrect) state.quizStreak + 1 else 0
        val pointsEarned = if (isCorrect) 10 + ((nextStreak - 1).coerceAtMost(5) * 2) else 0
        val newScore = state.quizScore + pointsEarned

        _uiState.update {
            it.copy(
                selectedQuizAnswer = answer,
                quizScore = newScore,
                quizStreak = nextStreak,
                quizAnsweredCount = it.quizAnsweredCount + 1,
                quizCorrectCount = it.quizCorrectCount + (if (isCorrect) 1 else 0)
            )
        }

        viewModelScope.launch {
            prefsRepo.recordQuizResult(
                score = newScore,
                answeredIncrement = 1,
                correctIncrement = if (isCorrect) 1 else 0
            )
        }
    }

    fun nextQuizQuestion() {
        val state = _uiState.value
        val nextQ = generateQuizQuestion(state.currentQuestion.id + 1, state.quizDifficulty)
        _uiState.update {
            it.copy(
                currentQuestion = nextQ,
                selectedQuizAnswer = null
            )
        }
        val voicing = MusicTheoryRepository.buildChordVoicing(nextQ.targetRoot, nextQ.targetQuality)
        playBlockChord(voicing)
    }

    fun resetQuizSession() {
        audioEngine.stop()
        _uiState.update {
            it.copy(
                quizScore = 0,
                quizStreak = 0,
                quizAnsweredCount = 0,
                quizCorrectCount = 0,
                selectedQuizAnswer = null,
                currentQuestion = generateQuizQuestion(it.currentQuestion.id + 1, it.quizDifficulty)
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        progressionJob?.cancel()
        audioEngine.release()
    }
}
