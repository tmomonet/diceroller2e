package edu.cnm.deepdive.diceroller.domain.engine

enum class AcBand { CRIT_SUCCESS, SUCCESS, FAILURE, CRIT_FAILURE }

/**
 * Classifies PF2e attack outcomes against AC thresholds (spec §6).
 *
 * Given roll total R = d20_face + totalAttackBonus:
 *   AC ≤ R−10  → CRIT_SUCCESS
 *   AC ≤ R     → SUCCESS
 *   AC ≤ R+10  → FAILURE
 *   AC ≥ R+11  → CRIT_FAILURE
 *
 * Nat 20 / Nat 1 are banner flags only — bands are never shifted programmatically.
 */
object AcBandClassifier {

    fun classify(rollTotal: Int, enemyAc: Int): AcBand = when {
        enemyAc <= rollTotal - 10 -> AcBand.CRIT_SUCCESS
        enemyAc <= rollTotal      -> AcBand.SUCCESS
        enemyAc <= rollTotal + 10 -> AcBand.FAILURE
        else                      -> AcBand.CRIT_FAILURE
    }

    fun isNat20(dieface: Int): Boolean = dieface == 20
    fun isNat1(dieface: Int): Boolean = dieface == 1

    // Boundary helpers for display table construction
    fun critSuccessMaxAc(rollTotal: Int): Int = rollTotal - 10
    fun successAcRange(rollTotal: Int): IntRange = (rollTotal - 9)..rollTotal
    fun failureAcRange(rollTotal: Int): IntRange = (rollTotal + 1)..(rollTotal + 10)
    fun critFailureMinAc(rollTotal: Int): Int = rollTotal + 11
}
