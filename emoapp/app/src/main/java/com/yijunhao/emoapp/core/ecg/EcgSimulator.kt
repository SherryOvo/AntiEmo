package com.yijunhao.emoapp.core.ecg

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class EcgSimulator(
    private val sampleRateHz: Int = 250,
    private val seed: Int = 42,
) {
    private val rng = Random(seed)

    fun generate(
        durationSec: Double,
        mode: EmotionMode,
    ): List<EcgSample> {
        val n = (durationSec * sampleRateHz).toInt().coerceAtLeast(1)
        val dt = 1.0 / sampleRateHz

        val hrBpm = when (mode) {
            EmotionMode.CALM -> 68.0
            EmotionMode.STRESSED -> 98.0
            EmotionMode.TIRED -> 58.0
        }

        val rrSecBase = 60.0 / hrBpm
        val hrvJitter = when (mode) {
            EmotionMode.CALM -> 0.045
            EmotionMode.STRESSED -> 0.015
            EmotionMode.TIRED -> 0.020
        }

        val noiseStd = when (mode) {
            EmotionMode.CALM -> 0.02
            EmotionMode.STRESSED -> 0.05
            EmotionMode.TIRED -> 0.03
        }

        val samples = ArrayList<EcgSample>(n)
        var t = 0.0
        var nextBeatT = 0.0

        // pre-generate beat times with jitter
        val beatTimes = ArrayList<Double>()
        while (nextBeatT < durationSec + 1.0) {
            beatTimes.add(nextBeatT)
            val jitter = (rng.nextDouble() - 0.5) * 2.0 * hrvJitter
            nextBeatT += (rrSecBase + jitter).coerceAtLeast(0.35)
        }

        var beatIdx = 0

        while (samples.size < n) {
            // baseline wander (respiration-like)
            val baseline = 0.08 * sin(2.0 * PI * 0.25 * t)

            // locate nearest beat
            while (beatIdx + 1 < beatTimes.size && beatTimes[beatIdx + 1] <= t) {
                beatIdx++
            }
            val beatT = beatTimes[beatIdx]

            // simple QRS as gaussian pulse at beat time
            val qrs = gaussian(t, beatT, sigma = 0.018, amp = 1.0)

            // add small P/T waves
            val p = gaussian(t, beatT - 0.18, sigma = 0.045, amp = 0.12)
            val tw = gaussian(t, beatT + 0.26, sigma = 0.08, amp = 0.25)

            val noise = randn() * noiseStd

            val mv = baseline + p + qrs + tw + noise
            samples.add(EcgSample(tSec = t, mv = mv))
            t += dt
        }

        return samples
    }

    private fun gaussian(t: Double, center: Double, sigma: Double, amp: Double): Double {
        val x = (t - center) / sigma
        return amp * exp(-0.5 * x * x)
    }

    private fun randn(): Double {
        // Box-Muller
        val u1 = (rng.nextDouble().coerceAtLeast(1e-12))
        val u2 = rng.nextDouble()
        return kotlin.math.sqrt(-2.0 * kotlin.math.ln(u1)) * kotlin.math.cos(2.0 * PI * u2)
    }
}

