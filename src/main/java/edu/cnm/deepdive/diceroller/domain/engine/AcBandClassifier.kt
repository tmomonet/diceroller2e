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
 * Nat 20 improves the base result by one degree; nat 1 worsens it by one degree.
 * Pass dieface=0 (default) to skip nat shifting.
 */
object AcBandClassifier {

    fun classify(rollTotal: Int, enemyAc: Int, dieface: Int = 0): AcBand {
        val base = when {
            enemyAc <= rollTotal - 10 -> AcBand.CRIT_SUCCESS
            enemyAc <= rollTotal      -> AcBand.SUCCESS
            enemyAc <= rollTotal + 10 -> AcBand.FAILURE
            else                      -> AcBand.CRIT_FAILURE
        }
        return when (dieface) {
            20 -> when (base) {
                AcBand.CRIT_FAILURE             -> AcBand.FAILURE
                AcBand.FAILURE                  -> AcBand.SUCCESS
                AcBand.SUCCESS, AcBand.CRIT_SUCCESS -> AcBand.CRIT_SUCCESS
            }
            1  -> when (base) {
                AcBand.CRIT_SUCCESS             -> AcBand.SUCCESS
                AcBand.SUCCESS                  -> AcBand.FAILURE
                AcBand.FAILURE, AcBand.CRIT_FAILURE -> AcBand.CRIT_FAILURE
            }
            else -> base
        }
    }

    fun isNat20(dieface: Int): Boolean = dieface == 20
    fun isNat1(dieface: Int): Boolean = dieface == 1

    // Boundary helpers for display table construction
    fun critSuccessMaxAc(rollTotal: Int): Int = rollTotal - 10
    fun successAcRange(rollTotal: Int): IntRange = (rollTotal - 9)..rollTotal
    fun failureAcRange(rollTotal: Int): IntRange = (rollTotal + 1)..(rollTotal + 10)
    fun critFailureMinAc(rollTotal: Int): Int = rollTotal + 11
}
