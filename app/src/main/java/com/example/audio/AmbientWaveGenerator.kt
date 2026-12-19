package com.example.audio

import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * Generates high-realism, stereo (32 kHz), 45-second seamlessly overlap-crossfaded
 * acoustic nature WAV loops for the 5 ambient channels using multi-band biquad filtering,
 * physical droplet/wood-pop/wave-crest/birdsong models, and equal-power loop splicing.
 */
object AmbientWaveGenerator {

    const val SAMPLE_RATE = 32000
    const val DURATION_SEC = 45
    const val CHANNELS = 2
    private const val TOTAL_FRAMES = SAMPLE_RATE * DURATION_SEC
    private const val CROSSFADE_SEC = 2.0
    private const val FADE_FRAMES = (SAMPLE_RATE * CROSSFADE_SEC).toInt()
    private const val GEN_FRAMES = TOTAL_FRAMES + FADE_FRAMES

    fun ensureAmbientLoopFile(
        outFile: File,
        soundId: AmbientSoundId,
        onProgress: ((Int) -> Unit)? = null
    ) {
        outFile.parentFile?.mkdirs()
        val expectedMinSize = 44L + TOTAL_FRAMES.toLong() * CHANNELS * 2L - 1024L
        if (outFile.exists() && outFile.length() >= expectedMinSize) {
            onProgress?.invoke(100)
            return
        }

        val (left, right) = generateStereoFrames(soundId, onProgress)

        // Equal-power overlap-add splice: blend extra tail [TOTAL_FRAMES .. GEN_FRAMES)
        // seamlessly onto [0 .. FADE_FRAMES) so RMS energy remains constant across loop boundary.
        for (i in 0 until FADE_FRAMES) {
            val angle = (i.toDouble() / FADE_FRAMES) * (PI / 2.0)
            val wIn = sin(angle).toFloat()
            val wTail = cos(angle).toFloat()
            val tailIdx = TOTAL_FRAMES + i
            left[i] = left[i] * wIn + left[tailIdx] * wTail
            right[i] = right[i] * wIn + right[tailIdx] * wTail
        }

        // Peak-normalize gently only if needed to prevent clipping while keeping natural dynamics
        var peak = 0.001f
        for (i in 0 until TOTAL_FRAMES) {
            val al = kotlin.math.abs(left[i])
            val ar = kotlin.math.abs(right[i])
            if (al > peak) peak = al
            if (ar > peak) peak = ar
        }
        val gain = if (peak > 0.88f) 0.88f / peak else 1.0f

        writeStereoWavFile(outFile, left, right, TOTAL_FRAMES, gain)
        onProgress?.invoke(100)
    }

    private fun generateStereoFrames(
        soundId: AmbientSoundId,
        onProgress: ((Int) -> Unit)?
    ): Pair<FloatArray, FloatArray> {
        val left = FloatArray(GEN_FRAMES)
        val right = FloatArray(GEN_FRAMES)

        when (soundId) {
            AmbientSoundId.RAIN -> synthesizeRain(left, right, onProgress)
            AmbientSoundId.FIRE -> synthesizeFire(left, right, onProgress)
            AmbientSoundId.OCEAN -> synthesizeOcean(left, right, onProgress)
            AmbientSoundId.BIRDS -> synthesizeBirds(left, right, onProgress)
            AmbientSoundId.THUNDER -> synthesizeWaterfall(left, right, onProgress)
        }
        return left to right
    }

    // -------------------------------------------------------------------------
    // 1. RAIN: Warm foliage & courtyard rainfall + resonant water droplets
    // -------------------------------------------------------------------------
    private fun synthesizeRain(
        left: FloatArray,
        right: FloatArray,
        onProgress: ((Int) -> Unit)?
    ) {
        val rng = Random(104729)
        val pinkC = PinkNoiseState()
        val pinkL = PinkNoiseState()
        val pinkR = PinkNoiseState()

        val bedLpL = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 3200.0, 0.65) }
        val bedLpR = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 3200.0, 0.65) }
        val bedHpL = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 150.0, 0.707) }
        val bedHpR = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 150.0, 0.707) }

        val mistBpL = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 2100.0, 0.85) }
        val mistBpR = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 2250.0, 0.85) }
        val rumbleLp = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 95.0, 0.707) }
        var brown = 0.0

        var prevPct = 0
        for (i in 0 until GEN_FRAMES) {
            val t = i.toDouble() / SAMPLE_RATE
            val nC = pinkC.next(rng.nextDouble(-1.0, 1.0))
            val nL = pinkL.next(rng.nextDouble(-1.0, 1.0))
            val nR = pinkR.next(rng.nextDouble(-1.0, 1.0))
            val rawL = nC * 0.42 + nL * 0.58
            val rawR = nC * 0.42 + nR * 0.58

            // Organic gentle wind & rain shower swell
            val swellL = 0.80 + 0.14 * sin(2.0 * PI * t / 13.5) + 0.08 * sin(2.0 * PI * t / 7.2 + 0.8)
            val swellR = 0.80 + 0.14 * sin(2.0 * PI * t / 13.5 + 0.55) + 0.08 * sin(2.0 * PI * t / 7.2 + 1.4)

            val steadyL = bedHpL.process(bedLpL.process(rawL)) * 0.56 * swellL
            val steadyR = bedHpR.process(bedLpR.process(rawR)) * 0.56 * swellR
            val patteringL = mistBpL.process(nL) * 0.24 * (0.75 + 0.25 * sin(2.0 * PI * t / 5.1))
            val patteringR = mistBpR.process(nR) * 0.24 * (0.75 + 0.25 * sin(2.0 * PI * t / 5.4 + 1.1))

            // Distant soft atmospheric rain rumble (subtle, calming)
            brown = (brown + rng.nextDouble(-1.0, 1.0) * 0.035).coerceIn(-1.0, 1.0)
            val distantThunderEnv = 0.35 + 0.65 * (0.5 - 0.5 * cos(2.0 * PI * t / 22.5))
            val rumble = rumbleLp.process(brown) * 0.16 * distantThunderEnv

            left[i] = (steadyL + patteringL + rumble).toFloat()
            right[i] = (steadyR + patteringR + rumble).toFloat()

            val pct = (i * 70) / GEN_FRAMES
            if (pct >= prevPct + 15) {
                prevPct = pct
                onProgress?.invoke(pct)
            }
        }

        // Overlay ~420 physically-modeled resonant water droplets (upward bubble pitch glide)
        val dropCount = 420
        for (d in 0 until dropCount) {
            val startIdx = rng.nextInt(SAMPLE_RATE / 5, GEN_FRAMES - SAMPLE_RATE / 4)
            val isLeafDrop = rng.nextDouble() < 0.65
            val durSec = if (isLeafDrop) rng.nextDouble(0.012, 0.024) else rng.nextDouble(0.022, 0.040)
            val len = (durSec * SAMPLE_RATE).toInt()
            val f0 = if (isLeafDrop) rng.nextDouble(1250.0, 2700.0) else rng.nextDouble(520.0, 1150.0)
            val amp = rng.nextDouble(0.06, 0.22)
            val pan = rng.nextDouble(-0.85, 0.85)
            val gainL = amp * sqrt(0.5 * (1.0 - pan))
            val gainR = amp * sqrt(0.5 * (1.0 + pan))

            var phase = 0.0
            for (k in 0 until len) {
                val idx = startIdx + k
                if (idx >= GEN_FRAMES) break
                val norm = k.toDouble() / len
                val attack = (norm / 0.10).coerceIn(0.0, 1.0)
                val decay = exp(-4.8 * norm)
                val env = attack * decay
                val freq = f0 * (1.0 + 0.38 * norm)
                phase += 2.0 * PI * freq / SAMPLE_RATE
                val s = sin(phase) * env
                left[idx] += (s * gainL).toFloat()
                right[idx] += (s * gainR).toFloat()
            }
        }
        onProgress?.invoke(92)
    }

    // -------------------------------------------------------------------------
    // 2. FIRE: Warm enveloping hearth + resonant wood pops & dry ember crackles
    // -------------------------------------------------------------------------
    private fun synthesizeFire(
        left: FloatArray,
        right: FloatArray,
        onProgress: ((Int) -> Unit)?
    ) {
        val rng = Random(208391)
        val pinkL = PinkNoiseState()
        val pinkR = PinkNoiseState()
        val hearthLpL = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 230.0, 0.72) }
        val hearthLpR = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 230.0, 0.72) }
        val flameBpL = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 460.0, 0.85) }
        val flameBpR = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 490.0, 0.85) }

        var brownL = 0.0
        var brownR = 0.0
        var prevPct = 0

        for (i in 0 until GEN_FRAMES) {
            val t = i.toDouble() / SAMPLE_RATE
            brownL = (brownL * 0.996 + rng.nextDouble(-1.0, 1.0) * 0.055).coerceIn(-1.0, 1.0)
            brownR = (brownR * 0.996 + rng.nextDouble(-1.0, 1.0) * 0.055).coerceIn(-1.0, 1.0)

            val pL = pinkL.next(rng.nextDouble(-1.0, 1.0))
            val pR = pinkR.next(rng.nextDouble(-1.0, 1.0))

            // Multi-rate organic flame breathing
            val flickerL = 0.74 + 0.16 * sin(2.0 * PI * 0.38 * t) + 0.10 * sin(2.0 * PI * 1.15 * t + 0.4)
            val flickerR = 0.74 + 0.16 * sin(2.0 * PI * 0.41 * t + 0.9) + 0.10 * sin(2.0 * PI * 1.22 * t + 1.5)

            val lowL = hearthLpL.process(brownL * 0.7 + brownR * 0.3) * 0.95 * flickerL
            val lowR = hearthLpR.process(brownR * 0.7 + brownL * 0.3) * 0.95 * flickerR
            val midL = flameBpL.process(pL) * 0.32 * flickerL
            val midR = flameBpR.process(pR) * 0.32 * flickerR

            left[i] = (lowL + midL).toFloat()
            right[i] = (lowR + midR).toFloat()

            val pct = (i * 65) / GEN_FRAMES
            if (pct >= prevPct + 15) {
                prevPct = pct
                onProgress?.invoke(pct)
            }
        }

        // Resonant woody hearth pops (dual-mode damped wood resonance)
        repeat(68) {
            val startIdx = rng.nextInt(SAMPLE_RATE / 4, GEN_FRAMES - SAMPLE_RATE / 4)
            val durSamples = (rng.nextDouble(0.014, 0.032) * SAMPLE_RATE).toInt()
            val f1 = rng.nextDouble(520.0, 1080.0)
            val f2 = f1 * rng.nextDouble(2.1, 2.9)
            val amp = rng.nextDouble(0.18, 0.48)
            val pan = rng.nextDouble(-0.75, 0.75)
            val gL = amp * sqrt(0.5 * (1.0 - pan))
            val gR = amp * sqrt(0.5 * (1.0 + pan))

            for (k in 0 until durSamples) {
                val idx = startIdx + k
                if (idx >= GEN_FRAMES) break
                val lt = k.toDouble() / SAMPLE_RATE
                val norm = k.toDouble() / durSamples
                val env = ((norm / 0.06).coerceIn(0.0, 1.0)) * exp(-7.0 * norm)
                val sig = (0.65 * sin(2.0 * PI * f1 * lt) + 0.35 * sin(2.0 * PI * f2 * lt)) * env
                left[idx] += (sig * gL).toFloat()
                right[idx] += (sig * gR).toFloat()
            }
        }

        // Dry ember crackle clusters (band-limited crispy micro-bursts, never DC pops)
        val crackleFilter = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 3400.0, 1.1) }
        repeat(85) {
            val clusterBase = rng.nextInt(SAMPLE_RATE / 4, GEN_FRAMES - SAMPLE_RATE / 3)
            val burstCount = rng.nextInt(2, 5)
            val pan = rng.nextDouble(-0.8, 0.8)
            val gL = sqrt(0.5 * (1.0 - pan))
            val gR = sqrt(0.5 * (1.0 + pan))

            repeat(burstCount) {
                val offset = rng.nextInt(0, (SAMPLE_RATE * 0.085).toInt())
                val burstLen = rng.nextInt(90, 260)
                val amp = rng.nextDouble(0.14, 0.36)
                crackleFilter.reset()
                for (k in 0 until burstLen) {
                    val idx = clusterBase + offset + k
                    if (idx >= GEN_FRAMES) break
                    val norm = k.toDouble() / burstLen
                    val env = ((norm / 0.08).coerceIn(0.0, 1.0)) * exp(-5.5 * norm)
                    val s = crackleFilter.process(rng.nextDouble(-1.0, 1.0)) * env * amp
                    left[idx] += (s * gL).toFloat()
                    right[idx] += (s * gR).toFloat()
                }
            }
        }
        onProgress?.invoke(92)
    }

    // -------------------------------------------------------------------------
    // 3. OCEAN: Slow rolling irregular waves with dynamic crest filter & receding foam
    // -------------------------------------------------------------------------
    private fun synthesizeOcean(
        left: FloatArray,
        right: FloatArray,
        onProgress: ((Int) -> Unit)?
    ) {
        val rng = Random(319043)
        val pinkL = PinkNoiseState()
        val pinkR = PinkNoiseState()
        val deepLpL = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 130.0, 0.707) }
        val deepLpR = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 130.0, 0.707) }
        val foamHpL = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 950.0, 0.707) }
        val foamHpR = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 950.0, 0.707) }

        // One-pole dynamic low-pass state whose cutoff rises smoothly as waves break
        var dynLpL = 0.0
        var dynLpR = 0.0
        var brownL = 0.0
        var brownR = 0.0
        var prevPct = 0

        // Wave period ~9.0s -> exactly 5 natural waves across 45s loop!
        val wavePeriod = 9.0
        for (i in 0 until GEN_FRAMES) {
            val t = i.toDouble() / SAMPLE_RATE

            // Organic asymmetric wave cycle (slow 40% build, gentle 60% recede)
            val cyclePos = (t % wavePeriod) / wavePeriod
            val asym = if (cyclePos < 0.38) {
                val u = cyclePos / 0.38
                0.5 - 0.5 * cos(PI * u)
            } else {
                val u = (cyclePos - 0.38) / 0.62
                0.5 + 0.5 * cos(PI * u)
            }
            // Subtle variation in wave height between consecutive waves
            val heightMod = 0.84 + 0.16 * sin(2.0 * PI * t / 22.5)
            val swellL = (0.18 + 0.82 * asym * asym) * heightMod

            // Slight spatial shore offset (~0.32s) for realistic stereo shoreline motion
            val cyclePosR = ((t + 0.32) % wavePeriod) / wavePeriod
            val asymR = if (cyclePosR < 0.38) {
                val u = cyclePosR / 0.38
                0.5 - 0.5 * cos(PI * u)
            } else {
                val u = (cyclePosR - 0.38) / 0.62
                0.5 + 0.5 * cos(PI * u)
            }
            val swellR = (0.18 + 0.82 * asymR * asymR) * heightMod

            val pL = pinkL.next(rng.nextDouble(-1.0, 1.0))
            val pR = pinkR.next(rng.nextDouble(-1.0, 1.0))
            val sharedP = 0.35 * pL + 0.35 * pR

            // Dynamic cutoff opens from 260 Hz (deep trough) up to 2400 Hz (foaming crest)
            val cutoffL = 260.0 + 2140.0 * (asym * asym * asym)
            val cutoffR = 260.0 + 2140.0 * (asymR * asymR * asymR)
            val alphaL = (2.0 * PI * cutoffL / (SAMPLE_RATE + 2.0 * PI * cutoffL)).coerceIn(0.02, 0.45)
            val alphaR = (2.0 * PI * cutoffR / (SAMPLE_RATE + 2.0 * PI * cutoffR)).coerceIn(0.02, 0.45)

            dynLpL += alphaL * ((pL * 0.72 + sharedP * 0.28) - dynLpL)
            dynLpR += alphaR * ((pR * 0.72 + sharedP * 0.28) - dynLpR)

            // Receding foam hiss peaks slightly after crest
            val foamEnvL = (asym * (1.0 - cyclePos * 0.35)).coerceIn(0.0, 1.0)
            val foamEnvR = (asymR * (1.0 - cyclePosR * 0.35)).coerceIn(0.0, 1.0)
            val foamL = foamHpL.process(pL) * 0.14 * foamEnvL * foamEnvL
            val foamR = foamHpR.process(pR) * 0.14 * foamEnvR * foamEnvR

            brownL = (brownL * 0.997 + rng.nextDouble(-1.0, 1.0) * 0.048).coerceIn(-1.0, 1.0)
            brownR = (brownR * 0.997 + rng.nextDouble(-1.0, 1.0) * 0.048).coerceIn(-1.0, 1.0)
            val deepL = deepLpL.process(brownL) * 0.65 * (0.45 + 0.55 * swellL)
            val deepR = deepLpR.process(brownR) * 0.65 * (0.45 + 0.55 * swellR)

            left[i] = (dynLpL * 0.85 * swellL + foamL + deepL).toFloat()
            right[i] = (dynLpR * 0.85 * swellR + foamR + deepR).toFloat()

            val pct = (i * 90) / GEN_FRAMES
            if (pct >= prevPct + 15) {
                prevPct = pct
                onProgress?.invoke(pct)
            }
        }
    }

    // -------------------------------------------------------------------------
    // 4. BIRDS: Gentle dawn garden breeze + natural melodic birdsong + garden echo
    // -------------------------------------------------------------------------
    private fun synthesizeBirds(
        left: FloatArray,
        right: FloatArray,
        onProgress: ((Int) -> Unit)?
    ) {
        val rng = Random(421973)
        val pinkL = PinkNoiseState()
        val pinkR = PinkNoiseState()
        val breezeLpL = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 920.0, 0.65) }
        val breezeLpR = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 920.0, 0.65) }
        val breezeHpL = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 140.0, 0.707) }
        val breezeHpR = BiquadFilter().apply { setHighPass(SAMPLE_RATE, 140.0, 0.707) }

        val dryBirdsL = FloatArray(GEN_FRAMES)
        val dryBirdsR = FloatArray(GEN_FRAMES)

        // Subtle morning meadow leaves rustling
        for (i in 0 until GEN_FRAMES) {
            val t = i.toDouble() / SAMPLE_RATE
            val gust = 0.68 + 0.22 * sin(2.0 * PI * t / 15.0) + 0.10 * sin(2.0 * PI * t / 6.4 + 1.1)
            val nL = pinkL.next(rng.nextDouble(-1.0, 1.0))
            val nR = pinkR.next(rng.nextDouble(-1.0, 1.0))
            left[i] = (breezeHpL.process(breezeLpL.process(nL)) * 0.20 * gust).toFloat()
            right[i] = (breezeHpR.process(breezeLpR.process(nR)) * 0.20 * gust).toFloat()
        }
        onProgress?.invoke(35)

        // Helper to render smooth melodic bird syllable with natural 2nd harmonic warmth
        fun renderSyllable(
            startFrame: Int,
            durSec: Double,
            fStart: Double,
            fMid: Double,
            fEnd: Double,
            amp: Double,
            pan: Double,
            vibratoDepthHz: Double = 0.0,
            vibratoRateHz: Double = 0.0
        ) {
            val len = (durSec * SAMPLE_RATE).toInt().coerceAtLeast(16)
            val gL = amp * sqrt(0.5 * (1.0 - pan))
            val gR = amp * sqrt(0.5 * (1.0 + pan))
            var phase = 0.0
            for (k in 0 until len) {
                val idx = startFrame + k
                if (idx >= GEN_FRAMES) break
                val norm = k.toDouble() / len
                // Smooth Hanning-attack / soft exponential release (zero clicks)
                val env = sin(PI * norm) * (0.45 + 0.55 * sin(PI * norm)) * exp(-0.65 * norm)
                // Quadratic Bezier pitch curve through fStart -> fMid -> fEnd
                val u = 1.0 - norm
                val baseF = u * u * fStart + 2.0 * u * norm * fMid + norm * norm * fEnd
                val vib = if (vibratoDepthHz > 0.0) vibratoDepthHz * sin(2.0 * PI * vibratoRateHz * (k.toDouble() / SAMPLE_RATE)) else 0.0
                val instFreq = (baseF + vib).coerceIn(220.0, 7200.0)
                phase += 2.0 * PI * instFreq / SAMPLE_RATE
                val tone = 0.80 * sin(phase) + 0.16 * sin(phase * 2.0) + 0.04 * sin(phase * 3.0)
                val s = tone * env
                dryBirdsL[idx] += (s * gL).toFloat()
                dryBirdsR[idx] += (s * gR).toFloat()
            }
        }

        // Schedule 18 multi-syllable songbird / bulbul phrases across 45s with calm pauses
        val phraseStartsSec = listOf(
            0.9, 3.1, 5.6, 8.2, 11.4, 14.0, 16.8, 19.7, 22.3,
            25.1, 27.9, 30.8, 33.4, 36.2, 38.9, 41.5
        )
        for (startSec in phraseStartsSec) {
            val pan = rng.nextDouble(-0.78, 0.78)
            val syllables = rng.nextInt(3, 6)
            var cursor = (startSec * SAMPLE_RATE).toInt()
            val register = rng.nextDouble(2100.0, 3400.0)
            repeat(syllables) { sIdx ->
                val dur = rng.nextDouble(0.085, 0.185)
                val up = (sIdx % 2 == 0)
                val f0 = register * rng.nextDouble(0.88, 1.05)
                val fMid = if (up) f0 * rng.nextDouble(1.18, 1.38) else f0 * rng.nextDouble(0.76, 0.92)
                val fEnd = if (up) f0 * rng.nextDouble(1.06, 1.24) else f0 * rng.nextDouble(0.70, 0.86)
                renderSyllable(
                    startFrame = cursor,
                    durSec = dur,
                    fStart = f0,
                    fMid = fMid,
                    fEnd = fEnd,
                    amp = rng.nextDouble(0.11, 0.19),
                    pan = pan,
                    vibratoDepthHz = if (sIdx == syllables - 1) rng.nextDouble(25.0, 55.0) else 0.0,
                    vibratoRateHz = rng.nextDouble(16.0, 22.0)
                )
                cursor += ((dur + rng.nextDouble(0.055, 0.135)) * SAMPLE_RATE).toInt()
            }
        }

        // Gentle distant dove coos ("coo... coo-coo")
        val doveStartsSec = listOf(4.2, 12.6, 20.9, 29.3, 37.6)
        for (ds in doveStartsSec) {
            val pan = rng.nextDouble(-0.65, 0.65)
            val baseF = rng.nextDouble(445.0, 520.0)
            val f0 = (ds * SAMPLE_RATE).toInt()
            renderSyllable(f0, 0.34, baseF * 0.94, baseF * 1.06, baseF * 0.92, 0.14, pan)
            renderSyllable(f0 + (0.48 * SAMPLE_RATE).toInt(), 0.24, baseF, baseF * 1.05, baseF * 0.95, 0.12, pan)
            renderSyllable(f0 + (0.78 * SAMPLE_RATE).toInt(), 0.42, baseF * 0.96, baseF * 1.02, baseF * 0.86, 0.13, pan)
        }

        // Crisp distant garden sparrow double-chirps
        repeat(14) {
            val tSec = rng.nextDouble(1.5, 42.5)
            val pan = rng.nextDouble(-0.85, 0.85)
            val f = rng.nextDouble(3250.0, 4200.0)
            val frame = (tSec * SAMPLE_RATE).toInt()
            renderSyllable(frame, 0.065, f * 0.9, f * 1.18, f * 1.02, 0.10, pan)
            renderSyllable(frame + (0.11 * SAMPLE_RATE).toInt(), 0.075, f * 0.95, f * 1.22, f * 0.96, 0.11, pan)
        }
        onProgress?.invoke(75)

        // Apply soft open-air garden stereo delay/reverb so birds sit naturally in space
        val d1 = (0.074 * SAMPLE_RATE).toInt()
        val d2 = (0.162 * SAMPLE_RATE).toInt()
        for (i in 0 until GEN_FRAMES) {
            var wetL = dryBirdsL[i]
            var wetR = dryBirdsR[i]
            if (i >= d1) {
                wetL += dryBirdsR[i - d1] * 0.20f
                wetR += dryBirdsL[i - d1] * 0.20f
            }
            if (i >= d2) {
                wetL += dryBirdsL[i - d2] * 0.10f
                wetR += dryBirdsR[i - d2] * 0.10f
            }
            left[i] += wetL
            right[i] += wetR
        }
        onProgress?.invoke(92)
    }

    // -------------------------------------------------------------------------
    // 5. WATERFALL: Deep plunge-pool rumble + rushing stream + airy mist spray
    // -------------------------------------------------------------------------
    private fun synthesizeWaterfall(
        left: FloatArray,
        right: FloatArray,
        onProgress: ((Int) -> Unit)?
    ) {
        val rng = Random(531809)
        val pinkC = PinkNoiseState()
        val pinkL = PinkNoiseState()
        val pinkR = PinkNoiseState()

        val plungeLpL = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 210.0, 0.707) }
        val plungeLpR = BiquadFilter().apply { setLowPass(SAMPLE_RATE, 210.0, 0.707) }
        val streamBpL = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 760.0, 0.55) }
        val streamBpR = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 800.0, 0.55) }
        val mistBpL = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 2900.0, 0.65) }
        val mistBpR = BiquadFilter().apply { setBandPass(SAMPLE_RATE, 3050.0, 0.65) }

        var brownL = 0.0
        var brownR = 0.0
        var prevPct = 0

        for (i in 0 until GEN_FRAMES) {
            val t = i.toDouble() / SAMPLE_RATE
            brownL = (brownL * 0.996 + rng.nextDouble(-1.0, 1.0) * 0.055).coerceIn(-1.0, 1.0)
            brownR = (brownR * 0.996 + rng.nextDouble(-1.0, 1.0) * 0.055).coerceIn(-1.0, 1.0)

            val nC = pinkC.next(rng.nextDouble(-1.0, 1.0))
            val nL = pinkL.next(rng.nextDouble(-1.0, 1.0))
            val nR = pinkR.next(rng.nextDouble(-1.0, 1.0))

            // Subtle natural flow turbulence
            val flowL = 0.90 + 0.06 * sin(2.0 * PI * t / 7.5) + 0.04 * sin(2.0 * PI * t / 2.9)
            val flowR = 0.90 + 0.06 * sin(2.0 * PI * t / 7.5 + 0.7) + 0.04 * sin(2.0 * PI * t / 3.1 + 1.2)

            val plungeL = plungeLpL.process(brownL * 0.7 + brownR * 0.3) * 0.72 * flowL
            val plungeR = plungeLpR.process(brownR * 0.7 + brownL * 0.3) * 0.72 * flowR

            val cascadeL = streamBpL.process(nC * 0.45 + nL * 0.55) * 0.58 * flowL
            val cascadeR = streamBpR.process(nC * 0.45 + nR * 0.55) * 0.58 * flowR

            val mistL = mistBpL.process(nL) * 0.24 * (0.88 + 0.12 * sin(2.0 * PI * t / 4.5))
            val mistR = mistBpR.process(nR) * 0.24 * (0.88 + 0.12 * sin(2.0 * PI * t / 4.5 + 0.9))

            left[i] = (plungeL + cascadeL + mistL).toFloat()
            right[i] = (plungeR + cascadeR + mistR).toFloat()

            val pct = (i * 80) / GEN_FRAMES
            if (pct >= prevPct + 15) {
                prevPct = pct
                onProgress?.invoke(pct)
            }
        }

        // Subtle soft splash droplets near the plunge pool
        repeat(240) {
            val startIdx = rng.nextInt(SAMPLE_RATE / 4, GEN_FRAMES - SAMPLE_RATE / 4)
            val len = (rng.nextDouble(0.014, 0.028) * SAMPLE_RATE).toInt()
            val f0 = rng.nextDouble(650.0, 1800.0)
            val amp = rng.nextDouble(0.04, 0.12)
            val pan = rng.nextDouble(-0.8, 0.8)
            val gL = amp * sqrt(0.5 * (1.0 - pan))
            val gR = amp * sqrt(0.5 * (1.0 + pan))
            var phase = 0.0
            for (k in 0 until len) {
                val idx = startIdx + k
                if (idx >= GEN_FRAMES) break
                val norm = k.toDouble() / len
                val env = ((norm / 0.12).coerceIn(0.0, 1.0)) * exp(-4.5 * norm)
                phase += 2.0 * PI * (f0 * (1.0 + 0.30 * norm)) / SAMPLE_RATE
                val s = sin(phase) * env
                left[idx] += (s * gL).toFloat()
                right[idx] += (s * gR).toFloat()
            }
        }
        onProgress?.invoke(92)
    }

    // -------------------------------------------------------------------------
    // DSP Building Blocks & Chunked Stereo WAV Writer
    // -------------------------------------------------------------------------
    private class PinkNoiseState {
        private var b0 = 0.0
        private var b1 = 0.0
        private var b2 = 0.0
        private var b3 = 0.0
        private var b4 = 0.0
        private var b5 = 0.0
        private var b6 = 0.0

        fun next(white: Double): Double {
            b0 = 0.99886 * b0 + white * 0.0555179
            b1 = 0.99332 * b1 + white * 0.0750759
            b2 = 0.96900 * b2 + white * 0.1538520
            b3 = 0.86650 * b3 + white * 0.3104856
            b4 = 0.55000 * b4 + white * 0.5329522
            b5 = -0.7616 * b5 - white * 0.0168980
            val out = (b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362) * 0.11
            b6 = white * 0.115926
            return out
        }
    }

    private class BiquadFilter {
        private var b0 = 1.0
        private var b1 = 0.0
        private var b2 = 0.0
        private var a1 = 0.0
        private var a2 = 0.0
        private var x1 = 0.0
        private var x2 = 0.0
        private var y1 = 0.0
        private var y2 = 0.0

        fun reset() {
            x1 = 0.0; x2 = 0.0; y1 = 0.0; y2 = 0.0
        }

        fun setLowPass(sampleRate: Int, freqHz: Double, q: Double) {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val a0 = 1.0 + alpha
            b0 = ((1.0 - cosW0) / 2.0) / a0
            b1 = (1.0 - cosW0) / a0
            b2 = ((1.0 - cosW0) / 2.0) / a0
            a1 = (-2.0 * cosW0) / a0
            a2 = (1.0 - alpha) / a0
        }

        fun setHighPass(sampleRate: Int, freqHz: Double, q: Double) {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val a0 = 1.0 + alpha
            b0 = ((1.0 + cosW0) / 2.0) / a0
            b1 = -(1.0 + cosW0) / a0
            b2 = ((1.0 + cosW0) / 2.0) / a0
            a1 = (-2.0 * cosW0) / a0
            a2 = (1.0 - alpha) / a0
        }

        fun setBandPass(sampleRate: Int, freqHz: Double, q: Double) {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val cosW0 = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val a0 = 1.0 + alpha
            b0 = alpha / a0
            b1 = 0.0
            b2 = -alpha / a0
            a1 = (-2.0 * cosW0) / a0
            a2 = (1.0 - alpha) / a0
        }

        fun process(x: Double): Double {
            val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = x
            y2 = y1
            y1 = y
            return y
        }
    }

    private fun writeStereoWavFile(
        outFile: File,
        left: FloatArray,
        right: FloatArray,
        frames: Int,
        gain: Float
    ) {
        val bytesPerFrame = CHANNELS * 2
        val dataSize = frames * bytesPerFrame
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1) // PCM
            putShort(CHANNELS.toShort())
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * bytesPerFrame)
            putShort(bytesPerFrame.toShort())
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }.array()

        val chunkFrames = 8192
        val buf = ByteBuffer.allocate(chunkFrames * bytesPerFrame).order(ByteOrder.LITTLE_ENDIAN)

        BufferedOutputStream(FileOutputStream(outFile), 65536).use { bos ->
            bos.write(header)
            var offset = 0
            while (offset < frames) {
                val count = minOf(chunkFrames, frames - offset)
                buf.clear()
                for (i in 0 until count) {
                    val idx = offset + i
                    val l = (left[idx] * gain).coerceIn(-1f, 1f)
                    val r = (right[idx] * gain).coerceIn(-1f, 1f)
                    buf.putShort((l * Short.MAX_VALUE).toInt().toShort())
                    buf.putShort((r * Short.MAX_VALUE).toInt().toShort())
                }
                bos.write(buf.array(), 0, count * bytesPerFrame)
                offset += count
            }
        }
    }
}
