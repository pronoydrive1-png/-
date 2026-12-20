package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.PurplePlayful
import com.example.ui.theme.RosePinkBright
import com.example.ui.theme.SkyBlue
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiParticle(
    val color: Color,
    val angleRad: Float,
    val speed: Float,
    val spinSpeed: Float,
    val widthDp: Float,
    val heightDp: Float,
    val startXFraction: Float
)

@Composable
fun ConfettiOverlay(
    visible: Boolean,
    praiseText: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(0f) }
    val particles = remember(visible) {
        val palette = listOf(RosePinkBright, AmberGold, EmeraldGreen, SkyBlue, PurplePlayful, Color(0xFFFF7043))
        List(56) {
            val angleDeg = Random.nextFloat() * 140f - 160f // spread upward arc
            ConfettiParticle(
                color = palette.random(),
                angleRad = Math.toRadians(angleDeg.toDouble()).toFloat(),
                speed = Random.nextFloat() * 0.55f + 0.35f,
                spinSpeed = Random.nextFloat() * 720f - 360f,
                widthDp = Random.nextFloat() * 6f + 6f,
                heightDp = Random.nextFloat() * 4f + 4f,
                startXFraction = 0.25f + Random.nextFloat() * 0.5f
            )
        }
    }

    LaunchedEffect(visible) {
        if (visible) {
            progress.snapTo(0f)
            progress.animateTo(1f, animationSpec = tween(durationMillis = 2000, easing = LinearEasing))
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        if (visible) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val t = progress.value
                val gravity = size.height * 0.85f
                particles.forEach { p ->
                    val startX = size.width * p.startXFraction
                    val startY = size.height * 0.65f
                    val dist = p.speed * size.height * 0.9f
                    val x = startX + cos(p.angleRad) * dist * t
                    val y = startY + sin(p.angleRad) * dist * t + 0.5f * gravity * t * t
                    val alpha = (1f - t * 0.85f).coerceIn(0f, 1f)
                    if (y < size.height + 40f && alpha > 0.02f) {
                        rotate(degrees = p.spinSpeed * t, pivot = Offset(x, y)) {
                            drawRect(
                                color = p.color.copy(alpha = alpha),
                                topLeft = Offset(x - p.widthDp.dp.toPx() / 2f, y - p.heightDp.dp.toPx() / 2f),
                                size = Size(p.widthDp.dp.toPx(), p.heightDp.dp.toPx())
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + scaleIn(spring(dampingRatio = 0.58f, stiffness = 420f), initialScale = 0.65f),
            exit = fadeOut(tween(240)) + scaleOut(tween(240, easing = FastOutSlowInEasing), targetScale = 0.8f)
        ) {
            Box(
                modifier = Modifier
                    .shadow(16.dp, RoundedCornerShape(22.dp))
                    .background(
                        brush = Brush.horizontalGradient(listOf(AmberGold, RosePinkBright)),
                        shape = RoundedCornerShape(22.dp)
                    )
                    .border(2.dp, Color.White, RoundedCornerShape(22.dp))
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Text(
                    text = praiseText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                )
            }
        }
    }
}
