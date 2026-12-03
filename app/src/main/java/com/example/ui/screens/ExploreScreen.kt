package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.model.ChordCategory
import com.example.model.ChordInversion
import com.example.model.ChordQuality
import com.example.model.ChordVoicing
import com.example.model.NoteName
import com.example.ui.components.ChordAudioPlayerCard
import com.example.ui.components.GuitarFretboardDiagram
import com.example.ui.components.PianoKeyboardDiagram

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreScreen(
    selectedRoot: NoteName,
    selectedQuality: ChordQuality,
    selectedInversion: ChordInversion,
    preferFlat: Boolean,
    voicing: ChordVoicing,
    playbackState: AudioPlaybackState,
    onSelectRoot: (NoteName) -> Unit,
    onSelectQuality: (ChordQuality) -> Unit,
    onSelectInversion: (ChordInversion) -> Unit,
    onToggleFlat: () -> Unit,
    onPlayBlockChord: () -> Unit,
    onPlayArpeggio: () -> Unit,
    onPlaySingleNote: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember(selectedQuality) { mutableStateOf(selectedQuality.category) }
    val qualitiesInCategory = remember(selectedCategory) {
        ChordQuality.entries.filter { it.category == selectedCategory }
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
                            text = "Eksplorasi Akor",
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Pilih nada dasar, jenis akor, & inversi secara visual",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleFlat,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("toggle_accidental_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (preferFlat) "Mode b" else "Mode #",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // 1. Root Note Selector (12 chromatic notes)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "1. Pilih Nada Dasar (Root)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(NoteName.entries) { note ->
                            val isSelected = note == selectedRoot
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectRoot(note) },
                                label = {
                                    Text(
                                        text = note.displayLabel(preferFlat),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag("root_chip_${note.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            // 2. Category + Chord Quality Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "2. Pilih Kategori & Jenis Akor",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ChordCategory.entries) { category ->
                            val isSelected = category == selectedCategory
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = category
                                    val firstInCat = ChordQuality.entries.first { it.category == category }
                                    onSelectQuality(firstInCat)
                                },
                                label = { Text(category.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                            )
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        qualitiesInCategory.forEach { quality ->
                            val isSelected = quality == selectedQuality
                            val labelSymbol = "${selectedRoot.displayLabel(preferFlat)}${quality.suffix}"
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectQuality(quality) },
                                label = {
                                    Text("$labelSymbol • ${quality.displayName.substringBefore(" (")}")
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiary
                                ),
                                modifier = Modifier.testTag("quality_chip_${quality.id}")
                            )
                        }
                    }
                }
            }

            // 3. Inversion Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "3. Pilih Posisi / Inversi",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        ChordInversion.entries.forEachIndexed { index, inv ->
                            SegmentedButton(
                                selected = inv == selectedInversion,
                                onClick = { onSelectInversion(inv) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = ChordInversion.entries.size
                                ),
                                modifier = Modifier.testTag("inversion_btn_${inv.name.lowercase()}")
                            ) {
                                Text(
                                    text = inv.shortLabel,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 4. Chord Audio Player Card
            item {
                ChordAudioPlayerCard(
                    voicing = voicing,
                    playbackState = playbackState,
                    preferFlat = preferFlat,
                    onPlayBlock = onPlayBlockChord,
                    onPlayArpeggio = onPlayArpeggio
                )
            }

            // 5. Piano Keyboard Diagram
            item {
                PianoKeyboardDiagram(
                    activeNotes = voicing.notes,
                    highlightedMidi = playbackState.highlightedNoteMidi,
                    preferFlat = preferFlat,
                    onKeyTap = onPlaySingleNote
                )
            }

            // 6. Guitar Fretboard Diagram
            item {
                GuitarFretboardDiagram(
                    guitarFrets = voicing.guitarFrets,
                    startFret = voicing.startFret
                )
            }

            // 7. Usage Tip Card
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Penggunaan Musikal",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = selectedQuality.usageTip,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
