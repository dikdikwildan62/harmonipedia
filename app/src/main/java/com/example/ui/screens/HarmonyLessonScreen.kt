package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.audio.AudioPlaybackState
import com.example.audio.PlaybackMode
import com.example.data.HarmonyModuleData
import com.example.data.MusicTheoryRepository
import com.example.model.ActiveChordNote
import com.example.model.ChordQuality
import com.example.model.LessonChapter
import com.example.model.NoteName
import com.example.ui.components.CadencesCard
import com.example.ui.components.ConsonanceDissonanceCard
import com.example.ui.components.GuitarFretboardDiagram
import com.example.ui.components.HarmonyFunctionsCard
import com.example.ui.components.PianoKeyboardDiagram
import com.example.ui.components.ProgressionPlayerCard
import com.example.ui.theme.CorrectGreen

private enum class ActiveSequenceSource {
    NONE,
    COMPARE_CONS_DIS,
    CADENCE,
    PROGRESSION
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HarmonyLessonScreen(
    chapter: LessonChapter,
    isCompleted: Boolean,
    hasNextChapter: Boolean,
    playbackState: AudioPlaybackState,
    onBack: () -> Unit,
    onToggleComplete: () -> Unit,
    onNextChapter: () -> Unit,
    onPlayHarmonyNotes: (List<String>) -> Unit,
    onPlayProgression: (chords: List<List<String>>, bpm: Int, loop: Boolean) -> Unit,
    onPlaySingleNote: (Int) -> Unit,
    onStopAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var activeConsDisId by remember { mutableStateOf<String?>(null) }
    var activeFunctionChordSymbol by remember { mutableStateOf<String?>(null) }
    var activeCadenceId by remember { mutableStateOf<String?>(null) }
    var selectedPreset by remember { mutableStateOf(HarmonyModuleData.popularProgressions.first()) }
    var bpm by remember { mutableIntStateOf(HarmonyModuleData.popularProgressions.first().defaultBpm) }
    var loopEnabled by remember { mutableStateOf(true) }
    var sequenceSource by remember { mutableStateOf(ActiveSequenceSource.NONE) }

    var previewLabel by remember { mutableStateOf("C Mayor (Tonic)") }
    var previewVoicing by remember {
        mutableStateOf(MusicTheoryRepository.buildChordVoicing(NoteName.C, ChordQuality.MAJOR))
    }
    var customPreviewNotes by remember { mutableStateOf<List<ActiveChordNote>?>(null) }

    val isSequencePlaying = playbackState.mode == PlaybackMode.PROGRESSION
    val activeStepIdx = if (isSequencePlaying) playbackState.activeChordIndex else null

    val effectivePianoNotes: List<ActiveChordNote> = remember(
        sequenceSource,
        activeStepIdx,
        activeCadenceId,
        selectedPreset,
        previewVoicing,
        customPreviewNotes
    ) {
        when {
            sequenceSource == ActiveSequenceSource.COMPARE_CONS_DIS && activeStepIdx != null -> {
                val notes = if (activeStepIdx == 0) listOf("C4", "E4", "G4") else listOf("B3", "F4")
                buildSimpleNotesFromNames(notes)
            }
            sequenceSource == ActiveSequenceSource.CADENCE && activeStepIdx != null -> {
                val cadence = HarmonyModuleData.cadences.firstOrNull { it.id == activeCadenceId }
                val step = cadence?.steps?.getOrNull(activeStepIdx)
                if (step != null) {
                    MusicTheoryRepository.buildChordVoicing(step.root, step.quality).notes
                } else {
                    previewVoicing.notes
                }
            }
            sequenceSource == ActiveSequenceSource.PROGRESSION && activeStepIdx != null -> {
                val step = selectedPreset.steps.getOrNull(activeStepIdx)
                if (step != null) {
                    MusicTheoryRepository.buildChordVoicing(step.root, step.quality).notes
                } else {
                    previewVoicing.notes
                }
            }
            else -> customPreviewNotes ?: previewVoicing.notes
        }
    }

    val effectiveGuitarVoicing = remember(
        sequenceSource,
        activeStepIdx,
        activeCadenceId,
        selectedPreset,
        previewVoicing
    ) {
        when {
            sequenceSource == ActiveSequenceSource.CADENCE && activeStepIdx != null -> {
                val cadence = HarmonyModuleData.cadences.firstOrNull { it.id == activeCadenceId }
                val step = cadence?.steps?.getOrNull(activeStepIdx)
                if (step != null) {
                    MusicTheoryRepository.buildChordVoicing(step.root, step.quality)
                } else {
                    previewVoicing
                }
            }
            sequenceSource == ActiveSequenceSource.PROGRESSION && activeStepIdx != null -> {
                val step = selectedPreset.steps.getOrNull(activeStepIdx)
                if (step != null) {
                    MusicTheoryRepository.buildChordVoicing(step.root, step.quality)
                } else {
                    previewVoicing
                }
            }
            else -> previewVoicing
        }
    }

    val effectivePreviewTitle = remember(
        sequenceSource,
        activeStepIdx,
        activeCadenceId,
        selectedPreset,
        previewLabel
    ) {
        when {
            sequenceSource == ActiveSequenceSource.COMPARE_CONS_DIS && activeStepIdx == 0 ->
                "Konsonansi: C Mayor (C – E – G)"
            sequenceSource == ActiveSequenceSource.COMPARE_CONS_DIS && activeStepIdx == 1 ->
                "Disonansi: Tritone (B – F)"
            sequenceSource == ActiveSequenceSource.CADENCE && activeStepIdx != null -> {
                val cad = HarmonyModuleData.cadences.firstOrNull { it.id == activeCadenceId }
                val step = cad?.steps?.getOrNull(activeStepIdx)
                if (cad != null && step != null) "${cad.name}: ${step.symbol} (${step.roman})" else previewLabel
            }
            sequenceSource == ActiveSequenceSource.PROGRESSION && activeStepIdx != null -> {
                val step = selectedPreset.steps.getOrNull(activeStepIdx)
                if (step != null) "${selectedPreset.name}: ${step.symbol} (${step.roman})" else previewLabel
            }
            else -> previewLabel
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Bab ${chapter.chapterNumber} • ${chapter.level.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = chapter.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("harmony_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleComplete,
                        modifier = Modifier.testTag("harmony_complete_button")
                    ) {
                        Icon(
                            imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = if (isCompleted) "Selesai dipelajari" else "Tandai selesai",
                            tint = if (isCompleted) CorrectGreen else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 680.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Summary Banner
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Modul Interaktif Harmoni • ${chapter.readingMinutes} menit",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = chapter.subtitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // A. Pengertian Harmoni & 3 Unsur Utama Musik
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "A. Pengertian Harmoni",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = HarmonyModuleData.HARMONY_DEFINITION,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Perbedaan 3 Pilar Utama Musik:",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            HarmonyModuleData.threeMusicPillars.forEachIndexed { idx, pillar ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(10.dp),
                                        verticalAlignment = Alignment.Top
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(MaterialTheme.colorScheme.primary),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${idx + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = pillar.title,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = pillar.directionLabel,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.tertiary
                                                )
                                            }
                                            Text(
                                                text = pillar.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = pillar.exampleLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                                if (idx < HarmonyModuleData.threeMusicPillars.lastIndex) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }

                // B. Konsonansi vs Disonansi Interactive Card
                item {
                    ConsonanceDissonanceCard(
                        activeExampleId = activeConsDisId,
                        isComparing = isSequencePlaying && sequenceSource == ActiveSequenceSource.COMPARE_CONS_DIS,
                        onPlayExample = { example ->
                            sequenceSource = ActiveSequenceSource.NONE
                            activeCadenceId = null
                            activeFunctionChordSymbol = null
                            activeConsDisId = example.id
                            previewLabel = "${example.label} — ${example.description}"
                            customPreviewNotes = buildSimpleNotesFromNames(example.noteNames)
                            onPlayHarmonyNotes(example.noteNames)
                        },
                        onCompareBoth = {
                            activeConsDisId = null
                            activeFunctionChordSymbol = null
                            activeCadenceId = null
                            customPreviewNotes = null
                            sequenceSource = ActiveSequenceSource.COMPARE_CONS_DIS
                            onPlayProgression(
                                listOf(
                                    listOf("C4", "E4", "G4"), // Konsonan (C Mayor)
                                    listOf("B3", "F4")        // Disonan (Tritone B-F)
                                ),
                                72,
                                false
                            )
                        }
                    )
                }

                // C. Fungsi Harmoni Interactive Card
                item {
                    HarmonyFunctionsCard(
                        activeChordSymbol = activeFunctionChordSymbol,
                        onPlayChordChip = { chip ->
                            sequenceSource = ActiveSequenceSource.NONE
                            activeCadenceId = null
                            activeConsDisId = null
                            customPreviewNotes = null
                            activeFunctionChordSymbol = chip.symbol
                            previewLabel = "Fungsi Harmoni: ${chip.symbol}"
                            previewVoicing = MusicTheoryRepository.buildChordVoicing(chip.root, chip.quality)
                            onPlayHarmonyNotes(chip.noteNames)
                        }
                    )
                }

                // D. Kadens Interactive Card
                item {
                    CadencesCard(
                        activeCadenceId = if (sequenceSource == ActiveSequenceSource.CADENCE && isSequencePlaying) activeCadenceId else null,
                        activeStepIndex = if (sequenceSource == ActiveSequenceSource.CADENCE) activeStepIdx else null,
                        onPlayCadence = { cadence ->
                            activeConsDisId = null
                            activeFunctionChordSymbol = null
                            customPreviewNotes = null
                            activeCadenceId = cadence.id
                            sequenceSource = ActiveSequenceSource.CADENCE
                            onPlayProgression(
                                cadence.steps.map { it.noteNames },
                                76,
                                false
                            )
                        }
                    )
                }

                // E. Pemutar Progresi Harmoni
                item {
                    ProgressionPlayerCard(
                        selectedPreset = selectedPreset,
                        bpm = bpm,
                        loopEnabled = loopEnabled,
                        isPlayingProgression = isSequencePlaying && sequenceSource == ActiveSequenceSource.PROGRESSION,
                        activeStepIndex = if (sequenceSource == ActiveSequenceSource.PROGRESSION) activeStepIdx else null,
                        onSelectPreset = { preset ->
                            if (isSequencePlaying) onStopAudio()
                            selectedPreset = preset
                            bpm = preset.defaultBpm
                            sequenceSource = ActiveSequenceSource.NONE
                            customPreviewNotes = null
                            val firstStep = preset.steps.first()
                            previewLabel = "${preset.name}: ${firstStep.symbol} (${firstStep.roman})"
                            previewVoicing = MusicTheoryRepository.buildChordVoicing(firstStep.root, firstStep.quality)
                        },
                        onBpmChange = { newBpm ->
                            bpm = newBpm
                        },
                        onToggleLoop = { enabled ->
                            loopEnabled = enabled
                        },
                        onPlayOrStop = {
                            if (isSequencePlaying && sequenceSource == ActiveSequenceSource.PROGRESSION) {
                                onStopAudio()
                                sequenceSource = ActiveSequenceSource.NONE
                            } else {
                                activeConsDisId = null
                                activeFunctionChordSymbol = null
                                activeCadenceId = null
                                customPreviewNotes = null
                                sequenceSource = ActiveSequenceSource.PROGRESSION
                                onPlayProgression(
                                    selectedPreset.steps.map { it.noteNames },
                                    bpm,
                                    loopEnabled
                                )
                            }
                        },
                        onTapSingleStep = { stepIdx ->
                            val step = selectedPreset.steps.getOrNull(stepIdx) ?: return@ProgressionPlayerCard
                            sequenceSource = ActiveSequenceSource.NONE
                            customPreviewNotes = null
                            previewLabel = "${selectedPreset.name}: ${step.symbol} (${step.roman})"
                            previewVoicing = MusicTheoryRepository.buildChordVoicing(step.root, step.quality)
                            onPlayHarmonyNotes(step.noteNames)
                        }
                    )
                }

                // Live Synchronized Piano & Guitar Diagrams
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Visualisasi Langsung: $effectivePreviewTitle",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        PianoKeyboardDiagram(
                            activeNotes = effectivePianoNotes,
                            highlightedMidi = playbackState.highlightedNoteMidi,
                            preferFlat = false,
                            onKeyTap = onPlaySingleNote
                        )

                        GuitarFretboardDiagram(
                            guitarFrets = effectiveGuitarVoicing.guitarFrets,
                            startFret = effectiveGuitarVoicing.startFret
                        )
                    }
                }

                // Pro Tip Card
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Tips Latihan Harmoni",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = chapter.proTip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Action footer buttons
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleComplete,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("harmony_footer_complete_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = if (isCompleted) CorrectGreen else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isCompleted) "Selesai" else "Tandai Selesai")
                        }

                        if (hasNextChapter) {
                            Button(
                                onClick = onNextChapter,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("harmony_next_chapter_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("Bab Berikutnya")
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

private fun buildSimpleNotesFromNames(noteNames: List<String>): List<ActiveChordNote> {
    val midis = AudioEngine.noteNamesToMidi(noteNames)
    return midis.mapIndexed { idx, midi ->
        ActiveChordNote(
            midiNote = midi,
            noteName = NoteName.fromSemitone(midi),
            intervalLabel = noteNames.getOrNull(idx)?.replace(Regex("\\d"), "") ?: "",
            isRoot = idx == 0,
            isBass = idx == 0,
            isExtension = idx >= 3
        )
    }
}
