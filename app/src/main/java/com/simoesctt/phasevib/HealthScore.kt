package com.simoesctt.phasevib

import kotlin.math.log10
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Simple phone-vibration health score.
 *
 * This is a relative, same-setup comparison score -- not a certified
 * machinery diagnosis and not an ISO 10816/20816 severity rating. Phone
 * sensors, cases, mounting and placement all change the reading, so the
 * useful signal is change over time on the same machine, in the same spot,
 * in the same orientation.
 *
 * Score (0-100, higher = smoother) combines:
 *  - vibration amplitude: RMS of the detrended accelerometer magnitude
 *    (m/s^2), mapped on a log scale from 0.05 (score 100) to 2.0 (score 0)
 *  - crest factor: peak / RMS, mapped from <= 3 (score 100) to >= 8 (0);
 *    spiky, impact-like vibration scores worse than smooth vibration
 * Phase coherence is reported as a descriptor (periodic vs irregular),
 * not folded into the score: a perfectly periodic vibration can still be
 * an imbalance, and an irregular one can be harmless.
 */
object HealthScore {

    enum class Band { GREEN, YELLOW, RED, INSUFFICIENT }

    data class Result(
        val score: Int,
        val band: Band,
        val rms: Double,
        val crestFactor: Double,
        val label: String,
        val guidance: String
    )

    private const val MIN_SAMPLES = 32

    fun evaluate(
        accelX: DoubleArray,
        accelY: DoubleArray,
        accelZ: DoubleArray,
        meanCoherence: Double = 0.0
    ): Result {
        val n = minOf(accelX.size, accelY.size, accelZ.size)
        if (n < MIN_SAMPLES) {
            return Result(
                0, Band.INSUFFICIENT, 0.0, 0.0,
                "Collecting samples",
                "Keep the phone still on the machine while the buffer fills."
            )
        }

        val mag = DoubleArray(n) { i ->
            val x = accelX[i]; val y = accelY[i]; val z = accelZ[i]
            sqrt(x * x + y * y + z * z)
        }
        val mean = mag.average()
        var sumSq = 0.0
        var peak = 0.0
        for (v in mag) {
            val d = v - mean
            sumSq += d * d
            val a = kotlin.math.abs(d)
            if (a > peak) peak = a
        }
        val rms = sqrt(sumSq / n)
        val crest = if (rms > 1e-9) peak / rms else 0.0

        val ampScore = when {
            rms <= 0.05 -> 100.0
            rms >= 2.0 -> 0.0
            else -> 100.0 * (log10(2.0) - log10(rms)) / (log10(2.0) - log10(0.05))
        }
        val crestScore = when {
            crest <= 3.0 -> 100.0
            crest >= 8.0 -> 0.0
            else -> 100.0 * (8.0 - crest) / 5.0
        }
        val score = (0.75 * ampScore + 0.25 * crestScore).roundToInt().coerceIn(0, 100)

        val pattern = when {
            meanCoherence > 0.7 -> "mostly periodic"
            meanCoherence > 0.4 -> "partly periodic"
            else -> "irregular"
        }
        return when {
            rms < 0.005 -> Result(
                score, Band.GREEN, rms, crest,
                "Very low vibration",
                "Confirm the phone is firmly on the running machine housing " +
                    "(never on rotating parts). Pattern: $pattern."
            )
            score >= 75 -> Result(
                score, Band.GREEN, rms, crest,
                "Smooth",
                "Vibration looks low for a phone reading. Pattern: $pattern. " +
                    "Re-check in the same spot to spot change over time."
            )
            score >= 45 -> Result(
                score, Band.YELLOW, rms, crest,
                "Check / monitor",
                "Noticeable vibration. Pattern: $pattern. Compare with a known-good " +
                    "machine or your earlier readings in the same spot."
            )
            else -> Result(
                score, Band.RED, rms, crest,
                "Rough -- inspect",
                "Strong or spiky vibration. Pattern: $pattern. Inspect bearings, " +
                    "mounting and balance; do not rely on a phone score alone " +
                    "for safety decisions."
            )
        }
    }
}
