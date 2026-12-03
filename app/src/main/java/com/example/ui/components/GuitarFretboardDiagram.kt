package com.example.ui.components

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.GuitarStringFret
import com.example.ui.theme.PianoExtensionHighlight
import com.example.ui.theme.PianoRootHighlight
import com.example.ui.theme.PianoToneHighlight

@Composable
fun GuitarFretboardDiagram(
    guitarFrets: List<GuitarStringFret>,
    startFret: Int,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val onSurface = MaterialTheme.colorScheme.onSurface
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val fretLineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
    val stringLineColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)

    val textPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val labelPaint = remember {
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
                    text = "Diagram Fretboard Gitar",
                    style = MaterialTheme.typography.titleSmall,
                    color = onSurface
                )
                Text(
                    text = if (startFret <= 1) "Posisi Open (Fret 1–4)" else "Mulai Fret $startFret",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal fretboard: 6 strings top (1st high e) to bottom (6th low E)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .testTag("guitar_fretboard_canvas")
            ) {
                val leftMargin = 78f
                val rightMargin = 26f
                val topMargin = 22f
                val bottomMargin = 34f

                val boardWidth = (size.width - leftMargin - rightMargin).coerceAtLeast(100f)
                val boardHeight = (size.height - topMargin - bottomMargin).coerceAtLeast(80f)
                val visibleFrets = 4
                val fretWidth = boardWidth / visibleFrets
                val stringSpacing = boardHeight / 5f

                // Subtle fretboard wood/indigo tint
                drawRect(
                    color = onSurface.copy(alpha = 0.04f),
                    topLeft = Offset(leftMargin, topMargin),
                    size = androidx.compose.ui.geometry.Size(boardWidth, boardHeight)
                )

                // Draw nut (thick) if startFret == 1, else standard fret line
                for (f in 0..visibleFrets) {
                    val x = leftMargin + f * fretWidth
                    val isNut = f == 0 && startFret == 1
                    drawLine(
                        color = if (isNut) onSurface else fretLineColor,
                        start = Offset(x, topMargin),
                        end = Offset(x, topMargin + boardHeight),
                        strokeWidth = if (isNut) 7f else 2.5f
                    )
                    if (f > 0) {
                        val fretNum = startFret + f - 1
                        labelPaint.color = onSurfaceVariant.toArgb()
                        labelPaint.textSize = 24f
                        drawContext.canvas.nativeCanvas.drawText(
                            "$fretNum",
                            x - fretWidth / 2f,
                            size.height - 6f,
                            labelPaint
                        )
                    }
                }

                // Draw 6 strings: display High e (index 5) at top, Low E (index 0) at bottom
                guitarFrets.forEach { sf ->
                    val displayRow = 5 - sf.stringIndex // 0 = top (high e), 5 = bottom (low E)
                    val y = topMargin + displayRow * stringSpacing
                    val thickness = 1.8f + (sf.stringIndex.let { 5 - it } * 0.45f)

                    drawLine(
                        color = stringLineColor,
                        start = Offset(leftMargin, y),
                        end = Offset(leftMargin + boardWidth, y),
                        strokeWidth = thickness,
                        cap = StrokeCap.Round
                    )

                    // String name on far left
                    labelPaint.color = onSurfaceVariant.toArgb()
                    labelPaint.textSize = 24f
                    drawContext.canvas.nativeCanvas.drawText(
                        sf.stringName,
                        20f,
                        y + 8f,
                        labelPaint
                    )

                    // Open (O) or Muted (X) indicator just left of nut
                    val indicatorX = leftMargin - 24f
                    when {
                        sf.fret < 0 -> {
                            textPaint.color = Color(0xFFD93848).toArgb()
                            textPaint.textSize = 26f
                            drawContext.canvas.nativeCanvas.drawText(
                                "×",
                                indicatorX,
                                y + 9f,
                                textPaint
                            )
                        }
                        sf.fret == 0 -> {
                            val dotColor = if (sf.intervalLabel == "1") PianoRootHighlight else PianoToneHighlight
                            drawCircle(
                                color = dotColor,
                                radius = 15f,
                                center = Offset(indicatorX, y),
                                style = Stroke(width = 3.5f)
                            )
                            textPaint.color = onSurface.toArgb()
                            textPaint.textSize = 20f
                            drawContext.canvas.nativeCanvas.drawText(
                                sf.intervalLabel,
                                indicatorX,
                                y + 7f,
                                textPaint
                            )
                        }
                        else -> {
                            val relFret = (sf.fret - startFret) + 1
                            if (relFret in 1..visibleFrets) {
                                val cx = leftMargin + (relFret - 0.5f) * fretWidth
                                val dotColor = when {
                                    sf.intervalLabel == "1" -> PianoRootHighlight
                                    sf.intervalLabel in listOf("7", "b7", "bb7", "9", "11", "13") -> PianoExtensionHighlight
                                    else -> PianoToneHighlight
                                }
                                val useDarkText = sf.intervalLabel == "1"
                                drawCircle(
                                    color = dotColor,
                                    radius = 18f,
                                    center = Offset(cx, y)
                                )
                                textPaint.color = if (useDarkText) Color(0xFF141B2D).toArgb() else Color.White.toArgb()
                                textPaint.textSize = 21f
                                drawContext.canvas.nativeCanvas.drawText(
                                    sf.intervalLabel,
                                    cx,
                                    y + 7f,
                                    textPaint
                                )
                            }
                        }
                    }
                }
            }

            // Tablature / Fret summary strip
            val tabSummary = guitarFrets.joinToString("  ") { sf ->
                val fStr = if (sf.fret < 0) "X" else sf.fret.toString()
                "${sf.stringName}:$fStr"
            }
            Text(
                text = "Posisi Senar (6→1): $tabSummary",
                style = MaterialTheme.typography.labelSmall,
                color = onSurfaceVariant
            )
        }
    }
}
