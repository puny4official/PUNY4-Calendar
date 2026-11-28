package com.example.calendar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloat
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import kotlin.random.Random

private data class CosmicStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val alpha: Float,
    val phase: Float,
    val speed: Int,
    val tint: Color
)

private val CosmicStars = List(90) {
    val random = Random(7000 + it * 17)

    CosmicStar(
        x = random.nextFloat(),
        y = random.nextFloat(),
        radius = 0.55f + random.nextFloat() * 1.45f,
        alpha = 0.30f + random.nextFloat() * 0.65f,
        phase = random.nextFloat(),
        speed = 1 + random.nextInt(3),
        tint = when (random.nextInt(5)) {
            0 -> Color(0xFFBFD7FF) // cool blue-white
            1 -> Color(0xFFFFE9B8) // warm
            else -> Color.White
        }
    )
}

/**
 * Screen background that follows the theme:
 *  - dark mode: pure AMOLED black with faint stars
 *  - light mode: plain white
 */
@Composable
fun CosmicBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val backgroundColor = MaterialTheme.colorScheme.background
    val isDark = backgroundColor.luminance() < 0.5f
    val twinkle = androidx.compose.animation.core.rememberInfiniteTransition(label = "stars")
    val time: Float by twinkle.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = androidx.compose.animation.core.infiniteRepeatable(
            androidx.compose.animation.core.tween(7000, easing = androidx.compose.animation.core.LinearEasing)
        ),
        label = "starTime"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        if (isDark) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer()
                    .drawWithCache {
                        onDrawBehind {
                            val t = time
                            CosmicStars.forEach { star ->
                                // smooth twinkle: each star pulses at its own speed and phase
                                val angle: Float = (t * star.speed + star.phase) * 6.2831855f
                                val w: Float = (kotlin.math.sin(angle) + 1f) / 2f
                                val glow = 0.25f + 0.75f * w * w
                                val c = Offset(size.width * star.x, size.height * star.y)
                                val a = (star.alpha * glow).coerceIn(0f, 1f)
                                // soft halo
                                drawCircle(
                                    color = star.tint.copy(alpha = a * 0.22f),
                                    radius = star.radius * (2.6f + 1.6f * w),
                                    center = c
                                )
                                // bright core
                                drawCircle(color = star.tint.copy(alpha = a), radius = star.radius * (0.85f + 0.35f * w), center = c)
                                // sparkle cross on the bigger stars at their peak
                                if (star.radius > 1.5f && w > 0.55f) {
                                    val len = star.radius * (3.5f + 5f * w)
                                    val ca = a * 0.55f
                                    drawLine(star.tint.copy(alpha = ca), Offset(c.x - len, c.y), Offset(c.x + len, c.y), strokeWidth = 0.9f)
                                    drawLine(star.tint.copy(alpha = ca), Offset(c.x, c.y - len), Offset(c.x, c.y + len), strokeWidth = 0.9f)
                                }
                            }
                        }
                    }
            )
        }

        content()
    }
}
