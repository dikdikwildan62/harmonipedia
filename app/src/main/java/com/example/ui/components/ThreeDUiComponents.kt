package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SplashDeepIndigo
import com.example.ui.theme.SplashElectricCyan
import com.example.ui.theme.SplashMidnightBlue
import com.example.ui.theme.SplashWarmGold

/**
 * Multi-layered 3D extruded headline text with subtle neon glow for dynamic depth.
 */
@Composable
fun ThreeDHeadlineText(
    text: String,
    fontSize: TextUnit,
    lineHeight: TextUnit,
    frontColors: List<Color>,
    extrudeDeepColor: Color,
    extrudeMidColor: Color,
    glowColor: Color,
    modifier: Modifier = Modifier,
    fontFamily: FontFamily = PlusJakartaSansFontFamily,
    fontWeight: FontWeight = FontWeight.ExtraBold,
    letterSpacing: TextUnit = 0.5.sp,
    textAlign: TextAlign = TextAlign.Center
) {
    val alignment = when (textAlign) {
        TextAlign.Start, TextAlign.Left -> Alignment.CenterStart
        TextAlign.End, TextAlign.Right -> Alignment.CenterEnd
        else -> Alignment.Center
    }

    val baseStyle = TextStyle(
        fontFamily = fontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = lineHeight,
        letterSpacing = letterSpacing
    )

    Box(modifier = modifier, contentAlignment = alignment) {
        // Deepest 3D extrusion base + outer neon aura
        Text(
            text = text,
            style = baseStyle.copy(
                color = extrudeDeepColor,
                shadow = Shadow(
                    color = glowColor.copy(alpha = 0.85f),
                    offset = Offset(0f, 4f),
                    blurRadius = 34f
                )
            ),
            textAlign = textAlign,
            modifier = Modifier.offset(x = 3.dp, y = 4.5.dp)
        )

        // Mid 3D bevel layer
        Text(
            text = text,
            style = baseStyle.copy(color = extrudeMidColor),
            textAlign = textAlign,
            modifier = Modifier.offset(x = 1.6.dp, y = 2.2.dp)
        )

        // Front metallic-neon gradient face
        Text(
            text = text,
            style = baseStyle.copy(
                brush = Brush.verticalGradient(colors = frontColors),
                shadow = Shadow(
                    color = glowColor.copy(alpha = 0.65f),
                    offset = Offset(0f, 1f),
                    blurRadius = 14f
                )
            ),
            textAlign = textAlign
        )
    }
}

/**
 * Tactile 3D extruded button with physical press-down depth, specular top highlight,
 * and glowing neon rim.
 */
@Composable
fun ThreeDActionButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    topColor: Color = Color(0xFFFFE57F),
    faceColor: Color = SplashWarmGold,
    bottomLipColor: Color = Color(0xFFB37400),
    borderGlowColor: Color = SplashElectricCyan,
    contentColor: Color = SplashMidnightBlue,
    cornerRadius: Dp = 18.dp,
    extrusionDepth: Dp = 6.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed) extrusionDepth - 1.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "threeDPressOffset"
    )
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "threeDPressScale"
    )

    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .scale(pressScale)
            .minimumInteractiveComponentSize()
            .padding(bottom = extrusionDepth)
            .drawBehind {
                // Soft ambient neon drop glow beneath 3D base
                val cornerPx = cornerRadius.toPx()
                drawRoundRect(
                    color = borderGlowColor.copy(alpha = if (isPressed) 0.35f else 0.22f),
                    topLeft = Offset(-2f, extrusionDepth.toPx() * 0.6f),
                    size = Size(size.width + 4f, size.height + extrusionDepth.toPx() * 0.9f),
                    cornerRadius = CornerRadius(cornerPx + 4f, cornerPx + 4f)
                )
            }
    ) {
        // 3D Bottom Extrusion Lip
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(y = extrusionDepth)
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            bottomLipColor,
                            bottomLipColor.copy(alpha = 0.85f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.Black.copy(alpha = 0.25f),
                    shape = shape
                )
        )

        // Raised Front 3D Face
        Surface(
            modifier = Modifier
                .offset(y = pressOffset)
                .clip(shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White),
                    role = Role.Button,
                    onClick = onClick
                ),
            shape = shape,
            color = Color.Transparent,
            border = BorderStroke(
                width = 1.4.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.85f),
                        borderGlowColor.copy(alpha = 0.75f)
                    )
                )
            )
        ) {
            Box(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                topColor,
                                faceColor,
                                faceColor.copy(alpha = 0.95f)
                            )
                        )
                    )
                    .padding(contentPadding),
                contentAlignment = Alignment.Center
            ) {
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        content = content
                    )
                }
            }
        }
    }
}

/**
 * Compact 3D glowing HarmoniPedia emblem medallion for app headers.
 */
@Composable
fun Mini3DLogoBadge(
    modifier: Modifier = Modifier
) {
    val gClefPath = remember { Path() }
    val leftPage = remember { Path() }
    val rightPage = remember { Path() }

    Box(
        modifier = modifier
            .size(46.dp)
            .drawBehind {
                // 3D base shadow rim
                drawRoundRect(
                    color = Color(0xFF060C22),
                    topLeft = Offset(2f, 6f),
                    size = Size(size.width - 2f, size.height - 2f),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
            }
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        SplashDeepIndigo,
                        SplashMidnightBlue
                    )
                )
            )
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(SplashElectricCyan, SplashWarmGold)
                ),
                shape = RoundedCornerShape(14.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(34.dp)) {
            val w = size.width
            val h = size.height

            // Mini open book
            leftPage.reset()
            leftPage.moveTo(w * 0.10f, h * 0.44f)
            leftPage.lineTo(w * 0.49f, h * 0.54f)
            leftPage.lineTo(w * 0.49f, h * 0.88f)
            leftPage.lineTo(w * 0.12f, h * 0.78f)
            leftPage.close()
            drawPath(leftPage, color = Color(0xFF285EB8))
            drawPath(leftPage, color = SplashElectricCyan.copy(alpha = 0.8f), style = Stroke(width = 1.6f))

            rightPage.reset()
            rightPage.moveTo(w * 0.90f, h * 0.44f)
            rightPage.lineTo(w * 0.51f, h * 0.54f)
            rightPage.lineTo(w * 0.51f, h * 0.88f)
            rightPage.lineTo(w * 0.88f, h * 0.78f)
            rightPage.close()
            drawPath(rightPage, color = Color(0xFF1B3F8A))
            drawPath(rightPage, color = SplashElectricCyan.copy(alpha = 0.8f), style = Stroke(width = 1.6f))

            // Mini golden G-clef silhouette
            gClefPath.reset()
            gClefPath.moveTo(w * 0.53f, h * 0.46f)
            gClefPath.cubicTo(w * 0.44f, h * 0.46f, w * 0.43f, h * 0.34f, w * 0.52f, h * 0.33f)
            gClefPath.cubicTo(w * 0.63f, h * 0.32f, w * 0.64f, h * 0.53f, w * 0.49f, h * 0.54f)
            gClefPath.cubicTo(w * 0.36f, h * 0.54f, w * 0.39f, h * 0.28f, w * 0.52f, h * 0.16f)
            gClefPath.cubicTo(w * 0.59f, h * 0.10f, w * 0.56f, h * 0.04f, w * 0.49f, h * 0.06f)
            gClefPath.cubicTo(w * 0.44f, h * 0.08f, w * 0.49f, h * 0.36f, w * 0.51f, h * 0.68f)
            gClefPath.cubicTo(w * 0.52f, h * 0.76f, w * 0.42f, h * 0.76f, w * 0.41f, h * 0.69f)

            drawPath(
                path = gClefPath,
                color = SplashWarmGold,
                style = Stroke(width = w * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
            drawPath(
                path = gClefPath,
                color = Color(0xFFFFF8DC),
                style = Stroke(width = w * 0.028f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}
