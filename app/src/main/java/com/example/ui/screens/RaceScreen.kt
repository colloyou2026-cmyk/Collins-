package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.RaceEngine
import com.example.game.RaceHudState
import com.example.game.RaceInput
import com.example.game.RacePhase
import com.example.game.formatRaceTime
import com.example.model.CarGarageState
import com.example.model.ControlScheme
import com.example.model.RaceMode
import com.example.model.RaceSummary
import com.example.model.TrackSpec
import com.example.ui.components.drawRacingCar
import com.example.ui.theme.ApexCrimson
import com.example.ui.theme.AsphaltDark
import com.example.ui.theme.AsphaltLight
import com.example.ui.theme.CarbonBg
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.CarbonSurfaceHigh
import com.example.ui.theme.ChampionshipGold
import com.example.ui.theme.EmeraldBoost
import com.example.ui.theme.GuardrailSteel
import com.example.ui.theme.KerbRed
import com.example.ui.theme.KerbWhite
import com.example.ui.theme.NitroCyan
import com.example.ui.theme.SkidMarkBlack
import com.example.ui.theme.TelemetryMuted
import com.example.ui.theme.TelemetryNumberStyle
import com.example.ui.theme.TelemetryWhite
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun RaceScreen(
    track: TrackSpec,
    mode: RaceMode,
    playerCar: CarGarageState,
    controlScheme: ControlScheme,
    autoThrottle: Boolean,
    onSaveRaceSummary: suspend (RaceSummary) -> RaceSummary,
    onExitRace: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val engine = remember(track.id, mode, playerCar.spec.id, autoThrottle) {
        RaceEngine(
            track = track,
            mode = mode,
            playerCar = playerCar,
            autoThrottle = autoThrottle
        )
    }

    var hudState by remember { mutableStateOf(engine.snapshotHudState()) }
    var finishedSummary by remember { mutableStateOf<RaceSummary?>(null) }

    // Multi-touch input states
    var leftPressed by remember { mutableStateOf(false) }
    var rightPressed by remember { mutableStateOf(false) }
    var dragSteer by remember { mutableFloatStateOf(0f) }
    var driftPressed by remember { mutableStateOf(false) }
    var nitroPressed by remember { mutableStateOf(false) }
    var throttlePressed by remember { mutableStateOf(true) }

    BackHandler {
        when (hudState.phase) {
            RacePhase.RACING -> {
                engine.pause()
                hudState = engine.snapshotHudState()
            }
            RacePhase.PAUSED -> {
                engine.resume()
                hudState = engine.snapshotHudState()
            }
            else -> onExitRace()
        }
    }

    // 60 FPS Game Loop
    LaunchedEffect(engine) {
        var lastFrameNs = 0L
        var prevDrifting = false
        var prevShields = 3
        while (true) {
            withFrameNanos { frameNs ->
                if (lastFrameNs == 0L) {
                    lastFrameNs = frameNs
                } else {
                    val dt = (frameNs - lastFrameNs) / 1_000_000_000f
                    lastFrameNs = frameNs

                    val steer = when (controlScheme) {
                        ControlScheme.ARCADE_PEDALS -> {
                            (if (rightPressed) 1f else 0f) - (if (leftPressed) 1f else 0f)
                        }
                        ControlScheme.TOUCH_DRAG -> dragSteer
                    }
                    val input = RaceInput(
                        steerInput = steer,
                        throttleHeld = if (autoThrottle) true else throttlePressed,
                        brakeOrDriftHeld = driftPressed,
                        nitroHeld = nitroPressed
                    )

                    val summary = engine.step(dt, input)
                    val nextHud = engine.snapshotHudState()
                    if (nextHud.isDrifting && !prevDrifting) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    if (nextHud.shieldsRemaining < prevShields) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    prevDrifting = nextHud.isDrifting
                    prevShields = nextHud.shieldsRemaining
                    hudState = nextHud

                    if (summary != null && finishedSummary == null) {
                        scope.launch {
                            finishedSummary = onSaveRaceSummary(summary)
                        }
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CarbonBg)
    ) {
        // Track & Cars Canvas
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (controlScheme == ControlScheme.TOUCH_DRAG) {
                        Modifier.pointerInput(Unit) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                var lastX = down.position.x
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                    if (change == null || !change.pressed) {
                                        dragSteer = 0f
                                        break
                                    }
                                    val deltaX = (change.position.x - lastX) / (size.width * 0.18f)
                                    lastX = change.position.x
                                    dragSteer = (dragSteer * 0.55f + deltaX).coerceIn(-1f, 1f)
                                }
                            }
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            drawRaceTrackScene(
                engine = engine,
                hud = hudState,
                playerCar = playerCar,
                track = track,
                mode = mode
            )
        }

        // Top Telemetry Bar
        TopRaceHudBar(
            hud = hudState,
            mode = mode,
            track = track,
            onPauseClick = {
                if (hudState.phase == RacePhase.RACING) {
                    engine.pause()
                    hudState = engine.snapshotHudState()
                }
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        // Countdown Lights
        if (hudState.phase == RacePhase.COUNTDOWN) {
            CountdownLightsOverlay(
                countdownValue = hudState.countdownValue,
                trackName = track.name,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Dynamic Floating Banner ("FINAL LAP!", "BOOST PAD!", "NEAR MISS")
        hudState.bannerMessage?.let { msg ->
            Surface(
                color = CarbonSurface.copy(alpha = 0.90f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 86.dp)
                    .border(1.5.dp, track.accentColor, RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = msg,
                    style = MaterialTheme.typography.titleLarge,
                    color = track.accentColor,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }

        // Bottom Controls & Speedometer Gauge
        if (hudState.phase == RacePhase.RACING || hudState.phase == RacePhase.COUNTDOWN) {
            BottomRaceControlsOverlay(
                hud = hudState,
                controlScheme = controlScheme,
                autoThrottle = autoThrottle,
                leftPressed = leftPressed,
                rightPressed = rightPressed,
                driftPressed = driftPressed,
                nitroPressed = nitroPressed,
                onLeftChange = { leftPressed = it },
                onRightChange = { rightPressed = it },
                onDriftChange = { driftPressed = it },
                onNitroChange = {
                    if (it && !nitroPressed) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    nitroPressed = it
                },
                onThrottleChange = { throttlePressed = it },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            )
        }

        // Pause Modal
        if (hudState.phase == RacePhase.PAUSED) {
            RacePausedOverlay(
                trackName = track.name,
                onResume = {
                    engine.resume()
                    hudState = engine.snapshotHudState()
                },
                onRestart = {
                    finishedSummary = null
                    engine.reset()
                    hudState = engine.snapshotHudState()
                },
                onExit = onExitRace
            )
        }

        // Finished / Podium Overlay
        finishedSummary?.let { summary ->
            RaceFinishedOverlay(
                summary = summary,
                track = track,
                onRaceAgain = {
                    finishedSummary = null
                    engine.reset()
                    hudState = engine.snapshotHudState()
                },
                onExitToPits = onExitRace
            )
        }
    }
}

private fun DrawScope.drawRaceTrackScene(
    engine: RaceEngine,
    hud: RaceHudState,
    playerCar: CarGarageState,
    track: TrackSpec,
    mode: RaceMode
) {
    val w = size.width
    val h = size.height
    val horizonY = h * 0.14f

    // 1. Sky / Night Horizon Backdrop
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(track.skyTop, track.skyBottom, track.shoulderColor),
            startY = 0f,
            endY = horizonY + 80f
        ),
        topLeft = Offset.Zero,
        size = Size(w, horizonY + 80f)
    )

    // Distant city / ridge lights
    for (i in 0..14) {
        val bx = ((i * 97 + (engine.roadOffsetAt(hud.playerDistanceMeters) * -40f).toInt()) % w.toInt() + w.toInt()) % w.toInt()
        val bw = 18f + (i % 4) * 10f
        val bh = 24f + (i % 5) * 14f
        drawRect(
            color = track.accentColor.copy(alpha = 0.16f),
            topLeft = Offset(bx.toFloat(), horizonY - bh + 20f),
            size = Size(bw, bh)
        )
    }

    // 2. Shoulder terrain below horizon
    drawRect(
        color = track.shoulderColor,
        topLeft = Offset(0f, horizonY),
        size = Size(w, h - horizonY)
    )

    // 3. Draw road as horizontal perspective slices from bottom to horizon
    val playerDist = hud.playerDistanceMeters
    val visibleMeters = 155f
    val sliceCount = 68
    val playerScreenY = h * 0.76f
    val playerRoadOffset = engine.roadOffsetAt(playerDist)

    fun projectY(distAhead: Float): Float {
        val norm = (distAhead / visibleMeters).coerceIn(0f, 1.05f)
        // Non-linear perspective compression near horizon
        val eased = 1f - (1f - norm) * (1f - norm)
        return playerScreenY - (playerScreenY - horizonY) * eased
    }

    fun roadHalfWidthAt(y: Float): Float {
        val t = ((y - horizonY) / (h - horizonY)).coerceIn(0.08f, 1.15f)
        return w * (0.13f + 0.31f * t)
    }

    fun roadCenterX(distMeters: Float, y: Float): Float {
        val t = ((y - horizonY) / (h - horizonY)).coerceIn(0.08f, 1.15f)
        val relOffset = (engine.roadOffsetAt(distMeters) - playerRoadOffset) * w * 0.28f * (1.25f - t * 0.55f)
        return (w * 0.5f) + relOffset
    }

    val startAhead = -34f
    for (i in sliceCount downTo 0) {
        val d0 = startAhead + (i / sliceCount.toFloat()) * (visibleMeters - startAhead)
        val d1 = startAhead + ((i + 1) / sliceCount.toFloat()) * (visibleMeters - startAhead)
        val y0 = if (d0 < 0f) playerScreenY - (d0 / 34f) * (h - playerScreenY) else projectY(d0)
        val y1 = if (d1 < 0f) playerScreenY - (d1 / 34f) * (h - playerScreenY) else projectY(d1)

        val topY = minOf(y0, y1)
        val botY = maxOf(y0, y1) + 1.5f
        val sliceH = (botY - topY).coerceAtLeast(1f)

        val absD = playerDist + d0
        val cx = roadCenterX(absD, topY)
        val hw = roadHalfWidthAt(topY)

        // Rumble kerb alternating stripes
        val stripePhase = floor(absD / 9f).toInt()
        val kerbColor = if (stripePhase % 2 == 0) KerbRed else KerbWhite
        val kerbW = hw * 0.085f

        // Guardrail glow strip
        drawRect(
            color = GuardrailSteel.copy(alpha = 0.55f),
            topLeft = Offset(cx - hw - kerbW * 1.4f, topY),
            size = Size((hw + kerbW * 1.4f) * 2f, sliceH)
        )

        // Kerbs
        drawRect(
            color = kerbColor,
            topLeft = Offset(cx - hw - kerbW, topY),
            size = Size((hw + kerbW) * 2f, sliceH)
        )

        // Asphalt surface
        val asphaltShade = if (stripePhase % 2 == 0) AsphaltDark else AsphaltLight
        drawRect(
            color = asphaltShade,
            topLeft = Offset(cx - hw, topY),
            size = Size(hw * 2f, sliceH)
        )

        // Center & lane dashed markings
        if (stripePhase % 3 == 0) {
            val dashW = (hw * 0.025f).coerceAtLeast(2f)
            drawRect(
                color = Color(0xCCFFFFFF),
                topLeft = Offset(cx - dashW / 2f, topY),
                size = Size(dashW, sliceH)
            )
            drawRect(
                color = Color(0x55FFFFFF),
                topLeft = Offset(cx - hw * 0.48f, topY),
                size = Size(dashW * 0.8f, sliceH)
            )
            drawRect(
                color = Color(0x55FFFFFF),
                topLeft = Offset(cx + hw * 0.48f, topY),
                size = Size(dashW * 0.8f, sliceH)
            )
        }

        // Start / Finish Checkered Line every lapLengthMeters
        if (mode != RaceMode.ENDLESS_RUSH) {
            val modLap = ((absD % track.lapLengthMeters) + track.lapLengthMeters) % track.lapLengthMeters
            if (modLap < 6f) {
                val squares = 10
                val sqW = (hw * 2f) / squares
                for (sq in 0 until squares) {
                    val isWhite = (sq + (modLap / 3f).toInt()) % 2 == 0
                    drawRect(
                        color = if (isWhite) Color.White else Color(0xFF101318),
                        topLeft = Offset(cx - hw + sq * sqW, topY),
                        size = Size(sqW + 0.5f, sliceH)
                    )
                }
            }
        }
    }

    // 4. Skid marks
    for (skid in hud.skids) {
        val ahead = skid.distanceMeters - playerDist
        if (ahead in -25f..90f) {
            val sy = if (ahead < 0f) playerScreenY - (ahead / 34f) * (h - playerScreenY) else projectY(ahead)
            val cx = roadCenterX(skid.distanceMeters, sy)
            val hw = roadHalfWidthAt(sy)
            val sx = cx + skid.roadNormX * hw
            drawCircle(
                color = SkidMarkBlack,
                radius = (hw * 0.032f).coerceAtLeast(3f),
                center = Offset(sx, sy)
            )
        }
    }

    // 5. Boost Pads on Asphalt
    for (pad in hud.boostPads) {
        val ahead = pad.distanceMeters - playerDist
        if (ahead in -10f..visibleMeters) {
            val py = if (ahead < 0f) playerScreenY - (ahead / 34f) * (h - playerScreenY) else projectY(ahead)
            val cx = roadCenterX(pad.distanceMeters, py)
            val hw = roadHalfWidthAt(py)
            val px = cx + pad.laneNorm * hw
            val padW = hw * 0.24f
            val padH = padW * 0.72f
            drawRoundRect(
                color = NitroCyan.copy(alpha = 0.85f),
                topLeft = Offset(px - padW / 2f, py - padH / 2f),
                size = Size(padW, padH),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(px - padW * 0.30f, py - padH * 0.22f),
                size = Size(padW * 0.60f, padH * 0.44f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }

    // 6. Rivals sorted far-to-near for proper overlap
    val visibleRivals = hud.rivals
        .mapNotNull { rival ->
            val ahead = rival.distanceMeters - playerDist
            if (ahead in -22f..visibleMeters) rival to ahead else null
        }
        .sortedByDescending { it.second }

    for ((rival, ahead) in visibleRivals) {
        val ry = if (ahead < 0f) playerScreenY - (ahead / 34f) * (h - playerScreenY) else projectY(ahead)
        val cx = roadCenterX(rival.distanceMeters, ry)
        val hw = roadHalfWidthAt(ry)
        val rx = cx + rival.laneNorm * hw
        val scale = ((ry - horizonY) / (playerScreenY - horizonY)).coerceIn(0.22f, 1.15f)
        val carW = (w * 0.115f) * scale
        val carL = carW * 1.92f

        drawRacingCar(
            center = Offset(rx, ry),
            carWidth = carW,
            carLength = carL,
            yawDegrees = 0f,
            steerAngleNorm = 0f,
            bodyShape = rival.bodyShape,
            livery = rival.livery,
            isBraking = false,
            isNitroActive = false,
            headlightsOn = true,
            timeSec = hud.timeSec
        )
    }

    // 7. Sparks
    for (spark in hud.sparks) {
        val ahead = spark.distanceMeters - playerDist
        if (ahead in -18f..30f) {
            val sy = if (ahead < 0f) playerScreenY - (ahead / 34f) * (h - playerScreenY) else projectY(ahead)
            val cx = roadCenterX(spark.distanceMeters, sy)
            val hw = roadHalfWidthAt(sy)
            drawCircle(
                color = spark.color.copy(alpha = (spark.life * 2.5f).coerceIn(0f, 1f)),
                radius = 4.5f,
                center = Offset(cx + spark.roadNormX * hw, sy)
            )
        }
    }

    // 8. Player Car
    val playerRoadCenter = roadCenterX(playerDist, playerScreenY)
    val playerHalfW = roadHalfWidthAt(playerScreenY)
    val playerX = playerRoadCenter + hud.playerLaneNorm * playerHalfW
    val pCarW = w * 0.125f
    val pCarL = pCarW * 1.96f

    drawRacingCar(
        center = Offset(playerX, playerScreenY),
        carWidth = pCarW,
        carLength = pCarL,
        yawDegrees = hud.playerYawDegrees,
        steerAngleNorm = hud.steerAngleNorm,
        bodyShape = playerCar.spec.bodyShape,
        livery = playerCar.activeLivery,
        isBraking = hud.isBraking,
        isNitroActive = hud.isNitroActive,
        headlightsOn = true,
        timeSec = hud.timeSec
    )

    // 9. Speed lines around edges when Nitro is active
    if (hud.isNitroActive) {
        for (i in 0..9) {
            val side = if (i % 2 == 0) 0.04f else 0.96f
            val yStart = ((i * 117f + hud.timeSec * 1400f) % h)
            drawLine(
                color = NitroCyan.copy(alpha = 0.45f),
                start = Offset(w * side, yStart),
                end = Offset(w * side, yStart + 75f),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }

    // 10. Collision red flash vignette
    if (hud.collisionFlashAlpha > 0f) {
        drawRect(
            color = ApexCrimson.copy(alpha = hud.collisionFlashAlpha * 0.28f),
            topLeft = Offset.Zero,
            size = size
        )
    }
}

@Composable
private fun TopRaceHudBar(
    hud: RaceHudState,
    mode: RaceMode,
    track: TrackSpec,
    onPauseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Position / Mode Badge
        Surface(
            color = CarbonSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(14.dp))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (mode == RaceMode.ENDLESS_RUSH) {
                    repeat(3) { idx ->
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Shield",
                            tint = if (idx < hud.shieldsRemaining) NitroCyan else TelemetryMuted.copy(alpha = 0.3f),
                            modifier = Modifier.size(18.dp)
                        )
                        if (idx < 2) Spacer(Modifier.width(4.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "${hud.driftScore + (hud.playerDistanceMeters / 4f).toInt()} PTS",
                        style = TelemetryNumberStyle.copy(fontSize = 14.sp),
                        color = ChampionshipGold
                    )
                } else {
                    val posText = when (hud.position) {
                        1 -> "1ST"
                        2 -> "2ND"
                        3 -> "3RD"
                        else -> "${hud.position}TH"
                    }
                    Text(
                        text = posText,
                        style = MaterialTheme.typography.titleLarge,
                        color = if (hud.position == 1) ChampionshipGold else TelemetryWhite
                    )
                    if (mode == RaceMode.GRAND_PRIX) {
                        Text(
                            text = "/${hud.totalRacers}",
                            style = TelemetryNumberStyle.copy(fontSize = 13.sp),
                            color = TelemetryMuted
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "LAP ${hud.currentLap}/${hud.totalLaps}",
                        style = MaterialTheme.typography.labelLarge,
                        color = track.accentColor
                    )
                }
            }
        }

        // Lap / Total Timer
        Surface(
            color = CarbonSurface.copy(alpha = 0.88f),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(14.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = formatRaceTime(hud.elapsedTimeMs),
                    style = TelemetryNumberStyle.copy(fontSize = 16.sp),
                    color = TelemetryWhite
                )
                Text(
                    text = if (hud.driftScore > 0) "DRIFT ${hud.driftScore}" else track.location,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hud.isDrifting) ChampionshipGold else TelemetryMuted
                )
            }
        }

        // Pause Button
        Surface(
            color = CarbonSurface.copy(alpha = 0.88f),
            shape = CircleShape,
            modifier = Modifier
                .size(48.dp)
                .border(1.dp, CarbonSurfaceHigh, CircleShape)
        ) {
            IconButton(
                onClick = onPauseClick,
                modifier = Modifier.testTag("race_pause_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Pause,
                    contentDescription = "Pause race",
                    tint = TelemetryWhite
                )
            }
        }
    }
}

@Composable
private fun CountdownLightsOverlay(
    countdownValue: Int,
    trackName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CarbonSurface.copy(alpha = 0.92f),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .padding(24.dp)
            .border(1.5.dp, CarbonSurfaceHigh, RoundedCornerShape(22.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = trackName.uppercase(),
                style = MaterialTheme.typography.labelLarge,
                color = TelemetryMuted
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                val litCount = (4 - countdownValue).coerceIn(1, 3)
                for (i in 1..3) {
                    val lit = i <= litCount
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (lit) ApexCrimson else Color(0xFF28181A))
                            .border(1.5.dp, Color(0x55FFFFFF), CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = if (countdownValue > 0) countdownValue.toString() else "GO!",
                style = MaterialTheme.typography.displayLarge,
                color = if (countdownValue > 0) TelemetryWhite else EmeraldBoost
            )
        }
    }
}

@Composable
private fun BottomRaceControlsOverlay(
    hud: RaceHudState,
    controlScheme: ControlScheme,
    autoThrottle: Boolean,
    leftPressed: Boolean,
    rightPressed: Boolean,
    driftPressed: Boolean,
    nitroPressed: Boolean,
    onLeftChange: (Boolean) -> Unit,
    onRightChange: (Boolean) -> Unit,
    onDriftChange: (Boolean) -> Unit,
    onNitroChange: (Boolean) -> Unit,
    onThrottleChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Speedometer & Nitro Gauge Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            // Digital Speedometer + Gear
            Surface(
                color = CarbonSurface.copy(alpha = 0.86f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ApexCrimson.copy(alpha = 0.20f))
                            .border(1.dp, ApexCrimson, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "G${hud.gear}",
                            style = TelemetryNumberStyle.copy(fontSize = 14.sp),
                            color = ApexCrimson
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = hud.speedKmh.toString().padStart(3, '0'),
                                style = TelemetryNumberStyle.copy(fontSize = 26.sp),
                                color = if (hud.isNitroActive) NitroCyan else TelemetryWhite
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "KM/H",
                                style = MaterialTheme.typography.labelSmall,
                                color = TelemetryMuted,
                                modifier = Modifier.padding(bottom = 4.dp)
                            )
                        }
                        // RPM bar
                        Box(
                            modifier = Modifier
                                .width(88.dp)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(CarbonSurfaceHigh)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hud.rpmFraction)
                                    .height(5.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(EmeraldBoost, ChampionshipGold, ApexCrimson)
                                        )
                                    )
                            )
                        }
                    }
                }
            }

            // Nitro Bar
            Surface(
                color = CarbonSurface.copy(alpha = 0.86f),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Nitro level",
                            tint = NitroCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "NITRO ${(hud.nitroCharge * 100).roundToInt()}%",
                            style = TelemetryNumberStyle.copy(fontSize = 12.sp),
                            color = NitroCyan
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(108.dp)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(CarbonSurfaceHigh)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(hud.nitroCharge.coerceIn(0f, 1f))
                                .height(8.dp)
                                .background(
                                    if (hud.isNitroActive) Color.White else NitroCyan
                                )
                        )
                    }
                }
            }
        }

        // Pedals Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (controlScheme == ControlScheme.ARCADE_PEDALS) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    HoldPedalButton(
                        label = "LEFT",
                        isPressed = leftPressed,
                        accentColor = TelemetryWhite,
                        onPressedChange = onLeftChange,
                        modifier = Modifier
                            .size(width = 78.dp, height = 68.dp)
                            .testTag("steer_left_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Steer left",
                            tint = if (leftPressed) CarbonBg else TelemetryWhite,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    HoldPedalButton(
                        label = "RIGHT",
                        isPressed = rightPressed,
                        accentColor = TelemetryWhite,
                        onPressedChange = onRightChange,
                        modifier = Modifier
                            .size(width = 78.dp, height = 68.dp)
                            .testTag("steer_right_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Steer right",
                            tint = if (rightPressed) CarbonBg else TelemetryWhite,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            } else {
                Surface(
                    color = CarbonSurface.copy(alpha = 0.72f),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.border(1.dp, CarbonSurfaceHigh, RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = "SLIDE TRACK TO STEER",
                        style = MaterialTheme.typography.labelMedium,
                        color = TelemetryMuted,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (!autoThrottle) {
                    HoldPedalButton(
                        label = "GAS",
                        isPressed = true,
                        accentColor = EmeraldBoost,
                        onPressedChange = onThrottleChange,
                        modifier = Modifier
                            .size(width = 68.dp, height = 68.dp)
                            .testTag("throttle_button")
                    ) {
                        Text(
                            text = "GAS",
                            style = MaterialTheme.typography.labelLarge,
                            color = EmeraldBoost
                        )
                    }
                }

                HoldPedalButton(
                    label = "DRIFT",
                    isPressed = driftPressed,
                    accentColor = ChampionshipGold,
                    onPressedChange = onDriftChange,
                    modifier = Modifier
                        .size(width = 76.dp, height = 68.dp)
                        .testTag("drift_button")
                ) {
                    Text(
                        text = "DRIFT",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (driftPressed) CarbonBg else ChampionshipGold
                    )
                }

                HoldPedalButton(
                    label = "NITRO",
                    isPressed = nitroPressed,
                    accentColor = NitroCyan,
                    onPressedChange = onNitroChange,
                    modifier = Modifier
                        .size(width = 80.dp, height = 68.dp)
                        .testTag("nitro_button")
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Bolt,
                            contentDescription = "Activate nitro",
                            tint = if (nitroPressed) CarbonBg else NitroCyan,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "NITRO",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (nitroPressed) CarbonBg else NitroCyan
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldPedalButton(
    label: String,
    isPressed: Boolean,
    accentColor: Color,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        color = if (isPressed) accentColor else CarbonSurface.copy(alpha = 0.85f),
        shape = RoundedCornerShape(18.dp),
        modifier = modifier
            .border(
                width = 1.5.dp,
                color = if (isPressed) accentColor else accentColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(18.dp)
            )
            .pointerInput(label) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressedChange(true)
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.changes.none { it.pressed }) {
                                break
                            }
                        }
                    } finally {
                        onPressedChange(false)
                    }
                }
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            content()
        }
    }
}

@Composable
private fun RacePausedOverlay(
    trackName: String,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onExit: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xBB050810)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .widthIn(max = 380.dp)
                .fillMaxWidth(0.88f)
                .border(1.5.dp, CarbonSurfaceHigh, RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.race_paused),
                    style = MaterialTheme.typography.headlineMedium,
                    color = TelemetryWhite
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = trackName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TelemetryMuted
                )
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onResume,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("resume_race_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ApexCrimson)
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_resume))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("restart_race_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.action_restart))
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("quit_race_button")
                ) {
                    Text(stringResource(R.string.action_quit_race))
                }
            }
        }
    }
}

@Composable
private fun RaceFinishedOverlay(
    summary: RaceSummary,
    track: TrackSpec,
    onRaceAgain: () -> Unit,
    onExitToPits: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC04070E)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CarbonSurface),
            shape = RoundedCornerShape(26.dp),
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.90f)
                .border(1.5.dp, track.accentColor.copy(alpha = 0.65f), RoundedCornerShape(26.dp))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEvents,
                    contentDescription = "Finish trophy",
                    tint = if (summary.position == 1) ChampionshipGold else track.accentColor,
                    modifier = Modifier.size(44.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.race_finished),
                    style = MaterialTheme.typography.labelLarge,
                    color = track.accentColor
                )
                Text(
                    text = when {
                        summary.mode == RaceMode.ENDLESS_RUSH -> "RUSH SCORE: ${summary.driftScore}"
                        summary.position == 1 -> "1ST PLACE VICTORY"
                        summary.position == 2 -> "2ND PLACE PODIUM"
                        summary.position == 3 -> "3RD PLACE PODIUM"
                        else -> "FINISHED #${summary.position}"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = TelemetryWhite
                )

                if (summary.isNewRecord) {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        color = ChampionshipGold.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.label_new_record),
                            style = MaterialTheme.typography.labelMedium,
                            color = ChampionshipGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Surface(
                    color = CarbonSurfaceHigh,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SummaryStatRow("TOTAL TIME", formatRaceTime(summary.finishTimeMs))
                        if (summary.mode != RaceMode.ENDLESS_RUSH) {
                            SummaryStatRow("BEST LAP", formatRaceTime(summary.bestLapMs))
                        }
                        SummaryStatRow("TOP SPEED", "${summary.topSpeedKmh} KM/H")
                        SummaryStatRow("DRIFT SCORE", "${summary.driftScore} PTS")
                        SummaryStatRow(
                            "CREDITS EARNED",
                            "+${summary.creditsEarned} CR",
                            valueColor = ChampionshipGold
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = onRaceAgain,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("race_again_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ApexCrimson)
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("RACE AGAIN")
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onExitToPits,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("back_to_pits_button")
                ) {
                    Text("RETURN TO PITS")
                }
            }
        }
    }
}

@Composable
private fun SummaryStatRow(
    label: String,
    value: String,
    valueColor: Color = TelemetryWhite
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TelemetryMuted)
        Text(value, style = TelemetryNumberStyle.copy(fontSize = 15.sp), color = valueColor)
    }
}
