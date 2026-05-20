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
    fun `classify without dieface is unshifted`() {
        // Default dieface=0 means no nat shifting
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 1, enemyAc = 30))
    }

    // ── Nat 20 band shifting ──────────────────────────────────────────────────

    @Test
    fun `nat 20 upgrades crit failure to failure`() {
        // rollTotal=24, enemyAc=35 → normally CRIT_FAILURE, nat 20 → FAILURE
        assertEquals(AcBand.FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 35, dieface = 20))
    }

    @Test
    fun `nat 20 upgrades failure to success`() {
        // rollTotal=24, enemyAc=30 → normally FAILURE, nat 20 → SUCCESS
        assertEquals(AcBand.SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 30, dieface = 20))
    }

    @Test
    fun `nat 20 upgrades success to crit success`() {
        // rollTotal=24, enemyAc=20 → normally SUCCESS, nat 20 → CRIT_SUCCESS
        assertEquals(AcBand.CRIT_SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 20, dieface = 20))
    }

    @Test
    fun `nat 20 keeps crit success as crit success`() {
        // rollTotal=24, enemyAc=14 → CRIT_SUCCESS, nat 20 → stays CRIT_SUCCESS
        assertEquals(AcBand.CRIT_SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 14, dieface = 20))
    }

    // ── Nat 1 band shifting ───────────────────────────────────────────────────

    @Test
    fun `nat 1 downgrades crit success to success`() {
        // rollTotal=24, enemyAc=14 → normally CRIT_SUCCESS, nat 1 → SUCCESS
        assertEquals(AcBand.SUCCESS, AcBandClassifier.classify(rollTotal = 24, enemyAc = 14, dieface = 1))
    }

    @Test
    fun `nat 1 downgrades success to failure`() {
        // rollTotal=24, enemyAc=20 → normally SUCCESS, nat 1 → FAILURE
        assertEquals(AcBand.FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 20, dieface = 1))
    }

    @Test
    fun `nat 1 downgrades failure to crit failure`() {
        // rollTotal=24, enemyAc=30 → normally FAILURE, nat 1 → CRIT_FAILURE
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 30, dieface = 1))
    }

    @Test
    fun `nat 1 keeps crit failure as crit failure`() {
        // rollTotal=24, enemyAc=35 → CRIT_FAILURE, nat 1 → stays CRIT_FAILURE
        assertEquals(AcBand.CRIT_FAILURE, AcBandClassifier.classify(rollTotal = 24, enemyAc = 35, dieface = 1))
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
