package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Hearing
import androidx.compose.material.icons.outlined.Piano
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ExtraPentatonicModule
import com.example.ui.screens.ChordFamilyScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HarmonyLessonScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LessonDetailScreen
import com.example.ui.screens.PentatonicLessonScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.HarmoniPediaTheme
import com.example.viewmodel.BottomNavTab
import com.example.viewmodel.HarmoniPediaViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HarmoniPediaViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val userPrefs by viewModel.userPrefs.collectAsStateWithLifecycle()
            val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()

            val systemDark = isSystemInDarkTheme()
            val isDarkMode = userPrefs.darkModeOverride ?: systemDark

            HarmoniPediaTheme(darkTheme = isDarkMode) {
                if (uiState.showSplash) {
                    SplashScreen(onFinished = viewModel::dismissSplash)
                } else {
                    HarmoniPediaMainShell(
                        viewModel = viewModel,
                        uiState = uiState,
                        isDarkMode = isDarkMode,
                        completedChapterIds = userPrefs.completedChapterIds,
                        bestQuizScore = userPrefs.bestQuizScore,
                        playbackState = playbackState
                    )
                }
            }
        }
    }
}

private data class NavTabMeta(
    val tab: BottomNavTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavTabMeta(
        tab = BottomNavTab.BERANDA,
        selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
        unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
    ),
    NavTabMeta(
        tab = BottomNavTab.EKSPLORASI,
        selectedIcon = Icons.Filled.Piano,
        unselectedIcon = Icons.Outlined.Piano
    ),
    NavTabMeta(
        tab = BottomNavTab.CHORD_FAMILY,
        selectedIcon = Icons.Filled.GridView,
        unselectedIcon = Icons.Outlined.GridView
    ),
    NavTabMeta(
        tab = BottomNavTab.KUIS,
        selectedIcon = Icons.Filled.Hearing,
        unselectedIcon = Icons.Outlined.Hearing
    )
)

@Composable
private fun HarmoniPediaMainShell(
    viewModel: HarmoniPediaViewModel,
    uiState: com.example.viewmodel.HarmoniPediaUiState,
    isDarkMode: Boolean,
    completedChapterIds: Set<String>,
    bestQuizScore: Int,
    playbackState: com.example.audio.AudioPlaybackState
) {
    val activeChapter = uiState.selectedChapter
    if (activeChapter != null) {
        val currentIndex = viewModel.chapters.indexOfFirst { it.id == activeChapter.id }
        val hasNext = currentIndex in 0 until viewModel.chapters.lastIndex
        if (activeChapter.id == "bab_5_dasar_harmoni") {
            HarmonyLessonScreen(
                chapter = activeChapter,
                isCompleted = activeChapter.id in completedChapterIds,
                hasNextChapter = hasNext,
                playbackState = playbackState,
                onBack = viewModel::closeChapter,
                onToggleComplete = { viewModel.toggleChapterCompleted(activeChapter.id) },
                onNextChapter = { viewModel.openNextChapter(activeChapter) },
                onPlayHarmonyNotes = { notes -> viewModel.playHarmonyNotes(notes) },
                onPlayProgression = viewModel::playHarmonyProgression,
                onPlaySingleNote = viewModel::playSingleNote,
                onStopAudio = viewModel::stopAudio
            )
        } else if (activeChapter.id == ExtraPentatonicModule.EXTRA_CHAPTER_ID) {
            PentatonicLessonScreen(
                chapter = activeChapter,
                isCompleted = activeChapter.id in completedChapterIds,
                playbackState = playbackState,
                onBack = viewModel::closeChapter,
                onToggleComplete = { viewModel.toggleChapterCompleted(activeChapter.id) },
                onPlayPentatonicChord = viewModel::playPentatonicChord,
                onPlayPentatonicScale = viewModel::playPentatonicScale,
                onPlaySingleNote = viewModel::playSingleNote
            )
        } else {
            LessonDetailScreen(
                chapter = activeChapter,
                isCompleted = activeChapter.id in completedChapterIds,
                hasNextChapter = hasNext,
                playbackState = playbackState,
                onBack = viewModel::closeChapter,
                onToggleComplete = { viewModel.toggleChapterCompleted(activeChapter.id) },
                onNextChapter = { viewModel.openNextChapter(activeChapter) },
                onPlayBlockChord = viewModel::playBlockChord,
                onPlayArpeggio = viewModel::playArpeggio,
                onPlaySingleNote = viewModel::playSingleNote
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 840.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (!useNavRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 4.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.tab.label,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag("nav_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        navItems.forEach { item ->
                            val selected = uiState.activeTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.label
                                    )
                                },
                                label = { Text(item.tab.label) },
                                modifier = Modifier.testTag("nav_rail_${item.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    AnimatedContent(
                        targetState = uiState.activeTab,
                        label = "tabTransition"
                    ) { tab ->
                        when (tab) {
                            BottomNavTab.BERANDA -> HomeScreen(
                                chapters = viewModel.chapters,
                                completedChapterIds = completedChapterIds,
                                isDarkMode = isDarkMode,
                                onToggleTheme = { viewModel.toggleDarkMode(isDarkMode) },
                                onSelectChapter = viewModel::openChapter,
                                onOpenExplorer = { viewModel.selectTab(BottomNavTab.EKSPLORASI) }
                            )

                            BottomNavTab.EKSPLORASI -> ExploreScreen(
                                selectedRoot = uiState.explorerRoot,
                                selectedQuality = uiState.explorerQuality,
                                selectedInversion = uiState.explorerInversion,
                                preferFlat = uiState.explorerPreferFlat,
                                voicing = uiState.explorerVoicing,
                                playbackState = playbackState,
                                onSelectRoot = viewModel::selectExplorerRoot,
                                onSelectQuality = viewModel::selectExplorerQuality,
                                onSelectInversion = viewModel::selectExplorerInversion,
                                onToggleFlat = viewModel::toggleExplorerFlat,
                                onPlayBlockChord = viewModel::playExplorerBlock,
                                onPlayArpeggio = viewModel::playExplorerArpeggio,
                                onPlaySingleNote = viewModel::playSingleNote
                            )

                            BottomNavTab.CHORD_FAMILY -> ChordFamilyScreen(
                                selectedKey = uiState.familyRoot,
                                playbackState = playbackState,
                                onSelectKey = viewModel::selectFamilyRoot,
                                onPlayChord = viewModel::playBlockChord,
                                onPlayProgression = viewModel::playProgression,
                                onPlaySingleNote = viewModel::playSingleNote
                            )

                            BottomNavTab.KUIS -> QuizScreen(
                                quizMode = uiState.quizMode,
                                bankCategoryFilter = uiState.bankCategoryFilter,
                                filteredBankQuestions = uiState.filteredBankQuestions,
                                currentBankQuestion = uiState.currentBankQuestion,
                                bankAnswers = uiState.bankAnswers,
                                bankScorePoints = uiState.bankScorePoints,
                                bankCorrectCount = uiState.bankCorrectCount,
                                difficulty = uiState.quizDifficulty,
                                currentQuestion = uiState.currentQuestion,
                                selectedAnswer = uiState.selectedQuizAnswer,
                                score = uiState.quizScore,
                                streak = uiState.quizStreak,
                                bestScore = bestQuizScore,
                                answeredCount = uiState.quizAnsweredCount,
                                correctCount = uiState.quizCorrectCount,
                                playbackState = playbackState,
                                onSelectQuizMode = viewModel::selectQuizMode,
                                onSelectBankCategory = viewModel::selectBankCategory,
                                onSelectBankQuestionNumber = viewModel::selectBankQuestionNumber,
                                onPlayBankQuestionChord = viewModel::playBankQuestionChord,
                                onPlayBankQuestionArpeggio = viewModel::playBankQuestionArpeggio,
                                onSubmitBankAnswer = viewModel::submitBankAnswer,
                                onNextBankQuestion = viewModel::nextBankQuestion,
                                onPreviousBankQuestion = viewModel::previousBankQuestion,
                                onResetBankQuiz = viewModel::resetBankQuiz,
                                onChangeDifficulty = viewModel::changeQuizDifficulty,
                                onPlayPromptBlock = viewModel::playQuizPromptBlock,
                                onPlayPromptArpeggio = viewModel::playQuizPromptArpeggio,
                                onSubmitAnswer = viewModel::submitQuizAnswer,
                                onNextQuestion = viewModel::nextQuizQuestion,
                                onResetQuiz = viewModel::resetQuizSession
                            )
                        }
                    }
                }
            }
        }
    }
}
