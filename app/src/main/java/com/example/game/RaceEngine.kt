package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.RacingCatalog
import com.example.model.CarBodyShape
import com.example.model.CarGarageState
import com.example.model.CarLivery
import com.example.model.RaceMode
import com.example.model.RaceSummary
import com.example.model.TrackSpec
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

data class RivalCarState(
    val id: Int,
    val name: String,
    val laneNorm: Float, // -0.78f..0.78f across road width
    val targetLaneNorm: Float,
    val distanceMeters: Float,
    val speedMps: Float,
    val basePaceMps: Float,
    val bodyShape: CarBodyShape,
    val livery: CarLivery,
    val nearMissAwarded: Boolean = false
)

data class BoostPadItem(
    val id: Int,
    val distanceMeters: Float,
    val laneNorm: Float
)

data class SkidSegment(
    val distanceMeters: Float,
    val roadNormX: Float,
    val alpha: Float
)

data class SparkParticle(
    val roadNormX: Float,
    val distanceMeters: Float,
    val vx: Float,
    val life: Float,
    val color: Color
)

enum class RacePhase {
    COUNTDOWN,
    RACING,
    PAUSED,
    FINISHED
}

data class RaceInput(
    val steerInput: Float = 0f, // -1f (left) to +1f (right)
    val throttleHeld: Boolean = true,
    val brakeOrDriftHeld: Boolean = false,
    val nitroHeld: Boolean = false
)

data class RaceHudState(
    val phase: RacePhase = RacePhase.COUNTDOWN,
    val countdownValue: Int = 3,
    val speedKmh: Int = 0,
    val gear: Int = 1,
    val rpmFraction: Float = 0.2f,
    val nitroCharge: Float = 0.65f,
    val isNitroActive: Boolean = false,
    val isDrifting: Boolean = false,
    val currentLap: Int = 1,
    val totalLaps: Int = 3,
    val position: Int = 1,
    val totalRacers: Int = 6,
    val elapsedTimeMs: Long = 0L,
    val currentLapTimeMs: Long = 0L,
    val bestLapTimeMs: Long = 0L,
    val driftScore: Int = 0,
    val nearMissCount: Int = 0,
    val shieldsRemaining: Int = 3,
    val bannerMessage: String? = null,
    val playerDistanceMeters: Float = 0f,
    val playerLaneNorm: Float = 0f,
    val playerYawDegrees: Float = 0f,
    val steerAngleNorm: Float = 0f,
    val isBraking: Boolean = false,
    val rivals: List<RivalCarState> = emptyList(),
    val boostPads: List<BoostPadItem> = emptyList(),
    val skids: List<SkidSegment> = emptyList(),
    val sparks: List<SparkParticle> = emptyList(),
    val collisionFlashAlpha: Float = 0f,
    val timeSec: Float = 0f
)

class RaceEngine(
    val track: TrackSpec,
    val mode: RaceMode,
    val playerCar: CarGarageState,
    private val autoThrottle: Boolean
) {
    private var phase: RacePhase = RacePhase.COUNTDOWN
    private var countdownTimerSec: Float = 3.2f

    private var playerDistance: Float = 0f
    private var playerLaneNorm: Float = 0f
    private var lateralVelocity: Float = 0f
    private var speedMps: Float = 0f
    private var playerYawDeg: Float = 0f
    private var nitroCharge: Float = 0.65f
    private var isNitroActive: Boolean = false
    private var isDrifting: Boolean = false

    private var elapsedSec: Float = 0f
    private var currentLapStartSec: Float = 0f
    private var bestLapSec: Float = 0f
    private var currentLap: Int = 1
    private var maxSpeedRecordedKmh: Int = 0
    private var driftScore: Int = 0
    private var driftAccumulator: Float = 0f
    private var nearMissCount: Int = 0
    private var shieldsRemaining: Int = 3
    private var collisionCooldownSec: Float = 0f
    private var collisionFlashAlpha: Float = 0f
    private var bannerMessage: String? = null
    private var bannerTimerSec: Float = 0f

    private var rivals: MutableList<RivalCarState> = mutableListOf()
    private var boostPads: MutableList<BoostPadItem> = mutableListOf()
    private val skids = ArrayDeque<SkidSegment>(90)
    private val sparks = mutableListOf<SparkParticle>()
    private var nextEndlessSpawnDist: Float = 160f
    private var endlessPadSpawnDist: Float = 260f
    private val rng = Random(System.currentTimeMillis())

    init {
        reset()
    }

    fun reset() {
        phase = RacePhase.COUNTDOWN
        countdownTimerSec = 3.2f
        playerDistance = 0f
        playerLaneNorm = 0f
        lateralVelocity = 0f
        speedMps = 0f
        playerYawDeg = 0f
        nitroCharge = 0.65f
        isNitroActive = false
        isDrifting = false
        elapsedSec = 0f
        currentLapStartSec = 0f
        bestLapSec = 0f
        currentLap = 1
        maxSpeedRecordedKmh = 0
        driftScore = 0
        driftAccumulator = 0f
        nearMissCount = 0
        shieldsRemaining = 3
        collisionCooldownSec = 0f
        collisionFlashAlpha = 0f
        bannerMessage = null
        bannerTimerSec = 0f
        skids.clear()
        sparks.clear()

        setupRivalsAndPads()
    }

    private fun setupRivalsAndPads() {
        rivals.clear()
        boostPads.clear()

        val rivalNames = listOf("K. TAKAHASHI", "M. VANCE", "S. MORETTI", "A. SILVA", "R. CHEN")
        val rivalLiveries = listOf(
            CarLivery("Cobalt", Color(0xFF0091EA), Color(0xFF0A1628), Color(0xFF00E5FF)),
            CarLivery("Amber", Color(0xFFFF8F00), Color(0xFF1F160A), Color(0xFFFFFFFF)),
            CarLivery("Emerald", Color(0xFF00C853), Color(0xFF0B1F14), Color(0xFFFFC83D)),
            CarLivery("Violet", Color(0xFF9C27B0), Color(0xFF1B0A22), Color(0xFF00E5FF)),
            CarLivery("Silver", Color(0xFFB0BEC5), Color(0xFF182028), Color(0xFFFF4D2D))
        )
        val shapes = CarBodyShape.entries

        when (mode) {
            RaceMode.GRAND_PRIX -> {
                val playerMaxMps = playerCar.maxSpeedKmh / 3.6f
                for (i in 0 until track.rivalCount) {
                    val paceFactor = 0.72f + (i * 0.048f)
                    val lane = if (i % 2 == 0) -0.40f else 0.40f
                    rivals.add(
                        RivalCarState(
                            id = i,
                            name = rivalNames[i % rivalNames.size],
                            laneNorm = lane,
                            targetLaneNorm = lane,
                            distanceMeters = 18f + i * 16f,
                            speedMps = 0f,
                            basePaceMps = (playerMaxMps * paceFactor).coerceIn(48f, 88f),
                            bodyShape = shapes[(i + 1) % shapes.size],
                            livery = rivalLiveries[i % rivalLiveries.size]
                        )
                    )
                }
            }
            RaceMode.TIME_ATTACK -> {
                // Solo hotlap; no rivals
            }
            RaceMode.ENDLESS_RUSH -> {
                nextEndlessSpawnDist = 140f
                for (i in 0 until 6) {
                    spawnEndlessTraffic(110f + i * 65f)
                }
            }
        }

        // Place boost pads along the circuit
        val padInterval = 280f
        val totalCourseMeters = if (mode == RaceMode.ENDLESS_RUSH) 1400f else track.lapLengthMeters * track.laps
        var d = 190f
        var padId = 1
        while (d < totalCourseMeters) {
            val lane = ((padId % 3) - 1) * 0.46f
            boostPads.add(BoostPadItem(id = padId++, distanceMeters = d, laneNorm = lane))
            d += padInterval
        }
        endlessPadSpawnDist = totalCourseMeters
    }

    private fun spawnEndlessTraffic(distance: Float) {
        val shapes = CarBodyShape.entries
        val colors = listOf(
            CarLivery("Traffic Blue", Color(0xFF2979FF), Color(0xFF0E1728), Color(0xFFFFFFFF)),
            CarLivery("Traffic Gold", Color(0xFFFFB300), Color(0xFF201809), Color(0xFF1A1A1A)),
            CarLivery("Traffic Teal", Color(0xFF00BFA5), Color(0xFF0B1F1D), Color(0xFFFFFFFF)),
            CarLivery("Traffic Red", Color(0xFFE53935), Color(0xFF1F0C0C), Color(0xFFFFC83D))
        )
        val laneOptions = listOf(-0.58f, -0.20f, 0.20f, 0.58f)
        val chosenLane = laneOptions[rng.nextInt(laneOptions.size)]
        val waveSpeed = (34f + (elapsedSec * 0.35f)).coerceAtMost(62f)
        rivals.add(
            RivalCarState(
                id = rng.nextInt(100_000),
                name = "TRAFFIC",
                laneNorm = chosenLane,
                targetLaneNorm = chosenLane,
                distanceMeters = distance,
                speedMps = waveSpeed,
                basePaceMps = waveSpeed,
                bodyShape = shapes[rng.nextInt(shapes.size)],
                livery = colors[rng.nextInt(colors.size)]
            )
        )
    }

    fun pause() {
        if (phase == RacePhase.RACING) {
            phase = RacePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == RacePhase.PAUSED) {
            phase = RacePhase.RACING
        }
    }

    fun roadOffsetAt(distanceMeters: Float): Float {
        val f = track.curveFrequency
        val primary = sin(distanceMeters * f)
        val secondary = 0.45f * sin(distanceMeters * f * 2.15f + 1.1f)
        return (primary + secondary) * track.curveAmplitude
    }

    fun roadCurveSlopeAt(distanceMeters: Float): Float {
        val delta = 8f
        return (roadOffsetAt(distanceMeters + delta) - roadOffsetAt(distanceMeters - delta)) / (2f * delta)
    }

    fun step(dtRaw: Float, input: RaceInput): RaceSummary? {
        val dt = dtRaw.coerceIn(0.001f, 0.05f)
        if (phase == RacePhase.PAUSED || phase == RacePhase.FINISHED) {
            return null
        }

        if (phase == RacePhase.COUNTDOWN) {
            countdownTimerSec -= dt
            if (countdownTimerSec <= 0f) {
                phase = RacePhase.RACING
                showBanner("GO!", 0.9f)
            }
            return null
        }

        elapsedSec += dt
        if (collisionCooldownSec > 0f) collisionCooldownSec = (collisionCooldownSec - dt).coerceAtLeast(0f)
        if (collisionFlashAlpha > 0f) collisionFlashAlpha = (collisionFlashAlpha - dt * 2.6f).coerceAtLeast(0f)
        if (bannerTimerSec > 0f) {
            bannerTimerSec -= dt
            if (bannerTimerSec <= 0f) bannerMessage = null
        }

        // Compute powertrain & boost physics
        val maxMps = playerCar.maxSpeedKmh / 3.6f
        val accelMps2 = playerCar.accelRate / 3.6f

        val canNitro = input.nitroHeld && nitroCharge > 0.03f && speedMps > 12f
        isNitroActive = canNitro
        if (isNitroActive) {
            nitroCharge = (nitroCharge - dt * 0.34f).coerceAtLeast(0f)
        } else {
            nitroCharge = (nitroCharge + dt * 0.025f).coerceAtMost(1f)
        }

        val effectiveThrottle = if (autoThrottle) !input.brakeOrDriftHeld else input.throttleHeld
        val targetTopMps = when {
            isNitroActive -> maxMps * playerCar.nitroBoostMultiplier
            abs(playerLaneNorm) > 0.88f -> maxMps * 0.72f // Off-road rumble strip penalty
            else -> maxMps
        }

        // Drifting logic: holding Drift while steering at speed
        val isSteeringHard = abs(input.steerInput) > 0.25f
        isDrifting = input.brakeOrDriftHeld && isSteeringHard && speedMps > 24f

        if (isNitroActive) {
            speedMps = (speedMps + accelMps2 * 1.85f * dt).coerceAtMost(targetTopMps)
        } else if (input.brakeOrDriftHeld && !isDrifting) {
            speedMps = (speedMps - accelMps2 * 1.75f * dt).coerceAtLeast(10f)
        } else if (isDrifting) {
            // Maintain solid drift carry speed while sliding
            val driftCarry = targetTopMps * 0.86f
            speedMps = if (speedMps > driftCarry) {
                (speedMps - accelMps2 * 0.45f * dt).coerceAtLeast(driftCarry)
            } else {
                (speedMps + accelMps2 * 0.45f * dt).coerceAtMost(driftCarry)
            }
        } else if (effectiveThrottle) {
            val accelScale = if (speedMps < maxMps * 0.5f) 1.35f else 0.85f
            speedMps = (speedMps + accelMps2 * accelScale * dt).coerceAtMost(targetTopMps)
        } else {
            speedMps = (speedMps - 14f * dt).coerceAtLeast(0f)
        }

        if (abs(playerLaneNorm) > 0.88f && speedMps > targetTopMps) {
            speedMps = (speedMps - 38f * dt).coerceAtLeast(targetTopMps)
        }

        // Steering & Centrifugal Curve Force
        val steerRate = (2.15f * playerCar.steerAgility) * (if (isDrifting) 1.32f else 1.0f)
        val curveSlope = roadCurveSlopeAt(playerDistance)
        val centrifugalPull = -curveSlope * (speedMps / 42f) * 0.42f

        val desiredLatVel = input.steerInput * steerRate + centrifugalPull
        val latResponse = if (isDrifting) 7.5f else 12.5f
        lateralVelocity += (desiredLatVel - lateralVelocity) * (latResponse * dt).coerceAtMost(1f)
        playerLaneNorm = (playerLaneNorm + lateralVelocity * dt).coerceIn(-0.96f, 0.96f)

        // Car visual yaw
        val targetYaw = (input.steerInput * (if (isDrifting) 26f else 13f)) + (lateralVelocity * 4.5f)
        playerYawDeg += (targetYaw - playerYawDeg) * (11f * dt).coerceAtMost(1f)

        // Advance distance
        val prevDistance = playerDistance
        playerDistance += speedMps * dt

        val kmh = (speedMps * 3.6f).roundToInt()
        if (kmh > maxSpeedRecordedKmh) maxSpeedRecordedKmh = kmh

        // Drift scoring, skid marks & sparks
        if (isDrifting) {
            val ptsPerSec = 260f * (speedMps / 50f)
            driftAccumulator += ptsPerSec * dt
            nitroCharge = (nitroCharge + dt * 0.19f).coerceAtMost(1f)
            if (driftAccumulator >= 25f) {
                val whole = driftAccumulator.toInt()
                driftScore += whole
                driftAccumulator -= whole
            }
            if (skids.size >= 85) skids.removeFirst()
            skids.addLast(SkidSegment(playerDistance - 2.2f, playerLaneNorm - 0.08f, 0.65f))
            if (skids.size >= 85) skids.removeFirst()
            skids.addLast(SkidSegment(playerDistance - 2.2f, playerLaneNorm + 0.08f, 0.65f))

            if (rng.nextFloat() < 0.65f) {
                sparks.add(
                    SparkParticle(
                        roadNormX = playerLaneNorm + (rng.nextFloat() - 0.5f) * 0.14f,
                        distanceMeters = playerDistance - 2.5f,
                        vx = (rng.nextFloat() - 0.5f) * 0.8f,
                        life = 0.35f,
                        color = if (rng.nextBoolean()) Color(0xFFFFC83D) else Color(0xFFFF6D00)
                    )
                )
            }
        }

        // Update particles
        val sparkIter = sparks.iterator()
        while (sparkIter.hasNext()) {
            val s = sparkIter.next()
            val nextLife = s.life - dt
            if (nextLife <= 0f) {
                sparkIter.remove()
            } else {
                val idx = sparks.indexOf(s)
                if (idx >= 0) {
                    sparks[idx] = s.copy(
                        roadNormX = s.roadNormX + s.vx * dt,
                        distanceMeters = s.distanceMeters - 4f * dt,
                        life = nextLife
                    )
                }
            }
        }

        // Check Boost Pads
        for (pad in boostPads) {
            if (pad.distanceMeters in prevDistance..playerDistance && abs(pad.laneNorm - playerLaneNorm) < 0.24f) {
                nitroCharge = (nitroCharge + 0.30f).coerceAtMost(1f)
                speedMps = (speedMps + 14f).coerceAtMost(maxMps * playerCar.nitroBoostMultiplier)
                showBanner("BOOST PAD!", 0.8f)
            }
        }

        // Update rivals & check collisions / near misses
        updateRivals(dt)

        // Endless rush traffic recycling/spawning
        if (mode == RaceMode.ENDLESS_RUSH) {
            rivals.removeAll { it.distanceMeters < playerDistance - 40f }
            while (nextEndlessSpawnDist < playerDistance + 360f) {
                spawnEndlessTraffic(nextEndlessSpawnDist)
                nextEndlessSpawnDist += (52f + rng.nextFloat() * 38f)
            }
            if (endlessPadSpawnDist < playerDistance + 420f) {
                boostPads.removeAll { it.distanceMeters < playerDistance - 40f }
                boostPads.add(
                    BoostPadItem(
                        id = rng.nextInt(100_000),
                        distanceMeters = endlessPadSpawnDist,
                        laneNorm = ((rng.nextInt(3)) - 1) * 0.45f
                    )
                )
                endlessPadSpawnDist += 260f
            }
            if (shieldsRemaining <= 0) {
                phase = RacePhase.FINISHED
                return buildRaceSummary(completedRace = true)
            }
        } else {
            // Check Lap Completion
            val newLap = (playerDistance / track.lapLengthMeters).toInt() + 1
            if (newLap > currentLap) {
                val lapDuration = elapsedSec - currentLapStartSec
                if (bestLapSec <= 0f || lapDuration < bestLapSec) {
                    bestLapSec = lapDuration
                }
                currentLapStartSec = elapsedSec

                if (newLap > track.laps) {
                    phase = RacePhase.FINISHED
                    return buildRaceSummary(completedRace = true)
                } else {
                    currentLap = newLap
                    if (currentLap == track.laps) {
                        showBanner("FINAL LAP!", 1.4f)
                    } else {
                        showBanner("LAP $currentLap / ${track.laps}", 1.1f)
                    }
                }
            }
        }

        return null
    }

    private fun updateRivals(dt: Float) {
        for (i in rivals.indices) {
            val r = rivals[i]
            val updatedDist: Float
            val updatedSpeed: Float
            var targetLane = r.targetLaneNorm

            if (mode == RaceMode.ENDLESS_RUSH) {
                updatedSpeed = r.basePaceMps
                updatedDist = r.distanceMeters + updatedSpeed * dt
            } else {
                // Rubber-band slightly so races stay exciting without feeling unfair
                val distDiff = playerDistance - r.distanceMeters
                val rubberBand = when {
                    distDiff > 160f -> 1.12f
                    distDiff < -180f -> 0.88f
                    else -> 1.0f
                }
                val slope = abs(roadCurveSlopeAt(r.distanceMeters))
                val cornerFactor = (1f - slope * 0.16f).coerceIn(0.82f, 1f)
                val targetSpeed = r.basePaceMps * rubberBand * cornerFactor
                updatedSpeed = r.speedMps + (targetSpeed - r.speedMps) * (2.5f * dt).coerceAtMost(1f)
                updatedDist = r.distanceMeters + updatedSpeed * dt

                if (rng.nextFloat() < 0.008f) {
                    targetLane = ((rng.nextInt(5)) - 2) * 0.30f
                }
            }

            val nextLane = r.laneNorm + (targetLane - r.laneNorm) * (2.2f * dt).coerceAtMost(1f)
            var nearMissDone = r.nearMissAwarded

            // Collision & Near-Miss detection with Player
            val dz = abs(updatedDist - playerDistance)
            val dx = abs(nextLane - playerLaneNorm)

            if (dz < 5.0f && dx < 0.25f) {
                if (collisionCooldownSec <= 0f) {
                    collisionCooldownSec = 0.85f
                    collisionFlashAlpha = 0.8f
                    speedMps *= 0.62f
                    lateralVelocity = if (playerLaneNorm < nextLane) -1.2f else 1.2f
                    if (mode == RaceMode.ENDLESS_RUSH) {
                        shieldsRemaining = (shieldsRemaining - 1).coerceAtLeast(0)
                        showBanner("IMPACT! SHIELD -1", 1.0f)
                    } else {
                        showBanner("COLLISION!", 0.7f)
                    }
                }
            } else if (!nearMissDone && dz < 7.5f && dx in 0.25f..0.44f && speedMps > updatedSpeed + 6f) {
                nearMissDone = true
                nearMissCount++
                driftScore += 150
                nitroCharge = (nitroCharge + 0.14f).coerceAtMost(1f)
                showBanner("NEAR MISS +150", 0.8f)
            }

            rivals[i] = r.copy(
                distanceMeters = updatedDist,
                speedMps = updatedSpeed,
                laneNorm = nextLane,
                targetLaneNorm = targetLane,
                nearMissAwarded = nearMissDone
            )
        }
    }

    private fun computePosition(): Int {
        return when (mode) {
            RaceMode.GRAND_PRIX -> 1 + rivals.count { it.distanceMeters > playerDistance }
            RaceMode.TIME_ATTACK -> {
                val elapsedMs = (elapsedSec * 1000L).toLong()
                when {
                    elapsedMs <= track.goldTimeMs -> 1
                    elapsedMs <= track.silverTimeMs -> 2
                    elapsedMs <= track.bronzeTimeMs -> 3
                    else -> 4
                }
            }
            RaceMode.ENDLESS_RUSH -> 1
        }
    }

    private fun buildRaceSummary(completedRace: Boolean): RaceSummary {
        val elapsedMs = (elapsedSec * 1000L).toLong()
        val bestLapMs = if (bestLapSec > 0f) (bestLapSec * 1000L).toLong() else elapsedMs
        val pos = computePosition()
        val totalRacers = if (mode == RaceMode.GRAND_PRIX) track.rivalCount + 1 else 1

        val baseReward = when (mode) {
            RaceMode.GRAND_PRIX -> when (pos) {
                1 -> 450
                2 -> 320
                3 -> 220
                else -> 130
            }
            RaceMode.TIME_ATTACK -> when (pos) {
                1 -> 420
                2 -> 280
                3 -> 190
                else -> 100
            }
            RaceMode.ENDLESS_RUSH -> 90 + (playerDistance / 12f).toInt()
        }
        val driftBonus = (driftScore / 15).coerceAtMost(350)
        val creditsEarned = ((baseReward + driftBonus) * track.rewardMultiplier).roundToInt()

        return RaceSummary(
            trackId = track.id,
            mode = mode,
            carId = playerCar.spec.id,
            position = pos,
            totalRacers = totalRacers,
            finishTimeMs = elapsedMs,
            bestLapMs = bestLapMs,
            topSpeedKmh = maxSpeedRecordedKmh,
            driftScore = driftScore + if (mode == RaceMode.ENDLESS_RUSH) (playerDistance / 4f).toInt() else 0,
            nearMissCount = nearMissCount,
            creditsEarned = creditsEarned,
            isNewRecord = false,
            completedRace = completedRace
        )
    }

    private fun showBanner(message: String, durationSec: Float) {
        bannerMessage = message
        bannerTimerSec = durationSec
    }

    fun snapshotHudState(): RaceHudState {
        val kmh = (speedMps * 3.6f).roundToInt()
        val maxKmh = playerCar.maxSpeedKmh
        val ratio = (kmh / maxKmh).coerceIn(0f, 1.15f)
        val gear = (1 + (ratio * 5.2f).toInt()).coerceIn(1, 6)
        val gearProgress = ((ratio * 5.2f) % 1f).coerceIn(0.18f, 0.98f)

        return RaceHudState(
            phase = phase,
            countdownValue = countdownTimerSec.toInt().coerceIn(0, 3),
            speedKmh = kmh,
            gear = gear,
            rpmFraction = gearProgress,
            nitroCharge = nitroCharge,
            isNitroActive = isNitroActive,
            isDrifting = isDrifting,
            currentLap = currentLap.coerceAtMost(track.laps),
            totalLaps = track.laps,
            position = computePosition(),
            totalRacers = if (mode == RaceMode.GRAND_PRIX) track.rivalCount + 1 else 1,
            elapsedTimeMs = (elapsedSec * 1000L).toLong(),
            currentLapTimeMs = ((elapsedSec - currentLapStartSec) * 1000L).toLong(),
            bestLapTimeMs = (bestLapSec * 1000L).toLong(),
            driftScore = driftScore,
            nearMissCount = nearMissCount,
            shieldsRemaining = shieldsRemaining,
            bannerMessage = bannerMessage,
            playerDistanceMeters = playerDistance,
            playerLaneNorm = playerLaneNorm,
            playerYawDegrees = playerYawDeg,
            steerAngleNorm = (playerYawDeg / 26f).coerceIn(-1f, 1f),
            isBraking = !autoThrottle && speedMps < 15f || (isDrifting),
            rivals = rivals.toList(),
            boostPads = boostPads.toList(),
            skids = skids.toList(),
            sparks = sparks.toList(),
            collisionFlashAlpha = collisionFlashAlpha,
            timeSec = elapsedSec
        )
    }
}

fun formatRaceTime(ms: Long): String {
    if (ms <= 0L) return "--:--.--"
    val totalHundredths = (ms / 10L)
    val hundredths = (totalHundredths % 100).toInt()
    val totalSeconds = (totalHundredths / 100).toInt()
    val seconds = totalSeconds % 60
    val minutes = totalSeconds / 60
    return "%02d:%02d.%02d".format(minutes, seconds, hundredths)
}
