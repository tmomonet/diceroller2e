package edu.cnm.deepdive.diceroller.engine

import edu.cnm.deepdive.diceroller.domain.db.entity.BuffEntity
import edu.cnm.deepdive.diceroller.domain.engine.BonusCalculator
import edu.cnm.deepdive.diceroller.domain.enums.AppliesTo
import edu.cnm.deepdive.diceroller.domain.enums.BonusType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class BonusCalculatorTest {

    private fun buff(
        type: BonusType,
        value: Int,
        appliesTo: AppliesTo,
        active: Boolean = true,
        target: String? = null
    ) = BuffEntity(
        id = 0, characterId = 1,
        name = "Test",
        bonusType = type,
        value = value,
        appliesTo = appliesTo,
        specificTarget = target,
        active = active
    )

    // ── forSkill ─────────────────────────────────────────────────────────────

    @Test fun `forSkill includes ALL scope`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertEquals(1, result.size)
        assertEquals(BonusType.STATUS to 2, result[0])
    }

    @Test fun `forSkill includes matching SPECIFIC_SKILL`() {
        val buffs = listOf(buff(BonusType.ITEM, 1, AppliesTo.SPECIFIC_SKILL, target = "Athletics"))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertEquals(1, result.size)
    }

    @Test fun `forSkill excludes non-matching SPECIFIC_SKILL`() {
        val buffs = listOf(buff(BonusType.ITEM, 1, AppliesTo.SPECIFIC_SKILL, target = "Stealth"))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertTrue(result.isEmpty())
    }

    @Test fun `forSkill SPECIFIC_SKILL match is case-insensitive`() {
        val buffs = listOf(buff(BonusType.ITEM, 1, AppliesTo.SPECIFIC_SKILL, target = "athletics"))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertEquals(1, result.size)
    }

    @Test fun `forSkill excludes inactive buffs`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL, active = false))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertTrue(result.isEmpty())
    }

    @Test fun `forSkill excludes ALL_ATTACKS scope`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL_ATTACKS))
        val result = BonusCalculator.forSkill("Athletics", buffs)
        assertTrue(result.isEmpty())
    }

    // ── forSave ──────────────────────────────────────────────────────────────

    @Test fun `forSave includes ALL scope`() {
        val buffs = listOf(buff(BonusType.CIRCUMSTANCE, 1, AppliesTo.ALL))
        assertEquals(1, BonusCalculator.forSave(AppliesTo.FORTITUDE, buffs).size)
    }

    @Test fun `forSave includes ALL_SAVES`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL_SAVES))
        assertEquals(1, BonusCalculator.forSave(AppliesTo.REFLEX, buffs).size)
    }

    @Test fun `forSave includes matching specific save`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.FORTITUDE))
        assertEquals(1, BonusCalculator.forSave(AppliesTo.FORTITUDE, buffs).size)
    }

    @Test fun `forSave excludes non-matching specific save`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.WILL))
        assertTrue(BonusCalculator.forSave(AppliesTo.FORTITUDE, buffs).isEmpty())
    }

    // ── forAttacks ───────────────────────────────────────────────────────────

    @Test fun `forAttacks includes ALL_ATTACKS`() {
        val buffs = listOf(buff(BonusType.STATUS, 1, AppliesTo.ALL_ATTACKS))
        assertEquals(1, BonusCalculator.forAttacks(buffs).size)
    }

    @Test fun `forAttacks includes ALL scope`() {
        val buffs = listOf(buff(BonusType.UNTYPED, 1, AppliesTo.ALL))
        assertEquals(1, BonusCalculator.forAttacks(buffs).size)
    }

    @Test fun `forAttacks excludes ALL_DAMAGE`() {
        val buffs = listOf(buff(BonusType.STATUS, 1, AppliesTo.ALL_DAMAGE))
        assertTrue(BonusCalculator.forAttacks(buffs).isEmpty())
    }

    // ── forDamage ────────────────────────────────────────────────────────────

    @Test fun `forDamage includes ALL_DAMAGE`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL_DAMAGE))
        assertEquals(1, BonusCalculator.forDamage(buffs).size)
    }

    @Test fun `forDamage excludes ALL_ATTACKS`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL_ATTACKS))
        assertTrue(BonusCalculator.forDamage(buffs).isEmpty())
    }

    @Test fun `forDamage excludes inactive buffs`() {
        val buffs = listOf(buff(BonusType.STATUS, 2, AppliesTo.ALL_DAMAGE, active = false))
        assertTrue(BonusCalculator.forDamage(buffs).isEmpty())
    }
}
