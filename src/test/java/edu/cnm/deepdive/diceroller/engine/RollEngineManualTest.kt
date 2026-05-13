package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.engine.DiceRoller
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.random.Random

class RollEngineManualTest {

    @Test
    fun rollManualCheck_totalEqualsDiePlusModifier() {
        val engine = RollEngine(DiceRoller(Random(42)))
        val result = engine.rollManualCheck(5)
        assertNotNull(result.dieface)
        assertTrue(result.dieface!! in 1..20)
        assertEquals(result.dieface!! + 5, result.total)
    }

    @Test
    fun rollManualCheck_negativeModifier() {
        val engine = RollEngine(DiceRoller(Random(1)))
        val result = engine.rollManualCheck(-3)
        assertNotNull(result.dieface)
        assertTrue(result.dieface!! in 1..20)
        assertEquals(result.dieface!! - 3, result.total)
    }

    @Test
    fun rollManualCheck_zeroModifier_diefaceEqualsTotal() {
        val engine = RollEngine(DiceRoller(Random(99)))
        val result = engine.rollManualCheck(0)
        assertEquals(result.dieface!!, result.total)
    }

    @Test
    fun rollManualCheck_largePositiveModifier() {
        val engine = RollEngine(DiceRoller(Random(7)))
        val result = engine.rollManualCheck(20)
        assertTrue(result.total in 21..40)
    }

    @Test
    fun rollManualCheck_diefaceAlwaysInRange() {
        val engine = RollEngine(DiceRoller())
        repeat(100) {
            val result = engine.rollManualCheck(0)
            assertTrue(result.dieface!! in 1..20, "dieface ${result.dieface} out of 1..20")
        }
    }
}
