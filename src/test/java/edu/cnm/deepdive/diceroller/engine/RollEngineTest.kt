package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.WeaponEntity
import edu.cnm.deepdive.diceroller.domain.engine.DiceRoller
import edu.cnm.deepdive.diceroller.domain.engine.RollEngine
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import edu.cnm.deepdive.diceroller.domain.enums.ProficiencyRank
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.random.Random

class RollEngineTest {

    private val fixed5 = DiceRoller(Random(seed = 0))  // deterministic but valid range
    private val engine = RollEngine(fixed5)

    private fun weapon(attackBonus: Int, numDice: Int = 2, dieSize: Int = 12, damageBonus: Int = 6) =
        WeaponEntity(
            id = 1, characterId = 1,
            name = "greatsword", displayName = "Greatsword",
            prof = "martial", dieSize = dieSize, numDice = numDice,
            damageType = "S", damageBonus = damageBonus,
            totalAttackBonus = attackBonus,
            extraDamageJson = "[]", runesJson = "[]", potency = 1
        )

    // ── rollAttack ────────────────────────────────────────────────────────────

    @Test fun `attack roll total = d20 face + weapon attack bonus`() {
        val result = engine.rollAttack(weapon(attackBonus = 13), emptyList())
        val face = result.rollResult.dieface!!
        assertTrue(face in 1..20)
        assertEquals(face + 13, result.rollResult.total)
        assertEquals(13, result.totalModifier)
    }

    @Test fun `attack roll adds buff bonus to total modifier`() {
        val buffs = listOf(BonusType.STATUS to 2)
        val result = engine.rollAttack(weapon(attackBonus = 10), buffs)
        val face = result.rollResult.dieface!!
        assertEquals(face + 12, result.rollResult.total)
        assertEquals(12, result.totalModifier)
    }

    @Test fun `attack roll with zero buff bonus`() {
        val result = engine.rollAttack(weapon(attackBonus = 5), emptyList())
        assertEquals(5, result.totalModifier)
    }

    // ── rollSkill ─────────────────────────────────────────────────────────────

    @Test fun `skill roll includes ability mod + proficiency + item bonus`() {
        // STR 18 → mod 4; MASTER level 5 → 6+5=11; item 0; total modifier=15
        val result = engine.rollSkill(
            abilityScore = 18,
            rank = ProficiencyRank.MASTER,
            level = 5,
            itemBonus = 0,
            buffPairs = emptyList()
        )
        val face = result.dieface!!
        assertTrue(face in 1..20)
        assertEquals(face + 15, result.total)
    }

    @Test fun `skill roll adds item bonus`() {
        // STR 18 → mod 4; TRAINED level 5 → 2+5=7; item 1; total=12
        val result = engine.rollSkill(18, ProficiencyRank.TRAINED, 5, 1, emptyList())
        val face = result.dieface!!
        assertEquals(face + 12, result.total)
    }

    @Test fun `skill roll UNTRAINED gives modifier = ability mod only`() {
        // DEX 14 → mod 2; UNTRAINED = 0; item 0
        val result = engine.rollSkill(14, ProficiencyRank.UNTRAINED, 5, 0, emptyList())
        val face = result.dieface!!
        assertEquals(face + 2, result.total)
    }

    @Test fun `skill roll applies buff stacking`() {
        // CON 16 → mod 3; EXPERT level 5 → 4+5=9; buffs: STATUS+2, STATUS+1 → take highest = 2
        val buffs = listOf(BonusType.STATUS to 2, BonusType.STATUS to 1)
        val result = engine.rollSkill(16, ProficiencyRank.EXPERT, 5, 0, buffs)
        val face = result.dieface!!
        assertEquals(face + 3 + 9 + 2, result.total)
    }

    // ── rollDamage ────────────────────────────────────────────────────────────

    @Test fun `damage roll crit is double regular total`() {
        repeat(20) {
            val result = RollEngine().rollDamage("2d6+3")
            assertEquals(result.regular.total * 2, result.critTotal)
        }
    }

    @Test fun `damage roll all rolls in valid range`() {
        repeat(20) {
            val result = RollEngine().rollDamage("1d8")
            assertTrue(result.regular.total in 1..8)
        }
    }

    @Test fun `damage roll terms contain correct count`() {
        val result = RollEngine().rollDamage("2d6+4+1d8")
        assertEquals(3, result.regular.terms.size)
    }
}
