package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioPlaybackState
import com.example.data.MusicTheoryRepository
import com.example.model.ChordFamilyEntry
import com.example.model.ChordQuality
import com.example.model.ChordVoicing
import com.example.model.NoteName
import com.example.ui.components.PianoKeyboardDiagram

@Composable
fun ChordFamilyScreen(
    selectedKey: NoteName,
    playbackState: AudioPlaybackState,
    onSelectKey: (NoteName) -> Unit,
    onPlayChord: (ChordVoicing) -> Unit,
    onPlayProgression: (List<ChordVoicing>) -> Unit,
    onPlaySingleNote: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val family = remember(selectedKey) { MusicTheoryRepository.getChordFamily(selectedKey) }
    var useDominantV7 by remember { mutableStateOf(false) }

    val displayedEntries = remember(family, useDominantV7) {
        if (!useDominantV7) {
            family.entries
        } else {
            family.entries.map { entry ->
                if (entry.degreeRoman == "V") {
                    entry.copy(
                        degreeRoman = "V7",
                        quality = ChordQuality.DOM7,
                        symbol = "${entry.symbol}7",
                        functionName = "Dominant 7th (Dorongan Pulang)",
                        functionDesc = "Sesuai catatan praktik pop, akor V sering diubah ke 7th untuk memperkuat tarikan pulang ke I."
                    )
                } else {
                    entry
                }
            }
        }
    }

    var activeDegree by remember(selectedKey) { mutableStateOf("I") }
    val activeEntry = displayedEntries.firstOrNull { it.degreeRoman == activeDegree }
        ?: displayedEntries.first()

    val activeVoicing = remember(activeEntry, family.preferFlat) {
        MusicTheoryRepository.buildChordVoicing(
            root = activeEntry.root,
            quality = activeEntry.quality,
            preferFlat = family.preferFlat
        )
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
                Column {
                    Text(
                        text = "Pencari Chord Family",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Tabel interaktif 12 nada dasar (I – ii – iii – IV – V – vi – vii°) & minor relatif",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 12 Keys Horizontal Selector
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(NoteName.entries) { note ->
                        val famLabel = when (note) {
                            NoteName.C_SHARP -> "C#/Db"
                            NoteName.F_SHARP -> "F#/Gb"
                            else -> note.displayLabel(MusicTheoryRepository.preferFlatForKey(note))
                        }
                        val isSelected = note == selectedKey
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectKey(note) },
                            label = {
                                Text(
                                    text = "$famLabel Mayor",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("family_key_${note.name.lowercase()}")
                        )
                    }
                }
            }

            // Scale + Relative Minor + Progression Shortcuts Card
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pasangan Mayor & Minor Relatif",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "${family.keyDisplayName} Mayor  ↔  ${family.relativeMinorSymbol} (Kolom vi)",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tangga Nada: ${family.scaleNotes.joinToString("  –  ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Untuk nada dasar ${family.relativeMinorSymbol}, mulai baca akor keluarganya dari kolom vi (${family.relativeMinorSymbol}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    val vEntry = displayedEntries[4]
                                    val i = MusicTheoryRepository.buildChordVoicing(displayedEntries[0].root, displayedEntries[0].quality, preferFlat = family.preferFlat)
                                    val v = MusicTheoryRepository.buildChordVoicing(vEntry.root, vEntry.quality, preferFlat = family.preferFlat)
                                    val vi = MusicTheoryRepository.buildChordVoicing(displayedEntries[5].root, displayedEntries[5].quality, preferFlat = family.preferFlat)
                                    val iv = MusicTheoryRepository.buildChordVoicing(displayedEntries[3].root, displayedEntries[3].quality, preferFlat = family.preferFlat)
                                    onPlayProgression(listOf(i, v, vi, iv))
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("play_pop_progression_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoGraph,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("I–V–vi–IV", style = MaterialTheme.typography.labelLarge)
                            }

                            FilledTonalButton(
                                onClick = {
                                    val vEntry = displayedEntries[4]
                                    val i = MusicTheoryRepository.buildChordVoicing(displayedEntries[0].root, displayedEntries[0].quality, preferFlat = family.preferFlat)
                                    val vi = MusicTheoryRepository.buildChordVoicing(displayedEntries[5].root, displayedEntries[5].quality, preferFlat = family.preferFlat)
                                    val iv = MusicTheoryRepository.buildChordVoicing(displayedEntries[3].root, displayedEntries[3].quality, preferFlat = family.preferFlat)
                                    val v = MusicTheoryRepository.buildChordVoicing(vEntry.root, vEntry.quality, preferFlat = family.preferFlat)
                                    onPlayProgression(listOf(i, vi, iv, v))
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .testTag("play_transposition_progression_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("I–vi–IV–V", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }

            // V7 Toggle option from PDF Page 5
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ubah Akor V menjadi Dominant 7th (V7)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Memperkuat dorongan pulang ke akor I dalam progresi pop",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = useDominantV7,
                            onCheckedChange = {
                                useDominantV7 = it
                                if (activeDegree == "V" || activeDegree == "V7") {
                                    activeDegree = if (it) "V7" else "V"
                                }
                            },
                            modifier = Modifier.testTag("toggle_v7_switch")
                        )
                    }
                }
            }

            // Live Piano Preview
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pratinjau: ${activeEntry.degreeRoman} (${activeEntry.symbol})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = activeEntry.functionName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                    PianoKeyboardDiagram(
                        activeNotes = activeVoicing.notes,
                        highlightedMidi = playbackState.highlightedNoteMidi,
                        preferFlat = family.preferFlat,
                        onKeyTap = onPlaySingleNote
                    )
                }
            }

            // 7 Diatonic Chord Cards (I - vii°)
            item {
                Text(
                    text = "7 Akor Keluarga (Ketuk untuk Membunyikan)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(displayedEntries, key = { it.degreeRoman }) { entry ->
                val isSelected = entry.degreeRoman == activeEntry.degreeRoman
                ChordFamilyRowCard(
                    entry = entry,
                    isSelected = isSelected,
                    onClick = {
                        activeDegree = entry.degreeRoman
                        val voicing = MusicTheoryRepository.buildChordVoicing(
                            root = entry.root,
                            quality = entry.quality,
                            preferFlat = family.preferFlat
                        )
                        onPlayChord(voicing)
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun ChordFamilyRowCard(
    entry: ChordFamilyEntry,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val badgeColor = when (entry.quality) {
        ChordQuality.MAJOR -> MaterialTheme.colorScheme.primary
        ChordQuality.MINOR -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.secondary
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("family_chord_${entry.degreeRoman}"),
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.degreeRoman,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = entry.symbol,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = badgeColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = entry.quality.displayName.substringBefore(" ("),
                            style = MaterialTheme.typography.labelSmall,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${entry.functionName} — ${entry.functionDesc}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.VolumeUp else Icons.Rounded.PlayArrow,
                    contentDescription = "Putar akor ${entry.symbol}",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
