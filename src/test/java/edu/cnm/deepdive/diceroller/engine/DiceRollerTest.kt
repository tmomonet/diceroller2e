package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.engine.DiceRoller
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.RepeatedTest
import org.junit.jupiter.api.Test
import kotlin.random.Random

class DiceRollerTest {

    // ── d20 range ──────────────────────────────────────────────────────────────

    @RepeatedTest(50)
    fun `attack check d20 face is between 1 and 20`() {
        val roller = DiceRoller()
        val result = roller.rollAttackCheck(0)
        assertTrue(result.dieface!! in 1..20, "dieface was ${result.dieface}")
    }

    @RepeatedTest(50)
    fun `skill check d20 face is between 1 and 20`() {
        val roller = DiceRoller()
        val result = roller.rollCheckD20(0)
        assertTrue(result.dieface!! in 1..20, "dieface was ${result.dieface}")
    }

    @Test
    fun `attack check total equals dieface plus bonus`() {
        val roller = DiceRoller(Random(42))
        val result = roller.rollAttackCheck(5)
        assertEquals(result.dieface!! + 5, result.total)
    }

    @Test
    fun `attack check terms list is empty`() {
        val result = DiceRoller(Random(1)).rollAttackCheck(10)
        assertTrue(result.terms.isEmpty())
    }

    // ── Damage rolls ───────────────────────────────────────────────────────────

    @Test
    fun `damage roll has null dieface`() {
        val result = DiceRoller(Random(1)).roll("2d6")
        assertNull(result.dieface)
    }

    @Test
    fun `flat term roll has empty rolls list`() {
        val result = DiceRoller().roll("4")
        val flatTerm = result.terms.first()
        assertTrue(flatTerm.rolls.isEmpty())
        assertEquals(4, flatTerm.subtotal)
    }

    @Test
    fun `multi-term total equals sum of subtotals`() {
        val roller = DiceRoller(Random(7))
        val result = roller.roll("2d6+3+1d4")
        assertEquals(result.terms.sumOf { it.subtotal }, result.total)
    }

    @Test
    fun `each dice roll face in valid range`() {
        val roller = DiceRoller(Random(99))
        val result = roller.roll("10d8")
        result.terms[0].rolls.forEach { face ->
            assertTrue(face in 1..8, "d8 face was $face")
        }
    }

    // ── Type tag assignment ────────────────────────────────────────────────────

    @Test
    fun `explicit type tag overrides default`() {
        val result = DiceRoller(Random(1)).roll("1d6(fire)", "piercing")
        assertEquals("fire", result.terms[0].damageType)
    }

    @Test
    fun `default type applied to untagged terms`() {
        val result = DiceRoller(Random(1)).roll("2d8+4", "slashing")
        result.terms.forEach { assertEquals("slashing", it.damageType) }
    }

    @Test
    fun `mixed tagged and untagged terms`() {
        val result = DiceRoller(Random(1)).roll("2d8+1d6(fire)", "slashing")
        assertEquals("slashing", result.terms[0].damageType)
        assertEquals("fire",     result.terms[1].damageType)
    }

    // ── Crit rule ──────────────────────────────────────────────────────────────

    @Test
    fun `crit total is exactly double`() {
        val roller = DiceRoller(Random(5))
        val result = roller.roll("2d8+4")
        assertEquals(result.total * 2, roller.critTotal(result.total))
    }

    @Test
    fun `crit of zero is zero`() {
        assertEquals(0, DiceRoller().critTotal(0))
    }

    @Test
    fun `crit of odd number doubles correctly`() {
        assertEquals(14, DiceRoller().critTotal(7))
    }
}
