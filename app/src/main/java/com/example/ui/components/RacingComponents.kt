package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Toll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CarGarageState
import com.example.ui.theme.CarbonSurfaceHigh
import com.example.ui.theme.CarbonSurfaceVariant
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.TelemetryMuted
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.TelemetryWhite
import kotlin.math.sin

@Composable
fun CreditsBadge(
    credits: Int,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CarbonSurfaceHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier.border(1.dp, ChampionshipGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Toll,
                contentDescription = "Racing credits",
                tint = ChampionshipGold,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$credits CR",
                style = TelemetryNumberStyle.copy(fontSize = 13.sp),
                color = ChampionshipGold
            )
        }
    }
}

@Composable
fun StatTelemetryBar(
    label: String,
    value: Int,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TelemetryMuted
            )
            Text(
                text = "$value / 100",
                style = TelemetryNumberStyle.copy(fontSize = 12.sp),
                color = TelemetryWhite
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(CarbonSurfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth((value / 100f).coerceIn(0f, 1f))
                    .height(7.dp)
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(accentColor.copy(alpha = 0.7f), accentColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun ShowcaseCarTurntable(
    car: CarGarageState,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "turntable")
    val sway by transition.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "car_sway"
    )
    val glowPulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.283f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "glow_pulse"
    )

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val ringR = minOf(size.width, size.height) * 0.42f

        // Turntable glow rings
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    car.activeLivery.primary.copy(alpha = 0.25f + 0.08f * sin(glowPulse)),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = ringR * 1.2f
            ),
            radius = ringR * 1.2f,
            center = Offset(cx, cy)
        )
        drawCircle(
            color = car.activeLivery.accent.copy(alpha = 0.45f),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = 2.5f)
        )
        drawCircle(
            color = Color(0x33FFFFFF),
            radius = ringR * 0.78f,
            center = Offset(cx, cy),
            style = Stroke(width = 1.5f)
        )

        val carW = minOf(size.width, size.height) * 0.28f
        val carL = carW * 1.98f

        drawRacingCar(
            center = Offset(cx, cy),
            carWidth = carW,
            carLength = carL,
            yawDegrees = sway,
            steerAngleNorm = sway / 22f,
            bodyShape = car.spec.bodyShape,
            livery = car.activeLivery,
            isBraking = false,
            isNitroActive = false,
            headlightsOn = true,
            timeSec = glowPulse
        )
    }
}

@Composable
fun CircuitOutlineGlyph(
    trackId: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            when (trackId) {
                "neon_harbor" -> {
                    moveTo(w * 0.15f, h * 0.72f)
                    cubicTo(w * 0.12f, h * 0.25f, w * 0.50f, h * 0.14f, w * 0.80f, h * 0.28f)
                    cubicTo(w * 0.94f, h * 0.42f, w * 0.72f, h * 0.75f, w * 0.48f, h * 0.68f)
                    cubicTo(w * 0.30f, h * 0.62f, w * 0.26f, h * 0.85f, w * 0.15f, h * 0.72f)
                }
                "redrock_canyon" -> {
                    moveTo(w * 0.16f, h * 0.25f)
                    lineTo(w * 0.55f, h * 0.20f)
                    cubicTo(w * 0.88f, h * 0.20f, w * 0.86f, h * 0.48f, w * 0.56f, h * 0.50f)
                    cubicTo(w * 0.24f, h * 0.52f, w * 0.28f, h * 0.82f, w * 0.75f, h * 0.78f)
                }
                else -> {
                    moveTo(w * 0.16f, h * 0.52f)
                    cubicTo(w * 0.14f, h * 0.18f, w * 0.54f, h * 0.18f, w * 0.58f, h * 0.42f)
                    cubicTo(w * 0.62f, h * 0.64f, w * 0.88f, h * 0.22f, w * 0.86f, h * 0.65f)
                    cubicTo(w * 0.84f, h * 0.88f, w * 0.22f, h * 0.86f, w * 0.16f, h * 0.52f)
                }
            }
        }
        drawPath(
            path = path,
            color = accentColor.copy(alpha = 0.24f),
            style = Stroke(width = 10f, cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = accentColor,
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
    }
}
