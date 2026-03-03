package com.yijunhao.emoapp.core.hrv

import kotlin.math.sqrt

object HrvCalculator {
    /**
     * @param rPeaks sample indices
     * @return RR intervals in milliseconds
     */
    fun rrIntervalsMs(rPeaks: IntArray, sampleRateHz: Int): DoubleArray {
        if (rPeaks.size < 2) return DoubleArray(0)
        val rr = DoubleArray(rPeaks.size - 1)
        for (i in 1 until rPeaks.size) {
            val dtSamples = (rPeaks[i] - rPeaks[i - 1]).coerceAtLeast(1)
            rr[i - 1] = dtSamples * 1000.0 / sampleRateHz
        }
        return rr
    }

    fun compute(rrMs: DoubleArray): HrvMetrics {
        if (rrMs.isEmpty()) {
            return HrvMetrics(hrBpm = 0.0, rmssdMs = 0.0, sdnnMs = 0.0, pnn50 = 0.0, rrCount = 0)
        }

        val mean = rrMs.average()
        val hr = if (mean > 1e-6) 60000.0 / mean else 0.0

        var sumSqDiff = 0.0
        var nn50 = 0
        for (i in 1 until rrMs.size) {
            val d = rrMs[i] - rrMs[i - 1]
            sumSqDiff += d * d
            if (kotlin.math.abs(d) > 50.0) nn50++
        }
        val rmssd = if (rrMs.size >= 2) sqrt(sumSqDiff / (rrMs.size - 1)) else 0.0

        var varSum = 0.0
        for (v in rrMs) {
            val dv = v - mean
            varSum += dv * dv
        }
        val sdnn = sqrt(varSum / rrMs.size)

        val pnn50 = if (rrMs.size >= 2) nn50.toDouble() / (rrMs.size - 1).toDouble() else 0.0

        return HrvMetrics(
            hrBpm = hr,
            rmssdMs = rmssd,
            sdnnMs = sdnn,
            pnn50 = pnn50,
            rrCount = rrMs.size,
        )
    }
}

