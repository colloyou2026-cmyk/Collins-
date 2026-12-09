package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.model.CarBodyShape
import com.example.model.CarLivery
import kotlin.math.sin

fun DrawScope.drawRacingCar(
    center: Offset,
    carWidth: Float,
    carLength: Float,
    yawDegrees: Float,
    steerAngleNorm: Float,
    bodyShape: CarBodyShape,
    livery: CarLivery,
    isBraking: Boolean,
    isNitroActive: Boolean,
    headlightsOn: Boolean = true,
    timeSec: Float = 0f
) {
    rotate(degrees = yawDegrees, pivot = center) {
        val left = center.x - carWidth / 2f
        val top = center.y - carLength / 2f

        // Headlight beams
        if (headlightsOn) {
            val beamLength = carLength * 2.15f
            val leftBeam = Path().apply {
                moveTo(left + carWidth * 0.22f, top + carLength * 0.06f)
                lineTo(left - carWidth * 0.45f, top - beamLength)
                lineTo(left + carWidth * 0.48f, top - beamLength)
                close()
            }
            val rightBeam = Path().apply {
                moveTo(left + carWidth * 0.78f, top + carLength * 0.06f)
                lineTo(left + carWidth * 0.52f, top - beamLength)
                lineTo(left + carWidth * 1.45f, top - beamLength)
                close()
            }
            val beamBrush = Brush.verticalGradient(
                colors = listOf(Color(0x00FFFFFF), Color(0x38DCEEFF)),
                startY = top - beamLength,
                endY = top + carLength * 0.08f
            )
            drawPath(leftBeam, brush = beamBrush)
            drawPath(rightBeam, brush = beamBrush)
        }

        // Ground shadow
        drawRoundRect(
            color = Color(0x88000000),
            topLeft = Offset(left - carWidth * 0.08f, top + carLength * 0.04f),
            size = Size(carWidth * 1.16f, carLength * 1.02f),
            cornerRadius = CornerRadius(carWidth * 0.35f, carWidth * 0.35f)
        )

        // Nitro exhaust twin flames
        if (isNitroActive) {
            val flicker = 0.88f + 0.18f * sin(timeSec * 48f)
            val flameLen = carLength * 0.65f * flicker
            val exhaustOffsets = listOf(0.32f, 0.68f)
            exhaustOffsets.forEach { rx ->
                val ex = left + carWidth * rx
                val ey = top + carLength * 0.96f
                val outerFlame = Path().apply {
                    moveTo(ex - carWidth * 0.09f, ey)
                    lineTo(ex, ey + flameLen)
                    lineTo(ex + carWidth * 0.09f, ey)
                    close()
                }
                val innerFlame = Path().apply {
                    moveTo(ex - carWidth * 0.045f, ey)
                    lineTo(ex, ey + flameLen * 0.65f)
                    lineTo(ex + carWidth * 0.045f, ey)
                    close()
                }
                drawPath(
                    outerFlame,
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF00E5FF), Color(0x0000E5FF)),
                        startY = ey,
                        endY = ey + flameLen
                    )
                )
                drawPath(innerFlame, color = Color(0xFFE8FFFF))
            }
        }

        // Wheels (4 corners, front wheels pivot with steering)
        val wheelW = carWidth * 0.21f
        val wheelH = carLength * 0.20f
        val wheelPositions = listOf(
            Triple(Offset(left + carWidth * 0.02f, top + carLength * 0.20f), steerAngleNorm * 16f, true),
            Triple(Offset(left + carWidth * 0.98f, top + carLength * 0.20f), steerAngleNorm * 16f, true),
            Triple(Offset(left + carWidth * 0.01f, top + carLength * 0.77f), 0f, false),
            Triple(Offset(left + carWidth * 0.99f, top + carLength * 0.77f), 0f, false)
        )
        wheelPositions.forEach { (pos, angle, _) ->
            rotate(degrees = angle, pivot = pos) {
                drawRoundRect(
                    color = Color(0xFF0E1117),
                    topLeft = Offset(pos.x - wheelW / 2f, pos.y - wheelH / 2f),
                    size = Size(wheelW, wheelH),
                    cornerRadius = CornerRadius(wheelW * 0.25f, wheelW * 0.25f)
                )
            }
        }

        // Main chassis silhouette by CarBodyShape
        val noseRound = when (bodyShape) {
            CarBodyShape.COUPE -> 0.34f
            CarBodyShape.INTERCEPTOR -> 0.26f
            CarBodyShape.WIDEBODY -> 0.30f
            CarBodyShape.HYPER_PROTO -> 0.42f
        }
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(livery.primary, livery.primary.copy(alpha = 0.82f)),
                startY = top,
                endY = top + carLength
            ),
            topLeft = Offset(left, top),
            size = Size(carWidth, carLength),
            cornerRadius = CornerRadius(carWidth * noseRound, carWidth * 0.24f)
        )

        // Widebody fender flares or hyper side intakes
        if (bodyShape == CarBodyShape.WIDEBODY || bodyShape == CarBodyShape.HYPER_PROTO) {
            drawRoundRect(
                color = livery.secondary,
                topLeft = Offset(left + carWidth * 0.06f, top + carLength * 0.28f),
                size = Size(carWidth * 0.12f, carLength * 0.44f),
                cornerRadius = CornerRadius(carWidth * 0.06f, carWidth * 0.06f)
            )
            drawRoundRect(
                color = livery.secondary,
                topLeft = Offset(left + carWidth * 0.82f, top + carLength * 0.28f),
                size = Size(carWidth * 0.12f, carLength * 0.44f),
                cornerRadius = CornerRadius(carWidth * 0.06f, carWidth * 0.06f)
            )
        }

        // Center racing stripe / hood aero
        val stripeWidth = when (bodyShape) {
            CarBodyShape.INTERCEPTOR -> carWidth * 0.24f
            CarBodyShape.HYPER_PROTO -> carWidth * 0.18f
            else -> carWidth * 0.14f
        }
        drawRect(
            color = livery.accent.copy(alpha = 0.88f),
            topLeft = Offset(center.x - stripeWidth / 2f, top + carLength * 0.04f),
            size = Size(stripeWidth, carLength * 0.90f)
        )

        // Carbon hood vent
        drawRoundRect(
            color = livery.secondary,
            topLeft = Offset(center.x - carWidth * 0.24f, top + carLength * 0.12f),
            size = Size(carWidth * 0.48f, carLength * 0.14f),
            cornerRadius = CornerRadius(carWidth * 0.08f, carWidth * 0.08f)
        )

        // Cockpit cabin & windshield
        val cabinPath = Path().apply {
            moveTo(left + carWidth * 0.20f, top + carLength * 0.34f)
            lineTo(left + carWidth * 0.80f, top + carLength * 0.34f)
            lineTo(left + carWidth * 0.74f, top + carLength * 0.72f)
            lineTo(left + carWidth * 0.26f, top + carLength * 0.72f)
            close()
        }
        drawPath(
            path = cabinPath,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF395070), Color(0xFF0C121D)),
                startY = top + carLength * 0.34f,
                endY = top + carLength * 0.72f
            )
        )
        drawPath(
            path = cabinPath,
            color = Color(0x6690B8F8),
            style = Stroke(width = 1.5f)
        )

        // Roof panel
        drawRoundRect(
            color = livery.secondary,
            topLeft = Offset(left + carWidth * 0.26f, top + carLength * 0.45f),
            size = Size(carWidth * 0.48f, carLength * 0.18f),
            cornerRadius = CornerRadius(carWidth * 0.08f, carWidth * 0.08f)
        )

        // Rear aero spoiler wing
        val wingOverhang = if (bodyShape == CarBodyShape.HYPER_PROTO || bodyShape == CarBodyShape.WIDEBODY) 0.06f else 0.01f
        drawRoundRect(
            color = livery.secondary,
            topLeft = Offset(left - carWidth * wingOverhang, top + carLength * 0.85f),
            size = Size(carWidth * (1f + wingOverhang * 2f), carLength * 0.10f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRect(
            color = livery.accent,
            topLeft = Offset(left + carWidth * 0.10f, top + carLength * 0.87f),
            size = Size(carWidth * 0.80f, carLength * 0.025f)
        )

        // Headlights
        drawRoundRect(
            color = Color(0xFFEAF7FF),
            topLeft = Offset(left + carWidth * 0.12f, top + carLength * 0.03f),
            size = Size(carWidth * 0.22f, carLength * 0.055f),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = Color(0xFFEAF7FF),
            topLeft = Offset(left + carWidth * 0.66f, top + carLength * 0.03f),
            size = Size(carWidth * 0.22f, carLength * 0.055f),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Brake / Tail Lights
        val tailColor = if (isBraking) Color(0xFFFF2424) else Color(0xFFB71C1C)
        val tailAlpha = if (isBraking) 1f else 0.85f
        drawRoundRect(
            color = tailColor.copy(alpha = tailAlpha),
            topLeft = Offset(left + carWidth * 0.10f, top + carLength * 0.945f),
            size = Size(carWidth * 0.28f, carLength * 0.045f),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = tailColor.copy(alpha = tailAlpha),
            topLeft = Offset(left + carWidth * 0.62f, top + carLength * 0.945f),
            size = Size(carWidth * 0.28f, carLength * 0.045f),
            cornerRadius = CornerRadius(3f, 3f)
        )
    }
}
