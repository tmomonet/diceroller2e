package edu.cnm.deepdive.diceroller.domain.engine

import edu.cnm.deepdive.diceroller.domain.engine.model.RollResult
import edu.cnm.deepdive.diceroller.domain.engine.model.TermResult
import kotlin.random.Random

class DiceRoller(private val random: Random = Random.Default) {

    /** Rolls a damage/custom expression. dieface is null on the result. */
    fun roll(expression: String, defaultType: String = ""): RollResult {
        val terms = DiceParser.parse(expression)
        val termResults = terms.map { it.toTermResult(defaultType) }
        return RollResult(
            terms   = termResults,
            total   = termResults.sumOf { it.subtotal },
            dieface = null
        )
    }

    /**
     * Rolls a d20 attack check.
     * Returns total = dieface + attackBonus; terms list is empty (damage is a separate roll).
     */
    fun rollAttackCheck(attackBonus: Int): RollResult {
        val face = random.nextInt(1, 21)
        return RollResult(terms = emptyList(), total = face + attackBonus, dieface = face)
    }

    /**
     * Rolls a d20 skill/save check.
     * Returns total = dieface + modifier; terms list is empty.
     */
    fun rollCheckD20(modifier: Int): RollResult {
        val face = random.nextInt(1, 21)
        return RollResult(terms = emptyList(), total = face + modifier, dieface = face)
    }

    /** PF2e crit rule: double the regular total. */
    fun critTotal(regularTotal: Int): Int = regularTotal * 2

    private fun ParsedTerm.toTermResult(defaultType: String): TermResult {
        val type = typeTag ?: defaultType
        return if (isDice) {
            val rolls = (1..count).map { random.nextInt(1, sides + 1) }
            TermResult(
                expression = "${count}d${sides}${typeTag?.let { "($it)" } ?: ""}",
                rolls      = rolls,
                damageType = type,
                subtotal   = rolls.sum()
            )
        } else {
            TermResult(
                expression = "$flatValue${typeTag?.let { "($it)" } ?: ""}",
                rolls      = emptyList(),
                damageType = type,
                subtotal   = flatValue
            )
        }
    }
}
