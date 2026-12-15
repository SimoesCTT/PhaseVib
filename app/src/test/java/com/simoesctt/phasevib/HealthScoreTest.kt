package com.simoesctt.phasevib

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class HealthScoreTest {

    private fun accel(amplitude: Double, n: Int = 512): Triple<DoubleArray, DoubleArray, DoubleArray> {
        val x = DoubleArray(n)
        val y = DoubleArray(n)
        val z = DoubleArray(n) { 9.81 + amplitude * sin(2.0 * PI * it / 32.0) }
        return Triple(x, y, z)
    }

    @Test
    fun smoothMachineScoresGreen() {
        val (x, y, z) = accel(0.02)
        val r = HealthScore.evaluate(x, y, z, meanCoherence = 0.9)
        assertEquals(HealthScore.Band.GREEN, r.band)
        assertTrue("score was ${r.score}", r.score >= 90)
    }

    @Test
    fun roughMachineScoresRed() {
        val (x, y, z) = accel(3.0)
        val r = HealthScore.evaluate(x, y, z)
        assertEquals(HealthScore.Band.RED, r.band)
        assertTrue("score was ${r.score}", r.score < 45)
    }

    @Test
    fun moderateVibrationScoresYellow() {
        val (x, y, z) = accel(0.5)
        val r = HealthScore.evaluate(x, y, z)
        assertEquals(HealthScore.Band.YELLOW, r.band)
    }

    @Test
    fun spikyVibrationHasHighCrestFactor() {
        val n = 512
        val x = DoubleArray(n)
        val y = DoubleArray(n)
        val z = DoubleArray(n) { 9.81 }
        for (i in 0 until n step 64) z[i] += 2.0
        val r = HealthScore.evaluate(x, y, z)
        assertTrue("crest was ${r.crestFactor}", r.crestFactor > 5.0)
    }

    @Test
    fun tooFewSamplesIsInsufficient() {
        val r = HealthScore.evaluate(DoubleArray(4), DoubleArray(4), DoubleArray(4))
        assertEquals(HealthScore.Band.INSUFFICIENT, r.band)
    }

    @Test
    fun stillPhoneReportsVeryLowVibration() {
        val (x, y, z) = accel(0.0)
        val r = HealthScore.evaluate(x, y, z)
        assertEquals("Very low vibration", r.label)
    }
}
