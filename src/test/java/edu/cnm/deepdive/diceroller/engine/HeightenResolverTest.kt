package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.HeightenRule
import edu.cnm.deepdive.diceroller.domain.engine.HeightenResolver
import edu.cnm.deepdive.diceroller.domain.enums.HeightenType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class HeightenResolverTest {

    private fun perLevel(interval: Int, additional: String) =
        HeightenRule(HeightenType.PER_LEVEL, levelInterval = interval, atLevel = null,
            additionalDamage = additional, rawText = "")

    private fun specific(atLevel: Int, additional: String) =
        HeightenRule(HeightenType.SPECIFIC, levelInterval = null, atLevel = atLevel,
            additionalDamage = additional, rawText = "")

    @Test fun `null base expression returns null`() {
        assertNull(HeightenResolver.resolve(null, emptyList(), 1, 3))
    }

    @Test fun `cast level equals base level returns base expression unchanged`() {
        assertEquals("4d6(fire)", HeightenResolver.resolve("4d6(fire)", emptyList(), 2, 2))
    }

    @Test fun `no rules returns base expression unchanged`() {
        assertEquals("4d6(fire)", HeightenResolver.resolve("4d6(fire)", emptyList(), 2, 5))
    }

    @Test fun `PER_LEVEL 1 interval adds 1 batch per level above base`() {
        val rules = listOf(perLevel(1, "2d6"))
        // base 2, cast 5 → 3 intervals → 6d6 extra
        assertEquals("4d6(fire)+6d6", HeightenResolver.resolve("4d6(fire)", rules, 2, 5))
    }

    @Test fun `PER_LEVEL 2 interval adds 1 batch per 2 levels above base`() {
        val rules = listOf(perLevel(2, "1d6"))
        // base 1, cast 5 → (5-1)/2 = 2 intervals → 2d6 extra
        assertEquals("2d8+2d6", HeightenResolver.resolve("2d8", rules, 1, 5))
    }

    @Test fun `PER_LEVEL with insufficient levels returns base unchanged`() {
        val rules = listOf(perLevel(3, "2d6"))
        // base 3, cast 5 → (5-3)/3 = 0 intervals
        assertEquals("1d4", HeightenResolver.resolve("1d4", rules, 3, 5))
    }

    @Test fun `SPECIFIC rule at exact cast level is applied`() {
        val rules = listOf(specific(4, "3d6"))
        assertEquals("2d8+3d6", HeightenResolver.resolve("2d8", rules, 1, 4))
    }

    @Test fun `SPECIFIC rule below cast level is applied (nearest below)`() {
        val rules = listOf(specific(4, "3d6"), specific(6, "5d6"))
        // cast 5 → only atLevel=4 qualifies
        assertEquals("2d8+3d6", HeightenResolver.resolve("2d8", rules, 1, 5))
    }

    @Test fun `SPECIFIC rule above cast level is not applied`() {
        val rules = listOf(specific(6, "5d6"))
        // cast 4 → atLevel=6 does not qualify
        assertEquals("2d8", HeightenResolver.resolve("2d8", rules, 1, 4))
    }

    @Test fun `PER_LEVEL takes precedence over SPECIFIC when both present`() {
        val rules = listOf(perLevel(1, "1d6"), specific(3, "99d6"))
        // PER_LEVEL found first, intervals = 2 → 2d6 extra
        assertEquals("2d8+2d6", HeightenResolver.resolve("2d8", rules, 1, 3))
    }
}
