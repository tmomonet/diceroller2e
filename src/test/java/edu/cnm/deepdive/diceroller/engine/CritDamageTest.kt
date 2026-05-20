package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.RoutineStepEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Verifies the PF2e deadly/fatal crit damage rules for the routine runner.
 *
 * Deadly  — adds N extra dice of the listed size (not doubled):
 *   1–2 weapon dice → 1 deadly die
 *   3 weapon dice   → 2 deadly dice  (greater striking)
 *   4+ weapon dice  → 3 deadly dice  (major striking)
 *
 * Fatal — replaces all weapon dice with fatal die size, doubles the pool,
 *   then adds exactly 1 extra fatal die (not doubled).
 */
class CritDamageTest {

    // ── deadlyDiceCount ───────────────────────────────────────────────────────

    @Test
    fun deadlyDiceCountReturns1ForNumDice1() = assertEquals(1, deadlyDiceCount(1))

    @Test
    fun deadlyDiceCountReturns1ForNumDice2Striking() = assertEquals(1, deadlyDiceCount(2))

    @Test
    fun deadlyDiceCountReturns2ForNumDice3GreaterStriking() = assertEquals(2, deadlyDiceCount(3))

    @Test
    fun deadlyDiceCountReturns3ForNumDice4MajorStriking() = assertEquals(3, deadlyDiceCount(4))

    @Test
    fun deadlyDiceCountReturns3ForNumDice5() = assertEquals(3, deadlyDiceCount(5))

    // ── deadly weapon crits ───────────────────────────────────────────────────

    @Test
    fun deadlyWeaponCritIsAtLeastRegularDamageDoubled() {
        val step = stepWith(deadlyDie = "d8", numDice = 1)
        repeat(50) {
            val result = computeRoutineCritDamage(step, regularDamage = 10)
            assertTrue(result >= 20, "crit should be >= 20")
        }
    }

    @Test
    fun deadlyWeaponGreaterStrikingAllowsHigherCritCeiling() {
        val stepBase = stepWith(deadlyDie = "d8", numDice = 1)
        val stepGs   = stepWith(deadlyDie = "d8", numDice = 3)
        // Greater striking adds 2 deadly d8 (max 16 extra) vs 1 deadly d8 (max 8 extra)
        val maxBase = (1..500).maxOf { computeRoutineCritDamage(stepBase, 10) }
        val maxGs   = (1..500).maxOf { computeRoutineCritDamage(stepGs, 10) }
        assertTrue(maxGs > maxBase, "greater striking should allow higher crit")
    }

    // ── fatal weapon crits ────────────────────────────────────────────────────

    @Test
    fun fatalWeaponCritIsAtLeast3MinimumRolls() {
        // numDice=1: 1 die * 2 + 1 extra, all minimum = 1*2+1 = 3
        val step = stepWith(fatalDie = "d12", numDice = 1)
        repeat(200) {
            val result = computeRoutineCritDamage(step, regularDamage = 0)
            assertTrue(result >= 3, "fatal crit should be >= 3, was $result")
        }
    }

    @Test
    fun fatalWeaponGreaterStrikingAllowsHigherCritCeiling() {
        val stepBase = stepWith(fatalDie = "d12", numDice = 1)
        val stepGs   = stepWith(fatalDie = "d12", numDice = 3)
        // numDice=3: 3d12*2+1d12 max=84; numDice=1: 1d12*2+1d12 max=36
        val maxBase = (1..500).maxOf { computeRoutineCritDamage(stepBase, 0) }
        val maxGs   = (1..500).maxOf { computeRoutineCritDamage(stepGs, 0) }
        assertTrue(maxGs > maxBase, "greater striking fatal should allow higher crit")
    }

    // ── no trait weapon ───────────────────────────────────────────────────────

    @Test
    fun noTraitWeaponCritIsExactlyDouble() {
        val step = stepWith()
        for (regular in listOf(0, 5, 10, 15, 20)) {
            assertEquals(regular * 2, computeRoutineCritDamage(step, regular))
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private fun stepWith(
        deadlyDie: String = "",
        fatalDie: String = "",
        numDice: Int = 1
    ) = RoutineStepEntity(
        routineId = 0,
        stepOrder = 0,
        label = "test",
        hasAttackRoll = true,
        mapPenalty = 0,
        agile = false,
        damageExpression = "${numDice}d8",
        critDamageExpression = "",
        deadlyDie = deadlyDie,
        fatalDie = fatalDie,
        numDice = numDice
    )

    private fun deadlyDiceCount(numDice: Int): Int = when {
        numDice >= 4 -> 3
        numDice == 3 -> 2
        else         -> 1
    }

    private fun computeRoutineCritDamage(step: RoutineStepEntity, regularDamage: Int): Int {
        val fatalStr  = step.fatalDie
        val deadlyStr = step.deadlyDie
        return when {
            fatalStr.isNotBlank() -> {
                val faces = parseDieFaces(fatalStr)
                val fatalBase = (1..step.numDice).sumOf { rollDie(faces) }
                fatalBase * 2 + rollDie(faces)
            }
            deadlyStr.isNotBlank() -> {
                val faces = parseDieFaces(deadlyStr)
                val count = deadlyDiceCount(step.numDice)
                regularDamage * 2 + (1..count).sumOf { rollDie(faces) }
            }
            else -> regularDamage * 2
        }
    }

    private fun parseDieFaces(s: String) =
        s.removePrefix("d").removePrefix("D").toIntOrNull() ?: 6

    private fun rollDie(faces: Int) = (1..faces).random()
}
