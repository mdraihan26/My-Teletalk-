package com.example.ui.auth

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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Clean, background-free 3-stage Teletalk splash animation using the exact transparent
 * white Bengali wordmark ("টেলিটক / আমাদের ফোন") and authentic white wave emblem on flat #6CB242 green.
 */
@Composable
fun SplashWelcomeScreen(onFinished: () -> Unit) {
    val strings = LocalAppStrings.current

    val titleAlpha = remember { Animatable(0f) }
    val titleOffsetY = remember { Animatable(-20f) }
    val welcomeProgress = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.2f) }
    val logoAlpha = remember { Animatable(0f) }
    val particleProgress = remember { Animatable(0f) }
    val particleFadeOut = remember { Animatable(1f) }
    val lockupReveal = remember { Animatable(0f) }
    val finalBreath = remember { Animatable(1f) }

    val infinite = rememberInfiniteTransition(label = "splash_float")
    val shapeFloat by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "float"
    )

    LaunchedEffect(Unit) {
        // Stage 1: Welcome text + fading divider reveal
        launch {
            titleAlpha.animateTo(1f, tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            titleOffsetY.animateTo(0f, spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            delay(180)
            welcomeProgress.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }

        // Stage 2: Transparent white wave emblem springs in + delicate geometric shapes burst outward
        launch {
            delay(320)
            logoAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320)
            logoScale.animateTo(
                1f,
                spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(460)
            particleProgress.animateTo(
                1f,
                spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessVeryLow)
            )
        }

        // Stage 3: Shapes gracefully fade out -> wave glides right & exact "টেলিটক / আমাদের ফোন" wordmark reveals on left
        delay(1450)
        launch {
            particleFadeOut.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
        }
        launch {
            lockupReveal.animateTo(
                1f,
                spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessLow)
            )
        }
        delay(620)
        finalBreath.animateTo(1.035f, tween(340, easing = FastOutSlowInEasing))
        finalBreath.animateTo(1f, tween(340, easing = FastOutSlowInEasing))

        delay(860)
        onFinished()
    }

    // Pure flat authentic Teletalk green (#6CB242) with ZERO backdrop box/circle behind the logo
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF6CB242))
            .clickable(onClick = onFinished),
        contentAlignment = Alignment.Center
    ) {
        // Only crisp geometric floating shapes during Stage 2 (completely transparent background)
        val burst = particleProgress.value
        val pAlpha = particleFadeOut.value * burst.coerceIn(0f, 1f)
        if (pAlpha > 0.01f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height * 0.54f
                val baseR = size.minDimension * 0.24f

                val specs = listOf(
                    Triple(-95f, 0.96f, 0),   // triangle
                    Triple(-52f, 1.12f, 1),   // plus
                    Triple(-15f, 1.06f, 3),   // square
                    Triple(26f, 1.12f, 2),    // circle
                    Triple(68f, 1.02f, 0),    // triangle
                    Triple(112f, 1.10f, 1),   // plus
                    Triple(150f, 0.98f, 3),   // square
                    Triple(182f, 1.14f, 1),   // plus
                    Triple(216f, 1.02f, 2)    // circle
                )
                specs.forEachIndexed { idx, (angleDeg, distMult, kind) ->
                    val rad = (angleDeg + shapeFloat * 0.08f) * (PI / 180.0)
                    val spread = baseR * distMult * (0.35f + 0.70f * burst + (1f - particleFadeOut.value) * 0.45f)
                    val px = cx + (cos(rad) * spread).toFloat()
                    val py = cy + (sin(rad) * spread).toFloat()
                    val s = (if (idx % 2 == 0) 9.dp else 7.5.dp).toPx() * (0.45f + 0.55f * burst)
                    val col = Color.White.copy(alpha = (0.76f * pAlpha).coerceIn(0f, 0.76f))
                    val strokeW = 2.4.dp.toPx()

                    when (kind) {
                        0 -> {
                            val path = Path().apply {
                                moveTo(px, py - s)
                                lineTo(px - s * 0.88f, py + s * 0.72f)
                                lineTo(px + s * 0.88f, py + s * 0.72f)
                                close()
                            }
                            rotate(degrees = 12f + shapeFloat * 0.18f, pivot = Offset(px, py)) {
                                drawPath(path, col, style = Stroke(width = strokeW))
                            }
                        }
                        1 -> {
                            rotate(degrees = shapeFloat * 0.25f, pivot = Offset(px, py)) {
                                drawLine(col, Offset(px - s * 0.75f, py), Offset(px + s * 0.75f, py), strokeWidth = strokeW, cap = StrokeCap.Round)
                                drawLine(col, Offset(px, py - s * 0.75f), Offset(px, py + s * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
                            }
                        }
                        2 -> {
                            drawCircle(col, radius = s * 0.70f, center = Offset(px, py), style = Stroke(width = strokeW))
                        }
                        else -> {
                            rotate(degrees = 20f - shapeFloat * 0.22f, pivot = Offset(px, py)) {
                                drawRect(
                                    color = col,
                                    topLeft = Offset(px - s * 0.62f, py - s * 0.62f),
                                    size = Size(s * 1.24f, s * 1.24f),
                                    style = Stroke(width = strokeW)
                                )
                            }
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .offset(y = (-24).dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = strings.welcomeTitle,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .alpha(titleAlpha.value)
                    .offset { IntOffset(0, titleOffsetY.value.roundToInt()) }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Thin fading divider with centered "এ"
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .width((200f * welcomeProgress.value).dp)
                    .alpha(welcomeProgress.value)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Transparent, Color.White.copy(alpha = 0.92f))
                            )
                        )
                )
                Text(
                    text = "  এ  ",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(1.2.dp)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.White.copy(alpha = 0.92f), Color.Transparent)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = strings.welcomeSub,
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Normal,
                modifier = Modifier.alpha(welcomeProgress.value)
            )

            Spacer(modifier = Modifier.height(42.dp))

            // Background-free lockup: authentic transparent Bengali wordmark + transparent white wave emblem
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.scale(finalBreath.value)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_teletalk_bn_wordmark),
                    contentDescription = "টেলিটক আমাদের ফোন",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .width((176f * lockupReveal.value).dp)
                        .height(118.dp)
                        .alpha(lockupReveal.value.coerceIn(0f, 1f))
                        .offset {
                            val dx = ((1f - lockupReveal.value) * -22f).dp.roundToPx()
                            IntOffset(dx, 3.dp.roundToPx())
                        }
                )
                Spacer(modifier = Modifier.width((6f * lockupReveal.value).dp))

                Image(
                    painter = painterResource(R.drawable.ic_teletalk_wave_logo),
                    contentDescription = "Teletalk wave logo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size((118f - 8f * lockupReveal.value).dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value)
                )
            }
        }
    }
}
