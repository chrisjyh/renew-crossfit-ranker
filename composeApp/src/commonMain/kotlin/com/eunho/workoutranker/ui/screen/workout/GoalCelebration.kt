package com.eunho.workoutranker.ui.screen.workout

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.eunho.workoutranker.resources.Res
import com.eunho.workoutranker.resources.goal_achieved
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.resources.stringResource

private const val PARTICLE_COUNT = 80
private const val FALL_DURATION_MILLIS = 2_000

private class ConfettiParticle(
    val startX: Float,       // 0..1 (화면 폭 비율)
    val fallSpeed: Float,    // 낙하 거리 배수
    val swayAmplitude: Float,
    val swayPhase: Float,
    val rotationSpeed: Float,
    val size: Float,         // dp
    val colorIndex: Int,
)

/**
 * 목표 달성 연출 — 컨페티 낙하 + 중앙 "목표 달성!" 배지
 * visible 동안 1회 재생 (deterministic seed라 재진입 시 동일 패턴)
 * */
@Composable
fun GoalCelebration(
    modifier: Modifier = Modifier,
) {
    val particles = remember {
        val random = Random(42)
        List(PARTICLE_COUNT) {
            ConfettiParticle(
                startX = random.nextFloat(),
                fallSpeed = 0.7f + random.nextFloat() * 0.6f,
                swayAmplitude = 0.02f + random.nextFloat() * 0.05f,
                swayPhase = random.nextFloat() * 6.28f,
                rotationSpeed = (random.nextFloat() - 0.5f) * 1_440f,
                size = 6f + random.nextFloat() * 6f,
                colorIndex = random.nextInt(4),
            )
        }
    }
    val colors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        Color.White,
    )

    // 낙하 진행도 0 -> 1
    val fallProgress = remember { Animatable(0f) }
    // 배지 스케일 (스프링 오버슈트)
    val badgeScale = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        badgeScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow,
            )
        )
    }
    LaunchedEffect(Unit) {
        fallProgress.animateTo(1f, animationSpec = tween(FALL_DURATION_MILLIS))
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val progress = fallProgress.value
            // 후반부 페이드아웃
            val alpha = if (progress > 0.7f) (1f - progress) / 0.3f else 1f
            particles.forEach { particle ->
                val y = size.height * (progress * particle.fallSpeed * 1.3f - 0.1f)
                if (y < -20f || y > size.height) return@forEach
                val x = size.width * (
                    particle.startX +
                        particle.swayAmplitude * sin(particle.swayPhase + progress * 12f)
                    )
                val particleSize = particle.size.dp.toPx()
                rotate(
                    degrees = particle.rotationSpeed * progress,
                    pivot = Offset(x, y)
                ) {
                    drawRect(
                        color = colors[particle.colorIndex].copy(alpha = alpha),
                        topLeft = Offset(x - particleSize / 2, y - particleSize / 2),
                        size = Size(particleSize, particleSize * 0.6f),
                    )
                }
            }
        }

        Text(
            text = stringResource(Res.string.goal_achieved),
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .align(Alignment.Center)
                .graphicsLayer {
                    scaleX = badgeScale.value
                    scaleY = badgeScale.value
                }
                .background(
                    color = Color.Black.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 32.dp, vertical = 16.dp)
        )
    }
}
