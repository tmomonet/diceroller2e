package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.engine.AcBand
import edu.cnm.deepdive.diceroller.domain.engine.AcBandClassifier
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class AcBandClassifierTest {

    // Using rollTotal = 24 as the reference (spec §6 display example)

    // ── Crit Success boundary ─────────────────────────────────────────────────

    @Test
    fun `AC exactly R-10 is crit success`() {
        assertEquals(AcBand.CRIT_SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 14))
    }

    @Test
    fun `AC below R-10 is crit success`() {
        assertEquals(AcBand.CRIT_SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 1))
    }

    @Test
    fun `AC negative is crit success`() {
        assertEquals(AcBand.CRIT_SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = -5))
    }

    // ── Success boundary ──────────────────────────────────────────────────────

    @Test
    fun `AC at R-9 is success (lower success boundary)`() {
        assertEquals(AcBand.SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 15))
    }

    @Test
    fun `AC exactly R is success (upper success boundary)`() {
        assertEquals(AcBand.SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 24))
    }

    @Test
    fun `AC in mid-success range is success`() {
        assertEquals(AcBand.SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 20))
    }

    // ── Failure boundary ──────────────────────────────────────────────────────

    @Test
    fun `AC at R+1 is failure (lower failure boundary)`() {
        assertEquals(AcBand.FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 25))
    }

    @Test
    fun `AC at R+10 is failure (upper failure boundary)`() {
        assertEquals(AcBand.FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 34))
    }

    // ── Crit Failure boundary ─────────────────────────────────────────────────

    @Test
    fun `AC at R+11 is crit failure`() {
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 35))
    }

    @Test
    fun `AC very high is crit failure`() {
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 99))
    }

    // ── Nat 20 / Nat 1 flags ──────────────────────────────────────────────────

    @Test
    fun `dieface 20 is nat 20`() {
        assertTrue(AcBandClassifier.isNat20(20))
    }

    @Test
    fun `dieface 19 is not nat 20`() {
        assertFalse(AcBandClassifier.isNat20(19))
    }

    @Test
    fun `dieface 1 is nat 1`() {
        assertTrue(AcBandClassifier.isNat1(1))
    }

    @Test
    fun `dieface 2 is not nat 1`() {
        assertFalse(AcBandClassifier.isNat1(2))
    }

    @Test
    fun `bands are independent of nat flags (band not shifted for nat 20)`() {
        // With rollTotal = 1 (nat 20 + (-19) modifier, contrived)
        // The AC band is computed from rollTotal only, not from dieface
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 1, enemyAc = 30))
        assertTrue(AcBandClassifier.isNat20(20))  // flag is separate
    }

    // ── Display boundary helpers ───────────────────────────────────────────────

    @Test
    fun `critSuccessMaxAc for R=24 is 14`() {
        assertEquals(14, AcBandClassifier.critSuccessMaxAc(24))
    }

    @Test
    fun `successAcRange for R=24 is 15-24`() {
        assertEquals(15..24, AcBandClassifier.successAcRange(24))
    }

    @Test
    fun `failureAcRange for R=24 is 25-34`() {
        assertEquals(25..34, AcBandClassifier.failureAcRange(24))
    }

    @Test
    fun `critFailureMinAc for R=24 is 35`() {
        assertEquals(35, AcBandClassifier.critFailureMinAc(24))
    }
}
