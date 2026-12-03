package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.ActiveChordNote
import com.example.model.NoteName
import com.example.ui.theme.PianoExtensionHighlight
import com.example.ui.theme.PianoRootHighlight
import com.example.ui.theme.PianoToneHighlight

private data class PianoKeySpec(
    val midi: Int,
    val isBlack: Boolean,
    val whiteIndex: Int, // 0..13 for white keys; preceding white index for black keys
    val noteName: NoteName
)

private val twoOctaveKeys: List<PianoKeySpec> = buildList {
    val whiteSemitones = setOf(0, 2, 4, 5, 7, 9, 11)
    var whiteIdx = -1
    for (midi in 60..83) {
        val semi = midi % 12
        val isBlack = semi !in whiteSemitones
        if (!isBlack) {
            whiteIdx++
        }
        add(
            PianoKeySpec(
                midi = midi,
                isBlack = isBlack,
                whiteIndex = whiteIdx,
                noteName = NoteName.fromSemitone(midi)
            )
        )
    }
}

private fun normalizeMidiToTwoOctaves(midi: Int): Int {
    var m = midi
    while (m < 60) m += 12
    while (m > 83) m -= 12
    return m
}

@Composable
fun PianoKeyboardDiagram(
    activeNotes: List<ActiveChordNote>,
    highlightedMidi: Int? = null,
    preferFlat: Boolean = false,
    blackKeysMode: Boolean = false,
    onKeyTap: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeByMidi = remember(activeNotes) {
        activeNotes.associateBy { normalizeMidiToTwoOctaves(it.midiNote) }
    }
    val normalizedHighlightedMidi = highlightedMidi?.let { normalizeMidiToTwoOctaves(it) }
    val surfaceColor = MaterialTheme.colorScheme.surface
    val borderColor = MaterialTheme.colorScheme.outline
    val textDark = Color(0xFF141B2D)
    val textLight = Color(0xFFFFFFFF)

    val labelPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val subPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = surfaceColor,
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (blackKeysMode) {
                        "Diagram Tuts Piano • Mode 5 Tuts Hitam"
                    } else {
                        "Diagram Tuts Piano (2 Oktaf)"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = if (blackKeysMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Ketuk tuts untuk bunyi",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .testTag("piano_keyboard_canvas")
                    .pointerInput(activeNotes) {
                        detectTapGestures { tapOffset ->
                            val whiteCount = 14f
                            val whiteW = size.width / whiteCount
                            val blackW = whiteW * 0.62f
                            val blackH = size.height * 0.60f

                            // Check black keys first (top z-layer)
                            val tappedBlack = twoOctaveKeys.firstOrNull { key ->
                                if (!key.isBlack) return@firstOrNull false
                                val xCenter = (key.whiteIndex + 1) * whiteW
                                val left = xCenter - blackW / 2f
                                val right = xCenter + blackW / 2f
                                tapOffset.x in left..right && tapOffset.y <= blackH
                            }

                            if (tappedBlack != null) {
                                onKeyTap(tappedBlack.midi)
                            } else {
                                val whiteIndexTapped = (tapOffset.x / whiteW).toInt().coerceIn(0, 13)
                                val tappedWhite = twoOctaveKeys.firstOrNull {
                                    !it.isBlack && it.whiteIndex == whiteIndexTapped
                                }
                                tappedWhite?.let { onKeyTap(it.midi) }
                            }
                        }
                    }
            ) {
                val totalWhiteKeys = 14
                val whiteW = size.width / totalWhiteKeys
                val whiteH = size.height
                val blackW = whiteW * 0.62f
                val blackH = whiteH * 0.59f

                // 1. Draw all white keys
                twoOctaveKeys.filter { !it.isBlack }.forEach { key ->
                    val left = key.whiteIndex * whiteW
                    val active = activeByMidi[key.midi]
                    val isPulsing = normalizedHighlightedMidi == key.midi

                    val fillColor = when {
                        isPulsing -> Color(0xFFFFD66E)
                        active?.isRoot == true -> PianoRootHighlight
                        active?.isExtension == true -> PianoExtensionHighlight
                        active != null -> PianoToneHighlight
                        else -> Color(0xFFFCFDFE)
                    }

                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(left + 1f, 0f),
                        size = Size(whiteW - 2f, whiteH - 1f),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = if (active != null) Color(0xFF141B2D).copy(alpha = 0.28f) else borderColor.copy(alpha = 0.55f),
                        topLeft = Offset(left + 1f, 0f),
                        size = Size(whiteW - 2f, whiteH - 1f),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = if (isPulsing) 4f else 1.5f)
                    )

                    if (active != null) {
                        val useDarkText = active.isRoot || isPulsing
                        val txtColor = if (useDarkText) textDark else textLight

                        // Interval badge at bottom of white key
                        val badgeRadius = (whiteW * 0.34f).coerceIn(10f, 18f)
                        val cx = left + whiteW / 2f
                        val cy = whiteH - badgeRadius - 10f
                        drawCircle(
                            color = if (useDarkText) Color(0xFF141B2D).copy(alpha = 0.14f) else Color.White.copy(alpha = 0.22f),
                            radius = badgeRadius,
                            center = Offset(cx, cy)
                        )
                        labelPaint.color = txtColor.toArgb()
                        labelPaint.textSize = (whiteW * 0.34f).coerceIn(18f, 28f)
                        drawContext.canvas.nativeCanvas.drawText(
                            active.intervalLabel,
                            cx,
                            cy + labelPaint.textSize * 0.35f,
                            labelPaint
                        )

                        subPaint.color = txtColor.copy(alpha = 0.9f).toArgb()
                        subPaint.textSize = (whiteW * 0.28f).coerceIn(15f, 22f)
                        drawContext.canvas.nativeCanvas.drawText(
                            key.noteName.displayLabel(preferFlat),
                            cx,
                            cy - badgeRadius - 8f,
                            subPaint
                        )
                    } else if (key.noteName == NoteName.C) {
                        // Subtle C4/C5 octave marker
                        subPaint.color = Color(0xFF8A94AC).toArgb()
                        subPaint.textSize = (whiteW * 0.26f).coerceIn(14f, 20f)
                        val octaveNum = (key.midi / 12) - 1
                        drawContext.canvas.nativeCanvas.drawText(
                            "C$octaveNum",
                            left + whiteW / 2f,
                            whiteH - 12f,
                            subPaint
                        )
                    }
                }

                // 2. Draw all black keys
                twoOctaveKeys.filter { it.isBlack }.forEach { key ->
                    val xCenter = (key.whiteIndex + 1) * whiteW
                    val left = xCenter - blackW / 2f
                    val active = activeByMidi[key.midi]
                    val isPulsing = normalizedHighlightedMidi == key.midi

                    val fillColor = when {
                        isPulsing -> Color(0xFFFFD66E)
                        active?.isRoot == true -> PianoRootHighlight
                        active?.isExtension == true -> PianoExtensionHighlight
                        active != null -> PianoToneHighlight
                        else -> Color(0xFF19223B)
                    }

                    drawRoundRect(
                        color = fillColor,
                        topLeft = Offset(left, 0f),
                        size = Size(blackW, blackH),
                        cornerRadius = CornerRadius(6f, 6f)
                    )
                    drawRoundRect(
                        color = if (isPulsing) Color.White else Color(0xFF0A0F1E),
                        topLeft = Offset(left, 0f),
                        size = Size(blackW, blackH),
                        cornerRadius = CornerRadius(6f, 6f),
                        style = Stroke(width = if (isPulsing) 3f else 1.5f)
                    )

                    if (active != null) {
                        val useDarkText = active.isRoot || isPulsing
                        val txtColor = if (useDarkText) textDark else textLight
                        labelPaint.color = txtColor.toArgb()
                        labelPaint.textSize = (blackW * 0.44f).coerceIn(16f, 24f)
                        drawContext.canvas.nativeCanvas.drawText(
                            active.intervalLabel,
                            xCenter,
                            blackH - 16f,
                            labelPaint
                        )
                        subPaint.color = txtColor.copy(alpha = 0.9f).toArgb()
                        subPaint.textSize = (blackW * 0.36f).coerceIn(13f, 19f)
                        drawContext.canvas.nativeCanvas.drawText(
                            key.noteName.displayLabel(preferFlat),
                            xCenter,
                            blackH - 42f,
                            subPaint
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendChip(color = PianoRootHighlight, label = "Root (1)")
                LegendChip(color = PianoToneHighlight, label = "Triad (3/5)")
                LegendChip(color = PianoExtensionHighlight, label = "Ekstensi (7/9+)")
            }
        }
    }
}

@Composable
private fun LegendChip(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
