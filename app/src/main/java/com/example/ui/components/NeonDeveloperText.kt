package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SplashElectricCyan
import com.example.ui.theme.SplashWarmGold

/**
 * Renders developer attribution text with screen-width-proportional sizing,
 * bold typography, multi-color neon gradient fill, and layered neon glow.
 */
@Composable
fun NeonDeveloperText(
    text: String,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Center,
    widthScaleFactor: Float = 0.044f,
    minSp: Float = 15f,
    maxSp: Float = 22f
) {
    val rainbowNeonColors = listOf(
        SplashElectricCyan,          // Electric Cyan
        Color(0xFF4CFFB5),           // Neon Mint
        SplashWarmGold,              // Warm Gold
        Color(0xFFFF6EC7),           // Neon Magenta Pink
        Color(0xFF9D7BFF),           // Electric Violet
        SplashElectricCyan           // Loop back to Cyan
    )

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = when (textAlign) {
            TextAlign.Start, TextAlign.Left -> Alignment.CenterStart
            TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
            else -> Alignment.Center
        }
    ) {
        val proportionalSp = (maxWidth.value * widthScaleFactor).coerceIn(minSp, maxSp)
        val fontSize = proportionalSp.sp
        val lineHeight = (proportionalSp * 1.32f).sp

        Box(
            contentAlignment = when (textAlign) {
                TextAlign.Start, TextAlign.Left -> Alignment.CenterStart
                TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
                else -> Alignment.Center
            }
        ) {
            // Back Layer 1: Wide outer neon magenta/cyan bloom + subtle 3D depth
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    letterSpacing = 0.4.sp,
                    color = Color(0xFF061028),
                    shadow = Shadow(
                        color = SplashElectricCyan.copy(alpha = 0.92f),
                        offset = Offset(0f, 0f),
                        blurRadius = 28f
                    )
                ),
                textAlign = textAlign,
                modifier = Modifier.offset(x = 1.dp, y = 1.5.dp)
            )

            // Back Layer 2: Secondary warm neon aura
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    letterSpacing = 0.4.sp,
                    color = Color.Transparent,
                    shadow = Shadow(
                        color = Color(0xFFFF6EC7).copy(alpha = 0.55f),
                        offset = Offset(0f, 0f),
                        blurRadius = 18f
                    )
                ),
                textAlign = textAlign
            )

            // Front Layer: Crisp Bold Rainbow-Neon Gradient Text
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = PlusJakartaSansFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = fontSize,
                    lineHeight = lineHeight,
                    letterSpacing = 0.4.sp,
                    brush = Brush.horizontalGradient(colors = rainbowNeonColors),
                    shadow = Shadow(
                        color = SplashWarmGold.copy(alpha = 0.55f),
                        offset = Offset(0f, 1f),
                        blurRadius = 12f
                    )
                ),
                textAlign = textAlign
            )
        }
    }
}
