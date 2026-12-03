package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.NeonDeveloperText
import com.example.ui.components.ThreeDActionButton
import com.example.ui.components.ThreeDHeadlineText
import com.example.ui.theme.HarmoniPediaTheme
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.SplashDeepIndigo
import com.example.ui.theme.SplashElectricCyan
import com.example.ui.theme.SplashMidnightBlue
import com.example.ui.theme.SplashSilverWhite
import com.example.ui.theme.SplashWarmGold
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val logoScale = remember { Animatable(0.82f) }
    val contentAlpha = remember { Animatable(0.25f) }
    var hasNavigated by remember { mutableStateOf(false) }

    fun finishOnce() {
        if (!hasNavigated) {
            hasNavigated = true
            onFinished()
        }
    }

    LaunchedEffect(Unit) {
        launch {
            contentAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
            )
        }
        launch {
            logoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    // Slow continuous neon soundwave phase animation
    val infiniteTransition = rememberInfiniteTransition(label = "neonWaveTransition")
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )
    val floatOffsetDp by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffsetDp"
    )
    val tiltYDeg by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tiltYDeg"
    )

    val wavePath = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SplashMidnightBlue,
                        SplashDeepIndigo,
                        SplashMidnightBlue
                    )
                )
            )
            .testTag("splash_screen")
    ) {
        // Futuristic neon cyan soundwave ribbons & soft ambient bokeh
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 1f || h <= 1f) return@Canvas

            // Soft ambient bokeh orbs
            val bokehSpots = listOf(
                Triple(0.18f, 0.20f, 38f) to SplashElectricCyan.copy(alpha = 0.09f),
                Triple(0.84f, 0.25f, 48f) to SplashElectricCyan.copy(alpha = 0.07f),
                Triple(0.14f, 0.68f, 44f) to SplashWarmGold.copy(alpha = 0.06f),
                Triple(0.88f, 0.72f, 34f) to SplashElectricCyan.copy(alpha = 0.08f)
            )
            bokehSpots.forEach { (pos, color) ->
                drawCircle(
                    color = color,
                    radius = pos.third,
                    center = Offset(w * pos.first, h * pos.second)
                )
            }

            // Dual radial neon glow behind the 3D center emblem
            val emblemCenter = Offset(w * 0.5f, h * 0.37f)
            val cyanRadius = (w.coerceAtMost(h) * 0.48f * glowPulse).coerceAtLeast(16f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashElectricCyan.copy(alpha = 0.24f),
                        SplashElectricCyan.copy(alpha = 0.07f),
                        Color.Transparent
                    ),
                    center = emblemCenter,
                    radius = cyanRadius
                ),
                center = emblemCenter,
                radius = cyanRadius
            )

            val goldRadius = (w.coerceAtMost(h) * 0.30f * glowPulse).coerceAtLeast(12f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        SplashWarmGold.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.33f),
                    radius = goldRadius
                ),
                center = Offset(w * 0.5f, h * 0.33f),
                radius = goldRadius
            )

            // Thin layered cyan neon frequency wave strands moving slowly across background
            val strandCount = 6
            val steps = 28
            for (s in 0 until strandCount) {
                val baseY = h * (0.37f + (s - 2.5f) * 0.016f)
                val amp = h * (0.042f + s * 0.004f)
                val phaseOffset = wavePhase + s * 0.42f
                val alpha = 0.26f - (s * 0.03f)

                wavePath.reset()
                for (step in 0..steps) {
                    val t = step / steps.toFloat()
                    val x = w * t
                    val envelope = sin(t * PI).toFloat() // taper gently near edges
                    val y = baseY + sin(t * 2.4f * PI.toFloat() + phaseOffset) * amp * (0.45f + 0.55f * envelope)
                    if (step == 0) {
                        wavePath.moveTo(x, y)
                    } else {
                        wavePath.lineTo(x, y)
                    }
                }
                drawPath(
                    path = wavePath,
                    color = SplashElectricCyan.copy(alpha = alpha),
                    style = Stroke(width = if (s == 0) 3.2f else 1.8f, cap = StrokeCap.Round)
                )
            }
        }

        // Foreground Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(0.9f))

            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxWidth()
                    .alpha(contentAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Dynamic 3D Levitating & Tilting Neon Open Book + Piano + G-Clef
                HarmoniPedia3DNeonEmblem(
                    glowPulse = glowPulse,
                    wavePhase = wavePhase,
                    floatProgress = (floatOffsetDp + 5f) / 10f,
                    modifier = Modifier
                        .size(234.dp)
                        .scale(logoScale.value)
                        .graphicsLayer {
                            translationY = floatOffsetDp * density
                            rotationY = tiltYDeg
                            rotationX = 4f
                            cameraDistance = 14f * density
                        }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 3D Extruded & Cyan Neon Glow Title ("HarmoniPedia")
                ThreeDHeadlineText(
                    text = stringResource(R.string.app_name),
                    fontSize = 36.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 0.8.sp,
                    frontColors = listOf(
                        Color(0xFFFFFFFF),
                        Color(0xFFD6FAFF),
                        Color(0xFF7BEBFF)
                    ),
                    extrudeDeepColor = Color(0xFF041029),
                    extrudeMidColor = Color(0xFF145DA0),
                    glowColor = SplashElectricCyan
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3D Warm Gold Glow Tagline
                ThreeDHeadlineText(
                    text = stringResource(R.string.app_tagline),
                    fontSize = 15.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp,
                    frontColors = listOf(
                        Color(0xFFFFF5C0),
                        SplashWarmGold,
                        Color(0xFFFFB300)
                    ),
                    extrudeDeepColor = Color(0xFF1D1100),
                    extrudeMidColor = Color(0xFF7C4D00),
                    glowColor = SplashWarmGold
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Dynamic 3D Tactile Entry Button ("Mulai Belajar")
                ThreeDActionButton(
                    onClick = ::finishOnce,
                    topColor = Color(0xFFFFEC8B),
                    faceColor = SplashWarmGold,
                    bottomLipColor = Color(0xFFB27300),
                    borderGlowColor = SplashElectricCyan,
                    contentColor = SplashMidnightBlue,
                    cornerRadius = 18.dp,
                    extrusionDepth = 6.dp,
                    contentPadding = PaddingValues(horizontal = 30.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("splash_start_button")
                ) {
                    Text(
                        text = stringResource(R.string.splash_start_learning),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.4.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Subtle futuristic horizontal glow divider + Footer credit
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(contentAlpha.value)
                    .padding(bottom = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(1.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    SplashElectricCyan.copy(alpha = 0.45f),
                                    SplashSilverWhite.copy(alpha = 0.55f),
                                    SplashElectricCyan.copy(alpha = 0.45f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Spacer(modifier = Modifier.height(12.dp))
                NeonDeveloperText(
                    text = stringResource(R.string.developer_copyright),
                    textAlign = TextAlign.Center,
                    widthScaleFactor = 0.043f,
                    minSp = 15f,
                    maxSp = 22f,
                    modifier = Modifier.testTag("splash_developer_footer")
                )
            }
        }
    }
}

@Composable
private fun HarmoniPedia3DNeonEmblem(
    glowPulse: Float,
    wavePhase: Float,
    floatProgress: Float,
    modifier: Modifier = Modifier
) {
    val dropShadowPath = remember { Path() }
    val outerCoverPath = remember { Path() }
    val pageThicknessPath = remember { Path() }
    val leftPagePath = remember { Path() }
    val rightPagePath = remember { Path() }
    val leftGlossPath = remember { Path() }
    val rightGlossPath = remember { Path() }
    val neonRimLeft = remember { Path() }
    val neonRimRight = remember { Path() }
    val gClefPath = remember { Path() }
    val gClefReflection = remember { Path() }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 1f || h <= 1f) return@Canvas

        // 0. Dynamic levitation shadow floor oval
        val shadowScale = 0.92f + (floatProgress * 0.08f)
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF01030B).copy(alpha = 0.65f),
                    SplashElectricCyan.copy(alpha = 0.14f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.94f),
                radius = w * 0.44f * shadowScale
            ),
            topLeft = Offset(w * (0.5f - 0.42f * shadowScale), h * 0.87f),
            size = Size(w * 0.84f * shadowScale, h * 0.11f)
        )

        // 1. Multi-layered 3D Drop Shadow beneath the open book
        dropShadowPath.reset()
        dropShadowPath.moveTo(w * 0.08f, h * 0.44f)
        dropShadowPath.lineTo(w * 0.50f, h * 0.56f)
        dropShadowPath.lineTo(w * 0.92f, h * 0.44f)
        dropShadowPath.lineTo(w * 0.88f, h * 0.92f)
        dropShadowPath.lineTo(w * 0.50f, h * 0.99f)
        dropShadowPath.lineTo(w * 0.12f, h * 0.92f)
        dropShadowPath.close()
        drawPath(dropShadowPath, color = Color(0xFF020510).copy(alpha = 0.72f))

        // 2. 3D Thick Metallic Indigo Book Cover & Extruded Base Edge
        outerCoverPath.reset()
        outerCoverPath.moveTo(w * 0.07f, h * 0.34f)
        outerCoverPath.lineTo(w * 0.50f, h * 0.45f)
        outerCoverPath.lineTo(w * 0.93f, h * 0.34f)
        outerCoverPath.lineTo(w * 0.90f, h * 0.87f)
        outerCoverPath.lineTo(w * 0.50f, h * 0.97f)
        outerCoverPath.lineTo(w * 0.10f, h * 0.87f)
        outerCoverPath.close()
        drawPath(
            path = outerCoverPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF1A3A78), Color(0xFF0B1738))
            )
        )
        drawPath(
            path = outerCoverPath,
            color = SplashElectricCyan.copy(alpha = 0.48f),
            style = Stroke(width = 2.5f, join = StrokeJoin.Round)
        )

        // 2b. 3D Stacked Page Thickness Rim
        pageThicknessPath.reset()
        pageThicknessPath.moveTo(w * 0.105f, h * 0.81f)
        pageThicknessPath.lineTo(w * 0.50f, h * 0.90f)
        pageThicknessPath.lineTo(w * 0.895f, h * 0.81f)
        pageThicknessPath.lineTo(w * 0.885f, h * 0.855f)
        pageThicknessPath.lineTo(w * 0.50f, h * 0.945f)
        pageThicknessPath.lineTo(w * 0.115f, h * 0.855f)
        pageThicknessPath.close()
        drawPath(
            path = pageThicknessPath,
            brush = Brush.horizontalGradient(
                colors = listOf(Color(0xFF8AA8DE), Color(0xFFE3EDFF), Color(0xFF8AA8DE))
            )
        )

        // 3. Left & Right Glossy 3D Pages (Perspective Open Book)
        leftPagePath.reset()
        leftPagePath.moveTo(w * 0.11f, h * 0.30f)
        leftPagePath.lineTo(w * 0.49f, h * 0.41f)
        leftPagePath.lineTo(w * 0.49f, h * 0.90f)
        leftPagePath.lineTo(w * 0.13f, h * 0.81f)
        leftPagePath.close()
        drawPath(
            path = leftPagePath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF285EB8), Color(0xFF13295C)),
                start = Offset(w * 0.12f, h * 0.30f),
                end = Offset(w * 0.49f, h * 0.72f)
            )
        )

        rightPagePath.reset()
        rightPagePath.moveTo(w * 0.89f, h * 0.30f)
        rightPagePath.lineTo(w * 0.51f, h * 0.41f)
        rightPagePath.lineTo(w * 0.51f, h * 0.90f)
        rightPagePath.lineTo(w * 0.87f, h * 0.81f)
        rightPagePath.close()
        drawPath(
            path = rightPagePath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFF1B3F8A), Color(0xFF2E6ED0)),
                start = Offset(w * 0.51f, h * 0.41f),
                end = Offset(w * 0.89f, h * 0.30f)
            )
        )

        // Glossy top-half specular highlights on book pages
        leftGlossPath.reset()
        leftGlossPath.moveTo(w * 0.13f, h * 0.32f)
        leftGlossPath.lineTo(w * 0.47f, h * 0.42f)
        leftGlossPath.lineTo(w * 0.47f, h * 0.62f)
        leftGlossPath.lineTo(w * 0.13f, h * 0.53f)
        leftGlossPath.close()
        drawPath(
            path = leftGlossPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.22f),
                    SplashElectricCyan.copy(alpha = 0.06f)
                )
            )
        )

        rightGlossPath.reset()
        rightGlossPath.moveTo(w * 0.87f, h * 0.32f)
        rightGlossPath.lineTo(w * 0.53f, h * 0.42f)
        rightGlossPath.lineTo(w * 0.53f, h * 0.62f)
        rightGlossPath.lineTo(w * 0.87f, h * 0.53f)
        rightGlossPath.close()
        drawPath(
            path = rightGlossPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.20f),
                    SplashElectricCyan.copy(alpha = 0.05f)
                )
            )
        )

        // 4. 3D Piano Keys along the lower portion of the open book pages
        val leftWhitePanel = Path().apply {
            moveTo(w * 0.13f, h * 0.56f)
            lineTo(w * 0.485f, h * 0.65f)
            lineTo(w * 0.485f, h * 0.89f)
            lineTo(w * 0.135f, h * 0.80f)
            close()
        }
        drawPath(
            path = leftWhitePanel,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD5E2FA))
            )
        )

        val rightWhitePanel = Path().apply {
            moveTo(w * 0.515f, h * 0.65f)
            lineTo(w * 0.87f, h * 0.56f)
            lineTo(w * 0.865f, h * 0.80f)
            lineTo(w * 0.515f, h * 0.89f)
            close()
        }
        drawPath(
            path = rightWhitePanel,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFD5E2FA))
            )
        )

        // Perspective key dividers (left page)
        val leftDividers = listOf(0.20f, 0.27f, 0.34f, 0.415f)
        leftDividers.forEach { xRatio ->
            val t = (xRatio - 0.13f) / (0.485f - 0.13f)
            val topY = h * (0.56f + t * 0.09f)
            val botY = h * (0.80f + t * 0.09f)
            drawLine(
                color = Color(0xFF42598A),
                start = Offset(w * xRatio, topY),
                end = Offset(w * xRatio, botY),
                strokeWidth = 2.2f
            )
        }

        // Perspective key dividers (right page)
        val rightDividers = listOf(0.585f, 0.66f, 0.73f, 0.80f)
        rightDividers.forEach { xRatio ->
            val t = (xRatio - 0.515f) / (0.87f - 0.515f)
            val topY = h * (0.65f - t * 0.09f)
            val botY = h * (0.89f - t * 0.09f)
            drawLine(
                color = Color(0xFF42598A),
                start = Offset(w * xRatio, topY),
                end = Offset(w * xRatio, botY),
                strokeWidth = 2.2f
            )
        }

        // 3D Black Piano Keys (with 3D bevel depth + top cyan highlight)
        val leftBlackKeys = listOf(0.185f, 0.255f, 0.395f)
        leftBlackKeys.forEach { xRatio ->
            val t = (xRatio - 0.13f) / (0.485f - 0.13f)
            val topY = h * (0.565f + t * 0.088f)
            // Extruded side depth
            drawRoundRect(
                color = Color(0xFF030612),
                topLeft = Offset(w * xRatio + 3f, topY + 4f),
                size = Size(w * 0.036f, h * 0.148f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF283A6B), Color(0xFF0A1024))
                ),
                topLeft = Offset(w * xRatio, topY),
                size = Size(w * 0.036f, h * 0.145f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawLine(
                color = SplashElectricCyan.copy(alpha = 0.65f),
                start = Offset(w * xRatio + 2f, topY + 2f),
                end = Offset(w * xRatio + w * 0.036f - 2f, topY + 2f),
                strokeWidth = 1.8f
            )
        }

        val rightBlackKeys = listOf(0.568f, 0.642f, 0.780f)
        rightBlackKeys.forEach { xRatio ->
            val t = (xRatio - 0.515f) / (0.87f - 0.515f)
            val topY = h * (0.648f - t * 0.088f)
            drawRoundRect(
                color = Color(0xFF030612),
                topLeft = Offset(w * xRatio - 3f, topY + 4f),
                size = Size(w * 0.036f, h * 0.148f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF283A6B), Color(0xFF0A1024))
                ),
                topLeft = Offset(w * xRatio, topY),
                size = Size(w * 0.036f, h * 0.145f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawLine(
                color = SplashElectricCyan.copy(alpha = 0.65f),
                start = Offset(w * xRatio + 2f, topY + 2f),
                end = Offset(w * xRatio + w * 0.036f - 2f, topY + 2f),
                strokeWidth = 1.8f
            )
        }

        // Dynamic orbiting neon music sparkles around the 3D emblem
        val orbitAngles = listOf(0.2f, 2.2f, 4.1f)
        orbitAngles.forEachIndexed { idx, baseAngle ->
            val angle = baseAngle + wavePhase * (if (idx % 2 == 0) 0.5f else -0.4f)
            val sx = w * 0.50f + cos(angle) * w * (0.37f + idx * 0.03f)
            val sy = h * 0.24f + sin(angle) * h * 0.10f
            val sparkColor = if (idx % 2 == 0) SplashElectricCyan else SplashWarmGold
            drawCircle(
                color = sparkColor.copy(alpha = 0.28f),
                radius = 7f,
                center = Offset(sx, sy)
            )
            drawCircle(
                color = sparkColor,
                radius = 2.8f,
                center = Offset(sx, sy)
            )
        }

        // 5. Electric Cyan Neon Rim Lighting around book pages & spine
        neonRimLeft.reset()
        neonRimLeft.moveTo(w * 0.11f, h * 0.54f)
        neonRimLeft.lineTo(w * 0.11f, h * 0.30f)
        neonRimLeft.lineTo(w * 0.495f, h * 0.41f)
        neonRimLeft.lineTo(w * 0.495f, h * 0.90f)

        neonRimRight.reset()
        neonRimRight.moveTo(w * 0.89f, h * 0.54f)
        neonRimRight.lineTo(w * 0.89f, h * 0.30f)
        neonRimRight.lineTo(w * 0.505f, h * 0.41f)
        neonRimRight.lineTo(w * 0.505f, h * 0.90f)

        // Outer soft neon aura
        drawPath(
            path = neonRimLeft,
            color = SplashElectricCyan.copy(alpha = 0.42f),
            style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = neonRimRight,
            color = SplashElectricCyan.copy(alpha = 0.42f),
            style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Bright neon cyan-white core edge
        drawPath(
            path = neonRimLeft,
            color = Color(0xFFA8F6FF),
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = neonRimRight,
            color = Color(0xFFA8F6FF),
            style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // 6. Warm Gold (#FFD54F) Reflection Cast onto Glossy Book Center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    SplashWarmGold.copy(alpha = 0.32f * glowPulse.coerceAtMost(1.05f)),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.48f),
                radius = w * 0.20f
            ),
            center = Offset(w * 0.50f, h * 0.48f),
            radius = w * 0.20f
        )

        // Subtle inverted reflection hint on glossy pages
        gClefReflection.reset()
        gClefReflection.moveTo(w * 0.44f, h * 0.51f)
        gClefReflection.cubicTo(w * 0.38f, h * 0.55f, w * 0.41f, h * 0.61f, w * 0.46f, h * 0.57f)
        gClefReflection.moveTo(w * 0.56f, h * 0.51f)
        gClefReflection.cubicTo(w * 0.62f, h * 0.55f, w * 0.59f, h * 0.61f, w * 0.54f, h * 0.57f)
        drawPath(
            path = gClefReflection,
            color = SplashWarmGold.copy(alpha = 0.25f),
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )

        // 7. 3D Luminous Warm Gold (#FFD54F) G-Clef Rising Above the Spine
        gClefPath.reset()
        gClefPath.moveTo(w * 0.525f, h * 0.39f)
        gClefPath.cubicTo(
            w * 0.455f, h * 0.39f,
            w * 0.445f, h * 0.30f,
            w * 0.515f, h * 0.295f
        )
        gClefPath.cubicTo(
            w * 0.605f, h * 0.29f,
            w * 0.610f, h * 0.445f,
            w * 0.495f, h * 0.450f
        )
        gClefPath.cubicTo(
            w * 0.385f, h * 0.450f,
            w * 0.405f, h * 0.260f,
            w * 0.515f, h * 0.170f
        )
        gClefPath.cubicTo(
            w * 0.575f, h * 0.115f,
            w * 0.555f, h * 0.035f,
            w * 0.495f, h * 0.045f
        )
        gClefPath.cubicTo(
            w * 0.450f, h * 0.055f,
            w * 0.495f, h * 0.290f,
            w * 0.512f, h * 0.545f
        )
        gClefPath.cubicTo(
            w * 0.520f, h * 0.605f,
            w * 0.440f, h * 0.612f,
            w * 0.432f, h * 0.555f
        )

        // Layer A: Deep 3D shadow behind G-clef
        drawPath(
            path = gClefPath,
            color = Color(0xFF050816).copy(alpha = 0.65f),
            style = Stroke(width = w * 0.062f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Layer B: Soft gold neon outer glow
        drawPath(
            path = gClefPath,
            color = SplashWarmGold.copy(alpha = 0.42f),
            style = Stroke(width = w * 0.088f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Layer C: Rich Warm Gold (#FFD54F) 3D body
        drawPath(
            path = gClefPath,
            color = SplashWarmGold,
            style = Stroke(width = w * 0.046f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Layer D: Specular glossy highlight ridge
        drawPath(
            path = gClefPath,
            color = Color(0xFFFFF6D1),
            style = Stroke(width = w * 0.014f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Bottom curl tip dot
        drawCircle(
            color = SplashWarmGold,
            radius = w * 0.028f,
            center = Offset(w * 0.432f, h * 0.555f)
        )
        drawCircle(
            color = Color(0xFFFFF6D1),
            radius = w * 0.011f,
            center = Offset(w * 0.430f, h * 0.552f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SplashScreenPreview() {
    HarmoniPediaTheme {
        SplashScreen(onFinished = {})
    }
}
