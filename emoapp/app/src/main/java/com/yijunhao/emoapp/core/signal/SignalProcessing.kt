package com.yijunhao.emoapp.core.signal

import kotlin.math.abs

object SignalProcessing {
    /**
     * Very lightweight baseline removal using moving average subtraction.
     * This is intentionally simple for a demo and runs fast on-device.
     */
    fun removeBaseline(samples: DoubleArray, windowSize: Int): DoubleArray {
        if (samples.isEmpty()) return samples
        val w = windowSize.coerceAtLeast(1)
        val out = DoubleArray(samples.size)
        var sum = 0.0
        var start = 0
        for (i in samples.indices) {
            sum += samples[i]
            val end = i
            if (end - start + 1 > w) {
                sum -= samples[start]
                start++
            }
            val avg = sum / (end - start + 1)
            out[i] = samples[i] - avg
        }
        return out
    }

    /**
     * Simple peak picking for R-peaks on a (roughly) baseline-corrected ECG.
     * Not clinically accurate; good enough for hack/demo data.
     */
    fun detectRPeaks(
        ecg: DoubleArray,
        sampleRateHz: Int,
    ): IntArray {
        if (ecg.size < 3) return IntArray(0)

        val absVals = DoubleArray(ecg.size) { abs(ecg[it]) }
        val meanAbs = absVals.average()
        val maxAbs = absVals.maxOrNull() ?: 0.0
        val thresh = (meanAbs * 3.0).coerceAtMost(maxAbs * 0.7).coerceAtLeast(meanAbs * 1.5)

        val refractory = (0.22 * sampleRateHz).toInt().coerceAtLeast(1)

        val peaks = ArrayList<Int>()
        var i = 1
        var lastPeak = -refractory

        while (i < ecg.size - 1) {
            val v = absVals[i]
            if (v >= thresh && v >= absVals[i - 1] && v >= absVals[i + 1]) {
                if (i - lastPeak >= refractory) {
                    // local refine within a small window to get the absolute max
                    val win = (0.05 * sampleRateHz).toInt().coerceAtLeast(1)
                    val s = (i - win).coerceAtLeast(0)
                    val e = (i + win).coerceAtMost(ecg.size - 1)
                    var best = i
                    var bestV = absVals[i]
                    for (k in s..e) {
                        if (absVals[k] > bestV) {
                            bestV = absVals[k]
                            best = k
                        }
                    }
                    peaks.add(best)
                    lastPeak = best
                    i = best + refractory
                    continue
                }
            }
            i++
        }

        return peaks.toIntArray()
    }
}

