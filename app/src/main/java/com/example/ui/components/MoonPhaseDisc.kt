package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.ui.theme.MoonCraterTint
import com.example.ui.theme.MoonHaloGlow
import com.example.ui.theme.MoonLitLight
import com.example.ui.theme.MoonLitRim
import com.example.ui.theme.MoonShadowDark
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min

/**
 * Astronomical lunar phase disc rendered with Jetpack Compose Canvas.
 * Draws a subtle ambient glow halo, accurate elliptical shadow terminator,
 * and delicate lunar crater shading.
 *
 * @param phaseFraction Normalized lunar cycle in [0f, 1f]:
 *  0f = new moon, 0.25f = first quarter, 0.5f = full moon, 0.75f = last quarter.
 */
@Composable
fun MoonPhaseDisc(
    phaseFraction: Float,
    contentDescriptionText: String,
    modifier: Modifier = Modifier,
    showHalo: Boolean = true,
    litColor: Color = MoonLitLight,
    rimColor: Color = MoonLitRim,
    shadowColor: Color = MoonShadowDark
) {
    val phase = ((phaseFraction % 1f) + 1f) % 1f

    Canvas(
        modifier = modifier.semantics {
            contentDescription = contentDescriptionText
        }
    ) {
        val minDim = min(size.width, size.height)
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = if (showHalo) minDim * 0.36f else minDim * 0.45f

        // Soft glowing moonlight halo proportional to illumination
        val illumination = ((1.0 - cos(2.0 * PI * phase)) / 2.0).toFloat()
        if (showHalo) {
            val haloAlpha = (0.22f + illumination * 0.55f).coerceIn(0f, 0.8f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MoonHaloGlow.copy(alpha = haloAlpha),
                        MoonHaloGlow.copy(alpha = haloAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = minDim * 0.5f
                ),
                radius = minDim * 0.5f,
                center = center
            )
        }

        val discRect = Rect(
            left = center.x - radius,
            top = center.y - radius,
            right = center.x + radius,
            bottom = center.y + radius
        )

        val clipCircle = Path().apply { addOval(discRect) }

        clipPath(clipCircle) {
            // Base dark lunar hemisphere
            drawCircle(
                color = shadowColor,
                radius = radius,
                center = center
            )

            // Lit hemisphere using Northern Hemisphere appearance (waxing grows from right)
            val cosPhase = cos(2.0 * PI * phase).toFloat() // 1 at new, 0 at quarter, -1 at full
            val rx = abs(cosPhase) * radius

            val litPath = Path()
            val waxing = phase < 0.5f

            if (illumination >= 0.985f) {
                litPath.addOval(discRect)
            } else if (illumination > 0.01f) {
                if (waxing) {
                    // Right semicircle from top (-90°) down to bottom (+90°)
                    litPath.arcTo(discRect, startAngleDegrees = -90f, sweepAngleDegrees = 180f, forceMoveTo = true)
                    if (rx < 0.5f) {
                        litPath.lineTo(center.x, center.y - radius)
                    } else {
                        val termRect = Rect(
                            left = center.x - rx,
                            top = center.y - radius,
                            right = center.x + rx,
                            bottom = center.y + radius
                        )
                        // If crescent (phase < 0.25, cosPhase > 0), bulge right (sweep -180 from +90 to -90)
                        // If gibbous (phase > 0.25, cosPhase < 0), bulge left (sweep +180 from +90 to 270)
                        val sweep = if (cosPhase > 0f) -180f else 180f
                        litPath.arcTo(termRect, startAngleDegrees = 90f, sweepAngleDegrees = sweep, forceMoveTo = false)
                    }
                    litPath.close()
                } else {
                    // Waning: left semicircle from bottom (90°) up to top (270°)
                    litPath.arcTo(discRect, startAngleDegrees = 90f, sweepAngleDegrees = 180f, forceMoveTo = true)
                    if (rx < 0.5f) {
                        litPath.lineTo(center.x, center.y + radius)
                    } else {
                        val termRect = Rect(
                            left = center.x - rx,
                            top = center.y - radius,
                            right = center.x + rx,
                            bottom = center.y + radius
                        )
                        // If gibbous (phase < 0.75, cosPhase < 0), bulge right (sweep +180 from -90 to +90)
                        // If crescent (phase > 0.75, cosPhase > 0), bulge left (sweep -180 from -90 to -270)
                        val sweep = if (cosPhase < 0f) 180f else -180f
                        litPath.arcTo(termRect, startAngleDegrees = -90f, sweepAngleDegrees = sweep, forceMoveTo = false)
                    }
                    litPath.close()
                }

                drawPath(
                    path = litPath,
                    brush = Brush.radialGradient(
                        colors = listOf(litColor, rimColor),
                        center = Offset(center.x + radius * 0.15f, center.y - radius * 0.15f),
                        radius = radius * 1.45f
                    )
                )

                // Subtle craters clipped to the lit portion for crafted tactile depth
                clipPath(litPath) {
                    drawCircle(
                        color = MoonCraterTint,
                        radius = radius * 0.22f,
                        center = Offset(center.x + radius * 0.25f, center.y - radius * 0.22f)
                    )
                    drawCircle(
                        color = MoonCraterTint,
                        radius = radius * 0.14f,
                        center = Offset(center.x - radius * 0.28f, center.y + radius * 0.12f)
                    )
                    drawCircle(
                        color = MoonCraterTint,
                        radius = radius * 0.10f,
                        center = Offset(center.x + radius * 0.08f, center.y + radius * 0.36f)
                    )
                    drawCircle(
                        color = MoonCraterTint,
                        radius = radius * 0.16f,
                        center = Offset(center.x - radius * 0.12f, center.y - radius * 0.35f)
                    )
                }
            }
        }

        // Delicate gold outline ring framing the lunar disc
        drawCircle(
            color = rimColor.copy(alpha = 0.55f),
            radius = radius,
            center = center,
            style = Stroke(width = (minDim * 0.022f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
        )
    }
}
