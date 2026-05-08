package edu.cnm.deepdive.diceroller.formula

import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import edu.cnm.deepdive.diceroller.domain.formula.Pf2eFormulas
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource

class Pf2eFormulasTest {

    // ── Ability modifier ──────────────────────────────────────────────────────

    @Test fun `ability mod score 10 is 0`()  { assertEquals( 0, Pf2eFormulas.abilityMod(10)) }
    @Test fun `ability mod score 11 is 0`()  { assertEquals( 0, Pf2eFormulas.abilityMod(11)) } // floor division
    @Test fun `ability mod score 12 is 1`()  { assertEquals( 1, Pf2eFormulas.abilityMod(12)) }
    @Test fun `ability mod score 18 is 4`()  { assertEquals( 4, Pf2eFormulas.abilityMod(18)) }
    @Test fun `ability mod score 20 is 5`()  { assertEquals( 5, Pf2eFormulas.abilityMod(20)) }
    @Test fun `ability mod score 8 is -1`()  { assertEquals(-1, Pf2eFormulas.abilityMod(8))  }
    @Test fun `ability mod score 7 is -2`()  { assertEquals(-2, Pf2eFormulas.abilityMod(7))  } // floor(-3/2) = -2 in Kotlin int div
    @Test fun `ability mod score 1 is -5`()  { assertEquals(-5, Pf2eFormulas.abilityMod(1))  }

    // ── Proficiency bonus ─────────────────────────────────────────────────────

    @ParameterizedTest(name = "{0} at level {1} = {2}")
    @MethodSource("proficiencyBonusCases")
    fun `proficiency bonus matches spec formula`(rank: ProficiencyRank, level: Int, expected: Int) {
        assertEquals(expected, Pf2eFormulas.proficiencyBonus(rank, level))
    }

    companion object {
        @JvmStatic
        fun proficiencyBonusCases() = listOf(
            // UNTRAINED always 0 regardless of level
            Arguments.of(ProficiencyRank.UNTRAINED,  1,  0),
            Arguments.of(ProficiencyRank.UNTRAINED, 10,  0),
            Arguments.of(ProficiencyRank.UNTRAINED, 20,  0),
            // TRAINED = 2 + level
            Arguments.of(ProficiencyRank.TRAINED,   1,  3),
            Arguments.of(ProficiencyRank.TRAINED,   5,  7),
            Arguments.of(ProficiencyRank.TRAINED,  10, 12),
            Arguments.of(ProficiencyRank.TRAINED,  20, 22),
            // EXPERT = 4 + level
            Arguments.of(ProficiencyRank.EXPERT,    1,  5),
            Arguments.of(ProficiencyRank.EXPERT,    5,  9),
            Arguments.of(ProficiencyRank.EXPERT,   10, 14),
            // MASTER = 6 + level
            Arguments.of(ProficiencyRank.MASTER,    1,  7),
            Arguments.of(ProficiencyRank.MASTER,   10, 16),
            Arguments.of(ProficiencyRank.MASTER,   20, 26),
            // LEGENDARY = 8 + level
            Arguments.of(ProficiencyRank.LEGENDARY, 1,  9),
            Arguments.of(ProficiencyRank.LEGENDARY,10, 18),
            Arguments.of(ProficiencyRank.LEGENDARY,20, 28)
        )
    }

    // ── Buff stacking — UNTYPED ───────────────────────────────────────────────

    @Test
    fun `untyped buffs all stack`() {
        val buffs = listOf(BonusType.UNTYPED to 2, BonusType.UNTYPED to 3)
        assertEquals(5, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `untyped penalties all stack`() {
        val buffs = listOf(BonusType.UNTYPED to -1, BonusType.UNTYPED to -2)
        assertEquals(-3, Pf2eFormulas.buffStack(buffs))
    }

    // ── Buff stacking — STATUS ────────────────────────────────────────────────

    @Test
    fun `status bonuses take highest only`() {
        val buffs = listOf(BonusType.STATUS to 2, BonusType.STATUS to 4, BonusType.STATUS to 1)
        assertEquals(4, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `status penalties take most negative`() {
        val buffs = listOf(BonusType.STATUS to -1, BonusType.STATUS to -3, BonusType.STATUS to -2)
        assertEquals(-3, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `status bonus and penalty both apply (each category independent)`() {
        val buffs = listOf(BonusType.STATUS to 3, BonusType.STATUS to -2)
        assertEquals(1, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `single status bonus`() {
        assertEquals(2, Pf2eFormulas.buffStack(listOf(BonusType.STATUS to 2)))
    }

    // ── Buff stacking — CIRCUMSTANCE ──────────────────────────────────────────

    @Test
    fun `circumstance bonuses take highest only`() {
        val buffs = listOf(BonusType.CIRCUMSTANCE to 1, BonusType.CIRCUMSTANCE to 3)
        assertEquals(3, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `circumstance penalties take most negative`() {
        val buffs = listOf(BonusType.CIRCUMSTANCE to -1, BonusType.CIRCUMSTANCE to -4)
        assertEquals(-4, Pf2eFormulas.buffStack(buffs))
    }

    // ── Buff stacking — ITEM ──────────────────────────────────────────────────

    @Test
    fun `item bonuses take highest only`() {
        val buffs = listOf(BonusType.ITEM to 2, BonusType.ITEM to 5)
        assertEquals(5, Pf2eFormulas.buffStack(buffs))
    }

    // ── Mixed types ───────────────────────────────────────────────────────────

    @Test
    fun `mixed types each contribute correctly`() {
        val buffs = listOf(
            BonusType.STATUS       to 2,
            BonusType.STATUS       to 3,  // only 3 counts from STATUS bonuses
            BonusType.CIRCUMSTANCE to 1,
            BonusType.ITEM         to 4,
            BonusType.UNTYPED      to 1,
            BonusType.UNTYPED      to 2   // both untyped stack
        )
        // STATUS: 3, CIRCUMSTANCE: 1, ITEM: 4, UNTYPED: 3 → 11
        assertEquals(11, Pf2eFormulas.buffStack(buffs))
    }

    @Test
    fun `empty buff list returns 0`() {
        assertEquals(0, Pf2eFormulas.buffStack(emptyList()))
    }

    @Test
    fun `types that are absent do not contribute`() {
        val buffs = listOf(BonusType.UNTYPED to 2)
        assertEquals(2, Pf2eFormulas.buffStack(buffs))
    }

    // ── skillTotal integration ────────────────────────────────────────────────

    @Test
    fun `skillTotal combines all components`() {
        // STR 16 → mod 3; TRAINED level 5 → 2+5=7; itemBonus 1; no buffs
        // Expected: 3 + 7 + 1 + 0 = 11
        assertEquals(
            11,
            Pf2eFormulas.skillTotal(
                abilityScore = 16,
                rank         = ProficiencyRank.TRAINED,
                level        = 5,
                itemBonus    = 1,
                activeBuffs  = emptyList()
            )
        )
    }

    @Test
    fun `skillTotal with no item bonus and buffs`() {
        // WIS 14 → mod 2; EXPERT level 3 → 4+3=7; itemBonus 0; status +1
        // Expected: 2 + 7 + 0 + 1 = 10
        assertEquals(
            10,
            Pf2eFormulas.skillTotal(
                abilityScore = 14,
                rank         = ProficiencyRank.EXPERT,
                level        = 3,
                itemBonus    = 0,
                activeBuffs  = listOf(BonusType.STATUS to 1)
            )
        )
    }

    @Test
    fun `skillTotal with untrained rank is abilityMod plus item plus buffs only`() {
        // CON 10 → mod 0; UNTRAINED any level → 0; itemBonus 2; no buffs
        assertEquals(
            2,
            Pf2eFormulas.skillTotal(
                abilityScore = 10,
                rank         = ProficiencyRank.UNTRAINED,
                level        = 10,
                itemBonus    = 2,
                activeBuffs  = emptyList()
            )
        )
    }
}
